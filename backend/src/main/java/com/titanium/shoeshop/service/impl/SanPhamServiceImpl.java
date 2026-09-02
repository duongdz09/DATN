package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.SanPhamService;
import com.titanium.shoeshop.service.ProductStreamService;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SanPhamServiceImpl implements SanPhamService {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    private final ThuongHieuRepository thuongHieuRepository;
    private final DanhMucRepository danhMucRepository;
    private final DeGiayRepository deGiayRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final CoGiayRepository coGiayRepository;
    private final KichCoRepository kichCoRepository;
    private final MauSacRepository mauSacRepository;
    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final ProductStreamService productStreamService;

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
            Pageable pageable) {
        String trimmedKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        GioiTinh gioiTinhEnum = null;
        if (gender != null && !gender.trim().isEmpty() && !"ALL".equalsIgnoreCase(gender)) {
            try {
                gioiTinhEnum = GioiTinh.valueOf(gender.trim().toUpperCase());
            } catch (Exception ignored) {}
        }
        String formattedStockStatus = (stockStatus != null && !stockStatus.trim().isEmpty() && !"ALL".equalsIgnoreCase(stockStatus))
                ? stockStatus.trim().toUpperCase() : null;

        Page<SanPham> productsPage = sanPhamRepository.searchProducts(
                trimmedKeyword, brandId, categoryId, soleId, materialId, collarId, 
                gioiTinhEnum, status, sizeId, colorId, minPrice, maxPrice, formattedStockStatus, pageable);
        Map<Long, DotGiamGia> variantPromoMap = getActivePromotionsEntityMap();
        return productsPage.map(sp -> this.mapToResponseSimple(sp, variantPromoMap));
    }

    public Map<String, Object> getProductStatistics() {
        long totalProducts = sanPhamRepository.count();
        long activeProducts = sanPhamRepository.findAll().stream().filter(sp -> sp.getTrangThai() != null && sp.getTrangThai() == 1).count();
        long hiddenProducts = totalProducts - activeProducts;
        
        List<SanPhamChiTiet> allVariants = sanPhamChiTietRepository.findAll();
        long totalStock = allVariants.stream().mapToLong(v -> v.getSoLuongTon() != null ? v.getSoLuongTon() : 0).sum();
        long lowStockCount = allVariants.stream().filter(v -> v.getSoLuongTon() != null && v.getSoLuongTon() <= 10).map(SanPhamChiTiet::getSanPham).distinct().count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", totalProducts);
        stats.put("activeProducts", activeProducts);
        stats.put("hiddenProducts", hiddenProducts);
        stats.put("totalStock", totalStock);
        stats.put("lowStockCount", lowStockCount);
        return stats;
    }

    public SanPhamResponse getProductById(Long id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
        Map<Long, DotGiamGia> variantPromoMap = getActivePromotionsEntityMap();
        return mapToResponseDetailed(sanPham, variantPromoMap);
    }

    @Transactional
    public SanPhamResponse createProduct(SanPhamRequest request) {
        validateSanPhamRequest(request);
        
        // Kiểm tra trùng lặp tên sản phẩm
        String tenSp = request.getTenSanPham();
        if (sanPhamRepository.existsByTenSanPham(tenSp)) {
            throw new IllegalArgumentException("Tên sản phẩm '" + tenSp + "' đã tồn tại!");
        }

        // Validate các thuộc tính tĩnh
        ThuongHieu brand = thuongHieuRepository.findById(request.getIdThuongHieu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Thương hiệu ID: " + request.getIdThuongHieu()));
        DanhMuc category = danhMucRepository.findById(request.getIdDanhMuc())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Danh mục ID: " + request.getIdDanhMuc()));
        DeGiay sole = deGiayRepository.findById(request.getIdDeGiay())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Đế giày ID: " + request.getIdDeGiay()));
        ChatLieu material = chatLieuRepository.findById(request.getIdChatLieu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Chất liệu ID: " + request.getIdChatLieu()));
        CoGiay collar = coGiayRepository.findById(request.getIdCoGiay())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Cổ giày ID: " + request.getIdCoGiay()));

        // Tạo sản phẩm
        String slug = toSlug(request.getTenSanPham()) + "-" + (System.currentTimeMillis() % 10000);
        String maSanPham = request.getMaSanPham();
        if (maSanPham != null && !maSanPham.trim().isEmpty()) {
            maSanPham = maSanPham.trim().toUpperCase();
            if (sanPhamRepository.existsByMaSanPham(maSanPham)) {
                throw new IllegalArgumentException("Mã sản phẩm '" + maSanPham + "' đã tồn tại!");
            }
        }
        SanPham sanPham = SanPham.builder()
                .tenSanPham(request.getTenSanPham())
                .maSanPham(maSanPham)
                .duongDanTinh(slug)
                .thuongHieu(brand)
                .danhMuc(category)
                .deGiay(sole)
                .chatLieu(material)
                .coGiay(collar)
                .moTaChiTiet(request.getMoTaChiTiet())
                .khoiLuongGram(request.getKhoiLuongGram())
                .tieuDeSeo(request.getTieuDeSeo())
                .moTaSeo(request.getMoTaSeo())
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : 1)
                .gioiTinh(parseGioiTinh(request.getGioiTinh()))
                .build();

        sanPham = sanPhamRepository.save(sanPham);

        // Lưu hình ảnh
        if (request.getHinhAnhList() != null) {
            int order = 1;
            for (SanPhamRequest.HinhAnhRequest imgReq : request.getHinhAnhList()) {
                MauSac color = null;
                if (imgReq.getIdMauSac() != null) {
                    color = mauSacRepository.findById(imgReq.getIdMauSac()).orElse(null);
                }
                HinhAnhSanPham img = HinhAnhSanPham.builder()
                        .sanPham(sanPham)
                        .duongDanAnh(imgReq.getDuongDanAnh())
                        .mauSac(color)
                        .laAnhChinh(order == 1)
                        .thuTuHienThi(order++)
                        .build();
                hinhAnhSanPhamRepository.save(img);
            }
        }

        // Lưu biến thể sản phẩm chi tiết
        if (request.getBienTheList() != null) {
            for (SanPhamChiTietRequest variantReq : request.getBienTheList()) {
                if (sanPhamChiTietRepository.existsByMaSku(variantReq.getMaSku())) {
                    throw new IllegalArgumentException("Mã SKU đã tồn tại trong hệ thống: " + variantReq.getMaSku());
                }

                KichCo size = kichCoRepository.findById(variantReq.getIdKichCo())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Kích cỡ ID: " + variantReq.getIdKichCo()));
                MauSac color = mauSacRepository.findById(variantReq.getIdMauSac())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Màu sắc ID: " + variantReq.getIdMauSac()));

                SanPhamChiTiet variant = SanPhamChiTiet.builder()
                        .sanPham(sanPham)
                        .maSku(variantReq.getMaSku())
                        .kichCo(size)
                        .mauSac(color)
                        .giaBan(variantReq.getGiaBan())
                        .giaNiemYet(variantReq.getGiaNiemYet())
                        .giaNhap(variantReq.getGiaNhap())
                        .soLuongTon(variantReq.getSoLuongTon() != null ? variantReq.getSoLuongTon() : 0)
                        .mucTonKhoToiThieu(variantReq.getMucTonKhoToiThieu() != null ? variantReq.getMucTonKhoToiThieu() : 5)
                        .build();

                sanPhamChiTietRepository.save(variant);
            }
        }

        productStreamService.broadcastChange();

        Map<Long, DotGiamGia> variantPromoMap = getActivePromotionsEntityMap();
        return mapToResponseDetailed(sanPham, variantPromoMap);
    }

    @Transactional
    public SanPhamResponse updateProduct(Long id, SanPhamRequest request) {
        validateSanPhamRequest(request);
        
        // Kiểm tra trùng lặp tên sản phẩm (trừ ID hiện tại)
        String tenSp = request.getTenSanPham();
        if (sanPhamRepository.existsByTenSanPhamAndIdNot(tenSp, id)) {
            throw new IllegalArgumentException("Tên sản phẩm '" + tenSp + "' đã tồn tại!");
        }

        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));

        ThuongHieu brand = thuongHieuRepository.findById(request.getIdThuongHieu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Thương hiệu ID: " + request.getIdThuongHieu()));
        DanhMuc category = danhMucRepository.findById(request.getIdDanhMuc())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Danh mục ID: " + request.getIdDanhMuc()));
        DeGiay sole = deGiayRepository.findById(request.getIdDeGiay())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Đế giày ID: " + request.getIdDeGiay()));
        ChatLieu material = chatLieuRepository.findById(request.getIdChatLieu())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Chất liệu ID: " + request.getIdChatLieu()));
        CoGiay collar = coGiayRepository.findById(request.getIdCoGiay())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Cổ giày ID: " + request.getIdCoGiay()));

        String maSanPham = request.getMaSanPham();
        if (maSanPham != null && !maSanPham.trim().isEmpty()) {
            maSanPham = maSanPham.trim().toUpperCase();
            if (!maSanPham.equals(sanPham.getMaSanPham())) {
                if (sanPhamRepository.existsByMaSanPham(maSanPham)) {
                    throw new IllegalArgumentException("Mã sản phẩm '" + maSanPham + "' đã tồn tại!");
                }
            }
            sanPham.setMaSanPham(maSanPham);
        } else if (sanPham.getMaSanPham() == null || sanPham.getMaSanPham().trim().isEmpty()) {
            sanPham.setMaSanPham("SP-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        sanPham.setTenSanPham(request.getTenSanPham());
        sanPham.setThuongHieu(brand);
        sanPham.setDanhMuc(category);
        sanPham.setDeGiay(sole);
        sanPham.setChatLieu(material);
        sanPham.setCoGiay(collar);
        sanPham.setMoTaChiTiet(request.getMoTaChiTiet());
        sanPham.setKhoiLuongGram(request.getKhoiLuongGram());
        sanPham.setTieuDeSeo(request.getTieuDeSeo());
        sanPham.setMoTaSeo(request.getMoTaSeo());
        if (request.getTrangThai() != null) {
            sanPham.setTrangThai(request.getTrangThai());
        }
        if (request.getGioiTinh() != null) {
            sanPham.setGioiTinh(parseGioiTinh(request.getGioiTinh()));
        }

        sanPhamRepository.save(sanPham);

        // Cập nhật lại hình ảnh (Xóa các ảnh cũ và ghi mới)
        hinh_anh_san_pham_repository_deleteBySanPhamId(id);
        if (request.getHinhAnhList() != null) {
            int order = 1;
            for (SanPhamRequest.HinhAnhRequest imgReq : request.getHinhAnhList()) {
                MauSac color = null;
                if (imgReq.getIdMauSac() != null) {
                    color = mauSacRepository.findById(imgReq.getIdMauSac()).orElse(null);
                }
                HinhAnhSanPham img = HinhAnhSanPham.builder()
                        .sanPham(sanPham)
                        .duongDanAnh(imgReq.getDuongDanAnh())
                        .mauSac(color)
                        .laAnhChinh(order == 1)
                        .thuTuHienThi(order++)
                        .build();
                hinhAnhSanPhamRepository.save(img);
            }
        }

        // Cập nhật các biến thể chi tiết
        List<SanPhamChiTiet> currentVariants = sanPhamChiTietRepository.findBySanPhamId(id);
        Map<Long, SanPhamChiTiet> currentVariantsMap = currentVariants.stream()
                .collect(Collectors.toMap(SanPhamChiTiet::getId, v -> v));

        List<Long> keepIds = new ArrayList<>();

        if (request.getBienTheList() != null) {
            for (SanPhamChiTietRequest variantReq : request.getBienTheList()) {
                KichCo size = kichCoRepository.findById(variantReq.getIdKichCo())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Kích cỡ ID: " + variantReq.getIdKichCo()));
                MauSac color = mauSacRepository.findById(variantReq.getIdMauSac())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Màu sắc ID: " + variantReq.getIdMauSac()));

                if (variantReq.getId() != null && currentVariantsMap.containsKey(variantReq.getId())) {
                    // Cập nhật biến thể đã tồn tại
                    SanPhamChiTiet variant = currentVariantsMap.get(variantReq.getId());
                    if (!variant.getMaSku().equals(variantReq.getMaSku()) && sanPhamChiTietRepository.existsByMaSku(variantReq.getMaSku())) {
                        throw new IllegalArgumentException("Mã SKU đã tồn tại trong hệ thống: " + variantReq.getMaSku());
                    }
                    variant.setMaSku(variantReq.getMaSku());
                    variant.setKichCo(size);
                    variant.setMauSac(color);
                    variant.setGiaBan(variantReq.getGiaBan());
                    variant.setGiaNiemYet(variantReq.getGiaNiemYet());
                    variant.setGiaNhap(variantReq.getGiaNhap());
                    variant.setSoLuongTon(variantReq.getSoLuongTon() != null ? variantReq.getSoLuongTon() : variant.getSoLuongTon());
                    variant.setMucTonKhoToiThieu(variantReq.getMucTonKhoToiThieu() != null ? variantReq.getMucTonKhoToiThieu() : variant.getMucTonKhoToiThieu());
                    sanPhamChiTietRepository.save(variant);
                    keepIds.add(variant.getId());
                } else {
                    // Thêm mới biến thể
                    if (sanPhamChiTietRepository.existsByMaSku(variantReq.getMaSku())) {
                        throw new IllegalArgumentException("Mã SKU đã tồn tại trong hệ thống: " + variantReq.getMaSku());
                    }
                    SanPhamChiTiet variant = SanPhamChiTiet.builder()
                            .sanPham(sanPham)
                            .maSku(variantReq.getMaSku())
                            .kichCo(size)
                            .mauSac(color)
                            .giaBan(variantReq.getGiaBan())
                            .giaNiemYet(variantReq.getGiaNiemYet())
                            .giaNhap(variantReq.getGiaNhap())
                            .soLuongTon(variantReq.getSoLuongTon() != null ? variantReq.getSoLuongTon() : 0)
                            .mucTonKhoToiThieu(variantReq.getMucTonKhoToiThieu() != null ? variantReq.getMucTonKhoToiThieu() : 5)
                            .build();
                    variant = sanPhamChiTietRepository.save(variant);
                    keepIds.add(variant.getId());
                }
            }
        }

        // Xóa những biến thể không còn trong danh sách gửi lên
        for (SanPhamChiTiet variant : currentVariants) {
            if (!keepIds.contains(variant.getId())) {
                sanPhamChiTietRepository.delete(variant);
            }
        }

        productStreamService.broadcastChange();

        Map<Long, DotGiamGia> variantPromoMap = getActivePromotionsEntityMap();
        return mapToResponseDetailed(sanPham, variantPromoMap);
    }

    @Transactional
    public void deleteProduct(Long id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
        // Soft delete: chuyển trạng thái về 0 (Tạm ẩn)
        sanPham.setTrangThai((byte) 0);
        sanPhamRepository.save(sanPham);
        productStreamService.broadcastChange();
    }

    @Transactional
    public void updateStatus(Long id, Byte status) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
        sanPham.setTrangThai(status);
        sanPhamRepository.save(sanPham);
        productStreamService.broadcastChange();
    }

    private void hinh_anh_san_pham_repository_deleteBySanPhamId(Long sanPhamId) {
        List<HinhAnhSanPham> list = hinhAnhSanPhamRepository.findBySanPhamId(sanPhamId);
        hinhAnhSanPhamRepository.deleteAll(list);
    }

    private SanPhamResponse mapToResponseSimple(SanPham sp, Map<Long, DotGiamGia> variantPromoMap) {
        List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
        List<SanPhamResponse.HinhAnhResponse> imgResponses = images.stream().map(img -> 
            SanPhamResponse.HinhAnhResponse.builder()
                    .id(img.getId())
                    .duongDanAnh(img.getDuongDanAnh())
                    .laAnhChinh(img.getLaAnhChinh())
                    .thuTuHienThi(img.getThuTuHienThi())
                    .idMauSac(img.getMauSac() != null ? img.getMauSac().getId() : null)
                    .build()
        ).collect(Collectors.toList());

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
        List<SanPhamChiTietResponse> variantResponses = variants.stream().map(v -> {
            java.math.BigDecimal originalPrice = v.getGiaNiemYet() != null ? v.getGiaNiemYet() : v.getGiaBan();
            java.math.BigDecimal basePrice = v.getGiaBan() != null ? v.getGiaBan() : originalPrice;
            java.math.BigDecimal sellingPrice = basePrice;
            
            DotGiamGia activePromo = variantPromoMap.get(v.getId());
            Integer discountPercent = activePromo != null ? activePromo.getGiaTriGiam() : null;
            if (discountPercent != null && discountPercent > 0) {
                java.math.BigDecimal promoPrice = originalPrice.multiply(java.math.BigDecimal.valueOf(100 - discountPercent))
                        .divide(java.math.BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                sellingPrice = basePrice.min(promoPrice);
            }

            return SanPhamChiTietResponse.builder()
                    .id(v.getId())
                    .maSku(v.getMaSku())
                    .idKichCo(v.getKichCo().getId())
                    .giaTriKichCo(v.getKichCo().getGiaTri())
                    .idMauSac(v.getMauSac().getId())
                    .tenMauSac(v.getMauSac().getTenMau())
                    .maHexMauSac(v.getMauSac().getMaHex())
                    .giaBan(sellingPrice)
                    .giaNiemYet(originalPrice)
                    .giaNhap(v.getGiaNhap())
                    .soLuongTon(v.getSoLuongKhaDung()) // Tương thích ngược: FE đọc soLuongTon chính là lượng khả dụng để bán
                    .soLuongTonThucTe(v.getSoLuongTon())
                    .soLuongTamGiu(v.getSoLuongTamGiu())
                    .soLuongKhaDung(v.getSoLuongKhaDung())
                    .mucTonKhoToiThieu(v.getMucTonKhoToiThieu())
                    .tenChienDich(activePromo != null ? activePromo.getTenChienDich() : null)
                    .idChienDich(activePromo != null ? activePromo.getId() : null)
                    .phanTramGiam(activePromo != null ? activePromo.getGiaTriGiam() : null)
                    .build();
        }).collect(Collectors.toList());

        return SanPhamResponse.builder()
                .id(sp.getId())
                .tenSanPham(sp.getTenSanPham())
                .maSanPham(sp.getMaSanPham() != null ? sp.getMaSanPham() : "SP-LEGACY-" + sp.getId())
                .duongDanTinh(sp.getDuongDanTinh())
                .idThuongHieu(sp.getThuongHieu().getId())
                .tenThuongHieu(sp.getThuongHieu().getTenThuongHieu())
                .idDanhMuc(sp.getDanhMuc().getId())
                .tenDanhMuc(sp.getDanhMuc().getTenDanhMuc())
                .idDeGiay(sp.getDeGiay().getId())
                .tenDeGiay(sp.getDeGiay().getTenDeGiay())
                .idChatLieu(sp.getChatLieu().getId())
                .tenChatLieu(sp.getChatLieu().getTenChatLieu())
                .idCoGiay(sp.getCoGiay().getId())
                .tenCoGiay(sp.getCoGiay().getTenCoGiay())
                .khoiLuongGram(sp.getKhoiLuongGram())
                .trangThai(sp.getTrangThai())
                .gioiTinh(sp.getGioiTinh() != null ? sp.getGioiTinh().name() : "UNISEX")
                .hinhAnhList(imgResponses)
                .bienTheList(variantResponses)
                .build();
    }

    private SanPhamResponse mapToResponseDetailed(SanPham sp, Map<Long, DotGiamGia> variantPromoMap) {
        List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
        List<SanPhamResponse.HinhAnhResponse> imgResponses = images.stream().map(img -> 
            SanPhamResponse.HinhAnhResponse.builder()
                    .id(img.getId())
                    .duongDanAnh(img.getDuongDanAnh())
                    .laAnhChinh(img.getLaAnhChinh())
                    .thuTuHienThi(img.getThuTuHienThi())
                    .idMauSac(img.getMauSac() != null ? img.getMauSac().getId() : null)
                    .build()
        ).collect(Collectors.toList());

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
        List<SanPhamChiTietResponse> variantResponses = variants.stream().map(v -> {
            java.math.BigDecimal originalPrice = v.getGiaNiemYet() != null ? v.getGiaNiemYet() : v.getGiaBan();
            java.math.BigDecimal basePrice = v.getGiaBan() != null ? v.getGiaBan() : originalPrice;
            java.math.BigDecimal sellingPrice = basePrice;
            
            DotGiamGia activePromo = variantPromoMap.get(v.getId());
            Integer discountPercent = activePromo != null ? activePromo.getGiaTriGiam() : null;
            if (discountPercent != null && discountPercent > 0) {
                java.math.BigDecimal promoPrice = originalPrice.multiply(java.math.BigDecimal.valueOf(100 - discountPercent))
                        .divide(java.math.BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
                sellingPrice = basePrice.min(promoPrice);
            }

            return SanPhamChiTietResponse.builder()
                    .id(v.getId())
                    .maSku(v.getMaSku())
                    .idKichCo(v.getKichCo().getId())
                    .giaTriKichCo(v.getKichCo().getGiaTri())
                    .idMauSac(v.getMauSac().getId())
                    .tenMauSac(v.getMauSac().getTenMau())
                    .maHexMauSac(v.getMauSac().getMaHex())
                    .giaBan(sellingPrice)
                    .giaNiemYet(originalPrice)
                    .giaNhap(v.getGiaNhap())
                    .soLuongTon(v.getSoLuongKhaDung()) // Tương thích ngược: FE đọc soLuongTon chính là lượng khả dụng để bán
                    .soLuongTonThucTe(v.getSoLuongTon())
                    .soLuongTamGiu(v.getSoLuongTamGiu())
                    .soLuongKhaDung(v.getSoLuongKhaDung())
                    .mucTonKhoToiThieu(v.getMucTonKhoToiThieu())
                    .tenChienDich(activePromo != null ? activePromo.getTenChienDich() : null)
                    .idChienDich(activePromo != null ? activePromo.getId() : null)
                    .phanTramGiam(activePromo != null ? activePromo.getGiaTriGiam() : null)
                    .build();
        }).collect(Collectors.toList());

        return SanPhamResponse.builder()
                .id(sp.getId())
                .tenSanPham(sp.getTenSanPham())
                .maSanPham(sp.getMaSanPham() != null ? sp.getMaSanPham() : "SP-LEGACY-" + sp.getId())
                .duongDanTinh(sp.getDuongDanTinh())
                .idThuongHieu(sp.getThuongHieu().getId())
                .tenThuongHieu(sp.getThuongHieu().getTenThuongHieu())
                .idDanhMuc(sp.getDanhMuc().getId())
                .tenDanhMuc(sp.getDanhMuc().getTenDanhMuc())
                .idDeGiay(sp.getDeGiay().getId())
                .tenDeGiay(sp.getDeGiay().getTenDeGiay())
                .idChatLieu(sp.getChatLieu().getId())
                .tenChatLieu(sp.getChatLieu().getTenChatLieu())
                .idCoGiay(sp.getCoGiay().getId())
                .tenCoGiay(sp.getCoGiay().getTenCoGiay())
                .moTaChiTiet(sp.getMoTaChiTiet())
                .khoiLuongGram(sp.getKhoiLuongGram())
                .tieuDeSeo(sp.getTieuDeSeo())
                .moTaSeo(sp.getMoTaSeo())
                .trangThai(sp.getTrangThai())
                .gioiTinh(sp.getGioiTinh() != null ? sp.getGioiTinh().name() : "UNISEX")
                .hinhAnhList(imgResponses)
                .bienTheList(variantResponses)
                .build();
    }

    private GioiTinh parseGioiTinh(String s) {
        if (s == null) return GioiTinh.UNISEX;
        try {
            return GioiTinh.valueOf(s.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return GioiTinh.UNISEX;
        }
    }

    @Transactional
    public void adjustVariantStock(Long variantId, Integer change) {
        SanPhamChiTiet variant = sanPhamChiTietRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm chi tiết ID: " + variantId));
        
        if (change < 0) {
            // Thêm vào giỏ POS: Tăng lượng tạm giữ (giảm lượng khả dụng)
            int qtyToReserve = Math.abs(change);
            if (variant.getSoLuongKhaDung() < qtyToReserve) {
                throw new IllegalArgumentException("Số lượng tồn kho khả dụng không đủ! Biến thể SKU: " + 
                        variant.getMaSku() + " chỉ còn " + variant.getSoLuongKhaDung() + " sản phẩm có thể bán.");
            }
            variant.setSoLuongTamGiu(variant.getSoLuongTamGiu() + qtyToReserve);
        } else if (change > 0) {
            // Bớt/xóa khỏi giỏ POS: Giảm lượng tạm giữ (tăng lượng khả dụng)
            int newReserved = variant.getSoLuongTamGiu() - change;
            variant.setSoLuongTamGiu(Math.max(0, newReserved));
        }
        
        sanPhamChiTietRepository.save(variant);
        productStreamService.broadcastChange();
    }

    private String toSlug(String input) {
        String nowhitespace = Pattern.compile("\\s+").matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String slug = pattern.matcher(normalized).replaceAll("").toLowerCase();
        slug = slug.replaceAll("[đĐ]", "d");
        return slug.replaceAll("[^a-z0-9\\-]", "");
    }

    public Map<Long, Integer> getActivePromotionsMap() {
        LocalDateTime now = LocalDateTime.now();
        List<DotGiamGia> activePromotions = dotGiamGiaRepository.findActivePromotions(now);
        Map<Long, Integer> variantDiscountMap = new HashMap<>();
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
        return variantDiscountMap;
    }



    public Map<Long, DotGiamGia> getActivePromotionsEntityMap() {
        LocalDateTime now = LocalDateTime.now();
        List<DotGiamGia> activePromotions = dotGiamGiaRepository.findActivePromotions(now);
        Map<Long, DotGiamGia> variantPromoMap = new HashMap<>();
        for (DotGiamGia promo : activePromotions) {
            if (promo.getSanPhamChiTiets() != null) {
                for (SanPhamChiTiet variant : promo.getSanPhamChiTiets()) {
                    DotGiamGia currentBest = variantPromoMap.get(variant.getId());
                    if (currentBest == null || (promo.getGiaTriGiam() != null && currentBest.getGiaTriGiam() != null && promo.getGiaTriGiam() > currentBest.getGiaTriGiam())) {
                        variantPromoMap.put(variant.getId(), promo);
                    }
                }
            }
        }
        return variantPromoMap;
    }

    private void validateSanPhamRequest(SanPhamRequest request) {
        if (request.getTenSanPham() == null || request.getTenSanPham().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống!");
        }
        
        // Chuẩn hóa tên sản phẩm: gộp các khoảng trắng thừa
        request.setTenSanPham(request.getTenSanPham().trim().replaceAll("\\s+", " "));
        
        if (request.getTenSanPham().length() < 5) {
            throw new IllegalArgumentException("Tên sản phẩm phải có ít nhất 5 ký tự!");
        }
        if (request.getTenSanPham().length() > 100) {
            throw new IllegalArgumentException("Tên sản phẩm không được vượt quá 100 ký tự!");
        }

        if (!request.getTenSanPham().matches("^[a-zA-Z0-9\\s/\\-()\\p{L}\\p{M}]+$")) {
            throw new IllegalArgumentException("Tên sản phẩm chỉ được chứa chữ cái, chữ số, khoảng trắng và các ký tự: -, /, (, )");
        }

        // Kiểm tra trống các thuộc tính bắt buộc (chặn Null)
        if (request.getIdThuongHieu() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Thương hiệu!");
        }
        if (request.getIdDanhMuc() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Danh mục!");
        }
        if (request.getIdDeGiay() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Loại đế giày!");
        }
        if (request.getIdChatLieu() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Chất liệu!");
        }
        if (request.getIdCoGiay() == null) {
            throw new IllegalArgumentException("Vui lòng chọn Loại cổ giày!");
        }

        // Kiểm tra Mã sản phẩm không chứa ký tự đặc biệt & khoảng trắng
        String maSp = request.getMaSanPham();
        if (maSp != null && !maSp.trim().isEmpty()) {
            maSp = maSp.trim().toUpperCase();
            if (!maSp.matches("^[A-Z0-9-_]+$")) {
                throw new IllegalArgumentException("Mã sản phẩm chỉ được chứa chữ cái không dấu, chữ số, dấu gạch ngang (-) và gạch dưới (_), không chứa khoảng trắng hay ký tự đặc biệt!");
            }
            request.setMaSanPham(maSp);
        }

        if (request.getKhoiLuongGram() == null || request.getKhoiLuongGram() <= 0) {
            throw new IllegalArgumentException("Khối lượng phải là số nguyên dương lớn hơn 0!");
        }
        if (request.getHinhAnhList() == null || request.getHinhAnhList().isEmpty()) {
            throw new IllegalArgumentException("Sản phẩm phải có ít nhất 1 hình ảnh!");
        }
        if (request.getBienTheList() == null || request.getBienTheList().isEmpty()) {
            throw new IllegalArgumentException("Sản phẩm phải có ít nhất 1 biến thể!");
        }

        // Validate variants
        Set<String> colorSizeSet = new HashSet<>();
        Set<String> skuSet = new HashSet<>();
        for (int i = 0; i < request.getBienTheList().size(); i++) {
            SanPhamChiTietRequest v = request.getBienTheList().get(i);
            int idx = i + 1;
            
            if (v.getIdMauSac() == null) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Chưa chọn Màu sắc!");
            }
            if (v.getIdKichCo() == null) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Chưa chọn Kích cỡ!");
            }
            if (v.getMaSku() == null || v.getMaSku().trim().isEmpty()) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Chưa nhập Mã SKU!");
            }

            // Chuẩn hóa và validate format SKU (không khoảng trắng, không ký tự đặc biệt)
            String sku = v.getMaSku().trim().toUpperCase();
            if (!sku.matches("^[A-Z0-9-_]+$")) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Mã SKU '" + v.getMaSku() + "' không hợp lệ! Chỉ được chứa chữ cái không dấu, chữ số, dấu gạch ngang (-) và gạch dưới (_).");
            }
            v.setMaSku(sku);

            // Uniqueness checks
            String colorSizeKey = v.getIdMauSac() + "-" + v.getIdKichCo();
            if (colorSizeSet.contains(colorSizeKey)) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Tổ hợp Màu sắc và Kích cỡ này đã bị trùng lặp!");
            }
            colorSizeSet.add(colorSizeKey);

            if (skuSet.contains(sku)) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Mã SKU '" + sku + "' bị trùng lặp trong danh sách!");
            }
            skuSet.add(sku);

            // Price validations
            if (v.getGiaNhap() == null || v.getGiaNhap().compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Giá nhập phải lớn hơn hoặc bằng 0!");
            }
            if (v.getGiaNiemYet() == null || v.getGiaNiemYet().compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Giá niêm yết phải lớn hơn hoặc bằng 0!");
            }
            if (v.getGiaBan() == null || v.getGiaBan().compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Giá bán phải lớn hơn hoặc bằng 0!");
            }
            if (v.getGiaBan().compareTo(v.getGiaNiemYet()) > 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Giá bán không được lớn hơn giá niêm yết!");
            }
            if (v.getGiaBan().compareTo(v.getGiaNhap()) < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Giá bán không được nhỏ hơn giá nhập (tránh bán lỗ)!");
            }
            if (v.getSoLuongTon() == null || v.getSoLuongTon() < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Số lượng tồn kho phải lớn hơn hoặc bằng 0!");
            }
            if (v.getMucTonKhoToiThieu() == null || v.getMucTonKhoToiThieu() < 0) {
                throw new IllegalArgumentException("Dòng biến thể thứ " + idx + ": Hạn mức báo yếu phải lớn hơn hoặc bằng 0!");
            }
        }
    }

    @Override
    @Transactional
    public void syncPosReservations(Map<Long, Integer> activeReservations) {
        // 1. Reset all reserved stock to 0
        sanPhamChiTietRepository.resetAllReservedStock();
        
        // 2. Set reserved stock for active items
        if (activeReservations != null) {
            for (Map.Entry<Long, Integer> entry : activeReservations.entrySet()) {
                Long variantId = entry.getKey();
                Integer qty = entry.getValue();
                if (qty != null && qty > 0) {
                    sanPhamChiTietRepository.updateReservedStock(variantId, qty);
                }
            }
        }
    }

    @Override
    public boolean existsByTenSanPham(String tenSanPham) {
        return sanPhamRepository.existsByTenSanPham(tenSanPham);
    }

    @Override
    public boolean existsByTenSanPhamAndIdNot(String tenSanPham, Long id) {
        return sanPhamRepository.existsByTenSanPhamAndIdNot(tenSanPham, id);
    }

    @Override
    public boolean existsByMaSanPham(String maSanPham) {
        return sanPhamRepository.existsByMaSanPham(maSanPham);
    }

    @Override
    public boolean existsByMaSanPhamAndIdNot(String maSanPham, Long id) {
        return sanPhamRepository.existsByMaSanPhamAndIdNot(maSanPham, id);
    }

    @Override
    public boolean existsByMaSku(String maSku) {
        return sanPhamChiTietRepository.existsByMaSku(maSku);
    }

    @Override
    public boolean isSkuUnique(String maSku, Long excludeVariantId) {
        java.util.Optional<com.titanium.shoeshop.entity.SanPhamChiTiet> variantOpt = sanPhamChiTietRepository.findByMaSku(maSku);
        if (variantOpt.isPresent()) {
            return excludeVariantId != null && variantOpt.get().getId().equals(excludeVariantId);
        }
        return true;
    }
}
