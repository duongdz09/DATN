package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThongKeTongQuanDanhGiaDTO {
    private Long tongSoDanhGia;
    private Double diemTrungBinhToanSan;
    private Long soDanhGia5Sao;
    private Double tyLe5Sao;
    private Long soDanhGiaChuaPhanHoi;
    private Long soSanPhamCoDanhGia;
    private Long soDanhGiaCoHinhAnh;
}
