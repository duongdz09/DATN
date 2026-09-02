package com.titanium.shoeshop.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface PosCustomerDisplayService {
    SseEmitter createEmitter();
    void broadcastDisplayState(Object payload);
    Object getLatestState();
}
