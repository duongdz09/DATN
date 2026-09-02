package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "lich_lam_viec")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LichLamViec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien", nullable = false)
    private NguoiDung nhanVien;

    @Column(name = "ngay_lam_viec", nullable = false)
    private LocalDate ngayLamViec;

    @Column(name = "loai_ca", length = 50, nullable = false)
    private String loaiCa; // 'CA_SANG', 'CA_CHIEU', 'CA_TOI', 'NGAY_NGHI'

    @Column(name = "ten_ca", length = 100, nullable = false)
    private String tenCa;

    @Column(name = "gio_bat_dau", length = 10)
    private String gioBatDau;

    @Column(name = "gio_ket_thuc", length = 10)
    private String gioKetThuc;

    @Column(name = "so_gio", nullable = false)
    @Builder.Default
    private BigDecimal soGio = BigDecimal.ZERO;

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private Integer trangThai = 1; // 1: Đã phân công, 2: Hoàn thành, 3: Vắng
}
