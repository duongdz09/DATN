package com.titanium.shoeshop.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ProductStreamService {
    SseEmitter createEmitter();
    void broadcastChange();
}
