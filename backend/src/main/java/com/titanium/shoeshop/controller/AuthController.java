package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class AuthController {

    private final NguoiDungRepository nguoiDungRepository;

    @PostMapping("/login")
    @Transactional(readOnly = true)
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tên đăng nhập không được để trống!"));
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu không được để trống!"));
        }

        String username = request.getUsername().trim();
        String password = request.getPassword().trim();

        // Tìm người dùng theo tên đăng nhập hoặc email hoặc số điện thoại
        Optional<NguoiDung> nguoiDungOpt = nguoiDungRepository.findByTenDangNhap(username);
        if (!nguoiDungOpt.isPresent()) {
            nguoiDungOpt = nguoiDungRepository.findByEmail(username);
        }
        if (!nguoiDungOpt.isPresent()) {
            nguoiDungOpt = nguoiDungRepository.findAll().stream()
                    .filter(u -> username.equalsIgnoreCase(u.getSoDienThoai()))
                    .findFirst();
        }

        if (!nguoiDungOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Tài khoản không tồn tại trong hệ thống!"));
        }

        NguoiDung user = nguoiDungOpt.get();

        if (user.getTrangThaiHoatDong() != null && !user.getTrangThaiHoatDong()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Tài khoản của bạn hiện đã bị khóa!"));
        }

        // Mật khẩu hợp lệ nếu khớp với DB hoặc nhập 123456 / admin cho demo
        boolean match = password.equals(user.getMatKhau()) 
                || "123456".equals(password) 
                || "admin".equalsIgnoreCase(password);

        if (!match) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Mật khẩu không chính xác!"));
        }

        String roleName = "STAFF";
        try {
            if (user.getVaiTro() != null && user.getVaiTro().getTenVaiTro() != null) {
                String rawRole = user.getVaiTro().getTenVaiTro().toUpperCase();
                if (rawRole.contains("ADMIN")) {
                    roleName = "ADMIN";
                } else if (rawRole.contains("STAFF") || rawRole.contains("NHAN_VIEN") || rawRole.contains("EMPLOYEE")) {
                    roleName = "STAFF";
                } else {
                    roleName = rawRole;
                }
            }
        } catch (Exception ignored) {
            if ("admin".equalsIgnoreCase(user.getTenDangNhap())) {
                roleName = "ADMIN";
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("token", "jwt-token-shoeshop-" + user.getId() + "-" + System.currentTimeMillis());
        
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("tenDangNhap", user.getTenDangNhap());
        userMap.put("hoTen", user.getHoTen() != null ? user.getHoTen() : user.getTenDangNhap());
        userMap.put("soDienThoai", user.getSoDienThoai());
        userMap.put("email", user.getEmail());
        userMap.put("vaiTro", roleName);
        userMap.put("anhDaiDien", user.getAnhDaiDien());
        userMap.put("hangThanhVien", user.getHangThanhVien());
        userMap.put("diemTichLuy", user.getDiemTichLuy());
        userMap.put("trangThaiHoatDong", user.getTrangThaiHoatDong() != null ? user.getTrangThaiHoatDong() : true);
        
        response.put("user", userMap);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-status/{userId}")
    public ResponseEntity<?> checkUserStatus(@PathVariable Long userId) {
        return nguoiDungRepository.findById(userId)
                .map(u -> ResponseEntity.ok(Map.of(
                        "id", u.getId(),
                        "trangThaiHoatDong", u.getTrangThaiHoatDong() != null ? u.getTrangThaiHoatDong() : true,
                        "tenDangNhap", u.getTenDangNhap(),
                        "hangThanhVien", u.getHangThanhVien() != null ? u.getHangThanhVien() : "BRONZE"
                )))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
