package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.service.ProductStreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ProductStreamController {

    private final ProductStreamService productStreamService;

    @GetMapping(value = "/products/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamProducts() {
        return productStreamService.createEmitter();
    }
}
