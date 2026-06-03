package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopProductDTO {
    private Long productId;
    private String productName;
    private String brandName;
    private Long quantitySold;
    private Double revenue;
}
