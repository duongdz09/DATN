package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "nha_cung_cap")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NhaCungCap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_nha_cung_cap", length = 50, unique = true, nullable = false)
    private String maNhaCungCap;

    @Column(name = "ten_nha_cung_cap", length = 150, nullable = false)
    private String tenNhaCungCap;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "dia_chi", length = 500)
    private String diaChi;

    @Column(name = "trang_thai", nullable = false)
    private Integer trangThai; // 1: Active, 0: Inactive
}
