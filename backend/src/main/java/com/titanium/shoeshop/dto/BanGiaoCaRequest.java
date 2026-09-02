package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanGiaoCaRequest {
    private Long idCaLamViec;
    private BigDecimal tienCuoiCaThucTe;
    private Long idNhanVienNhanCa;
    private String ghiChuBanGiao;
}
