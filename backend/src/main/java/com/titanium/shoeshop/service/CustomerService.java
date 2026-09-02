package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.CustomerRequest;
import com.titanium.shoeshop.dto.CustomerResponse;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.VaiTro;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.VaiTroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface CustomerService {
    public Page<CustomerResponse> getCustomers(String keyword, Boolean active, String hangThanhVien, Pageable pageable);

    public CustomerResponse getCustomerById(Long id);

    public CustomerResponse createCustomer(CustomerRequest request);

    public CustomerResponse updateCustomer(Long id, CustomerRequest request);

    public void deleteCustomer(Long id);

    public java.util.List<com.titanium.shoeshop.dto.VoucherResponse> getExclusiveVouchersForCustomer(Long id);

    public void evaluateAllCustomersLoyalty();
}
