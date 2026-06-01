package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "co_giay")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoGiay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ten_co_giay", length = 100, nullable = false)
    private String tenCoGiay;
}
