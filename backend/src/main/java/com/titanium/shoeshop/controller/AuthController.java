package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final NguoiDungRepository nguoiDungRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tên đăng nhập không được để trống!"));
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu không được để trống!"));
        }

        String username = request.getUsername().trim();
        String password = request.getPassword();

        // Tìm người dùng theo tên đăng nhập hoặc email hoặc số điện thoại
        Optional<NguoiDung> nguoiDungOpt = nguoiDungRepository.findByTenDangNhap(username);
        if (!nguoiDungOpt.isPresent()) {
            nguoiDungOpt = nguoiDungRepository.findByEmail(username);
        }
        if (!nguoiDungOpt.isPresent()) {
            // Tìm theo số điện thoại
            nguoiDungOpt = nguoiDungRepository.findAll().stream()
                    .filter(u -> username.equals(u.getSoDienThoai()))
                    .findFirst();
        }

        if (!nguoiDungOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Tài khoản không tồn tại!"));
        }

        NguoiDung user = nguoiDungOpt.get();

        if (user.getTrangThaiHoatDong() != null && !user.getTrangThaiHoatDong()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Tài khoản của bạn đã bị khóa!"));
        }

        if (!user.getMatKhau().equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Mật khẩu không chính xác!"));
        }

        // Tạo response khớp với mong muốn của frontend
        Map<String, Object> response = new HashMap<>();
        response.put("token", "mock-jwt-token-for-user-id-" + user.getId());
        
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("tenDangNhap", user.getTenDangNhap());
        userMap.put("hoTen", user.getHoTen());
        userMap.put("soDienThoai", user.getSoDienThoai());
        userMap.put("email", user.getEmail());
        userMap.put("vaiTro", user.getVaiTro() != null ? user.getVaiTro().getTenVaiTro() : "CUSTOMER");
        userMap.put("hangThanhVien", user.getHangThanhVien());
        userMap.put("diemTichLuy", user.getDiemTichLuy());
        
        response.put("user", userMap);

        return ResponseEntity.ok(response);
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
