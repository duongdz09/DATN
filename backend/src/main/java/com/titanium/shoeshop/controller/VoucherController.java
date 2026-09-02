package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.VoucherRequest;
import com.titanium.shoeshop.dto.VoucherResponse;
import com.titanium.shoeshop.service.VoucherService;
import com.titanium.shoeshop.service.VoucherStreamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class VoucherController {

    private final VoucherService voucherService;
    private final VoucherStreamService voucherStreamService;

    @GetMapping(value = "/vouchers/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamVouchers() {
        return voucherStreamService.createEmitter();
    }

    // Admin Endpoints
    @GetMapping("/admin/vouchers")
    public ResponseEntity<Page<VoucherResponse>> getVouchers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<VoucherResponse> vouchers = voucherService.getVouchers(keyword, status, pageable);
        return ResponseEntity.ok(vouchers);
    }

    @GetMapping("/admin/vouchers/{id}")
    public ResponseEntity<VoucherResponse> getVoucherById(@PathVariable Long id) {
        return ResponseEntity.ok(voucherService.getVoucherById(id));
    }

    @PostMapping("/admin/vouchers")
    public ResponseEntity<VoucherResponse> createVoucher(@Valid @RequestBody VoucherRequest request) {
        VoucherResponse response = voucherService.createVoucher(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/admin/vouchers/{id}")
    public ResponseEntity<VoucherResponse> updateVoucher(
            @PathVariable Long id,
            @Valid @RequestBody VoucherRequest request) {
        VoucherResponse response = voucherService.updateVoucher(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/vouchers/{id}")
    public ResponseEntity<Void> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vouchers/apply")
    public ResponseEntity<VoucherResponse> applyVoucher(
            @RequestParam String code,
            @RequestParam BigDecimal orderAmount,
            @RequestParam(required = false) String customerRank) {
        VoucherResponse response = voucherService.validateAndCalculateDiscount(code, orderAmount, customerRank);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/vouchers/available")
    public ResponseEntity<java.util.List<VoucherResponse>> getAvailableVouchers(
            @RequestParam BigDecimal orderAmount,
            @RequestParam(required = false) String customerRank) {
        return ResponseEntity.ok(voucherService.getAvailableVouchers(orderAmount, customerRank));
    }
}
