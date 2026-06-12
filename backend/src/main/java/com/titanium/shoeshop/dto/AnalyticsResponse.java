package com.titanium.shoeshop.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    private Long totalProducts;
    private Long totalOrders;
    private Long totalCustomers;
    private Double totalRevenue;
    private Double totalProfit;
    private Long lowStockCount;
    
    private Map<String, Long> brandData;
    private Map<String, Long> categoryData;
    
    private List<Double> monthlyRevenue;
    private List<Long> monthlyOrders;
    private List<Double> monthlyProfit;
    
    private List<TopProductDTO> topProducts;
    private List<LowStockProductDTO> lowStockProducts;

    private PeriodStatsDTO todayStats;
    private PeriodStatsDTO last7DaysStats;
    private PeriodStatsDTO thisMonthStats;
    private PeriodStatsDTO thisYearStats;
}
