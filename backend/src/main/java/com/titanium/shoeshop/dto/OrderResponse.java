package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private Long id;
    private String orderCode;
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String email;
    private LocalDateTime createdDate;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private Integer status;
    private String note;
    private String customerUsername;
    private String staffName;
    private String staffCode;
    private String voucherCode;
    private BigDecimal voucherGiaTriGiam;
    private Integer voucherLoaiVoucher;
    private BigDecimal tienGiamGia;
    private String hangThanhVien;
    private BigDecimal tienGiamGiaThanhVien;
    private BigDecimal phiShip;
    private List<OrderDetailResponse> orderDetails;
}
