package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public interface OrderService {
    public Page<OrderResponse> getOrders(String keyword, Integer status, String paymentMethod, String orderType, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    public java.util.Map<String, Long> getStatusCounts(String keyword, String orderType, LocalDateTime startDate, LocalDateTime endDate);

    public OrderResponse getOrderById(Long id);

    public OrderResponse createOrder(OrderRequest request);

    public OrderResponse updateOrderStatus(Long id, Integer newStatus);

    public OrderResponse updateOrderPaymentMethod(Long id, String paymentMethod);

    public List<OrderResponse> getGuestOrders(String email, String orderCode);
}
