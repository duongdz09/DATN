package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamChiTietResponse {
    private Long id;
    private String maSku;
    private Integer idKichCo;
    private Integer giaTriKichCo;
    private Integer idMauSac;
    private String tenMauSac;
    private String maHexMauSac;
    private BigDecimal giaBan;
    private BigDecimal giaNiemYet;
    private BigDecimal giaNhap;
    private Integer soLuongTon;
    private Integer soLuongTonThucTe;
    private Integer soLuongTamGiu;
    private Integer soLuongKhaDung;
    private Integer mucTonKhoToiThieu;

    // Promotion Linkage Fields
    private String tenChienDich;
    private Long idChienDich;
    private Integer phanTramGiam;
}
