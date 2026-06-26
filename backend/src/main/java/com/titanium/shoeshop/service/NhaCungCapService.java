package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.NhaCungCapRequest;
import com.titanium.shoeshop.dto.NhaCungCapResponse;
import com.titanium.shoeshop.entity.NhaCungCap;
import com.titanium.shoeshop.repository.NhaCungCapRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface NhaCungCapService {
    public Page<NhaCungCapResponse> getSuppliers(String keyword, Integer status, Pageable pageable);

    public NhaCungCapResponse getSupplierById(Long id);

    public NhaCungCapResponse createSupplier(NhaCungCapRequest request);

    public NhaCungCapResponse updateSupplier(Long id, NhaCungCapRequest request);

    public void deleteSupplier(Long id);

}
