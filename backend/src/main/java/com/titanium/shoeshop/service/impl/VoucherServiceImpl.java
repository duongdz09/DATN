package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.VoucherService;

import com.titanium.shoeshop.dto.VoucherRequest;
import com.titanium.shoeshop.dto.VoucherResponse;
import com.titanium.shoeshop.entity.Voucher;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.VoucherRepository;
import com.titanium.shoeshop.service.VoucherStreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherStreamService voucherStreamService;

    @Transactional(readOnly = true)
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount) {
        return getAvailableVouchers(orderAmount, null);
    }

    @Transactional(readOnly = true)
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount, String customerRank) {
        return voucherRepository.findAvailableVouchers(orderAmount).stream()
                .filter(v -> isRankEligible(v.getHangThanhVienApDung(), customerRank))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VoucherResponse> getAllVouchersForTier(String customerRank) {
        LocalDateTime now = LocalDateTime.now();
        return voucherRepository.findAll().stream()
                .filter(v -> v.getTrangThai() != null && v.getTrangThai() == 1)
                .filter(v -> v.getNgayKetThuc() != null && v.getNgayKetThuc().isAfter(now))
                .filter(v -> v.getSoLuong() != null && v.getSoLuong() > 0)
                .filter(v -> isRankEligible(v.getHangThanhVienApDung(), customerRank))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<VoucherResponse> getVouchers(String keyword, Integer status, Pageable pageable) {
        Page<Voucher> vouchers = voucherRepository.searchVouchers(keyword, status, pageable);
        return vouchers.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public VoucherResponse getVoucherById(Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher với ID: " + id));
        return mapToResponse(voucher);
    }

    @Transactional(readOnly = true)
    public VoucherResponse getVoucherByCode(String code) {
        Voucher voucher = voucherRepository.findByMaVoucher(code)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mã voucher: " + code));
        return mapToResponse(voucher);
    }

    @Transactional
    public VoucherResponse createVoucher(VoucherRequest request) {
        String cleanCode = request.getMaVoucher().trim().toUpperCase();
        if (cleanCode.isEmpty()) {
            throw new BadRequestException("Mã voucher không được để trống");
        }
        if (voucherRepository.findByMaVoucher(cleanCode).isPresent()) {
            throw new BadRequestException("Mã voucher '" + cleanCode + "' đã tồn tại trong hệ thống");
        }
        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new BadRequestException("Ngày kết thúc phải sau ngày bắt đầu");
        }

        String tierRestriction = (request.getHangThanhVienApDung() != null && !request.getHangThanhVienApDung().trim().isEmpty())
                ? request.getHangThanhVienApDung().trim().toUpperCase() : "ALL";

        Voucher voucher = Voucher.builder()
                .maVoucher(cleanCode)
                .tenVoucher(request.getTenVoucher())
                .loaiVoucher(request.getLoaiVoucher())
                .giaTriGiam(request.getGiaTriGiam())
                .giaTriGiamToiDa(request.getGiaTriGiamToiDa())
                .donToiThieu(request.getDonToiThieu())
                .soLuong(request.getSoLuong())
                .ngayBatDau(request.getNgayBatDau())
                .ngayKetThuc(request.getNgayKetThuc())
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : 1)
                .hangThanhVienApDung(tierRestriction)
                .build();

        Voucher saved = voucherRepository.save(voucher);
        VoucherResponse response = mapToResponse(saved);
        voucherStreamService.broadcastChange();
        return response;
    }

    @Transactional
    public VoucherResponse updateVoucher(Long id, VoucherRequest request) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher với ID: " + id));

        String cleanCode = request.getMaVoucher().trim().toUpperCase();
        if (cleanCode.isEmpty()) {
            throw new BadRequestException("Mã voucher không được để trống");
        }
        
        voucherRepository.findByMaVoucher(cleanCode).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Mã voucher '" + cleanCode + "' đã tồn tại trong hệ thống");
            }
        });

        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new BadRequestException("Ngày kết thúc phải sau ngày bắt đầu");
        }

        String tierRestriction = (request.getHangThanhVienApDung() != null && !request.getHangThanhVienApDung().trim().isEmpty())
                ? request.getHangThanhVienApDung().trim().toUpperCase() : "ALL";

        voucher.setMaVoucher(cleanCode);
        voucher.setTenVoucher(request.getTenVoucher());
        voucher.setLoaiVoucher(request.getLoaiVoucher());
        voucher.setGiaTriGiam(request.getGiaTriGiam());
        voucher.setGiaTriGiamToiDa(request.getGiaTriGiamToiDa());
        voucher.setDonToiThieu(request.getDonToiThieu());
        voucher.setSoLuong(request.getSoLuong());
        voucher.setNgayBatDau(request.getNgayBatDau());
        voucher.setNgayKetThuc(request.getNgayKetThuc());
        voucher.setHangThanhVienApDung(tierRestriction);
        if (request.getTrangThai() != null) {
            voucher.setTrangThai(request.getTrangThai());
        }

        Voucher saved = voucherRepository.save(voucher);
        VoucherResponse response = mapToResponse(saved);
        voucherStreamService.broadcastChange();
        return response;
    }

    @Transactional
    public void deleteVoucher(Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher với ID: " + id));
        try {
            voucherRepository.delete(voucher);
            voucherRepository.flush();
        } catch (Exception e) {
            voucher.setTrangThai(0);
            voucherRepository.save(voucher);
        }
        voucherStreamService.broadcastChange();
    }

    @Transactional(readOnly = true)
    public VoucherResponse validateAndCalculateDiscount(String code, BigDecimal orderAmount) {
        return validateAndCalculateDiscount(code, orderAmount, null);
    }

    @Transactional(readOnly = true)
    public VoucherResponse validateAndCalculateDiscount(String code, BigDecimal orderAmount, String customerRank) {
        String cleanCode = code.trim().toUpperCase();
        Voucher voucher = voucherRepository.findByMaVoucherAndTrangThai(cleanCode, 1)
                .orElseThrow(() -> new BadRequestException("Mã voucher '" + cleanCode + "' không tồn tại hoặc đã bị ngừng kích hoạt"));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(voucher.getNgayBatDau())) {
            throw new BadRequestException("Mã giảm giá này chưa đến thời hạn áp dụng (Bắt đầu: " + voucher.getNgayBatDau() + ")");
        }
        if (now.isAfter(voucher.getNgayKetThuc())) {
            throw new BadRequestException("Mã giảm giá này đã hết hạn sử dụng");
        }
        if (voucher.getSoLuong() <= 0) {
            throw new BadRequestException("Mã giảm giá này đã hết lượt sử dụng");
        }
        if (orderAmount.compareTo(voucher.getDonToiThieu()) < 0) {
            throw new BadRequestException("Giá trị đơn hàng chưa đạt tối thiểu để áp dụng mã này (Tối thiểu: " + voucher.getDonToiThieu().intValue() + "đ)");
        }

        String requiredTier = voucher.getHangThanhVienApDung();
        if (!isRankEligible(requiredTier, customerRank)) {
            throw new BadRequestException("Mã giảm giá này chỉ dành riêng cho hội viên hạng " + requiredTier + " trở lên! (Hạng hiện tại: " + (customerRank != null ? customerRank : "BRONZE") + ")");
        }

        return mapToResponse(voucher);
    }

    public BigDecimal calculateDiscountAmount(Voucher voucher, BigDecimal orderAmount) {
        BigDecimal discount = BigDecimal.ZERO;
        if (voucher.getLoaiVoucher() == 1) { // Tiền mặt
            discount = voucher.getGiaTriGiam();
        } else if (voucher.getLoaiVoucher() == 0) { // Phần trăm
            BigDecimal rate = voucher.getGiaTriGiam().divide(BigDecimal.valueOf(100));
            discount = orderAmount.multiply(rate);
            if (voucher.getGiaTriGiamToiDa() != null && discount.compareTo(voucher.getGiaTriGiamToiDa()) > 0) {
                discount = voucher.getGiaTriGiamToiDa();
            }
        }
        // Đảm bảo số tiền giảm giá không vượt quá số tiền đơn hàng
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }
        return discount;
    }

    private int getRankWeight(String rank) {
        if (rank == null) return 0;
        String upper = rank.trim().toUpperCase();
        if ("DIAMOND".equals(upper)) return 3;
        if ("GOLD".equals(upper)) return 2;
        if ("SILVER".equals(upper)) return 1;
        return 0; // BRONZE or default
    }

    private boolean isRankEligible(String requiredRank, String customerRank) {
        if (requiredRank == null || requiredRank.trim().isEmpty() || "ALL".equalsIgnoreCase(requiredRank)) {
            return true;
        }
        int reqWeight = getRankWeight(requiredRank);
        int custWeight = getRankWeight(customerRank);
        return custWeight >= reqWeight;
    }

    private VoucherResponse mapToResponse(Voucher v) {
        return VoucherResponse.builder()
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
                .build();
    }
}
