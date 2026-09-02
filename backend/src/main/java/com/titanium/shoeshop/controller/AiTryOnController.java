package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.AiModelPose;
import com.titanium.shoeshop.dto.AiTryOnRequest;
import com.titanium.shoeshop.dto.AiTryOnResponse;
import com.titanium.shoeshop.service.AiTryOnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.titanium.shoeshop.entity.BoThuGiayAi;

@RestController
@RequestMapping("/api/customer/ai-try-on")
@RequiredArgsConstructor
public class AiTryOnController {

    private final AiTryOnService aiTryOnService;

    @GetMapping("/models")
    public ResponseEntity<List<AiModelPose>> getModels() {
        return ResponseEntity.ok(aiTryOnService.getActiveModels());
    }

    @GetMapping("/sets")
    public ResponseEntity<List<BoThuGiayAi>> getSets(@RequestParam(required = false) Long sanPhamId) {
        return ResponseEntity.ok(aiTryOnService.getTryOnSetsForProduct(sanPhamId));
    }

    @PostMapping("/generate")
    public ResponseEntity<AiTryOnResponse> generate(@RequestBody AiTryOnRequest request) {
        AiTryOnResponse response = aiTryOnService.generateTryOn(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{predictionId}")
    public ResponseEntity<AiTryOnResponse> checkStatus(@PathVariable String predictionId) {
        AiTryOnResponse response = aiTryOnService.checkStatus(predictionId);
        return ResponseEntity.ok(response);
    }
}
