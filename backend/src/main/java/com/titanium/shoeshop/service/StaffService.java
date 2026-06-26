package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.StaffRequest;
import com.titanium.shoeshop.dto.StaffResponse;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.VaiTro;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.VaiTroRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface StaffService {
    public Page<StaffResponse> getStaffs(String keyword, Boolean active, Pageable pageable);

    public StaffResponse getStaffById(Long id);

    public StaffResponse createStaff(StaffRequest request);

    public StaffResponse updateStaff(Long id, StaffRequest request);

    public void deleteStaff(Long id);

}
