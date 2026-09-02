package com.titanium.shoeshop.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponse {
    private Long id;
    private String tenDangNhap;
    private String email;
    private String hoTen;
    private String soDienThoai;
    private String anhDaiDien;
    private String diaChiMacDinh;
    private Integer diemTichLuy;
    private String hangThanhVien;
    private Boolean trangThaiHoatDong;
    private LocalDateTime ngayTao;
    private java.util.List<DiaChiKhachHangDTO> danhSachDiaChi;

    // Membership & Loyalty Tiering Analytics
    private java.math.BigDecimal tongChiTieu;
    private Integer soDonHang;
    private LocalDateTime ngayMuaGanNhat;
    private Long soNgayChuaMua;
    private LocalDateTime hanDuyTriHang;
    private Boolean canhBaoGiamHang;
    private java.math.BigDecimal tienCanDeLenHang;
    private Integer donCanDeLenHang;
    private String hangTiepTheo;
    private Double tiLeTienTrinh;
    private String chietKhauHang;
}
