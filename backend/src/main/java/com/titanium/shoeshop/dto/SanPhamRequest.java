package com.titanium.shoeshop.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamRequest {
    private String tenSanPham;
    private String maSanPham;
    private Long idThuongHieu;
    private Long idDanhMuc;
    private Integer idDeGiay;
    private Integer idChatLieu;
    private Integer idCoGiay;
    private String moTaChiTiet;
    private Integer khoiLuongGram;
    private String tieuDeSeo;
    private String moTaSeo;
    private Byte trangThai;
    private String gioiTinh;
    private List<HinhAnhRequest> hinhAnhList;
    private List<SanPhamChiTietRequest> bienTheList;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HinhAnhRequest {
        private String duongDanAnh;
        private Integer idMauSac;
    }
}
