package com.titanium.shoeshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "danh_gia_san_pham")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DanhGiaSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_san_pham", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "danhMuc", "thuongHieu", "deGiay", "chatLieu", "coGiay"})
    private SanPham sanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_dung")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "matKhau"})
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hoa_don")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "chiTietHoaDons"})
    private HoaDon hoaDon;

    @Column(name = "so_sao", nullable = false)
    private Integer soSao;

    @Column(name = "noi_dung", length = 1000)
    private String noiDung;

    @Column(name = "hinh_anh", columnDefinition = "NVARCHAR(MAX)")
    private String hinhAnh;

    @Column(name = "phan_hoi_admin", length = 1000)
    private String phanHoiAdmin;

    @Column(name = "thoi_gian_phan_hoi")
    private LocalDateTime thoiGianPhanHoi;

    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private Integer trangThai = 1; // 1: Hiển thị, 0: Ẩn

    @Column(name = "ngay_tao", nullable = false)
    @Builder.Default
    private LocalDateTime ngayTao = LocalDateTime.now();
}
