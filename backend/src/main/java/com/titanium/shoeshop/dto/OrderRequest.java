package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String email;
    private String paymentMethod;
    private String note;
    private Long customerUserId; // optional (guest checkouts)
    private Long staffUserId; // optional (POS checkout cashier)
    private Integer status; // optional
    private String voucherCode; // optional
    private java.math.BigDecimal manualDiscount; // optional
    private java.math.BigDecimal shippingFee; // optional

    @NotEmpty(message = "Đơn hàng phải có ít nhất 1 sản phẩm")
    private List<OrderDetailRequest> orderDetails;
}
