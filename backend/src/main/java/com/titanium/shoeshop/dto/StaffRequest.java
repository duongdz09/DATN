package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffRequest {

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập phải dài từ 3 đến 50 ký tự")
    private String tenDangNhap;

    private String matKhau;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @NotBlank(message = "Họ tên không được để trống")
    private String hoTen;

    private String soDienThoai;

    private String anhDaiDien;

    private String vaiTro;

    @Builder.Default
    private Boolean trangThaiHoatDong = true;
}
