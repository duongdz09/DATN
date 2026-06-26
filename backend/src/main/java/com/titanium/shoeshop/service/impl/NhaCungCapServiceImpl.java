package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.NhaCungCapService;

import com.titanium.shoeshop.dto.NhaCungCapRequest;
import com.titanium.shoeshop.dto.NhaCungCapResponse;
import com.titanium.shoeshop.entity.NhaCungCap;
import com.titanium.shoeshop.repository.NhaCungCapRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NhaCungCapServiceImpl implements NhaCungCapService {

    private final NhaCungCapRepository nhaCungCapRepository;

    @Transactional(readOnly = true)
    public Page<NhaCungCapResponse> getSuppliers(String keyword, Integer status, Pageable pageable) {
        Page<NhaCungCap> suppliers = nhaCungCapRepository.searchSuppliers(keyword, status, pageable);
        return suppliers.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public NhaCungCapResponse getSupplierById(Long id) {
        NhaCungCap ncc = nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));
        return mapToResponse(ncc);
    }

    public NhaCungCapResponse createSupplier(NhaCungCapRequest request) {
        if (nhaCungCapRepository.findByMaNhaCungCap(request.getMaNhaCungCap().trim().toUpperCase()).isPresent()) {
            throw new RuntimeException("Mã nhà cung cấp đã tồn tại: " + request.getMaNhaCungCap());
        }

        NhaCungCap ncc = NhaCungCap.builder()
                .maNhaCungCap(request.getMaNhaCungCap().trim().toUpperCase())
                .tenNhaCungCap(request.getTenNhaCungCap())
                .soDienThoai(request.getSoDienThoai())
                .email(request.getEmail())
                .diaChi(request.getDiaChi())
                .trangThai(request.getTrangThai() != null ? request.getTrangThai() : 1)
                .build();

        NhaCungCap saved = nhaCungCapRepository.save(ncc);
        return mapToResponse(saved);
    }

    public NhaCungCapResponse updateSupplier(Long id, NhaCungCapRequest request) {
        NhaCungCap ncc = nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));

        String code = request.getMaNhaCungCap().trim().toUpperCase();
        nhaCungCapRepository.findByMaNhaCungCap(code).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new RuntimeException("Mã nhà cung cấp đã tồn tại ở đối tác khác: " + code);
            }
        });

        ncc.setMaNhaCungCap(code);
        ncc.setTenNhaCungCap(request.getTenNhaCungCap());
        ncc.setSoDienThoai(request.getSoDienThoai());
        ncc.setEmail(request.getEmail());
        ncc.setDiaChi(request.getDiaChi());
        ncc.setTrangThai(request.getTrangThai());

        NhaCungCap saved = nhaCungCapRepository.save(ncc);
        return mapToResponse(saved);
    }

    public void deleteSupplier(Long id) {
        NhaCungCap ncc = nhaCungCapRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));
        // Soft delete bằng cách set status = 0
        ncc.setTrangThai(0);
        nhaCungCapRepository.save(ncc);
    }

    private NhaCungCapResponse mapToResponse(NhaCungCap ncc) {
        return NhaCungCapResponse.builder()
                .id(ncc.getId())
                .maNhaCungCap(ncc.getMaNhaCungCap())
                .tenNhaCungCap(ncc.getTenNhaCungCap())
                .soDienThoai(ncc.getSoDienThoai())
                .email(ncc.getEmail())
                .diaChi(ncc.getDiaChi())
                .trangThai(ncc.getTrangThai())
                .build();
    }
}
