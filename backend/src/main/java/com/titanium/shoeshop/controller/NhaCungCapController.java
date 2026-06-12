package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.NhaCungCapRequest;
import com.titanium.shoeshop.dto.NhaCungCapResponse;
import com.titanium.shoeshop.service.NhaCungCapService;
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
@RequestMapping("/api/admin/suppliers")
public class NhaCungCapController {

    private final NhaCungCapService nhaCungCapService;

    @GetMapping
    public ResponseEntity<Page<NhaCungCapResponse>> getSuppliers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<NhaCungCapResponse> suppliers = nhaCungCapService.getSuppliers(keyword, status, pageable);
        return ResponseEntity.ok(suppliers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NhaCungCapResponse> getSupplierById(@PathVariable Long id) {
        return ResponseEntity.ok(nhaCungCapService.getSupplierById(id));
    }

    @PostMapping
    public ResponseEntity<NhaCungCapResponse> createSupplier(@Valid @RequestBody NhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.createSupplier(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NhaCungCapResponse> updateSupplier(
            @PathVariable Long id,
            @Valid @RequestBody NhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.updateSupplier(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        nhaCungCapService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }
}
