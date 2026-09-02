package com.titanium.shoeshop.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongKeDanhGiaSanPhamDTO {
    private Long idSanPham;
    private String tenSanPham;
    private String maSanPham;
    private String anhSanPham;
    private Long soDanhGia;
    private Double diemTrungBinh;
    private LocalDateTime moiNhat;

    // Phân bổ chi tiết số sao & hình ảnh
    private Long soSao5;
    private Long soSao4;
    private Long soSao3;
    private Long soSao2;
    private Long soSao1;
    private Long coHinhAnh;
    private Long chuaPhanHoi;
}
