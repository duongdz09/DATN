package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.VoucherStreamService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class VoucherStreamServiceImpl implements VoucherStreamService {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @PostConstruct
    public void initHeartbeat() {
        scheduler.scheduleAtFixedRate(() -> {
            List<SseEmitter> failedEmitters = new ArrayList<>();
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().comment("heartbeat"));
                } catch (Exception e) {
                    failedEmitters.add(emitter);
                }
            }
            emitters.removeAll(failedEmitters);
        }, 15, 15, TimeUnit.SECONDS);
    }

    @Override
    public SseEmitter createEmitter() {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L); // 30 minutes
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((ex) -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("Voucher stream connected"));
        } catch (IOException e) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    @Override
    public void broadcastChange() {
        List<SseEmitter> failedEmitters = new ArrayList<>();
        String json = "{\"type\":\"VOUCHER_CHANGED\",\"timestamp\":" + System.currentTimeMillis() + "}";
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("voucher-update")
                        .data(json));
            } catch (Exception e) {
                failedEmitters.add(emitter);
            }
        }
        emitters.removeAll(failedEmitters);
    }
}
