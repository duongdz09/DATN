package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hinh_anh_san_pham")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HinhAnhSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_san_pham", nullable = false)
    private SanPham sanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mau_sac")
    private MauSac mauSac;

    @Column(name = "duong_dan_anh", length = 500, nullable = false)
    private String duongDanAnh;

    @Column(name = "la_anh_chinh")
    @Builder.Default
    private Boolean laAnhChinh = false;

    @Column(name = "thu_tu_hien_thi")
    private Integer thuTuHienThi;
}
