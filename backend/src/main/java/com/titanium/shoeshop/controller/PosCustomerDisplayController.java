package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.service.PosCustomerDisplayService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collections;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pos/customer-display")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class PosCustomerDisplayController {

    private final PosCustomerDisplayService posCustomerDisplayService;

    private void applyCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.isEmpty()) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
        } else {
            response.setHeader("Access-Control-Allow-Origin", "*");
        }
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPosDisplay(HttpServletRequest request, HttpServletResponse response) {
        applyCorsHeaders(request, response);
        response.setHeader("Cache-Control", "no-cache");
        return posCustomerDisplayService.createEmitter();
    }

    @RequestMapping(value = "/**", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> handleOptions(HttpServletRequest request, HttpServletResponse response) {
        applyCorsHeaders(request, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update")
    public ResponseEntity<Void> updatePosDisplay(@RequestBody Object payload, HttpServletRequest request, HttpServletResponse response) {
        applyCorsHeaders(request, response);
        posCustomerDisplayService.broadcastDisplayState(payload);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/latest")
    public ResponseEntity<Object> getLatestPosDisplay(HttpServletRequest request, HttpServletResponse response) {
        applyCorsHeaders(request, response);
        Object latest = posCustomerDisplayService.getLatestState();
        if (latest == null) {
            return ResponseEntity.ok(Collections.emptyMap());
        }
        return ResponseEntity.ok(latest);
    }
}
