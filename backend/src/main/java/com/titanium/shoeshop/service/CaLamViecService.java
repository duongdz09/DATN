package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.BanGiaoCaRequest;
import com.titanium.shoeshop.dto.CaLamViecDTO;
import com.titanium.shoeshop.dto.MoCaRequest;
import com.titanium.shoeshop.dto.ThuChiCaRequest;
import com.titanium.shoeshop.entity.CaLamViec;
import com.titanium.shoeshop.entity.HoaDon;
import com.titanium.shoeshop.entity.HoaDonChiTiet;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.PhieuThuChiCa;
import com.titanium.shoeshop.repository.CaLamViecRepository;
import com.titanium.shoeshop.repository.HoaDonRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.PhieuThuChiCaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CaLamViecService {

    private final CaLamViecRepository caLamViecRepository;
    private final PhieuThuChiCaRepository phieuThuChiCaRepository;
    private final HoaDonRepository hoaDonRepository;
    private final NguoiDungRepository nguoiDungRepository;

    /**
     * Quét và tự động đóng các ca bán hàng kéo dài quá 24h
     */
    @Scheduled(fixedRate = 300000) // Chạy 5 phút / lần
    @Transactional
    public void autoCloseExpiredShifts() {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        List<CaLamViec> activeShifts = caLamViecRepository.findAll().stream()
                .filter(ca -> ca.getTrangThai() != null && (ca.getTrangThai() == 1 || ca.getTrangThai() == 2))
                .filter(ca -> ca.getThoiGianMo() != null && ca.getThoiGianMo().isBefore(twentyFourHoursAgo))
                .collect(Collectors.toList());

        for (CaLamViec ca : activeShifts) {
            recalculateCaTotals(ca);
            ca.setThoiGianDong(ca.getThoiGianMo().plusHours(24));
            ca.setTrangThai(3); // Đã kết ca hoàn thành
            ca.setBuocBanGiao(4);
            if (ca.getTienCuoiCaThucTe() == null || ca.getTienCuoiCaThucTe().compareTo(BigDecimal.ZERO) == 0) {
                ca.setTienCuoiCaThucTe(ca.getTienCuoiCaHeThong());
            }
            ca.setChenhLech(ca.getTienCuoiCaThucTe().subtract(ca.getTienCuoiCaHeThong()));
            String note = ca.getGhiChuBanGiao();
            ca.setGhiChuBanGiao(note != null && !note.isBlank() ? note + " (Tự động đóng ca sau 24h)" : "Tự động đóng ca sau 24h hoạt động theo quy định hệ thống");
            caLamViecRepository.save(ca);
        }
    }

    @Transactional
    public CaLamViecDTO moCa(MoCaRequest request) {
        autoCloseExpiredShifts();

        NguoiDung nhanVien = nguoiDungRepository.findById(request.getIdNhanVien())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhân viên!"));

        if (nhanVien.getVaiTro() != null && "STAFF".equalsIgnoreCase(nhanVien.getVaiTro().getTenVaiTro())) {
            throw new RuntimeException("Tài khoản nhân viên không có quyền mở ca bán hàng! Chỉ Quản trị viên (Admin) mới có quyền thực hiện.");
        }

        // Kiểm tra nếu nhân viên đã có ca đang hoạt động
        Optional<CaLamViec> caHienTaiOpt = caLamViecRepository.findFirstByNhanVien_IdAndTrangThaiInOrderByThoiGianMoDesc(
                nhanVien.getId(), Arrays.asList(1, 2));

        if (caHienTaiOpt.isPresent()) {
            return convertToDTO(caHienTaiOpt.get());
        }

        if (request.getTienDauCa() != null && request.getTienDauCa().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Số tiền mặt đầu ca không được nhỏ hơn 0đ!");
        }

        String maCa = "CA" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));

        CaLamViec caLamViec = CaLamViec.builder()
                .maCa(maCa)
                .nhanVien(nhanVien)
                .thoiGianMo(LocalDateTime.now())
                .tienDauCa(request.getTienDauCa() != null ? request.getTienDauCa() : BigDecimal.ZERO)
                .ghiChuMoCa(request.getGhiChuMoCa())
                .trangThai(1) // Đang hoạt động
                .buocBanGiao(1) // Đang hoạt động
                .doanhThuTienMat(BigDecimal.ZERO)
                .doanhThuChuyenKhoan(BigDecimal.ZERO)
                .tongThuKhac(BigDecimal.ZERO)
                .tongChiTrongCa(BigDecimal.ZERO)
                .tienCuoiCaHeThong(request.getTienDauCa() != null ? request.getTienDauCa() : BigDecimal.ZERO)
                .tienCuoiCaThucTe(request.getTienDauCa() != null ? request.getTienDauCa() : BigDecimal.ZERO)
                .chenhLech(BigDecimal.ZERO)
                .build();

        caLamViec = caLamViecRepository.save(caLamViec);
        return convertToDTO(caLamViec);
    }

    @Transactional
    public CaLamViecDTO getCaHienTai(Long idNhanVien) {
        autoCloseExpiredShifts();

        CaLamViec ca;
        if (idNhanVien != null) {
            Optional<CaLamViec> caOpt = caLamViecRepository.findFirstByNhanVien_IdAndTrangThaiInOrderByThoiGianMoDesc(
                    idNhanVien, Arrays.asList(1, 2));
            if (caOpt.isPresent()) {
                ca = caOpt.get();
            } else {
                // Fallback to active shift system-wide
                ca = caLamViecRepository.findFirstByTrangThaiInOrderByThoiGianMoDesc(Arrays.asList(1, 2))
                        .orElse(null);
            }
        } else {
            ca = caLamViecRepository.findFirstByTrangThaiInOrderByThoiGianMoDesc(Arrays.asList(1, 2))
                    .orElse(null);
        }

        if (ca == null) {
            return null;
        }

        recalculateCaTotals(ca);
        caLamViecRepository.save(ca);
        return convertToDTO(ca);
    }

    private void recalculateCaTotals(CaLamViec ca) {
        LocalDateTime denThoiGian = ca.getThoiGianDong() != null ? ca.getThoiGianDong() : LocalDateTime.now();
        List<HoaDon> hoaDons = hoaDonRepository.findAll().stream()
                .filter(h -> h.getNgayTao() != null &&
                        !h.getNgayTao().isBefore(ca.getThoiGianMo()) &&
                        !h.getNgayTao().isAfter(denThoiGian) &&
                        h.getTrangThai() != null && h.getTrangThai() == 3) // Đã hoàn thành
                .collect(Collectors.toList());

        BigDecimal tienMat = BigDecimal.ZERO;
        BigDecimal chuyenKhoan = BigDecimal.ZERO;

        for (HoaDon h : hoaDons) {
            String pt = h.getPhuongThucThanhToan();
            BigDecimal grandTotal = h.getTongTien() != null ? h.getTongTien() : BigDecimal.ZERO;
            if (pt != null && (pt.toLowerCase().contains("kết hợp") || (pt.toLowerCase().contains("tiền mặt") && (pt.toLowerCase().contains("chuyển khoản") || pt.toLowerCase().contains("vietqr") || pt.toLowerCase().contains("qr"))))) {
                BigDecimal cashPart = BigDecimal.ZERO;
                BigDecimal transferPart = BigDecimal.ZERO;
                java.util.regex.Matcher mCash = java.util.regex.Pattern.compile("(?i)(?:tiền\\s*mặt|tm):\\s*([\\d.,]+)").matcher(pt);
                java.util.regex.Matcher mTransfer = java.util.regex.Pattern.compile("(?i)(?:chuyển\\s*khoản|ck|vietqr|qr):\\s*([\\d.,]+)").matcher(pt);
                if (mCash.find()) {
                    String val = mCash.group(1).replace(".", "").replace(",", "");
                    try { cashPart = new BigDecimal(val); } catch (Exception ignored) {}
                }
                if (mTransfer.find()) {
                    String val = mTransfer.group(1).replace(".", "").replace(",", "");
                    try { transferPart = new BigDecimal(val); } catch (Exception ignored) {}
                }
                if (cashPart.compareTo(BigDecimal.ZERO) == 0 && transferPart.compareTo(BigDecimal.ZERO) == 0) {
                    tienMat = tienMat.add(grandTotal);
                } else {
                    tienMat = tienMat.add(cashPart);
                    chuyenKhoan = chuyenKhoan.add(transferPart);
                }
            } else if (pt != null && (pt.toLowerCase().contains("chuyển khoản") || pt.toLowerCase().contains("bank") || pt.toLowerCase().contains("vnpay") || pt.toLowerCase().contains("qr"))) {
                chuyenKhoan = chuyenKhoan.add(grandTotal);
            } else {
                tienMat = tienMat.add(grandTotal);
            }
        }

        List<PhieuThuChiCa> phieuThuChis = phieuThuChiCaRepository.findByCaLamViec_IdOrderByNgayTaoDesc(ca.getId());
        BigDecimal tongThuKhac = phieuThuChis.stream()
                .filter(p -> p.getLoaiGiaoDich() == 1)
                .map(PhieuThuChiCa::getSoTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tongChiInCa = phieuThuChis.stream()
                .filter(p -> p.getLoaiGiaoDich() == 2)
                .map(PhieuThuChiCa::getSoTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ca.setDoanhThuTienMat(tienMat);
        ca.setDoanhThuChuyenKhoan(chuyenKhoan);
        ca.setTongThuKhac(tongThuKhac);
        ca.setTongChiTrongCa(tongChiInCa);

        BigDecimal tienHeThong = ca.getTienDauCa()
                .add(tienMat)
                .add(tongThuKhac)
                .subtract(tongChiInCa);

        ca.setTienCuoiCaHeThong(tienHeThong);

        if (ca.getTrangThai() != null && ca.getTrangThai() == 1) {
            ca.setTienCuoiCaThucTe(tienHeThong);
            ca.setChenhLech(BigDecimal.ZERO);
        } else if (ca.getTienCuoiCaThucTe() == null || ca.getTienCuoiCaThucTe().compareTo(BigDecimal.ZERO) == 0) {
            ca.setTienCuoiCaThucTe(tienHeThong);
            ca.setChenhLech(BigDecimal.ZERO);
        } else {
            ca.setChenhLech(ca.getTienCuoiCaThucTe().subtract(tienHeThong));
        }
    }

    @Transactional
    public CaLamViecDTO guiBanGiao(BanGiaoCaRequest request) {
        CaLamViec ca = caLamViecRepository.findById(request.getIdCaLamViec())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc!"));

        if (request.getTienCuoiCaThucTe() != null) {
            if (request.getTienCuoiCaThucTe().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Số tiền mặt thực tế trong két không được nhỏ hơn 0đ!");
            }
            ca.setTienCuoiCaThucTe(request.getTienCuoiCaThucTe());
        }

        if (request.getIdNhanVienNhanCa() != null) {
            NguoiDung nhanVienNhan = nguoiDungRepository.findById(request.getIdNhanVienNhanCa()).orElse(null);
            ca.setNhanVienNhanCa(nhanVienNhan);
        }

        ca.setGhiChuBanGiao(request.getGhiChuBanGiao());
        ca.setThoiGianDong(LocalDateTime.now());
        ca.setTrangThai(3); // Đã đóng ca hoàn thành
        ca.setBuocBanGiao(4); // Hoàn thành

        recalculateCaTotals(ca);
        if (ca.getTienCuoiCaThucTe() != null) {
            ca.setChenhLech(ca.getTienCuoiCaThucTe().subtract(ca.getTienCuoiCaHeThong()));
        }

        ca = caLamViecRepository.save(ca);

        // Nếu có chọn nhân viên nhận ca, tự động khởi tạo ca mới cho nhân viên nhận ca
        if (ca.getNhanVienNhanCa() != null) {
            MoCaRequest requestMoCaMoi = MoCaRequest.builder()
                    .idNhanVien(ca.getNhanVienNhanCa().getId())
                    .tienDauCa(ca.getTienCuoiCaThucTe())
                    .ghiChuMoCa("Tự động mở ca tiếp nhận từ ca " + ca.getMaCa())
                    .build();
            moCa(requestMoCaMoi);
        }

        return convertToDTO(ca);
    }

    @Transactional
    public CaLamViecDTO xacNhanBanGiao(Long idCaLamViec) {
        CaLamViec ca = caLamViecRepository.findById(idCaLamViec)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc!"));

        ca.setBuocBanGiao(4); // Bước 4: Hoàn thành
        ca.setTrangThai(3); // Đã hoàn thành bàn giao
        if (ca.getThoiGianDong() == null) {
            ca.setThoiGianDong(LocalDateTime.now());
        }

        ca = caLamViecRepository.save(ca);

        if (ca.getNhanVienNhanCa() != null) {
            MoCaRequest requestMoCaMoi = MoCaRequest.builder()
                    .idNhanVien(ca.getNhanVienNhanCa().getId())
                    .tienDauCa(ca.getTienCuoiCaThucTe())
                    .ghiChuMoCa("Tiếp nhận bàn giao từ ca " + ca.getMaCa())
                    .build();
            moCa(requestMoCaMoi);
        }

        return convertToDTO(ca);
    }

    @Transactional
    public PhieuThuChiCa themPhieuThuChi(ThuChiCaRequest request) {
        CaLamViec ca = caLamViecRepository.findById(request.getIdCaLamViec())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ca làm việc!"));

        PhieuThuChiCa phieu = PhieuThuChiCa.builder()
                .caLamViec(ca)
                .loaiGiaoDich(request.getLoaiGiaoDich())
                .soTien(request.getSoTien())
                .lyDo(request.getLyDo())
                .ngayTao(LocalDateTime.now())
                .nguoiTao(request.getNguoiTao() != null ? request.getNguoiTao() : (ca.getNhanVien() != null ? ca.getNhanVien().getHoTen() : "Thu ngân"))
                .build();

        phieu = phieuThuChiCaRepository.save(phieu);

        // Update ca totals
        getCaHienTai(ca.getNhanVien() != null ? ca.getNhanVien().getId() : null);

        return phieu;
    }

    public List<PhieuThuChiCa> getDanhSachThuChi(Long idCaLamViec) {
        return phieuThuChiCaRepository.findByCaLamViec_IdOrderByNgayTaoDesc(idCaLamViec);
    }

    @Transactional
    public List<CaLamViecDTO> getDanhSachTatCaCa() {
        autoCloseExpiredShifts();
        return caLamViecRepository.findAllByOrderByThoiGianMoDesc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CaLamViecDTO convertToDTOPublic(CaLamViec ca) {
        return convertToDTO(ca);
    }

    private CaLamViecDTO convertToDTO(CaLamViec ca) {
        LocalDateTime denThoiGian = ca.getThoiGianDong() != null ? ca.getThoiGianDong() : LocalDateTime.now();
        List<HoaDon> hoaDons = hoaDonRepository.findAll().stream()
                .filter(h -> h.getNgayTao() != null &&
                        !h.getNgayTao().isBefore(ca.getThoiGianMo()) &&
                        !h.getNgayTao().isAfter(denThoiGian) &&
                        h.getTrangThai() != null && h.getTrangThai() == 3)
                .collect(Collectors.toList());

        int tongSoHoaDon = hoaDons.size();
        int tongSoSanPhamDaBan = 0;
        for (HoaDon h : hoaDons) {
            if (h.getChiTietHoaDons() != null) {
                for (HoaDonChiTiet dt : h.getChiTietHoaDons()) {
                    tongSoSanPhamDaBan += (dt.getSoLuong() != null ? dt.getSoLuong() : 0);
                }
            }
        }

        BigDecimal tm = ca.getDoanhThuTienMat() != null ? ca.getDoanhThuTienMat() : BigDecimal.ZERO;
        BigDecimal ck = ca.getDoanhThuChuyenKhoan() != null ? ca.getDoanhThuChuyenKhoan() : BigDecimal.ZERO;
        BigDecimal tongDoanhThu = tm.add(ck);

        return CaLamViecDTO.builder()
                .id(ca.getId())
                .maCa(ca.getMaCa())
                .idNhanVien(ca.getNhanVien() != null ? ca.getNhanVien().getId() : null)
                .tenNhanVien(ca.getNhanVien() != null ? (ca.getNhanVien().getHoTen() != null ? ca.getNhanVien().getHoTen() : ca.getNhanVien().getTenDangNhap()) : "Thu ngân")
                .thoiGianMo(ca.getThoiGianMo())
                .thoiGianDong(ca.getThoiGianDong())
                .tienDauCa(ca.getTienDauCa())
                .doanhThuTienMat(tm)
                .doanhThuChuyenKhoan(ck)
                .tongThuKhac(ca.getTongThuKhac())
                .tongChiTrongCa(ca.getTongChiTrongCa())
                .tienCuoiCaHeThong(ca.getTienCuoiCaHeThong())
                .tienCuoiCaThucTe(ca.getTienCuoiCaThucTe())
                .chenhLech(ca.getChenhLech())
                .tongSoHoaDon(tongSoHoaDon)
                .tongSoSanPhamDaBan(tongSoSanPhamDaBan)
                .tongDoanhThuCa(tongDoanhThu)
                .ghiChuMoCa(ca.getGhiChuMoCa())
                .ghiChuBanGiao(ca.getGhiChuBanGiao())
                .trangThai(ca.getTrangThai())
                .buocBanGiao(ca.getBuocBanGiao())
                .idNhanVienNhanCa(ca.getNhanVienNhanCa() != null ? ca.getNhanVienNhanCa().getId() : null)
                .tenNhanVienNhanCa(ca.getNhanVienNhanCa() != null ? (ca.getNhanVienNhanCa().getHoTen() != null ? ca.getNhanVienNhanCa().getHoTen() : ca.getNhanVienNhanCa().getTenDangNhap()) : null)
                .build();
    }
}
