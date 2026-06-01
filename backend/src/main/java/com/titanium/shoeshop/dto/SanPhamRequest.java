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
    private List<String> hinhAnhList;
    private List<SanPhamChiTietRequest> bienTheList;
}
