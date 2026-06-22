package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tin_nhan_chat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TinNhanChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kenh_chat", nullable = false)
    private KenhChat kenhChat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_nguoi_gui")
    private NguoiDung nguoiGui;

    @Column(name = "loai_nguoi_gui", length = 20, nullable = false)
    private String loaiNguoiGui; // KHACH_HANG, NHAN_VIEN, AI

    @Column(name = "noi_dung_tin_nhan", columnDefinition = "NVARCHAR(MAX)")
    private String noiDungTinNhan;

    @Column(name = "ngay_gui")
    @Builder.Default
    private LocalDateTime ngayGui = LocalDateTime.now();
}
