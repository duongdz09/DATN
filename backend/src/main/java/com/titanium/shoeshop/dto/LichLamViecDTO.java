package com.titanium.shoeshop.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichLamViecDTO {
    private Long id;
    private Long idNhanVien;
    private String tenNhanVien;
    private LocalDate ngayLamViec;
    private String loaiCa;
    private String tenCa;
    private String gioBatDau;
    private String gioKetThuc;
    private BigDecimal soGio;
    private String ghiChu;
    private Integer trangThai;
}
