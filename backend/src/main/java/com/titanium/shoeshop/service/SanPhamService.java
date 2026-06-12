package com.titanium.shoeshop.service;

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
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SanPhamService {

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

    public Page<SanPhamResponse> getProducts(String keyword, Long brandId, Long categoryId, Byte status, Pageable pageable) {
        Page<SanPham> productsPage = sanPhamRepository.searchProducts(keyword, brandId, categoryId, status, pageable);
        return productsPage.map(this::mapToResponseSimple);
    }

    public SanPhamResponse getProductById(Long id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
        return mapToResponseDetailed(sanPham);
    }

    @Transactional
    public SanPhamResponse createProduct(SanPhamRequest request) {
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
        SanPham sanPham = SanPham.builder()
                .tenSanPham(request.getTenSanPham())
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
                .build();

        sanPham = sanPhamRepository.save(sanPham);

        // Lưu hình ảnh
        if (request.getHinhAnhList() != null) {
            int order = 1;
            for (String imgUrl : request.getHinhAnhList()) {
                HinhAnhSanPham img = HinhAnhSanPham.builder()
                        .sanPham(sanPham)
                        .duongDanAnh(imgUrl)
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

        return mapToResponseDetailed(sanPham);
    }

    @Transactional
    public SanPhamResponse updateProduct(Long id, SanPhamRequest request) {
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

        sanPhamRepository.save(sanPham);

        // Cập nhật lại hình ảnh (Xóa các ảnh cũ và ghi mới)
        hinh_anh_san_pham_repository_deleteBySanPhamId(id);
        if (request.getHinhAnhList() != null) {
            int order = 1;
            for (String imgUrl : request.getHinhAnhList()) {
                HinhAnhSanPham img = HinhAnhSanPham.builder()
                        .sanPham(sanPham)
                        .duongDanAnh(imgUrl)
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

        return mapToResponseDetailed(sanPham);
    }

    @Transactional
    public void deleteProduct(Long id) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
        // Soft delete: chuyển trạng thái về 0 (Tạm ẩn)
        sanPham.setTrangThai((byte) 0);
        sanPhamRepository.save(sanPham);
    }

    @Transactional
    public void updateStatus(Long id, Byte status) {
        SanPham sanPham = sanPhamRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
        sanPham.setTrangThai(status);
        sanPhamRepository.save(sanPham);
    }

    private void hinh_anh_san_pham_repository_deleteBySanPhamId(Long sanPhamId) {
        List<HinhAnhSanPham> list = hinhAnhSanPhamRepository.findBySanPhamId(sanPhamId);
        hinhAnhSanPhamRepository.deleteAll(list);
    }

    private SanPhamResponse mapToResponseSimple(SanPham sp) {
        List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
        List<String> imgUrls = images.stream().map(HinhAnhSanPham::getDuongDanAnh).collect(Collectors.toList());

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
        List<SanPhamChiTietResponse> variantResponses = variants.stream().map(v -> 
            SanPhamChiTietResponse.builder()
                    .id(v.getId())
                    .maSku(v.getMaSku())
                    .idKichCo(v.getKichCo().getId())
                    .giaTriKichCo(v.getKichCo().getGiaTri())
                    .idMauSac(v.getMauSac().getId())
                    .tenMauSac(v.getMauSac().getTenMau())
                    .maHexMauSac(v.getMauSac().getMaHex())
                    .giaBan(v.getGiaBan())
                    .giaNiemYet(v.getGiaNiemYet())
                    .giaNhap(v.getGiaNhap())
                    .soLuongTon(v.getSoLuongTon())
                    .mucTonKhoToiThieu(v.getMucTonKhoToiThieu())
                    .build()
        ).collect(Collectors.toList());

        return SanPhamResponse.builder()
                .id(sp.getId())
                .tenSanPham(sp.getTenSanPham())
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
                .hinhAnhList(imgUrls)
                .bienTheList(variantResponses)
                .build();
    }

    private SanPhamResponse mapToResponseDetailed(SanPham sp) {
        List<HinhAnhSanPham> images = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
        List<String> imgUrls = images.stream().map(HinhAnhSanPham::getDuongDanAnh).collect(Collectors.toList());

        List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
        List<SanPhamChiTietResponse> variantResponses = variants.stream().map(v -> 
            SanPhamChiTietResponse.builder()
                    .id(v.getId())
                    .maSku(v.getMaSku())
                    .idKichCo(v.getKichCo().getId())
                    .giaTriKichCo(v.getKichCo().getGiaTri())
                    .idMauSac(v.getMauSac().getId())
                    .tenMauSac(v.getMauSac().getTenMau())
                    .maHexMauSac(v.getMauSac().getMaHex())
                    .giaBan(v.getGiaBan())
                    .giaNiemYet(v.getGiaNiemYet())
                    .giaNhap(v.getGiaNhap())
                    .soLuongTon(v.getSoLuongTon())
                    .mucTonKhoToiThieu(v.getMucTonKhoToiThieu())
                    .build()
        ).collect(Collectors.toList());

        return SanPhamResponse.builder()
                .id(sp.getId())
                .tenSanPham(sp.getTenSanPham())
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
                .hinhAnhList(imgUrls)
                .bienTheList(variantResponses)
                .build();
    }

    @Transactional
    public void adjustVariantStock(Long variantId, Integer change) {
        SanPhamChiTiet variant = sanPhamChiTietRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm chi tiết ID: " + variantId));
        int newStock = variant.getSoLuongTon() + change;
        if (newStock < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không đủ. Biến thể SKU: " + variant.getMaSku() + " chỉ còn " + variant.getSoLuongTon() + " đôi.");
        }
        variant.setSoLuongTon(newStock);
        sanPhamChiTietRepository.save(variant);
    }

    private String toSlug(String input) {
        String nowhitespace = Pattern.compile("\\s+").matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String slug = pattern.matcher(normalized).replaceAll("").toLowerCase();
        slug = slug.replaceAll("[đĐ]", "d");
        return slug.replaceAll("[^a-z0-9\\-]", "");
    }
}
