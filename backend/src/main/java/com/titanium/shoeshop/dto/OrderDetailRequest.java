package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetailRequest {
    @NotNull(message = "ID sản phẩm chi tiết không được để trống")
    private Long productVariantId;

    @NotNull(message = "Số lượng mua không được để trống")
    private Integer quantity;
}
