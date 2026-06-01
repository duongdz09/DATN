package com.titanium.shoeshop.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "de_giay")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeGiay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "ten_de_giay", length = 100, nullable = false)
    private String tenDeGiay;
}
