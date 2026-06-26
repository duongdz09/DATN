package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.CustomerService;

import com.titanium.shoeshop.dto.CustomerRequest;
import com.titanium.shoeshop.dto.CustomerResponse;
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
public class CustomerServiceImpl implements CustomerService {

    private final NguoiDungRepository nguoiDungRepository;
    private final VaiTroRepository vaiTroRepository;

    private static final String ROLE_CUSTOMER = "CUSTOMER";

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomers(String keyword, Boolean active, String hangThanhVien, Pageable pageable) {
        Page<NguoiDung> users = nguoiDungRepository.searchUsersByRole(ROLE_CUSTOMER, keyword, active, hangThanhVien, pageable);
        return users.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        NguoiDung user = getCustomerEntity(id);
        return mapToResponse(user);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        // Validate uniqueness
        if (nguoiDungRepository.findByTenDangNhap(request.getTenDangNhap()).isPresent()) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại trong hệ thống");
        }
        if (nguoiDungRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email đã được đăng ký bởi tài khoản khác");
        }

        VaiTro role = vaiTroRepository.findByTenVaiTro(ROLE_CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò khách hàng 'CUSTOMER' trong hệ thống"));

        int points = request.getDiemTichLuy() != null ? request.getDiemTichLuy() : 0;
        String rank = calculateMembershipRank(points);

        NguoiDung user = NguoiDung.builder()
                .tenDangNhap(request.getTenDangNhap())
                .matKhau(request.getMatKhau() != null ? request.getMatKhau() : "123456") // Mật khẩu mặc định
                .email(request.getEmail())
                .hoTen(request.getHoTen())
                .soDienThoai(request.getSoDienThoai())
                .anhDaiDien(request.getAnhDaiDien())
                .vaiTro(role)
                .diemTichLuy(points)
                .hangThanhVien(rank)
                .trangThaiHoatDong(request.getTrangThaiHoatDong() != null ? request.getTrangThaiHoatDong() : true)
                .build();

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        NguoiDung user = getCustomerEntity(id);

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
        
        int points = request.getDiemTichLuy() != null ? request.getDiemTichLuy() : 0;
        user.setDiemTichLuy(points);
        user.setHangThanhVien(calculateMembershipRank(points));
        
        if (request.getTrangThaiHoatDong() != null) {
            user.setTrangThaiHoatDong(request.getTrangThaiHoatDong());
        }

        NguoiDung saved = nguoiDungRepository.save(user);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        NguoiDung user = getCustomerEntity(id);
        nguoiDungRepository.delete(user);
    }

    private NguoiDung getCustomerEntity(Long id) {
        NguoiDung user = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng với ID: " + id));
        if (!ROLE_CUSTOMER.equals(user.getVaiTro().getTenVaiTro())) {
            throw new BadRequestException("Người dùng có ID: " + id + " không phải là khách hàng");
        }
        return user;
    }

    private String calculateMembershipRank(int points) {
        if (points < 100) {
            return "BRONZE";
        } else if (points < 300) {
            return "SILVER";
        } else if (points < 800) {
            return "GOLD";
        } else {
            return "DIAMOND";
        }
    }

    private CustomerResponse mapToResponse(NguoiDung u) {
        return CustomerResponse.builder()
                .id(u.getId())
                .tenDangNhap(u.getTenDangNhap())
                .email(u.getEmail())
                .hoTen(u.getHoTen())
                .soDienThoai(u.getSoDienThoai())
                .anhDaiDien(u.getAnhDaiDien())
                .diemTichLuy(u.getDiemTichLuy())
                .hangThanhVien(u.getHangThanhVien())
                .trangThaiHoatDong(u.getTrangThaiHoatDong())
                .ngayTao(u.getNgayTao())
                .build();
    }
}
