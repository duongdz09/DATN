package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.DanhGiaSanPhamDTO;
import com.titanium.shoeshop.dto.PhanHoiDanhGiaRequest;
import com.titanium.shoeshop.dto.ThongKeDanhGiaSanPhamDTO;
import com.titanium.shoeshop.dto.ThongKeTongQuanDanhGiaDTO;
import com.titanium.shoeshop.service.DanhGiaSanPhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/danh-gia")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class DanhGiaAdminController {

    private final DanhGiaSanPhamService danhGiaSanPhamService;

    @GetMapping("/tong-quan")
    public ResponseEntity<ThongKeTongQuanDanhGiaDTO> getThongKeTongQuan() {
        return ResponseEntity.ok(danhGiaSanPhamService.getThongKeTongQuan());
    }

    @GetMapping("/thong-ke")
    public ResponseEntity<List<ThongKeDanhGiaSanPhamDTO>> getThongKeTheoSanPham(
            @RequestParam(name = "keyword", required = false) String keyword) {
        return ResponseEntity.ok(danhGiaSanPhamService.getThongKeDanhGiaTheoSanPham(keyword));
    }

    @GetMapping
    public ResponseEntity<List<DanhGiaSanPhamDTO>> getAllDanhGia(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "soSao", required = false) Integer soSao,
            @RequestParam(name = "trangThai", required = false) Integer trangThai,
            @RequestParam(name = "daPhanHoi", required = false) Boolean daPhanHoi,
            @RequestParam(name = "idSanPham", required = false) Long idSanPham) {
        return ResponseEntity.ok(danhGiaSanPhamService.getAllDanhGia(keyword, soSao, trangThai, daPhanHoi, idSanPham));
    }

    @GetMapping("/san-pham/{idSanPham}")
    public ResponseEntity<List<DanhGiaSanPhamDTO>> getDanhSachBySanPham(
            @PathVariable(name = "idSanPham") Long idSanPham,
            @RequestParam(name = "soSao", required = false) Integer soSao,
            @RequestParam(name = "trangThai", required = false) Integer trangThai) {
        return ResponseEntity.ok(danhGiaSanPhamService.getDanhSachDanhGiaBySanPham(idSanPham, soSao, trangThai));
    }

    @PostMapping("/{id}/phan-hoi")
    public ResponseEntity<DanhGiaSanPhamDTO> phanHoiDanhGia(
            @PathVariable(name = "id") Long id,
            @RequestBody PhanHoiDanhGiaRequest request) {
        return ResponseEntity.ok(danhGiaSanPhamService.phanHoiDanhGia(id, request));
    }

    @DeleteMapping("/{id}/phan-hoi")
    public ResponseEntity<DanhGiaSanPhamDTO> xoaPhanHoi(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(danhGiaSanPhamService.xoaPhanHoi(id));
    }

    @PatchMapping("/{id}/trang-thai")
    public ResponseEntity<DanhGiaSanPhamDTO> doiTrangThai(
            @PathVariable(name = "id") Long id,
            @RequestParam(name = "trangThai", required = false) Integer trangThai) {
        return ResponseEntity.ok(danhGiaSanPhamService.doiTrangThai(id, trangThai));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> xoaDanhGia(@PathVariable(name = "id") Long id) {
        danhGiaSanPhamService.xoaDanhGia(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa đánh giá thành công"));
    }
}
