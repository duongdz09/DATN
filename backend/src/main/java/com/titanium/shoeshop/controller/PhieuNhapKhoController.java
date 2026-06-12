package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.PhieuNhapKhoRequest;
import com.titanium.shoeshop.dto.PhieuNhapKhoResponse;
import com.titanium.shoeshop.service.PhieuNhapKhoService;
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
@RequestMapping("/api/admin/imports")
public class PhieuNhapKhoController {

    private final PhieuNhapKhoService phieuNhapKhoService;

    @GetMapping
    public ResponseEntity<Page<PhieuNhapKhoResponse>> getImportNotes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<PhieuNhapKhoResponse> list = phieuNhapKhoService.getImportNotes(keyword, status, pageable);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhieuNhapKhoResponse> getImportNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(phieuNhapKhoService.getImportNoteById(id));
    }

    @PostMapping
    public ResponseEntity<PhieuNhapKhoResponse> createImportNote(@Valid @RequestBody PhieuNhapKhoRequest request) {
        PhieuNhapKhoResponse response = phieuNhapKhoService.createImportNote(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PhieuNhapKhoResponse> updateImportNoteStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) Long staffUserId) {
        
        PhieuNhapKhoResponse response = phieuNhapKhoService.updateImportNoteStatus(id, status, staffUserId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteImportNote(@PathVariable Long id) {
        phieuNhapKhoService.deleteImportNote(id);
        return ResponseEntity.noContent().build();
    }
}
