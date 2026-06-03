package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "voucher")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_voucher", length = 50, unique = true, nullable = false)
    private String maVoucher;

    @Column(name = "ten_voucher", length = 150, nullable = false)
    private String tenVoucher;

    @Column(name = "loai_voucher", nullable = false)
    private Integer loaiVoucher; // 0: Phần trăm (%), 1: Tiền mặt (VND)

    @Column(name = "gia_tri_giam", nullable = false)
    private BigDecimal giaTriGiam;

    @Column(name = "gia_tri_giam_toi_da")
    private BigDecimal giaTriGiamToiDa; // Giới hạn giảm tối đa đối với loại 0 (%)

    @Column(name = "don_toi_thieu", nullable = false)
    private BigDecimal donToiThieu; // Giá trị đơn tối thiểu

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    @Column(name = "trang_thai", nullable = false)
    private Integer trangThai; // 1: Active, 0: Disabled

    @Version
    private Long version;
}
