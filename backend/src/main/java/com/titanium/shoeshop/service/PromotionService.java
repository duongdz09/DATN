package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.PromotionRequest;
import com.titanium.shoeshop.dto.PromotionResponse;
import com.titanium.shoeshop.entity.DotGiamGia;
import com.titanium.shoeshop.entity.SanPhamChiTiet;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.DotGiamGiaRepository;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public interface PromotionService {
    public Page<PromotionResponse> getPromotions(String keyword, String status, Long variantId, java.time.LocalDateTime startDate, java.time.LocalDateTime endDate, Pageable pageable);

    public PromotionResponse getPromotionById(Long id);

    public PromotionResponse createPromotion(PromotionRequest request);

    public PromotionResponse updatePromotion(Long id, PromotionRequest request);

    public void deletePromotion(Long id);

}
