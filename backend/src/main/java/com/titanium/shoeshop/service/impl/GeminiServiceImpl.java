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
                    "QUY TẮC ĐẶC BIỆT ĐỂ PHẢN HỒI THÔNG MINH (CHỈ CHÈN VÀO CUỐI PHẢN HỒI):\n" +
                    "1. Gợi ý sản phẩm: Nếu bạn khuyên hoặc đề xuất khách hàng nên mua hay xem một hoặc nhiều mẫu giày cụ thể trong danh sách, hãy tự động chèn tag '[RECOMMEND:id1,id2]' ở cuối câu (ví dụ: '[RECOMMEND:1,2]'). Hãy sử dụng ID thực tế từ danh sách sản phẩm bên dưới. Không tự chế ID.\n" +
                    "2. Gợi ý câu hỏi tiếp theo: Để tăng trải nghiệm khách hàng, hãy luôn chèn thêm tag '[SUGGESTIONS:câu hỏi 1|câu hỏi 2|câu hỏi 3]' ở cuối cùng của phản hồi (ví dụ: '[SUGGESTIONS:Giá của Nike Air Max 90?|Shop có size 42 không?|Chính sách bảo hành thế nào?]'). Các câu hỏi gợi ý phải ngắn gọn, liên quan mật thiết tới ngữ cảnh trò chuyện.\n\n" +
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
            
            sb.append("## Sản phẩm (ID: ").append(sp.getId()).append("): ").append(sp.getTenSanPham()).append("\n");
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
            return "Dạ em chào anh/chị " + (customerName != null ? customerName : "khách hàng") + " ạ! Chào mừng anh/chị đến với Titanium ShoesShop (GOFIT). Em là TitaniumBot - Trợ lý ảo AI của shop. Em có thể hỗ trợ gì cho anh/chị hôm nay ạ? 👟\n" +
                    "[SUGGESTIONS:Tìm giày Nike chạy bộ|Tìm giày Adidas|Tư vấn chọn size giày|Giày tập gym tốt]";
        }
        
        String lastMessage = history.get(history.size() - 1).getNoiDungTinNhan().toLowerCase();
        
        // Định nghĩa các tổ hợp kiểm tra nhanh
        boolean isPriceQuery = lastMessage.contains("giá") || lastMessage.contains("gia") || 
                               lastMessage.contains("bao nhiêu") || lastMessage.contains("bao nhieu") || 
                               lastMessage.contains("tiền") || lastMessage.contains("tien") || 
                               lastMessage.contains("nhiêu") || lastMessage.contains("nhieu") || 
                               lastMessage.contains("bn") || lastMessage.contains("bnh");
                               
        boolean isSizeQuery = lastMessage.contains("size") || lastMessage.contains("sz") || 
                              lastMessage.contains("cỡ") || lastMessage.contains("co") || 
                              lastMessage.contains("kích thước") || lastMessage.contains("kich thuoc") ||
                              lastMessage.contains("kích cỡ") || lastMessage.contains("kich co");
                              
        boolean isBuyQuery = lastMessage.contains("mua") || lastMessage.contains("đặt") || 
                             lastMessage.contains("dat") || lastMessage.contains("order") || 
                             lastMessage.contains("od") || lastMessage.contains("lên đơn") || 
                             lastMessage.contains("len don");
                             
        boolean isColorQuery = lastMessage.contains("màu") || lastMessage.contains("mau") || 
                               lastMessage.contains("đen") || lastMessage.contains("den") || 
                               lastMessage.contains("trắng") || lastMessage.contains("trang") || 
                               lastMessage.contains("đỏ") || lastMessage.contains("do") || 
                               lastMessage.contains("xanh") || lastMessage.contains("xám") || lastMessage.contains("xam");

        // --- LẤY DỮ LIỆU THỰC TẾ TỪ DATABASE ---
        List<SanPham> activeProducts = new ArrayList<>();
        try {
            List<SanPham> allProducts = sanPhamRepository.findAll();
            if (allProducts != null) {
                for (SanPham sp : allProducts) {
                    if (sp.getTrangThai() == 1) {
                        activeProducts.add(sp);
                    }
                }
            }
        } catch (Exception e) {
            log.error("[FallbackEngine] Lỗi lấy sản phẩm từ DB: ", e);
        }

        // --- 1. SO SÁNH GIÀY ---
        if (lastMessage.contains("so sánh") || lastMessage.contains("so sanh") || 
            lastMessage.contains("so vs") || (lastMessage.contains("metcon") && lastMessage.contains("nano"))) {
            return "Dạ cả **Nike Metcon 8** và **Reebok Nano X3** đều là ông vua trong phòng tập gym/crossfit ạ:\n" +
                    "- **Reebok Nano X3**: Đế trước linh hoạt dễ chạy ngắn, nhảy hộp, nhưng vẫn vững chãi nâng tạ.\n" +
                    "- **Nike Metcon 8**: Gót cứng tối đa, bám sàn siêu tốt phù hợp squats/deadlifts nặng.\n" +
                    "Anh/chị thường tập trung vào bài tập nào hơn để em tư vấn size ạ? 🏋️\n" +
                    "[RECOMMEND:8,9]\n" +
                    "[SUGGESTIONS:Reebok Nano X3 giá bao nhiêu?|Nike Metcon 8 có màu đen không?|Tư vấn chọn size giày tập]";
        }

        // --- 2. CHI TIẾT SẢN PHẨM KHÁCH HỎI CỤ THỂ ---
        SanPham matchSp = null;
        List<SanPhamChiTiet> matchVariants = null;

        // --- A. PHÂN TÍCH NGỮ CẢNH ĐẠI TỪ THAY THẾ (CONTEXT REFERENCE) ---
        if (history.size() >= 2) {
            boolean hasReferencingWord = lastMessage.contains("nó") || lastMessage.contains("đôi này") || 
                                         lastMessage.contains("đôi đó") || lastMessage.contains("đôi đấy") || 
                                         lastMessage.contains("đôi ấy") || lastMessage.contains("mẫu này") || 
                                         lastMessage.contains("mẫu đó") || lastMessage.contains("mẫu đấy") ||
                                         lastMessage.contains("đôi thứ") || lastMessage.contains("mẫu thứ") ||
                                         lastMessage.contains("giày này") || lastMessage.contains("đầu tiên") ||
                                         lastMessage.contains("đôi đấy") || lastMessage.contains("đôi này");
                                         
            if (hasReferencingWord) {
                // Quét ngược lịch sử tìm context
                for (int i = history.size() - 2; i >= 0; i--) {
                    TinNhanChat prevMsg = history.get(i);
                    if (prevMsg.getLoaiNguoiGui() != null && prevMsg.getLoaiNguoiGui().equals("AI")) {
                        String prevContent = prevMsg.getNoiDungTinNhan();
                        
                        // Parse RECOMMEND tag
                        int recIdx = prevContent.indexOf("[RECOMMEND:");
                        if (recIdx != -1) {
                            int endIdx = prevContent.indexOf("]", recIdx);
                            if (endIdx != -1) {
                                String idsStr = prevContent.substring(recIdx + 11, endIdx).trim();
                                if (!idsStr.isEmpty()) {
                                    String[] ids = idsStr.split(",");
                                    
                                    // Kiểm tra số thứ tự
                                    int targetIdx = -1;
                                    if (lastMessage.contains("thứ hai") || lastMessage.contains("thứ 2") || lastMessage.contains("2")) {
                                        targetIdx = 1;
                                    } else if (lastMessage.contains("thứ ba") || lastMessage.contains("thứ 3") || lastMessage.contains("3")) {
                                        targetIdx = 2;
                                    } else if (lastMessage.contains("thứ tư") || lastMessage.contains("thứ 4") || lastMessage.contains("4")) {
                                        targetIdx = 3;
                                    } else if (lastMessage.contains("thứ nhất") || lastMessage.contains("đầu tiên") || lastMessage.contains("1")) {
                                        targetIdx = 0;
                                    }
                                    
                                    Long matchId = null;
                                    if (targetIdx != -1 && targetIdx < ids.length) {
                                        try {
                                            matchId = Long.parseLong(ids[targetIdx].trim());
                                        } catch (NumberFormatException e) {}
                                    } else if (ids.length == 1) {
                                        // Nếu chỉ có 1 ID được gợi ý trước đó, mặc định chọn ID đó làm context
                                        try {
                                            matchId = Long.parseLong(ids[0].trim());
                                        } catch (NumberFormatException e) {}
                                    }
                                    
                                    if (matchId != null) {
                                        // Tìm sản phẩm trong danh sách active
                                        for (SanPham sp : activeProducts) {
                                            if (sp.getId().equals(matchId)) {
                                                matchSp = sp;
                                                try {
                                                    matchVariants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
                                                } catch (Exception e) {}
                                                break;
                                            }
                                        }
                                        if (matchSp != null) break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (matchSp == null) {
            for (SanPham sp : activeProducts) {
                String ten = sp.getTenSanPham().toLowerCase();
                if ((ten.contains("max 90") && (lastMessage.contains("max 90") || lastMessage.contains("max90"))) ||
                    (ten.contains("pegasus 40") && (lastMessage.contains("pegasus 40") || lastMessage.contains("pegasus40"))) ||
                    (ten.contains("ultraboost") && (lastMessage.contains("ultraboost") || lastMessage.contains("boost 22"))) ||
                    (ten.contains("pureboost") && (lastMessage.contains("pureboost") || lastMessage.contains("pure boost") || lastMessage.contains("boost 23"))) ||
                    (ten.contains("speedcross") && (lastMessage.contains("speedcross") || lastMessage.contains("speed cross"))) ||
                    (ten.contains("nano x3") && (lastMessage.contains("nano x3") || lastMessage.contains("nanox3"))) ||
                    (ten.contains("nano x2") && (lastMessage.contains("nano x2") || lastMessage.contains("nanox2"))) ||
                    (ten.contains("witness 7") && (lastMessage.contains("witness 7") || lastMessage.contains("witness7")))) {
                    matchSp = sp;
                    try {
                        matchVariants = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
                    } catch (Exception e) {
                        log.error("[FallbackEngine] Lỗi lấy biến thể sản phẩm: ", e);
                    }
                    break;
                }
            }
        }

        if (matchSp != null && matchVariants != null && !matchVariants.isEmpty()) {
            double minPrice = Double.MAX_VALUE;
            double maxPrice = 0;
            double originalPrice = 0;
            int totalStock = 0;
            Set<String> sizes = new TreeSet<>();
            Set<String> colors = new LinkedHashSet<>();

            for (SanPhamChiTiet var : matchVariants) {
                totalStock += var.getSoLuongTon();
                if (var.getSoLuongTon() > 0) {
                    sizes.add(String.valueOf(var.getKichCo().getGiaTri()));
                    colors.add(var.getMauSac().getTenMau());
                }
                double priceVal = var.getGiaBan() != null ? var.getGiaBan().doubleValue() : 0.0;
                double listPriceVal = var.getGiaNiemYet() != null ? var.getGiaNiemYet().doubleValue() : priceVal;
                
                if (priceVal < minPrice) {
                    minPrice = priceVal;
                }
                if (priceVal > maxPrice) {
                    maxPrice = priceVal;
                }
                if (listPriceVal > originalPrice) {
                    originalPrice = listPriceVal;
                }
            }
            if (minPrice == Double.MAX_VALUE) minPrice = 0;
            if (originalPrice == 0) originalPrice = minPrice;

            if (isPriceQuery) {
                return "Dạ mẫu **" + matchSp.getTenSanPham() + "** hiện tại shop đang bán với giá ưu đãi cực tốt là **" + String.format("%,.0f₫", minPrice) + "** ạ! (Giá niêm yết: " + String.format("%,.0f₫", originalPrice) + "). Dòng này đi êm chân và phản hồi lực rất tốt. Anh/chị muốn xem size nào không ạ? 🏷️\n" +
                        "[RECOMMEND:" + matchSp.getId() + "]\n" +
                        "[SUGGESTIONS:" + matchSp.getTenSanPham() + " có những size nào?|Xem mẫu khác cùng hãng|Chính sách đổi trả hàng]";
            }

            if (isSizeQuery) {
                if (totalStock == 0) {
                    return "Dạ mẫu **" + matchSp.getTenSanPham() + "** hiện tại tạm hết hàng tại shop rồi ạ. Shop sẽ sớm nhập thêm đợt hàng mới. Anh/chị có muốn tham khảo các mẫu giày thể thao tương tự không ạ? 👟\n" +
                            "[SUGGESTIONS:Giày nào cùng phân khúc đang giảm giá?|Khi nào hàng về lại?|Tìm giày khác]";
                }
                return "Dạ mẫu **" + matchSp.getTenSanPham() + "** hiện sẵn hàng các size: " + String.join(", ", sizes) + " với các màu: " + String.join("/", colors) + " ạ. Anh/chị đi size chân bao nhiêu để em check tồn kho chi tiết nhé! 📏\n" +
                        "[RECOMMEND:" + matchSp.getId() + "]\n" +
                        "[SUGGESTIONS:" + matchSp.getTenSanPham() + " giá bao nhiêu?|Chính sách bảo hành giày chạy|Tìm giày chạy bộ khác]";
            }

            if (isBuyQuery) {
                return "Dạ, em đã ghi nhận yêu cầu đặt hàng của anh/chị cho đôi **" + matchSp.getTenSanPham() + "** ạ.\n" +
                        "Anh/chị vui lòng cung cấp Số điện thoại + Địa chỉ nhận hàng tại đây, nhân viên trực tuyến của shop sẽ tiếp nhận cuộc trò chuyện và lên đơn giao ngay cho anh/chị nhé! 🛒\n" +
                        "[RECOMMEND:" + matchSp.getId() + "]";
            }

            if (isColorQuery) {
                String requestedColor = null;
                if (lastMessage.contains("đen") || lastMessage.contains("den")) requestedColor = "Đen";
                else if (lastMessage.contains("trắng") || lastMessage.contains("trang")) requestedColor = "Trắng";
                else if (lastMessage.contains("đỏ") || lastMessage.contains("do")) requestedColor = "Đỏ";
                else if (lastMessage.contains("xanh")) requestedColor = "Xanh";
                else if (lastMessage.contains("xám") || lastMessage.contains("xam")) requestedColor = "Xám";

                if (requestedColor != null) {
                    boolean hasColor = false;
                    List<String> availableSizes = new ArrayList<>();
                    for (SanPhamChiTiet var : matchVariants) {
                        if (var.getMauSac().getTenMau().equalsIgnoreCase(requestedColor) && var.getSoLuongTon() > 0) {
                            hasColor = true;
                            availableSizes.add(String.valueOf(var.getKichCo().getGiaTri()));
                        }
                    }
                    if (hasColor) {
                        return "Dạ mẫu **" + matchSp.getTenSanPham() + " màu " + requestedColor + "** hiện tại shop đang sẵn hàng với các size: " + String.join(", ", availableSizes) + " ạ. Anh/chị đi size chân bao nhiêu để em check kho chi tiết nhé! 🎨\n" +
                                "[RECOMMEND:" + matchSp.getId() + "]\n" +
                                "[SUGGESTIONS:Lên đơn cho tôi đôi này|Xem mẫu khác cùng hãng|Chính sách đổi trả hàng]";
                    } else {
                        return "Dạ mẫu **" + matchSp.getTenSanPham() + "** hiện tại không có màu " + requestedColor + " hoặc đã tạm hết hàng màu này rồi ạ. Mẫu này shop đang sẵn các màu: " + String.join(", ", colors) + ". Anh/chị có muốn tham khảo các màu này không ạ? 👟\n" +
                                "[RECOMMEND:" + matchSp.getId() + "]\n" +
                                "[SUGGESTIONS:" + matchSp.getTenSanPham() + " giá bao nhiêu?|Xem mẫu khác cùng hãng]";
                    }
                }
            }

            // Mặc định trả về thông tin chi tiết
            return "Dạ mẫu **" + matchSp.getTenSanPham() + "** thuộc dòng " + matchSp.getDanhMuc().getTenDanhMuc() + " của hãng " + matchSp.getThuongHieu().getTenThuongHieu() + " ạ.\n" +
                    "- Chất liệu: " + matchSp.getChatLieu().getTenChatLieu() + "\n" +
                    "- Đế giày: " + matchSp.getDeGiay().getTenDeGiay() + "\n" +
                    "- Cổ giày: " + matchSp.getCoGiay().getTenCoGiay() + "\n" +
                    "- Đặc điểm: " + (matchSp.getMoTaChiTiet() != null ? matchSp.getMoTaChiTiet() : "Thiết kế thể thao năng động, êm chân.") + "\n" +
                    "- Giá bán: **" + String.format("%,.0f₫", minPrice) + "**\n" +
                    "Anh/chị cần xem size nào để em check kho mẫu này cho mình nhé! 👟\n" +
                    "[RECOMMEND:" + matchSp.getId() + "]\n" +
                    "[SUGGESTIONS:" + matchSp.getTenSanPham() + " giá bao nhiêu?|" + matchSp.getTenSanPham() + " có những size nào?|Chính sách đổi trả]";
        }

        // --- 3. ĐỒNG THỜI CHỨA THƯƠNG HIỆU + GIÁ/SIZE ---
        String brandName = null;
        if (lastMessage.contains("nike")) brandName = "nike";
        else if (lastMessage.contains("adidas")) brandName = "adidas";
        else if (lastMessage.contains("salomon")) brandName = "salomon";
        else if (lastMessage.contains("reebok")) brandName = "reebok";

        if (brandName != null) {
            List<SanPham> brandProducts = new ArrayList<>();
            List<Long> recommendIds = new ArrayList<>();
            
            if (brandName.equals("nike")) {
                recommendIds.add(1L);  // Nike Air Max 90
                recommendIds.add(10L); // Nike Pegasus 40
                recommendIds.add(8L);  // Nike Metcon 8
                recommendIds.add(15L); // Nike LeBron Witness 7
                
                // Add to brandProducts in that order
                for (Long id : recommendIds) {
                    for (SanPham sp : activeProducts) {
                        if (sp.getId().equals(id)) {
                            brandProducts.add(sp);
                            break;
                        }
                    }
                }
            } else if (brandName.equals("adidas")) {
                recommendIds.add(2L);  // Ultraboost 22
                recommendIds.add(11L); // Pureboost 23
                for (Long id : recommendIds) {
                    for (SanPham sp : activeProducts) {
                        if (sp.getId().equals(id)) {
                            brandProducts.add(sp);
                            break;
                        }
                    }
                }
            } else {
                for (SanPham sp : activeProducts) {
                    if (sp.getThuongHieu().getTenThuongHieu().toLowerCase().contains(brandName)) {
                        brandProducts.add(sp);
                        if (recommendIds.size() < 4) {
                            recommendIds.add(sp.getId());
                        }
                    }
                }
            }

            String recommendStr = recommendIds.toString().replace("[", "").replace("]", "").replace(" ", "");

            if (isPriceQuery) {
                StringBuilder sb = new StringBuilder("Dạ các mẫu giày " + brandName.substring(0, 1).toUpperCase() + brandName.substring(1) + " tại shop hiện có giá ưu đãi rất tốt:\n");
                for (SanPham sp : brandProducts) {
                    try {
                        List<SanPhamChiTiet> vars = sanPhamChiTietRepository.findBySanPhamId(sp.getId());
                        double minP = Double.MAX_VALUE;
                        for (SanPhamChiTiet v : vars) {
                            double priceVal = v.getGiaBan() != null ? v.getGiaBan().doubleValue() : 0.0;
                            if (priceVal < minP) minP = priceVal;
                        }
                        if (minP != Double.MAX_VALUE) {
                            sb.append("- **").append(sp.getTenSanPham()).append("**: **").append(String.format("%,.0f₫", minP)).append("**\n");
                        }
                    } catch (Exception e) {}
                }
                sb.append("Anh/chị ưng ý mẫu nào để em báo size chi tiết ạ? 🏷️\n");
                sb.append("[RECOMMEND:").append(recommendStr).append("]\n");
                sb.append("[SUGGESTIONS:Tư vấn chọn size giày ").append(brandName.substring(0, 1).toUpperCase()).append(brandName.substring(1)).append("|Xem mẫu hãng khác|Tìm giày chạy bộ]");
                return sb.toString();
            }

            if (isSizeQuery) {
                StringBuilder sb = new StringBuilder("Dạ form giày " + brandName.substring(0, 1).toUpperCase() + brandName.substring(1) + " ôm chân thể thao, anh/chị nên tăng lên 0.5 size so với giày da bình thường.\n");
                sb.append("Shop sẵn đủ các size từ 38 đến 43 cho hầu hết các mẫu hot:\n");
                for (SanPham sp : brandProducts) {
                    sb.append("- **").append(sp.getTenSanPham()).append("**: Sneaker thể thao chính hãng.\n");
                }
                sb.append("Anh/chị đi size mấy thường ngày để em check kho mẫu ").append(brandName.substring(0, 1).toUpperCase()).append(brandName.substring(1)).append(" cho mình nhé! 📏\n");
                sb.append("[RECOMMEND:").append(recommendStr).append("]\n");
                sb.append("[SUGGESTIONS:Chân dài 25cm đi size mấy?|Giày nào đang giảm giá nhiều nhất?|Tìm giày Adidas chạy bộ]");
                return sb.toString();
            }
        }

        // --- 4. TÌM THEO TÌNH HUỐNG/THƯƠNG HIỆU CƠ BẢN ---
        if (lastMessage.contains("nike")) {
            return "Dạ shop đang có sẵn các mẫu giày Nike chạy bộ & tập luyện cực hot như:\n" +
                    "- **Nike Air Max 90**: Giày sneaker huyền thoại với đệm khí êm ái.\n" +
                    "- **Nike Air Zoom Pegasus 40**: Dòng chạy bộ quốc dân nâng đỡ cực tốt.\n" +
                    "- **Nike Metcon 8**: Vua tập luyện Crossfit, Gym nặng.\n" +
                    "- **Nike LeBron Witness 7**: Giày bóng rổ cao cổ ôm chân.\n" +
                    "Anh/chị đang quan tâm đến dòng nào để em tư vấn size và giá bán chi tiết ạ? 👟\n" +
                    "[RECOMMEND:1,10,8,15]\n" +
                    "[SUGGESTIONS:Nike Air Max 90 giá bao nhiêu?|Nike Pegasus 40 có màu đen không?|Tư vấn chọn size giày Nike]";
        }
        
        if (lastMessage.contains("adidas")) {
            return "Dạ shop đang sẵn hàng các dòng giày Adidas chính hãng chạy bộ cực êm chân:\n" +
                    "- **Adidas Ultraboost 22**: Đệm Boost dày dặn, hỗ trợ phản hồi lực tuyệt vời.\n" +
                    "- **Adidas Pureboost 23**: Êm ái, năng động cho chạy bộ hằng ngày.\n" +
                    "Anh/chị muốn xem size nào cho hai mẫu này ạ? 👟\n" +
                    "[RECOMMEND:2,11]\n" +
                    "[SUGGESTIONS:Adidas Ultraboost 22 có những size nào?|Adidas Pureboost 23 giá bao nhiêu?|Tư vấn chọn size giày Adidas]";
        }
        
        if (lastMessage.contains("salomon") || lastMessage.contains("trail") || 
            lastMessage.contains("leo núi") || lastMessage.contains("leo nui")) {
            return "Dạ nếu anh/chị đam mê chạy trail địa hình hoặc leo núi thì shop khuyên dùng dòng Salomon:\n" +
                    "- **Salomon Speedcross 6**: Bám địa hình đất bùn siêu tốt, ôm sát chân.\n" +
                    "- **Salomon Wildcross**: Thích hợp chạy trên các cung đường gồ ghề phức tạp.\n" +
                    "- **Nike Pegasus Trail 4 (GORE-TEX)**: Bản chống thấm nước nhẹ phù hợp thời tiết mưa gió.\n" +
                    "Anh/chị cần xem size nào ạ? ⛰️\n" +
                    "[RECOMMEND:7,13,12]\n" +
                    "[SUGGESTIONS:Salomon Speedcross 6 giá bao nhiêu?|Giày GORE-TEX chống nước thế nào?|Tìm giày leo núi khác]";
        }
        
        if (lastMessage.contains("reebok") || lastMessage.contains("gym") || lastMessage.contains("tập gym") || 
            lastMessage.contains("tap luyen") || lastMessage.contains("tập luyện")) {
            return "Dạ để tập gym, nâng tạ hoặc tập nặng cường độ cao (Crossfit), shop khuyên dùng dòng Reebok Nano chuyên dụng:\n" +
                    "- **Reebok Nano X2 & Nano X3**: Đế phẳng, cứng cáp giúp giữ thăng bằng tối ưu khi squats/deadlifts nhưng vẫn linh hoạt khi chạy ngắn.\n" +
                    "- **Nike Metcon 8**: Bản đế phẳng siêu bám hỗ trợ tập nặng cực tốt.\n" +
                    "Anh/chị đi size chân bao nhiêu để em check kho mẫu này ạ? 🏋️\n" +
                    "[RECOMMEND:9,14,8]\n" +
                    "[SUGGESTIONS:Reebok Nano X3 giá bao nhiêu?|Reebok Nano X2 có size 41 không?|So sánh Reebok Nano và Nike Metcon]";
        }

        // --- 5. TƯ VẤN SIZE THEO CHIỀU DÀI CHÂN ---
        if (lastMessage.contains("24cm") || lastMessage.contains("24.5cm")) {
            return "Dạ chân dài 24cm - 24.5cm tương đương **size 39** đối với giày chạy bộ nam ạ. Đối với giày Nike hoặc Adidas chạy bộ thì đi size 39 là rất ôm chân thoải mái. Shop đang sẵn nhiều mẫu size 39. Anh/chị muốn thử Nike hay Adidas ạ? 📏\n" +
                    "[SUGGESTIONS:Nike Air Max 90 có size 39 không?|Adidas Ultraboost 22 có size 39 không?|Tìm giày Adidas chạy bộ]";
        }
        if (lastMessage.contains("25cm") || lastMessage.contains("25.5cm") || lastMessage.contains("chân dài 25")) {
            return "Dạ chân dài 25cm - 25.5cm tương đương **size 40 hoặc 41** tùy form giày ạ. Giày thể thao thông thường khuyên đi size 40.5 hoặc 41 để thoải mái các đầu ngón chân khi chạy. Shop đang sẵn rất nhiều mẫu size 40 và 41. Anh/chị muốn xem hiệu nào ạ? 📏\n" +
                    "[SUGGESTIONS:Nike Pegasus 40 có size 41 không?|Nike Air Max 90 có size 40 không?|Tìm giày Adidas chạy bộ]";
        }
        if (lastMessage.contains("26cm") || lastMessage.contains("26.5cm")) {
            return "Dạ chân dài 26cm - 26.5cm tương đương **size 42** đối với hầu hết các hãng thể thao Nike/Adidas. Anh/chị đi size 42 là chuẩn ôm chân nhất. Shop đang có sẵn hầu hết các mẫu hot size 42. Anh/chị cần em hỗ trợ xem đôi nào cụ thể ạ? 📏\n" +
            "[SUGGESTIONS:Nike Air Max 90 có size 42 không?|Adidas Ultraboost 22 có size 42 không?|Reebok Nano X3 có size 42 không?]";
        }
        if (lastMessage.contains("27cm") || lastMessage.contains("27.5cm")) {
            return "Dạ chân dài 27cm - 27.5cm tương đương **size 43 hoặc 44** ạ. Dòng giày chạy bộ nam thì size 43 là phù hợp và thoải mái nhất khi di chuyển liên tục. Hiện shop sẵn size 43 cho các mẫu Nike Pegasus 40 và Reebok Nano. Anh/chị muốn xem đôi nào ạ? 📏\n" +
                    "[SUGGESTIONS:Nike Pegasus 40 có size 43 không?|Reebok Nano X3 có size 43 không?|Tư vấn chọn size giày Nike]";
        }
        
        if (isSizeQuery) {
            return "Dạ hiện tại shop đang sẵn các size từ 38 đến 43 cho hầu hết các mẫu giày thể thao nam nữ.\n" +
                    "Thông thường dòng Nike và Adidas chạy bộ anh/chị nên đi tăng lên 0.5 đến 1 size so với giày da để thoải mái ngón chân. Anh/chị đi size bình thường là bao nhiêu để em gợi ý chuẩn nhất ạ? 📏\n" +
                    "[SUGGESTIONS:Chân dài 25cm đi size mấy?|Nike Air Max 90 có size 42 không?|Chính sách đổi trả size của shop]";
        }
        
        // --- 6. GIÁ CẢ & KHUYẾN MÃI ---
        if (isPriceQuery) {
            return "Dạ, các mẫu giày chạy bộ của shop hiện có mức giá dao động từ **1,800,000₫ đến 3,900,000₫** tùy dòng sản phẩm và đang có chương trình giảm giá mùa hè lên tới 15%! \n" +
                    "Anh/chị có thể cho em biết tên mẫu giày muốn mua để em báo giá chính xác kèm ưu đãi hiện tại nhé! 🏷️\n" +
                    "[RECOMMEND:1,2,9]\n" +
                    "[SUGGESTIONS:Giày nào đang giảm giá nhiều nhất?|Có voucher giảm giá nào không?|Giá Nike Air Max 90]";
        }
        
        // --- 7. MUA HÀNG & CHÍNH SÁCH ---
        if (isBuyQuery) {
            return "Dạ, anh/chị có thể chọn đôi giày ưng ý, thêm vào Giỏ hàng và tiến hành thanh toán trực tiếp trên website rất nhanh chóng ạ!\n" +
                    "Hoặc anh/chị có thể báo mẫu giày + size + địa chỉ tại đây, nhân viên hỗ trợ của shop sẽ tiếp nhận lên đơn trực tiếp cho anh/chị ngay nhé! 🛒\n" +
                    "[SUGGESTIONS:Hướng dẫn thanh toán trực tuyến|Phí ship toàn quốc là bao nhiêu?|Thời gian giao hàng mất bao lâu?]";
        }
        if (lastMessage.contains("đổi trả") || lastMessage.contains("doi tra") || 
            lastMessage.contains("bảo hành") || lastMessage.contains("bao hanh")) {
            return "Dạ shop áp dụng chính sách **đổi trả hàng miễn phí trong vòng 30 ngày** nếu không vừa size hoặc có lỗi từ nhà sản xuất (giày phải còn nguyên tem mác chưa qua sử dụng).\n" +
                    "Đồng thời tất cả giày chính hãng tại shop đều được **bảo hành keo chỉ 2 năm** ạ. Anh/chị hoàn toàn yên tâm mua sắm nhé! 🛡️\n" +
                    "[SUGGESTIONS:Phí ship toàn quốc là bao nhiêu?|Có được kiểm tra hàng trước khi nhận không?|Tìm giày Nike chạy bộ]";
        }
        if (lastMessage.contains("ship") || lastMessage.contains("giao hàng") || 
            lastMessage.contains("vận chuyển") || lastMessage.contains("giao hang") || lastMessage.contains("van chuyen")) {
            return "Dạ shop **miễn phí vận chuyển toàn quốc cho đơn hàng từ 500,000₫** ạ! Đơn hàng dưới 500k có phí ship đồng giá 30,000₫.\n" +
                    "Thời gian giao hàng nội thành Hà Nội là 1-2 ngày, các tỉnh thành khác khoảng 2-4 ngày làm việc. Anh/chị có thể kiểm tra hàng thoải mái trước khi thanh toán (COD) ạ! 📦\n" +
                    "[SUGGESTIONS:Có được kiểm tra hàng trước khi nhận không?|Chính sách đổi trả hàng|Tìm giày Nike chạy bộ]";
        }
        if (lastMessage.contains("kiểm tra hàng") || lastMessage.contains("kiem tra hang") || 
            lastMessage.contains("xem hàng") || lastMessage.contains("xem hang") || lastMessage.contains("coi hang")) {
            return "Dạ có chứ ạ! Khi shipper giao hàng tới, anh/chị được quyền **mở hộp kiểm tra giày và đi thử vừa chân mới cần thanh toán** tiền cho shipper ạ. \n" +
                    "Nếu không vừa size hoặc không đúng mẫu, anh/chị cứ gửi lại luôn cho shipper mà không mất bất kỳ chi phí nào nhé! 📦\n" +
                    "[SUGGESTIONS:Phí ship toàn quốc là bao nhiêu?|Chính sách đổi trả hàng|Tìm giày Nike chạy bộ]";
        }

        return "Dạ em ghi nhận câu hỏi của anh/chị. TitaniumBot có thể giúp anh/chị tìm hiểu thông tin giày Nike, Adidas, Salomon, Reebok (về size số, màu sắc, giá bán & tồn kho).\n" +
                "Anh/chị có muốn tư vấn chi tiết về mẫu giày thể thao nào cụ thể không hoặc độ dài chân của mình để em gợi ý size chuẩn nhất nhé! 👟\n" +
                "[RECOMMEND:1,2,7,9]\n" +
                "[SUGGESTIONS:Tìm giày Nike|Tìm giày Adidas|Tư vấn size giày|Chính sách đổi trả]";
    }

    @Override
    public String evaluateFashionStyle(String shoeName, String color, String gender, String outfitType) {
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("GEMINI_API_KEY")) {
            log.info("[GeminiService] API Key chưa được cấu hình. Sử dụng hệ thống đánh giá thời trang giả lập (Fallback).");
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        }

        try {
            String systemPrompt = "Bạn là một Stylist AI / Chuyên gia tư vấn thời trang chuyên nghiệp của cửa hàng Titanium ShoesShop.\n" +
                    "Nhiệm vụ của bạn là đánh giá sự kết hợp giữa một đôi giày cụ thể và một phong cách trang phục (Outfit Style) được cung cấp bởi người dùng.\n" +
                    "Hãy trả về phản hồi định dạng JSON thô (không có dấu nháy ```json hay bất kỳ chữ nào bên ngoài). Nội dung JSON phải có các trường sau:\n" +
                    "- 'score': số nguyên từ 0 đến 100 thể hiện mức độ phù hợp và thời trang của set đồ.\n" +
                    "- 'comment': đoạn nhận xét chi tiết bằng tiếng Việt (khoảng 3-4 câu) phân tích sự phối hợp giữa đôi giày và trang phục, nêu bật điểm cộng và gợi ý cải thiện.\n" +
                    "- 'accessories': danh sách 2-3 phụ kiện nên đi kèm để làm nổi bật trang phục (ví dụ: kính râm thể thao, tất cao cổ trắng, đồng hồ thể thao...).\n\n" +
                    "Ví dụ định dạng trả về:\n" +
                    "{\n" +
                    "  \"score\": 90,\n" +
                    "  \"comment\": \"Nhận xét ở đây...\",\n" +
                    "  \"accessories\": [\"Phụ kiện 1\", \"Phụ kiện 2\"]\n" +
                    "}";

            String userPrompt = String.format("Đánh giá set đồ sau:\n" +
                    "- Giới tính mô hình: %s\n" +
                    "- Tên giày: %s\n" +
                    "- Màu sắc giày: %s\n" +
                    "- Phong cách trang phục (Outfit): %s",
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
                            rawJson = rawJson.replaceAll("```json", "").replaceAll("```", "").trim();
                            return rawJson;
                        }
                    }
                }
            }
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        } catch (Exception e) {
            log.error("[GeminiService] Lỗi kết nối Gemini API khi đánh giá thời trang: ", e);
            return getFallbackFashionEvaluation(shoeName, color, gender, outfitType);
        }
    }

    private String getFallbackFashionEvaluation(String shoeName, String color, String gender, String outfitType) {
        int score = 85;
        String comment = "";
        List<String> accessories = new ArrayList<>();

        String lowercaseOutfit = outfitType.toLowerCase();
        String lowercaseShoe = shoeName.toLowerCase();

        if (lowercaseOutfit.contains("sporty")) {
            if (lowercaseShoe.contains("air max") || lowercaseShoe.contains("pegasus") || lowercaseShoe.contains("ultraboost") || lowercaseShoe.contains("pureboost") || lowercaseShoe.contains("run")) {
                score = 95;
                comment = "Sự kết hợp tuyệt vời! Giày thể thao năng động phối cùng bộ đồ Sporty khỏe khoắn tạo nên một tổng thể vô cùng hài hòa. Set đồ này lý tưởng cho các buổi chạy bộ, tập gym hoặc đi dạo phố năng động hàng ngày.";
            } else {
                score = 80;
                comment = "Sự phối hợp khá ổn. Đôi giày thể thao này mang lại cảm giác êm chân khi diện với bộ đồ Sporty. Hãy thử phối thêm tất cao cổ thể thao để tạo thêm điểm nhấn phong cách nhé.";
            }
            accessories.add("Đồng hồ thông minh Smartwatch");
            accessories.add("Tất cổ cao màu trắng");
            accessories.add("Bình nước thể thao");
        } else if (lowercaseOutfit.contains("casual")) {
            score = 90;
            comment = String.format("Bộ trang phục Casual thường ngày phối cùng đôi giày %s màu %s tạo nên phong cách tối giản nhưng trẻ trung và phóng khoáng. Một set đồ thoải mái, cực kỳ phù hợp cho những buổi đi chơi, cà phê cùng bạn bè.", shoeName, color);
            accessories.add("Kính râm thời trang");
            accessories.add("Balo canvas basic");
            accessories.add("Mũ lưỡi trai trơn");
        } else if (lowercaseOutfit.contains("streetwear")) {
            if (lowercaseShoe.contains("salomon") || lowercaseShoe.contains("metcon") || lowercaseShoe.contains("max 90") || lowercaseShoe.contains("witness")) {
                score = 95;
                comment = String.format("Set đồ cực kỳ 'chất'! Phong cách Streetwear bụi bặm, phá cách kết hợp cùng đôi giày %s cá tính tạo hiệu ứng thị giác rất mạnh mẽ. Bạn sẽ trông vô cùng nổi bật khi xuống phố.", shoeName);
            } else {
                score = 85;
                comment = "Phối đồ rất cá tính. Phong cách Streetwear hầm hố đi kèm đôi giày êm ái này mang lại sự thoải mái khi di chuyển. Bạn nên mặc áo hoodie hoặc quần cargo tối màu để set đồ ngầu hơn.";
            }
            accessories.add("Dây chuyền xích kim loại");
            accessories.add("Túi đeo chéo bao tử (Sling bag)");
            accessories.add("Nón Bucket");
        } else if (lowercaseOutfit.contains("office") || lowercaseOutfit.contains("formal")) {
            if (lowercaseShoe.contains("stan smith") || color.toLowerCase().contains("trắng") || color.toLowerCase().contains("đen") || color.toLowerCase().contains("xám")) {
                score = 88;
                comment = "Sự kết hợp phá cách thú vị! Đi giày thể thao tối giản cùng quần âu sơ mi tạo nên diện mạo lịch lãm nhưng vẫn trẻ trung, năng động. Cực kỳ thích hợp cho môi trường văn phòng sáng tạo.";
            } else {
                score = 75;
                comment = "Phối đồ tạm ổn nhưng màu sắc giày hơi nổi bật so với bộ đồ công sở lịch sự. Bạn nên chọn đôi giày có tông màu trung tính như đen hoặc trắng tinh khôi để set đồ trang trọng hơn.";
            }
            accessories.add("Đồng hồ dây da classic");
            accessories.add("Túi xách công sở da");
            accessories.add("Thắt lưng da tối giản");
        } else {
            comment = "Set đồ mang lại cảm giác thoải mái và năng động. Màu sắc giày phối khá ăn ý với trang phục. Bạn có thể tự tin diện bộ đồ này ra đường!";
            accessories.add("Vòng đeo tay thời trang");
            accessories.add("Tất cổ ngắn");
        }

        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"score\":").append(score).append(",");
        json.append("\"comment\":\"").append(comment).append("\",");
        json.append("\"accessories\":[");
        for (int i = 0; i < accessories.size(); i++) {
            json.append("\"").append(accessories.get(i)).append("\"");
            if (i < accessories.size() - 1) {
                json.append(",");
            }
        }
        json.append("]");
        json.append("}");

        return json.toString();
    }
}
