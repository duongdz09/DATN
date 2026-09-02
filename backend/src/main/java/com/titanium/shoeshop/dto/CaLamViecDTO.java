package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaLamViecDTO {
    private Long id;
    private String maCa;
    private Long idNhanVien;
    private String tenNhanVien;
    private LocalDateTime thoiGianMo;
    private LocalDateTime thoiGianDong;
    private BigDecimal tienDauCa;
    private BigDecimal doanhThuTienMat;
    private BigDecimal doanhThuChuyenKhoan;
    private BigDecimal tongThuKhac;
    private BigDecimal tongChiTrongCa;
    private BigDecimal tienCuoiCaHeThong;
    private BigDecimal tienCuoiCaThucTe;
    private BigDecimal chenhLech;
    private Integer tongSoHoaDon;
    private Integer tongSoSanPhamDaBan;
    private BigDecimal tongDoanhThuCa;
    private String ghiChuMoCa;
    private String ghiChuBanGiao;
    private Integer trangThai;
    private Integer buocBanGiao;
    private Long idNhanVienNhanCa;
    private String tenNhanVienNhanCa;
}
