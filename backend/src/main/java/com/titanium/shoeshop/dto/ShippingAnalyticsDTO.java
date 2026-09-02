package com.titanium.shoeshop.dto;

import lombok.*;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingAnalyticsDTO {
    private Double totalShippingFee;
    private Map<String, Long> carrierCounts;
    private Map<String, Double> carrierFees;
    private Long activeShipments;
    private Double averageFee;
}
