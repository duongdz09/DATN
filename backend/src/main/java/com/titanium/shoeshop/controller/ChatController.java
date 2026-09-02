package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.KenhChat;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.service.ChatService;
import com.titanium.shoeshop.repository.SanPhamRepository;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import com.titanium.shoeshop.repository.HinhAnhSanPhamRepository;
import com.titanium.shoeshop.service.GeminiService;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final GeminiService geminiService;

    // --- CUSTOMER ENDPOINTS ---

    @GetMapping("/my-channel")
    public ResponseEntity<ChannelInfoResponse> getOrCreateMyChannel(@RequestParam Long userId) {
        KenhChat channel = chatService.getOrCreateActiveChannel(userId);
        List<TinNhanChat> messages = chatService.getChannelMessages(channel.getId());
        List<MessageResponse> messageResponses = messages.stream()
                .map(this::mapMessageToResponse)
                .collect(Collectors.toList());

        String tenNhanVien = null;
        Long idNhanVien = null;
        try {
            if (channel.getNhanVien() != null) {
                idNhanVien = channel.getNhanVien().getId();
                tenNhanVien = channel.getNhanVien().getHoTen() != null ? channel.getNhanVien().getHoTen() : channel.getNhanVien().getTenDangNhap();
            }
        } catch (Exception ignored) {}

        ChannelInfoResponse response = ChannelInfoResponse.builder()
                .channelId(channel.getId())
                .trangThai(channel.getTrangThai())
                .idNhanVien(idNhanVien)
                .tenNhanVien(tenNhanVien)
                .tinNhanList(messageResponses)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send")
    public ResponseEntity<List<MessageResponse>> customerSendMessage(@RequestBody SendMessageRequest request) {
        List<TinNhanChat> messages = chatService.sendMessage(request.getChannelId(), request.getNguoiGuiId(), request.getNoiDung());
        List<MessageResponse> response = messages.stream()
                .map(this::mapMessageToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/stylist-evaluate")
    public ResponseEntity<String> evaluateStyle(@RequestBody StylistRequest request) {
        String evaluation = geminiService.evaluateFashionStyle(
                request.getShoeName(),
                request.getColor(),
                request.getGender(),
                request.getOutfitType()
        );
        return ResponseEntity.ok(evaluation);
    }

    // --- ADMIN/STAFF ENDPOINTS ---

    @GetMapping("/admin/channels")
    public ResponseEntity<List<ChannelResponse>> getOpenChannels() {
        List<KenhChat> channels = chatService.getAllOpenChannels();
        List<ChannelResponse> response = channels.stream()
                .map(this::mapChannelToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/all-channels")
    public ResponseEntity<List<ChannelResponse>> getAllChannels() {
        List<KenhChat> channels = chatService.getAllChannels();
        List<ChannelResponse> response = channels.stream()
                .map(this::mapChannelToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/channels/{channelId}/messages")
    public ResponseEntity<List<MessageResponse>> getChannelMessagesForAdmin(@PathVariable Long channelId) {
        List<TinNhanChat> messages = chatService.getChannelMessages(channelId);
        List<MessageResponse> response = messages.stream()
                .map(this::mapMessageToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/take-over")
    public ResponseEntity<ChannelResponse> takeOverChannel(@RequestBody TakeOverRequest request) {
        KenhChat channel = chatService.takeOverChannel(request.getChannelId(), request.getNhanVienId());
        return ResponseEntity.ok(mapChannelToResponse(channel));
    }

    @PostMapping("/admin/release")
    public ResponseEntity<ChannelResponse> releaseChannel(@RequestBody ReleaseRequest request) {
        KenhChat channel = chatService.releaseChannel(request.getChannelId());
        return ResponseEntity.ok(mapChannelToResponse(channel));
    }

    @PostMapping("/admin/close")
    public ResponseEntity<ChannelResponse> closeChannel(@RequestBody ReleaseRequest request) {
        KenhChat channel = chatService.closeChannel(request.getChannelId());
        return ResponseEntity.ok(mapChannelToResponse(channel));
    }

    @PostMapping("/admin/send")
    public ResponseEntity<List<MessageResponse>> adminSendMessage(@RequestBody SendAdminMessageRequest request) {
        List<TinNhanChat> messages = chatService.sendAdminMessage(request.getChannelId(), request.getNhanVienId(), request.getNoiDung());
        List<MessageResponse> response = messages.stream()
                .map(this::mapMessageToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // --- DTO CLASS DEFINITIONS ---

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MessageResponse {
        private Long id;
        private String loaiNguoiGui; // KHACH_HANG, NHAN_VIEN, AI
        private String tenNguoiGui;
        private String noiDungTinNhan;
        private LocalDateTime ngayGui;
        private List<String> goiYCauHoi;
        private List<SanPhamGoiYDto> goiYSanPham;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SanPhamGoiYDto {
        private Long id;
        private String tenSanPham;
        private Double giaMin;
        private String duongDanAnh;
        private String duongDanTinh;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChannelInfoResponse {
        private Long channelId;
        private String trangThai;
        private Long idNhanVien;
        private String tenNhanVien;
        private List<MessageResponse> tinNhanList;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ChannelResponse {
        private Long id;
        private Long idKhachHang;
        private String tenKhachHang;
        private String soDienThoai;
        private Long idNhanVien;
        private String tenNhanVien;
        private String trangThai;
        private Boolean canHoTro;
        private LocalDateTime ngayTao;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendMessageRequest {
        private Long channelId;
        private Long nguoiGuiId;
        private String noiDung;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendAdminMessageRequest {
        private Long channelId;
        private Long nhanVienId;
        private String noiDung;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TakeOverRequest {
        private Long channelId;
        private Long nhanVienId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReleaseRequest {
        private Long channelId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StylistRequest {
        private String shoeName;
        private String color;
        private String gender;
        private String outfitType;
    }

    // --- MAPPER HELPERS ---

    private MessageResponse mapMessageToResponse(TinNhanChat msg) {
        String tenNguoiGui = "AI Consultant";
        try {
            if ("KHACH_HANG".equals(msg.getLoaiNguoiGui()) && msg.getNguoiGui() != null) {
                tenNguoiGui = msg.getNguoiGui().getHoTen() != null ? msg.getNguoiGui().getHoTen() : msg.getNguoiGui().getTenDangNhap();
            } else if ("NHAN_VIEN".equals(msg.getLoaiNguoiGui()) && msg.getNguoiGui() != null) {
                tenNguoiGui = msg.getNguoiGui().getHoTen() != null ? msg.getNguoiGui().getHoTen() : msg.getNguoiGui().getTenDangNhap();
            }
        } catch (Exception ignored) {
            tenNguoiGui = "KHACH_HANG".equals(msg.getLoaiNguoiGui()) ? "Khách Hàng" : ("NHAN_VIEN".equals(msg.getLoaiNguoiGui()) ? "Nhân Viên" : "AI Consultant");
        }

        String rawContent = msg.getNoiDungTinNhan();
        String displayContent = rawContent;
        List<String> suggestions = new ArrayList<>();
        List<SanPhamGoiYDto> recommendedProducts = new ArrayList<>();

        if ("AI".equals(msg.getLoaiNguoiGui()) && rawContent != null) {
            // 1. Parse suggestions: [SUGGESTIONS:q1|q2|q3]
            java.util.regex.Pattern sugPattern = java.util.regex.Pattern.compile("\\[SUGGESTIONS:([^\\]]+)\\]");
            java.util.regex.Matcher sugMatcher = sugPattern.matcher(displayContent);
            while (sugMatcher.find()) {
                String subStr = sugMatcher.group(1);
                String[] parts = subStr.split("\\|");
                for (String part : parts) {
                    if (!part.trim().isEmpty()) {
                        suggestions.add(part.trim());
                    }
                }
            }
            displayContent = sugMatcher.replaceAll("");

            // 2. Parse recommendations: [RECOMMEND:id1,id2]
            java.util.regex.Pattern recPattern = java.util.regex.Pattern.compile("\\[RECOMMEND:([^\\]]+)\\]");
            java.util.regex.Matcher recMatcher = recPattern.matcher(displayContent);
            while (recMatcher.find()) {
                String subStr = recMatcher.group(1);
                String[] ids = subStr.split(",");
                for (String idStr : ids) {
                    try {
                        Long prodId = Long.parseLong(idStr.trim());
                        sanPhamRepository.findById(prodId).ifPresent(sp -> {
                            // Find min price of variants
                            double minPrice = 0.0;
                            List<com.titanium.shoeshop.entity.SanPhamChiTiet> variants = 
                                    sanPhamChiTietRepository.findBySanPhamId(sp.getId());
                            if (!variants.isEmpty()) {
                                minPrice = variants.stream()
                                        .mapToDouble(v -> v.getGiaBan().doubleValue())
                                        .min()
                                        .orElse(0.0);
                            }

                            // Find main image or first image
                            String imagePath = "/gofit_default_shoe.png";
                            List<com.titanium.shoeshop.entity.HinhAnhSanPham> images = 
                                    hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
                            if (!images.isEmpty()) {
                                com.titanium.shoeshop.entity.HinhAnhSanPham mainImg = images.stream()
                                        .filter(img -> img.getLaAnhChinh() != null && img.getLaAnhChinh())
                                        .findFirst()
                                        .orElse(images.get(0));
                                imagePath = mainImg.getDuongDanAnh();
                            }

                            // Check if already in recommendedProducts to avoid duplicates
                            boolean exists = recommendedProducts.stream().anyMatch(p -> p.getId().equals(sp.getId()));
                            if (!exists) {
                                recommendedProducts.add(SanPhamGoiYDto.builder()
                                        .id(sp.getId())
                                        .tenSanPham(sp.getTenSanPham())
                                        .giaMin(minPrice)
                                        .duongDanAnh(imagePath)
                                        .duongDanTinh(sp.getDuongDanTinh())
                                        .build());
                            }
                        });
                    } catch (NumberFormatException e) {
                        // ignore malformed ID
                    }
                }
            }
            displayContent = recMatcher.replaceAll("");
            displayContent = displayContent.trim();
        }

        return MessageResponse.builder()
                .id(msg.getId())
                .loaiNguoiGui(msg.getLoaiNguoiGui())
                .tenNguoiGui(tenNguoiGui)
                .noiDungTinNhan(displayContent)
                .ngayGui(msg.getNgayGui())
                .goiYCauHoi(suggestions)
                .goiYSanPham(recommendedProducts)
                .build();
    }

    private ChannelResponse mapChannelToResponse(KenhChat k) {
        String phone = "";
        String tenKhachHang = "Khách Hàng";
        Long idKhachHang = null;
        try {
            if (k.getNguoiDung() != null) {
                idKhachHang = k.getNguoiDung().getId();
                tenKhachHang = k.getNguoiDung().getHoTen() != null ? k.getNguoiDung().getHoTen() : k.getNguoiDung().getTenDangNhap();
                phone = k.getNguoiDung().getSoDienThoai() != null ? k.getNguoiDung().getSoDienThoai() : "";
            }
        } catch (Exception ignored) {}

        String tenNhanVien = null;
        Long idNhanVien = null;
        try {
            if (k.getNhanVien() != null) {
                idNhanVien = k.getNhanVien().getId();
                tenNhanVien = k.getNhanVien().getHoTen() != null ? k.getNhanVien().getHoTen() : k.getNhanVien().getTenDangNhap();
            }
        } catch (Exception ignored) {}

        boolean needSupport = "WAITING_STAFF".equalsIgnoreCase(k.getTrangThai()) || 
                (k.getNhanVien() == null && "OPEN".equalsIgnoreCase(k.getTrangThai()));

        return ChannelResponse.builder()
                .id(k.getId())
                .idKhachHang(idKhachHang)
                .tenKhachHang(tenKhachHang)
                .soDienThoai(phone)
                .idNhanVien(idNhanVien)
                .tenNhanVien(tenNhanVien)
                .trangThai(k.getTrangThai())
                .canHoTro(needSupport)
                .ngayTao(k.getNgayTao())
                .build();
    }
}
