package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VoucherRepository voucherRepository;
    private final VoucherService voucherService;

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(String keyword, Integer status, String orderType, Pageable pageable) {
        Page<HoaDon> orders = hoaDonRepository.searchOrders(keyword, status, orderType, pageable);
        return orders.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));
        return mapToResponse(order);
    }

    public OrderResponse createOrder(OrderRequest request) {
        // Generate unique order code
        String prefix = (request.getStaffUserId() != null) ? "HD-POS-" : "HD-WEB-";
        String orderCode = prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        NguoiDung customer = null;
        if (request.getCustomerUserId() != null) {
            customer = nguoiDungRepository.findById(request.getCustomerUserId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với ID: " + request.getCustomerUserId()));
        }

        NguoiDung staff = null;
        if (request.getStaffUserId() != null) {
            staff = nguoiDungRepository.findById(request.getStaffUserId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên với ID: " + request.getStaffUserId()));
        }

        Integer status = request.getStatus() != null ? request.getStatus() : 3; // Default complete for POS

        HoaDon order = HoaDon.builder()
                .maHoaDon(orderCode)
                .hoTenNguoiNhan(request.getCustomerName())
                .soDienThoaiNhan(request.getCustomerPhone())
                .diaChiGiao(request.getDeliveryAddress())
                .ngayTao(LocalDateTime.now())
                .phuongThucThanhToan(request.getPaymentMethod())
                .trangThai(status)
                .ghiChu(request.getNote())
                .khachHang(customer)
                .nhanVien(staff)
                .chiTietHoaDons(new ArrayList<>())
                .tongTien(BigDecimal.ZERO)
                .tienGiamGia(BigDecimal.ZERO)
                .build();

        boolean isPos = request.getStaffUserId() != null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<HoaDonChiTiet> detailEntities = new ArrayList<>();

        for (OrderDetailRequest detailReq : request.getOrderDetails()) {
            SanPhamChiTiet variant = sanPhamChiTietRepository.findById(detailReq.getProductVariantId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm chi tiết ID: " + detailReq.getProductVariantId()));

            if (!isPos) {
                // Inventory Check (only for WEB orders, POS reserves stock in real-time)
                if (variant.getSoLuongTon() < detailReq.getQuantity()) {
                    throw new RuntimeException("Sản phẩm '" + variant.getSanPham().getTenSanPham() +
                            "' (SKU: " + variant.getMaSku() + ") chỉ còn " + variant.getSoLuongTon() + " sản phẩm trong kho.");
                }

                // Deduct Stock (only for WEB orders)
                variant.setSoLuongTon(variant.getSoLuongTon() - detailReq.getQuantity());
                sanPhamChiTietRepository.save(variant);
            }

            BigDecimal subTotal = variant.getGiaBan().multiply(BigDecimal.valueOf(detailReq.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            HoaDonChiTiet orderDetail = HoaDonChiTiet.builder()
                    .hoaDon(order)
                    .sanPhamChiTiet(variant)
                    .soLuong(detailReq.getQuantity())
                    .donGia(variant.getGiaBan())
                    .giaNhap(variant.getGiaNhap() != null ? variant.getGiaNhap() : variant.getGiaBan().multiply(new java.math.BigDecimal("0.6")))
                    .build();

            detailEntities.add(orderDetail);
        }

        // Voucher application
        Voucher voucher = null;
        BigDecimal tienGiamGia = BigDecimal.ZERO;
        if (request.getVoucherCode() != null && !request.getVoucherCode().trim().isEmpty()) {
            String code = request.getVoucherCode().trim().toUpperCase();
            // Validate voucher first
            voucherService.validateAndCalculateDiscount(code, totalAmount);
            // Fetch voucher entity
            voucher = voucherRepository.findByMaVoucherAndTrangThai(code, 1)
                    .orElseThrow(() -> new RuntimeException("Mã voucher không tồn tại"));
            // Calculate actual discount
            tienGiamGia = voucherService.calculateDiscountAmount(voucher, totalAmount);
            
            // Deduct voucher quantity
            voucher.setSoLuong(voucher.getSoLuong() - 1);
            voucherRepository.save(voucher);
        }

        BigDecimal finalPayable = totalAmount.subtract(tienGiamGia);
        if (finalPayable.compareTo(BigDecimal.ZERO) < 0) {
            finalPayable = BigDecimal.ZERO;
        }

        order.setTongTien(finalPayable);
        order.setTienGiamGia(tienGiamGia);
        order.setVoucher(voucher);
        order.setChiTietHoaDons(detailEntities);

        HoaDon savedOrder = hoaDonRepository.save(order);
        return mapToResponse(savedOrder);
    }

    public OrderResponse updateOrderStatus(Long id, Integer newStatus) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));

        Integer oldStatus = order.getTrangThai();
        
        if (oldStatus.equals(newStatus)) {
            return mapToResponse(order);
        }

        // Restore Stock if order is Cancelled (Status 4)
        if (newStatus == 4 && !oldStatus.equals(4)) {
            for (HoaDonChiTiet detail : order.getChiTietHoaDons()) {
                SanPhamChiTiet variant = detail.getSanPhamChiTiet();
                variant.setSoLuongTon(variant.getSoLuongTon() + detail.getSoLuong());
                sanPhamChiTietRepository.save(variant);
            }
            // Restore Voucher
            if (order.getVoucher() != null) {
                Voucher v = order.getVoucher();
                v.setSoLuong(v.getSoLuong() + 1);
                voucherRepository.save(v);
            }
        }
        // Deduct Stock again if order is restored from Cancelled
        else if (oldStatus == 4 && !newStatus.equals(4)) {
            for (HoaDonChiTiet detail : order.getChiTietHoaDons()) {
                SanPhamChiTiet variant = detail.getSanPhamChiTiet();
                if (variant.getSoLuongTon() < detail.getSoLuong()) {
                    throw new RuntimeException("Không thể mở lại đơn hàng! Sản phẩm '" + 
                            variant.getSanPham().getTenSanPham() + "' không đủ số lượng tồn trong kho.");
                }
                variant.setSoLuongTon(variant.getSoLuongTon() - detail.getSoLuong());
                sanPhamChiTietRepository.save(variant);
            }
            // Re-deduct Voucher
            if (order.getVoucher() != null) {
                Voucher v = order.getVoucher();
                if (v.getSoLuong() <= 0) {
                    throw new RuntimeException("Không thể mở lại đơn hàng! Mã voucher đã hết lượt sử dụng.");
                }
                v.setSoLuong(v.getSoLuong() - 1);
                voucherRepository.save(v);
            }
        }

        order.setTrangThai(newStatus);
        HoaDon saved = hoaDonRepository.save(order);
        return mapToResponse(saved);
    }

    public OrderResponse updateOrderPaymentMethod(Long id, String paymentMethod) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn với ID: " + id));
        order.setPhuongThucThanhToan(paymentMethod);
        HoaDon saved = hoaDonRepository.save(order);
        return mapToResponse(saved);
    }

    private OrderResponse mapToResponse(HoaDon h) {
        List<OrderDetailResponse> details = h.getChiTietHoaDons().stream().map(d -> {
            SanPhamChiTiet v = d.getSanPhamChiTiet();
            BigDecimal subTotal = d.getDonGia().multiply(BigDecimal.valueOf(d.getSoLuong()));
            return OrderDetailResponse.builder()
                    .id(d.getId())
                    .productVariantId(v.getId())
                    .sku(v.getMaSku())
                    .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                    .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                    .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                    .quantity(d.getSoLuong())
                    .unitPrice(d.getDonGia())
                    .subTotal(subTotal)
                    .build();
        }).collect(Collectors.toList());

        return OrderResponse.builder()
                .id(h.getId())
                .orderCode(h.getMaHoaDon())
                .customerName(h.getHoTenNguoiNhan())
                .customerPhone(h.getSoDienThoaiNhan())
                .deliveryAddress(h.getDiaChiGiao())
                .createdDate(h.getNgayTao())
                .totalAmount(h.getTongTien())
                .paymentMethod(h.getPhuongThucThanhToan())
                .status(h.getTrangThai())
                .note(h.getGhiChu())
                .customerUsername(h.getKhachHang() != null ? h.getKhachHang().getTenDangNhap() : "Khách lẻ")
                .staffName(h.getNhanVien() != null ? h.getNhanVien().getHoTen() : "Hệ thống")
                .voucherCode(h.getVoucher() != null ? h.getVoucher().getMaVoucher() : null)
                .tienGiamGia(h.getTienGiamGia() != null ? h.getTienGiamGia() : BigDecimal.ZERO)
                .orderDetails(details)
                .build();
    }
}
