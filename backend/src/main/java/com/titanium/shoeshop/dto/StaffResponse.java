package com.titanium.shoeshop.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffResponse {
    private Long id;
    private String maNV;
    private String tenDangNhap;
    private String email;
    private String hoTen;
    private String soDienThoai;
    private String anhDaiDien;
    private String gioiTinh;
    private String diaChi;
    private String vaiTro;
    private Boolean trangThaiHoatDong;
    private LocalDateTime ngayTao;
}
