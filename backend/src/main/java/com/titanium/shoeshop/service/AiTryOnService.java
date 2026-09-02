package com.titanium.shoeshop.service;

import com.titanium.shoeshop.entity.AiModelPose;
import com.titanium.shoeshop.entity.BoThuGiayAi;
import com.titanium.shoeshop.repository.AiModelPoseRepository;
import com.titanium.shoeshop.repository.BoThuGiayAiRepository;
import com.titanium.shoeshop.dto.AiTryOnRequest;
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
    private final BoThuGiayAiRepository boThuGiayAiRepository;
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

    // getTryOnSetsForProduct implementation is located below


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

    public AiTryOnResponse generateTryOn(AiTryOnRequest request) {
        String shoeImageUrl = request != null ? request.getShoeImageUrl() : null;
        String modelPoseImageUrl = request != null ? request.getModelPoseImageUrl() : null;
        Long sanPhamId = request != null ? request.getSanPhamId() : null;

        // If Fal API key is not configured, fall back to Mock mode
        if (falApiKey == null || falApiKey.trim().isEmpty()) {
            log.info("Fal.ai API key is empty. Falling back to Mock mode.");
            return generateMockPrediction(sanPhamId, shoeImageUrl, modelPoseImageUrl);
        }

        try {
            String transparentUrl = null;
            if (shoeImageUrl != null && shoeImageUrl.contains("/uploads/images/")) {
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
        return generateMockPrediction(sanPhamId, shoeImageUrl, modelPoseImageUrl);
    }

    public AiTryOnResponse checkStatus(String predictionId) {
        log.info("checkStatus API hit for predictionId: {}", predictionId);

        // 1. Check if it's a mock prediction
        if (mockPredictions.containsKey(predictionId)) {
            MockPrediction pred = mockPredictions.get(predictionId);
            pred.pollCount++;
            if (pred.pollCount >= 1) {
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

    public List<BoThuGiayAi> getTryOnSetsForProduct(Long sanPhamId) {
        if (sanPhamId != null && sanPhamId > 0) {
            List<BoThuGiayAi> sets = boThuGiayAiRepository.findBySanPhamIdAndTrangThaiTrue(sanPhamId);
            if (!sets.isEmpty()) {
                return sets;
            }
        }
        return boThuGiayAiRepository.findByTrangThaiTrue();
    }

    private String calculateFileMd5(File file) {
        if (file == null || !file.exists() || !file.isFile()) return null;
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            try (java.io.InputStream is = java.nio.file.Files.newInputStream(file.toPath())) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) > 0) {
                    md.update(buffer, 0, read);
                }
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private String getFolderByMd5Hash(String hash) {
        if (hash == null) return null;
        switch (hash.toLowerCase()) {
            case "fbaaea3d264e3633cf8689f7a69e989b": return "01"; // Air Force 1 (White Nike)
            case "c47251d828f8ae5a3ecffeda9b30653d": return "02"; // Japan White/Green
            case "1ca2d74539ff598713de54bafd61f5da": return "03"; // Jabbar Hi (White/Blue)
            case "82e6d444b2cd8dea9dfca3e40cb9c7e3": return "04"; // Terrex Agravic (White/Black)
            case "ca42b25e3e34f9c0b51e38ab72cc4fd0": return "05"; // Dropset (Grey)
            case "e3f4858cf08d9a0d54d2eb95599cae01": return "06"; // Freehiker (Brown)
            case "bfb2e96e817375dcb020004d3ad84184": return "07"; // Giannis (Black/Orange)
            case "ccfdaf5eab8d35f6c42a993714df81c9": return "08"; // Structure 26 (White/Blue Nike)
            case "dc3c57f5b1a45e267e5235f77ace0e0e": return "09"; // Metcon (White/Black Nike)
            case "8a73380e919f43bd368356616f44c64f": return "10"; // ACG Pegasus (Purple/Black Nike)
            case "a99b0e8707f440b32f94ce7a7ca7598f": return "11"; // HSM011000 (Black Bitis)
            case "6fa64a511aafb64347a32ce3c935df61": return "12"; // Bitis Hunter (White Bitis)
            case "75d815f9967ff6e9ec9a1f6745a56112": return "13"; // HSM003801 (Grey Bitis)
            case "875d56c46ab6fff7859ca50d9b4435f6": case "b2ac8024619a752b59d6035f6e7a2660": return "14"; // Puma White / Light Grey (Hali-1 / Fuse 2 White)
            case "c4087ec87e6d871d213ef8f97ab7dd14": case "589ad0d69143fecba2249d1cfee2d46a": return "15"; // Lime Green Puma
            case "6950689c152b0c334f6bbd0128ad1a19": return "16"; // Homura (Orange/Red Puma)
            case "156d0d614219a8084aa4d00bf674a39a": return "17"; // Black Puma Fuse 2
            case "6bc0efbcac27e8987b019c61d96ef371": return "18"; // Flare Pro (Orange/Red Puma)
            case "cb126cbe81b421f8586d867db1b8e9d3": return "19"; // Reebok (White/Red)
            case "1ae9c82d018f0ef63a553f995d01399c": return "20"; // Reebok (Black)
            case "53bdc973167281716c5a9431f2480c61": return "21"; // Reebok (Grey)
            case "8f7e6898b136bd875065088ebfa0963b": return "22"; // Reebok Nano X (Grey)
            case "c60b88a0922bc17356dca1782633ec31": return "23"; // Reebok (Blue)
            case "7ece3a7d2284604665dd9b6bfd0e7e8b": return "24"; // Aero Glide (White/Mint Salomon)
            case "278c4f576d208a891c84cc483399eeb8": return "25"; // Vanilla Ice (White/Vanilla Salomon)
            case "61ac37ee11214847ca08e4a72ac46621": return "26"; // Salomon (Black/Orange)

            // giay27 (White Biti's Hunter Street) - Main and all multi-angles
            case "fc2edafa8f7580ad55644ae5b1958ad1":
            case "ca2f4ad0af61cbb1fa9b1c317325212c":
            case "459972a8e0804ce5356341bd4dd8f369":
            case "043c18c78de344fa1242889962cc7233":
            case "5b76f2428397b64a78f3387786d2514d":
            case "167d60b6fbd24e5a88fca084e8f74efe":
            case "dc55173be0eb34f2f859bfca47ba4985":
                return "27";

            // giay28 (Black Biti's Hunter Street) - Main and all multi-angles
            case "f896c99f2762e7be57efc40c1c2dc22e":
            case "d42dfc22b0e9a77d0ee7063b306ac360":
            case "d8c79ad88973ba6eb48942c82981cb1e":
            case "4c143b4f585c7f3f7c06df609036acda":
            case "446da7d1e88a48a21858d89c63745d2c":
            case "725cd54c84bb9860b00d72808efa964e":
            case "5b44fdc35f5a42eeeb5c44d8aa9d0d93":
                return "28";
            default: return null;
        }
    }

    private String resolveFolderByShoePath(String shoePath, Long sanPhamId) {
        if (shoePath != null) {
            String s = shoePath.toLowerCase();

            // Step 0: MD5 Hash Fingerprint Lookup for ANY file from anhGiayColor or uploads directory
            try {
                String localRelPath = shoePath;
                if (localRelPath.contains("://")) {
                    int thirdSlash = localRelPath.indexOf('/', localRelPath.indexOf("://") + 3);
                    if (thirdSlash != -1) {
                        localRelPath = localRelPath.substring(thirdSlash);
                    }
                }
                localRelPath = java.net.URLDecoder.decode(localRelPath, java.nio.charset.StandardCharsets.UTF_8);

                String basePath = "E:/DATN_SU26/datnSu26_trienKhai";
                File candidateFile = new File(basePath + (localRelPath.startsWith("/") ? "" : "/") + localRelPath);
                if (!candidateFile.exists()) {
                    candidateFile = new File(basePath + "/backend" + (localRelPath.startsWith("/") ? "" : "/") + localRelPath);
                }

                if (candidateFile.exists() && candidateFile.isFile()) {
                    String hash = calculateFileMd5(candidateFile);
                    if (hash != null) {
                        String matchedFolder = getFolderByMd5Hash(hash);
                        if (matchedFolder != null) {
                            log.info("MD5 Fingerprint Match! File: {} -> Hash: {} -> Folder: {}", candidateFile.getAbsolutePath(), hash, matchedFolder);
                            return matchedFolder;
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("MD5 calculation error for {}: {}", shoePath, e.getMessage());
            }

            // 1. Explicit dataset folder path check (must strictly match thuGiay01..thuGiay28)
            if (s.contains("thugiay")) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("thugiay(\\d{2})", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(s);
                if (m.find()) return m.group(1);
            }

            // 2. Precise filename / keyword matching table
            if (s.contains("giay27") || s.contains("giay-27") || s.contains("27.webp") || s.contains("bitis_trang")) return "27";
            if (s.contains("giay28") || s.contains("giay-28") || s.contains("28.webp") || s.contains("bitis_den")) return "28";
            if (s.contains("speedcross") || s.contains("salomon") || s.contains("l47465300")) return "26";
            if (s.contains("air+force") || s.contains("air force") || s.contains("07+lv8") || s.contains("anhgiay01")) return "01";
            if (s.contains("japan_trang") || s.contains("kj2424") || s.contains("forum") || s.contains("anhgiay02")) return "02";
            if (s.contains("jabbar") || s.contains("jp6497") || s.contains("dame")) return "03";
            if (s.contains("agravic") || s.contains("js3534") || s.contains("ultraboost") || s.contains("pureboost") || s.contains("duramo") || s.contains("giay04")) return "04";
            if (s.contains("dropset") || s.contains("jq1444")) return "05";
            if (s.contains("freehiker") || s.contains("ki5163")) return "06";
            if (s.contains("giannis") || s.contains("freak") || s.contains("lebron") || s.contains("kd 15") || s.contains("flytrap")) return "07";
            if (s.contains("structure+26") || s.contains("pegasus 39") || s.contains("pegasus 40")) return "08";
            if (s.contains("metcon")) return "09";
            if (s.contains("acg+pegasus") || s.contains("pegasus trail")) return "10";
            if (s.contains("hsm011000xlc")) return "11";
            if (s.contains("hsm009300xld") || s.contains("hunter street") || s.contains("hunter")) return "12";
            if (s.contains("hsm003801xam") || s.contains("wildcross")) return "13";
            if (s.contains("hali-1") || s.contains("all-pro") || s.contains("curry")) return "14";
            
            // Puma PWR-NITRO exact color variant matching:
            if (s.contains("pwr-nitro") || s.contains("sqd-2")) {
                if (s.contains("(1)") || s.contains("green") || s.contains("chuối") || s.contains("xanh")) return "15"; // Lime Green
                if (s.contains("nữ") || s.contains("nu") || s.contains("trắng") || s.contains("white")) return "14"; // White/Light Grey Puma -> Folder 14
                return "17"; // Black
            }
            
            if (s.contains("homura") || s.contains("cali classic") || s.contains("puma lazy")) return "16";
            if (s.contains("flare-pro") || s.contains("flare pro")) return "18";
            if (s.contains("100256186")) return "19";
            if (s.contains("100263818")) return "20";
            if (s.contains("100000317")) return "21";
            if (s.contains("100262811") || s.contains("nano x")) return "22";
            if (s.contains("100229391")) return "23";
            if (s.contains("aero-glide")) return "24";
            if (s.contains("vanilla-ice")) return "25";
        }

        // 3. Fallback map by sanPhamId
        if (sanPhamId != null && sanPhamId > 0) {
            int id = sanPhamId.intValue();
            switch (id) {
                case 1: return "01"; case 2: return "04"; case 3: return "16"; case 4: return "27"; case 5: return "08";
                case 6: return "10"; case 7: return "26"; case 8: return "09"; case 9: return "22"; case 10: return "08";
                case 11: return "04"; case 12: return "10"; case 13: return "26"; case 14: return "22"; case 15: return "07";
                case 16: return "04"; case 17: return "03"; case 18: return "07"; case 19: return "14"; case 20: return "07";
                case 21: return "02"; case 22: return "01"; case 23: return "28"; case 24: return "16"; case 25: return "01";
                case 26: return "02"; case 27: return "27"; case 28: return "28"; case 29: return "17"; case 30: return "05";
                case 31: return "27"; case 34: return "28"; case 36: return "28"; case 37: return "28";
            }
        }
        return "01";
    }

    private AiTryOnResponse generateMockPrediction(Long sanPhamId, String shoeImageUrl, String modelPoseImageUrl) {
        String mockId = "mock-" + UUID.randomUUID().toString();
        String outputImageUrl = null;
        String maBoThu = null;
        String tenBoThu = null;

        // Clean image paths
        String cleanModelPath = modelPoseImageUrl;
        if (cleanModelPath != null && cleanModelPath.contains("/thuGiayModelGeminiAI/")) {
            cleanModelPath = cleanModelPath.substring(cleanModelPath.indexOf("/thuGiayModelGeminiAI/"));
        }
        String cleanShoePath = shoeImageUrl;
        if (cleanShoePath != null && cleanShoePath.contains("/thuGiayModelGeminiAI/")) {
            cleanShoePath = cleanShoePath.substring(cleanShoePath.indexOf("/thuGiayModelGeminiAI/"));
        }

        // 1. Determine target pose number (01..06)
        String poseNum = "01";
        if (cleanModelPath != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("model0?([1-6])", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(cleanModelPath);
            if (m.find()) {
                poseNum = String.format("%02d", Integer.parseInt(m.group(1)));
            } else {
                m = java.util.regex.Pattern.compile("tong0?([1-6])", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(cleanModelPath);
                if (m.find()) {
                    poseNum = String.format("%02d", Integer.parseInt(m.group(1)));
                }
            }
        }

        // 2. Resolve dataset folder number (01..26)
        String folderNum = resolveFolderByShoePath(shoeImageUrl, sanPhamId);
        if ("01".equals(folderNum) && cleanShoePath != null) {
            String resolvedFromClean = resolveFolderByShoePath(cleanShoePath, sanPhamId);
            if (!"01".equals(resolvedFromClean)) {
                folderNum = resolvedFromClean;
            }
        }

        // 3. Directly locate exact matching result file in thuGiayModelGeminiAI/thuGiay{folderNum}/tong{poseNum}/
        String basePath = "E:/DATN_SU26/datnSu26_trienKhai/thuGiayModelGeminiAI";
        File tongDir = new File(basePath + "/thuGiay" + folderNum + "/tong" + poseNum);
        if (tongDir.exists() && tongDir.isDirectory()) {
            File[] files = tongDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    String name = f.getName().toLowerCase();
                    if (name.startsWith("ketqua") || name.startsWith("anhketqua") || name.startsWith("tong")) {
                        outputImageUrl = "/thuGiayModelGeminiAI/thuGiay" + folderNum + "/tong" + poseNum + "/" + f.getName();
                        break;
                    }
                }
            }
        }

        // Fallback if not found on disk
        if (outputImageUrl == null) {
            outputImageUrl = "/thuGiayModelGeminiAI/thuGiay" + folderNum + "/tong" + poseNum + "/ketQua" + poseNum + ".png";
        }

        // Metadata assignment
        String compositeKey = "TRYON_SP_" + (sanPhamId != null ? sanPhamId : folderNum) + "_" + poseNum;
        Optional<BoThuGiayAi> directMatch = boThuGiayAiRepository.findByMaBoThu(compositeKey);
        if (directMatch.isPresent()) {
            maBoThu = directMatch.get().getMaBoThu();
            tenBoThu = directMatch.get().getTenBoThu();
        } else {
            maBoThu = compositeKey;
            tenBoThu = "Bộ Thử AI Giày - Pose " + poseNum;
        }

        log.info("1-to-1 Deterministic TryOn Matched. Shoe: {}, ModelPose: {}, Folder: {}, Pose: {}, Output: {}", 
                 shoeImageUrl, modelPoseImageUrl, folderNum, poseNum, outputImageUrl);

        // 5. Default fallback if still null
        if (outputImageUrl == null) {
            outputImageUrl = "/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png";
        }

        if (tenBoThu == null) {
            String poseName = switch (poseNum) {
                case "02" -> "Dáng Ngồi Cạnh Ô Tô";
                case "03" -> "Dáng Tập Gym";
                case "04" -> "Dáng Đi Bộ";
                case "05" -> "Dáng Thể Thao";
                case "06" -> "Dáng Ngồi Ghế";
                default -> "Dáng Đứng";
            };
            tenBoThu = "Bộ thử Gemini " + folderNum + " - " + poseName;
        }

        MockPrediction prediction = new MockPrediction(mockId, outputImageUrl, null);
        mockPredictions.put(mockId, prediction);

        log.info("Initialized 1-to-1 deterministic AI try-on result. ID: {}, Folder: {}, Pose: {}, Output: {}", mockId, folderNum, poseNum, outputImageUrl);

        return AiTryOnResponse.builder()
                .predictionId(mockId)
                .status("starting")
                .outputImageUrl(outputImageUrl)
                .maBoThu(maBoThu)
                .tenBoThu(tenBoThu)
                .sanPhamId(sanPhamId)
                .message("Khởi động chế độ AI thử giày mượt mà thành công.")
                .build();
    }
}
