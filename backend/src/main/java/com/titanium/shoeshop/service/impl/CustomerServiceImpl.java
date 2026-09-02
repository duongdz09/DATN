package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.CustomerService;

import com.titanium.shoeshop.dto.CustomerRequest;
import com.titanium.shoeshop.dto.CustomerResponse;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.VaiTro;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.VaiTroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;
    private final com.titanium.shoeshop.repository.HoaDonRepository hoaDonRepository;
    private final com.titanium.shoeshop.repository.DiaChiKhachHangRepository diaChiKhachHangRepository;
    private final com.titanium.shoeshop.repository.VoucherRepository voucherRepository;

    private static final String ROLE_CUSTOMER = "CUSTOMER";

    @Transactional
    public Page<CustomerResponse> getCustomers(String keyword, Boolean active, String hangThanhVien, Pageable pageable) {
        Page<NguoiDung> users = nguoiDungRepository.searchUsersByRole(ROLE_CUSTOMER, keyword, active, hangThanhVien, pageable);
        return users.map(this::mapToResponse);
    }

    @Transactional
    public CustomerResponse getCustomerById(Long id) {
        NguoiDung user = getCustomerEntity(id);
        return mapToResponse(user);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        // Validate uniqueness
        if (nguoiDungRepository.findByTenDangNhap(request.getTenDangNhap()).isPresent()) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại trong hệ thống");
        }
        if (nguoiDungRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email đã được đăng ký bởi tài khoản khác");
        }

        VaiTro role = vaiTroRepository.findByTenVaiTro(ROLE_CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò khách hàng 'CUSTOMER' trong hệ thống"));

        int points = request.getDiemTichLuy() != null ? request.getDiemTichLuy() : 0;
        String rank = (request.getHangThanhVien() != null && !request.getHangThanhVien().trim().isEmpty())
                ? request.getHangThanhVien().trim().toUpperCase() : "BRONZE";

        NguoiDung user = NguoiDung.builder()
                .tenDangNhap(request.getTenDangNhap())
                .matKhau(request.getMatKhau() != null ? request.getMatKhau() : "123456") // Mật khẩu mặc định
                .email(request.getEmail())
                .hoTen(request.getHoTen())
                .soDienThoai(request.getSoDienThoai())
                .anhDaiDien(request.getAnhDaiDien())
                .vaiTro(role)
                .diemTichLuy(points)
                .hangThanhVien(rank)
                .trangThaiHoatDong(request.getTrangThaiHoatDong() != null ? request.getTrangThaiHoatDong() : true)
                .build();

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        NguoiDung user = getCustomerEntity(id);

        // Validate uniqueness excluding current user
        nguoiDungRepository.findByTenDangNhap(request.getTenDangNhap())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Tên đăng nhập đã tồn tại trong hệ thống");
                    }
                });

        nguoiDungRepository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Email đã được đăng ký bởi tài khoản khác");
                    }
                });

        user.setTenDangNhap(request.getTenDangNhap());
        if (request.getMatKhau() != null && !request.getMatKhau().trim().isEmpty()) {
            user.setMatKhau(request.getMatKhau());
        }
        user.setEmail(request.getEmail());
        user.setHoTen(request.getHoTen());
        user.setSoDienThoai(request.getSoDienThoai());
        user.setAnhDaiDien(request.getAnhDaiDien());
        
        int points = request.getDiemTichLuy() != null ? request.getDiemTichLuy() : 0;
        user.setDiemTichLuy(points);
        if (request.getHangThanhVien() != null && !request.getHangThanhVien().trim().isEmpty()) {
            user.setHangThanhVien(request.getHangThanhVien().trim().toUpperCase());
        }
        
        if (request.getTrangThaiHoatDong() != null) {
            user.setTrangThaiHoatDong(request.getTrangThaiHoatDong());
        }

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        NguoiDung user = getCustomerEntity(id);
        nguoiDungRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public java.util.List<com.titanium.shoeshop.dto.VoucherResponse> getExclusiveVouchersForCustomer(Long id) {
        NguoiDung user = getCustomerEntity(id);
        String rank = user.getHangThanhVien();
        int userWeight = getRankWeight(rank);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        return voucherRepository.findAll().stream()
                .filter(v -> v.getTrangThai() != null && v.getTrangThai() == 1)
                .filter(v -> v.getNgayKetThuc() != null && v.getNgayKetThuc().isAfter(now))
                .filter(v -> v.getSoLuong() != null && v.getSoLuong() > 0)
                .filter(v -> {
                    String req = v.getHangThanhVienApDung();
                    if (req == null || req.trim().isEmpty() || "ALL".equalsIgnoreCase(req)) return true;
                    return userWeight >= getRankWeight(req);
                })
                .map(v -> com.titanium.shoeshop.dto.VoucherResponse.builder()
                        .id(v.getId())
                        .maVoucher(v.getMaVoucher())
                        .tenVoucher(v.getTenVoucher())
                        .loaiVoucher(v.getLoaiVoucher())
                        .giaTriGiam(v.getGiaTriGiam())
                        .giaTriGiamToiDa(v.getGiaTriGiamToiDa())
                        .donToiThieu(v.getDonToiThieu())
                        .soLuong(v.getSoLuong())
                        .ngayBatDau(v.getNgayBatDau())
                        .ngayKetThuc(v.getNgayKetThuc())
                        .trangThai(v.getTrangThai())
                        .hangThanhVienApDung(v.getHangThanhVienApDung())
                        .build()
                )
                .collect(java.util.stream.Collectors.toList());
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 1800000)
    @Transactional
    public void evaluateAllCustomersLoyalty() {
        try {
            var customers = nguoiDungRepository.findAll().stream()
                    .filter(u -> u.getVaiTro() != null && ROLE_CUSTOMER.equals(u.getVaiTro().getTenVaiTro()))
                    .collect(java.util.stream.Collectors.toList());
            for (NguoiDung c : customers) {
                evaluateAndSyncCustomerLoyalty(c);
            }
        } catch (Exception e) {
            // log error
        }
    }

    private NguoiDung getCustomerEntity(Long id) {
        NguoiDung user = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));
        if (!ROLE_CUSTOMER.equals(user.getVaiTro().getTenVaiTro())) {
            throw new BadRequestException("Người dùng có ID: " + id + " không phải là khách hàng");
        }
        return user;
    }

    private int getRankWeight(String rank) {
        if (rank == null) return 0;
        String upper = rank.trim().toUpperCase();
        if ("DIAMOND".equals(upper)) return 3;
        if ("GOLD".equals(upper)) return 2;
        if ("SILVER".equals(upper)) return 1;
        return 0; // BRONZE
    }

    private String evaluateAndSyncCustomerLoyalty(NguoiDung u) {
        var completedOrders = hoaDonRepository.findByKhachHangIdAndTrangThai(u.getId(), 3);
        java.math.BigDecimal totalSpent = completedOrders.stream()
                .map(h -> h.getTongTien() != null ? h.getTongTien() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        int orderCount = completedOrders.size();

        java.time.LocalDateTime lastOrderDate = completedOrders.stream()
                .map(com.titanium.shoeshop.entity.HoaDon::getNgayTao)
                .filter(java.util.Objects::nonNull)
                .max(java.time.LocalDateTime::compareTo)
                .orElse(null);

        long daysSinceLastOrder = 0;
        if (lastOrderDate != null) {
            daysSinceLastOrder = java.time.temporal.ChronoUnit.DAYS.between(lastOrderDate, java.time.LocalDateTime.now());
        } else if (u.getNgayTao() != null) {
            daysSinceLastOrder = java.time.temporal.ChronoUnit.DAYS.between(u.getNgayTao(), java.time.LocalDateTime.now());
        }

        // Base Rank by cumulative spending and completed order count
        String baseRank = "BRONZE";
        if (totalSpent.compareTo(new java.math.BigDecimal("15000000")) >= 0 && orderCount >= 8) {
            baseRank = "DIAMOND";
        } else if (totalSpent.compareTo(new java.math.BigDecimal("6000000")) >= 0 && orderCount >= 4) {
            baseRank = "GOLD";
        } else if (totalSpent.compareTo(new java.math.BigDecimal("2000000")) >= 0 && orderCount >= 2) {
            baseRank = "SILVER";
        }

        // Apply Maintenance & Inactivity Downgrade (Over 60 days without purchase)
        String effectiveRank = baseRank;
        if (daysSinceLastOrder > 60) {
            if ("DIAMOND".equals(baseRank)) {
                effectiveRank = daysSinceLastOrder > 120 ? "SILVER" : "GOLD";
            } else if ("GOLD".equals(baseRank)) {
                effectiveRank = daysSinceLastOrder > 120 ? "BRONZE" : "SILVER";
            } else if ("SILVER".equals(baseRank)) {
                effectiveRank = "BRONZE";
            }
        }

        if (!effectiveRank.equalsIgnoreCase(u.getHangThanhVien())) {
            u.setHangThanhVien(effectiveRank);
            nguoiDungRepository.save(u);
        }
        return effectiveRank;
    }

    private CustomerResponse mapToResponse(NguoiDung u) {
        String defaultAddr = "Chưa cập nhật địa chỉ";
        java.util.List<com.titanium.shoeshop.dto.DiaChiKhachHangDTO> addressDTOList = new java.util.ArrayList<>();

        try {
            var addresses = diaChiKhachHangRepository.findAllByUserIdOrdered(u.getId());
            if (!addresses.isEmpty()) {
                addressDTOList = addresses.stream().map(d -> com.titanium.shoeshop.dto.DiaChiKhachHangDTO.builder()
                        .id(d.getId())
                        .idNguoiDung(u.getId())
                        .tenNguoiNhan(d.getTenNguoiNhan())
                        .soDienThoaiNhan(d.getSoDienThoaiNhan())
                        .tinhThanhPho(d.getTinhThanhPho())
                        .quanHuyen(d.getQuanHuyen())
                        .phuongXa(d.getPhuongXa())
                        .diaChiChiTiet(d.getDiaChiChiTiet())
                        .diaChiDayDu(d.getDiaChiDayDu())
                        .tenGoiNho(d.getTenGoiNho() != null ? d.getTenGoiNho() : "Nhà riêng")
                        .laMacDinh(Boolean.TRUE.equals(d.getLaMacDinh()))
                        .ngayTao(d.getNgayTao())
                        .ngayCapNhat(d.getNgayCapNhat())
                        .build()
                ).collect(java.util.stream.Collectors.toList());

                var defaultEntity = addresses.stream().filter(a -> Boolean.TRUE.equals(a.getLaMacDinh())).findFirst();
                if (defaultEntity.isPresent()) {
                    defaultAddr = defaultEntity.get().getDiaChiDayDu();
                } else {
                    defaultAddr = addresses.get(0).getDiaChiDayDu();
                }
            } else {
                // Fallback to order history if no saved address
                var orders = hoaDonRepository.findAll().stream()
                        .filter(h -> h.getKhachHang() != null && h.getKhachHang().getId().equals(u.getId()) && h.getDiaChiGiao() != null && !h.getDiaChiGiao().trim().isEmpty() && !h.getDiaChiGiao().contains("quầy"))
                        .sorted((a, b) -> b.getId().compareTo(a.getId()))
                        .findFirst();
                if (orders.isPresent()) {
                    defaultAddr = orders.get().getDiaChiGiao();
                }
            }
        } catch (Exception e) {
            // fallback
        }

        // Calculate detailed loyalty analytics
        var completedOrders = hoaDonRepository.findByKhachHangIdAndTrangThai(u.getId(), 3);
        java.math.BigDecimal totalSpent = completedOrders.stream()
                .map(h -> h.getTongTien() != null ? h.getTongTien() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        int orderCount = completedOrders.size();

        java.time.LocalDateTime lastOrderDate = completedOrders.stream()
                .map(com.titanium.shoeshop.entity.HoaDon::getNgayTao)
                .filter(java.util.Objects::nonNull)
                .max(java.time.LocalDateTime::compareTo)
                .orElse(null);

        long daysSinceLastOrder = 0;
        if (lastOrderDate != null) {
            daysSinceLastOrder = java.time.temporal.ChronoUnit.DAYS.between(lastOrderDate, java.time.LocalDateTime.now());
        } else if (u.getNgayTao() != null) {
            daysSinceLastOrder = java.time.temporal.ChronoUnit.DAYS.between(u.getNgayTao(), java.time.LocalDateTime.now());
        }

        String currentRank = evaluateAndSyncCustomerLoyalty(u);
        String discountRate = "0%";
        String nextRank = null;
        java.math.BigDecimal targetSpent = java.math.BigDecimal.ZERO;
        int targetOrders = 0;

        if ("DIAMOND".equalsIgnoreCase(currentRank)) {
            discountRate = "10%";
            nextRank = null;
        } else if ("GOLD".equalsIgnoreCase(currentRank)) {
            discountRate = "5%";
            nextRank = "DIAMOND";
            targetSpent = new java.math.BigDecimal("15000000");
            targetOrders = 8;
        } else if ("SILVER".equalsIgnoreCase(currentRank)) {
            discountRate = "2%";
            nextRank = "GOLD";
            targetSpent = new java.math.BigDecimal("6000000");
            targetOrders = 4;
        } else {
            discountRate = "0%";
            nextRank = "SILVER";
            targetSpent = new java.math.BigDecimal("2000000");
            targetOrders = 2;
        }

        java.math.BigDecimal moneyNeeded = java.math.BigDecimal.ZERO;
        int ordersNeeded = 0;
        double progressPercent = 100.0;

        if (nextRank != null) {
            moneyNeeded = targetSpent.subtract(totalSpent);
            if (moneyNeeded.compareTo(java.math.BigDecimal.ZERO) < 0) moneyNeeded = java.math.BigDecimal.ZERO;
            ordersNeeded = Math.max(0, targetOrders - orderCount);

            double spendRatio = targetSpent.compareTo(java.math.BigDecimal.ZERO) > 0 
                    ? Math.min(1.0, totalSpent.doubleValue() / targetSpent.doubleValue()) : 1.0;
            double orderRatio = targetOrders > 0 ? Math.min(1.0, (double) orderCount / targetOrders) : 1.0;
            progressPercent = Math.round((spendRatio * 0.7 + orderRatio * 0.3) * 100.0);
        }

        java.time.LocalDateTime maintenanceDeadline = lastOrderDate != null ? lastOrderDate.plusDays(60) : null;
        boolean isDowngradeWarning = (!"BRONZE".equalsIgnoreCase(currentRank)) && (daysSinceLastOrder >= 45);

        return CustomerResponse.builder()
                .id(u.getId())
                .tenDangNhap(u.getTenDangNhap())
                .email(u.getEmail())
                .hoTen(u.getHoTen())
                .soDienThoai(u.getSoDienThoai())
                .anhDaiDien(u.getAnhDaiDien())
                .diaChiMacDinh(defaultAddr)
                .diemTichLuy(u.getDiemTichLuy())
                .hangThanhVien(currentRank)
                .trangThaiHoatDong(u.getTrangThaiHoatDong())
                .ngayTao(u.getNgayTao())
                .danhSachDiaChi(addressDTOList)
                .tongChiTieu(totalSpent)
                .soDonHang(orderCount)
                .ngayMuaGanNhat(lastOrderDate)
                .soNgayChuaMua(daysSinceLastOrder)
                .hanDuyTriHang(maintenanceDeadline)
                .canhBaoGiamHang(isDowngradeWarning)
                .tienCanDeLenHang(moneyNeeded)
                .donCanDeLenHang(ordersNeeded)
                .hangTiepTheo(nextRank)
                .tiLeTienTrinh(progressPercent)
                .chietKhauHang(discountRate)
                .build();
    }
}
