package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.DanhGiaSanPhamDTO;
import com.titanium.shoeshop.dto.TaoDanhGiaRequest;
import com.titanium.shoeshop.dto.ThongKeDanhGiaSanPhamDTO;
import com.titanium.shoeshop.service.DanhGiaSanPhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/danh-gia")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class DanhGiaCustomerController {

    private final DanhGiaSanPhamService danhGiaSanPhamService;

    @GetMapping("/san-pham/{idSanPham}")
    public ResponseEntity<List<DanhGiaSanPhamDTO>> getDanhSachBySanPham(
            @PathVariable(name = "idSanPham") Long idSanPham,
            @RequestParam(name = "soSao", required = false) Integer soSao) {
        // Customer view only shows active reviews (trangThai = 1)
        return ResponseEntity.ok(danhGiaSanPhamService.getDanhSachDanhGiaBySanPham(idSanPham, soSao, 1));
    }

    @GetMapping("/san-pham/{idSanPham}/thong-ke")
    public ResponseEntity<ThongKeDanhGiaSanPhamDTO> getThongKeSanPham(
            @PathVariable(name = "idSanPham") Long idSanPham) {
        return ResponseEntity.ok(danhGiaSanPhamService.getThongKeChiTietSanPham(idSanPham));
    }

    @PostMapping
    public ResponseEntity<DanhGiaSanPhamDTO> taoDanhGia(@RequestBody TaoDanhGiaRequest request) {
        return ResponseEntity.ok(danhGiaSanPhamService.taoDanhGia(request));
    }
}
