package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ai_model_poses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiModelPose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_model", length = 100, nullable = false)
    private String tenModel;

    @Column(name = "duong_dan_anh", length = 500, nullable = false)
    private String duongDanAnh;

    @Column(name = "duong_dan_anh_ket_qua", length = 500)
    private String duongDanAnhKetQua;

    @Column(name = "duong_dan_anh_giay", length = 500)
    private String duongDanAnhGiay;

    @Column(name = "danh_muc", length = 50, nullable = false)
    private String danhMuc;

    @Column(name = "gioi_tinh", length = 20, nullable = false)
    private String gioiTinh;

    @Column(name = "trang_thai", nullable = false)
    private Boolean trangThai;
}
