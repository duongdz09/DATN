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
        Page<NguoiDung> users = nguoiDungRepository.searchStaffs(null, keyword, active, pageable);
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

        String targetRole = (request.getVaiTro() != null && request.getVaiTro().toUpperCase().contains("ADMIN")) ? "ADMIN" : "STAFF";
        VaiTro role = vaiTroRepository.findByTenVaiTro(targetRole)
                .orElseGet(() -> vaiTroRepository.findByTenVaiTro("ROLE_" + targetRole)
                        .orElseGet(() -> vaiTroRepository.findAll().stream()
                                .filter(v -> v.getTenVaiTro().toUpperCase().contains(targetRole))
                                .findFirst()
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò '" + targetRole + "' trong hệ thống"))));

        NguoiDung user = NguoiDung.builder()
                .tenDangNhap(request.getTenDangNhap())
                .matKhau((request.getMatKhau() != null && !request.getMatKhau().trim().isEmpty()) ? request.getMatKhau() : "123456") // Mật khẩu mặc định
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
        
        if (request.getVaiTro() != null && !request.getVaiTro().trim().isEmpty()) {
            String targetRole = request.getVaiTro().toUpperCase().contains("ADMIN") ? "ADMIN" : "STAFF";
            VaiTro role = vaiTroRepository.findByTenVaiTro(targetRole)
                    .orElseGet(() -> vaiTroRepository.findByTenVaiTro("ROLE_" + targetRole)
                            .orElseGet(() -> vaiTroRepository.findAll().stream()
                                    .filter(v -> v.getTenVaiTro().toUpperCase().contains(targetRole))
                                    .findFirst()
                                    .orElse(user.getVaiTro())));
            user.setVaiTro(role);
        }

        if (request.getTrangThaiHoatDong() != null) {
            user.setTrangThaiHoatDong(request.getTrangThaiHoatDong());
        }

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteStaff(Long id) {
        NguoiDung user = getStaffEntity(id);
        try {
            nguoiDungRepository.delete(user);
        } catch (Exception ex) {
            // Soft delete if referenced by foreign keys
            user.setTrangThaiHoatDong(false);
            nguoiDungRepository.save(user);
        }
    }

    private NguoiDung getStaffEntity(Long id) {
        NguoiDung user = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));
        String role = user.getVaiTro() != null ? user.getVaiTro().getTenVaiTro().toUpperCase() : "";
        if (!role.contains("STAFF") && !role.contains("ADMIN") && !role.contains("NHAN_VIEN")) {
            throw new BadRequestException("Người dùng có ID: " + id + " không phải là nhân viên hoặc quản trị viên");
        }
        return user;
    }

    private StaffResponse mapToResponse(NguoiDung u) {
        String code = "NV" + String.format("%05d", u.getId());
        if (u.getId() != null && u.getId() < 100) {
            code = "NV" + String.format("%03d", u.getId());
        }
        String roleName = (u.getVaiTro() != null && "ADMIN".equalsIgnoreCase(u.getVaiTro().getTenVaiTro())) ? "Admin" : "Nhân viên";

        return StaffResponse.builder()
                .id(u.getId())
                .maNV(code)
                .tenDangNhap(u.getTenDangNhap())
                .email(u.getEmail())
                .hoTen(u.getHoTen())
                .soDienThoai(u.getSoDienThoai())
                .anhDaiDien(u.getAnhDaiDien())
                .gioiTinh("Nam")
                .diaChi("TĐP Vĩnh Thịnh 1, Tích Sơn, Vĩnh Yên, Vĩnh Phúc")
                .vaiTro(roleName)
                .trangThaiHoatDong(u.getTrangThaiHoatDong())
                .ngayTao(u.getNgayTao())
                .build();
    }
}
