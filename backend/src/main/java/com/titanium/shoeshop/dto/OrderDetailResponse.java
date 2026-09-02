package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetailResponse {
    private Long id;
    private Long productId;
    private Long productVariantId;
    private String sku;
    private String productName;
    private Integer size;
    private String color;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subTotal;
    private BigDecimal giaNiemYet;
    private String imageUrl;
}
