package com.titanium.shoeshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PeriodStatsDTO {
    private Double revenue;
    private Double profit;
    private Long orders;
    private Long customers;
    private Long shoesSold;
}
