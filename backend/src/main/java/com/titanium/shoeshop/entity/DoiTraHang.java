package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "doi_tra_hang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoiTraHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_yeu_cau", length = 50, unique = true, nullable = false)
    private String maYeuCau;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hoa_don", nullable = false)
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_hoa_don_chi_tiet", nullable = false)
    private HoaDonChiTiet hoaDonChiTiet;

    @Column(name = "so_luong", nullable = false)
    private Integer soLuong;

    @Column(name = "kieu_yeu_cau", nullable = false)
    private Integer kieuYeuCau; // 0: Trả hàng (Hoàn tiền), 1: Đổi hàng

    @Column(name = "ly_do", length = 500, nullable = false)
    private String lyDo;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao;

    @Column(name = "ngay_xu_ly")
    private LocalDateTime ngayXuLy;

    @Column(name = "trang_thai", nullable = false)
    private Integer trangThai; // 0: Chờ xử lý, 1: Đang xử lý, 2: Đã hoàn thành, 3: Từ chối

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_san_pham_chi_tiet_moi")
    private SanPhamChiTiet sanPhamChiTietMoi; // Biến thể sản phẩm mới chọn đổi sang (loại 1)

    @Column(name = "phi_doi_tra", nullable = false)
    private BigDecimal phiDoiTra;

    @Column(name = "tien_hoan_tra", nullable = false)
    private BigDecimal tienHoanTra; // Dương: hoàn tiền cho khách, Âm: thu thêm từ khách

    @Column(name = "ghi_chu", length = 500)
    private String ghiChu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien")
    private NguoiDung nhanVien;
}
