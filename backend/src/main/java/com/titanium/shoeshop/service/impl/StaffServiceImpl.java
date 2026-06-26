package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.StaffService;

import com.titanium.shoeshop.dto.StaffRequest;
import com.titanium.shoeshop.dto.StaffResponse;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.VaiTro;
import com.titanium.shoeshop.exception.BadRequestException;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.VaiTroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;

    private static final String ROLE_STAFF = "STAFF";

    @Transactional(readOnly = true)
    public Page<StaffResponse> getStaffs(String keyword, Boolean active, Pageable pageable) {
        Page<NguoiDung> users = nguoiDungRepository.searchUsersByRole(ROLE_STAFF, keyword, active, null, pageable);
        return users.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Long id) {
        NguoiDung user = getStaffEntity(id);
        return mapToResponse(user);
    }

    @Transactional
    public StaffResponse createStaff(StaffRequest request) {
        // Validate uniqueness
        if (nguoiDungRepository.findByTenDangNhap(request.getTenDangNhap()).isPresent()) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại trong hệ thống");
        }
        if (nguoiDungRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email đã được đăng ký bởi tài khoản khác");
        }

        VaiTro role = vaiTroRepository.findByTenVaiTro(ROLE_STAFF)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò nhân viên 'STAFF' trong hệ thống"));

        NguoiDung user = NguoiDung.builder()
                .tenDangNhap(request.getTenDangNhap())
                .matKhau(request.getMatKhau() != null ? request.getMatKhau() : "123456") // Mật khẩu mặc định
                .email(request.getEmail())
                .hoTen(request.getHoTen())
                .soDienThoai(request.getSoDienThoai())
                .anhDaiDien(request.getAnhDaiDien())
                .vaiTro(role)
                .trangThaiHoatDong(request.getTrangThaiHoatDong() != null ? request.getTrangThaiHoatDong() : true)
                .build();

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public StaffResponse updateStaff(Long id, StaffRequest request) {
        NguoiDung user = getStaffEntity(id);

        // Validate uniqueness excluding current user
        nguoiDungRepository.findByTenDangNhap(request.getTenDangNhap())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Tên đăng nhập đã tồn tại trong hệ thống");
                    }
                });

        nguoiDungRepository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Email đã được đăng ký bởi tài khoản khác");
                    }
                });

        user.setTenDangNhap(request.getTenDangNhap());
        if (request.getMatKhau() != null && !request.getMatKhau().trim().isEmpty()) {
            user.setMatKhau(request.getMatKhau());
        }
        user.setEmail(request.getEmail());
        user.setHoTen(request.getHoTen());
        user.setSoDienThoai(request.getSoDienThoai());
        user.setAnhDaiDien(request.getAnhDaiDien());
        
        if (request.getTrangThaiHoatDong() != null) {
            user.setTrangThaiHoatDong(request.getTrangThaiHoatDong());
        }

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteStaff(Long id) {
        NguoiDung user = getStaffEntity(id);
        nguoiDungRepository.delete(user);
    }

    private NguoiDung getStaffEntity(Long id) {
        NguoiDung user = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));
        if (!ROLE_STAFF.equals(user.getVaiTro().getTenVaiTro())) {
            throw new BadRequestException("Người dùng có ID: " + id + " không phải là nhân viên");
        }
        return user;
    }

    private StaffResponse mapToResponse(NguoiDung u) {
        return StaffResponse.builder()
                .id(u.getId())
                .tenDangNhap(u.getTenDangNhap())
                .email(u.getEmail())
                .hoTen(u.getHoTen())
                .soDienThoai(u.getSoDienThoai())
                .anhDaiDien(u.getAnhDaiDien())
                .trangThaiHoatDong(u.getTrangThaiHoatDong())
                .ngayTao(u.getNgayTao())
                .build();
    }
}
