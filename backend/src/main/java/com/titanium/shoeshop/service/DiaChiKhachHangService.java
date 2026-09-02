package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.DiaChiKhachHangDTO;
import java.util.List;

public interface DiaChiKhachHangService {
    
    List<DiaChiKhachHangDTO> getAddressesByCustomerId(Long customerId);

    DiaChiKhachHangDTO getAddressById(Long customerId, Long addressId);

    DiaChiKhachHangDTO createAddress(Long customerId, DiaChiKhachHangDTO request);

    DiaChiKhachHangDTO updateAddress(Long customerId, Long addressId, DiaChiKhachHangDTO request);

    void setDefaultAddress(Long customerId, Long addressId);

    void deleteAddress(Long customerId, Long addressId);
}
