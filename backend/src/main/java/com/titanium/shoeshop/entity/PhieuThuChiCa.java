package com.titanium.shoeshop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "phieu_thu_chi_ca")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PhieuThuChiCa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ca_lam_viec", nullable = false)
    @JsonIgnore
    private CaLamViec caLamViec;

    @Column(name = "loai_giao_dich", nullable = false)
    private Integer loaiGiaoDich; // 1: Thu phát sinh, 2: Chi phát sinh

    @Column(name = "so_tien", nullable = false)
    private BigDecimal soTien;

    @Column(name = "ly_do", length = 500, nullable = false)
    private String lyDo;

    @Column(name = "ngay_tao", nullable = false)
    private LocalDateTime ngayTao;

    @Column(name = "nguoi_tao", length = 100)
    private String nguoiTao;
}
