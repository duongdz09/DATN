package com.titanium.shoeshop.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@RestController
@RequestMapping({"/api/images", "/api/upload"})
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class UploadController {

    @Value("${app.upload-dir:uploads/images}")
    private String uploadDir;

    @PostMapping({"/upload", ""})
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "File rỗng"));
            }

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            Path path = Paths.get(uploadDir, filename);
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            String relativeUrl = "/uploads/images/" + filename;
            Map<String, Object> response = new HashMap<>();
            response.put("url", relativeUrl);
            response.put("fullUrl", "http://localhost:8080" + relativeUrl);
            response.put("filename", filename);
            response.put("originalName", originalFilename);
            response.put("size", file.getSize());

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Lỗi khi tải file: " + e.getMessage()));
        }
    }

    @PostMapping("/upload-multiple")
    public ResponseEntity<?> uploadMultipleImages(@RequestParam("files") MultipartFile[] files) {
        try {
            if (files == null || files.length == 0) {
                return ResponseEntity.badRequest().body(Map.of("message", "Không có file nào được gửi"));
            }

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            List<String> urls = new ArrayList<>();
            List<Map<String, Object>> items = new ArrayList<>();

            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;

                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String filename = UUID.randomUUID().toString() + extension;

                Path path = Paths.get(uploadDir, filename);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                String relativeUrl = "/uploads/images/" + filename;
                urls.add(relativeUrl);

                Map<String, Object> item = new HashMap<>();
                item.put("url", relativeUrl);
                item.put("fullUrl", "http://localhost:8080" + relativeUrl);
                item.put("filename", filename);
                item.put("originalName", originalFilename);
                items.add(item);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("urls", urls);
            response.put("items", items);
            response.put("count", urls.size());

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Lỗi khi tải các file: " + e.getMessage()));
        }
    }
}
