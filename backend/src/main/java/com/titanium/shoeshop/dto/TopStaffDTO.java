package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopStaffDTO {
    private Long id;
    private String maNV;
    private String hoTen;
    private String tenDangNhap;
    private String email;
    private String soDienThoai;
    private String anhDaiDien;
    private Double totalRevenue;
    private Long salesCount;
}
