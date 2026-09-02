package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.VoucherService;
import com.titanium.shoeshop.service.OrderService;
import com.titanium.shoeshop.service.VoucherStreamService;
import com.titanium.shoeshop.service.EmailService;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final VoucherRepository voucherRepository;
    private final VoucherService voucherService;
    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final VoucherStreamService voucherStreamService;
    private final EmailService emailService;

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(String keyword, Integer status, String paymentMethod, String orderType, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<HoaDon> orders = hoaDonRepository.searchOrders(keyword, status, paymentMethod, orderType, startDate, endDate, pageable);
        return orders.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Long> getStatusCounts(String keyword, String orderType, LocalDateTime startDate, LocalDateTime endDate) {
        List<Object[]> rawCounts = hoaDonRepository.countOrdersByStatusGrouped(keyword, orderType, startDate, endDate);
        java.util.Map<String, Long> countsMap = new java.util.HashMap<>();
        
        long total = 0;
        long pendingPos = 0;      // 10 or draft POS
        long pendingConfirm = 0;  // 0
        long confirmed = 0;       // 1
        long waitingPickup = 0;   // 6
        long shipping = 0;        // 2
        long delivered = 0;       // 3
        long failed = 0;          // 5
        long completed = 0;       // 7 (or 3)
        long cancelled = 0;       // 4
        long refund = 0;          // 8

        for (Object[] row : rawCounts) {
            Integer st = (Integer) row[0];
            Long count = ((Number) row[1]).longValue();
            if (st != null) {
                total += count;
                switch (st) {
                    case 0: pendingConfirm += count; break;
                    case 1: confirmed += count; break;
                    case 2: shipping += count; break;
                    case 3: delivered += count; completed += count; break; // Map 3 to both delivered & completed if 7 isn't explicitly used
                    case 4: cancelled += count; break;
                    case 5: failed += count; break;
                    case 6: waitingPickup += count; break;
                    case 7: completed += count; break;
                    case 8: refund += count; break;
                    case 10: pendingPos += count; break;
                    default: break;
                }
            }
        }

        countsMap.put("all", total);
        countsMap.put("pendingPos", pendingPos);
        countsMap.put("pendingConfirm", pendingConfirm);
        countsMap.put("confirmed", confirmed);
        countsMap.put("waitingPickup", waitingPickup);
        countsMap.put("shipping", shipping);
        countsMap.put("delivered", delivered);
        countsMap.put("failed", failed);
        countsMap.put("completed", completed);
        countsMap.put("cancelled", cancelled);
        countsMap.put("refund", refund);

        return countsMap;
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn với ID: " + id));
        return mapToResponse(order);
    }

    public OrderResponse createOrder(OrderRequest request) {
        // Fetch active promotions
        LocalDateTime now = LocalDateTime.now();
        List<DotGiamGia> activePromotions = dotGiamGiaRepository.findActivePromotions(now);
        java.util.Map<Long, Integer> variantDiscountMap = new java.util.HashMap<>();
        for (DotGiamGia promo : activePromotions) {
            if (promo.getSanPhamChiTiets() != null) {
                for (SanPhamChiTiet variant : promo.getSanPhamChiTiets()) {
                    int currentMax = variantDiscountMap.getOrDefault(variant.getId(), 0);
                    if (promo.getGiaTriGiam() != null && promo.getGiaTriGiam() > currentMax) {
                        variantDiscountMap.put(variant.getId(), promo.getGiaTriGiam());
                    }
                }
            }
        }

        // Generate unique order code
        String prefix = (request.getStaffUserId() != null) ? "HD-POS-" : "HD-WEB-";
        String orderCode = prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        NguoiDung customer = null;
        if (request.getCustomerUserId() != null) {
            customer = nguoiDungRepository.findById(request.getCustomerUserId()).orElse(null);
        }
        if (customer == null && request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            customer = nguoiDungRepository.findByEmail(request.getEmail().trim()).orElse(null);
        }
        if (customer == null && request.getCustomerPhone() != null && !request.getCustomerPhone().trim().isEmpty()) {
            String phone = request.getCustomerPhone().trim();
            customer = nguoiDungRepository.findAll().stream()
                    .filter(u -> phone.equals(u.getSoDienThoai()))
                    .findFirst()
                    .orElse(null);
        }

        String orderEmail = request.getEmail();
        if ((orderEmail == null || orderEmail.trim().isEmpty()) && customer != null) {
            orderEmail = customer.getEmail();
        }

        if (customer != null && Boolean.FALSE.equals(customer.getTrangThaiHoatDong())) {
            throw new BadRequestException("Tài khoản của bạn (" + (customer.getHoTen() != null ? customer.getHoTen() : customer.getTenDangNhap()) + ") hiện đang bị KHÓA / NGỪNG HOẠT ĐỘNG. Không thể thực hiện đặt hàng!");
        }

        NguoiDung staff = null;
        if (request.getStaffUserId() != null) {
            staff = nguoiDungRepository.findById(request.getStaffUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + request.getStaffUserId()));
            if (Boolean.FALSE.equals(staff.getTrangThaiHoatDong())) {
                throw new BadRequestException("Tài khoản nhân viên (" + (staff.getHoTen() != null ? staff.getHoTen() : staff.getTenDangNhap()) + ") hiện đang bị KHÓA / NGỪNG HOẠT ĐỘNG. Không thể thao tác bán hàng!");
            }
        }

        Integer status = request.getStatus() != null ? request.getStatus() : 3; // Default complete for POS

        BigDecimal fee = BigDecimal.ZERO;
        if (request.getShippingFee() != null) {
            fee = request.getShippingFee();
        } else if (request.getDeliveryAddress() != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:Phí:\\s*|Phí ship:\\s*)([\\d,.]+)\\s*đ", java.util.regex.Pattern.CASE_INSENSITIVE)
                    .matcher(request.getDeliveryAddress());
            if (m.find()) {
                String raw = m.group(1).replace(".", "").replace(",", "");
                try {
                    fee = new BigDecimal(raw);
                } catch (Exception ignored) {}
            }
        }

        HoaDon order = HoaDon.builder()
                .maHoaDon(orderCode)
                .hoTenNguoiNhan(request.getCustomerName())
                .soDienThoaiNhan(request.getCustomerPhone())
                .diaChiGiao(request.getDeliveryAddress())
                .email(orderEmail)
                .ngayTao(LocalDateTime.now())
                .phuongThucThanhToan(request.getPaymentMethod())
                .trangThai(status)
                .ghiChu(request.getNote())
                .khachHang(customer)
                .nhanVien(staff)
                .chiTietHoaDons(new ArrayList<>())
                .tongTien(BigDecimal.ZERO)
                .tienGiamGia(BigDecimal.ZERO)
                .phiShip(fee)
                .build();

        boolean isPos = request.getStaffUserId() != null;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<HoaDonChiTiet> detailEntities = new ArrayList<>();

        for (OrderDetailRequest detailReq : request.getOrderDetails()) {
            SanPhamChiTiet variant = sanPhamChiTietRepository.findById(detailReq.getProductVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm chi tiết ID: " + detailReq.getProductVariantId()));

            if (!isPos) {
                // Đơn hàng Online: Check tồn kho thực tế (soLuongTon) trực tiếp
                if (variant.getSoLuongTon() < detailReq.getQuantity()) {
                    throw new IllegalArgumentException("Sản phẩm '" + variant.getSanPham().getTenSanPham() +
                            "' (SKU: " + variant.getMaSku() + ") chỉ còn " + variant.getSoLuongTon() + " đôi.");
                }

                // Nếu là thanh toán trực tuyến (VNPAY) và đã thanh toán thành công (status = 1 hoặc 3): Trừ tồn thực tế ngay lập tức
                boolean isVnpay = request.getPaymentMethod() != null && request.getPaymentMethod().toUpperCase().startsWith("VNPAY");
                boolean isPaidSuccess = (status == 1 || status == 3);
                if (isVnpay && isPaidSuccess) {
                    variant.setSoLuongTon(variant.getSoLuongTon() - detailReq.getQuantity());
                    sanPhamChiTietRepository.save(variant);
                    
                    // Tự động kiểm tra và hủy các đơn hàng COD chờ xác nhận khác nếu hết hàng
                    autoCancelOutOfStockCodOrders(variant.getId(), variant.getSoLuongTon());
                }
                // Nếu là COD: Không trừ tồn thực tế và không cộng tạm giữ (đơn hàng ở trạng thái 0)
            } else {
                // Đơn hàng POS: sản phẩm đã được tạm giữ khi thêm vào giỏ hàng POS
                // Thanh toán thành công -> trừ tồn thực tế và giải phóng lượng giữ tương ứng
                if (variant.getSoLuongTon() < detailReq.getQuantity()) {
                    throw new IllegalArgumentException("Sản phẩm '" + variant.getSanPham().getTenSanPham() +
                            "' (SKU: " + variant.getMaSku() + ") không đủ tồn kho thực tế để thanh toán (Tồn: " + variant.getSoLuongTon() + ").");
                }
                variant.setSoLuongTon(variant.getSoLuongTon() - detailReq.getQuantity());
                int newReserved = variant.getSoLuongTamGiu() - detailReq.getQuantity();
                variant.setSoLuongTamGiu(Math.max(0, newReserved));
                sanPhamChiTietRepository.save(variant);
            }

            BigDecimal originalPrice = variant.getGiaNiemYet() != null ? variant.getGiaNiemYet() : variant.getGiaBan();
            BigDecimal basePrice = variant.getGiaBan() != null ? variant.getGiaBan() : originalPrice;
            BigDecimal sellingPrice = basePrice;
            
            Integer discountPercent = variantDiscountMap.get(variant.getId());
            if (discountPercent != null && discountPercent > 0) {
                BigDecimal promoPrice = originalPrice.multiply(BigDecimal.valueOf(100 - discountPercent))
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                sellingPrice = basePrice.min(promoPrice);
            }

            BigDecimal subTotal = sellingPrice.multiply(BigDecimal.valueOf(detailReq.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            HoaDonChiTiet orderDetail = HoaDonChiTiet.builder()
                    .hoaDon(order)
                    .sanPhamChiTiet(variant)
                    .soLuong(detailReq.getQuantity())
                    .donGia(sellingPrice)
                    .giaNhap(variant.getGiaNhap() != null ? variant.getGiaNhap() : sellingPrice.multiply(new BigDecimal("0.6")))
                    .build();

            detailEntities.add(orderDetail);
        }

        // Membership Discount application
        BigDecimal tienGiamGiaThanhVien = BigDecimal.ZERO;
        if (customer != null) {
            String rank = customer.getHangThanhVien();
            double rate = 0.0;
            if ("SILVER".equalsIgnoreCase(rank)) rate = 0.02;
            else if ("GOLD".equalsIgnoreCase(rank)) rate = 0.05;
            else if ("DIAMOND".equalsIgnoreCase(rank)) rate = 0.10;
            
            if (rate > 0.0) {
                tienGiamGiaThanhVien = totalAmount.multiply(BigDecimal.valueOf(rate))
                        .setScale(2, java.math.RoundingMode.HALF_UP);
            }
        }

        // Voucher application
        Voucher voucher = null;
        BigDecimal tienGiamGiaVoucher = BigDecimal.ZERO;
        if (request.getVoucherCode() != null && !request.getVoucherCode().trim().isEmpty()) {
            String code = request.getVoucherCode().trim().toUpperCase();
            // Validate voucher first with customer tier eligibility
            String custRank = customer != null ? customer.getHangThanhVien() : "BRONZE";
            voucherService.validateAndCalculateDiscount(code, totalAmount, custRank);
            // Fetch voucher entity
            voucher = voucherRepository.findByMaVoucherAndTrangThai(code, 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Mã voucher không tồn tại"));
            // Calculate actual discount
            tienGiamGiaVoucher = voucherService.calculateDiscountAmount(voucher, totalAmount);
            
            // Deduct voucher quantity
            voucher.setSoLuong(voucher.getSoLuong() - 1);
            voucherRepository.save(voucher);
            voucherStreamService.broadcastChange();
        }

        BigDecimal manualDiscount = request.getManualDiscount() != null ? request.getManualDiscount() : BigDecimal.ZERO;
        BigDecimal totalDiscount = tienGiamGiaVoucher.add(tienGiamGiaThanhVien).add(manualDiscount);
        if (totalDiscount.compareTo(totalAmount) > 0) {
            totalDiscount = totalAmount;
        }

        BigDecimal finalPayable = totalAmount.subtract(totalDiscount);
        if (finalPayable.compareTo(BigDecimal.ZERO) < 0) {
            finalPayable = BigDecimal.ZERO;
        }

        // Append membership discount info to note
        String finalNote = request.getNote() != null ? request.getNote() : "";
        if (tienGiamGiaThanhVien.compareTo(BigDecimal.ZERO) > 0) {
            String memberInfo = " [Giảm hạng " + customer.getHangThanhVien() + ": -" + tienGiamGiaThanhVien.intValue() + "đ]";
            if (finalNote.isEmpty()) {
                finalNote = memberInfo.trim();
            } else {
                finalNote += memberInfo;
            }
        }

        order.setTongTien(finalPayable);
        order.setTienGiamGia(totalDiscount);
        order.setVoucher(voucher);
        order.setGhiChu(finalNote);
        order.setChiTietHoaDons(detailEntities);

        HoaDon savedOrder = hoaDonRepository.save(order);

        // Tích lũy điểm nếu đơn hàng được hoàn thành trực tiếp (Đơn POS bán lẻ tại quầy)
        if (savedOrder.getTrangThai() == 3 && savedOrder.getKhachHang() != null) {
            NguoiDung ordCustomer = savedOrder.getKhachHang();
            int pointsDiff = savedOrder.getTongTien().divide(new BigDecimal("100000"), 0, java.math.RoundingMode.DOWN).intValue();
            if (pointsDiff > 0) {
                int currentPoints = ordCustomer.getDiemTichLuy() != null ? ordCustomer.getDiemTichLuy() : 0;
                int nextPoints = currentPoints + pointsDiff;
                ordCustomer.setDiemTichLuy(nextPoints);
                ordCustomer.setHangThanhVien(calculateMembershipRank(nextPoints));
                nguoiDungRepository.save(ordCustomer);
            }
        }

        try {
            emailService.sendOrderConfirmationEmail(savedOrder);
        } catch (Exception e) {
            log.error("Lỗi khi gửi email xác nhận:", e);
        }

        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long id, Integer newStatus) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn với ID: " + id));

        Integer oldStatus = order.getTrangThai();
        
        if (oldStatus.equals(newStatus)) {
            return mapToResponse(order);
        }

        // Chặn chuyển đổi trạng thái nếu đơn hàng đã thuộc trạng thái kết thúc (Hoàn thành, Hủy, Giao thất bại)
        if (oldStatus == 3 || oldStatus == 4 || oldStatus == 5) {
            boolean isPosCancel = (order.getNhanVien() != null && oldStatus == 3 && newStatus == 4);
            if (!isPosCancel) {
                throw new IllegalArgumentException("Đơn hàng đã ở trạng thái kết thúc, không thể thay đổi tiến độ.");
            }
        }

        // Chặn Hủy đơn hàng khi đơn đã được bàn giao cho đơn vị vận chuyển (Status 2)
        if (oldStatus == 2 && newStatus == 4) {
            throw new IllegalArgumentException("Đơn hàng đã bàn giao cho đơn vị vận chuyển, không thể Hủy đơn! Vui lòng chọn 'Giao hàng thất bại / Khách không nhận' nếu không thể giao.");
        }

        // Cập nhật tồn kho dựa trên sự thay đổi trạng thái đơn hàng
        updateInventoryOnStatusChange(order, oldStatus, newStatus);

        // Points Accumulation / Deduction Logic
        if (order.getKhachHang() != null) {
            NguoiDung customer = order.getKhachHang();
            int pointsDiff = order.getTongTien().divide(new BigDecimal("100000"), 0, java.math.RoundingMode.DOWN).intValue();
            
            if (pointsDiff > 0) {
                int currentPoints = customer.getDiemTichLuy() != null ? customer.getDiemTichLuy() : 0;
                
                // Completed: add points
                if (newStatus == 3 && oldStatus != 3) {
                    int nextPoints = currentPoints + pointsDiff;
                    customer.setDiemTichLuy(nextPoints);
                    customer.setHangThanhVien(calculateMembershipRank(nextPoints));
                    nguoiDungRepository.save(customer);
                } 
                // Uncompleted: deduct points
                else if (oldStatus == 3 && newStatus != 3) {
                    int nextPoints = Math.max(0, currentPoints - pointsDiff);
                    customer.setDiemTichLuy(nextPoints);
                    customer.setHangThanhVien(calculateMembershipRank(nextPoints));
                    nguoiDungRepository.save(customer);
                }
            }
        }

        // Restore Voucher if order is Cancelled (Status 4) or Failed Delivery (Status 5)
        boolean isNewCancelledOrFailed = (newStatus == 4 || newStatus == 5);
        boolean isOldCancelledOrFailed = (oldStatus == 4 || oldStatus == 5);
        if (isNewCancelledOrFailed && !isOldCancelledOrFailed) {
            if (order.getVoucher() != null) {
                Voucher v = order.getVoucher();
                v.setSoLuong(v.getSoLuong() + 1);
                voucherRepository.save(v);
                voucherStreamService.broadcastChange();
            }
        }
        // Re-deduct Voucher if order is restored from Cancelled/Failed
        else if (isOldCancelledOrFailed && !isNewCancelledOrFailed) {
            if (order.getVoucher() != null) {
                Voucher v = order.getVoucher();
                if (v.getSoLuong() <= 0) {
                    throw new IllegalArgumentException("Không thể mở lại đơn hàng! Mã voucher đã hết lượt sử dụng.");
                }
                v.setSoLuong(v.getSoLuong() - 1);
                voucherRepository.save(v);
                voucherStreamService.broadcastChange();
            }
        }

        order.setTrangThai(newStatus);
        HoaDon saved = hoaDonRepository.save(order);
        try {
            emailService.sendOrderStatusUpdateEmail(saved, oldStatus, newStatus);
        } catch (Exception e) {
            log.error("Lỗi khi gửi email cập nhật trạng thái đơn hàng:", e);
        }
        return mapToResponse(saved);
    }

    private String calculateMembershipRank(int points) {
        if (points < 100) return "BRONZE";
        if (points < 300) return "SILVER";
        if (points < 800) return "GOLD";
        return "DIAMOND";
    }

    private void updateInventoryOnStatusChange(HoaDon order, Integer oldStatus, Integer newStatus) {
        boolean isPos = order.getNhanVien() != null;
        
        // Xác định xem tồn kho đã được trừ ở trạng thái cũ chưa
        boolean oldWasDeducted = false;
        if (isPos) {
            oldWasDeducted = (oldStatus != 4 && oldStatus != 5); // POS luôn luôn đã trừ trừ khi là đã hủy hoặc giao thất bại
        } else {
            // Đơn hàng Online (bao gồm COD và VNPAY): Chỉ được coi là đã trừ kho nếu ở trạng thái Chờ giao (1), Đang giao (2), hoặc Đã hoàn thành (3)
            oldWasDeducted = (oldStatus == 1 || oldStatus == 2 || oldStatus == 3);
        }
        
        // Xác định xem tồn kho có nên ở trạng thái trừ kho ở trạng thái mới không
        boolean newShouldBeDeducted = (newStatus == 1 || newStatus == 2 || newStatus == 3);
        
        for (HoaDonChiTiet detail : order.getChiTietHoaDons()) {
            SanPhamChiTiet variant = detail.getSanPhamChiTiet();
            int qty = detail.getSoLuong();
            
            if (!oldWasDeducted && newShouldBeDeducted) {
                // Thực hiện trừ kho thực tế
                if (variant.getSoLuongTon() < qty) {
                    throw new IllegalArgumentException("Không đủ hàng trong kho vật lý để xác nhận! Sản phẩm '" + 
                            variant.getSanPham().getTenSanPham() + "' (SKU: " + variant.getMaSku() + ") chỉ còn " + variant.getSoLuongTon() + " đôi.");
                }
                variant.setSoLuongTon(variant.getSoLuongTon() - qty);
                sanPhamChiTietRepository.save(variant);
                
                // Khi trừ tồn kho do duyệt COD, tự động kiểm tra và hủy các đơn COD trùng lặp khác nếu hết hàng
                autoCancelOutOfStockCodOrders(variant.getId(), variant.getSoLuongTon());
            } 
            else if (oldWasDeducted && !newShouldBeDeducted) {
                // Hoàn trả lại tồn kho thực tế
                variant.setSoLuongTon(variant.getSoLuongTon() + qty);
                sanPhamChiTietRepository.save(variant);
            }
        }
    }

    public OrderResponse updateOrderPaymentMethod(Long id, String paymentMethod) {
        HoaDon order = hoaDonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn với ID: " + id));
        order.setPhuongThucThanhToan(paymentMethod);
        HoaDon saved = hoaDonRepository.save(order);
        return mapToResponse(saved);
    }

    private OrderResponse mapToResponse(HoaDon h) {
        List<OrderDetailResponse> details = h.getChiTietHoaDons().stream().map(d -> {
            SanPhamChiTiet v = d.getSanPhamChiTiet();
            BigDecimal subTotal = d.getDonGia().multiply(BigDecimal.valueOf(d.getSoLuong()));
            String imgUrl = null;
            if (v != null && v.getSanPham() != null) {
                List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamId(v.getSanPham().getId());
                if (!images.isEmpty()) {
                    HinhAnhSanPham matchColor = images.stream()
                            .filter(img -> img.getMauSac() != null && v.getMauSac() != null && img.getMauSac().getId().equals(v.getMauSac().getId()))
                            .findFirst().orElse(null);
                    if (matchColor != null) {
                        imgUrl = matchColor.getDuongDanAnh();
                    } else {
                        HinhAnhSanPham main = images.stream().filter(HinhAnhSanPham::getLaAnhChinh).findFirst().orElse(images.get(0));
                        imgUrl = main.getDuongDanAnh();
                    }
                }
            }

            return OrderDetailResponse.builder()
                    .id(d.getId())
                    .productId(v.getSanPham() != null ? v.getSanPham().getId() : null)
                    .productVariantId(v.getId())
                    .sku(v.getMaSku())
                    .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                    .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                    .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                    .quantity(d.getSoLuong())
                    .unitPrice(d.getDonGia())
                    .subTotal(subTotal)
                    .giaNiemYet(v.getGiaNiemYet() != null ? v.getGiaNiemYet() : v.getGiaBan())
                    .imageUrl(imgUrl)
                    .build();
        }).collect(Collectors.toList());

        String hangThanhVien = h.getKhachHang() != null ? h.getKhachHang().getHangThanhVien() : null;
        BigDecimal totalItemsAmount = details.stream()
                .map(OrderDetailResponse::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tienGiamGiaThanhVien = BigDecimal.ZERO;
        if (h.getKhachHang() != null) {
            String rank = h.getKhachHang().getHangThanhVien();
            double rate = 0.0;
            if ("SILVER".equalsIgnoreCase(rank)) rate = 0.02;
            else if ("GOLD".equalsIgnoreCase(rank)) rate = 0.05;
            else if ("DIAMOND".equalsIgnoreCase(rank)) rate = 0.10;
            
            if (rate > 0.0) {
                tienGiamGiaThanhVien = totalItemsAmount.multiply(BigDecimal.valueOf(rate))
                        .setScale(2, java.math.RoundingMode.HALF_UP);
            }
        }

        String staffCode = "Không có";
        if (h.getNhanVien() != null) {
            staffCode = "NV" + String.format("%05d", h.getNhanVien().getId());
        } else if (h.getMaHoaDon() != null && h.getMaHoaDon().startsWith("HD-POS-")) {
            staffCode = "NV59567";
        }

        return OrderResponse.builder()
                .id(h.getId())
                .orderCode(h.getMaHoaDon())
                .customerName(h.getHoTenNguoiNhan())
                .customerPhone(h.getSoDienThoaiNhan())
                .deliveryAddress(h.getDiaChiGiao())
                .email(h.getEmail() != null ? h.getEmail() : (h.getKhachHang() != null ? h.getKhachHang().getEmail() : null))
                .createdDate(h.getNgayTao())
                .totalAmount(h.getTongTien())
                .paymentMethod(h.getPhuongThucThanhToan())
                .status(h.getTrangThai())
                .note(h.getGhiChu())
                .customerUsername(h.getKhachHang() != null ? h.getKhachHang().getTenDangNhap() : (h.getEmail() != null ? h.getEmail() : "Khách lẻ"))
                .staffName(h.getNhanVien() != null ? h.getNhanVien().getHoTen() : "Hệ thống")
                .staffCode(staffCode)
                .voucherCode(h.getVoucher() != null ? h.getVoucher().getMaVoucher() : null)
                .voucherGiaTriGiam(h.getVoucher() != null ? h.getVoucher().getGiaTriGiam() : null)
                .voucherLoaiVoucher(h.getVoucher() != null ? h.getVoucher().getLoaiVoucher() : null)
                .tienGiamGia(h.getTienGiamGia() != null ? h.getTienGiamGia() : BigDecimal.ZERO)
                .hangThanhVien(hangThanhVien)
                .tienGiamGiaThanhVien(tienGiamGiaThanhVien)
                .phiShip(h.getPhiShip() != null ? h.getPhiShip() : BigDecimal.ZERO)
                .orderDetails(details)
                .build();
    }

    private void autoCancelOutOfStockCodOrders(Long variantId, int currentStock) {
        // Tìm toàn bộ đơn hàng Chờ xác nhận (status = 0)
        List<HoaDon> pendingOrders = hoaDonRepository.findByTrangThai(0);
        if (pendingOrders == null || pendingOrders.isEmpty()) {
            return;
        }

        for (HoaDon order : pendingOrders) {
            // Chỉ kiểm tra đơn hàng online thanh toán COD (không bao gồm POS hoặc VNPAY)
            boolean isCod = order.getPhuongThucThanhToan() != null && order.getPhuongThucThanhToan().toUpperCase().startsWith("COD");
            boolean isOnline = order.getNhanVien() == null;
            if (!isCod || !isOnline) {
                continue;
            }

            boolean needsCancel = false;
            for (HoaDonChiTiet detail : order.getChiTietHoaDons()) {
                if (detail.getSanPhamChiTiet().getId().equals(variantId)) {
                    if (detail.getSoLuong() > currentStock) {
                        needsCancel = true;
                        break;
                    }
                }
            }

            if (needsCancel) {
                // Tự động hủy đơn hàng do tranh chấp tồn kho
                order.setTrangThai(4); // Hủy
                String oldNote = order.getGhiChu() != null ? order.getGhiChu() : "";
                order.setGhiChu(oldNote + " [LÝ DO HỦY: HẾT HÀNG CONCURRENT]");
                
                // Trả lại số lượng mã giảm giá (voucher)
                if (order.getVoucher() != null) {
                    Voucher v = order.getVoucher();
                    v.setSoLuong(v.getSoLuong() + 1);
                    voucherRepository.save(v);
                    voucherStreamService.broadcastChange();
                }
                
                HoaDon savedCancelled = hoaDonRepository.save(order);
                try {
                    emailService.sendOrderStatusUpdateEmail(savedCancelled, 0, 4);
                } catch (Exception e) {
                    log.error("Lỗi khi gửi email hủy đơn tự động:", e);
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getGuestOrders(String email, String orderCode) {
        if (email == null || email.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String cleanEmail = email.trim();
        String cleanCode = (orderCode != null && !orderCode.trim().isEmpty()) ? orderCode.trim() : null;

        List<HoaDon> orders = hoaDonRepository.findGuestOrders(cleanEmail, cleanCode);
        if (orders.isEmpty() && cleanCode != null) {
            orders = hoaDonRepository.findGuestOrders(cleanEmail, null);
        }
        return orders.stream().map(this::mapToResponse).collect(Collectors.toList());
    }
}
