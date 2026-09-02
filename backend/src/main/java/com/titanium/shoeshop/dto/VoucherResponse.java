package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherResponse {
    private Long id;
    private String maVoucher;
    private String tenVoucher;
    private Integer loaiVoucher; // 0: Phần trăm (%), 1: Tiền mặt (VND)
    private BigDecimal giaTriGiam;
    private BigDecimal giaTriGiamToiDa;
    private BigDecimal donToiThieu;
    private Integer soLuong;
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
    private Integer trangThai; // 1: Active, 0: Disabled
    private String hangThanhVienApDung;
}
