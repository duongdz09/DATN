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

    // In-memory storage to simulate async polling for mock predictions
    private final Map<String, MockPrediction> mockPredictions = new ConcurrentHashMap<>();

    private static class MockPrediction {
        String id;
        String status;
        String outputImageUrl;
        int pollCount = 0;

        MockPrediction(String id, String outputImageUrl) {
            this.id = id;
            this.status = "starting";
            this.outputImageUrl = outputImageUrl;
        }
    }

    public List<AiModelPose> getActiveModels() {
        return aiModelPoseRepository.findByTrangThaiTrue();
    }

    /**
     * Upload local file to tmpfiles.org to get a public direct URL.
     */
    private String uploadToTmpFiles(String localUrl) {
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

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(file));

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    "https://tmpfiles.org/api/v1/upload",
                    requestEntity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> resBody = response.getBody();
                if ("success".equals(resBody.get("status"))) {
                    Map<String, Object> data = (Map<String, Object>) resBody.get("data");
                    String publicUrl = (String) data.get("url");
                    // Convert to direct download URL (tmpfiles.org/{id}/{name} -> tmpfiles.org/dl/{id}/{name})
                    publicUrl = publicUrl.replace("https://tmpfiles.org/", "https://tmpfiles.org/dl/");
                    log.info("Successfully uploaded local file {} to public tmpfiles URL: {}", file.getName(), publicUrl);
                    return publicUrl;
                }
            }
        } catch (Exception e) {
            log.error("Failed to upload local file {} to tmpfiles: {}", localUrl, e.getMessage());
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
            // Fal.ai requires public image URLs. Let's upload local images to tmpfiles.org
            String publicShoeUrl = uploadToTmpFiles(shoeImageUrl);
            String publicModelUrl = uploadToTmpFiles(modelPoseImageUrl);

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

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> resBody = response.getBody();
                String requestId = (String) resBody.get("request_id");
                log.info("Created real AI try-on prediction on Fal.ai. Request ID: {}", requestId);

                return AiTryOnResponse.builder()
                        .predictionId(requestId)
                        .status("processing")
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
                    .message("Đang xử lý ảnh thử giày...")
                    .build();
        }

        // 2. Call Fal.ai queue API to check status
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Key " + falApiKey);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://queue.fal.run/fal-ai/fashn/tryon/v1.6/requests/" + predictionId + "/status",
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> resBody = response.getBody();
                String status = (String) resBody.get("status");
                String outputUrl = null;

                String mappedStatus = mapStatus(status);

                if ("succeeded".equalsIgnoreCase(mappedStatus)) {
                    // Fetch final result
                    ResponseEntity<Map> resultResponse = restTemplate.exchange(
                            "https://queue.fal.run/fal-ai/fashn/tryon/v1.6/requests/" + predictionId,
                            HttpMethod.GET,
                            entity,
                            Map.class
                    );
                    if (resultResponse.getStatusCode() == HttpStatus.OK && resultResponse.getBody() != null) {
                        Map<String, Object> resultBody = resultResponse.getBody();
                        Map<String, Object> imageMap = (Map<String, Object>) resultBody.get("image");
                        if (imageMap != null) {
                            outputUrl = (String) imageMap.get("url");
                        }
                    }
                }

                return AiTryOnResponse.builder()
                        .predictionId(predictionId)
                        .status(mappedStatus)
                        .outputImageUrl(outputUrl)
                        .message("Trạng thái xử lý Fal.ai: " + status)
                        .build();
            }
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra trạng thái trên Fal.ai: {}", e.getMessage());
        }

        return AiTryOnResponse.builder()
                .predictionId(predictionId)
                .status("failed")
                .message("Không thể lấy trạng thái từ Fal.ai.")
                .build();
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
        
        // Return the actual shoe image URL as outputImageUrl for the mock composite renderer!
        MockPrediction prediction = new MockPrediction(mockId, shoeImageUrl);
        mockPredictions.put(mockId, prediction);

        log.info("Initialized mock AI try-on prediction. ID: {}, Shoe image URL: {}", mockId, shoeImageUrl);

        return AiTryOnResponse.builder()
                .predictionId(mockId)
                .status("starting")
                .message("Khởi động chế độ AI giả lập thành công.")
                .build();
    }
}
