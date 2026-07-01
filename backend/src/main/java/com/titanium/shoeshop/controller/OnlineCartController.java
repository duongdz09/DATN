package com.titanium.shoeshop.controller;

import lombok.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

@RestController
@RequestMapping("/api/online-cart")
@CrossOrigin(originPatterns = "*", allowCredentials = "true", allowedHeaders = "*")
public class OnlineCartController {

    private static final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    // sessionReservations maps: sessionId -> (variantId -> reservedQuantity)
    private static final Map<String, Map<Long, Integer>> sessionReservations = new ConcurrentHashMap<>();
    
    // emitters tracks all active SSE connections
    private static final List<SessionEmitter> emitters = new CopyOnWriteArrayList<>();
    
    // cleanupTasks maps: sessionId -> ScheduledFuture for pending session release
    private static final Map<String, ScheduledFuture<?>> cleanupTasks = new ConcurrentHashMap<>();
    
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @jakarta.annotation.PostConstruct
    public void initHeartbeat() {
        scheduler.scheduleAtFixedRate(() -> {
            List<SessionEmitter> failedEmitters = new ArrayList<>();
            for (SessionEmitter se : emitters) {
                try {
                    se.getEmitter().send(SseEmitter.event().comment("heartbeat"));
                } catch (Exception e) {
                    failedEmitters.add(se);
                }
            }
            for (SessionEmitter failed : failedEmitters) {
                handleDisconnect(failed);
            }
        }, 15, 15, java.util.concurrent.TimeUnit.SECONDS);
    }

    @Data
    @AllArgsConstructor
    private static class SessionEmitter {
        private String sessionId;
        private SseEmitter emitter;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReservationRequest {
        private String sessionId;
        private Long variantId;
        private Integer quantity;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReleaseRequest {
        private String sessionId;
        private Long variantId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReleaseSessionRequest {
        private String sessionId;
    }

    @Getter
    @Builder
    public static class StockUpdateEvent {
        private Long variantId;
        private Integer totalReserved;
    }

    // Connect to the stock SSE stream
    @GetMapping(value = "/stock-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamStock(@RequestParam String sessionId) {
        // Create an emitter with a 30-minute timeout
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        
        // Cancel any pending reservation release task for this session (reconnection / new tab)
        ScheduledFuture<?> pendingTask = cleanupTasks.remove(sessionId);
        if (pendingTask != null) {
            pendingTask.cancel(false);
        }

        SessionEmitter sessionEmitter = new SessionEmitter(sessionId, emitter);
        emitters.add(sessionEmitter);

        // Clean up when finished or timed out
        emitter.onCompletion(() -> handleDisconnect(sessionEmitter));
        emitter.onTimeout(() -> handleDisconnect(sessionEmitter));
        emitter.onError((ex) -> handleDisconnect(sessionEmitter));

        // Immediately send the current global reservation counts to this new connection
        try {
            Map<Long, Integer> totalReservedMap = calculateAllTotalReservations();
            String json = objectMapper.writeValueAsString(totalReservedMap);
            emitter.send(SseEmitter.event().name("initial-state").data(json));
        } catch (IOException e) {
            handleDisconnect(sessionEmitter);
        }

        return emitter;
    }

    // Reserve stock when added to cart
    @PostMapping("/reserve")
    public Map<String, Object> reserve(@RequestBody ReservationRequest request) {
        if (request.getSessionId() == null || request.getVariantId() == null || request.getQuantity() == null) {
            return Map.of("success", false, "message", "Invalid parameters");
        }

        Map<Long, Integer> sessionCart = sessionReservations.computeIfAbsent(
                request.getSessionId(), k -> new ConcurrentHashMap<>());
        sessionCart.put(request.getVariantId(), request.getQuantity());

        int totalReserved = calculateTotalReserved(request.getVariantId());
        broadcastStockUpdate(request.getVariantId(), totalReserved);

        return Map.of("success", true, "totalReserved", totalReserved);
    }

    // Release stock for a specific variant (removed from cart)
    @PostMapping("/release")
    public Map<String, Object> release(@RequestBody ReleaseRequest request) {
        if (request.getSessionId() == null || request.getVariantId() == null) {
            return Map.of("success", false, "message", "Invalid parameters");
        }

        Map<Long, Integer> sessionCart = sessionReservations.get(request.getSessionId());
        if (sessionCart != null) {
            sessionCart.remove(request.getVariantId());
            if (sessionCart.isEmpty()) {
                sessionReservations.remove(request.getSessionId());
            }
        }

        int totalReserved = calculateTotalReserved(request.getVariantId());
        broadcastStockUpdate(request.getVariantId(), totalReserved);

        return Map.of("success", true, "totalReserved", totalReserved);
    }

    // Release entire session (checkout or checkout cancel or session closed)
    @PostMapping("/release-session")
    public Map<String, Object> releaseSession(@RequestBody ReleaseSessionRequest request) {
        if (request.getSessionId() == null) {
            return Map.of("success", false, "message", "Invalid parameters");
        }
        performSessionRelease(request.getSessionId());
        return Map.of("success", true);
    }

    private void handleDisconnect(SessionEmitter se) {
        emitters.remove(se);
        
        // Check if there are other open emitters for this same session ID (e.g. multiple tabs)
        boolean hasRemainingConnections = false;
        for (SessionEmitter active : emitters) {
            if (active.getSessionId().equals(se.getSessionId())) {
                hasRemainingConnections = true;
                break;
            }
        }

        // If no active connections remain for this session, schedule reservation cleanup after 2 minutes
        if (!hasRemainingConnections && sessionReservations.containsKey(se.getSessionId())) {
            ScheduledFuture<?> task = scheduler.schedule(() -> {
                cleanupTasks.remove(se.getSessionId());
                performSessionRelease(se.getSessionId());
            }, 2, TimeUnit.MINUTES);
            cleanupTasks.put(se.getSessionId(), task);
        }
    }

    private void performSessionRelease(String sessionId) {
        Map<Long, Integer> sessionCart = sessionReservations.remove(sessionId);
        if (sessionCart != null) {
            for (Long variantId : sessionCart.keySet()) {
                int totalReserved = calculateTotalReserved(variantId);
                broadcastStockUpdate(variantId, totalReserved);
            }
        }
    }

    private int calculateTotalReserved(Long variantId) {
        return sessionReservations.values().stream()
                .mapToInt(cart -> cart.getOrDefault(variantId, 0))
                .sum();
    }

    private Map<Long, Integer> calculateAllTotalReservations() {
        Map<Long, Integer> map = new HashMap<>();
        for (Map<Long, Integer> cart : sessionReservations.values()) {
            for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
                map.put(entry.getKey(), map.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
        return map;
    }

    private void broadcastStockUpdate(Long variantId, int totalReserved) {
        StockUpdateEvent event = StockUpdateEvent.builder()
                .variantId(variantId)
                .totalReserved(totalReserved)
                .build();

        try {
            String json = objectMapper.writeValueAsString(event);
            List<SessionEmitter> failedEmitters = new ArrayList<>();
            for (SessionEmitter se : emitters) {
                try {
                    se.getEmitter().send(SseEmitter.event()
                            .name("stock-update")
                            .data(json));
                } catch (Exception e) {
                    failedEmitters.add(se);
                }
            }

            // Clean up any failed connections detected during write
            for (SessionEmitter failed : failedEmitters) {
                handleDisconnect(failed);
            }
        } catch (Exception e) {
            // Ignore serialization error
        }
    }
}
