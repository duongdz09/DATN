package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public AnalyticsResponse getAnalyticsData() {
        long totalProducts = sanPhamRepository.count();
        long totalCustomers = nguoiDungRepository.countByRoleName("CUSTOMER");
        long lowStockCount = sanPhamChiTietRepository.countLowStock();

        List<SanPham> allProducts = sanPhamRepository.findAll();

        // Group brands
        Map<String, Long> brandData = allProducts.stream()
                .filter(p -> p.getThuongHieu() != null)
                .collect(Collectors.groupingBy(p -> p.getThuongHieu().getTenThuongHieu(), Collectors.counting()));

        // Group categories
        Map<String, Long> categoryData = allProducts.stream()
                .filter(p -> p.getDanhMuc() != null)
                .collect(Collectors.groupingBy(p -> p.getDanhMuc().getTenDanhMuc(), Collectors.counting()));

        // Calculate low stock products list
        List<SanPhamChiTiet> lowStockList = sanPhamChiTietRepository.findLowStockVariants();
        List<LowStockProductDTO> lowStockProducts = lowStockList.stream().map(v -> 
            LowStockProductDTO.builder()
                .variantId(v.getId())
                .sku(v.getMaSku())
                .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                .stock(v.getSoLuongTon())
                .minStock(v.getMucTonKhoToiThieu())
                .build()
        ).collect(Collectors.toList());

        // Simulation trends for revenue & orders
        List<Double> monthlyRevenue = Arrays.asList(
                45000000.0, 52400000.0, 60100000.0, 48900000.0, 
                58200000.0, 65000000.0, 72100000.0, 80400000.0, 
                75200000.0, 85000000.0, 92500000.0, 105000000.0
        );
        List<Long> monthlyOrders = Arrays.asList(
                150L, 180L, 210L, 160L, 195L, 230L, 250L, 280L, 260L, 290L, 320L, 380L
        );

        long totalOrders = monthlyOrders.stream().mapToLong(Long::longValue).sum();
        double totalRevenue = monthlyRevenue.stream().mapToDouble(Double::doubleValue).sum();

        // Calculate top 5 products based on database items
        List<TopProductDTO> topProducts = new ArrayList<>();
        List<SanPham> activeProducts = allProducts.stream()
                .filter(p -> p.getTrangThai() == 1)
                .limit(5)
                .collect(Collectors.toList());

        long[] mockQuantities = {120L, 95L, 80L, 65L, 50L};
        double[] mockRevenues = {300000000.0, 237500000.0, 192000000.0, 149500000.0, 115000000.0};

        for (int i = 0; i < activeProducts.size(); i++) {
            SanPham p = activeProducts.get(i);
            topProducts.add(TopProductDTO.builder()
                    .productId(p.getId())
                    .productName(p.getTenSanPham())
                    .brandName(p.getThuongHieu() != null ? p.getThuongHieu().getTenThuongHieu() : "Khác")
                    .quantitySold(mockQuantities[i % mockQuantities.length])
                    .revenue(mockRevenues[i % mockRevenues.length])
                    .build());
        }

        // Fallback mock items if catalog is empty
        if (topProducts.isEmpty()) {
            topProducts.add(TopProductDTO.builder()
                    .productId(1L)
                    .productName("Giày Thể Thao Nike Air Max 90")
                    .brandName("Nike")
                    .quantitySold(150L)
                    .revenue(375000000.0)
                    .build());
            topProducts.add(TopProductDTO.builder()
                    .productId(2L)
                    .productName("Giày Chạy Bộ Adidas Ultraboost 22")
                    .brandName("Adidas")
                    .quantitySold(110L)
                    .revenue(429000000.0)
                    .build());
        }

        return AnalyticsResponse.builder()
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalCustomers(totalCustomers)
                .totalRevenue(totalRevenue)
                .lowStockCount(lowStockCount)
                .brandData(brandData)
                .categoryData(categoryData)
                .monthlyRevenue(monthlyRevenue)
                .monthlyOrders(monthlyOrders)
                .topProducts(topProducts)
                .lowStockProducts(lowStockProducts)
                .build();
    }
}
