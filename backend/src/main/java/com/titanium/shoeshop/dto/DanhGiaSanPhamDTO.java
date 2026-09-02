package com.titanium.shoeshop.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DanhGiaSanPhamDTO {
    private Long id;
    private Long idSanPham;
    private String tenSanPham;
    private String maSanPham;
    private String anhSanPham;
    private Long idNguoiDung;
    private String tenNguoiDung;
    private String soDienThoaiNguoiDung;
    private String anhDaiDienNguoiDung;
    private Long idHoaDon;
    private String maHoaDon;
    private Integer soSao;
    private String noiDung;
    private String hinhAnh;
    private String phanHoiAdmin;
    private LocalDateTime thoiGianPhanHoi;
    private Integer trangThai;
    private LocalDateTime ngayTao;
}
