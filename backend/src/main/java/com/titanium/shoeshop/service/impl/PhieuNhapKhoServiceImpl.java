package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.PhieuNhapKhoService;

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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PhieuNhapKhoServiceImpl implements PhieuNhapKhoService {

    private final PhieuNhapKhoRepository phieuNhapKhoRepository;
    private final PhieuNhapKhoChiTietRepository phieuNhapKhoChiTietRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Transactional(readOnly = true)
    public Page<PhieuNhapKhoResponse> getImportNotes(String keyword, Integer status, Pageable pageable) {
        Page<PhieuNhapKho> list = phieuNhapKhoRepository.searchImports(keyword, status, pageable);
        return list.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public PhieuNhapKhoResponse getImportNoteById(Long id) {
        PhieuNhapKho p = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));
        return mapToResponse(p);
    }

    public PhieuNhapKhoResponse createImportNote(PhieuNhapKhoRequest request) {
        NhaCungCap ncc = nhaCungCapRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp ID: " + request.getSupplierId()));

        NguoiDung staff = null;
        if (request.getStaffUserId() != null) {
            staff = nguoiDungRepository.findById(request.getStaffUserId()).orElse(null);
        }

        String importCode = "PNK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Integer status = request.getStatus() != null ? request.getStatus() : 0; // Default pending (0)

        PhieuNhapKho pnk = PhieuNhapKho.builder()
                .maPhieuNhap(importCode)
                .nhaCungCap(ncc)
                .ngayNhap(LocalDateTime.now())
                .trangThai(status)
                .ghiChu(request.getNote())
                .nhanVien(staff)
                .tongTien(BigDecimal.ZERO)
                .chiTietPhieuNhaps(new ArrayList<>())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PhieuNhapKhoChiTiet> detailEntities = new ArrayList<>();

        for (PhieuNhapKhoChiTietRequest itemReq : request.getImportDetails()) {
            SanPhamChiTiet variant = sanPhamChiTietRepository.findById(itemReq.getProductVariantId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm chi tiết ID: " + itemReq.getProductVariantId()));

            BigDecimal subTotal = itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            PhieuNhapKhoChiTiet pnkct = PhieuNhapKhoChiTiet.builder()
                    .phieuNhapKho(pnk)
                    .sanPhamChiTiet(variant)
                    .soLuong(itemReq.getQuantity())
                    .donGiaNhap(itemReq.getUnitPrice())
                    .build();

            detailEntities.add(pnkct);

            // Nếu tạo trực tiếp ở trạng thái ĐÃ NHẬP KHO (1) -> Cập nhật tồn kho và giá nhập
            if (status == 1) {
                variant.setSoLuongTon(variant.getSoLuongTon() + itemReq.getQuantity());
                variant.setGiaNhap(itemReq.getUnitPrice());
                sanPhamChiTietRepository.save(variant);
            }
        }

        pnk.setTongTien(totalAmount);
        pnk.setChiTietPhieuNhaps(detailEntities);

        PhieuNhapKho saved = phieuNhapKhoRepository.save(pnk);
        return mapToResponse(saved);
    }

    public PhieuNhapKhoResponse updateImportNoteStatus(Long id, Integer newStatus, Long staffUserId) {
        PhieuNhapKho pnk = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));

        Integer oldStatus = pnk.getTrangThai();
        if (oldStatus.equals(newStatus)) {
            return mapToResponse(pnk);
        }

        if (oldStatus == 1) {
            throw new RuntimeException("Không thể cập nhật phiếu nhập kho đã hoàn tất!");
        }

        if (oldStatus == 2) {
            throw new RuntimeException("Không thể cập nhật phiếu nhập kho đã hủy bỏ!");
        }

        NguoiDung staff = null;
        if (staffUserId != null) {
            staff = nguoiDungRepository.findById(staffUserId).orElse(null);
            if (staff != null) {
                pnk.setNhanVien(staff);
            }
        }

        // Nếu chuyển sang Đã nhập kho (1) -> Tăng số lượng tồn và cập nhật giá nhập
        if (newStatus == 1) {
            for (PhieuNhapKhoChiTiet item : pnk.getChiTietPhieuNhaps()) {
                SanPhamChiTiet variant = item.getSanPhamChiTiet();
                variant.setSoLuongTon(variant.getSoLuongTon() + item.getSoLuong());
                variant.setGiaNhap(item.getDonGiaNhap());
                sanPhamChiTietRepository.save(variant);
            }
            pnk.setNgayNhap(LocalDateTime.now());
        }

        pnk.setTrangThai(newStatus);
        PhieuNhapKho saved = phieuNhapKhoRepository.save(pnk);
        return mapToResponse(saved);
    }

    public void deleteImportNote(Long id) {
        PhieuNhapKho pnk = phieuNhapKhoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho với ID: " + id));
        if (pnk.getTrangThai() == 1) {
            throw new RuntimeException("Không thể xóa phiếu nhập kho đã hoàn tất!");
        }
        phieuNhapKhoRepository.delete(pnk);
    }

    private PhieuNhapKhoResponse mapToResponse(PhieuNhapKho p) {
        List<PhieuNhapKhoChiTietResponse> details = p.getChiTietPhieuNhaps().stream().map(d -> {
            SanPhamChiTiet v = d.getSanPhamChiTiet();
            BigDecimal subTotal = d.getDonGiaNhap().multiply(BigDecimal.valueOf(d.getSoLuong()));
            return PhieuNhapKhoChiTietResponse.builder()
                    .id(d.getId())
                    .productVariantId(v.getId())
                    .sku(v.getMaSku())
                    .productName(v.getSanPham() != null ? v.getSanPham().getTenSanPham() : "Không rõ")
                    .size(v.getKichCo() != null ? v.getKichCo().getGiaTri() : null)
                    .color(v.getMauSac() != null ? v.getMauSac().getTenMau() : "Không rõ")
                    .quantity(d.getSoLuong())
                    .unitPrice(d.getDonGiaNhap())
                    .subTotal(subTotal)
                    .build();
        }).collect(Collectors.toList());

        return PhieuNhapKhoResponse.builder()
                .id(p.getId())
                .maPhieuNhap(p.getMaPhieuNhap())
                .supplierId(p.getNhaCungCap().getId())
                .supplierName(p.getNhaCungCap().getTenNhaCungCap())
                .importDate(p.getNgayNhap())
                .totalAmount(p.getTongTien())
                .status(p.getTrangThai())
                .note(p.getGhiChu())
                .staffName(p.getNhanVien() != null ? p.getNhanVien().getHoTen() : "Hệ thống")
                .details(details)
                .build();
    }
}
