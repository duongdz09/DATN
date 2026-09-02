package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.DiaChiKhachHangDTO;
import com.titanium.shoeshop.service.DiaChiKhachHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class DiaChiKhachHangController {

    private final DiaChiKhachHangService diaChiKhachHangService;

    // Get all addresses of a customer
    @GetMapping({"/api/customers/{customerId}/addresses", "/api/admin/customers/{customerId}/addresses"})
    public ResponseEntity<List<DiaChiKhachHangDTO>> getAddresses(@PathVariable Long customerId) {
        List<DiaChiKhachHangDTO> list = diaChiKhachHangService.getAddressesByCustomerId(customerId);
        return ResponseEntity.ok(list);
    }

    // Get a specific address
    @GetMapping({"/api/customers/{customerId}/addresses/{addressId}", "/api/admin/customers/{customerId}/addresses/{addressId}"})
    public ResponseEntity<DiaChiKhachHangDTO> getAddressById(@PathVariable Long customerId, @PathVariable Long addressId) {
        DiaChiKhachHangDTO dto = diaChiKhachHangService.getAddressById(customerId, addressId);
        return ResponseEntity.ok(dto);
    }

    // Create a new address for a customer
    @PostMapping({"/api/customers/{customerId}/addresses", "/api/admin/customers/{customerId}/addresses"})
    public ResponseEntity<DiaChiKhachHangDTO> createAddress(
            @PathVariable Long customerId,
            @RequestBody DiaChiKhachHangDTO request) {
        DiaChiKhachHangDTO created = diaChiKhachHangService.createAddress(customerId, request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Update an address
    @PutMapping({"/api/customers/{customerId}/addresses/{addressId}", "/api/admin/customers/{customerId}/addresses/{addressId}"})
    public ResponseEntity<DiaChiKhachHangDTO> updateAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId,
            @RequestBody DiaChiKhachHangDTO request) {
        DiaChiKhachHangDTO updated = diaChiKhachHangService.updateAddress(customerId, addressId, request);
        return ResponseEntity.ok(updated);
    }

    // Set default address
    @PutMapping({"/api/customers/{customerId}/addresses/{addressId}/default", "/api/admin/customers/{customerId}/addresses/{addressId}/default", "/api/customers/{customerId}/addresses/{addressId}/set-default", "/api/admin/customers/{customerId}/addresses/{addressId}/set-default"})
    public ResponseEntity<Void> setDefaultAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId) {
        diaChiKhachHangService.setDefaultAddress(customerId, addressId);
        return ResponseEntity.ok().build();
    }

    // Delete an address
    @DeleteMapping({"/api/customers/{customerId}/addresses/{addressId}", "/api/admin/customers/{customerId}/addresses/{addressId}"})
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long customerId,
            @PathVariable Long addressId) {
        diaChiKhachHangService.deleteAddress(customerId, addressId);
        return ResponseEntity.noContent().build();
    }
}
