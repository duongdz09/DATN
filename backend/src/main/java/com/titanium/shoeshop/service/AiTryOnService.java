package com.titanium.shoeshop.service;

import com.titanium.shoeshop.entity.AiModelPose;
import com.titanium.shoeshop.repository.AiModelPoseRepository;
import com.titanium.shoeshop.dto.AiTryOnResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiTryOnService {

    private final AiModelPoseRepository aiModelPoseRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${fal.api.key:}")
    private String falApiKey;

    @Value("${app.upload-dir:uploads/images}")
    private String uploadDir;

    // In-memory storage for active Fal.ai queue requests
    private final Map<String, FalRequest> falRequests = new ConcurrentHashMap<>();

    // In-memory storage to simulate async polling for mock predictions
    private final Map<String, MockPrediction> mockPredictions = new ConcurrentHashMap<>();

    private static class FalRequest {
        String id;
        String statusUrl;
        String responseUrl;
        String transparentShoeImageUrl;
    }

    private static class MockPrediction {
        String id;
        String status;
        String outputImageUrl;
        String transparentShoeImageUrl;
        int pollCount = 0;

        MockPrediction(String id, String outputImageUrl, String transparentShoeImageUrl) {
            this.id = id;
            this.status = "starting";
            this.outputImageUrl = outputImageUrl;
            this.transparentShoeImageUrl = transparentShoeImageUrl;
        }
    }

    public List<AiModelPose> getActiveModels() {
        return aiModelPoseRepository.findByTrangThaiTrue();
    }

    /**
     * Upload local file to freeimage.host to get a public direct URL.
     */
    private String uploadToFreeImage(String localUrl, boolean removeBackground) {
        try {
            if (localUrl == null || !localUrl.contains("/uploads/images/")) {
                return localUrl;
            }
            String relativePath = localUrl.substring(localUrl.indexOf("/uploads/images/") + "/uploads/images/".length());
            File file = new File(uploadDir, relativePath);
            if (!file.exists()) {
                log.warn("Local file not found on disk at: {}, returning original URL", file.getAbsolutePath());
                return localUrl;
            }

            // If we need to remove background (for shoe images)
            if (removeBackground) {
                String transparentPath = file.getAbsolutePath().substring(0, file.getAbsolutePath().lastIndexOf('.')) + "_transparent.png";
                File transparentFile = new File(transparentPath);
                if (transparentFile.exists()) {
                    log.info("Reusing already background-removed PNG: {}", transparentPath);
                    file = transparentFile;
                } else {
                    log.info("Removing background of shoe image: {} -> {}", file.getAbsolutePath(), transparentPath);
                    File scriptFile = new File("remove_background.py");
                    ProcessBuilder pb = new ProcessBuilder("python", scriptFile.getAbsolutePath(), file.getAbsolutePath(), transparentPath);
                    Process p = pb.start();
                    int exitCode = p.waitFor();
                    if (exitCode == 0 && transparentFile.exists()) {
                        log.info("Background removed successfully. Using transparent PNG for upload: {}", transparentPath);
                        file = transparentFile;
                    } else {
                        log.error("Failed to remove background. Exit code: {}", exitCode);
                    }
                }
            }
            // If file is an AVIF, convert it to PNG first (for model pose)
            else if (file.getName().toLowerCase().endsWith(".avif")) {
                String pngPath = file.getAbsolutePath().substring(0, file.getAbsolutePath().lastIndexOf('.')) + ".png";
                File pngFile = new File(pngPath);
                if (pngFile.exists()) {
                    log.info("Reusing already converted PNG: {}", pngPath);
                    file = pngFile;
                } else {
                    log.info("Converting AVIF to PNG: {} -> {}", file.getAbsolutePath(), pngPath);
                    File scriptFile = new File("convert_avif.py");
                    ProcessBuilder pb = new ProcessBuilder("python", scriptFile.getAbsolutePath(), file.getAbsolutePath(), pngPath);
                    Process p = pb.start();
                    int exitCode = p.waitFor();
                    if (exitCode == 0 && pngFile.exists()) {
                        log.info("AVIF converted successfully. Using PNG for upload: {}", pngPath);
                        file = pngFile;
                    } else {
                        log.error("Failed to convert AVIF to PNG. Exit code: {}", exitCode);
                    }
                }
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("User-Agent", "Mozilla/5.0");

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("key", "6d207e02198a847aa98d0a2a901485a5");
            body.add("action", "upload");
            body.add("source", new FileSystemResource(file));

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "https://freeimage.host/api/1/upload",
                    requestEntity,
                    Map.class
                );

            if (response.getStatusCode().value() == 200 && response.getBody() != null) {
                Map<String, Object> resBody = response.getBody();
                Object statusCodeObj = resBody.get("status_code");
                boolean isSuccess = "200".equals(String.valueOf(statusCodeObj));
                if (isSuccess) {
                    Map<String, Object> imageMap = (Map<String, Object>) resBody.get("image");
                    if (imageMap != null) {
                        String publicUrl = (String) imageMap.get("url");
                        log.info("Successfully uploaded local file {} to public freeimage URL: {}", file.getName(), publicUrl);
                        return publicUrl;
                    }
                } else {
                    log.error("Freeimage upload returned non-200 status_code: {}, response: {}", statusCodeObj, resBody);
                }
            }
        } catch (Exception e) {
            log.error("Failed to upload local file {} to freeimage: {}", localUrl, e.getMessage(), e);
        }
        return localUrl;
    }

    public AiTryOnResponse generateTryOn(String shoeImageUrl, String modelPoseImageUrl) {
        // If Fal API key is not configured, fall back to Mock mode
        if (falApiKey == null || falApiKey.trim().isEmpty()) {
            log.info("Fal.ai API key is empty. Falling back to Mock mode.");
            return generateMockPrediction(shoeImageUrl, modelPoseImageUrl);
        }

        try {
            String transparentUrl = null;
            if (shoeImageUrl.contains("/uploads/images/")) {
                String relativePath = shoeImageUrl.substring(shoeImageUrl.indexOf("/uploads/images/") + "/uploads/images/".length());
                String transparentRelative = relativePath.substring(0, relativePath.lastIndexOf('.')) + "_transparent.png";
                transparentUrl = "/uploads/images/" + transparentRelative;
            }

            // Fal.ai requires public image URLs. Let's upload local images to freeimage.host
            String publicShoeUrl = uploadToFreeImage(shoeImageUrl, true);
            String publicModelUrl = uploadToFreeImage(modelPoseImageUrl, false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Key " + falApiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model_image", publicModelUrl);
            body.put("garment_image", publicShoeUrl);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "https://queue.fal.run/fal-ai/fashn/tryon/v1.6",
                    entity,
                    Map.class
            );

            if (response.getStatusCode().value() == 200 && response.getBody() != null) {
                Map<String, Object> resBody = response.getBody();
                String requestId = (String) resBody.get("request_id");
                String statusUrl = (String) resBody.get("status_url");
                String responseUrl = (String) resBody.get("response_url");

                FalRequest req = new FalRequest();
                req.id = requestId;
                req.statusUrl = statusUrl;
                req.responseUrl = responseUrl;
                req.transparentShoeImageUrl = transparentUrl;
                falRequests.put(requestId, req);

                log.info("Created real AI try-on prediction on Fal.ai. Request ID: {}, statusUrl: {}, responseUrl: {}", requestId, statusUrl, responseUrl);

                return AiTryOnResponse.builder()
                        .predictionId(requestId)
                        .status("processing")
                        .transparentShoeImageUrl(transparentUrl)
                        .message("Yêu cầu gửi lên Fal.ai thành công.")
                        .build();
            }
        } catch (Exception e) {
            log.error("Lỗi khi kết nối với Fal.ai API, tự động chuyển sang chế độ giả lập (Mock Mode). Chi tiết: {}", e.getMessage());
        }

        // Fallback to Mock mode if api call fails
        return generateMockPrediction(shoeImageUrl, modelPoseImageUrl);
    }

    public AiTryOnResponse checkStatus(String predictionId) {
        log.info("checkStatus API hit for predictionId: {}", predictionId);

        // 1. Check if it's a mock prediction
        if (mockPredictions.containsKey(predictionId)) {
            MockPrediction pred = mockPredictions.get(predictionId);
            pred.pollCount++;
            if (pred.pollCount >= 3) {
                pred.status = "succeeded";
                log.info("Mock prediction {} succeeded. Returning output image.", predictionId);
            } else {
                pred.status = "processing";
                log.info("Mock prediction {} is in progress (poll count: {}).", predictionId, pred.pollCount);
            }
            return AiTryOnResponse.builder()
                    .predictionId(pred.id)
                    .status(pred.status)
                    .outputImageUrl(pred.status.equals("succeeded") ? pred.outputImageUrl : null)
                    .transparentShoeImageUrl(pred.transparentShoeImageUrl)
                    .message("Đang xử lý ảnh thử giày...")
                    .build();
        }

        // 2. Call Fal.ai queue API to check status
        if (falRequests.containsKey(predictionId)) {
            FalRequest req = falRequests.get(predictionId);
            log.info("checkStatus: predictionId found in falRequests. statusUrl: {}, responseUrl: {}", req.statusUrl, req.responseUrl);
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", "Key " + falApiKey);
                HttpEntity<Void> entity = new HttpEntity<>(headers);

                log.info("checkStatus: sending GET request to statusUrl: {}", req.statusUrl);
                ResponseEntity<Map> response = restTemplate.exchange(
                        req.statusUrl,
                        HttpMethod.GET,
                        entity,
                        Map.class
                );
                log.info("checkStatus: GET request returned status code: {}", response.getStatusCode().value());

                if ((response.getStatusCode().value() == 200 || response.getStatusCode().value() == 202) && response.getBody() != null) {
                    Map<String, Object> resBody = response.getBody();
                    String status = (String) resBody.get("status");
                    String outputUrl = null;

                    String mappedStatus = mapStatus(status);
                    log.info("checkStatus predictionId: {}, status: {}, mappedStatus: {}", predictionId, status, mappedStatus);

                    if ("succeeded".equalsIgnoreCase(mappedStatus)) {
                        // Fetch final result
                        ResponseEntity<Map> resultResponse = restTemplate.exchange(
                                req.responseUrl,
                                HttpMethod.GET,
                                entity,
                                Map.class
                        );
                        log.info("checkStatus result HTTP status code: {}", resultResponse.getStatusCode());
                        if (resultResponse.getStatusCode().value() == 200 && resultResponse.getBody() != null) {
                            Map<String, Object> resultBody = resultResponse.getBody();
                            if (resultBody.containsKey("images")) {
                                List<Map<String, Object>> imagesList = (List<Map<String, Object>>) resultBody.get("images");
                                if (imagesList != null && !imagesList.isEmpty()) {
                                    outputUrl = (String) imagesList.get(0).get("url");
                                }
                            } else if (resultBody.containsKey("image")) {
                                Map<String, Object> imageMap = (Map<String, Object>) resultBody.get("image");
                                if (imageMap != null) {
                                    outputUrl = (String) imageMap.get("url");
                                }
                            }
                            log.info("checkStatus successfully extracted outputUrl: {}", outputUrl);

                            if (outputUrl != null) {
                                String localPath = saveAiImageLocally(outputUrl, predictionId);
                                if (localPath != null) {
                                    outputUrl = localPath;
                                }
                            }
                        }
                    }

                    return AiTryOnResponse.builder()
                            .predictionId(predictionId)
                            .status(mappedStatus)
                            .outputImageUrl(outputUrl)
                            .transparentShoeImageUrl(req.transparentShoeImageUrl)
                            .message("Trạng thái xử lý Fal.ai: " + status)
                            .build();
                }
            } catch (Exception e) {
                log.error("Lỗi khi kiểm tra trạng thái trên Fal.ai cho request {}: {}", predictionId, e.getMessage());
            }
        } else {
            log.warn("checkStatus warning: predictionId {} not found in active requests map!", predictionId);
        }

        String transparentUrl = null;
        if (falRequests.containsKey(predictionId)) {
            transparentUrl = falRequests.get(predictionId).transparentShoeImageUrl;
        }
        return AiTryOnResponse.builder()
                .predictionId(predictionId)
                .status("failed")
                .transparentShoeImageUrl(transparentUrl)
                .message("Không thể lấy trạng thái từ Fal.ai.")
                .build();
    }

    private String saveAiImageLocally(String imageUrl, String predictionId) {
        try {
            log.info("Downloading AI generated image from URL: {}", imageUrl);
            byte[] imageBytes = restTemplate.getForObject(imageUrl, byte[].class);
            if (imageBytes != null) {
                File dir = new File("E:/DATN_SU26/datnSu26_trienKhai/ai-results");
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                String filename = predictionId + ".png";
                File outputFile = new File(dir, filename);
                java.nio.file.Files.write(outputFile.toPath(), imageBytes);
                
                String localUrl = "/ai-results/" + filename;
                log.info("Successfully downloaded and saved AI image locally to: {}, URL: {}", outputFile.getAbsolutePath(), localUrl);
                return localUrl;
            }
        } catch (Exception e) {
            log.error("Failed to download and save AI image locally from {}: {}", imageUrl, e.getMessage(), e);
        }
        return null;
    }

    private String mapStatus(String falStatus) {
        if (falStatus == null) return "failed";
        falStatus = falStatus.toUpperCase();
        if ("COMPLETED".equals(falStatus)) {
            return "succeeded";
        }
        if ("FAILED".equals(falStatus)) {
            return "failed";
        }
        return "processing";
    }

    private AiTryOnResponse generateMockPrediction(String shoeImageUrl, String modelPoseImageUrl) {
        String mockId = "mock-" + UUID.randomUUID().toString();
        
        String transparentUrl = null;
        if (shoeImageUrl.contains("/uploads/images/")) {
            String relativePath = shoeImageUrl.substring(shoeImageUrl.indexOf("/uploads/images/") + "/uploads/images/".length());
            String transparentRelative = relativePath.substring(0, relativePath.lastIndexOf('.')) + "_transparent.png";
            
            // Generate transparent image if not exists
            File file = new File(uploadDir, relativePath);
            File transparentFile = new File(uploadDir, transparentRelative);
            if (file.exists() && !transparentFile.exists()) {
                log.info("Generating transparent shoe image for mock prediction: {} -> {}", file.getAbsolutePath(), transparentFile.getAbsolutePath());
                try {
                    File scriptFile = new File("remove_background.py");
                    ProcessBuilder pb = new ProcessBuilder("python", scriptFile.getAbsolutePath(), file.getAbsolutePath(), transparentFile.getAbsolutePath());
                    Process p = pb.start();
                    p.waitFor();
                } catch (Exception e) {
                    log.error("Failed to generate transparent shoe for mock prediction: {}", e.getMessage());
                }
            }
            transparentUrl = "/uploads/images/" + transparentRelative;
        }

        // Return the actual shoe image URL as outputImageUrl for the mock composite renderer!
        MockPrediction prediction = new MockPrediction(mockId, shoeImageUrl, transparentUrl);
        mockPredictions.put(mockId, prediction);

        log.info("Initialized mock AI try-on prediction. ID: {}, Shoe image URL: {}", mockId, shoeImageUrl);

        return AiTryOnResponse.builder()
                .predictionId(mockId)
                .status("starting")
                .transparentShoeImageUrl(transparentUrl)
                .message("Khởi động chế độ AI giả lập thành công.")
                .build();
    }
}
