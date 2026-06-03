package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.AttributeResponse;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.*;
import com.titanium.shoeshop.service.AttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/attributes")
public class AttributeController {

    private final AttributeService attributeService;

    // Repositories
    private final ThuongHieuRepository thuongHieuRepository;
    private final DanhMucRepository danhMucRepository;
    private final DeGiayRepository deGiayRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final CoGiayRepository coGiayRepository;
    private final KichCoRepository kichCoRepository;
    private final MauSacRepository mauSacRepository;

    // 1. Get all attributes for dropdown selection
    @GetMapping
    public ResponseEntity<AttributeResponse> getAttributes() {
        return ResponseEntity.ok(attributeService.getProductAttributes());
    }

    // ==========================================
    // 2. THƯƠNG HIỆU (BRANDS) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/brands")
    public ResponseEntity<List<ThuongHieu>> getBrands() {
        return ResponseEntity.ok(thuongHieuRepository.findAll());
    }

    @PostMapping("/brands")
    public ResponseEntity<ThuongHieu> createBrand(@RequestBody ThuongHieu brand) {
        return new ResponseEntity<>(thuongHieuRepository.save(brand), HttpStatus.CREATED);
    }

    @PutMapping("/brands/{id}")
    public ResponseEntity<ThuongHieu> updateBrand(@PathVariable Long id, @RequestBody ThuongHieu brandData) {
        ThuongHieu brand = thuongHieuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu với ID: " + id));
        brand.setTenThuongHieu(brandData.getTenThuongHieu());
        brand.setXuatXu(brandData.getXuatXu());
        brand.setMoTa(brandData.getMoTa());
        return ResponseEntity.ok(thuongHieuRepository.save(brand));
    }

    @DeleteMapping("/brands/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable Long id) {
        if (!thuongHieuRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy thương hiệu với ID: " + id);
        }
        thuongHieuRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 3. DANH MỤC (CATEGORIES) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/categories")
    public ResponseEntity<List<DanhMuc>> getCategories() {
        return ResponseEntity.ok(danhMucRepository.findAll());
    }

    @PostMapping("/categories")
    public ResponseEntity<DanhMuc> createCategory(@RequestBody DanhMuc cat) {
        if (cat.getDuongDanTinh() == null || cat.getDuongDanTinh().isEmpty()) {
            cat.setDuongDanTinh(cat.getTenDanhMuc().toLowerCase().replaceAll("[^a-z0-9]", "-"));
        }
        return new ResponseEntity<>(danhMucRepository.save(cat), HttpStatus.CREATED);
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<DanhMuc> updateCategory(@PathVariable Long id, @RequestBody DanhMuc catData) {
        DanhMuc cat = danhMucRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với ID: " + id));
        cat.setTenDanhMuc(catData.getTenDanhMuc());
        cat.setDuongDanTinh(catData.getDuongDanTinh());
        cat.setDanhMucCha(catData.getDanhMucCha());
        return ResponseEntity.ok(danhMucRepository.save(cat));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        if (!danhMucRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy danh mục với ID: " + id);
        }
        danhMucRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 4. ĐẾ GIÀY (SOLES) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/soles")
    public ResponseEntity<List<DeGiay>> getSoles() {
        return ResponseEntity.ok(deGiayRepository.findAll());
    }

    @PostMapping("/soles")
    public ResponseEntity<DeGiay> createSole(@RequestBody DeGiay sole) {
        return new ResponseEntity<>(deGiayRepository.save(sole), HttpStatus.CREATED);
    }

    @PutMapping("/soles/{id}")
    public ResponseEntity<DeGiay> updateSole(@PathVariable Integer id, @RequestBody DeGiay soleData) {
        DeGiay sole = deGiayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đế giày với ID: " + id));
        sole.setTenDeGiay(soleData.getTenDeGiay());
        return ResponseEntity.ok(deGiayRepository.save(sole));
    }

    @DeleteMapping("/soles/{id}")
    public ResponseEntity<Void> deleteSole(@PathVariable Integer id) {
        if (!deGiayRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy đế giày với ID: " + id);
        }
        deGiayRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 5. CHẤT LIỆU (MATERIALS) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/materials")
    public ResponseEntity<List<ChatLieu>> getMaterials() {
        return ResponseEntity.ok(chatLieuRepository.findAll());
    }

    @PostMapping("/materials")
    public ResponseEntity<ChatLieu> createMaterial(@RequestBody ChatLieu mat) {
        return new ResponseEntity<>(chatLieuRepository.save(mat), HttpStatus.CREATED);
    }

    @PutMapping("/materials/{id}")
    public ResponseEntity<ChatLieu> updateMaterial(@PathVariable Integer id, @RequestBody ChatLieu matData) {
        ChatLieu mat = chatLieuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chất liệu với ID: " + id));
        mat.setTenChatLieu(matData.getTenChatLieu());
        return ResponseEntity.ok(chatLieuRepository.save(mat));
    }

    @DeleteMapping("/materials/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Integer id) {
        if (!chatLieuRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy chất liệu với ID: " + id);
        }
        chatLieuRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 6. CỔ GIÀY (COLLARS) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/collars")
    public ResponseEntity<List<CoGiay>> getCollars() {
        return ResponseEntity.ok(coGiayRepository.findAll());
    }

    @PostMapping("/collars")
    public ResponseEntity<CoGiay> createCollar(@RequestBody CoGiay collar) {
        return new ResponseEntity<>(coGiayRepository.save(collar), HttpStatus.CREATED);
    }

    @PutMapping("/collars/{id}")
    public ResponseEntity<CoGiay> updateCollar(@PathVariable Integer id, @RequestBody CoGiay collarData) {
        CoGiay collar = coGiayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cổ giày với ID: " + id));
        collar.setTenCoGiay(collarData.getTenCoGiay());
        return ResponseEntity.ok(coGiayRepository.save(collar));
    }

    @DeleteMapping("/collars/{id}")
    public ResponseEntity<Void> deleteCollar(@PathVariable Integer id) {
        if (!coGiayRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy cổ giày với ID: " + id);
        }
        coGiayRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 7. KÍCH CỠ (SIZES) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/sizes")
    public ResponseEntity<List<KichCo>> getSizes() {
        return ResponseEntity.ok(kichCoRepository.findAll());
    }

    @PostMapping("/sizes")
    public ResponseEntity<KichCo> createSize(@RequestBody KichCo size) {
        return new ResponseEntity<>(kichCoRepository.save(size), HttpStatus.CREATED);
    }

    @PutMapping("/sizes/{id}")
    public ResponseEntity<KichCo> updateSize(@PathVariable Integer id, @RequestBody KichCo sizeData) {
        KichCo size = kichCoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kích cỡ với ID: " + id));
        size.setGiaTri(sizeData.getGiaTri());
        return ResponseEntity.ok(kichCoRepository.save(size));
    }

    @DeleteMapping("/sizes/{id}")
    public ResponseEntity<Void> deleteSize(@PathVariable Integer id) {
        if (!kichCoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy kích cỡ với ID: " + id);
        }
        kichCoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 8. MÀU SẮC (COLORS) CRUD MAPPINGS
    // ==========================================
    @GetMapping("/colors")
    public ResponseEntity<List<MauSac>> getColors() {
        return ResponseEntity.ok(mauSacRepository.findAll());
    }

    @PostMapping("/colors")
    public ResponseEntity<MauSac> createColor(@RequestBody MauSac color) {
        return new ResponseEntity<>(mauSacRepository.save(color), HttpStatus.CREATED);
    }

    @PutMapping("/colors/{id}")
    public ResponseEntity<MauSac> updateColor(@PathVariable Integer id, @RequestBody MauSac colorData) {
        MauSac color = mauSacRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy màu sắc với ID: " + id));
        color.setTenMau(colorData.getTenMau());
        color.setMaHex(colorData.getMaHex());
        return ResponseEntity.ok(mauSacRepository.save(color));
    }

    @DeleteMapping("/colors/{id}")
    public ResponseEntity<Void> deleteColor(@PathVariable Integer id) {
        if (!mauSacRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy màu sắc với ID: " + id);
        }
        mauSacRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
