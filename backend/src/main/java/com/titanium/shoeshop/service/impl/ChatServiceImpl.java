package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.GeminiService;

import com.titanium.shoeshop.service.ChatService;

import com.titanium.shoeshop.entity.KenhChat;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.exception.ResourceNotFoundException;
import com.titanium.shoeshop.repository.KenhChatRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.TinNhanChatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final KenhChatRepository kenhChatRepository;
    private final TinNhanChatRepository tinNhanChatRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final GeminiService geminiService;

    @Transactional
    public KenhChat getOrCreateActiveChannel(Long userId) {
        NguoiDung customer = nguoiDungRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng ID: " + userId));

        return kenhChatRepository.findActiveChannelByUserId(userId)
                .orElseGet(() -> {
                    log.info("[ChatService] Tạo mới kênh chat cho người dùng: {}", customer.getTenDangNhap());
                    KenhChat newChannel = KenhChat.builder()
                            .nguoiDung(customer)
                            .trangThai("OPEN")
                            .nhanVien(null)
                            .ngayTao(LocalDateTime.now())
                            .build();
                    newChannel = kenhChatRepository.save(newChannel);

                    // Lưu tin nhắn chào mừng mặc định từ AI
                    String customerName = customer.getHoTen() != null ? customer.getHoTen() : customer.getTenDangNhap();
                    String welcomeText = "Dạ em chào anh/chị " + customerName + " ạ! Chào mừng anh/chị đến với Titanium ShoesShop (GOFIT). Em là TitaniumBot - Trợ lý ảo AI của shop. Em có thể hỗ trợ gì cho anh/chị hôm nay ạ? 👟\n" +
                            "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size giày|Giày tập gym tốt]";
                    
                    TinNhanChat welcomeMsg = TinNhanChat.builder()
                            .kenhChat(newChannel)
                            .nguoiGui(null)
                            .loaiNguoiGui("AI")
                            .noiDungTinNhan(welcomeText)
                            .ngayGui(LocalDateTime.now())
                            .build();
                    tinNhanChatRepository.save(welcomeMsg);

                    return newChannel;
                });
    }

    @Transactional(readOnly = true)
    public List<TinNhanChat> getChannelMessages(Long channelId) {
        if (!kenhChatRepository.existsById(channelId)) {
            throw new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId);
        }
        return tinNhanChatRepository.findByKenhChatIdOrderByNgayGuiAsc(channelId);
    }

    @Transactional
    public List<TinNhanChat> sendMessage(Long channelId, Long senderId, String text) {
        KenhChat channel = kenhChatRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId));

        NguoiDung sender = nguoiDungRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng gửi tin nhắn ID: " + senderId));

        // 1. Lưu tin nhắn của khách hàng
        TinNhanChat customerMsg = TinNhanChat.builder()
                .kenhChat(channel)
                .nguoiGui(sender)
                .loaiNguoiGui("KHACH_HANG")
                .noiDungTinNhan(text)
                .ngayGui(LocalDateTime.now())
                .build();
        tinNhanChatRepository.save(customerMsg);

        // 2. Nếu kênh chat chưa có nhân viên tiếp nhận (nhanVien == null), kích hoạt AI phản hồi
        if (channel.getNhanVien() == null) {
            // Lấy toàn bộ lịch sử để làm ngữ cảnh
            List<TinNhanChat> history = tinNhanChatRepository.findByKenhChatIdOrderByNgayGuiAsc(channelId);
            
            String customerName = channel.getNguoiDung().getHoTen() != null ? channel.getNguoiDung().getHoTen() : channel.getNguoiDung().getTenDangNhap();
            
            log.info("[ChatService] AI bắt đầu trả lời tự động cho kênh chat: {}", channelId);
            String aiText = geminiService.getAiResponse(customerName, history);

            TinNhanChat aiMsg = TinNhanChat.builder()
                    .kenhChat(channel)
                    .nguoiGui(null)
                    .loaiNguoiGui("AI")
                    .noiDungTinNhan(aiText)
                    .ngayGui(LocalDateTime.now())
                    .build();
            tinNhanChatRepository.save(aiMsg);
        }

        // Trả về toàn bộ lịch sử trò chuyện mới nhất
        return tinNhanChatRepository.findByKenhChatIdOrderByNgayGuiAsc(channelId);
    }

    @Transactional(readOnly = true)
    public List<KenhChat> getAllOpenChannels() {
        return kenhChatRepository.findAllOpenChannels();
    }

    @Transactional(readOnly = true)
    public List<KenhChat> getAllChannels() {
        return kenhChatRepository.findAll();
    }

    @Transactional
    public KenhChat takeOverChannel(Long channelId, Long staffId) {
        KenhChat channel = kenhChatRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId));

        NguoiDung staff = nguoiDungRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên ID: " + staffId));

        channel.setNhanVien(staff);
        channel.setTrangThai("ACTIVE");
        channel = kenhChatRepository.save(channel);

        // Gửi thông báo chuyển giao
        TinNhanChat sysMsg = TinNhanChat.builder()
                .kenhChat(channel)
                .nguoiGui(staff)
                .loaiNguoiGui("NHAN_VIEN")
                .noiDungTinNhan("Dạ, em chào anh/chị ạ. Cuộc hội thoại đã được kết nối với nhân viên hỗ trợ trực tuyến (" + staff.getHoTen() + "). Em sẽ trực tiếp giải đáp thắc mắc của mình ạ! 📞")
                .ngayGui(LocalDateTime.now())
                .build();
        tinNhanChatRepository.save(sysMsg);

        return channel;
    }

    @Transactional
    public KenhChat releaseChannel(Long channelId) {
        KenhChat channel = kenhChatRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId));

        channel.setNhanVien(null);
        channel.setTrangThai("OPEN");
        channel = kenhChatRepository.save(channel);

        // Gửi thông báo bàn giao lại cho AI
        TinNhanChat sysMsg = TinNhanChat.builder()
                .kenhChat(channel)
                .nguoiGui(null)
                .loaiNguoiGui("AI")
                .noiDungTinNhan("Dạ cuộc trò chuyện của anh/chị đã được chuyển về chế độ tự động. Trợ lý ảo AI sẵn sàng phục vụ anh/chị tiếp ạ! 🤖")
                .ngayGui(LocalDateTime.now())
                .build();
        tinNhanChatRepository.save(sysMsg);

        return channel;
    }

    @Transactional
    public KenhChat closeChannel(Long channelId) {
        KenhChat channel = kenhChatRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId));

        channel.setNhanVien(null);
        channel.setTrangThai("CLOSED");
        channel = kenhChatRepository.save(channel);

        // Gửi thông báo đóng phiên chat
        TinNhanChat sysMsg = TinNhanChat.builder()
                .kenhChat(channel)
                .nguoiGui(null)
                .loaiNguoiGui("AI")
                .noiDungTinNhan("Phiên hỗ trợ trực tuyến đã kết thúc. Cảm ơn anh/chị đã mua sắm tại GOFIT. Trợ lý AI sẵn sàng hỗ trợ bất cứ khi nào anh/chị cần ạ! 🤝")
                .ngayGui(LocalDateTime.now())
                .build();
        tinNhanChatRepository.save(sysMsg);

        return channel;
    }

    @Transactional
    public List<TinNhanChat> sendAdminMessage(Long channelId, Long staffId, String text) {
        KenhChat channel = kenhChatRepository.findById(channelId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy kênh chat ID: " + channelId));

        NguoiDung staff = nguoiDungRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên ID: " + staffId));

        TinNhanChat staffMsg = TinNhanChat.builder()
                .kenhChat(channel)
                .nguoiGui(staff)
                .loaiNguoiGui("NHAN_VIEN")
                .noiDungTinNhan(text)
                .ngayGui(LocalDateTime.now())
                .build();
        tinNhanChatRepository.save(staffMsg);

        return tinNhanChatRepository.findByKenhChatIdOrderByNgayGuiAsc(channelId);
    }
}
