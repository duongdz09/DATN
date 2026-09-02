package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.PromotionService;
import com.titanium.shoeshop.service.ProductStreamService;

import com.titanium.shoeshop.dto.PromotionRequest;
import com.titanium.shoeshop.dto.PromotionResponse;
import com.titanium.shoeshop.entity.DotGiamGia;
import com.titanium.shoeshop.entity.SanPhamChiTiet;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.DotGiamGiaRepository;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromotionServiceImpl implements PromotionService {

    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final ProductStreamService productStreamService;

    @Transactional(readOnly = true)
    public Page<PromotionResponse> getPromotions(String keyword, String status, Long variantId, java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, Pageable pageable) {
        String trimmedKeyword = keyword != null ? keyword.trim() : null;
        String cleanStatus = status != null ? status.trim() : null;
        Page<DotGiamGia> promos = dotGiamGiaRepository.searchPromotions(trimmedKeyword, cleanStatus, variantId, startDate, endDate, pageable);
        return promos.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public PromotionResponse getPromotionById(Long id) {
        DotGiamGia promo = dotGiamGiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt giảm giá với ID: " + id));
        return mapToResponse(promo);
    }

    @Transactional
    public PromotionResponse createPromotion(PromotionRequest request) {
        if (dotGiamGiaRepository.findByTenChienDich(request.getTenChienDich()).isPresent()) {
            throw new BadRequestException("Tên chiến dịch giảm giá đã tồn tại trong hệ thống");
        }
        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new BadRequestException("Ngày kết thúc đợt giảm giá phải sau ngày bắt đầu");
        }

        List<SanPhamChiTiet> appliedVariants = new ArrayList<>();
        if (request.getVariantIds() != null && !request.getVariantIds().isEmpty()) {
            appliedVariants = sanPhamChiTietRepository.findAllById(request.getVariantIds());
        }

        DotGiamGia promo = DotGiamGia.builder()
                .tenChienDich(request.getTenChienDich())
                .giaTriGiam(request.getGiaTriGiam())
                .ngayBatDau(request.getNgayBatDau())
                .ngayKetThuc(request.getNgayKetThuc())
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : 1)
                .sanPhamChiTiets(appliedVariants)
                .build();

        DotGiamGia saved = dotGiamGiaRepository.save(promo);
        productStreamService.broadcastChange();
        return mapToResponse(saved);
    }

    @Transactional
    public PromotionResponse updatePromotion(Long id, PromotionRequest request) {
        DotGiamGia promo = dotGiamGiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt giảm giá với ID: " + id));

        dotGiamGiaRepository.findByTenChienDich(request.getTenChienDich())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Tên chiến dịch giảm giá đã tồn tại trong hệ thống");
                    }
                });

        if (request.getNgayKetThuc().isBefore(request.getNgayBatDau())) {
            throw new BadRequestException("Ngày kết thúc đợt giảm giá phải sau ngày bắt đầu");
        }

        promo.setTenChienDich(request.getTenChienDich());
        promo.setGiaTriGiam(request.getGiaTriGiam());
        promo.setNgayBatDau(request.getNgayBatDau());
        promo.setNgayKetThuc(request.getNgayKetThuc());
        if (request.getTrangThai() != null) {
            promo.setTrangThai(request.getTrangThai());
        }

        List<SanPhamChiTiet> appliedVariants = new ArrayList<>();
        if (request.getVariantIds() != null && !request.getVariantIds().isEmpty()) {
            appliedVariants = sanPhamChiTietRepository.findAllById(request.getVariantIds());
        }
        promo.setSanPhamChiTiets(appliedVariants);

        DotGiamGia saved = dotGiamGiaRepository.save(promo);
        productStreamService.broadcastChange();
        return mapToResponse(saved);
    }

    @Transactional
    public void deletePromotion(Long id) {
        DotGiamGia promo = dotGiamGiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt giảm giá với ID: " + id));
        try {
            if (promo.getSanPhamChiTiets() != null) {
                promo.getSanPhamChiTiets().clear();
                dotGiamGiaRepository.save(promo);
            }
            dotGiamGiaRepository.delete(promo);
            dotGiamGiaRepository.flush();
        } catch (Exception e) {
            promo.setTrangThai(0);
            dotGiamGiaRepository.save(promo);
        }
        productStreamService.broadcastChange();
    }

    private PromotionResponse mapToResponse(DotGiamGia d) {
        List<Long> variantIds = d.getSanPhamChiTiets() != null 
                ? d.getSanPhamChiTiets().stream().map(SanPhamChiTiet::getId).collect(Collectors.toList()) 
                : new ArrayList<>();
        List<String> variantNames = d.getSanPhamChiTiets() != null 
                ? d.getSanPhamChiTiets().stream().map(v -> {
                    String prodName = v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Sản phẩm";
                    String colorName = v.getMauSac() != null ? v.getMauSac().getTenMau() : "";
                    Integer sizeVal = v.getKichCo() != null ? v.getKichCo().getGiaTri() : null;
                    return prodName + " [" + v.getMaSku() + "]" + (sizeVal != null || !colorName.isEmpty() ? " (" + colorName + " - " + sizeVal + ")" : "");
                }).collect(Collectors.toList()) 
                : new ArrayList<>();

        return PromotionResponse.builder()
                .id(d.getId())
                .tenChienDich(d.getTenChienDich())
                .giaTriGiam(d.getGiaTriGiam())
                .ngayBatDau(d.getNgayBatDau())
                .ngayKetThuc(d.getNgayKetThuc())
                .trangThai(d.getTrangThai())
                .variantIds(variantIds)
                .variantNames(variantNames)
                .ngayTao(d.getNgayTao())
                .build();
    }
}
