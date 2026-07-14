package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface DoiTraHangService {
    public Page<DoiTraHangResponse> getDoiTraRequests(String keyword, Integer status, Integer requestType, Pageable pageable);

    public DoiTraHangResponse getDoiTraById(Long id);

    public DoiTraHangResponse createDoiTraRequest(DoiTraHangRequest request);

    public DoiTraHangResponse updateDoiTraStatus(Long id, Integer newStatus, String note, Long staffUserId);

    public void deleteDoiTra(Long id);

}
