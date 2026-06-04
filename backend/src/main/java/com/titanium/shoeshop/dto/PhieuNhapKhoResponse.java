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
public class PhieuNhapKhoResponse {
    private Long id;
    private String maPhieuNhap;
    private Long supplierId;
    private String supplierName;
    private LocalDateTime importDate;
    private BigDecimal totalAmount;
    private Integer status; // 0: Chờ nhập kho, 1: Đã nhập kho, 2: Hủy bỏ
    private String note;
    private String staffName;
    private List<PhieuNhapKhoChiTietResponse> details;
}
