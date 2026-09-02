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
    private Double cashRevenue;
    private Double transferRevenue;
    private Double posRevenue;
    private Double onlineRevenue;
    private Long posOrders;
    private Long onlineOrders;
    private Double shippingFee;
    private Double costOfGoodsSold;
    private Double profitMarginPercent;
}
