package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhieuNhapKhoRequest {

    @NotNull(message = "ID nhà cung cấp không được để trống")
    private Long supplierId;

    private String note;

    private Long staffUserId;

    @NotNull(message = "Trạng thái không được để trống")
    private Integer status; // 0: Chờ nhập kho, 1: Đã nhập kho

    @NotEmpty(message = "Chi tiết phiếu nhập không được để trống")
    private List<PhieuNhapKhoChiTietRequest> importDetails;
}
