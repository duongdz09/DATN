package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhapKhoChiTietRequest {

    @NotNull(message = "ID sản phẩm chi tiết không được để trống")
    private Long productVariantId;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Min(value = 1, message = "Số lượng nhập phải lớn hơn hoặc bằng 1")
    private Integer quantity;

    @NotNull(message = "Đơn giá nhập không được để trống")
    @Min(value = 0, message = "Đơn giá nhập phải lớn hơn hoặc bằng 0")
    private BigDecimal unitPrice;
}
