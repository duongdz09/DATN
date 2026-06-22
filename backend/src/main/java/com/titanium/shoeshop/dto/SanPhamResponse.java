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
    private String maSanPham;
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
    private String gioiTinh;
    private List<HinhAnhResponse> hinhAnhList;
    private List<SanPhamChiTietResponse> bienTheList;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HinhAnhResponse {
        private Long id;
        private String duongDanAnh;
        private Boolean laAnhChinh;
        private Integer thuTuHienThi;
        private Integer idMauSac;
    }
}
