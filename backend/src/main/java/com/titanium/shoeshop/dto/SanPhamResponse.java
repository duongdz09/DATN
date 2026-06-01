package com.titanium.shoeshop.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamResponse {
    private Long id;
    private String tenSanPham;
    private String duongDanTinh;
    private Long idThuongHieu;
    private String tenThuongHieu;
    private Long idDanhMuc;
    private String tenDanhMuc;
    private Integer idDeGiay;
    private String tenDeGiay;
    private Integer idChatLieu;
    private String tenChatLieu;
    private Integer idCoGiay;
    private String tenCoGiay;
    private String moTaChiTiet;
    private Integer khoiLuongGram;
    private String tieuDeSeo;
    private String moTaSeo;
    private Byte trangThai;
    private List<String> hinhAnhList;
    private List<SanPhamChiTietResponse> bienTheList;
}
