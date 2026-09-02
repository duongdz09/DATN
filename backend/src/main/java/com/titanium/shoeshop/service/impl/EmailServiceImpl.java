package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.entity.HoaDon;
import com.titanium.shoeshop.entity.HoaDonChiTiet;
import com.titanium.shoeshop.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private com.titanium.shoeshop.repository.HoaDonRepository hoaDonRepository;

    private static final String SENDER_NAME = "ShoesShop Gofit";

    @Value("${spring.mail.username:tqqthptgt2021@gmail.com}")
    private String fromEmail;

    private String formatPrice(BigDecimal val) {
        if (val == null) return "0 đ";
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return currencyFormat.format(val);
    }

    private String getStatusText(Integer status) {
        if (status == null) return "Chưa rõ";
        switch (status) {
            case 0: return "Chờ xác nhận";
            case 1: return "Chờ giao hàng (Đang đóng gói)";
            case 2: return "Đang giao hàng";
            case 3: return "Đã giao hàng thành công";
            case 4: return "Đã hủy";
            case 5: return "Giao hàng thất bại / Khách không nhận";
            default: return "Không rõ";
        }
    }

    private String getStatusBadgeColor(Integer status) {
        if (status == null) return "#6b7280";
        switch (status) {
            case 0: return "#f59e0b"; // Amber / Orange
            case 1: return "#3b82f6"; // Blue
            case 2: return "#8b5cf6"; // Purple
            case 3: return "#10b981"; // Green
            case 4: return "#ef4444"; // Red
            case 5: return "#dc2626"; // Dark Red
            default: return "#6b7280";
        }
    }

    private String getRecipientEmail(HoaDon order) {
        if (order.getEmail() != null && !order.getEmail().trim().isEmpty()) {
            return order.getEmail().trim();
        }
        if (order.getKhachHang() != null && order.getKhachHang().getEmail() != null && !order.getKhachHang().getEmail().trim().isEmpty()) {
            return order.getKhachHang().getEmail().trim();
        }
        return null;
    }

    @Override
    @org.springframework.scheduling.annotation.Async
    @Transactional(readOnly = true)
    public void sendOrderConfirmationEmail(HoaDon orderParam) {
        if (orderParam == null) return;
        HoaDon order = (orderParam.getId() != null) ? hoaDonRepository.findByIdWithDetails(orderParam.getId()).orElse(orderParam) : orderParam;
        String toEmail = getRecipientEmail(order);
        if (toEmail == null) {
            log.info("Đơn hàng {} không có email khách hàng để gửi thông báo xác nhận.", order.getMaHoaDon());
            return;
        }

        log.info("[ASYNC EMAIL] Bắt đầu gửi email xác nhận đặt hàng đơn #{} tới {}", order.getMaHoaDon(), toEmail);

        try {
            if (mailSender == null) {
                log.warn("JavaMailSender chưa được cấu hình. In thông tin email xác nhận đơn #{} ra console:", order.getMaHoaDon());
                printEmailConsole(order, "XÁC NHẬN ĐẶT HÀNG THÀNH CÔNG");
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, SENDER_NAME);
            helper.setTo(toEmail);
            helper.setSubject("Đặt hàng thành công - Đơn hàng #" + order.getMaHoaDon());

            String htmlContent = buildOrderEmailContent(order, "ĐẶT HÀNG THÀNH CÔNG", 
                "Cảm ơn bạn đã lựa chọn <b>ShoesShop Gofit</b>! Đơn hàng của bạn đã được hệ thống tiếp nhận và đang chờ nhân viên xác nhận.");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("[ASYNC EMAIL] Gửi email xác nhận thành công cho đơn hàng #{}", order.getMaHoaDon());
        } catch (Exception e) {
            log.error("Lỗi khi gửi email xác nhận đặt hàng cho đơn #" + order.getMaHoaDon(), e);
        }
    }

    @Override
    @org.springframework.scheduling.annotation.Async
    @Transactional(readOnly = true)
    public void sendOrderStatusUpdateEmail(HoaDon orderParam, Integer oldStatus, Integer newStatus) {
        if (orderParam == null) return;
        HoaDon order = (orderParam.getId() != null) ? hoaDonRepository.findByIdWithDetails(orderParam.getId()).orElse(orderParam) : orderParam;
        String toEmail = getRecipientEmail(order);
        if (toEmail == null) {
            log.info("Đơn hàng {} không có email khách hàng để gửi thông báo cập nhật trạng thái.", order.getMaHoaDon());
            return;
        }

        log.info("[ASYNC EMAIL] Bắt đầu gửi email cập nhật trạng thái đơn #{} ({}) tới {}", 
            order.getMaHoaDon(), getStatusText(newStatus), toEmail);

        try {
            if (mailSender == null) {
                log.warn("JavaMailSender chưa được cấu hình. In thông tin cập nhật trạng thái đơn #{} ra console:", order.getMaHoaDon());
                printEmailConsole(order, "CẬP NHẬT TRẠNG THÁI: " + getStatusText(newStatus).toUpperCase());
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, SENDER_NAME);
            helper.setTo(toEmail);
            helper.setSubject("Cập nhật đơn hàng #" + order.getMaHoaDon() + " - " + getStatusText(newStatus));

            String messageDescription = String.format("Trạng thái đơn hàng của bạn đã được cập nhật sang: <b style='color: %s;'>%s</b>.", 
                getStatusBadgeColor(newStatus), getStatusText(newStatus));
            
            if (newStatus == 1) {
                messageDescription += "<br/>Đơn hàng của bạn đã được người bán xác nhận và đang tiến hành đóng gói để giao tới đơn vị vận chuyển.";
            } else if (newStatus == 2) {
                messageDescription += "<br/>Đơn hàng đang trên đường giao tới địa chỉ của bạn. Vui lòng chú ý điện thoại để nhận hàng từ nhân viên giao hàng.";
            } else if (newStatus == 3) {
                messageDescription += "<br/>Cảm ơn bạn đã đồng hành cùng ShoesShop Gofit! Đơn hàng đã được giao thành công. Vui lòng kiểm tra kỹ sản phẩm và liên hệ lại với chúng tôi nếu cần hỗ trợ nhé.";
            } else if (newStatus == 4) {
                messageDescription += "<br/>Rất tiếc, đơn hàng của bạn đã bị hủy trên hệ thống. Nếu có thắc mắc, vui lòng liên hệ hotline CSKH để được trợ giúp.";
            } else if (newStatus == 5) {
                messageDescription += "<br/>Đơn hàng giao không thành công (khách từ chối nhận hoặc không liên lạc được). Toàn bộ sản phẩm đã được chuyển hoàn lại kho của hệ thống.";
            }

            String htmlContent = buildOrderEmailContent(order, "CẬP NHẬT ĐƠN HÀNG #" + order.getMaHoaDon(), messageDescription);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("[ASYNC EMAIL] Gửi email cập nhật trạng thái thành công cho đơn hàng #{}", order.getMaHoaDon());
        } catch (Exception e) {
            log.error("Lỗi khi gửi email cập nhật trạng thái cho đơn #" + order.getMaHoaDon(), e);
        }
    }

    private String getVariantDescription(HoaDonChiTiet item) {
        if (item == null || item.getSanPhamChiTiet() == null) return "Size: - | Màu: -";
        try {
            Integer size = 0;
            String color = "-";
            if (item.getSanPhamChiTiet().getKichCo() != null) {
                size = item.getSanPhamChiTiet().getKichCo().getGiaTri();
            }
            if (item.getSanPhamChiTiet().getMauSac() != null) {
                color = item.getSanPhamChiTiet().getMauSac().getTenMau();
            }
            return String.format("Size: %s | Màu: %s", size != null && size > 0 ? size : "-", color != null ? color : "-");
        } catch (Exception e) {
            return "Size: - | Màu: -";
        }
    }

    private String getProductName(HoaDonChiTiet item) {
        if (item == null || item.getSanPhamChiTiet() == null) return "Sản phẩm";
        try {
            if (item.getSanPhamChiTiet().getSanPham() != null && item.getSanPhamChiTiet().getSanPham().getTenSanPham() != null) {
                return item.getSanPhamChiTiet().getSanPham().getTenSanPham();
            }
        } catch (Exception e) {
            // ignore
        }
        return "Sản phẩm";
    }

    private String buildOrderEmailContent(HoaDon order, String title, String description) {
        StringBuilder itemsHtml = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        if (order.getChiTietHoaDons() != null) {
            for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
                BigDecimal subtotal = item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong()));
                String variantDesc = getVariantDescription(item);
                String productName = getProductName(item);

                itemsHtml.append(String.format(
                    "<tr>" +
                    "  <td style='padding: 12px 10px; border-bottom: 1px solid #f3f4f6;'><b>%s</b><br/><small style='color: #6b7280;'>%s</small></td>" +
                    "  <td style='padding: 12px 10px; text-align: center; border-bottom: 1px solid #f3f4f6;'>%d</td>" +
                    "  <td style='padding: 12px 10px; text-align: right; border-bottom: 1px solid #f3f4f6;'>%s</td>" +
                    "  <td style='padding: 12px 10px; text-align: right; border-bottom: 1px solid #f3f4f6; font-weight: bold;'>%s</td>" +
                    "</tr>",
                    productName,
                    variantDesc,
                    item.getSoLuong(),
                    formatPrice(item.getDonGia()),
                    formatPrice(subtotal)
                ));
            }
        }

        BigDecimal originalTotal = BigDecimal.ZERO;
        if (order.getChiTietHoaDons() != null) {
            for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
                BigDecimal variantPrice = (item.getSanPhamChiTiet() != null && item.getSanPhamChiTiet().getGiaNiemYet() != null) ? 
                    item.getSanPhamChiTiet().getGiaNiemYet() : item.getDonGia();
                originalTotal = originalTotal.add(variantPrice.multiply(BigDecimal.valueOf(item.getSoLuong())));
            }
        }

        BigDecimal promoDiscount = originalTotal.subtract(
            order.getChiTietHoaDons() != null ? order.getChiTietHoaDons().stream()
                .map(i -> i.getDonGia().multiply(BigDecimal.valueOf(i.getSoLuong())))
                .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO
        );
        if (promoDiscount.compareTo(BigDecimal.ZERO) < 0) {
            promoDiscount = BigDecimal.ZERO;
        }

        BigDecimal discount = order.getTienGiamGia() != null ? order.getTienGiamGia() : BigDecimal.ZERO;
        Integer status = order.getTrangThai();
        String badgeColor = getStatusBadgeColor(status);

        // Build Tracker Progress Bar
        String trackerHtml = buildTrackerProgressBar(status);

        String recipientName = order.getHoTenNguoiNhan() != null ? order.getHoTenNguoiNhan() : "Khách hàng";
        String recipientPhone = order.getSoDienThoaiNhan() != null ? order.getSoDienThoaiNhan() : "-";
        String deliveryAddr = order.getDiaChiGiao() != null ? order.getDiaChiGiao() : "Nhận tại cửa hàng (POS)";
        String paymentMethod = order.getPhuongThucThanhToan() != null ? order.getPhuongThucThanhToan() : "Tiền mặt / Chuyển khoản";
        String createdDate = order.getNgayTao() != null ? order.getNgayTao().format(formatter) : "-";

        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "  <meta charset='utf-8'>" +
            "  <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
            "  <style>" +
            "    body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #1f2937; margin: 0; padding: 0; background-color: #f3f4f6; }" +
            "    .container { max-width: 620px; margin: 20px auto; border-radius: 12px; background-color: #ffffff; overflow: hidden; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); }" +
            "    .header { background: linear-gradient(135deg, #0284c7 0%%, #0369a1 100%%); color: white; padding: 24px; text-align: center; }" +
            "    .header h1 { margin: 0; font-size: 22px; font-weight: 700; letter-spacing: 0.5px; }" +
            "    .header p { margin: 6px 0 0 0; font-size: 14px; opacity: 0.9; }" +
            "    .content { padding: 24px; }" +
            "    .greeting { font-size: 15px; color: #374151; margin-bottom: 16px; }" +
            "    .status-badge { display: inline-block; background-color: %s; color: white; padding: 4px 12px; border-radius: 9999px; font-weight: 600; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; }" +
            "    .order-info { background-color: #f8fafc; border: 1px solid #e2e8f0; padding: 18px; border-radius: 8px; margin: 18px 0; }" +
            "    .order-info table { width: 100%%; border-collapse: collapse; }" +
            "    .order-info td { padding: 6px 0; font-size: 14px; color: #475569; }" +
            "    .order-info td.label { font-weight: 600; width: 150px; color: #1e293b; }" +
            "    .order-details-table { width: 100%%; border-collapse: collapse; margin-top: 12px; font-size: 14px; }" +
            "    .order-details-table th { background-color: #f1f5f9; color: #334155; padding: 10px; font-weight: 600; text-align: left; border-bottom: 2px solid #cbd5e1; }" +
            "    .summary-table { width: 100%%; margin-top: 16px; border-top: 2px solid #e2e8f0; }" +
            "    .summary-table td { padding: 8px 10px; font-size: 14px; color: #475569; }" +
            "    .footer { text-align: center; padding: 20px; background-color: #f8fafc; border-top: 1px solid #e2e8f0; font-size: 13px; color: #64748b; }" +
            "  </style>" +
            "</head>" +
            "<body>" +
            "  <div class='container'>" +
            "    <div class='header'>" +
            "      <h1>SHOESSHOP GOFIT</h1>" +
            "      <p>%s</p>" +
            "    </div>" +
            "    <div class='content'>" +
            "      <div class='greeting'>Kính chào quý khách <b>%s</b>,</div>" +
            "      <p style='margin-top: 6px;'>%s</p>" +
            "      " +
            "      %s" + // Tracker progress bar
            "      " +
            "      <div class='order-info'>" +
            "        <div style='font-weight: 700; font-size: 15px; color: #0f172a; margin-bottom: 10px; text-transform: uppercase;'>Chi tiết đơn hàng #%s</div>" +
            "        <table>" +
            "          <tr>" +
            "            <td class='label'>Thời gian đặt:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td class='label'>Người nhận:</td>" +
            "            <td>%s (%s)</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td class='label'>Địa chỉ giao:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td class='label'>Thanh toán:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td class='label'>Trạng thái:</td>" +
            "            <td><span class='status-badge'>%s</span></td>" +
            "          </tr>" +
            "        </table>" +
            "      </div>" +
            "      " +
            "      <div style='font-weight: 700; font-size: 15px; color: #0f172a; margin-top: 20px; margin-bottom: 8px;'>DANH SÁCH SẢN PHẨM</div>" +
            "      <table class='order-details-table'>" +
            "        <thead>" +
            "          <tr>" +
            "            <th>Sản phẩm</th>" +
            "            <th style='text-align: center; width: 50px;'>SL</th>" +
            "            <th style='text-align: right; width: 110px;'>Đơn giá</th>" +
            "            <th style='text-align: right; width: 110px;'>Thành tiền</th>" +
            "          </tr>" +
            "        </thead>" +
            "        <tbody>" +
            "          %s" +
            "        </tbody>" +
            "      </table>" +
            "      " +
            "      <table class='summary-table'>" +
            "        <tr>" +
            "          <td style='text-align: right;'>Tổng giá niêm yết:</td>" +
            "          <td style='text-align: right; width: 160px;'>%s</td>" +
            "        </tr>" +
            "        <tr>" +
            "          <td style='text-align: right;'>Ưu đãi đợt giảm giá:</td>" +
            "          <td style='text-align: right; color: #ef4444;'>-%s</td>" +
            "        </tr>" +
            "        <tr>" +
            "          <td style='text-align: right;'>Giảm Voucher / Khuyến mãi:</td>" +
            "          <td style='text-align: right; color: #ef4444;'>-%s</td>" +
            "        </tr>" +
            "        <tr style='font-size: 16px; font-weight: 700; border-top: 1px solid #cbd5e1; color: #0f172a;'>" +
            "          <td style='text-align: right; padding-top: 12px;'>Tổng thanh toán:</td>" +
            "          <td style='text-align: right; color: #0284c7; padding-top: 12px;'>%s</td>" +
            "        </tr>" +
            "      </table>" +
            "    </div>" +
            "    <div class='footer'>" +
            "      <p style='margin: 0;'>Hotline hỗ trợ: <b>0988.888.888</b> | Email: <b>shoeshop.gofit@gmail.com</b></p>" +
            "      <p style='margin: 6px 0 0 0;'>© 2026 ShoesShop Gofit. Hệ thống bán lẻ giày hàng đầu.</p>" +
            "    </div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            badgeColor,
            title,
            recipientName,
            description,
            trackerHtml,
            order.getMaHoaDon(),
            createdDate,
            recipientName,
            recipientPhone,
            deliveryAddr,
            paymentMethod,
            getStatusText(status),
            itemsHtml.toString(),
            formatPrice(originalTotal),
            formatPrice(promoDiscount),
            formatPrice(discount),
            formatPrice(order.getTongTien())
        );
    }

    private String buildTrackerProgressBar(Integer status) {
        if (status == null || status == 4) { // Cancelled
            return "<div style='margin: 16px 0; padding: 12px; background-color: #fef2f2; border: 1px solid #fecaca; border-radius: 8px; text-align: center; color: #dc2626; font-weight: 600; font-size: 14px;'>" +
                   "  ⚠️ Đơn hàng đã bị hủy bỏ" +
                   "</div>";
        }
        if (status == 5) { // Delivery Failed
            return "<div style='margin: 16px 0; padding: 12px; background-color: #fff1f2; border: 1px solid #fecdd3; border-radius: 8px; text-align: center; color: #e11d48; font-weight: 600; font-size: 14px;'>" +
                   "  🚫 Giao hàng thất bại / Khách không nhận hàng" +
                   "</div>";
        }

        // Active steps logic: status 0 -> step 1, status 1 -> step 2, status 2 -> step 3, status 3 -> step 4
        boolean s1 = status >= 0;
        boolean s2 = status >= 1;
        boolean s3 = status >= 2;
        boolean s4 = status >= 3;

        String c1 = s1 ? "#0284c7" : "#e5e7eb";
        String c2 = s2 ? "#0284c7" : "#e5e7eb";
        String c3 = s3 ? "#0284c7" : "#e5e7eb";
        String c4 = s4 ? "#10b981" : "#e5e7eb";

        String t1 = s1 ? "#0369a1" : "#9ca3af";
        String t2 = s2 ? "#0369a1" : "#9ca3af";
        String t3 = s3 ? "#0369a1" : "#9ca3af";
        String t4 = s4 ? "#047857" : "#9ca3af";

        return String.format(
            "<div style='margin: 18px 0; padding: 16px 10px; background-color: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; text-align: center;'>" +
            "  <div style='font-size: 12px; font-weight: 700; color: #64748b; margin-bottom: 12px; text-transform: uppercase; letter-spacing: 0.5px;'>TIẾN TRÌNH ĐƠN HÀNG</div>" +
            "  <table style='width: 100%%; border-collapse: collapse;'>" +
            "    <tr>" +
            "      <td style='width: 25%%; text-align: center;'>" +
            "        <div style='display: inline-block; width: 28px; height: 28px; line-height: 28px; border-radius: 50%%; background-color: %s; color: white; font-weight: 700; font-size: 13px;'>1</div>" +
            "        <div style='font-size: 11px; margin-top: 4px; color: %s; font-weight: 600;'>Xác nhận</div>" +
            "      </td>" +
            "      <td style='width: 25%%; text-align: center;'>" +
            "        <div style='display: inline-block; width: 28px; height: 28px; line-height: 28px; border-radius: 50%%; background-color: %s; color: white; font-weight: 700; font-size: 13px;'>2</div>" +
            "        <div style='font-size: 11px; margin-top: 4px; color: %s; font-weight: 600;'>Đóng gói</div>" +
            "      </td>" +
            "      <td style='width: 25%%; text-align: center;'>" +
            "        <div style='display: inline-block; width: 28px; height: 28px; line-height: 28px; border-radius: 50%%; background-color: %s; color: white; font-weight: 700; font-size: 13px;'>3</div>" +
            "        <div style='font-size: 11px; margin-top: 4px; color: %s; font-weight: 600;'>Đang giao</div>" +
            "      </td>" +
            "      <td style='width: 25%%; text-align: center;'>" +
            "        <div style='display: inline-block; width: 28px; height: 28px; line-height: 28px; border-radius: 50%%; background-color: %s; color: white; font-weight: 700; font-size: 13px;'>4</div>" +
            "        <div style='font-size: 11px; margin-top: 4px; color: %s; font-weight: 600;'>Hoàn thành</div>" +
            "      </td>" +
            "    </tr>" +
            "  </table>" +
            "</div>",
            c1, t1, c2, t2, c3, t3, c4, t4
        );
    }

    private void printEmailConsole(HoaDon order, String titleLabel) {
        log.info("-------------------- EMAIL CONSOLE LOG --------------------");
        log.info("TIÊU ĐỀ: [ShoesShop Gofit] - " + titleLabel);
        log.info("NGƯỜI NHẬN: " + getRecipientEmail(order));
        log.info("KHÁCH HÀNG: " + order.getHoTenNguoiNhan() + " | SĐT: " + order.getSoDienThoaiNhan());
        log.info("ĐỊA CHỈ: " + order.getDiaChiGiao());
        log.info("MÃ HÓA ĐƠN: " + order.getMaHoaDon());
        if (order.getChiTietHoaDons() != null) {
            log.info("SẢN PHẨM ĐÃ MUA:");
            for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
                String pName = getProductName(item);
                log.info("  - " + pName +
                    " | SL: " + item.getSoLuong() +
                    " | Đơn giá: " + formatPrice(item.getDonGia()));
            }
        }
        log.info("TỔNG TIỀN THANH TOÁN: " + formatPrice(order.getTongTien()));
        log.info("-----------------------------------------------------------");
    }
}
