package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.DoiTraHangRequest;
import com.titanium.shoeshop.dto.DoiTraHangResponse;
import com.titanium.shoeshop.service.DoiTraHangService;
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
@RequestMapping("/api/admin/returns")
public class DoiTraHangController {

    private final DoiTraHangService doiTraHangService;

    @GetMapping
    public ResponseEntity<Page<DoiTraHangResponse>> getReturns(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer requestType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<DoiTraHangResponse> returns = doiTraHangService.getDoiTraRequests(keyword, status, requestType, pageable);
        return ResponseEntity.ok(returns);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoiTraHangResponse> getReturnById(@PathVariable Long id) {
        return ResponseEntity.ok(doiTraHangService.getDoiTraById(id));
    }

    @PostMapping
    public ResponseEntity<DoiTraHangResponse> createReturnRequest(@Valid @RequestBody DoiTraHangRequest request) {
        DoiTraHangResponse response = doiTraHangService.createDoiTraRequest(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<DoiTraHangResponse> updateReturnStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @RequestParam(required = false) String note,
            @RequestParam(required = false) Long staffUserId) {
        
        DoiTraHangResponse response = doiTraHangService.updateDoiTraStatus(id, status, note, staffUserId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReturnRequest(@PathVariable Long id) {
        doiTraHangService.deleteDoiTra(id);
        return ResponseEntity.noContent().build();
    }
}
