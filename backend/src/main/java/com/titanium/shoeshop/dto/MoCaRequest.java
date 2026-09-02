package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MoCaRequest {
    private Long idNhanVien;
    private BigDecimal tienDauCa;
    private String ghiChuMoCa;
}
