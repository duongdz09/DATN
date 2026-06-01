package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "san_pham")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_thuong_hieu", nullable = false)
    private ThuongHieu thuongHieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_danh_muc", nullable = false)
    private DanhMuc danhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_de_giay", nullable = false)
    private DeGiay deGiay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_chat_lieu", nullable = false)
    private ChatLieu chatLieu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_co_giay", nullable = false)
    private CoGiay coGiay;

    @Column(name = "ten_san_pham", length = 255, nullable = false)
    private String tenSanPham;

    @Column(name = "duong_dan_tinh", length = 255, unique = true)
    private String duongDanTinh;

    @Column(name = "mo_ta_chi_tiet", columnDefinition = "NVARCHAR(MAX)")
    private String moTaChiTiet;

    @Column(name = "khoi_luong_gram")
    @Builder.Default
    private Integer khoiLuongGram = 500;

    @Column(name = "tieu_de_seo", length = 255)
    private String tieuDeSeo;

    @Column(name = "mo_ta_seo", length = 500)
    private String moTaSeo;

    @Column(name = "trang_thai")
    @Builder.Default
    private Byte trangThai = 1;

    @Version
    @Column(name = "phien_ban")
    @Builder.Default
    private Integer phienBan = 0;
}
