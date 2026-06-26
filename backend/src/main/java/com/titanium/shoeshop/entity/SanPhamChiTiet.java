package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "san_pham_chi_tiet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPhamChiTiet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_san_pham", nullable = false)
    private SanPham sanPham;

    @Column(name = "ma_sku", length = 100, unique = true, nullable = false)
    private String maSku;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kich_co", nullable = false)
    private KichCo kichCo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mau_sac", nullable = false)
    private MauSac mauSac;

    @Column(name = "gia_ban", nullable = false)
    private BigDecimal giaBan;

    @Column(name = "gia_niem_yet")
    private BigDecimal giaNiemYet;

    @Column(name = "gia_nhap")
    private BigDecimal giaNhap;

    @Column(name = "so_luong_ton")
    @Builder.Default
    private Integer soLuongTon = 0;

    @Column(name = "so_luong_tam_giu")
    @Builder.Default
    private Integer soLuongTamGiu = 0;

    @Column(name = "muc_ton_kho_toi_thieu")
    @Builder.Default
    private Integer mucTonKhoToiThieu = 5;

    @Version
    @Column(name = "phien_ban")
    @Builder.Default
    private Integer phienBan = 0;

    public Integer getSoLuongTon() {
        return this.soLuongTon != null ? this.soLuongTon : 0;
    }

    public Integer getSoLuongTamGiu() {
        return this.soLuongTamGiu != null ? this.soLuongTamGiu : 0;
    }

    public Integer getMucTonKhoToiThieu() {
        return this.mucTonKhoToiThieu != null ? this.mucTonKhoToiThieu : 5;
    }

    public Integer getSoLuongKhaDung() {
        int ton = getSoLuongTon();
        int giu = getSoLuongTamGiu();
        return Math.max(0, ton - giu);
    }
}
