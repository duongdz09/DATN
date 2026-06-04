package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCapRequest {

    @NotBlank(message = "Mã nhà cung cấp không được để trống")
    private String maNhaCungCap;

    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    private String tenNhaCungCap;

    private String soDienThoai;

    private String email;

    private String diaChi;

    @NotNull(message = "Trạng thái không được để trống")
    private Integer trangThai;
}
