package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.PromotionRequest;
import com.titanium.shoeshop.dto.PromotionResponse;
import com.titanium.shoeshop.entity.DotGiamGia;
import com.titanium.shoeshop.entity.SanPham;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.DotGiamGiaRepository;
import com.titanium.shoeshop.repository.SanPhamRepository;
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
public class PromotionService {

    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final SanPhamRepository sanPhamRepository;

    @Transactional(readOnly = true)
    public Page<PromotionResponse> getPromotions(String keyword, Pageable pageable) {
        Page<DotGiamGia> promos = dotGiamGiaRepository.searchPromotions(keyword, pageable);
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

        List<SanPham> appliedProducts = new ArrayList<>();
        if (request.getProductIds() != null && !request.getProductIds().isEmpty()) {
            appliedProducts = sanPhamRepository.findAllById(request.getProductIds());
        }

        DotGiamGia promo = DotGiamGia.builder()
                .tenChienDich(request.getTenChienDich())
                .giaTriGiam(request.getGiaTriGiam())
                .ngayBatDau(request.getNgayBatDau())
                .ngayKetThuc(request.getNgayKetThuc())
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : 1)
                .sanPhams(appliedProducts)
                .build();

        DotGiamGia saved = dotGiamGiaRepository.save(promo);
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

        List<SanPham> appliedProducts = new ArrayList<>();
        if (request.getProductIds() != null && !request.getProductIds().isEmpty()) {
            appliedProducts = sanPhamRepository.findAllById(request.getProductIds());
        }
        promo.setSanPhams(appliedProducts);

        DotGiamGia saved = dotGiamGiaRepository.save(promo);
        return mapToResponse(saved);
    }

    @Transactional
    public void deletePromotion(Long id) {
        DotGiamGia promo = dotGiamGiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đợt giảm giá với ID: " + id));
        dotGiamGiaRepository.delete(promo);
    }

    private PromotionResponse mapToResponse(DotGiamGia d) {
        List<Long> productIds = d.getSanPhams() != null 
                ? d.getSanPhams().stream().map(SanPham::getId).collect(Collectors.toList()) 
                : new ArrayList<>();
        List<String> productNames = d.getSanPhams() != null 
                ? d.getSanPhams().stream().map(SanPham::getTenSanPham).collect(Collectors.toList()) 
                : new ArrayList<>();

        return PromotionResponse.builder()
                .id(d.getId())
                .tenChienDich(d.getTenChienDich())
                .giaTriGiam(d.getGiaTriGiam())
                .ngayBatDau(d.getNgayBatDau())
                .ngayKetThuc(d.getNgayKetThuc())
                .trangThai(d.getTrangThai())
                .productIds(productIds)
                .productNames(productNames)
                .ngayTao(d.getNgayTao())
                .build();
    }
}
