package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "dot_giam_gia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DotGiamGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_chien_dich", length = 100, unique = true, nullable = false)
    private String tenChienDich;

    @Column(name = "gia_tri_giam", nullable = false)
    private Integer giaTriGiam;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngay_ket_thuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    @Column(name = "trang_thai")
    @Builder.Default
    private Integer trangThai = 1; // 1 - Active, 0 - Inactive

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "dot_giam_gia_san_pham_chi_tiet",
        joinColumns = @JoinColumn(name = "id_dot_giam_gia"),
        inverseJoinColumns = @JoinColumn(name = "id_san_pham_chi_tiet")
    )
    private List<SanPhamChiTiet> sanPhamChiTiets;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Version
    @Column(name = "phien_ban")
    @Builder.Default
    private Integer phienBan = 0;
}
