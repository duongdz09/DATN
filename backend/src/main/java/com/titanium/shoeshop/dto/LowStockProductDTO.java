package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LowStockProductDTO {
    private Long variantId;
    private String sku;
    private String productName;
    private Integer size;
    private String color;
    private Integer stock;
    private Integer minStock;
}
