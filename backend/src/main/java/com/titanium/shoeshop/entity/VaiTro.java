package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vai_tro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaiTro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ten_vai_tro", length = 50, unique = true, nullable = false)
    private String tenVaiTro;

    @Column(name = "mo_ta", length = 255)
    private String moTa;
}
