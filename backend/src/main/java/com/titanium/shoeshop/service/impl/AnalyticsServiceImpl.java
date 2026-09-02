package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.AnalyticsService;
import com.titanium.shoeshop.service.CaLamViecService;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final HoaDonRepository hoaDonRepository;
    private final CaLamViecService caLamViecService;

    @Override
    public AnalyticsResponse getAnalyticsData() {
        return getAnalyticsData("today", null, null);
    }

    @Override
    public AnalyticsResponse getAnalyticsData(String period, String startDateStr, String endDateStr) {
        if (period == null || period.trim().isEmpty()) {
            period = "today";
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startPeriod;
        LocalDateTime endPeriod;

        switch (period.toLowerCase()) {
            case "yesterday":
                startPeriod = now.toLocalDate().minusDays(1).atStartOfDay();
                endPeriod = now.toLocalDate().minusDays(1).atTime(23, 59, 59, 999999999);
                break;
            case "7days":
                startPeriod = now.toLocalDate().minusDays(6).atStartOfDay();
                endPeriod = now.toLocalDate().atTime(23, 59, 59, 999999999);
                break;
            case "30days":
                startPeriod = now.toLocalDate().minusDays(29).atStartOfDay();
                endPeriod = now.toLocalDate().atTime(23, 59, 59, 999999999);
                break;
            case "month":
                startPeriod = now.toLocalDate().withDayOfMonth(1).atStartOfDay();
                endPeriod = now.toLocalDate().withDayOfMonth(now.toLocalDate().lengthOfMonth()).atTime(23, 59, 59, 999999999);
                break;
            case "last_month":
                LocalDate prevMonth = now.toLocalDate().minusMonths(1);
                startPeriod = prevMonth.withDayOfMonth(1).atStartOfDay();
                endPeriod = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth()).atTime(23, 59, 59, 999999999);
                break;
            case "year":
                startPeriod = now.toLocalDate().withDayOfYear(1).atStartOfDay();
                endPeriod = now.toLocalDate().withDayOfYear(now.toLocalDate().lengthOfYear()).atTime(23, 59, 59, 999999999);
                break;
            case "custom":
                startPeriod = parseDateTime(startDateStr, now.toLocalDate().minusDays(6).atStartOfDay(), true);
                endPeriod = parseDateTime(endDateStr, now.toLocalDate().atTime(23, 59, 59, 999999999), false);
                break;
            case "today":
            default:
                startPeriod = now.toLocalDate().atStartOfDay();
                endPeriod = now.toLocalDate().atTime(23, 59, 59, 999999999);
                break;
        }

        // Basic counts
        long totalProducts = sanPhamRepository.count();
        long totalCustomers = nguoiDungRepository.countByRoleName("CUSTOMER");

        List<SanPham> allProducts = sanPhamRepository.findAll();
        List<SanPhamChiTiet> allVariants = sanPhamChiTietRepository.findAll();
        List<HoaDon> allOrders = hoaDonRepository.findAll();
        List<NguoiDung> allUsers = nguoiDungRepository.findAll();

        // 1. Inventory stats & valuation
        long totalInventoryQuantity = 0;
        double totalInventoryValue = 0.0;
        long lowStockCount = 0;
        long outOfStockCount = 0;
        List<LowStockProductDTO> lowStockProducts = new ArrayList<>();

        for (SanPhamChiTiet v : allVariants) {
            int stock = v.getSoLuongTon() != null ? v.getSoLuongTon() : 0;
            int minStock = v.getMucTonKhoToiThieu() != null ? v.getMucTonKhoToiThieu() : 5;
            BigDecimal costPrice = v.getGiaNhap() != null ? v.getGiaNhap() : (v.getGiaBan() != null ? v.getGiaBan().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);

            totalInventoryQuantity += stock;
            totalInventoryValue += costPrice.multiply(new BigDecimal(stock)).doubleValue();

            if (stock == 0) {
                outOfStockCount++;
                lowStockCount++;
                lowStockProducts.add(mapLowStock(v, stock, minStock));
            } else if (stock <= minStock) {
                lowStockCount++;
                lowStockProducts.add(mapLowStock(v, stock, minStock));
            }
        }

        // Group brands
        Map<String, Long> brandData = allProducts.stream()
                .filter(p -> p.getThuongHieu() != null)
                .collect(Collectors.groupingBy(p -> p.getThuongHieu().getTenThuongHieu(), Collectors.counting()));

        // Group categories
        Map<String, Long> categoryData = allProducts.stream()
                .filter(p -> p.getDanhMuc() != null)
                .collect(Collectors.groupingBy(p -> p.getDanhMuc().getTenDanhMuc(), Collectors.counting()));

        // 2. Order status breakdown across all orders
        Map<String, Long> orderStatusBreakdown = new LinkedHashMap<>();
        orderStatusBreakdown.put("CHO_XAC_NHAN", allOrders.stream().filter(h -> h.getTrangThai() != null && h.getTrangThai() == 0).count());
        orderStatusBreakdown.put("DA_XAC_NHAN", allOrders.stream().filter(h -> h.getTrangThai() != null && h.getTrangThai() == 1).count());
        orderStatusBreakdown.put("DANG_GIAO", allOrders.stream().filter(h -> h.getTrangThai() != null && h.getTrangThai() == 2).count());
        orderStatusBreakdown.put("HOAN_THANH", allOrders.stream().filter(h -> h.getTrangThai() != null && h.getTrangThai() == 3).count());
        orderStatusBreakdown.put("DA_HUY", allOrders.stream().filter(h -> h.getTrangThai() != null && h.getTrangThai() == 4).count());

        // 3. Orders in selected period
        final LocalDateTime finalStart = startPeriod;
        final LocalDateTime finalEnd = endPeriod;

        List<HoaDon> ordersInPeriod = allOrders.stream()
                .filter(h -> h.getNgayTao() != null && !h.getNgayTao().isBefore(finalStart) && !h.getNgayTao().isAfter(finalEnd))
                .collect(Collectors.toList());

        List<HoaDon> completedOrdersInPeriod = ordersInPeriod.stream()
                .filter(h -> h.getTrangThai() != null && h.getTrangThai() == 3)
                .collect(Collectors.toList());

        // All completed orders (for all-time overview)
        List<HoaDon> allCompletedOrders = allOrders.stream()
                .filter(h -> h.getTrangThai() != null && h.getTrangThai() == 3)
                .collect(Collectors.toList());

        double totalRevenue = allCompletedOrders.stream().mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0).sum();
        double totalCogs = allCompletedOrders.stream().flatMap(h -> h.getChiTietHoaDons().stream()).mapToDouble(d -> {
            BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
            int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
            return cost.doubleValue() * qty;
        }).sum();
        double totalProfit = totalRevenue - totalCogs;

        // 4. Period stats calculations
        PeriodStatsDTO currentPeriodStats = calculateStatsForPeriod(startPeriod, endPeriod, allOrders, allUsers);

        // Fixed standard periods
        LocalDateTime startToday = now.toLocalDate().atStartOfDay();
        LocalDateTime endToday = now.toLocalDate().atTime(23, 59, 59, 999999999);
        LocalDateTime startYesterday = now.toLocalDate().minusDays(1).atStartOfDay();
        LocalDateTime endYesterday = now.toLocalDate().minusDays(1).atTime(23, 59, 59, 999999999);
        LocalDateTime start7Days = now.toLocalDate().minusDays(6).atStartOfDay();
        LocalDateTime end7Days = endToday;
        LocalDateTime start30Days = now.toLocalDate().minusDays(29).atStartOfDay();
        LocalDateTime end30Days = endToday;
        LocalDateTime startThisMonth = now.toLocalDate().withDayOfMonth(1).atStartOfDay();
        LocalDateTime endThisMonth = now.toLocalDate().withDayOfMonth(now.toLocalDate().lengthOfMonth()).atTime(23, 59, 59, 999999999);
        LocalDate pMonth = now.toLocalDate().minusMonths(1);
        LocalDateTime startLastMonth = pMonth.withDayOfMonth(1).atStartOfDay();
        LocalDateTime endLastMonth = pMonth.withDayOfMonth(pMonth.lengthOfMonth()).atTime(23, 59, 59, 999999999);
        LocalDateTime startThisYear = now.toLocalDate().withDayOfYear(1).atStartOfDay();
        LocalDateTime endThisYear = now.toLocalDate().withDayOfYear(now.toLocalDate().lengthOfYear()).atTime(23, 59, 59, 999999999);

        PeriodStatsDTO todayStats = calculateStatsForPeriod(startToday, endToday, allOrders, allUsers);
        PeriodStatsDTO yesterdayStats = calculateStatsForPeriod(startYesterday, endYesterday, allOrders, allUsers);
        PeriodStatsDTO last7DaysStats = calculateStatsForPeriod(start7Days, end7Days, allOrders, allUsers);
        PeriodStatsDTO last30DaysStats = calculateStatsForPeriod(start30Days, end30Days, allOrders, allUsers);
        PeriodStatsDTO thisMonthStats = calculateStatsForPeriod(startThisMonth, endThisMonth, allOrders, allUsers);
        PeriodStatsDTO lastMonthStats = calculateStatsForPeriod(startLastMonth, endLastMonth, allOrders, allUsers);
        PeriodStatsDTO thisYearStats = calculateStatsForPeriod(startThisYear, endThisYear, allOrders, allUsers);

        // 5. Dynamic Time-Series generation for the selected period
        TimeSeriesData timeSeries = generateTimeSeriesData(period.toLowerCase(), startPeriod, endPeriod, completedOrdersInPeriod, ordersInPeriod);

        // 6. 12 Months revenue/profit/orders for the year (Toàn bộ hệ thống)
        List<Double> monthlyRevenue = new ArrayList<>(Collections.nCopies(12, 0.0));
        List<Long> monthlyOrders = new ArrayList<>(Collections.nCopies(12, 0L));
        List<Double> monthlyProfit = new ArrayList<>(Collections.nCopies(12, 0.0));
        int currentYear = now.getYear();

        for (HoaDon h : allCompletedOrders) {
            if (h.getNgayTao() != null && h.getNgayTao().getYear() == currentYear) {
                int monthIdx = h.getNgayTao().getMonthValue() - 1;
                double orderRev = h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0;
                double orderCogs = h.getChiTietHoaDons().stream().mapToDouble(d -> {
                    BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
                    int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
                    return cost.doubleValue() * qty;
                }).sum();

                monthlyRevenue.set(monthIdx, monthlyRevenue.get(monthIdx) + orderRev);
                monthlyProfit.set(monthIdx, monthlyProfit.get(monthIdx) + (orderRev - orderCogs));
            }
        }

        for (HoaDon h : allOrders) {
            if (h.getNgayTao() != null && h.getNgayTao().getYear() == currentYear) {
                int monthIdx = h.getNgayTao().getMonthValue() - 1;
                monthlyOrders.set(monthIdx, monthlyOrders.get(monthIdx) + 1);
            }
        }

        // 7. Top Selling Products (Toàn bộ hệ thống - All-time)
        List<TopProductDTO> topProducts = calculateTopProducts(allCompletedOrders);

        // 8. Top Customers & Top Staffs (Toàn bộ hệ thống - All-time)
        List<TopCustomerDTO> topCustomers = calculateTopCustomers(allCompletedOrders);
        List<TopStaffDTO> topStaffs = calculateTopStaffs(allCompletedOrders);

        // 9. Size & Color sales breakdown (Toàn bộ hệ thống - All-time)
        Map<String, Long> sizeSalesData = calculateSizeSales(allCompletedOrders);
        Map<String, Long> colorSalesData = calculateColorSales(allCompletedOrders);

        // 10. Shipping Analytics (Toàn bộ hệ thống - All-time)
        ShippingAnalyticsDTO shippingStats = calculateShippingStats(allOrders);

        // 11. Shift analytics
        List<CaLamViecDTO> recentShifts = caLamViecService.getDanhSachTatCaCa();

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String startDateFormatted = startPeriod.format(dtf);
        String endDateFormatted = endPeriod.format(dtf);

        return AnalyticsResponse.builder()
                .totalProducts(totalProducts)
                .totalOrders((long) allOrders.size())
                .totalCustomers(totalCustomers)
                .totalRevenue(totalRevenue)
                .totalProfit(totalProfit)
                .lowStockCount(lowStockCount)
                .outOfStockCount(outOfStockCount)
                .totalInventoryQuantity(totalInventoryQuantity)
                .totalInventoryValue(totalInventoryValue)
                .selectedPeriod(period)
                .startDate(startDateFormatted)
                .endDate(endDateFormatted)
                .brandData(brandData)
                .categoryData(categoryData)
                .orderStatusBreakdown(orderStatusBreakdown)
                .sizeSalesData(sizeSalesData)
                .colorSalesData(colorSalesData)
                .timeSeriesLabels(timeSeries.labels)
                .timeSeriesRevenue(timeSeries.revenue)
                .timeSeriesProfit(timeSeries.profit)
                .timeSeriesOrders(timeSeries.orders)
                .monthlyRevenue(monthlyRevenue)
                .monthlyOrders(monthlyOrders)
                .monthlyProfit(monthlyProfit)
                .topProducts(topProducts)
                .lowStockProducts(lowStockProducts)
                .topCustomers(topCustomers)
                .topStaffs(topStaffs)
                .recentShifts(recentShifts)
                .periodShippingStats(shippingStats)
                .currentPeriodStats(currentPeriodStats)
                .todayStats(todayStats)
                .yesterdayStats(yesterdayStats)
                .last7DaysStats(last7DaysStats)
                .last30DaysStats(last30DaysStats)
                .thisMonthStats(thisMonthStats)
                .lastMonthStats(lastMonthStats)
                .thisYearStats(thisYearStats)
                .build();
    }

    private LowStockProductDTO mapLowStock(SanPhamChiTiet v, int stock, int minStock) {
        return LowStockProductDTO.builder()
                .variantId(v.getId())
                .sku(v.getMaSku())
                .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                .stock(stock)
                .minStock(minStock)
                .build();
    }

    private PeriodStatsDTO calculateStatsForPeriod(
            LocalDateTime start,
            LocalDateTime end,
            List<HoaDon> allOrders,
            List<NguoiDung> allCustomers) {

        long newCustomers = allCustomers.stream()
                .filter(u -> u.getNgayTao() != null && !u.getNgayTao().isBefore(start) && !u.getNgayTao().isAfter(end))
                .count();

        long ordersCount = allOrders.stream()
                .filter(h -> h.getNgayTao() != null && !h.getNgayTao().isBefore(start) && !h.getNgayTao().isAfter(end))
                .count();

        List<HoaDon> completedInPeriod = allOrders.stream()
                .filter(h -> h.getTrangThai() != null && h.getTrangThai() == 3)
                .filter(h -> h.getNgayTao() != null && !h.getNgayTao().isBefore(start) && !h.getNgayTao().isAfter(end))
                .collect(Collectors.toList());

        double revenue = completedInPeriod.stream()
                .mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0)
                .sum();

        double cashRevenue = 0.0;
        double transferRevenue = 0.0;
        double posRevenue = 0.0;
        double onlineRevenue = 0.0;
        long posOrders = 0;
        long onlineOrders = 0;
        double shippingFee = 0.0;

        for (HoaDon h : completedInPeriod) {
            double amt = h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0;
            String pMethod = h.getPhuongThucThanhToan() != null ? h.getPhuongThucThanhToan().toLowerCase() : "";

            if (pMethod.contains("chuyển khoản") || pMethod.contains("vnpay") || pMethod.contains("paypal") || pMethod.contains("bank") || pMethod.contains("transfer")) {
                transferRevenue += amt;
            } else {
                cashRevenue += amt;
            }

            String maHD = h.getMaHoaDon() != null ? h.getMaHoaDon().toUpperCase() : "";
            boolean isPOS = maHD.contains("POS") || h.getNhanVien() != null || h.getDiaChiGiao() == null || h.getDiaChiGiao().trim().isEmpty() || h.getDiaChiGiao().contains("quầy");
            if (isPOS) {
                posRevenue += amt;
                posOrders++;
            } else {
                onlineRevenue += amt;
                onlineOrders++;
            }

            if (h.getPhiShip() != null && h.getPhiShip().compareTo(BigDecimal.ZERO) > 0) {
                shippingFee += h.getPhiShip().doubleValue();
            }
        }

        double cogs = completedInPeriod.stream()
                .flatMap(h -> h.getChiTietHoaDons().stream())
                .mapToDouble(d -> {
                    BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
                    int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
                    return cost.doubleValue() * qty;
                }).sum();

        double profit = revenue - cogs;
        double profitMarginPercent = revenue > 0 ? (profit / revenue) * 100.0 : 0.0;

        long shoesSold = completedInPeriod.stream()
                .flatMap(h -> h.getChiTietHoaDons().stream())
                .mapToLong(d -> d.getSoLuong() != null ? d.getSoLuong().longValue() : 0L)
                .sum();

        return PeriodStatsDTO.builder()
                .revenue(revenue)
                .profit(profit)
                .orders(ordersCount)
                .customers(newCustomers)
                .shoesSold(shoesSold)
                .cashRevenue(cashRevenue)
                .transferRevenue(transferRevenue)
                .posRevenue(posRevenue)
                .onlineRevenue(onlineRevenue)
                .posOrders(posOrders)
                .onlineOrders(onlineOrders)
                .shippingFee(shippingFee)
                .costOfGoodsSold(cogs)
                .profitMarginPercent(Math.round(profitMarginPercent * 10.0) / 10.0)
                .build();
    }

    private List<TopProductDTO> calculateTopProducts(List<HoaDon> completedOrders) {
        Map<SanPham, Long> prodQuantities = new HashMap<>();
        Map<SanPham, Double> prodRevenues = new HashMap<>();

        for (HoaDon hd : completedOrders) {
            for (HoaDonChiTiet ct : hd.getChiTietHoaDons()) {
                if (ct.getSanPhamChiTiet() != null && ct.getSanPhamChiTiet().getSanPham() != null) {
                    SanPham p = ct.getSanPhamChiTiet().getSanPham();
                    long qty = ct.getSoLuong() != null ? ct.getSoLuong() : 0;
                    double rev = ct.getDonGia() != null ? ct.getDonGia().multiply(new BigDecimal(qty)).doubleValue() : 0.0;

                    prodQuantities.put(p, prodQuantities.getOrDefault(p, 0L) + qty);
                    prodRevenues.put(p, prodRevenues.getOrDefault(p, 0.0) + rev);
                }
            }
        }

        List<Map.Entry<SanPham, Long>> sortedSales = new ArrayList<>(prodQuantities.entrySet());
        sortedSales.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        List<TopProductDTO> topProducts = new ArrayList<>();
        for (int i = 0; i < Math.min(10, sortedSales.size()); i++) {
            Map.Entry<SanPham, Long> entry = sortedSales.get(i);
            SanPham p = entry.getKey();
            topProducts.add(TopProductDTO.builder()
                    .productId(p.getId())
                    .productName(p.getTenSanPham())
                    .brandName(p.getThuongHieu() != null ? p.getThuongHieu().getTenThuongHieu() : "Khác")
                    .quantitySold(entry.getValue())
                    .revenue(prodRevenues.getOrDefault(p, 0.0))
                    .build());
        }
        return topProducts;
    }

    private List<TopCustomerDTO> calculateTopCustomers(List<HoaDon> completedOrders) {
        return completedOrders.stream()
                .filter(h -> h.getKhachHang() != null)
                .collect(Collectors.groupingBy(HoaDon::getKhachHang))
                .entrySet().stream()
                .map(entry -> {
                    NguoiDung u = entry.getKey();
                    List<HoaDon> userOrders = entry.getValue();
                    double spent = userOrders.stream().mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0).sum();
                    return TopCustomerDTO.builder()
                            .id(u.getId())
                            .hoTen(u.getHoTen())
                            .tenDangNhap(u.getTenDangNhap())
                            .email(u.getEmail())
                            .soDienThoai(u.getSoDienThoai())
                            .anhDaiDien(u.getAnhDaiDien())
                            .hangThanhVien(u.getHangThanhVien() != null ? u.getHangThanhVien() : "MỚI")
                            .totalSpent(spent)
                            .orderCount((long) userOrders.size())
                            .build();
                })
                .sorted(Comparator.comparing(TopCustomerDTO::getTotalSpent).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    private List<TopStaffDTO> calculateTopStaffs(List<HoaDon> completedOrders) {
        return completedOrders.stream()
                .filter(h -> h.getNhanVien() != null)
                .collect(Collectors.groupingBy(HoaDon::getNhanVien))
                .entrySet().stream()
                .map(entry -> {
                    NguoiDung nv = entry.getKey();
                    List<HoaDon> staffOrders = entry.getValue();
                    double rev = staffOrders.stream().mapToDouble(h -> h.getTongTien() != null ? h.getTongTien().doubleValue() : 0.0).sum();
                    String code = "NV" + String.format("%05d", nv.getId());
                    if (nv.getId() < 100) code = "NV" + String.format("%03d", nv.getId());

                    return TopStaffDTO.builder()
                            .id(nv.getId())
                            .maNV(code)
                            .hoTen(nv.getHoTen())
                            .tenDangNhap(nv.getTenDangNhap())
                            .email(nv.getEmail())
                            .soDienThoai(nv.getSoDienThoai())
                            .anhDaiDien(nv.getAnhDaiDien())
                            .totalRevenue(rev)
                            .salesCount((long) staffOrders.size())
                            .build();
                })
                .sorted(Comparator.comparing(TopStaffDTO::getTotalRevenue).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    private Map<String, Long> calculateSizeSales(List<HoaDon> completedOrders) {
        Map<String, Long> sizeMap = new TreeMap<>();
        for (HoaDon h : completedOrders) {
            for (HoaDonChiTiet ct : h.getChiTietHoaDons()) {
                if (ct.getSanPhamChiTiet() != null && ct.getSanPhamChiTiet().getKichCo() != null) {
                    String sizeKey = "Size " + ct.getSanPhamChiTiet().getKichCo().getGiaTri();
                    long qty = ct.getSoLuong() != null ? ct.getSoLuong() : 1;
                    sizeMap.put(sizeKey, sizeMap.getOrDefault(sizeKey, 0L) + qty);
                }
            }
        }
        return sizeMap;
    }

    private Map<String, Long> calculateColorSales(List<HoaDon> completedOrders) {
        Map<String, Long> colorMap = new LinkedHashMap<>();
        for (HoaDon h : completedOrders) {
            for (HoaDonChiTiet ct : h.getChiTietHoaDons()) {
                if (ct.getSanPhamChiTiet() != null && ct.getSanPhamChiTiet().getMauSac() != null) {
                    String colorKey = ct.getSanPhamChiTiet().getMauSac().getTenMau();
                    long qty = ct.getSoLuong() != null ? ct.getSoLuong() : 1;
                    colorMap.put(colorKey, colorMap.getOrDefault(colorKey, 0L) + qty);
                }
            }
        }
        return colorMap;
    }

    private ShippingAnalyticsDTO calculateShippingStats(List<HoaDon> ordersInPeriod) {
        double totalShippingFee = 0.0;
        long activeShipments = 0;
        Map<String, Long> carrierCounts = new LinkedHashMap<>();
        Map<String, Double> carrierFees = new LinkedHashMap<>();

        for (HoaDon h : ordersInPeriod) {
            if (h.getTrangThai() != null && h.getTrangThai() == 2) {
                activeShipments++;
            }

            String addr = h.getDiaChiGiao() != null ? h.getDiaChiGiao() : "";
            boolean isPOS = (h.getMaHoaDon() != null && h.getMaHoaDon().toUpperCase().contains("POS")) || addr.toLowerCase().contains("quầy");
            
            double fee = (h.getPhiShip() != null && h.getPhiShip().compareTo(BigDecimal.ZERO) > 0)
                    ? h.getPhiShip().doubleValue()
                    : 0.0;

            if (fee > 0 || (!isPOS && !addr.trim().isEmpty())) {
                String carrier = parseCarrier(addr);
                totalShippingFee += fee;
                carrierCounts.put(carrier, carrierCounts.getOrDefault(carrier, 0L) + 1);
                carrierFees.put(carrier, carrierFees.getOrDefault(carrier, 0.0) + fee);
            }
        }

        long totalShippingOrders = carrierCounts.values().stream().mapToLong(Long::longValue).sum();
        double avgFee = totalShippingOrders > 0 ? (totalShippingFee / totalShippingOrders) : 0.0;

        return ShippingAnalyticsDTO.builder()
                .totalShippingFee(totalShippingFee)
                .carrierCounts(carrierCounts)
                .carrierFees(carrierFees)
                .activeShipments(activeShipments)
                .averageFee(avgFee)
                .build();
    }

    private String parseCarrier(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) return "Giao Hàng Nhanh (GHN)";
        if (deliveryAddress.contains("GHTK") || deliveryAddress.toLowerCase().contains("tiết kiệm")) {
            return "Giao Hàng Tiết Kiệm (GHTK)";
        }
        if (deliveryAddress.contains("Viettel") || deliveryAddress.toLowerCase().contains("viettelpost")) {
            return "Viettel Post";
        }
        if (deliveryAddress.contains("Shopee") || deliveryAddress.toLowerCase().contains("spx")) {
            return "Shopee Xpress (SPX)";
        }
        Pattern p = Pattern.compile("Vận chuyển:\s*([^\\-\\)]+)");
        Matcher m = p.matcher(deliveryAddress);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "Giao Hàng Nhanh (GHN)";
    }

    private TimeSeriesData generateTimeSeriesData(
            String period,
            LocalDateTime start,
            LocalDateTime end,
            List<HoaDon> completedOrders,
            List<HoaDon> allOrdersInPeriod) {

        List<String> labels = new ArrayList<>();
        List<Double> revenues = new ArrayList<>();
        List<Double> profits = new ArrayList<>();
        List<Long> orders = new ArrayList<>();

        if ("today".equals(period) || "yesterday".equals(period)) {
            // 24 hours slots
            for (int h = 0; h < 24; h++) {
                labels.add(String.format("%02d:00", h));
                revenues.add(0.0);
                profits.add(0.0);
                orders.add(0L);
            }

            for (HoaDon hd : completedOrders) {
                if (hd.getNgayTao() != null) {
                    int hour = hd.getNgayTao().getHour();
                    double rev = hd.getTongTien() != null ? hd.getTongTien().doubleValue() : 0.0;
                    double cogs = hd.getChiTietHoaDons().stream().mapToDouble(d -> {
                        BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
                        int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
                        return cost.doubleValue() * qty;
                    }).sum();

                    revenues.set(hour, revenues.get(hour) + rev);
                    profits.set(hour, profits.get(hour) + (rev - cogs));
                    orders.set(hour, orders.get(hour) + 1);
                }
            }
        } else if ("7days".equals(period) || "30days".equals(period) || "month".equals(period) || "last_month".equals(period) || "custom".equals(period)) {
            LocalDate cur = start.toLocalDate();
            LocalDate last = end.toLocalDate();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
            Map<LocalDate, Integer> dateIndexMap = new HashMap<>();

            int idx = 0;
            while (!cur.isAfter(last)) {
                labels.add(cur.format(fmt));
                revenues.add(0.0);
                profits.add(0.0);
                orders.add(0L);
                dateIndexMap.put(cur, idx);
                idx++;
                cur = cur.plusDays(1);
            }

            for (HoaDon hd : completedOrders) {
                if (hd.getNgayTao() != null) {
                    LocalDate oDate = hd.getNgayTao().toLocalDate();
                    Integer targetIdx = dateIndexMap.get(oDate);
                    if (targetIdx != null) {
                        double rev = hd.getTongTien() != null ? hd.getTongTien().doubleValue() : 0.0;
                        double cogs = hd.getChiTietHoaDons().stream().mapToDouble(d -> {
                            BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
                            int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
                            return cost.doubleValue() * qty;
                        }).sum();

                        revenues.set(targetIdx, revenues.get(targetIdx) + rev);
                        profits.set(targetIdx, profits.get(targetIdx) + (rev - cogs));
                        orders.set(targetIdx, orders.get(targetIdx) + 1);
                    }
                }
            }
        } else { // "year"
            for (int m = 1; m <= 12; m++) {
                labels.add("T" + m);
                revenues.add(0.0);
                profits.add(0.0);
                orders.add(0L);
            }

            for (HoaDon hd : completedOrders) {
                if (hd.getNgayTao() != null) {
                    int mIdx = hd.getNgayTao().getMonthValue() - 1;
                    double rev = hd.getTongTien() != null ? hd.getTongTien().doubleValue() : 0.0;
                    double cogs = hd.getChiTietHoaDons().stream().mapToDouble(d -> {
                        BigDecimal cost = d.getGiaNhap() != null ? d.getGiaNhap() : (d.getDonGia() != null ? d.getDonGia().multiply(new BigDecimal("0.6")) : BigDecimal.ZERO);
                        int qty = d.getSoLuong() != null ? d.getSoLuong() : 0;
                        return cost.doubleValue() * qty;
                    }).sum();

                    revenues.set(mIdx, revenues.get(mIdx) + rev);
                    profits.set(mIdx, profits.get(mIdx) + (rev - cogs));
                    orders.set(mIdx, orders.get(mIdx) + 1);
                }
            }
        }

        return new TimeSeriesData(labels, revenues, profits, orders);
    }

    private LocalDateTime parseDateTime(String str, LocalDateTime fallback, boolean isStart) {
        if (str == null || str.trim().isEmpty()) return fallback;
        try {
            if (str.length() == 10) {
                LocalDate d = LocalDate.parse(str);
                return isStart ? d.atStartOfDay() : d.atTime(23, 59, 59, 999999999);
            }
            return LocalDateTime.parse(str);
        } catch (Exception e) {
            return fallback;
        }
    }

    private static class TimeSeriesData {
        List<String> labels;
        List<Double> revenue;
        List<Double> profit;
        List<Long> orders;

        TimeSeriesData(List<String> labels, List<Double> revenue, List<Double> profit, List<Long> orders) {
            this.labels = labels;
            this.revenue = revenue;
            this.profit = profit;
            this.orders = orders;
        }
    }
}
