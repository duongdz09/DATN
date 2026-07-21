package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.entity.HoaDon;
import com.titanium.shoeshop.entity.HoaDonChiTiet;
import com.titanium.shoeshop.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    private static final String SENDER_NAME = "ShoesShop Gofit";

    @Value("${spring.mail.username:shoeshop.gofit@gmail.com}")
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
            case 1: return "Chờ giao hàng";
            case 2: return "Đang giao hàng";
            case 3: return "Đã giao hàng thành công";
            case 4: return "Đã hủy";
            default: return "Không rõ";
        }
    }

    @Override
    public void sendOrderConfirmationEmail(HoaDon order) {
        String toEmail = order.getEmail();
        if (toEmail == null || toEmail.trim().isEmpty()) {
            log.info("Đơn hàng {} không có email khách hàng để gửi thông báo.", order.getMaHoaDon());
            return;
        }

        log.info("Bắt đầu gửi email xác nhận đặt hàng cho đơn hàng: {} tới {}", order.getMaHoaDon(), toEmail);

        try {
            if (mailSender == null) {
                log.warn("JavaMailSender chưa được cấu hình. In nội dung email xác nhận ra console:");
                printEmailConsole(order, "XÁC NHẬN ĐẶT HÀNG THÀNH CÔNG");
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, SENDER_NAME);
            helper.setTo(toEmail);
            helper.setSubject("Đặt hàng thành công - Đơn hàng #" + order.getMaHoaDon());

            String htmlContent = buildOrderEmailContent(order, "Đặt hàng thành công", 
                "Cảm ơn bạn đã lựa chọn ShoesShop. Đơn hàng của bạn đã được tiếp nhận và đang chờ xác nhận.");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Đã gửi email xác nhận đặt hàng thành công cho đơn hàng: {}", order.getMaHoaDon());
        } catch (Exception e) {
            log.error("Lỗi khi gửi email xác nhận đặt hàng cho đơn: " + order.getMaHoaDon(), e);
        }
    }

    @Override
    public void sendOrderStatusUpdateEmail(HoaDon order, Integer oldStatus, Integer newStatus) {
        String toEmail = order.getEmail();
        if (toEmail == null || toEmail.trim().isEmpty()) {
            log.info("Đơn hàng {} không có email khách hàng để gửi thông báo cập nhật trạng thái.", order.getMaHoaDon());
            return;
        }

        log.info("Bắt đầu gửi email cập nhật trạng thái đơn: {} sang {} tới {}", 
            order.getMaHoaDon(), getStatusText(newStatus), toEmail);

        try {
            if (mailSender == null) {
                log.warn("JavaMailSender chưa được cấu hình. In nội dung email cập nhật trạng thái ra console:");
                printEmailConsole(order, "CẬP NHẬT TRẠNG THÁI: " + getStatusText(newStatus).toUpperCase());
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, SENDER_NAME);
            helper.setTo(toEmail);
            helper.setSubject("Cập nhật trạng thái đơn hàng #" + order.getMaHoaDon() + " - " + getStatusText(newStatus));

            String messageDescription = String.format("Trạng thái đơn hàng của bạn đã thay đổi từ <b>%s</b> sang <b>%s</b>.", 
                getStatusText(oldStatus), getStatusText(newStatus));
            
            if (newStatus == 3) {
                messageDescription += "<br/>Cảm ơn bạn đã đồng hành cùng chúng tôi! Hãy kiểm tra kỹ hàng hóa và phản hồi lại nếu có bất cứ lỗi nào từ sản phẩm nhé.";
            } else if (newStatus == 4) {
                messageDescription += "<br/>Đơn hàng đã được hủy bỏ thành công hệ thống.";
            }

            String htmlContent = buildOrderEmailContent(order, "Cập nhật đơn hàng: " + getStatusText(newStatus), messageDescription);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Đã gửi email cập nhật trạng thái thành công cho đơn hàng: {}", order.getMaHoaDon());
        } catch (Exception e) {
            log.error("Lỗi khi gửi email cập nhật trạng thái cho đơn: " + order.getMaHoaDon(), e);
        }
    }

    private String buildOrderEmailContent(HoaDon order, String title, String description) {
        StringBuilder itemsHtml = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
            BigDecimal subtotal = item.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong()));
            String variantDesc = String.format("Size: %d | Màu: %s", 
                item.getSanPhamChiTiet().getKichCo().getGiaTri(), 
                item.getSanPhamChiTiet().getMauSac().getTenMau());

            itemsHtml.append(String.format(
                "<tr>" +
                "  <td style='padding: 10px; border-bottom: 1px solid #eeeeee;'>%s<br/><small style='color: #666;'>%s</small></td>" +
                "  <td style='padding: 10px; text-align: center; border-bottom: 1px solid #eeeeee;'>%d</td>" +
                "  <td style='padding: 10px; text-align: right; border-bottom: 1px solid #eeeeee;'>%s</td>" +
                "  <td style='padding: 10px; text-align: right; border-bottom: 1px solid #eeeeee;'>%s</td>" +
                "</tr>",
                item.getSanPhamChiTiet().getSanPham().getTenSanPham(),
                variantDesc,
                item.getSoLuong(),
                formatPrice(item.getDonGia()),
                formatPrice(subtotal)
            ));
        }

        BigDecimal originalTotal = BigDecimal.ZERO;
        for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
            BigDecimal variantPrice = item.getSanPhamChiTiet().getGiaNiemYet() != null ? 
                item.getSanPhamChiTiet().getGiaNiemYet() : item.getSanPhamChiTiet().getGiaBan();
            originalTotal = originalTotal.add(variantPrice.multiply(BigDecimal.valueOf(item.getSoLuong())));
        }

        BigDecimal promoDiscount = originalTotal.subtract(
            order.getChiTietHoaDons().stream()
                .map(i -> i.getDonGia().multiply(BigDecimal.valueOf(i.getSoLuong())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        BigDecimal discount = order.getTienGiamGia() != null ? order.getTienGiamGia() : BigDecimal.ZERO;
        
        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "  <meta charset='utf-8'>" +
            "  <style>" +
            "    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333333; margin: 0; padding: 0; }" +
            "    .container { max-width: 600px; margin: 20px auto; padding: 20px; border: 1px solid #dddddd; border-radius: 8px; background-color: #fcfcfc; }" +
            "    .header { text-align: center; padding-bottom: 20px; border-bottom: 2px solid #0082C3; }" +
            "    .header h1 { color: #0082C3; margin: 0; font-size: 24px; }" +
            "    .content { padding: 20px 0; }" +
            "    .order-info { background-color: #f4f6f8; padding: 15px; border-radius: 6px; margin-bottom: 20px; }" +
            "    .order-info table { width: 100%%; }" +
            "    .order-info td { padding: 4px 0; font-size: 14px; }" +
            "    .order-details-table { width: 100%%; border-collapse: collapse; margin-top: 10px; }" +
            "    .order-details-table th { background-color: #0082C3; color: white; padding: 10px; font-size: 14px; text-align: left; }" +
            "    .summary-table { width: 100%%; margin-top: 20px; border-top: 2px solid #dddddd; }" +
            "    .summary-table td { padding: 6px 10px; font-size: 14px; }" +
            "    .footer { text-align: center; padding-top: 20px; border-top: 1px solid #eeeeee; font-size: 12px; color: #777777; }" +
            "  </style>" +
            "</head>" +
            "<body>" +
            "  <div class='container'>" +
            "    <div class='header'>" +
            "      <h1>%s</h1>" +
            "    </div>" +
            "    <div class='content'>" +
            "      <p>Kính chào quý khách <b>%s</b>,</p>" +
            "      <p>%s</p>" +
            "      " +
            "      <div class='order-info'>" +
            "        <h3>THÔNG TIN ĐƠN HÀNG #%s</h3>" +
            "        <table>" +
            "          <tr>" +
            "            <td style='font-weight: bold; width: 150px;'>Ngày đặt hàng:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='font-weight: bold;'>Người nhận:</td>" +
            "            <td>%s - %s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='font-weight: bold;'>Địa chỉ giao hàng:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='font-weight: bold;'>Thanh toán:</td>" +
            "            <td>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='font-weight: bold;'>Trạng thái:</td>" +
            "            <td><span style='background-color: #e0f2fe; color: #0369a1; padding: 2px 8px; border-radius: 4px; font-weight: bold; font-size: 13px;'>%s</span></td>" +
            "          </tr>" +
            "        </table>" +
            "      </div>" +
            "      " +
            "      <h3>CHI TIẾT SẢN PHẨM</h3>" +
            "      <table class='order-details-table'>" +
            "        <thead>" +
            "          <tr>" +
            "            <th>Sản phẩm</th>" +
            "            <th style='text-align: center; width: 60px;'>SL</th>" +
            "            <th style='text-align: right; width: 100px;'>Đơn giá</th>" +
            "            <th style='text-align: right; width: 100px;'>Thành tiền</th>" +
            "          </tr>" +
            "        </thead>" +
            "        <tbody>" +
            "          %s" +
            "        </tbody>" +
            "      </table>" +
            "      " +
            "      <table class='summary-table'>" +
            "        <tr>" +
            "          <td style='text-align: right;'><b>Tổng giá niêm yết:</b></td>" +
            "          <td style='text-align: right; width: 150px;'>%s</td>" +
            "        </tr>" +
            "        <tr>" +
            "          <td style='text-align: right;'><b>Giảm trực tiếp đợt khuyến mãi:</b></td>" +
            "          <td style='text-align: right; color: #ef4444;'>-%s</td>" +
            "        </tr>" +
            "        <tr>" +
            "          <td style='text-align: right;'><b>Giảm giá Voucher/Thành viên:</b></td>" +
            "          <td style='text-align: right; color: #ef4444;'>-%s</td>" +
            "        </tr>" +
            "        <tr style='font-size: 16px; font-weight: bold; border-top: 1px solid #eeeeee;'>" +
            "          <td style='text-align: right;'><b>Khách phải trả (Đã bao gồm VAT):</b></td>" +
            "          <td style='text-align: right; color: #0082C3;'>%s</td>" +
            "        </tr>" +
            "      </table>" +
            "    </div>" +
            "    <div class='footer'>" +
            "      <p>Mọi thắc mắc vui lòng liên hệ hotline: 0988.888.888 hoặc gửi email về shoeshop.gofit@gmail.com</p>" +
            "      <p>© 2026 ShoesShop Gofit. All rights reserved.</p>" +
            "    </div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            title,
            order.getHoTenNguoiNhan(),
            description,
            order.getMaHoaDon(),
            order.getNgayTao().format(formatter),
            order.getHoTenNguoiNhan(),
            order.getSoDienThoaiNhan(),
            order.getDiaChiGiao(),
            order.getPhuongThucThanhToan(),
            getStatusText(order.getTrangThai()),
            itemsHtml.toString(),
            formatPrice(originalTotal),
            formatPrice(promoDiscount),
            formatPrice(discount),
            formatPrice(order.getTongTien())
        );
    }

    private void printEmailConsole(HoaDon order, String titleLabel) {
        log.info("-------------------- EMAIL CONSOLE LOG --------------------");
        log.info("TIÊU ĐỀ: [ShoesShop Gofit] - " + titleLabel);
        log.info("NGƯỜI NHẬN: " + order.getEmail());
        log.info("KHÁCH HÀNG: " + order.getHoTenNguoiNhan() + " | SĐT: " + order.getSoDienThoaiNhan());
        log.info("ĐỊA CHỈ: " + order.getDiaChiGiao());
        log.info("MÃ HÓA ĐƠN: " + order.getMaHoaDon());
        log.info("SẢN PHẨM ĐÃ MUA:");
        for (HoaDonChiTiet item : order.getChiTietHoaDons()) {
            log.info("  - " + item.getSanPhamChiTiet().getSanPham().getTenSanPham() +
                " | Size: " + item.getSanPhamChiTiet().getKichCo().getGiaTri() +
                " | Màu: " + item.getSanPhamChiTiet().getMauSac().getTenMau() +
                " | SL: " + item.getSoLuong() +
                " | Đơn giá: " + formatPrice(item.getDonGia()));
        }
        log.info("TỔNG TIỀN THANH TOÁN: " + formatPrice(order.getTongTien()));
        log.info("-----------------------------------------------------------");
    }
}
