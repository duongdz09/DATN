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
    private String tenDangNhap;
    private String email;
    private String hoTen;
    private String soDienThoai;
    private String anhDaiDien;
    private Boolean trangThaiHoatDong;
    private LocalDateTime ngayTao;
}
