package com.titanium.shoeshop.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface VoucherStreamService {
    SseEmitter createEmitter();
    void broadcastChange();
}
