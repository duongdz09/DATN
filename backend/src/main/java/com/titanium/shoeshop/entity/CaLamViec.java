package com.titanium.shoeshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ca_lam_viec")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaLamViec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_ca", length = 50, unique = true, nullable = false)
    private String maCa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "matKhau"})
    private NguoiDung nhanVien;

    @Column(name = "thoi_gian_mo", nullable = false)
    private LocalDateTime thoiGianMo;

    @Column(name = "thoi_gian_dong")
    private LocalDateTime thoiGianDong;

    @Column(name = "tien_dau_ca", nullable = false)
    @Builder.Default
    private BigDecimal tienDauCa = BigDecimal.ZERO;

    @Column(name = "doanh_thu_tien_mat", nullable = false)
    @Builder.Default
    private BigDecimal doanhThuTienMat = BigDecimal.ZERO;

    @Column(name = "doanh_thu_chuyen_khoan", nullable = false)
    @Builder.Default
    private BigDecimal doanhThuChuyenKhoan = BigDecimal.ZERO;

    @Column(name = "tong_thu_khac", nullable = false)
    @Builder.Default
    private BigDecimal tongThuKhac = BigDecimal.ZERO;

    @Column(name = "tong_chi_trong_ca", nullable = false)
    @Builder.Default
    private BigDecimal tongChiTrongCa = BigDecimal.ZERO;

    @Column(name = "tien_cuoi_ca_he_thong", nullable = false)
    @Builder.Default
    private BigDecimal tienCuoiCaHeThong = BigDecimal.ZERO;

    @Column(name = "tien_cuoi_ca_thuc_te", nullable = false)
    @Builder.Default
    private BigDecimal tienCuoiCaThucTe = BigDecimal.ZERO;

    @Column(name = "chenh_lech", nullable = false)
    @Builder.Default
    private BigDecimal chenhLech = BigDecimal.ZERO;

    @Column(name = "ghi_chu_mo_ca", length = 500)
    private String ghiChuMoCa;

    @Column(name = "ghi_chu_ban_giao", length = 500)
    private String ghiChuBanGiao;

    @Column(name = "trang_thai", nullable = false)
    @Builder.Default
    private Integer trangThai = 1; // 1: Đang hoạt động, 2: Đang bàn giao (Chờ xác nhận), 3: Đã hoàn thành, 4: Bị hủy

    @Column(name = "buoc_ban_giao", nullable = false)
    @Builder.Default
    private Integer buocBanGiao = 1; // 1: Đóng ca, 2: Bàn giao, 3: Xác nhận, 4: Hoàn thành

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien_nhan_ca")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "matKhau"})
    private NguoiDung nhanVienNhanCa;

    @OneToMany(mappedBy = "caLamViec", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<PhieuThuChiCa> phieuThuChiCas = new ArrayList<>();
}
