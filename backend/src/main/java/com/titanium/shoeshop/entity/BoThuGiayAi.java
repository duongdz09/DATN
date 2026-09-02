package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "bo_thu_giay_ai")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class BoThuGiayAi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_bo_thu", length = 100, nullable = false, unique = true)
    private String maBoThu;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "san_pham_id")
    private SanPham sanPham;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_the_id")
    private SanPhamChiTiet bienThe;

    @Column(name = "duong_dan_anh_giay", length = 500, nullable = false)
    private String duongDanAnhGiay;

    @Column(name = "duong_dan_anh_model", length = 500, nullable = false)
    private String duongDanAnhModel;

    @Column(name = "duong_dan_anh_ket_qua", length = 500, nullable = false)
    private String duongDanAnhKetQua;

    @Column(name = "ten_bo_thu", length = 200)
    private String tenBoThu;

    @Column(name = "trang_thai", nullable = false)
    private Boolean trangThai;
}
