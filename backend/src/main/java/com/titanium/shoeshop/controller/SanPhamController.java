package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.SanPhamRequest;
import com.titanium.shoeshop.dto.SanPhamResponse;
import com.titanium.shoeshop.service.SanPhamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/products")
public class SanPhamController {

    private final SanPhamService sanPhamService;

    @GetMapping
    public ResponseEntity<Page<SanPhamResponse>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer soleId,
            @RequestParam(required = false) Integer materialId,
            @RequestParam(required = false) Integer collarId,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer sizeId,
            @RequestParam(required = false) Integer colorId,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) String stockStatus,
            @RequestParam(required = false) Byte status,
            @RequestParam(defaultValue = "id_desc") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        if ("id_asc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "id");
        } else if ("name_asc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "tenSanPham");
        } else if ("name_desc".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "tenSanPham");
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<SanPhamResponse> products = sanPhamService.getProducts(
                keyword, brandId, categoryId, soleId, materialId, collarId, 
                gender, sizeId, colorId, minPrice, maxPrice, stockStatus, status, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/statistics")
    public ResponseEntity<java.util.Map<String, Object>> getProductStatistics() {
        return ResponseEntity.ok(sanPhamService.getProductStatistics());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SanPhamResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(sanPhamService.getProductById(id));
    }

    @PostMapping
    public ResponseEntity<SanPhamResponse> createProduct(@Valid @RequestBody SanPhamRequest request) {
        SanPhamResponse response = sanPhamService.createProduct(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SanPhamResponse> updateProduct(
            @PathVariable Long id, 
            @Valid @RequestBody SanPhamRequest request) {
        SanPhamResponse response = sanPhamService.updateProduct(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        sanPhamService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestParam Byte status) {
        sanPhamService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/variants/{id}/adjust-stock")
    public ResponseEntity<Void> adjustStock(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Integer> payload) {
        Integer quantity = payload.get("quantity");
        if (quantity == null) {
            throw new IllegalArgumentException("Thiếu số lượng thay đổi (quantity)");
        }
        sanPhamService.adjustVariantStock(id, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/variants/sync-pos-reservations")
    public ResponseEntity<Void> syncPosReservations(
            @RequestBody java.util.Map<Long, Integer> activeReservations) {
        sanPhamService.syncPosReservations(activeReservations);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/check-unique")
    public ResponseEntity<java.util.Map<String, Boolean>> checkUnique(
            @RequestParam String type,
            @RequestParam String value,
            @RequestParam(required = false) Long excludeId) {
        boolean isUnique = true;
        String val = value.trim();
        if ("tenSanPham".equalsIgnoreCase(type)) {
            val = val.replaceAll("\\s+", " ");
            isUnique = excludeId != null 
                    ? !sanPhamService.existsByTenSanPhamAndIdNot(val, excludeId)
                    : !sanPhamService.existsByTenSanPham(val);
        } else if ("maSanPham".equalsIgnoreCase(type)) {
            val = val.toUpperCase();
            isUnique = excludeId != null 
                    ? !sanPhamService.existsByMaSanPhamAndIdNot(val, excludeId)
                    : !sanPhamService.existsByMaSanPham(val);
        } else if ("maSku".equalsIgnoreCase(type)) {
            val = val.toUpperCase();
            isUnique = sanPhamService.isSkuUnique(val, excludeId);
        }
        
        java.util.Map<String, Boolean> response = new java.util.HashMap<>();
        response.put("unique", isUnique);
        return ResponseEntity.ok(response);
    }
}
