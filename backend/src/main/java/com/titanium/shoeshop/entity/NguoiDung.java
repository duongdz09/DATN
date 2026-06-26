package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "nguoi_dung")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ten_dang_nhap", length = 50, unique = true, nullable = false)
    private String tenDangNhap;

    @Column(name = "mat_khau", length = 255, nullable = false)
    private String matKhau;

    @Column(name = "email", length = 100, unique = true, nullable = false)
    private String email;

    @Column(name = "ho_ten", length = 100)
    private String hoTen;

    @Column(name = "so_dien_thoai", length = 20)
    private String soDienThoai;

    @Column(name = "anh_dai_dien", length = 500)
    private String anhDaiDien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vai_tro", nullable = false)
    private VaiTro vaiTro;

    @Column(name = "diem_tich_luy")
    @Builder.Default
    private Integer diemTichLuy = 0;

    @Column(name = "hang_thanh_vien", length = 20)
    @Builder.Default
    private String hangThanhVien = "BRONZE";

    @Column(name = "trang_thai_hoat_dong")
    @Builder.Default
    private Boolean trangThaiHoatDong = true;

    @Column(name = "so_lan_dang_nhap_sai")
    @Builder.Default
    private Integer soLanDangNhapSai = 0;

    @Column(name = "khoa_den_thoi_gian")
    private LocalDateTime khoaDenThoiGian;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Version
    @Column(name = "phien_ban")
    @Builder.Default
    private Integer phienBan = 0;

    public String getHangThanhVien() {
        return this.hangThanhVien != null ? this.hangThanhVien : "BRONZE";
    }

    public Integer getDiemTichLuy() {
        return this.diemTichLuy != null ? this.diemTichLuy : 0;
    }
}
