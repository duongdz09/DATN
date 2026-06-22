package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.entity.KenhChat;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.service.ChatService;
import lombok.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ChatController {

    private final ChatService chatService;

    // --- CUSTOMER ENDPOINTS ---

    @GetMapping("/my-channel")
    public ResponseEntity<ChannelInfoResponse> getOrCreateMyChannel(@RequestParam Long userId) {
        KenhChat channel = chatService.getOrCreateActiveChannel(userId);
        List<TinNhanChat> messages = chatService.getChannelMessages(channel.getId());
        List<MessageResponse> messageResponses = messages.stream()
                .map(this::mapMessageToResponse)
                .collect(Collectors.toList());

        String tenNhanVien = channel.getNhanVien() != null ? 
                (channel.getNhanVien().getHoTen() != null ? channel.getNhanVien().getHoTen() : channel.getNhanVien().getTenDangNhap()) : null;

        ChannelInfoResponse response = ChannelInfoResponse.builder()
                .channelId(channel.getId())
                .trangThai(channel.getTrangThai())
                .idNhanVien(channel.getNhanVien() != null ? channel.getNhanVien().getId() : null)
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

    // --- ADMIN/STAFF ENDPOINTS ---

    @GetMapping("/admin/channels")
    public ResponseEntity<List<ChannelResponse>> getOpenChannels() {
        List<KenhChat> channels = chatService.getAllOpenChannels();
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
        private Long idNhanVien;
        private String tenNhanVien;
        private String trangThai;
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

    // --- MAPPER HELPERS ---

    private MessageResponse mapMessageToResponse(TinNhanChat msg) {
        String tenNguoiGui = "AI Consultant";
        if ("KHACH_HANG".equals(msg.getLoaiNguoiGui()) && msg.getNguoiGui() != null) {
            tenNguoiGui = msg.getNguoiGui().getHoTen() != null ? msg.getNguoiGui().getHoTen() : msg.getNguoiGui().getTenDangNhap();
        } else if ("NHAN_VIEN".equals(msg.getLoaiNguoiGui()) && msg.getNguoiGui() != null) {
            tenNguoiGui = msg.getNguoiGui().getHoTen() != null ? msg.getNguoiGui().getHoTen() : msg.getNguoiGui().getTenDangNhap();
        }
        return MessageResponse.builder()
                .id(msg.getId())
                .loaiNguoiGui(msg.getLoaiNguoiGui())
                .tenNguoiGui(tenNguoiGui)
                .noiDungTinNhan(msg.getNoiDungTinNhan())
                .ngayGui(msg.getNgayGui())
                .build();
    }

    private ChannelResponse mapChannelToResponse(KenhChat k) {
        return ChannelResponse.builder()
                .id(k.getId())
                .idKhachHang(k.getNguoiDung().getId())
                .tenKhachHang(k.getNguoiDung().getHoTen() != null ? k.getNguoiDung().getHoTen() : k.getNguoiDung().getTenDangNhap())
                .idNhanVien(k.getNhanVien() != null ? k.getNhanVien().getId() : null)
                .tenNhanVien(k.getNhanVien() != null ? (k.getNhanVien().getHoTen() != null ? k.getNhanVien().getHoTen() : k.getNhanVien().getTenDangNhap()) : null)
                .trangThai(k.getTrangThai())
                .ngayTao(k.getNgayTao())
                .build();
    }
}
