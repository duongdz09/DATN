package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.AttributeResponse;
import com.titanium.shoeshop.service.AttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/attributes")
public class AttributeController {

    private final AttributeService attributeService;

    @GetMapping
    public ResponseEntity<AttributeResponse> getAttributes() {
        return ResponseEntity.ok(attributeService.getProductAttributes());
    }
}
