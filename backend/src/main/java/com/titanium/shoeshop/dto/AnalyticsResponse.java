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
    private Long outOfStockCount;
    private Long totalInventoryQuantity;
    private Double totalInventoryValue;
    
    private String selectedPeriod;
    private String startDate;
    private String endDate;

    private Map<String, Long> brandData;
    private Map<String, Long> categoryData;
    private Map<String, Long> orderStatusBreakdown;
    private Map<String, Long> sizeSalesData;
    private Map<String, Long> colorSalesData;
    
    private List<String> timeSeriesLabels;
    private List<Double> timeSeriesRevenue;
    private List<Double> timeSeriesProfit;
    private List<Long> timeSeriesOrders;

    private List<Double> monthlyRevenue;
    private List<Long> monthlyOrders;
    private List<Double> monthlyProfit;
    
    private List<TopProductDTO> topProducts;
    private List<LowStockProductDTO> lowStockProducts;

    private List<TopCustomerDTO> topCustomers;
    private List<TopStaffDTO> topStaffs;
    private List<CaLamViecDTO> recentShifts;

    private ShippingAnalyticsDTO periodShippingStats;

    private PeriodStatsDTO currentPeriodStats;
    private PeriodStatsDTO todayStats;
    private PeriodStatsDTO yesterdayStats;
    private PeriodStatsDTO last7DaysStats;
    private PeriodStatsDTO last30DaysStats;
    private PeriodStatsDTO thisMonthStats;
    private PeriodStatsDTO lastMonthStats;
    private PeriodStatsDTO thisYearStats;
}
