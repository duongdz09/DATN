package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.AiModelPose;
import com.titanium.shoeshop.dto.AiTryOnRequest;
import com.titanium.shoeshop.dto.AiTryOnResponse;
import com.titanium.shoeshop.service.AiTryOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/ai-try-on")
@RequiredArgsConstructor
public class AiTryOnController {

    private final AiTryOnService aiTryOnService;

    @GetMapping("/models")
    public ResponseEntity<List<AiModelPose>> getModels() {
        return ResponseEntity.ok(aiTryOnService.getActiveModels());
    }

    @PostMapping("/generate")
    public ResponseEntity<AiTryOnResponse> generate(@RequestBody AiTryOnRequest request) {
        AiTryOnResponse response = aiTryOnService.generateTryOn(
                request.getShoeImageUrl(),
                request.getModelPoseImageUrl()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{predictionId}")
    public ResponseEntity<AiTryOnResponse> checkStatus(@PathVariable String predictionId) {
        AiTryOnResponse response = aiTryOnService.checkStatus(predictionId);
        return ResponseEntity.ok(response);
    }
}
