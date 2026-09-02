package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.service.LichLamViecService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/lich-lam-viec")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class LichLamViecController {

    private final LichLamViecService lichLamViecService;

    @GetMapping("/tuan")
    public ResponseEntity<Map<String, Object>> getLichTuan(
            @RequestParam(name = "idNhanVien", required = false) Long idNhanVien,
            @RequestParam(name = "date", required = false) String date) {
        LocalDate parsedDate = LocalDate.now();
        if (date != null && !date.trim().isEmpty()) {
            try {
                parsedDate = LocalDate.parse(date.trim());
            } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(lichLamViecService.getLichTuan(idNhanVien, parsedDate));
    }
}
