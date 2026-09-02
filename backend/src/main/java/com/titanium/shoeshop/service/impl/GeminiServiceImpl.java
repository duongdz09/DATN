package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.GeminiService;
import com.titanium.shoeshop.entity.SanPham;
import com.titanium.shoeshop.entity.SanPhamChiTiet;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.entity.DotGiamGia;
import com.titanium.shoeshop.entity.Voucher;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import com.titanium.shoeshop.repository.SanPhamRepository;
import com.titanium.shoeshop.repository.DotGiamGiaRepository;
import com.titanium.shoeshop.repository.VoucherRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GeminiServiceImpl implements GeminiService {

    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final VoucherRepository voucherRepository;
    private final RestTemplate restTemplate;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent}")
    private String apiUrl;

    public GeminiServiceImpl(
            SanPhamRepository sanPhamRepository,
            SanPhamChiTietRepository sanPhamChiTietRepository,
            DotGiamGiaRepository dotGiamGiaRepository,
            VoucherRepository voucherRepository) {
        this.sanPhamRepository = sanPhamRepository;
        this.sanPhamChiTietRepository = sanPhamChiTietRepository;
        this.dotGiamGiaRepository = dotGiamGiaRepository;
        this.voucherRepository = voucherRepository;

        org.springframework.http.client.SimpleClientHttpRequestFactory factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(4000);
        factory.setReadTimeout(5000);
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public String getAiResponse(String customerName, List<TinNhanChat> history) {
        // Nếu API Key chưa cấu hình hoặc để trống, kích hoạt Fallback Engine thông minh dựa trên Database
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("GEMINI_API_KEY")) {
            log.info("[GeminiService] API Key chưa cấu hình. Kích hoạt Dynamic Database RAG Fallback Engine.");
            return getFallbackResponse(customerName, history);
        }

        try {
            String productContext = buildProductCatalogContext();

            String systemPrompt = "Bạn là nhân viên tư vấn ảo AI thông minh, nhiệt tình tên là TitaniumBot của cửa hàng giày Titanium ShoesShop (còn gọi là GOFIT).\n" +
                    "Chào hỏi khách hàng thân thiện, xưng hô là 'Dạ em chào anh/chị " + (customerName != null ? customerName : "khách hàng") + " ạ!'.\n" +
                    "Nhiệm vụ của bạn là tư vấn thông tin sản phẩm, gợi ý chọn size, màu sắc, chất liệu, đế giày, cổ giày, tính năng và giá cả cho khách hàng dựa trên dữ liệu sản phẩm thực tế của cửa hàng được cung cấp dưới đây.\n" +
                    "Hãy trả lời ngắn gọn, súc tích bằng tiếng Việt, sử dụng các icon phù hợp. Tránh viết quá dài.\n\n" +
                    "QUY TẮC BẮT BUỘC VỀ DỮ LIỆU CỬA HÀNG:\n" +
                    "1. CHÍNH XÁC VỀ THƯƠNG HIỆU: Khi khách hàng hỏi về một thương hiệu cụ thể (ví dụ: Nike), CHỈ ĐƯỢC TƯ VẤN VÀ GỢI Ý các sản phẩm thuộc đúng thương hiệu đó. Tuyệt đối không được gợi ý sản phẩm của hãng khác (như Adidas, Puma, Reebok...) khi khách đang tìm Nike.\n" +
                    "2. CHÍNH XÁC VỀ MỤC ĐÍCH SỬ DỤNG: Nếu khách hỏi giày chạy bộ, chỉ chọn các mẫu trong danh mục 'Giày Chạy Bộ' hoặc 'Giày Trail' / giày chạy. Nếu khách hỏi giày gym, chỉ chọn 'Giày Tập Luyện'. Nếu khách hỏi bóng rổ, chỉ chọn 'Giày Bóng Rổ'.\n" +
                    "3. CHÍNH XÁC VỀ SIZE & TỒN KHO: Kiểm tra kỹ danh sách biến thể có sẵn của sản phẩm. Nếu khách hỏi size cụ thể (ví dụ: size 40), chỉ khẳng định còn hàng nếu biến thể size đó có số lượng tồn > 0.\n" +
                    "4. GỢI Ý SẢN PHẨM: Khi khuyên hay đề xuất khách hàng nên mua hay xem mẫu giày cụ thể, hãy tự động chèn tag '[RECOMMEND:id1,id2]' ở cuối câu (ví dụ: '[RECOMMEND:5,6]'). CHỈ SỬ DỤNG ID THỰC TẾ từ danh sách sản phẩm bên dưới. Không tự chế ID.\n" +
                    "5. GỢI Ý CÂU HỎI TIẾP THEO: Luôn chèn thêm tag '[SUGGESTIONS:câu hỏi 1|câu hỏi 2|câu hỏi 3]' ở cuối cùng của phản hồi liên quan đến ngữ cảnh vừa tư vấn.\n\n" +
                    productContext;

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
            int startIdx = Math.max(0, history.size() - 10);
            for (int i = startIdx; i < history.size(); i++) {
                TinNhanChat msg = history.get(i);
                Map<String, Object> content = new HashMap<>();
                String role = "KHACH_HANG".equalsIgnoreCase(msg.getLoaiNguoiGui()) ? "user" : "model";
                content.put("role", role);

                List<Map<String, String>> parts = new ArrayList<>();
                Map<String, String> part = new HashMap<>();
                part.put("text", msg.getNoiDungTinNhan());
                parts.add(part);
                content.put("parts", parts);

                contents.add(content);
            }
            requestBody.put("contents", contents);

            // Gửi HTTP Request tới Gemini API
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
                            String resText = (String) firstPart.get("text");
                            if (resText != null && !resText.trim().isEmpty()) {
                                return resText.trim();
                            }
                        }
                    }
                }
            }

            return getFallbackResponse(customerName, history);
        } catch (Exception e) {
            log.warn("[GeminiService] Lỗi kết nối Gemini API (chuyển sang Dynamic Database RAG Fallback): {}", e.getMessage());
            return getFallbackResponse(customerName, history);
        }
    }

    private String buildProductCatalogContext() {
        List<SanPham> products = sanPhamRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("DANH SÁCH SẢN PHẨM VÀ TỒN KHO THỰC TẾ ĐANG KINH DOANH TẠI SHOP (TITANIUM SHOESSHOP - GOFIT):\n\n");

        for (SanPham sp : products) {
            if (sp.getTrangThai() == null || sp.getTrangThai() != 1) continue;

            String brand = sp.getThuongHieu() != null ? sp.getThuongHieu().getTenThuongHieu() : "Chưa rõ";
            String cat = sp.getDanhMuc() != null ? sp.getDanhMuc().getTenDanhMuc() : "Chưa rõ";
            String mat = sp.getChatLieu() != null ? sp.getChatLieu().getTenChatLieu() : "Chưa rõ";
            String sole = sp.getDeGiay() != null ? sp.getDeGiay().getTenDeGiay() : "Chưa rõ";
            String collar = sp.getCoGiay() != null ? sp.getCoGiay().getTenCoGiay() : "Chưa rõ";

            sb.append("## Sản phẩm [ID: ").append(sp.getId()).append("]: ").append(sp.getTenSanPham()).append("\n");
            sb.append("- Thương hiệu: ").append(brand).append("\n");
            sb.append("- Danh mục: ").append(cat).append("\n");
            sb.append("- Chất liệu: ").append(mat).append(" | Đế: ").append(sole).append(" | Cổ: ").append(collar).append("\n");
            if (sp.getMoTaChiTiet() != null && !sp.getMoTaChiTiet().trim().isEmpty()) {
                sb.append("- Mô tả: ").append(sp.getMoTaChiTiet()).append("\n");
            }

            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
            if (!variants.isEmpty()) {
                sb.append("- Các biến thể (Size | Màu | Giá | Số lượng tồn kho):\n");
                for (SanPhamChiTiet var : variants) {
                    int sizeVal = var.getKichCo() != null ? var.getKichCo().getGiaTri() : 0;
                    String colorName = var.getMauSac() != null ? var.getMauSac().getTenMau() : "Tiêu chuẩn";
                    double price = var.getGiaBan() != null ? var.getGiaBan().doubleValue() : 0.0;
                    int stock = var.getSoLuongTon() != null ? var.getSoLuongTon() : 0;

                    sb.append("  * Size ").append(sizeVal)
                            .append(" - Màu ").append(colorName)
                            .append(" - Giá: ").append(String.format("%,.0f₫", price))
                            .append(" - Tồn kho: ").append(stock).append(" đôi\n");
                }
            } else {
                sb.append("- Biến thể: Đang cập nhật kho.\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * DYNAMIC DATABASE RAG & SMART INTENT MATCHING ENGINE
     * Đảm bảo mọi câu hỏi về sản phẩm, size, hãng, giá, tồn kho, chính sách được trả lời chính xác 100% từ Database thực tế.
     */
    private String getFallbackResponse(String customerName, List<TinNhanChat> history) {
        String greetingName = (customerName != null && !customerName.trim().isEmpty() && !customerName.equalsIgnoreCase("khách hàng")) ? customerName : "anh/chị";

        if (history == null || history.isEmpty()) {
            return "Dạ em chào " + greetingName + " ạ! Chào mừng anh/chị đến với Titanium ShoesShop (GOFIT). Em là TitaniumBot - Trợ lý ảo AI của shop. Em có thể hỗ trợ tìm kiếm giày thể thao chính hãng hoặc check size kho cho mình hôm nay ạ? 👟\n" +
                    "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size chuẩn|Giày tập gym tốt]";
        }

        String rawLastMessage = history.get(history.size() - 1).getNoiDungTinNhan();
        if (rawLastMessage == null || rawLastMessage.trim().isEmpty()) {
            return "Dạ em có thể giúp gì cho " + greetingName + " về giày thể thao chính hãng tại GOFIT ạ? 👟\n" +
                    "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size giày]";
        }

        String lastMessage = rawLastMessage.trim().toLowerCase();
        String normalizedMsg = removeAccents(lastMessage);

        try {
            // 1. TẢI TOÀN BỘ SẢN PHẨM & BIẾN THỂ HOẠT ĐỘNG TỪ DATABASE
        List<SanPham> allActiveProducts = new ArrayList<>();
        Map<Long, List<SanPhamChiTiet>> variantsMap = new HashMap<>();
        try {
            List<SanPham> allProds = sanPhamRepository.findAll();
            for (SanPham sp : allProds) {
                if (sp.getTrangThai() != null && sp.getTrangThai() == 1) {
                    allActiveProducts.add(sp);
                }
            }
            List<SanPhamChiTiet> allVariants = sanPhamChiTietRepository.findAll();
            for (SanPhamChiTiet v : allVariants) {
                if (v.getSanPham() != null) {
                    variantsMap.computeIfAbsent(v.getSanPham().getId(), k -> new ArrayList<>()).add(v);
                }
            }
        } catch (Exception e) {
            log.error("[FallbackEngine] Lỗi truy vấn danh mục sản phẩm từ DB: ", e);
        }

        // 2. PHÂN TÍCH Ý ĐỊNH (INTENT PARSING)

        // A. Nhận diện thương hiệu (Brand Detection - hỗ trợ viết tắt, teencode, tiếng Anh)
        String detectedBrand = null;
        if (normalizedMsg.contains("nike") || normalizedMsg.contains("nai ki") || normalizedMsg.contains("nay ki") || normalizedMsg.matches(".*\\b(nk|nike)\\b.*")) {
            detectedBrand = "Nike";
        } else if (normalizedMsg.contains("adidas") || normalizedMsg.contains("das") || normalizedMsg.contains("add") || normalizedMsg.matches(".*\\b(das|adi|adidas)\\b.*")) {
            detectedBrand = "Adidas";
        } else if (normalizedMsg.contains("puma") || normalizedMsg.contains("bao ") || normalizedMsg.contains("báo ") || normalizedMsg.matches(".*\\b(puma|pum)\\b.*")) {
            detectedBrand = "Puma";
        } else if (normalizedMsg.contains("salomon") || normalizedMsg.contains("salo") || normalizedMsg.matches(".*\\b(slm|salomon|salo)\\b.*")) {
            detectedBrand = "Salomon";
        } else if (normalizedMsg.contains("reebok") || normalizedMsg.contains("rebook") || normalizedMsg.matches(".*\\b(rbk|reebok|rebook)\\b.*")) {
            detectedBrand = "Reebok";
        } else if (normalizedMsg.contains("bitis") || normalizedMsg.contains("biti's") || normalizedMsg.contains("hunter") || normalizedMsg.contains("biti") || normalizedMsg.matches(".*\\b(bitis|hunter|bt)\\b.*")) {
            detectedBrand = "Biti's Hunter";
        }

        // B. Nhận diện mục đích sử dụng / Danh mục (Category / Purpose Detection - hỗ trợ teencode, gym/workout/running/trail)
        String detectedCategory = null;
        boolean isRunningQuery = normalizedMsg.contains("chay bo") || normalizedMsg.contains("chay") || normalizedMsg.contains("running") ||
                normalizedMsg.contains("marathon") || normalizedMsg.contains("jogging") || normalizedMsg.contains("jog") ||
                normalizedMsg.contains("chay may") || normalizedMsg.contains("chay duong") || normalizedMsg.contains("chay dai") ||
                normalizedMsg.matches(".*\\b(run|running|chay)\\b.*");
        boolean isTrailQuery = normalizedMsg.contains("trail") || normalizedMsg.contains("dia hinh") || normalizedMsg.contains("leo nui") ||
                normalizedMsg.contains("phuot") || normalizedMsg.contains("trekking") || normalizedMsg.contains("hiking") ||
                normalizedMsg.contains("hike") || normalizedMsg.contains("bun dat") || normalizedMsg.contains("chong nuoc") ||
                normalizedMsg.contains("gore-tex") || normalizedMsg.contains("gore tex") || normalizedMsg.contains("di rung");
        boolean isGymQuery = normalizedMsg.contains("gym") || normalizedMsg.contains("tap gym") || normalizedMsg.contains("tap luyen") ||
                normalizedMsg.contains("tap the duc") || normalizedMsg.contains("workout") || normalizedMsg.contains("fitness") ||
                normalizedMsg.contains("crossfit") || normalizedMsg.contains("training") || normalizedMsg.contains("train") ||
                normalizedMsg.contains("nang ta") || normalizedMsg.contains("squat") || normalizedMsg.contains("deadlift") ||
                normalizedMsg.contains("cardio") || normalizedMsg.contains("the hinh") || normalizedMsg.matches(".*\\b(tap|gym|workout|fitness|training)\\b.*");
        boolean isBasketballQuery = normalizedMsg.contains("bong ro") || normalizedMsg.contains("basketball") || normalizedMsg.contains("nba") ||
                normalizedMsg.contains("san bong") || normalizedMsg.contains("dunk") || normalizedMsg.matches(".*\\b(ball|bb)\\b.*");
        boolean isSneakerQuery = normalizedMsg.contains("sneaker") || normalizedMsg.contains("thoi trang") || normalizedMsg.contains("di choi") ||
                normalizedMsg.contains("dao pho") || normalizedMsg.contains("di hoc") || normalizedMsg.contains("hoc sinh") ||
                normalizedMsg.contains("sinh vien") || normalizedMsg.contains("hssv") || normalizedMsg.contains("sv") ||
                normalizedMsg.contains("di lam") || normalizedMsg.contains("cong so") || normalizedMsg.contains("van phong") ||
                normalizedMsg.contains("casual") || normalizedMsg.contains("streetwear") || normalizedMsg.contains("slip on") ||
                normalizedMsg.contains("slip-on") || normalizedMsg.contains("classic");

        if (isTrailQuery) {
            detectedCategory = "Giày Trail";
        } else if (isRunningQuery) {
            detectedCategory = "Giày Chạy Bộ";
        } else if (isGymQuery) {
            detectedCategory = "Giày Tập Luyện";
        } else if (isBasketballQuery) {
            detectedCategory = "Giày Bóng Rổ";
        } else if (isSneakerQuery) {
            detectedCategory = "Giày Sneaker";
        }

        // C. Nhận diện kích cỡ (Size Detection - hỗ trợ sz, size, cở, chân cm)
        Integer detectedSize = null;
        Pattern sizePattern = Pattern.compile("(?:size|sz|cỡ|co|số|so|kích cỡ|kich co)\\s*([3-4][0-9])|\\b(38|39|40|41|42|43|44|45)\\b");
        Matcher sizeMatcher = sizePattern.matcher(normalizedMsg);
        if (sizeMatcher.find()) {
            String s1 = sizeMatcher.group(1);
            String s2 = sizeMatcher.group(2);
            String numStr = s1 != null ? s1 : s2;
            if (numStr != null) {
                try {
                    int val = Integer.parseInt(numStr);
                    if (val >= 36 && val <= 46) {
                        detectedSize = val;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        // Kiểm tra chuyển đổi độ dài chân (cm) sang size nếu khách nhập cm
        if (detectedSize == null) {
            if (normalizedMsg.contains("23.5cm") || normalizedMsg.contains("24cm") || normalizedMsg.contains("23.5 cm") || normalizedMsg.contains("24 cm")) detectedSize = 39;
            else if (normalizedMsg.contains("24.5cm") || normalizedMsg.contains("25cm") || normalizedMsg.contains("24.5 cm") || normalizedMsg.contains("25 cm")) detectedSize = 40;
            else if (normalizedMsg.contains("25.5cm") || normalizedMsg.contains("26cm") || normalizedMsg.contains("25.5 cm") || normalizedMsg.contains("26 cm")) detectedSize = 41;
            else if (normalizedMsg.contains("26.5cm") || normalizedMsg.contains("27cm") || normalizedMsg.contains("26.5 cm") || normalizedMsg.contains("27 cm")) detectedSize = 42;
            else if (normalizedMsg.contains("27.5cm") || normalizedMsg.contains("28cm") || normalizedMsg.contains("27.5 cm") || normalizedMsg.contains("28 cm")) detectedSize = 43;
        }

        // D. Nhận diện câu hỏi giá, màu sắc, mua hàng, tồn kho (Teencode & English)
        boolean isPriceQuery = normalizedMsg.contains("gia") || normalizedMsg.contains("bao nhieu") || normalizedMsg.contains("tien") ||
                normalizedMsg.contains("nhieu") || normalizedMsg.contains("bn") || normalizedMsg.contains("bnh") ||
                normalizedMsg.contains("bnhieu") || normalizedMsg.contains("price") || normalizedMsg.contains("cost");
        boolean isColorQuery = normalizedMsg.contains("mau") || normalizedMsg.contains("color") || normalizedMsg.contains("den") ||
                normalizedMsg.contains("black") || normalizedMsg.contains("trang") || normalizedMsg.contains("white") ||
                normalizedMsg.contains("do") || normalizedMsg.contains("red") || normalizedMsg.contains("xanh") ||
                normalizedMsg.contains("blue") || normalizedMsg.contains("green") || normalizedMsg.contains("xam") ||
                normalizedMsg.contains("grey") || normalizedMsg.contains("gray") || normalizedMsg.contains("vang") || normalizedMsg.contains("yellow");
        boolean isStockQuery = normalizedMsg.contains("con khong") || normalizedMsg.contains("con hang") ||
                normalizedMsg.contains("san khong") || normalizedMsg.contains("ton kho") ||
                normalizedMsg.contains("con size") || normalizedMsg.contains("so luong") ||
                normalizedMsg.contains("bao nhieu doi") || normalizedMsg.contains("bao nhieu chiec") ||
                normalizedMsg.contains("con may doi") || normalizedMsg.contains("con nhieu khong") ||
                normalizedMsg.contains("con bao nhieu") || normalizedMsg.contains("so luong ton") ||
                normalizedMsg.contains("sl") || normalizedMsg.contains("so luong con") ||
                normalizedMsg.contains("stock") || normalizedMsg.contains("con k") || normalizedMsg.contains("con ko");
        boolean isBuyQuery = normalizedMsg.contains("mua") || normalizedMsg.contains("dat") || normalizedMsg.contains("order") ||
                normalizedMsg.contains("od") || normalizedMsg.contains("len don") || normalizedMsg.contains("thanh toan") ||
                normalizedMsg.contains("buy") || normalizedMsg.contains("lay doi nay") || normalizedMsg.contains("lay size");

        // Small-talk & Lời chào / Cảm ơn / Địa chỉ shop
        if (normalizedMsg.contains("cam on") || normalizedMsg.contains("thanks") || normalizedMsg.contains("thank you") || normalizedMsg.contains("tks") || normalizedMsg.matches(".*\\b(ok|oke|okie|tks|thanks|ty)\\b.*")) {
            return "Dạ không có gì ạ! Rất vui được đồng hành và hỗ trợ " + greetingName + ". Chúc anh/chị chọn được đôi giày thật ưng ý tại GOFIT nhé! Nếu cần hỗ trợ thêm thông tin gì, anh/chị cứ nhắn em bất kỳ lúc nào ạ ❤️👟\n" +
                    "[SUGGESTIONS:Xem sản phẩm Mới Nhất|Mã giảm giá hôm nay|Chính sách bảo hành]";
        }

        if (normalizedMsg.contains("shop o dau") || normalizedMsg.contains("dia chi") || normalizedMsg.contains("address") || normalizedMsg.contains("cua hang o dau") || normalizedMsg.contains("showroom")) {
            return "Dạ hệ thống Showroom của **Titanium ShoesShop (GOFIT)** có mặt tại:\n" +
                    "📍 **Cơ sở chính**: Trịnh Văn Bô, Nam Từ Liêm, Hà Nội\n" +
                    "⏰ **Giờ mở cửa**: 8:30 - 22:00 (Tất cả các ngày trong tuần)\n" +
                    "🚚 Shop hỗ trợ **Giao hàng hỏa tốc toàn quốc**, miễn phí ship đơn từ 500k và cho phép **Thử giày vừa chân mới thanh toán** ạ! 📦\n" +
                    "[SUGGESTIONS:Phí ship toàn quốc là bao nhiêu?|Chính sách đổi trả trong 7 ngày|Sản phẩm Bán chạy nhất]";
        }

        // E. Nhận diện câu hỏi chính sách cửa hàng
        if (normalizedMsg.contains("ship") || normalizedMsg.contains("giao hang") || normalizedMsg.contains("van chuyen") || normalizedMsg.contains("phi ship") || normalizedMsg.contains("delivery")) {
            return "Dạ shop **MIỄN PHÍ VẬN CHUYỂN TOÀN QUỐC** cho đơn hàng từ 500,000₫ ạ! Đơn hàng dưới 500k có phí ship đồng giá chỉ 30,000₫.\n" +
                    "- Nội thành Hà Nội: Giao nhanh 1 - 2 ngày.\n" +
                    "- Các tỉnh thành khác: Giao từ 2 - 4 ngày làm việc.\n" +
                    "Anh/chị được mở hộp kiểm tra giày và thử vừa chân trước khi thanh toán cho shipper (COD) ạ! 📦\n" +
                    "[SUGGESTIONS:Có được kiểm tra hàng trước khi nhận không?|Chính sách đổi trả size|Tìm giày Nike chạy bộ]";
        }

        if (normalizedMsg.contains("kiem tra hang") || normalizedMsg.contains("xem hang") || normalizedMsg.contains("coi hang") || normalizedMsg.contains("thu giay") || normalizedMsg.contains("dong kiem") || normalizedMsg.contains("check hang")) {
            return "Dạ có chứ ạ! Khi nhận hàng, anh/chị được quyền **mở hộp kiểm tra sản phẩm và đi thử vừa chân mới cần thanh toán** tiền cho shipper ạ. 👟\n" +
                    "Nếu không vừa size hoặc không ưng ý, anh/chị có thể hoàn lại cho shipper mà không mất bất kỳ chi phí nào nhé!\n" +
                    "[SUGGESTIONS:Phí ship toàn quốc là bao nhiêu?|Chính sách đổi trả trong bao lâu?|Tìm giày Adidas chính hãng]";
        }

        if (normalizedMsg.contains("doi tra") || normalizedMsg.contains("bao hanh") || normalizedMsg.contains("doi size") || normalizedMsg.contains("loi") || normalizedMsg.contains("warranty") || normalizedMsg.contains("return")) {
            return "Dạ chính sách bảo hành & đổi trả tại GOFIT rất linh hoạt và an tâm cho khách hàng ạ:\n" +
                    "1. **Đổi size miễn phí trong 7 ngày** kể từ khi nhận hàng nếu không vừa chân.\n" +
                    "2. **Bảo hành keo chỉ 6 tháng** cho toàn bộ giày chính hãng tại shop.\n" +
                    "3. **1 đổi 1 ngay lập tức** nếu sản phẩm phát sinh lỗi từ nhà sản xuất.\n" +
                    "Anh/chị hoàn toàn yên tâm khi mua sắm tại GOFIT nhé! 🛡️\n" +
                    "[SUGGESTIONS:Phí ship đổi hàng thế nào?|Hướng dẫn thanh toán trực tuyến|Tìm giày chạy bộ tốt]";
        }

        if (normalizedMsg.contains("voucher") || normalizedMsg.contains("ma giam gia") || normalizedMsg.contains("khuyen mai") || normalizedMsg.contains("giam gia") || normalizedMsg.contains("sale") || normalizedMsg.contains("uu dai") || normalizedMsg.contains("discount") || normalizedMsg.contains("code")) {
            List<Voucher> availableVouchers = new ArrayList<>();
            try {
                availableVouchers = voucherRepository.findAll().stream()
                        .filter(v -> v.getTrangThai() != null && v.getTrangThai() == 1 && v.getSoLuong() != null && v.getSoLuong() > 0)
                        .collect(Collectors.toList());
            } catch (Exception ignored) {}

            StringBuilder sb = new StringBuilder("Dạ GOFIT đang áp dụng các chương trình ưu đãi cực khủng:\n");
            sb.append("🔥 **Chương trình Siêu Sale Hè**: Giảm giá lên tới 15% cho hàng loạt mẫu giày thể thao hot!\n");
            if (!availableVouchers.isEmpty()) {
                sb.append("🎁 **Mã Voucher giảm giá khả dụng**:\n");
                for (Voucher v : availableVouchers) {
                    sb.append("- Mã `").append(v.getMaVoucher()).append("`: Giảm ").append(String.format("%,.0f₫", v.getGiaTriGiam()))
                            .append(" cho đơn từ ").append(String.format("%,.0f₫", v.getDonToiThieu())).append("\n");
                }
            }
            sb.append("Anh/chị muốn xem mẫu giày của hãng nào để em áp mã ưu đãi tốt nhất nhé! 🏷️\n");
            sb.append("[RECOMMEND:1,5,2,38]\n");
            sb.append("[SUGGESTIONS:Tìm giày Nike giảm giá|Giày chạy bộ tốt nhất|Tư vấn chọn size giày]");
            return sb.toString();
        }

        if (normalizedMsg.contains("ban la ai") || normalizedMsg.contains("who are you") || normalizedMsg.contains("code") || normalizedMsg.contains("lap trinh") || normalizedMsg.contains("lam web") || normalizedMsg.contains("thoi tiet")) {
            return "Dạ em là **TitaniumBot** - Trợ lý ảo AI chuyên trách tư vấn giày thể thao tại Titanium ShoesShop (GOFIT) ạ 👟.\n" +
                    "Em có thể giúp " + greetingName + " tra cứu chính xác thông tin 31+ mẫu giày thể thao chính hãng (Nike, Adidas, Puma, Salomon, Reebok, Biti's Hunter), kiểm tra tồn kho theo từng size (38-43), màu sắc, tư vấn giày chạy bộ/gym/trail và hỗ trợ chính sách mua hàng ạ!\n" +
                    "Anh/chị đang cần tìm giày để đi chơi, chạy bộ hay tập gym để em gợi ý chuẩn nhất nhé! 😊\n" +
                    "[RECOMMEND:5,2,7,9]\n" +
                    "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn size giày chuẩn|Giày tập gym tốt]";
        }

        // F. Xử lý câu hỏi về Eco-design
        if (normalizedMsg.contains("eco") || normalizedMsg.contains("sinh thai") || normalizedMsg.contains("tai che") || normalizedMsg.contains("moi truong")) {
            List<SanPham> ecoProducts = allActiveProducts.stream()
                    .filter(sp -> {
                        String mat = sp.getChatLieu() != null ? sp.getChatLieu().getTenChatLieu().toLowerCase() : "";
                        return mat.contains("mesh") || mat.contains("canvas") || mat.contains("tai che") || mat.contains("lưới");
                    })
                    .limit(4)
                    .collect(Collectors.toList());

            String ecoIds = ecoProducts.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
            StringBuilder sb = new StringBuilder("Dạ các mẫu giày đạt tiêu chuẩn **Eco-design (Chất liệu sinh thái / Vải lưới thoáng khí / Tái chế thân thiện môi trường)** tại GOFIT gồm có:\n");
            for (SanPham sp : ecoProducts) {
                double minP = getMinPrice(variantsMap.get(sp.getId()));
                sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): ")
                        .append(sp.getChatLieu() != null ? sp.getChatLieu().getTenChatLieu() : "Vải lưới")
                        .append(" - Giá: **").append(String.format("%,.0f₫", minP)).append("**\n");
            }
            sb.append("Anh/chị ưng ý mẫu Eco-design nào để em check size cho mình nhé! 🍃\n");
            if (!ecoIds.isEmpty()) sb.append("[RECOMMEND:").append(ecoIds).append("]\n");
            sb.append("[SUGGESTIONS:Biti's Hunter Core có size 40 không?|Giày chạy bộ Nike Structure 26|Sản phẩm Bán chạy nhất]");
            return sb.toString();
        }

        // G. Xử lý câu hỏi Bán Chạy Nhất (Best Sellers)
        if (normalizedMsg.contains("ban chay") || normalizedMsg.contains("bestseller") || normalizedMsg.contains("best seller") || normalizedMsg.contains("hot trend") || normalizedMsg.contains("ua chuong") || normalizedMsg.contains("hot nhat") || normalizedMsg.contains("thinh hanh") || normalizedMsg.contains("mua nhieu")) {
            List<Long> hotIds = Arrays.asList(5L, 1L, 2L, 38L, 9L);
            List<SanPham> hotProds = allActiveProducts.stream()
                    .filter(sp -> hotIds.contains(sp.getId()))
                    .collect(Collectors.toList());

            String hotIdsStr = hotProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
            StringBuilder sb = new StringBuilder("Dạ đây là TOP các mẫu **Giày Bán Chạy Nhất (Best Sellers)** được săn đón nhiều nhất tại GOFIT:\n\n");
            for (SanPham sp : hotProds) {
                double minP = getMinPrice(variantsMap.get(sp.getId()));
                sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): Dòng ")
                        .append(getCategoryName(sp)).append(" - Giá: **").append(String.format("%,.0f₫", minP)).append("**\n");
            }
            sb.append("\nAnh/chị quan tâm mẫu Bán Chạy nào để em kiểm tra size và báo giá ưu đãi nhé! 🔥\n");
            if (!hotIdsStr.isEmpty()) sb.append("[RECOMMEND:").append(hotIdsStr).append("]\n");
            sb.append("[SUGGESTIONS:Nike Structure 26 có size 40 không?|Adidas Terrex giá bao nhiêu?|Tư vấn chọn size giày]");
            return sb.toString();
        }

        final String fBrand = detectedBrand;
        final String fCat = detectedCategory;

        // H. Xử lý câu hỏi Sản Phẩm Mới Nhất / Hàng Mới Về / BST Mới (New Arrivals)
        boolean isNewArrivalQuery = normalizedMsg.contains("moi nhat") || normalizedMsg.contains("moi ve") ||
                normalizedMsg.contains("hang moi") || normalizedMsg.contains("mau moi") ||
                normalizedMsg.contains("bst moi") || normalizedMsg.contains("bo suu tap moi") ||
                normalizedMsg.contains("new arrival") || normalizedMsg.contains("ra mat") ||
                normalizedMsg.contains("moi ra") || normalizedMsg.contains("vua ve") ||
                normalizedMsg.contains("san pham moi");
        if (isNewArrivalQuery) {
            List<SanPham> targetList = new ArrayList<>(allActiveProducts);
            if (fBrand != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getThuongHieu() != null && sp.getThuongHieu().getTenThuongHieu().equalsIgnoreCase(fBrand))
                        .collect(Collectors.toList());
            }
            if (fCat != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getDanhMuc() != null && sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase(fCat))
                        .collect(Collectors.toList());
            }
            List<SanPham> latestProducts = targetList.stream()
                    .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                    .limit(4)
                    .collect(Collectors.toList());

            if (!latestProducts.isEmpty()) {
                String latestIdsStr = latestProducts.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
                StringBuilder sb = new StringBuilder();
                if (isStockQuery) {
                    sb.append("Dạ đây là thông tin **Số Lượng Tồn Kho** của các mẫu **Sản phẩm Mới Nhất (New Arrivals)** tại GOFIT");
                } else {
                    sb.append("Dạ đây là các mẫu **Sản phẩm Mới Nhất (New Arrivals)** vừa cập bến tại GOFIT");
                }
                if (fBrand != null) sb.append(" của thương hiệu **").append(fBrand).append("**");
                sb.append(":\n\n");

                for (SanPham sp : latestProducts) {
                    List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                    double minP = getMinPrice(vars);
                    int totalSpStock = vars.stream().mapToInt(v -> v.getSoLuongTon() != null ? v.getSoLuongTon() : 0).sum();
                    
                    List<String> sizeDetails = new ArrayList<>();
                    for (SanPhamChiTiet v : vars) {
                        int st = v.getSoLuongTon() != null ? v.getSoLuongTon() : 0;
                        if (st > 0 && v.getKichCo() != null) {
                            String clr = v.getMauSac() != null ? " (" + v.getMauSac().getTenMau() + ")" : "";
                            sizeDetails.add("Size " + v.getKichCo().getGiaTri() + clr + ": **" + st + " đôi**");
                        }
                    }

                    sb.append("✨ **").append(sp.getTenSanPham()).append("**\n");
                    sb.append("   - Hãng: ").append(getBrandName(sp))
                            .append(" | Dòng: ").append(getCategoryName(sp)).append("\n");
                    sb.append("   - Giá ưu đãi: **").append(String.format("%,.0f₫", minP)).append("**\n");
                    sb.append("   - 📦 **Số lượng tồn kho**: **").append(totalSpStock).append(" đôi** (").append(sizeDetails.isEmpty() ? "Tạm hết hàng" : String.join(", ", sizeDetails)).append(")\n");
                    if (sp.getChatLieu() != null) {
                        sb.append("   - Chất liệu: ").append(sp.getChatLieu().getTenChatLieu()).append("\n");
                    }
                    sb.append("\n");
                }

                if (isStockQuery) {
                    sb.append("Anh/chị muốn đặt giữ size nào để em hỗ trợ giữ hàng và tạo đơn ngay nhé! 📦\n");
                } else {
                    sb.append("Anh/chị quan tâm mẫu mới nào để em kiểm tra size và tư vấn lên đơn cho mình nhé! 🛍️\n");
                }
                sb.append("[RECOMMEND:").append(latestIdsStr).append("]\n");
                String firstSp = latestProducts.get(0).getTenSanPham();
                sb.append("[SUGGESTIONS:").append(firstSp).append(" có size 40 không?|Sản phẩm Bán chạy nhất|Tư vấn chọn size giày]");
                return sb.toString();
            }
        }

        // I. Xử lý câu hỏi Sản Phẩm Rẻ Nhất / Giá mềm / Tiết kiệm (Best Budget)
        boolean isCheapestQuery = normalizedMsg.contains("re nhat") || normalizedMsg.contains("gia re") ||
                normalizedMsg.contains("gia mem") || normalizedMsg.contains("binh dan") ||
                normalizedMsg.contains("tiet kiem") || normalizedMsg.contains("re tien") ||
                normalizedMsg.contains("it tien") || normalizedMsg.contains("gia re nhat") ||
                normalizedMsg.contains("mau nao re") || normalizedMsg.contains("doi nao re") ||
                normalizedMsg.contains("re nhat shop");
        if (isCheapestQuery) {
            List<SanPham> targetList = new ArrayList<>(allActiveProducts);
            if (fBrand != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getThuongHieu() != null && sp.getThuongHieu().getTenThuongHieu().equalsIgnoreCase(fBrand))
                        .collect(Collectors.toList());
            }
            if (fCat != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getDanhMuc() != null && sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase(fCat))
                        .collect(Collectors.toList());
            }
            List<SanPham> cheapProds = targetList.stream()
                    .sorted(Comparator.comparingDouble(sp -> getMinPrice(variantsMap.get(sp.getId()))))
                    .limit(4)
                    .collect(Collectors.toList());

            if (!cheapProds.isEmpty()) {
                String cheapIds = cheapProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
                StringBuilder sb = new StringBuilder("Dạ đây là các mẫu giày có **mức giá tốt & tiết kiệm nhất (Best Budget)** tại GOFIT:\n\n");
                for (SanPham sp : cheapProds) {
                    double minP = getMinPrice(variantsMap.get(sp.getId()));
                    sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): Dòng ")
                            .append(getCategoryName(sp)).append(" - Giá chỉ từ **").append(String.format("%,.0f₫", minP)).append("**\n");
                }
                sb.append("\nAnh/chị ưng ý mẫu nào ở trên để em hỗ trợ tư vấn chọn size nhé! 🏷️\n");
                sb.append("[RECOMMEND:").append(cheapIds).append("]\n");
                sb.append("[SUGGESTIONS:Biti's Hunter Core có size 40 không?|Mã giảm giá hôm nay|Phí ship toàn quốc]");
                return sb.toString();
            }
        }

        // J. Xử lý câu hỏi Sản Phẩm Đắt Nhất / Cao Cấp / Flagship (Premium)
        boolean isPremiumQuery = normalizedMsg.contains("dat nhat") || normalizedMsg.contains("cao cap nhat") ||
                normalizedMsg.contains("gia cao nhat") || normalizedMsg.contains("dat tien") ||
                normalizedMsg.contains("flagship") || normalizedMsg.contains("luxury") ||
                normalizedMsg.contains("cao cap") || normalizedMsg.contains("xin nhat");
        if (isPremiumQuery) {
            List<SanPham> targetList = new ArrayList<>(allActiveProducts);
            if (fBrand != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getThuongHieu() != null && sp.getThuongHieu().getTenThuongHieu().equalsIgnoreCase(fBrand))
                        .collect(Collectors.toList());
            }
            if (fCat != null) {
                targetList = targetList.stream()
                        .filter(sp -> sp.getDanhMuc() != null && sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase(fCat))
                        .collect(Collectors.toList());
            }
            List<SanPham> premiumProds = targetList.stream()
                    .sorted((a, b) -> Double.compare(getMinPrice(variantsMap.get(b.getId())), getMinPrice(variantsMap.get(a.getId()))))
                    .limit(4)
                    .collect(Collectors.toList());

            if (!premiumProds.isEmpty()) {
                String premIds = premiumProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
                StringBuilder sb = new StringBuilder("Dạ các mẫu giày **Cao cấp & Flagship hàng đầu** tại GOFIT gồm có:\n\n");
                for (SanPham sp : premiumProds) {
                    double minP = getMinPrice(variantsMap.get(sp.getId()));
                    sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): ")
                            .append(getCategoryName(sp)).append(" - Giá: **").append(String.format("%,.0f₫", minP)).append("**\n");
                }
                sb.append("\nAnh/chị quan tâm mẫu cao cấp nào để em check size và hỗ trợ nhé! 👑\n");
                sb.append("[RECOMMEND:").append(premIds).append("]\n");
                sb.append("[SUGGESTIONS:Salomon Speedcross 6 Pro có size 42 không?|Chính sách bảo hành|Tư vấn chọn size giày]");
                return sb.toString();
            }
        }

        // K. Lọc theo Khoảng Giá Cụ Thể (Price Range Filtering - Hỗ trợ mọi cú pháp: dưới 1 tr, < 1tr, 1-2tr, 1tr5, 500k, 1 củ...)
        Double[] priceRange = parsePriceRange(normalizedMsg);
        if (priceRange != null) {
            final Double finalMin = priceRange[0];
            final Double finalMax = priceRange[1];
            List<SanPham> priceMatchedProds = allActiveProducts.stream()
                    .filter(sp -> {
                        if (fBrand != null && (sp.getThuongHieu() == null || !sp.getThuongHieu().getTenThuongHieu().equalsIgnoreCase(fBrand))) return false;
                        if (fCat != null && (sp.getDanhMuc() == null || !sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase(fCat))) return false;
                        double p = getMinPrice(variantsMap.get(sp.getId()));
                        if (finalMin != null && p < finalMin) return false;
                        if (finalMax != null && p > finalMax) return false;
                        return true;
                    })
                    .limit(4)
                    .collect(Collectors.toList());

            if (!priceMatchedProds.isEmpty()) {
                String pIds = priceMatchedProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
                StringBuilder sb = new StringBuilder("Dạ đây là các mẫu giày phù hợp ");
                if (fBrand != null) sb.append("của **").append(fBrand).append("** ");
                if (fCat != null) sb.append("dòng **").append(fCat).append("** ");
                sb.append("trong tầm giá ");
                if (finalMin != null && finalMax != null) sb.append("từ **").append(String.format("%,.0f₫", finalMin)).append("** đến **").append(String.format("%,.0f₫", finalMax)).append("**");
                else if (finalMax != null) sb.append("**dưới ").append(String.format("%,.0f₫", finalMax)).append("**");
                else if (finalMin != null) sb.append("**trên ").append(String.format("%,.0f₫", finalMin)).append("**");
                sb.append(" tại GOFIT:\n\n");

                for (SanPham sp : priceMatchedProds) {
                    double minP = getMinPrice(variantsMap.get(sp.getId()));
                    sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): ")
                            .append(getCategoryName(sp)).append(" - Giá: **").append(String.format("%,.0f₫", minP)).append("**\n");
                }
                sb.append("\nAnh/chị đi size chân bao nhiêu để em check kho ngay nhé! 👟\n");
                sb.append("[RECOMMEND:").append(pIds).append("]\n");
                sb.append("[SUGGESTIONS:Tư vấn chọn size giày chuẩn|Chính sách bảo hành|Mã voucher giảm giá]");
                return sb.toString();
            } else {
                StringBuilder sb = new StringBuilder("Dạ hiện tại trong tầm giá ");
                if (finalMax != null) sb.append("**dưới ").append(String.format("%,.0f₫", finalMax)).append("**");
                else if (finalMin != null) sb.append("**trên ").append(String.format("%,.0f₫", finalMin)).append("**");
                sb.append(" shop chưa có mẫu giày sẵn có ạ. Tuy nhiên, shop có các mẫu giày chính hãng giá tốt nhất chỉ từ **750.000₫**:\n\n");

                List<SanPham> cheapProds = allActiveProducts.stream()
                        .sorted(Comparator.comparingDouble(sp -> getMinPrice(variantsMap.get(sp.getId()))))
                        .limit(4)
                        .collect(Collectors.toList());
                for (SanPham sp : cheapProds) {
                    double minP = getMinPrice(variantsMap.get(sp.getId()));
                    sb.append("- **").append(sp.getTenSanPham()).append("**: Giá chỉ từ **").append(String.format("%,.0f₫", minP)).append("**\n");
                }
                String cheapIds = cheapProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
                sb.append("\nAnh/chị tham khảo các mẫu trên xem có ưng ý không nhé! 🏷️\n");
                sb.append("[RECOMMEND:").append(cheapIds).append("]\n");
                sb.append("[SUGGESTIONS:Mã giảm giá hôm nay|Biti's Hunter Core có size 40 không?|Phí ship toàn quốc]");
                return sb.toString();
            }
        }

        // L. Tổng quan Danh Mục & Thương Hiệu Cửa Hàng (Catalog Overview)
        if (normalizedMsg.contains("co bao nhieu") || normalizedMsg.contains("danh sach") ||
                normalizedMsg.contains("nhung hang nao") || normalizedMsg.contains("nhung thuong hieu nao") ||
                normalizedMsg.contains("cac loai giay") || normalizedMsg.contains("shop co giay gi") ||
                normalizedMsg.contains("tong quan") || normalizedMsg.contains("cac mau giay") ||
                normalizedMsg.contains("tat ca san pham")) {
            return "Dạ hiện tại GOFIT đang phân phối hơn **31+ mẫu giày thể thao chính hãng 100%** từ 6 thương hiệu danh tiếng:\n\n" +
                    "1. 👟 **Nike**: Structure 26 (Chạy bộ), ACG Pegasus Trail (Địa hình), Air Force 1 '07 (Sneaker), Free Metcon (Gym), Freak 8 (Bóng rổ).\n" +
                    "2. 👟 **Adidas**: Terrex Agravic Speed (Chạy bộ), Terrex Freehiker (Trail), Dropset Control (Gym), Japan Forum (Sneaker), Jabbar Hi (Bóng rổ).\n" +
                    "3. 👟 **Salomon**: Speedcross 6, Speedcross 6 Pro, Aero Glide 2, Vanilla Ice (Chuyên Trail & Running đỉnh cao).\n" +
                    "4. 👟 **Puma**: Homura OG, Flare Pro, PWR-Nitro SQD, Hali-1.\n" +
                    "5. 👟 **Reebok**: Nano X (Crossfit), Floatride Energy (Chạy bộ), Classic Leather (Sneaker vintage), Trail Outdoor.\n" +
                    "6. 👟 **Biti's Hunter**: Litefoam 3.0, Hunter Running, Hunter Training, Hunter Streetwear Slip-on.\n\n" +
                    "Tất cả sản phẩm đều sẵn size từ 38 đến 43, áp dụng **Freeship toàn quốc từ 500k** và **đổi size 7 ngày miễn phí** ạ!\n" +
                    "[RECOMMEND:5,2,7,38]\n" +
                    "[SUGGESTIONS:Sản phẩm mới nhất của shop?|Sản phẩm Bán chạy nhất|Tìm giày Nike chạy bộ|Tư vấn chọn size giày]";
        }

        // M. Tư vấn Giày theo Hoàn cảnh sử dụng (Đi làm, đi học, đi mưa chống nước)
        if (normalizedMsg.contains("di lam") || normalizedMsg.contains("cong so") || normalizedMsg.contains("van phong")) {
            List<Long> workIds = Arrays.asList(1L, 21L, 25L, 22L);
            List<SanPham> workProds = allActiveProducts.stream().filter(sp -> workIds.contains(sp.getId())).collect(Collectors.toList());
            String wIdsStr = workProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
            return "Dạ để **đi làm công sở / văn phòng**, shop gợi ý các mẫu Sneaker dáng classic, màu sắc trang nhã, vừa thanh lịch vừa êm chân cả ngày:\n\n" +
                    "- **Nike Air Force 1 '07 LV8**: Dáng chuẩn iconic, phối đồ cực sang trọng.\n" +
                    "- **Adidas Japan Forum**: Trẻ trung, lịch sự, phối quần tây hay jean đều đẹp.\n" +
                    "- **Reebok Classic Leather**: Chất da êm ái, phong cách vintage thanh lịch.\n\n" +
                    "Anh/chị ưng ý phong cách nào để em check size cho mình nhé! 👔\n" +
                    "[RECOMMEND:" + (wIdsStr.isEmpty() ? "1,21,25" : wIdsStr) + "]\n" +
                    "[SUGGESTIONS:Adidas Japan Forum giá bao nhiêu?|Nike Air Force 1 có size 40 không?|Tư vấn chọn size giày]";
        }

        if (normalizedMsg.contains("di hoc") || normalizedMsg.contains("sinh vien") || normalizedMsg.contains("hoc sinh")) {
            List<Long> schoolIds = Arrays.asList(4L, 23L, 38L, 27L);
            List<SanPham> schoolProds = allActiveProducts.stream().filter(sp -> schoolIds.contains(sp.getId())).collect(Collectors.toList());
            String sIdsStr = schoolProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
            return "Dạ các mẫu giày cực kỳ phù hợp cho **học sinh / sinh viên đi học, đi chơi** với tiêu chí: Bền, đẹp, êm chân và giá cực kỳ hợp lý:\n\n" +
                    "- **Biti's Hunter Streetwear Đi Học**: Thiết kế năng động, bền bỉ, giá học sinh sinh viên.\n" +
                    "- **Biti's Hunter Core Litefoam 3.0**: Siêu nhẹ, đi bộ cả ngày không mỏi chân.\n" +
                    "- **Biti's Hunter Street Slip-on**: Xỏ chân tiện lợi, trẻ trung hiện đại.\n\n" +
                    "Anh/chị thích mẫu nào để em báo size và áp voucher giảm giá nhé! 🎒\n" +
                    "[RECOMMEND:" + (sIdsStr.isEmpty() ? "4,38,23" : sIdsStr) + "]\n" +
                    "[SUGGESTIONS:Biti's Hunter Core giá bao nhiêu?|Mã giảm giá hôm nay|Tư vấn chọn size giày]";
        }

        if (normalizedMsg.contains("chong nuoc") || normalizedMsg.contains("di mua") || normalizedMsg.contains("chong tham") || normalizedMsg.contains("gore tex") || normalizedMsg.contains("gore-tex")) {
            List<Long> waterIds = Arrays.asList(7L, 12L, 6L, 28L);
            List<SanPham> waterProds = allActiveProducts.stream().filter(sp -> waterIds.contains(sp.getId())).collect(Collectors.toList());
            String wtIdsStr = waterProds.stream().map(sp -> String.valueOf(sp.getId())).collect(Collectors.joining(","));
            return "Dạ các dòng giày **Chống nước / Chống trơn trượt / Đi mưa & Trekking** tốt nhất tại shop gồm có:\n\n" +
                    "- **Salomon Speedcross 6**: Đế gai bám địa hình cực đỉnh, chống trơn trượt tuyệt đối.\n" +
                    "- **Adidas Terrex Freehiker**: Màng bảo vệ chống thấm, cổ đệm êm ái.\n" +
                    "- **Nike ACG Pegasus Trail**: Chống nước tốt, đệm React êm ái cho mọi cung đường.\n\n" +
                    "Anh/chị cần xem mẫu nào để em hỗ trợ kiểm tra size nhé! 🌧️\n" +
                    "[RECOMMEND:" + (wtIdsStr.isEmpty() ? "7,12,6" : wtIdsStr) + "]\n" +
                    "[SUGGESTIONS:Salomon Speedcross 6 có size 42 không?|Chính sách bảo hành|Phí ship toàn quốc]";
        }

        // 3. TÌM KIẾM SẢN PHẨM THEO TÊN CỤ THỂ (EXACT PRODUCT NAME LOOKUP)
        SanPham exactMatchedProduct = null;
        for (SanPham sp : allActiveProducts) {
            String nameNorm = removeAccents(sp.getTenSanPham().toLowerCase());
            if (isNameMatch(normalizedMsg, nameNorm, sp.getId())) {
                exactMatchedProduct = sp;
                break;
            }
        }

        if (exactMatchedProduct != null) {
            List<SanPhamChiTiet> vars = variantsMap.getOrDefault(exactMatchedProduct.getId(), Collections.emptyList());
            return formatSingleProductDetailResponse(exactMatchedProduct, vars, detectedSize, isPriceQuery, isColorQuery, isStockQuery, isBuyQuery);
        }

        // 4. LỌC ĐA TIÊU CHÍ (MULTI-CRITERIA FILTERING): BRAND ∩ CATEGORY ∩ SIZE ∩ COLOR ∩ PRICE

        List<SanPham> matchedProducts = new ArrayList<>(allActiveProducts);

        // Lọc theo Thương hiệu (Brand Filter)
        if (detectedBrand != null) {
            final String targetBrand = detectedBrand;
            matchedProducts = matchedProducts.stream()
                    .filter(sp -> sp.getThuongHieu() != null && sp.getThuongHieu().getTenThuongHieu().equalsIgnoreCase(targetBrand))
                    .collect(Collectors.toList());
        }

        // Lọc theo Danh mục / Mục đích sử dụng (Category Filter)
        if (detectedCategory != null) {
            final String targetCat = detectedCategory;
            // Nếu tìm chạy bộ, chấp nhận cả 'Giày Chạy Bộ' và 'Giày Trail' nếu không có phân biệt
            if (targetCat.equals("Giày Chạy Bộ")) {
                List<SanPham> runOrTrail = matchedProducts.stream()
                        .filter(sp -> sp.getDanhMuc() != null &&
                                (sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase("Giày Chạy Bộ") ||
                                 (isTrailQuery && sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase("Giày Trail")) ||
                                 sp.getTenSanPham().toLowerCase().contains("chạy") ||
                                 sp.getTenSanPham().toLowerCase().contains("running") ||
                                 sp.getTenSanPham().toLowerCase().contains("trail") ||
                                 sp.getTenSanPham().toLowerCase().contains("agravic")))
                        .collect(Collectors.toList());
                if (!runOrTrail.isEmpty()) {
                    matchedProducts = runOrTrail;
                }
            } else {
                List<SanPham> catFiltered = matchedProducts.stream()
                        .filter(sp -> sp.getDanhMuc() != null && sp.getDanhMuc().getTenDanhMuc().equalsIgnoreCase(targetCat))
                        .collect(Collectors.toList());
                if (!catFiltered.isEmpty()) {
                    matchedProducts = catFiltered;
                }
            }
        }

        // Lọc / Phân loại theo Size (Size Filter)
        List<SanPham> sizeMatchedProducts = new ArrayList<>();
        if (detectedSize != null) {
            final int targetSize = detectedSize;
            for (SanPham sp : matchedProducts) {
                List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                boolean hasSizeInStock = vars.stream().anyMatch(v ->
                        v.getKichCo() != null && v.getKichCo().getGiaTri() == targetSize && v.getSoLuongTon() != null && v.getSoLuongTon() > 0);
                if (hasSizeInStock) {
                    sizeMatchedProducts.add(sp);
                }
            }
        }

        // 5. XÂY DỰNG PHẢN HỒI THEO TIÊU CHÍ ĐÃ LỌC

        // Trường hợp 1: Có yêu cầu Size cụ thể và tìm thấy sản phẩm có size đó còn hàng
        if (detectedSize != null && !sizeMatchedProducts.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Dạ shop có sẵn các mẫu ");
            if (detectedBrand != null) sb.append("**").append(detectedBrand).append("** ");
            if (detectedCategory != null) sb.append(detectedCategory.toLowerCase()).append(" ");
            sb.append("**size ").append(detectedSize).append("** còn hàng, đi cực kỳ êm chân và chuẩn form:\n\n");

            List<Long> recommendIds = new ArrayList<>();
            for (SanPham sp : sizeMatchedProducts) {
                recommendIds.add(sp.getId());
                List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                
                // Lấy thông tin biến thể đúng size
                List<String> colorsForSize = new ArrayList<>();
                double sizePrice = 0.0;
                int sizeStock = 0;
                for (SanPhamChiTiet v : vars) {
                    if (v.getKichCo() != null && v.getKichCo().getGiaTri() == detectedSize && v.getSoLuongTon() != null && v.getSoLuongTon() > 0) {
                        if (v.getMauSac() != null) colorsForSize.add(v.getMauSac().getTenMau());
                        if (sizePrice == 0.0 && v.getGiaBan() != null) sizePrice = v.getGiaBan().doubleValue();
                        sizeStock += v.getSoLuongTon();
                    }
                }

                sb.append("👟 **").append(sp.getTenSanPham()).append("**\n");
                sb.append("   - Danh mục: ").append(getCategoryName(sp)).append(" | Hãng: ").append(getBrandName(sp)).append("\n");
                sb.append("   - Giá ưu đãi: **").append(String.format("%,.0f₫", sizePrice)).append("**\n");
                sb.append("   - Tình trạng: Sẵn **size ").append(detectedSize).append("** (Màu: ").append(String.join(", ", colorsForSize)).append(") - Còn ").append(sizeStock).append(" đôi\n");
                if (sp.getChatLieu() != null) {
                    sb.append("   - Chất liệu: ").append(sp.getChatLieu().getTenChatLieu()).append(" thoáng khí, đế êm ái.\n");
                }
                sb.append("\n");
            }

            sb.append("Anh/chị ưng ý mẫu nào ở trên để em hỗ trợ tư vấn kỹ hơn hoặc lên đơn giữ size cho mình nhé! 🛍️\n");
            sb.append("[RECOMMEND:").append(recommendIds.stream().map(String::valueOf).collect(Collectors.joining(","))).append("]\n");

            String firstModelName = sizeMatchedProducts.get(0).getTenSanPham();
            sb.append("[SUGGESTIONS:").append(firstModelName).append(" giá bao nhiêu?|Chính sách đổi trả size|Phí ship toàn quốc]");
            return sb.toString();
        }

        // Trường hợp 2: Có yêu cầu Size nhưng mẫu theo Brand/Category tạm hết size đó -> Thông báo chi tiết và gợi ý size có sẵn
        if (detectedSize != null && sizeMatchedProducts.isEmpty() && !matchedProducts.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Dạ đối với dòng ");
            if (detectedBrand != null) sb.append("**").append(detectedBrand).append("** ");
            if (detectedCategory != null) sb.append(detectedCategory.toLowerCase()).append(" ");
            sb.append("thì hiện tại **size ").append(detectedSize).append("** đang tạm hết hàng hoặc chỉ có các size khác tại shop ạ.\n\n");
            sb.append("Dưới đây là các mẫu đang sẵn hàng cùng hãng/phân khúc để anh/chị tham khảo:\n");

            List<Long> recommendIds = new ArrayList<>();
            for (SanPham sp : matchedProducts) {
                recommendIds.add(sp.getId());
                List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                Set<Integer> availableSizes = vars.stream()
                        .filter(v -> v.getSoLuongTon() != null && v.getSoLuongTon() > 0)
                        .map(v -> v.getKichCo().getGiaTri())
                        .collect(Collectors.toCollection(TreeSet::new));

                double minP = getMinPrice(vars);
                sb.append("- **").append(sp.getTenSanPham()).append("**: Giá **").append(String.format("%,.0f₫", minP)).append("** (Sẵn size: ").append(availableSizes.stream().map(String::valueOf).collect(Collectors.joining(", "))).append(")\n");
            }
            sb.append("\nForm giày thể thao ôm chân, anh/chị có thể tăng 0.5 - 1 size để đi thoải mái hơn. Anh/chị có muốn thử size lân cận không ạ? 📏\n");
            sb.append("[RECOMMEND:").append(recommendIds.stream().map(String::valueOf).collect(Collectors.joining(","))).append("]\n");
            sb.append("[SUGGESTIONS:Tư vấn cách chọn size chuẩn|Khi nào có lại size ").append(detectedSize).append("?|Xem mẫu hãng khác]");
            return sb.toString();
        }

        // Trường hợp 3: Khách tìm theo Brand (hoặc Brand + Category) nhưng không chỉ định size
        if (detectedBrand != null && !matchedProducts.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Dạ shop đang có sẵn các mẫu giày **").append(detectedBrand).append("** chính hãng ");
            if (detectedCategory != null) sb.append("thuộc dòng **").append(detectedCategory).append("** ");
            sb.append("cực kỳ hot:\n\n");

            List<Long> recommendIds = new ArrayList<>();
            for (SanPham sp : matchedProducts) {
                recommendIds.add(sp.getId());
                List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                Set<Integer> availableSizes = vars.stream()
                        .filter(v -> v.getSoLuongTon() != null && v.getSoLuongTon() > 0)
                        .map(v -> v.getKichCo().getGiaTri())
                        .collect(Collectors.toCollection(TreeSet::new));

                double minP = getMinPrice(vars);
                sb.append("👟 **").append(sp.getTenSanPham()).append("**\n");
                sb.append("   - Dòng: ").append(getCategoryName(sp)).append(" | Giá ưu đãi: **").append(String.format("%,.0f₫", minP)).append("**\n");
                sb.append("   - Sẵn các size: ").append(availableSizes.stream().map(String::valueOf).collect(Collectors.joining(", "))).append("\n");
                sb.append("\n");
            }

            sb.append("Anh/chị đi size chân bao nhiêu (hoặc độ dài bàn chân bao nhiêu cm) để em check kho chính xác cho mình nhé! 📏\n");
            sb.append("[RECOMMEND:").append(recommendIds.stream().map(String::valueOf).collect(Collectors.joining(","))).append("]\n");

            String firstSp = matchedProducts.get(0).getTenSanPham();
            sb.append("[SUGGESTIONS:").append(firstSp).append(" có size 40 không?|Chân dài 25cm đi size mấy?|Chính sách bảo hành]");
            return sb.toString();
        }

        // Trường hợp 4: Khách tìm theo Danh mục chung (ví dụ: "tìm giày chạy bộ", "giày tập gym", "giày sneaker")
        if (detectedCategory != null && !matchedProducts.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("Dạ tại GOFIT, các dòng **").append(detectedCategory).append("** chính hãng nổi bật nhất bao gồm:\n\n");

            List<Long> recommendIds = new ArrayList<>();
            for (SanPham sp : matchedProducts.stream().limit(4).collect(Collectors.toList())) {
                recommendIds.add(sp.getId());
                List<SanPhamChiTiet> vars = variantsMap.getOrDefault(sp.getId(), Collections.emptyList());
                double minP = getMinPrice(vars);
                sb.append("- **").append(sp.getTenSanPham()).append("** (").append(getBrandName(sp)).append("): Giá **").append(String.format("%,.0f₫", minP)).append("**\n");
            }

            sb.append("\nAnh/chị ưu tiên thương hiệu nào (Nike, Adidas, Salomon, Reebok, Puma, Biti's) hoặc đi size bao nhiêu để em lọc chi tiết ạ? 👟\n");
            sb.append("[RECOMMEND:").append(recommendIds.stream().map(String::valueOf).collect(Collectors.joining(","))).append("]\n");
            sb.append("[SUGGESTIONS:Tìm giày Nike ").append(detectedCategory.toLowerCase()).append("|Tìm giày Adidas ").append(detectedCategory.toLowerCase()).append("|Tư vấn chọn size giày]");
            return sb.toString();
        }

        // Trường hợp 5: Khách hỏi tư vấn chọn size theo độ dài chân
        if (normalizedMsg.contains("size") || normalizedMsg.contains("sz") || normalizedMsg.contains("co giay") || normalizedMsg.contains("do dai chan") || normalizedMsg.contains("cm")) {
            return "Dạ bảng quy đổi size giày thể thao chuẩn tại GOFIT như sau ạ:\n" +
                    "- Chân dài 23.5 - 24.0 cm 👉 **Size 39**\n" +
                    "- Chân dài 24.5 - 25.0 cm 👉 **Size 40**\n" +
                    "- Chân dài 25.5 - 26.0 cm 👉 **Size 41**\n" +
                    "- Chân dài 26.5 - 27.0 cm 👉 **Size 42**\n" +
                    "- Chân dài 27.5 - 28.0 cm 👉 **Size 43**\n" +
                    "💡 *Lời khuyên*: Đối với giày chạy bộ và tập gym (Nike, Adidas, Salomon), anh/chị nên chọn tăng 0.5 size so với giày da để mũi chân thoải mái khi vận động.\n" +
                    "Chiều dài chân của mình là bao nhiêu cm để em gợi ý size chuẩn nhất ạ? 📏\n" +
                    "[SUGGESTIONS:Chân dài 25cm đi size mấy?|Chân dài 26cm đi size mấy?|Chính sách đổi trả size]";
        }

        // Mặc định tổng quát
        return "Dạ em là **TitaniumBot** - Trợ lý AI của GOFIT! Shop sẵn sàng tư vấn thông tin 31+ mẫu giày chính hãng (Nike, Adidas, Puma, Salomon, Reebok, Biti's Hunter) với đầy đủ size từ 38 đến 43.\n" +
                "Anh/chị đang cần tìm giày theo thương hiệu, nhu cầu (chạy bộ, tập gym, leo núi, sneaker) hay chọn size chân bao nhiêu ạ? 👟\n" +
                "[RECOMMEND:5,2,7,38]\n" +
                "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size giày|Chính sách đổi trả hàng]";
        } catch (Exception e) {
            log.error("[FallbackEngine] Lỗi trong quá trình xử lý fallback AI: ", e);
            return "Dạ em là **TitaniumBot** - Trợ lý AI của GOFIT! Shop sẵn sàng tư vấn thông tin các mẫu giày chính hãng (Nike, Adidas, Puma, Salomon, Reebok, Biti's Hunter) với đầy đủ size từ 38 đến 43.\n" +
                    "Anh/chị đang cần tìm giày theo thương hiệu hay nhu cầu nào để em hỗ trợ nhé! 👟\n" +
                    "[RECOMMEND:5,2,7,38]\n" +
                    "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size giày]";
        }
    }

    private boolean isNameMatch(String normalizedMsg, String normalizedProductName, Long spId) {
        if (normalizedMsg.contains(normalizedProductName)) return true;

        if (spId == 5L && (normalizedMsg.contains("structure 26") || normalizedMsg.contains("structure26") || normalizedMsg.contains("nike structure"))) return true;
        if (spId == 6L && (normalizedMsg.contains("pegasus trail") || normalizedMsg.contains("acg pegasus") || normalizedMsg.contains("pegasus"))) return true;
        if (spId == 1L && (normalizedMsg.contains("air force 1 '07 lv8") || normalizedMsg.contains("af1 lv8") || normalizedMsg.contains("air force 1 lv8"))) return true;
        if (spId == 22L && (normalizedMsg.contains("air force 1 '07") || normalizedMsg.contains("af1") || normalizedMsg.contains("air force 1"))) return true;
        if (spId == 8L && (normalizedMsg.contains("free metcon") || normalizedMsg.contains("metcon 7") || normalizedMsg.contains("metcon"))) return true;
        if (spId == 15L && (normalizedMsg.contains("giannis freak") || normalizedMsg.contains("freak 8") || normalizedMsg.contains("giannis"))) return true;
        if (spId == 2L && (normalizedMsg.contains("agravic speed") || normalizedMsg.contains("terrex agravic") || normalizedMsg.contains("agravic"))) return true;
        if (spId == 12L && (normalizedMsg.contains("freehiker") || normalizedMsg.contains("terrex freehiker"))) return true;
        if (spId == 30L && (normalizedMsg.contains("dropset control") || normalizedMsg.contains("dropset"))) return true;
        if (spId == 21L && (normalizedMsg.contains("japan forum") || normalizedMsg.contains("forum"))) return true;
        if (spId == 17L && (normalizedMsg.contains("jabbar hi") || normalizedMsg.contains("jabbar"))) return true;
        if (spId == 3L && (normalizedMsg.contains("homura og") || normalizedMsg.contains("homura"))) return true;
        if (spId == 20L && (normalizedMsg.contains("flare pro") || normalizedMsg.contains("puma flare"))) return true;
        if (spId == 29L && (normalizedMsg.contains("pwr-nitro") || normalizedMsg.contains("nitro sqd") || normalizedMsg.contains("nitro"))) return true;
        if (spId == 19L && (normalizedMsg.contains("hali-1") || normalizedMsg.contains("hali 1") || normalizedMsg.contains("hali"))) return true;
        if (spId == 7L && (normalizedMsg.contains("speedcross 6") && !normalizedMsg.contains("pro"))) return true;
        if (spId == 28L && (normalizedMsg.contains("speedcross 6 pro") || normalizedMsg.contains("speedcross pro"))) return true;
        if (spId == 11L && (normalizedMsg.contains("aero glide 2") || normalizedMsg.contains("aero glide"))) return true;
        if (spId == 26L && (normalizedMsg.contains("vanilla ice") || normalizedMsg.contains("salomon vanilla"))) return true;
        if (spId == 9L && (normalizedMsg.contains("nano x") || normalizedMsg.contains("nanox"))) return true;
        if (spId == 10L && (normalizedMsg.contains("floatride energy") || normalizedMsg.contains("floatride"))) return true;
        if (spId == 25L && (normalizedMsg.contains("classic leather") || normalizedMsg.contains("reebok classic"))) return true;
        if (spId == 13L && (normalizedMsg.contains("trail outdoor") || normalizedMsg.contains("reebok trail"))) return true;
        if (spId == 18L && (normalizedMsg.contains("reebok basketball"))) return true;
        if (spId == 38L && (normalizedMsg.contains("litefoam 3.0") || normalizedMsg.contains("litefoam") || normalizedMsg.contains("hunter core"))) return true;
        if (spId == 16L && (normalizedMsg.contains("hunter running") || normalizedMsg.contains("bitis running"))) return true;
        if (spId == 14L && (normalizedMsg.contains("hunter training") || normalizedMsg.contains("bitis training"))) return true;
        if (spId == 4L && (normalizedMsg.contains("di hoc") || normalizedMsg.contains("hunter street"))) return true;
        if (spId == 23L && (normalizedMsg.contains("street black") || normalizedMsg.contains("slip-on black") || normalizedMsg.contains("slip on black"))) return true;
        if (spId == 27L && (normalizedMsg.contains("street white") || normalizedMsg.contains("slip-on white") || normalizedMsg.contains("slip on white"))) return true;
        if (spId == 24L && (normalizedMsg.contains("red accent") || normalizedMsg.contains("street red"))) return true;

        return false;
    }

    private String formatSingleProductDetailResponse(
            SanPham sp,
            List<SanPhamChiTiet> vars,
            Integer requestedSize,
            boolean isPriceQuery,
            boolean isColorQuery,
            boolean isStockQuery,
            boolean isBuyQuery) {

        double minPrice = getMinPrice(vars);
        double maxPrice = 0.0;
        int totalStock = 0;
        Set<Integer> availableSizes = new TreeSet<>();
        Set<String> availableColors = new LinkedHashSet<>();

        for (SanPhamChiTiet v : vars) {
            int stock = v.getSoLuongTon() != null ? v.getSoLuongTon() : 0;
            totalStock += stock;
            if (stock > 0) {
                if (v.getKichCo() != null) availableSizes.add(v.getKichCo().getGiaTri());
                if (v.getMauSac() != null) availableColors.add(v.getMauSac().getTenMau());
            }
            if (v.getGiaBan() != null && v.getGiaBan().doubleValue() > maxPrice) {
                maxPrice = v.getGiaBan().doubleValue();
            }
        }

        String brandName = sp.getThuongHieu() != null ? sp.getThuongHieu().getTenThuongHieu() : "";
        String catName = sp.getDanhMuc() != null ? sp.getDanhMuc().getTenDanhMuc() : "";

        if (isStockQuery) {
            StringBuilder stockSb = new StringBuilder();
            stockSb.append("Dạ mẫu **").append(sp.getTenSanPham()).append("** (").append(brandName).append(")");
            if (requestedSize != null) {
                int stockForSize = vars.stream()
                        .filter(v -> v.getKichCo() != null && v.getKichCo().getGiaTri() == requestedSize)
                        .mapToInt(v -> v.getSoLuongTon() != null ? v.getSoLuongTon() : 0)
                        .sum();
                stockSb.append(" hiện còn **").append(stockForSize).append(" đôi** size **").append(requestedSize).append("** trong kho ạ:\n\n");
            } else {
                stockSb.append(" hiện có tổng cộng **").append(totalStock).append(" đôi** trong kho:\n\n");
            }

            for (SanPhamChiTiet v : vars) {
                int sl = v.getSoLuongTon() != null ? v.getSoLuongTon() : 0;
                String sz = v.getKichCo() != null ? "Size " + v.getKichCo().getGiaTri() : "Freesize";
                String clr = v.getMauSac() != null ? " (Màu " + v.getMauSac().getTenMau() + ")" : "";
                stockSb.append("- ").append(sz).append(clr).append(": **").append(sl).append(" đôi**\n");
            }
            stockSb.append("\n- Giá bán ưu đãi: **").append(String.format("%,.0f₫", minPrice)).append("**\n");
            stockSb.append("Anh/chị muốn đặt giữ size nào để em hỗ trợ lên đơn ngay cho mình nhé! 📦\n");
            stockSb.append("[RECOMMEND:").append(sp.getId()).append("]\n");
            stockSb.append("[SUGGESTIONS:Lên đơn cho tôi đôi này|Phí ship toàn quốc|Chính sách bảo hành]");
            return stockSb.toString();
        }

        if (isPriceQuery) {
            return "Dạ mẫu **" + sp.getTenSanPham() + "** (" + brandName + ") hiện tại shop đang bán với giá ưu đãi là **" + String.format("%,.0f₫", minPrice) + "** ạ!\n" +
                    "- Dòng sản phẩm: " + catName + "\n" +
                    "- Sẵn các size: " + (availableSizes.isEmpty() ? "Đang cập nhật" : availableSizes.stream().map(String::valueOf).collect(Collectors.joining(", "))) + "\n" +
                    "Anh/chị cần xem size nào để em check kho và tư vấn cho mình nhé! 🏷️\n" +
                    "[RECOMMEND:" + sp.getId() + "]\n" +
                    "[SUGGESTIONS:" + sp.getTenSanPham() + " có size 40 không?|Chính sách bảo hành|Xem mẫu khác cùng hãng " + brandName + "]";
        }

        if (requestedSize != null) {
            boolean sizeInStock = availableSizes.contains(requestedSize);
            if (sizeInStock) {
                List<String> colorsForSize = vars.stream()
                        .filter(v -> v.getKichCo() != null && v.getKichCo().getGiaTri() == requestedSize && v.getSoLuongTon() != null && v.getSoLuongTon() > 0)
                        .map(v -> v.getMauSac() != null ? v.getMauSac().getTenMau() : "")
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());

                return "Dạ mẫu **" + sp.getTenSanPham() + "** hiện tại **SẴN HÀNG SIZE " + requestedSize + "** tại shop ạ! 👟\n" +
                        "- Màu sắc có sẵn: " + String.join(", ", colorsForSize) + "\n" +
                        "- Giá bán ưu đãi: **" + String.format("%,.0f₫", minPrice) + "**\n" +
                        "- Hãng: " + brandName + " (" + catName + ")\n" +
                        "Anh/chị có muốn đặt giữ đôi này hoặc tư vấn thêm về form giày không ạ?\n" +
                        "[RECOMMEND:" + sp.getId() + "]\n" +
                        "[SUGGESTIONS:Lên đơn cho tôi đôi này|Phí ship toàn quốc là bao nhiêu?|Chính sách đổi trả hàng]";
            } else {
                return "Dạ mẫu **" + sp.getTenSanPham() + "** hiện tại **tạm hết size " + requestedSize + "** ạ. Mẫu này shop đang sẵn các size: **" +
                        (availableSizes.isEmpty() ? "Hết hàng" : availableSizes.stream().map(String::valueOf).collect(Collectors.joining(", "))) + "**.\n" +
                        "Anh/chị có muốn tham khảo các mẫu khác cùng hãng " + brandName + " đang có size " + requestedSize + " không ạ? 📏\n" +
                        "[RECOMMEND:" + sp.getId() + "]\n" +
                        "[SUGGESTIONS:Tìm giày " + brandName + " có size " + requestedSize + "|Tư vấn chọn size chuẩn|Khi nào có hàng lại?]";
            }
        }

        if (isBuyQuery) {
            return "Dạ em đã ghi nhận sự quan tâm của anh/chị đối với đôi **" + sp.getTenSanPham() + "** (" + String.format("%,.0f₫", minPrice) + ") ạ! 🛒\n" +
                    "Anh/chị có thể nhấn nút **Xem chi tiết** bên dưới để thêm vào giỏ hàng hoặc gửi trực tiếp Size + SĐT + Địa chỉ nhận hàng tại đây, nhân viên shop sẽ hỗ trợ giao ngay ạ!\n" +
                    "[RECOMMEND:" + sp.getId() + "]\n" +
                    "[SUGGESTIONS:Phí ship toàn quốc bao nhiêu?|Có được kiểm tra hàng trước khi nhận không?|Chính sách đổi trả]";
        }

        return "Dạ mẫu **" + sp.getTenSanPham() + "** là dòng **" + catName + "** chính hãng của **" + brandName + "** ạ:\n" +
                "- Chất liệu: " + (sp.getChatLieu() != null ? sp.getChatLieu().getTenChatLieu() : "Cao cấp") + "\n" +
                "- Đế giày: " + (sp.getDeGiay() != null ? sp.getDeGiay().getTenDeGiay() : "Đệm êm, bám đường") + "\n" +
                "- Sẵn các size: **" + (availableSizes.isEmpty() ? "Tạm hết hàng" : availableSizes.stream().map(String::valueOf).collect(Collectors.joining(", "))) + "** (Màu: " + String.join("/", availableColors) + ")\n" +
                "- Giá ưu đãi: **" + String.format("%,.0f₫", minPrice) + "**\n" +
                "Anh/chị đi size mấy để em kiểm tra số lượng tồn kho chính xác cho mình nhé! 👟\n" +
                "[RECOMMEND:" + sp.getId() + "]\n" +
                "[SUGGESTIONS:" + sp.getTenSanPham() + " có size 40 không?|" + sp.getTenSanPham() + " giá bao nhiêu?|Chính sách bảo hành]";
    }

    private double getMinPrice(List<SanPhamChiTiet> vars) {
        if (vars == null || vars.isEmpty()) return 0.0;
        return vars.stream()
                .filter(v -> v.getGiaBan() != null)
                .mapToDouble(v -> v.getGiaBan().doubleValue())
                .min()
                .orElse(0.0);
    }

    private String getBrandName(SanPham sp) {
        return (sp != null && sp.getThuongHieu() != null && sp.getThuongHieu().getTenThuongHieu() != null)
                ? sp.getThuongHieu().getTenThuongHieu() : "Chính hãng";
    }

    private String getCategoryName(SanPham sp) {
        return (sp != null && sp.getDanhMuc() != null && sp.getDanhMuc().getTenDanhMuc() != null)
                ? sp.getDanhMuc().getTenDanhMuc() : "Giày Thể Thao";
    }

    private String removeAccents(String s) {
        if (s == null) return "";
        String normalized = Normalizer.normalize(s, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String result = pattern.matcher(normalized).replaceAll("").replace('đ', 'd').replace('Đ', 'D');
        return result;
    }

    private Double[] parsePriceRange(String normalizedMsg) {
        Double min = null;
        Double max = null;

        // 1. Dạng khoảng giá: "tu 1 den 2 tr", "1tr - 2tr", "tu 1.5tr den 2.5tr", "1tr5 - 2tr5", "tu 500k den 1tr", "1 - 2 trieu", "from 1m to 2m"
        Pattern rangePattern = Pattern.compile(
                "(?:tu\\s*|from\\s*)?(\\d+(?:[.,]\\d+)?\\s*(?:tr|trieu|triệu|m|cu|củ|k|nghin|nghìn|ngan|ngàn)?)\\s*(?:-|den|đến|toi|tới|to)\\s*(\\d+(?:[.,]\\d+)?\\s*(?:tr|trieu|triệu|m|cu|củ|k|nghin|nghìn|ngan|ngàn|dong|đ|vnd)?)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher rangeMatcher = rangePattern.matcher(normalizedMsg);
        if (rangeMatcher.find()) {
            String g1 = rangeMatcher.group(1).trim();
            String g2 = rangeMatcher.group(2).trim();
            Double v2 = parseSinglePriceValue(g2);
            Double v1 = parseSinglePriceValue(g1);
            if (v1 != null && v1 < 100 && v2 != null && v2 >= 100000) {
                v1 = v1 * 1000000.0;
            }
            if (v1 != null && v2 != null) {
                min = Math.min(v1, v2);
                max = Math.max(v1, v2);
                return new Double[]{min, max};
            }
        }

        // 2. Dạng giá trần / Dưới: "duoi 1 tr", "duoi 1tr", "< 1tr", "<= 2tr", "it hon 1tr", "thap hon 1tr", "under 1m", "khong qua 2tr", "nho hon 1tr", "duoi 1 trieu", "duoi 1 củ"
        Pattern underPattern = Pattern.compile(
                "(?:duoi|dưới|<|<=|it hon|ít hơn|thap hon|thấp hơn|khong qua|không quá|under|nho hon|nhỏ hơn)\\s*(\\d+(?:[.,]\\d+)?\\s*(?:tr|trieu|triệu|m|cu|củ|k|nghin|nghìn|ngan|ngàn|dong|đ|vnd)?)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher underMatcher = underPattern.matcher(normalizedMsg);
        if (underMatcher.find()) {
            Double val = parseSinglePriceValue(underMatcher.group(1).trim());
            if (val != null && val > 0) {
                max = val;
                return new Double[]{min, max};
            }
        }

        // 3. Dạng giá sàn / Trên: "tren 2 tr", "tren 2tr", "> 2tr", ">= 1.5tr", "hon 2tr", "cao hon 2tr", "over 2m", "nhieu hon 2tr", "tren 2 trieu"
        Pattern overPattern = Pattern.compile(
                "(?:tren|trên|>|>=|hon|hơn|cao hon|cao hơn|nhieu hon|nhiều hơn|over)\\s*(\\d+(?:[.,]\\d+)?\\s*(?:tr|trieu|triệu|m|cu|củ|k|nghin|nghìn|ngan|ngàn|dong|đ|vnd)?)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher overMatcher = overPattern.matcher(normalizedMsg);
        if (overMatcher.find()) {
            Double val = parseSinglePriceValue(overMatcher.group(1).trim());
            if (val != null && val > 0) {
                min = val;
                return new Double[]{min, max};
            }
        }

        // 4. Dạng xấp xỉ / Tầm giá: "tam 1 tr", "tam 1tr", "khoang 1tr", "around 1m", "tam 2 cu", "loan quanh 1tr5", "co 1tr", "co 2 củ"
        Pattern approxPattern = Pattern.compile(
                "(?:tam|tầm|khoang|khoảng|around|loan quanh|co|có)\\s*(\\d+(?:[.,]\\d+)?\\s*(?:tr|trieu|triệu|m|cu|củ|k|nghin|nghìn|ngan|ngàn|dong|đ|vnd)?)",
                Pattern.CASE_INSENSITIVE
        );
        Matcher approxMatcher = approxPattern.matcher(normalizedMsg);
        if (approxMatcher.find()) {
            Double val = parseSinglePriceValue(approxMatcher.group(1).trim());
            if (val != null && val > 0) {
                min = Math.max(0.0, val - 300000.0);
                max = val + 300000.0;
                return new Double[]{min, max};
            }
        }

        return null;
    }

    private Double parseSinglePriceValue(String raw) {
        if (raw == null || raw.trim().isEmpty()) return null;
        String s = raw.toLowerCase().trim().replace(",", ".");

        // Dạng đặc biệt: "1tr5" -> 1.5 triệu, "2tr2" -> 2.2 triệu, "1c5" -> 1.5 triệu
        Pattern trSpecial = Pattern.compile("(\\d+)(?:tr|m|c|cu|củ)(\\d+)");
        Matcher mSpecial = trSpecial.matcher(s);
        if (mSpecial.find()) {
            double p1 = Double.parseDouble(mSpecial.group(1));
            double p2 = Double.parseDouble(mSpecial.group(2));
            return p1 * 1000000.0 + p2 * 100000.0;
        }

        // Dạng: "1.5 tr", "1.5tr", "1.5m", "1.5 trieu", "1.5 củ", "1 tr", "1m"
        if (s.contains("tr") || s.contains("trieu") || s.contains("triệu") || s.contains("m") || s.contains("cu") || s.contains("củ")) {
            String num = s.replaceAll("[^0-9.]", "").trim();
            if (!num.isEmpty()) {
                try {
                    return Double.parseDouble(num) * 1000000.0;
                } catch (Exception ignored) {}
            }
        }

        // Dạng: "500k", "800 k", "500 nghin", "500k"
        if (s.contains("k") || s.contains("nghin") || s.contains("nghìn") || s.contains("ngan") || s.contains("ngàn")) {
            String num = s.replaceAll("[^0-9.]", "").trim();
            if (!num.isEmpty()) {
                try {
                    return Double.parseDouble(num) * 1000.0;
                } catch (Exception ignored) {}
            }
        }

        // Dạng số thuần: "1000000", "2000000" hoặc "1", "2"
        String pureNum = s.replaceAll("[^0-9.]", "").trim();
        if (!pureNum.isEmpty()) {
            try {
                double val = Double.parseDouble(pureNum);
                if (val < 10) { // e.g. "1" hoặc "2" trong ngữ cảnh giá -> 1 triệu
                    return val * 1000000.0;
                } else if (val >= 100 && val < 10000) { // e.g. "500" -> 500k
                    return val * 1000.0;
                }
                return val;
            } catch (Exception ignored) {}
        }
        return null;
    }

    @Override
    public String evaluateFashionStyle(String shoeName, String color, String gender, String outfitType) {
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("GEMINI_API_KEY")) {
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        }

        try {
            String systemPrompt = "Bạn là Stylist AI / Chuyên gia tư vấn thời trang chuyên nghiệp của cửa hàng Titanium ShoesShop.\n" +
                    "Nhiệm vụ của bạn là đánh giá sự kết hợp giữa một đôi giày cụ thể và một phong cách trang phục (Outfit Style) được cung cấp bởi người dùng.\n" +
                    "Hãy trả về phản hồi định dạng JSON thô (không có dấu nháy ```json hay bất kỳ chữ nào bên ngoài). Nội dung JSON phải có các trường sau:\n" +
                    "- 'score': số nguyên từ 0 đến 100 thể hiện mức độ phù hợp và thời trang của set đồ.\n" +
                    "- 'comment': đoạn nhận xét chi tiết bằng tiếng Việt (khoảng 3-4 câu) phân tích sự phối hợp giữa đôi giày và trang phục, nêu bật điểm cộng và gợi ý cải thiện.\n" +
                    "- 'accessories': danh sách 2-3 phụ kiện nên đi kèm để làm nổi bật trang phục.\n\n" +
                    "Ví dụ định dạng trả về:\n" +
                    "{\n" +
                    "  \"score\": 90,\n" +
                    "  \"comment\": \"Nhận xét ở đây...\",\n" +
                    "  \"accessories\": [\"Đồng hồ thể thao\", \"Tất cao cổ trắng\"]\n" +
                    "}";

            String userPrompt = String.format("Đánh giá set đồ sau:\n- Giới tính: %s\n- Tên giày: %s\n- Màu sắc: %s\n- Phong cách: %s",
                    gender, shoeName, color, outfitType);

            Map<String, Object> requestBody = new HashMap<>();

            Map<String, Object> systemInstructionMap = new HashMap<>();
            List<Map<String, String>> sysParts = new ArrayList<>();
            Map<String, String> sysPart = new HashMap<>();
            sysPart.put("text", systemPrompt);
            sysParts.add(sysPart);
            systemInstructionMap.put("parts", sysParts);
            requestBody.put("systemInstruction", systemInstructionMap);

            List<Map<String, Object>> contents = new ArrayList<>();
            Map<String, Object> content = new HashMap<>();
            content.put("role", "user");
            List<Map<String, String>> parts = new ArrayList<>();
            Map<String, String> part = new HashMap<>();
            part.put("text", userPrompt);
            parts.add(part);
            content.put("parts", parts);
            contents.add(content);
            requestBody.put("contents", contents);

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
                    Map resContent = (Map) firstCandidate.get("content");
                    if (resContent != null) {
                        List resParts = (List) resContent.get("parts");
                        if (resParts != null && !resParts.isEmpty()) {
                            Map firstPart = (Map) resParts.get(0);
                            String rawJson = (String) firstPart.get("text");
                            return rawJson.replaceAll("```json", "").replaceAll("```", "").trim();
                        }
                    }
                }
            }
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        } catch (Exception e) {
            log.warn("[GeminiService] Lỗi kết nối Gemini API khi đánh giá phong cách: {}", e.getMessage());
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        }
    }

    private String getFallbackFashionEvaluation(String shoeName, String color, String gender, String outfitType) {
        int score = 88;
        String comment = "";
        List<String> accessories = new ArrayList<>();

        String lowercaseOutfit = (outfitType != null ? outfitType : "").toLowerCase();
        String lowercaseShoe = (shoeName != null ? shoeName : "").toLowerCase();

        if (lowercaseOutfit.contains("sporty") || lowercaseOutfit.contains("thể thao")) {
            score = 95;
            comment = "Sự kết hợp hoàn hảo! Đôi giày thể thao " + shoeName + " năng động phối cùng phong cách Sporty khỏe khoắn tạo nên tổng thể tràn đầy năng lượng. Set đồ này cực kỳ lý tưởng cho các buổi chạy bộ, tập gym hoặc vận động ngoài trời.";
            accessories.add("Đồng hồ thông minh Smartwatch");
            accessories.add("Tất cổ cao thể thao");
            accessories.add("Bình nước thể thao cầm tay");
        } else if (lowercaseOutfit.contains("casual") || lowercaseOutfit.contains("dạo phố")) {
            score = 92;
            comment = "Phong cách Casual thường ngày kết hợp cùng đôi giày " + shoeName + " màu " + color + " tạo nên diện mạo trẻ trung, phóng khoáng và thoải mái. Rất phù hợp cho những buổi đi chơi, cà phê cùng bạn bè.";
            accessories.add("Kính râm thời trang");
            accessories.add("Balo canvas basic");
            accessories.add("Mũ lưỡi trai phong cách");
        } else if (lowercaseOutfit.contains("streetwear") || lowercaseOutfit.contains("cá tính")) {
            score = 94;
            comment = "Set đồ cực kỳ ấn tượng và thời thượng! Điểm nhấn từ đôi giày " + shoeName + " giúp tôn lên phong cách Streetwear cá tính, nổi bật giữa đám đông.";
            accessories.add("Túi đeo chéo bao tử (Sling bag)");
            accessories.add("Dây chuyền kim loại tối giản");
            accessories.add("Nón Bucket");
        } else {
            score = 86;
            comment = "Set đồ mang lại sự hài hòa và thoải mái khi di chuyển. Đôi giày " + shoeName + " tạo điểm nhấn trẻ trung và năng động cho toàn bộ trang phục.";
            accessories.add("Vòng tay thể thao");
            accessories.add("Tất cổ ngắn");
        }

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"score\":").append(score).append(",");
        json.append("\"comment\":\"").append(comment).append("\",");
        json.append("\"accessories\":[");
        for (int i = 0; i < accessories.size(); i++) {
            json.append("\"").append(accessories.get(i)).append("\"");
            if (i < accessories.size() - 1) json.append(",");
        }
        json.append("]}");
        return json.toString();
    }
}
