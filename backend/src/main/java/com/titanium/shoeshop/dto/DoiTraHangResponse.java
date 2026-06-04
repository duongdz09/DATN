package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoiTraHangResponse {

    private Long id;
    private String maYeuCau;
    private Long orderId;
    private String orderCode;
    private String customerName;
    private String customerPhone;
    private Long orderDetailId;
    private String productName;
    private String sku;
    private Integer size;
    private String color;
    private Integer quantity;
    private BigDecimal unitPrice;
    private Integer requestType; // 0: Trả hàng, 1: Đổi hàng
    private String reason;
    private LocalDateTime createdDate;
    private LocalDateTime processedDate;
    private Integer status; // 0: Chờ xử lý, 1: Đang xử lý, 2: Đã hoàn thành, 3: Từ chối
    
    // Thông tin biến thể mới nếu là đổi hàng (requestType = 1)
    private Long newProductVariantId;
    private String newProductName;
    private String newSku;
    private Integer newSize;
    private String newColor;
    private BigDecimal newUnitPrice;

    private BigDecimal phiDoiTra;
    private BigDecimal tienHoanTra;
    private String note;
    private String staffName;
}
