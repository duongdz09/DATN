package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopCustomerDTO {
    private Long id;
    private String hoTen;
    private String tenDangNhap;
    private String email;
    private String soDienThoai;
    private String anhDaiDien;
    private String hangThanhVien;
    private Double totalSpent;
    private Long orderCount;
}
