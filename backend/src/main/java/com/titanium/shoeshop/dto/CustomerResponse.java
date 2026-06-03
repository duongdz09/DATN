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
    private Integer diemTichLuy;
    private String hangThanhVien;
    private Boolean trangThaiHoatDong;
    private LocalDateTime ngayTao;
}
