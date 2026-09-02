package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public interface SanPhamService {
    public Page<SanPhamResponse> getProducts(
            String keyword, 
            Long brandId, 
            Long categoryId, 
            Integer soleId,
            Integer materialId,
            Integer collarId,
            String gender,
            Integer sizeId,
            Integer colorId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String stockStatus,
            Byte status, 
            Pageable pageable);

    public Map<String, Object> getProductStatistics();

    public SanPhamResponse getProductById(Long id);

    public SanPhamResponse createProduct(SanPhamRequest request);

    public SanPhamResponse updateProduct(Long id, SanPhamRequest request);

    public void deleteProduct(Long id);

    public void updateStatus(Long id, Byte status);

    public void adjustVariantStock(Long variantId, Integer change);

    public Map<Long, Integer> getActivePromotionsMap();

    public void syncPosReservations(Map<Long, Integer> activeReservations);

    public boolean existsByTenSanPham(String tenSanPham);

    public boolean existsByTenSanPhamAndIdNot(String tenSanPham, Long id);

    public boolean existsByMaSanPham(String maSanPham);

    public boolean existsByMaSanPhamAndIdNot(String maSanPham, Long id);

    public boolean existsByMaSku(String maSku);

    public boolean isSkuUnique(String maSku, Long excludeVariantId);
}
