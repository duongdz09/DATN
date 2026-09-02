package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.VoucherRequest;
import com.titanium.shoeshop.dto.VoucherResponse;
import com.titanium.shoeshop.entity.Voucher;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.VoucherRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public interface VoucherService {
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount);

    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount, String customerRank);

    public List<VoucherResponse> getAllVouchersForTier(String customerRank);

    public Page<VoucherResponse> getVouchers(String keyword, Integer status, Pageable pageable);

    public VoucherResponse getVoucherById(Long id);

    public VoucherResponse getVoucherByCode(String code);

    public VoucherResponse createVoucher(VoucherRequest request);

    public VoucherResponse updateVoucher(Long id, VoucherRequest request);

    public void deleteVoucher(Long id);

    public VoucherResponse validateAndCalculateDiscount(String code, BigDecimal orderAmount);

    public VoucherResponse validateAndCalculateDiscount(String code, BigDecimal orderAmount, String customerRank);

    public BigDecimal calculateDiscountAmount(Voucher voucher, BigDecimal orderAmount);
}
