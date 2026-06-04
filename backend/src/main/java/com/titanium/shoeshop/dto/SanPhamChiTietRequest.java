package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamChiTietRequest {
    private Long id;
    private String maSku;
    private Integer idKichCo;
    private Integer idMauSac;
    private BigDecimal giaBan;
    private BigDecimal giaNiemYet;
    private BigDecimal giaNhap;
    private Integer soLuongTon;
    private Integer mucTonKhoToiThieu;
}
