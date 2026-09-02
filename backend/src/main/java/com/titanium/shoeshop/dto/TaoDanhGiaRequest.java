package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaoDanhGiaRequest {
    private Long idSanPham;
    private Long idNguoiDung;
    private Long idHoaDon;
    private Integer soSao;
    private String noiDung;
    private String hinhAnh;
}
