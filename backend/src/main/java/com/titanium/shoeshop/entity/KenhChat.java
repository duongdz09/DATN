package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kenh_chat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KenhChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_dung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nhan_vien")
    private NguoiDung nhanVien;

    @Column(name = "trang_thai", length = 20)
    @Builder.Default
    private String trangThai = "OPEN";

    @Column(name = "ngay_tao")
    @Builder.Default
    private LocalDateTime ngayTao = LocalDateTime.now();
}
