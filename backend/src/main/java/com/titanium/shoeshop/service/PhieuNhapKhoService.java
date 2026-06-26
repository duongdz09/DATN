package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public interface PhieuNhapKhoService {
    public Page<PhieuNhapKhoResponse> getImportNotes(String keyword, Integer status, Pageable pageable);

    public PhieuNhapKhoResponse getImportNoteById(Long id);

    public PhieuNhapKhoResponse createImportNote(PhieuNhapKhoRequest request);

    public PhieuNhapKhoResponse updateImportNoteStatus(Long id, Integer newStatus, Long staffUserId);

    public void deleteImportNote(Long id);

}
