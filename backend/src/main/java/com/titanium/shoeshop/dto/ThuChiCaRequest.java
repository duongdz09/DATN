package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThuChiCaRequest {
    private Long idCaLamViec;
    private Integer loaiGiaoDich; // 1: Thu phát sinh, 2: Chi phát sinh
    private BigDecimal soTien;
    private String lyDo;
    private String nguoiTao;
}
