package com.titanium.shoeshop.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.titanium.shoeshop.service.PosCustomerDisplayService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class PosCustomerDisplayServiceImpl implements PosCustomerDisplayService {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile Object latestPayload = null;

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
        SseEmitter emitter = new SseEmitter(60 * 60 * 1000L); // 60 minutes
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((ex) -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("POS Customer Display stream connected"));
            if (latestPayload != null) {
                String jsonStr = objectMapper.writeValueAsString(latestPayload);
                emitter.send(SseEmitter.event().name("pos-display-update").data(jsonStr));
            }
        } catch (Exception e) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    @Override
    public void broadcastDisplayState(Object payload) {
        this.latestPayload = payload;
        List<SseEmitter> failedEmitters = new ArrayList<>();
        String jsonStr = "";
        try {
            jsonStr = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            jsonStr = payload != null ? payload.toString() : "{}";
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("pos-display-update")
                        .data(jsonStr));
            } catch (Exception e) {
                failedEmitters.add(emitter);
            }
        }
        emitters.removeAll(failedEmitters);
    }

    @Override
    public Object getLatestState() {
        return latestPayload;
    }
}
