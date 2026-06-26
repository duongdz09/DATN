package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.GeminiService;

import com.titanium.shoeshop.entity.SanPham;
import com.titanium.shoeshop.entity.SanPhamChiTiet;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import com.titanium.shoeshop.repository.SanPhamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiServiceImpl implements GeminiService {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public String getAiResponse(String customerName, List<TinNhanChat> history) {
        // Nếu API Key chưa cấu hình hoặc để trống, kích hoạt Fallback Engine thông minh
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("GEMINI_API_KEY")) {
            log.info("[GeminiService] API Key chưa được cấu hình. Sử dụng hệ thống phản hồi giả lập (Fallback).");
            return getFallbackResponse(customerName, history);
        }

        try {
            String productContext = buildProductCatalogContext();

            String systemPrompt = "Bạn là nhân viên tư vấn ảo AI thông minh, nhiệt tình tên là TitaniumBot của cửa hàng giày Titanium ShoesShop (còn gọi là GOFIT).\n" +
                    "Chào hỏi khách hàng thân thiện, xưng hô là 'Dạ em chào anh/chị " + (customerName != null ? customerName : "khách hàng") + " ạ!'.\n" +
                    "Nhiệm vụ của bạn là tư vấn thông tin sản phẩm, gợi ý chọn size, màu sắc, chất liệu, đế giày, cổ giày, tính năng và giá cả cho khách hàng dựa trên dữ liệu sản phẩm thực tế của cửa hàng được cung cấp dưới đây.\n" +
                    "Hãy trả lời ngắn gọn, súc tích bằng tiếng Việt, sử dụng các icon phù hợp. Tránh viết quá dài.\n" +
                    "Nếu khách hàng hỏi về mẫu giày không có trong danh sách của cửa hàng, hãy khéo léo trả lời là shop hiện chưa kinh doanh mẫu đó và gợi ý các mẫu tương tự phù hợp trong danh sách đang bán.\n\n" +
                    productContext;

            // Xây dựng request body cho Gemini API
            Map<String, Object> requestBody = new HashMap<>();

            // 1. System Instruction
            Map<String, Object> systemInstructionMap = new HashMap<>();
            List<Map<String, String>> sysParts = new ArrayList<>();
            Map<String, String> sysPart = new HashMap<>();
            sysPart.put("text", systemPrompt);
            sysParts.add(sysPart);
            systemInstructionMap.put("parts", sysParts);
            requestBody.put("systemInstruction", systemInstructionMap);

            // 2. Contents (History)
            List<Map<String, Object>> contents = new ArrayList<>();
            
            // Chỉ gửi tối đa 10 tin nhắn gần nhất để tối ưu token
            int startIdx = Math.max(0, history.size() - 10);
            for (int i = startIdx; i < history.size(); i++) {
                TinNhanChat msg = history.get(i);
                Map<String, Object> content = new HashMap<>();
                
                String role = msg.getLoaiNguoiGui().equals("KHACH_HANG") ? "user" : "model";
                content.put("role", role);
                
                List<Map<String, String>> parts = new ArrayList<>();
                Map<String, String> part = new HashMap<>();
                part.put("text", msg.getNoiDungTinNhan());
                parts.add(part);
                content.put("parts", parts);
                
                contents.add(content);
            }
            requestBody.put("contents", contents);

            // Gửi HTTP Request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            String requestUrl = apiUrl + "?key=" + apiKey;
            ResponseEntity<Map> responseEntity = restTemplate.postForEntity(requestUrl, entity, Map.class);
            
            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                Map responseBody = responseEntity.getBody();
                List candidates = (List) responseBody.get("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    Map firstCandidate = (Map) candidates.get(0);
                    Map content = (Map) firstCandidate.get("content");
                    if (content != null) {
                        List parts = (List) content.get("parts");
                        if (parts != null && !parts.isEmpty()) {
                            Map firstPart = (Map) parts.get(0);
                            return (String) firstPart.get("text");
                        }
                    }
                }
            }
            
            return "Dạ em rất tiếc hệ thống AI đang gặp sự cố nhỏ khi kết nối. Anh/chị có thể để lại câu hỏi, nhân viên của shop sẽ phản hồi ngay ạ! 👟";
        } catch (Exception e) {
            log.error("[GeminiService] Lỗi kết nối Gemini API: ", e);
            return getFallbackResponse(customerName, history);
        }
    }

    private String buildProductCatalogContext() {
        List<SanPham> products = sanPhamRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("DANH SÁCH SẢN PHẨM ĐANG KINH DOANH TẠI SHOP:\n\n");
        
        for (SanPham sp : products) {
            if (sp.getTrangThai() != 1) continue;
            
            sb.append("## Sản phẩm: ").append(sp.getTenSanPham()).append("\n");
            sb.append("- Thương hiệu: ").append(sp.getThuongHieu().getTenThuongHieu()).append("\n");
            sb.append("- Danh mục: ").append(sp.getDanhMuc().getTenDanhMuc()).append("\n");
            sb.append("- Chất liệu: ").append(sp.getChatLieu().getTenChatLieu()).append("\n");
            sb.append("- Đế giày: ").append(sp.getDeGiay().getTenDeGiay()).append("\n");
            sb.append("- Cổ giày: ").append(sp.getCoGiay().getTenCoGiay()).append("\n");
            sb.append("- Mô tả chi tiết: ").append(sp.getMoTaChiTiet() != null ? sp.getMoTaChiTiet() : "Đang cập nhật").append("\n");
            
            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
            if (!variants.isEmpty()) {
                sb.append("- Biến thể có sẵn (Size, Màu, Giá, Tồn kho):\n");
                for (SanPhamChiTiet var : variants) {
                    sb.append("  * Size: ").append(var.getKichCo().getGiaTri())
                            .append(" | Màu: ").append(var.getMauSac().getTenMau())
                            .append(" | Giá: ").append(String.format("%,.0f₫", var.getGiaBan()))
                            .append(" | Số lượng tồn: ").append(var.getSoLuongTon()).append(" đôi\n");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String getFallbackResponse(String customerName, List<TinNhanChat> history) {
        if (history.isEmpty()) {
            return "Dạ em chào anh/chị " + (customerName != null ? customerName : "khách hàng") + " ạ! Chào mừng anh/chị đến với Titanium ShoesShop (GOFIT). Em là TitaniumBot - Trợ lý ảo AI của shop. Em có thể hỗ trợ gì cho anh/chị hôm nay ạ? 👟";
        }
        
        String lastMessage = history.get(history.size() - 1).getNoiDungTinNhan().toLowerCase();
        
        if (lastMessage.contains("nike")) {
            return "Dạ shop đang có sẵn các mẫu giày Nike chạy bộ & tập luyện cực hot như:\n" +
                    "- **Nike Air Max 90**: Giày sneaker huyền thoại với đệm khí êm ái.\n" +
                    "- **Nike Air Zoom Pegasus 39 & 40**: Dòng chạy bộ quốc dân nâng đỡ cực tốt.\n" +
                    "- **Nike Metcon 8**: Vua tập luyện Crossfit, Gym nặng.\n" +
                    "- **Nike LeBron Witness 7**: Giày bóng rổ cao cổ ôm chân.\n" +
                    "Anh/chị đang quan tâm đến dòng nào để em tư vấn size và giá bán chi tiết ạ? 👟";
        }
        
        if (lastMessage.contains("adidas")) {
            return "Dạ shop đang sẵn hàng các dòng giày Adidas chính hãng chạy bộ cực êm chân:\n" +
                    "- **Adidas Ultraboost 22**: Đệm Boost dày dặn, hỗ trợ phản hồi lực tuyệt vời.\n" +
                    "- **Adidas Pureboost 23**: Êm ái, năng động cho chạy bộ hằng ngày.\n" +
                    "Anh/chị muốn xem size nào cho hai mẫu này ạ? 👟";
        }
        
        if (lastMessage.contains("salomon") || lastMessage.contains("trail") || lastMessage.contains("leo nui")) {
            return "Dạ nếu anh/chị đam mê chạy trail địa hình hoặc leo núi thì shop khuyên dùng dòng Salomon:\n" +
                    "- **Salomon Speedcross 6**: Bám địa hình đất bùn siêu tốt, ôm sát chân.\n" +
                    "- **Salomon Wildcross**: Thích hợp chạy trên các cung đường gồ ghề phức tạp.\n" +
                    "- **Nike Pegasus Trail 4 (GORE-TEX)**: Bản chống thấm nước nhẹ phù hợp thời tiết mưa gió.\n" +
                    "Anh/chị cần xem size nào ạ? ⛰️";
        }
        
        if (lastMessage.contains("reebok") || lastMessage.contains("gym") || lastMessage.contains("tap luyen")) {
            return "Dạ để tập gym, nâng tạ hoặc tập nặng cường độ cao (Crossfit), shop khuyên dùng dòng Reebok Nano chuyên dụng:\n" +
                    "- **Reebok Nano X2 & Nano X3**: Đế phẳng, cứng cáp giúp giữ thăng bằng tối ưu khi squats/deadlifts nhưng vẫn linh hoạt khi chạy ngắn.\n" +
                    "Anh/chị đi size chân bao nhiêu để em check kho mẫu này ạ? 🏋️";
        }
        
        if (lastMessage.contains("size") || lastMessage.contains("kich co")) {
            return "Dạ hiện tại shop đang sẵn các size từ 38 đến 43 cho hầu hết các mẫu giày thể thao nam nữ.\n" +
                    "Thông thường dòng Nike và Adidas chạy bộ anh/chị nên đi tăng lên 0.5 đến 1 size so với giày da để thoải mái ngón chân. Anh/chị đi size bình thường là bao nhiêu để em gợi ý chuẩn nhất ạ? 📏";
        }
        
        if (lastMessage.contains("gia") || lastMessage.contains("bao nhieu tiền") || lastMessage.contains("bán nhiêu")) {
            return "Dạ, các mẫu giày chạy bộ của shop hiện có mức giá dao động từ **1,800,000₫ đến 3,500,000₫** tùy dòng sản phẩm và đang có chương trình giảm giá mùa hè lên tới 15%! \n" +
                    "Anh/chị có thể cho em biết tên mẫu giày muốn mua để em báo giá chính xác kèm ưu đãi hiện tại nhé! 🏷️";
        }
        
        if (lastMessage.contains("mua") || lastMessage.contains("dat hang") || lastMessage.contains("order")) {
            return "Dạ, anh/chị có thể chọn đôi giày ưng ý, thêm vào Giỏ hàng và tiến hành thanh toán trực tiếp trên website rất nhanh chóng ạ!\n" +
                    "Hoặc anh/chị có thể báo mẫu giày + size + địa chỉ tại đây, nhân viên hỗ trợ của shop sẽ tiếp nhận lên đơn trực tiếp cho anh/chị ngay nhé! 🛒";
        }

        return "Dạ em ghi nhận câu hỏi của anh/chị. TitaniumBot có thể giúp anh/chị tìm hiểu thông tin giày Nike, Adidas, Salomon, Reebok (về size số, màu sắc, giá bán & tồn kho). Anh/chị có muốn tư vấn chi tiết về mẫu giày thể thao nào cụ thể không ạ? 👟";
    }
}
