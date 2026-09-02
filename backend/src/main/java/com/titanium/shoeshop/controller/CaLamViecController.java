package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.BanGiaoCaRequest;
import com.titanium.shoeshop.dto.CaLamViecDTO;
import com.titanium.shoeshop.dto.MoCaRequest;
import com.titanium.shoeshop.dto.ThuChiCaRequest;
import com.titanium.shoeshop.entity.PhieuThuChiCa;
import com.titanium.shoeshop.service.CaLamViecService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ca-lam-viec")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class CaLamViecController {

    private final CaLamViecService caLamViecService;

    @PostMapping("/mo-ca")
    public ResponseEntity<CaLamViecDTO> moCa(@RequestBody MoCaRequest request) {
        return ResponseEntity.ok(caLamViecService.moCa(request));
    }

    @GetMapping({"/hien-tai", "/active"})
    public ResponseEntity<CaLamViecDTO> getCaHienTai(@RequestParam(name = "idNhanVien", required = false) Long idNhanVien) {
        CaLamViecDTO dto = caLamViecService.getCaHienTai(idNhanVien);
        if (dto == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping({"/gui-ban-giao", "/dong-ca"})
    public ResponseEntity<CaLamViecDTO> guiBanGiao(@RequestBody BanGiaoCaRequest request) {
        return ResponseEntity.ok(caLamViecService.guiBanGiao(request));
    }

    @PostMapping("/xac-nhan-ban-giao")
    public ResponseEntity<CaLamViecDTO> xacNhanBanGiao(@RequestParam(name = "idCaLamViec") Long idCaLamViec) {
        return ResponseEntity.ok(caLamViecService.xacNhanBanGiao(idCaLamViec));
    }

    @PostMapping("/thu-chi")
    public ResponseEntity<PhieuThuChiCa> themPhieuThuChi(@RequestBody ThuChiCaRequest request) {
        return ResponseEntity.ok(caLamViecService.themPhieuThuChi(request));
    }

    @GetMapping("/{id}/thu-chi")
    public ResponseEntity<List<PhieuThuChiCa>> getDanhSachThuChi(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(caLamViecService.getDanhSachThuChi(id));
    }

    @GetMapping("/tat-ca")
    public ResponseEntity<List<CaLamViecDTO>> getDanhSachTatCaCa() {
        return ResponseEntity.ok(caLamViecService.getDanhSachTatCaCa());
    }
}
