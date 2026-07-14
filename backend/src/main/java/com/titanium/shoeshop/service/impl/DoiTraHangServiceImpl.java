package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.DoiTraHangService;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DoiTraHangServiceImpl implements DoiTraHangService {

    private final DoiTraHangRepository doiTraHangRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Transactional(readOnly = true)
    public Page<DoiTraHangResponse> getDoiTraRequests(String keyword, Integer status, Integer requestType, Pageable pageable) {
        Page<DoiTraHang> list = doiTraHangRepository.searchDoiTra(keyword, status, requestType, pageable);
        return list.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public DoiTraHangResponse getDoiTraById(Long id) {
        DoiTraHang d = doiTraHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đổi trả với ID: " + id));
        return mapToResponse(d);
    }

    public DoiTraHangResponse createDoiTraRequest(DoiTraHangRequest request) {
        HoaDon order = hoaDonRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn ID: " + request.getOrderId()));

        if (order.getTrangThai() != 3) {
            throw new RuntimeException("Chỉ đơn hàng đã hoàn thành mới được phép thực hiện đổi trả!");
        }

        HoaDonChiTiet detail = hoaDonChiTietRepository.findById(request.getOrderDetailId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chi tiết hóa đơn ID: " + request.getOrderDetailId()));

        if (!detail.getHoaDon().getId().equals(order.getId())) {
            throw new RuntimeException("Chi tiết hóa đơn không thuộc hóa đơn đã chọn!");
        }

        if (request.getQuantity() > detail.getSoLuong()) {
            throw new RuntimeException("Số lượng đổi trả không được vượt quá số lượng đã mua (" + detail.getSoLuong() + ")!");
        }

        SanPhamChiTiet oldVariant = detail.getSanPhamChiTiet();
        SanPhamChiTiet newVariant = null;

        if (request.getRequestType() == 1) { // Đổi hàng
            if (request.getNewProductVariantId() == null) {
                throw new RuntimeException("Vui lòng chọn sản phẩm biến thể mới để đổi!");
            }
            newVariant = sanPhamChiTietRepository.findById(request.getNewProductVariantId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm chi tiết mới ID: " + request.getNewProductVariantId()));

            if (newVariant.getSoLuongTon() < request.getQuantity()) {
                throw new RuntimeException("Sản phẩm đổi mới '" + newVariant.getSanPham().getTenSanPham() +
                        "' (SKU: " + newVariant.getMaSku() + ") chỉ còn " + newVariant.getSoLuongTon() + " đôi trong kho, không đủ để đổi!");
            }
        }

        NguoiDung staff = null;
        if (request.getStaffUserId() != null) {
            staff = nguoiDungRepository.findById(request.getStaffUserId()).orElse(null);
        }

        String reqCode = "DT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal phiDoiTra = request.getPhiDoiTra() != null ? request.getPhiDoiTra() : BigDecimal.ZERO;
        BigDecimal tienHoanTra = BigDecimal.ZERO;

        if (request.getTienHoanTra() != null) {
            tienHoanTra = request.getTienHoanTra();
        } else {
            // Tự động tính toán
            BigDecimal originalAmount = detail.getDonGia().multiply(BigDecimal.valueOf(request.getQuantity()));
            if (request.getRequestType() == 0) { // Trả hàng - Hoàn tiền
                // Tỉ lệ giảm giá từ voucher nếu có
                BigDecimal totalOrder = order.getTongTien().add(order.getTienGiamGia() != null ? order.getTienGiamGia() : BigDecimal.ZERO);
                BigDecimal voucherDiscountProportion = BigDecimal.ZERO;
                if (totalOrder.compareTo(BigDecimal.ZERO) > 0 && order.getTienGiamGia() != null) {
                    voucherDiscountProportion = order.getTienGiamGia().multiply(originalAmount).divide(totalOrder, 2, BigDecimal.ROUND_HALF_UP);
                }
                tienHoanTra = originalAmount.subtract(voucherDiscountProportion);
            } else { // Đổi hàng
                BigDecimal newAmount = newVariant.getGiaBan().multiply(BigDecimal.valueOf(request.getQuantity()));
                tienHoanTra = originalAmount.subtract(newAmount).subtract(phiDoiTra);
            }
        }

        DoiTraHang d = DoiTraHang.builder()
                .maYeuCau(reqCode)
                .hoaDon(order)
                .hoaDonChiTiet(detail)
                .soLuong(request.getQuantity())
                .kieuYeuCau(request.getRequestType())
                .lyDo(request.getReason())
                .ngayTao(LocalDateTime.now())
                .trangThai(0) // Chờ xử lý
                .sanPhamChiTietMoi(newVariant)
                .phiDoiTra(phiDoiTra)
                .tienHoanTra(tienHoanTra)
                .ghiChu(request.getNote())
                .nhanVien(staff)
                .build();

        DoiTraHang saved = doiTraHangRepository.save(d);
        return mapToResponse(saved);
    }

    public DoiTraHangResponse updateDoiTraStatus(Long id, Integer newStatus, String note, Long staffUserId) {
        DoiTraHang d = doiTraHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đổi trả với ID: " + id));

        Integer oldStatus = d.getTrangThai();
        if (oldStatus.equals(newStatus)) {
            return mapToResponse(d);
        }

        if (oldStatus == 2) {
            throw new RuntimeException("Không thể cập nhật yêu cầu đổi trả đã hoàn thành!");
        }

        if (oldStatus == 3) {
            throw new RuntimeException("Không thể cập nhật yêu cầu đổi trả đã từ chối!");
        }

        NguoiDung staff = null;
        if (staffUserId != null) {
            staff = nguoiDungRepository.findById(staffUserId).orElse(null);
            if (staff != null) {
                d.setNhanVien(staff);
            }
        }

        // Nếu trạng thái đổi sang Đã hoàn thành (2) -> Cập nhật kho hàng
        if (newStatus == 2) {
            SanPhamChiTiet oldVariant = d.getHoaDonChiTiet().getSanPhamChiTiet();
            
            // Hoàn lại sản phẩm cũ về kho
            oldVariant.setSoLuongTon(oldVariant.getSoLuongTon() + d.getSoLuong());
            sanPhamChiTietRepository.save(oldVariant);

            // Nếu là đổi hàng -> Trừ sản phẩm mới khỏi kho
            if (d.getKieuYeuCau() == 1) {
                SanPhamChiTiet newVariant = d.getSanPhamChiTietMoi();
                if (newVariant.getSoLuongTon() < d.getSoLuong()) {
                    throw new RuntimeException("Không thể hoàn thành đổi hàng! Sản phẩm mới '" +
                            newVariant.getSanPham().getTenSanPham() + "' không đủ số lượng tồn trong kho.");
                }
                newVariant.setSoLuongTon(newVariant.getSoLuongTon() - d.getSoLuong());
                sanPhamChiTietRepository.save(newVariant);
            }
            d.setNgayXuLy(LocalDateTime.now());
        } else if (newStatus == 3) {
            // Từ chối
            d.setNgayXuLy(LocalDateTime.now());
        }

        d.setTrangThai(newStatus);
        if (note != null && !note.trim().isEmpty()) {
            d.setGhiChu(note);
        }

        DoiTraHang saved = doiTraHangRepository.save(d);
        return mapToResponse(saved);
    }

    public void deleteDoiTra(Long id) {
        DoiTraHang d = doiTraHangRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đổi trả với ID: " + id));
        if (d.getTrangThai() == 2) {
            throw new RuntimeException("Không thể xóa yêu cầu đổi trả đã hoàn thành!");
        }
        doiTraHangRepository.delete(d);
    }

    private DoiTraHangResponse mapToResponse(DoiTraHang d) {
        SanPhamChiTiet v = d.getHoaDonChiTiet().getSanPhamChiTiet();
        DoiTraHangResponse.DoiTraHangResponseBuilder builder = DoiTraHangResponse.builder()
                .id(d.getId())
                .maYeuCau(d.getMaYeuCau())
                .orderId(d.getHoaDon().getId())
                .orderCode(d.getHoaDon().getMaHoaDon())
                .customerName(d.getHoaDon().getHoTenNguoiNhan())
                .customerPhone(d.getHoaDon().getSoDienThoaiNhan())
                .orderDetailId(d.getHoaDonChiTiet().getId())
                .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                .sku(v.getMaSku())
                .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                .quantity(d.getSoLuong())
                .unitPrice(d.getHoaDonChiTiet().getDonGia())
                .requestType(d.getKieuYeuCau())
                .reason(d.getLyDo())
                .createdDate(d.getNgayTao())
                .processedDate(d.getNgayXuLy())
                .status(d.getTrangThai())
                .phiDoiTra(d.getPhiDoiTra())
                .tienHoanTra(d.getTienHoanTra())
                .note(d.getGhiChu())
                .staffName(d.getNhanVien() != null ? d.getNhanVien().getHoTen() : "Hệ thống");

        if (d.getKieuYeuCau() == 1 && d.getSanPhamChiTietMoi() != null) {
            SanPhamChiTiet nv = d.getSanPhamChiTietMoi();
            builder.newProductVariantId(nv.getId())
                    .newProductName(nv.getSanPham() != null ? nv.getSanPham().getTenSanPham() : "Không rõ")
                    .newSku(nv.getMaSku())
                    .newSize(nv.getKichCo() != null ? nv.getKichCo().getGiaTri() : null)
                    .newColor(nv.getMauSac() != null ? nv.getMauSac().getTenMau() : "Không rõ")
                    .newUnitPrice(nv.getGiaBan());
        }

        return builder.build();
    }
}
