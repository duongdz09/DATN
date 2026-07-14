package com.titanium.shoeshop.service;

import com.titanium.shoeshop.entity.HoaDon;

public interface EmailService {
    void sendOrderConfirmationEmail(HoaDon order);
    void sendOrderStatusUpdateEmail(HoaDon order, Integer oldStatus, Integer newStatus);
}
