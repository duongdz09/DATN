package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.OrderRequest;
import com.titanium.shoeshop.dto.OrderResponse;
import com.titanium.shoeshop.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String paymentMethod,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<OrderResponse> response = orderService.getOrders(keyword, status, paymentMethod, orderType, startDate, endDate, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status-counts")
    public ResponseEntity<Map<String, Long>> getStatusCounts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime endDate) {
        return ResponseEntity.ok(orderService.getStatusCounts(keyword, orderType, startDate, endDate));
    }

    @GetMapping("/guest-track")
    public ResponseEntity<java.util.List<OrderResponse>> getGuestOrders(
            @RequestParam String email,
            @RequestParam(required = false) String orderCode) {
        return ResponseEntity.ok(orderService.getGuestOrders(email, orderCode));
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> payload) {
        
        Integer status = payload.get("status");
        if (status == null) {
            throw new IllegalArgumentException("Thiếu trạng thái cập nhật (status)");
        }
        OrderResponse response = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/payment-method")
    public ResponseEntity<OrderResponse> updateOrderPaymentMethod(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        
        String paymentMethod = payload.get("paymentMethod");
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Thiếu phương thức thanh toán (paymentMethod)");
        }
        OrderResponse response = orderService.updateOrderPaymentMethod(id, paymentMethod);
        return ResponseEntity.ok(response);
    }
}
