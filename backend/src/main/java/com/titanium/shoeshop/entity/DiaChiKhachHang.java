package com.titanium.shoeshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dia_chi_khach_hang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DiaChiKhachHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "ten_nguoi_nhan", length = 100, nullable = false)
    private String tenNguoiNhan;

    @Column(name = "so_dien_thoai_nhan", length = 20, nullable = false)
    private String soDienThoaiNhan;

    @Column(name = "tinh_thanh_pho", length = 100)
    private String tinhThanhPho;

    @Column(name = "quan_huyen", length = 100)
    private String quanHuyen;

    @Column(name = "phuong_xa", length = 100)
    private String phuongXa;

    @Column(name = "dia_chi_chi_tiet", length = 255)
    private String diaChiChiTiet;

    @Column(name = "dia_chi_day_du", length = 500, nullable = false)
    private String diaChiDayDu;

    @Column(name = "ten_goi_nho", length = 50)
    @Builder.Default
    private String tenGoiNho = "Nhà riêng";

    @Column(name = "la_mac_dinh")
    @Builder.Default
    private Boolean laMacDinh = false;

    @Column(name = "ngay_tao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat;

    @PrePersist
    protected void onCreate() {
        if (this.ngayTao == null) {
            this.ngayTao = LocalDateTime.now();
        }
        if (this.tenGoiNho == null || this.tenGoiNho.trim().isEmpty()) {
            this.tenGoiNho = "Nhà riêng";
        }
        if (this.laMacDinh == null) {
            this.laMacDinh = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.ngayCapNhat = LocalDateTime.now();
    }
}
