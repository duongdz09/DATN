package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.DanhGiaSanPhamDTO;
import com.titanium.shoeshop.dto.PhanHoiDanhGiaRequest;
import com.titanium.shoeshop.dto.TaoDanhGiaRequest;
import com.titanium.shoeshop.dto.ThongKeDanhGiaSanPhamDTO;
import com.titanium.shoeshop.dto.ThongKeTongQuanDanhGiaDTO;
import com.titanium.shoeshop.entity.DanhGiaSanPham;
import com.titanium.shoeshop.entity.HoaDon;
import com.titanium.shoeshop.entity.HinhAnhSanPham;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.entity.SanPham;
import com.titanium.shoeshop.repository.DanhGiaSanPhamRepository;
import com.titanium.shoeshop.repository.HinhAnhSanPhamRepository;
import com.titanium.shoeshop.repository.HoaDonChiTietRepository;
import com.titanium.shoeshop.repository.HoaDonRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import com.titanium.shoeshop.repository.SanPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DanhGiaSanPhamService {

    private final DanhGiaSanPhamRepository danhGiaSanPhamRepository;
    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Transactional(readOnly = true)
    public ThongKeTongQuanDanhGiaDTO getThongKeTongQuan() {
        List<DanhGiaSanPham> all = danhGiaSanPhamRepository.findAll();
        long total = all.size();

        if (total == 0) {
            return ThongKeTongQuanDanhGiaDTO.builder()
                    .tongSoDanhGia(0L)
                    .diemTrungBinhToanSan(5.0)
                    .soDanhGia5Sao(0L)
                    .tyLe5Sao(100.0)
                    .soDanhGiaChuaPhanHoi(0L)
                    .soSanPhamCoDanhGia(0L)
                    .soDanhGiaCoHinhAnh(0L)
                    .build();
        }

        double avg = all.stream().mapToInt(DanhGiaSanPham::getSoSao).average().orElse(5.0);
        double roundedAvg = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();

        long count5 = all.stream().filter(r -> r.getSoSao() != null && r.getSoSao() == 5).count();
        double rate5 = BigDecimal.valueOf((double) count5 / total * 100).setScale(1, RoundingMode.HALF_UP).doubleValue();

        long unreplied = all.stream().filter(r -> r.getPhanHoiAdmin() == null || r.getPhanHoiAdmin().trim().isEmpty()).count();

        long distinctProducts = all.stream()
                .map(r -> r.getSanPham() != null ? r.getSanPham().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        long withPhotos = all.stream()
                .filter(r -> r.getHinhAnh() != null && !r.getHinhAnh().trim().isEmpty() && !r.getHinhAnh().equals("[]"))
                .count();

        return ThongKeTongQuanDanhGiaDTO.builder()
                .tongSoDanhGia(total)
                .diemTrungBinhToanSan(roundedAvg)
                .soDanhGia5Sao(count5)
                .tyLe5Sao(rate5)
                .soDanhGiaChuaPhanHoi(unreplied)
                .soSanPhamCoDanhGia(distinctProducts)
                .soDanhGiaCoHinhAnh(withPhotos)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ThongKeDanhGiaSanPhamDTO> getThongKeDanhGiaTheoSanPham(String keyword) {
        List<SanPham> sanPhams = sanPhamRepository.findAll();
        List<ThongKeDanhGiaSanPhamDTO> result = new ArrayList<>();

        String kw = (keyword != null) ? keyword.trim().toLowerCase() : "";

        for (SanPham sp : sanPhams) {
            String name = sp.getTenSanPham() != null ? sp.getTenSanPham() : "";
            String code = sp.getMaSanPham() != null ? sp.getMaSanPham() : "";

            if (!kw.isEmpty() && !name.toLowerCase().contains(kw) && !code.toLowerCase().contains(kw)) {
                continue;
            }

            List<DanhGiaSanPham> reviews = danhGiaSanPhamRepository.findBySanPhamIdOrderByNgayTaoDesc(sp.getId());
            
            long totalCount = reviews.size();
            double roundedAvg = 5.0;
            LocalDateTime latestDate = null;
            long c5 = 0, c4 = 0, c3 = 0, c2 = 0, c1 = 0, withImgs = 0, unrep = 0;

            if (!reviews.isEmpty()) {
                double avg = reviews.stream()
                        .mapToInt(DanhGiaSanPham::getSoSao)
                        .average()
                        .orElse(5.0);
                
                roundedAvg = BigDecimal.valueOf(avg)
                        .setScale(1, RoundingMode.HALF_UP)
                        .doubleValue();

                latestDate = reviews.get(0).getNgayTao();

                for (DanhGiaSanPham r : reviews) {
                    int s = r.getSoSao() != null ? r.getSoSao() : 5;
                    if (s == 5) c5++;
                    else if (s == 4) c4++;
                    else if (s == 3) c3++;
                    else if (s == 2) c2++;
                    else if (s == 1) c1++;

                    if (r.getHinhAnh() != null && !r.getHinhAnh().trim().isEmpty() && !r.getHinhAnh().equals("[]")) {
                        withImgs++;
                    }
                    if (r.getPhanHoiAdmin() == null || r.getPhanHoiAdmin().trim().isEmpty()) {
                        unrep++;
                    }
                }
            }

            List<HinhAnhSanPham> imgs = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
            String mainImg = null;
            if (!imgs.isEmpty()) {
                mainImg = imgs.stream()
                        .filter(img -> Boolean.TRUE.equals(img.getLaAnhChinh()))
                        .map(HinhAnhSanPham::getDuongDanAnh)
                        .findFirst()
                        .orElse(imgs.get(0).getDuongDanAnh());
            }

            result.add(ThongKeDanhGiaSanPhamDTO.builder()
                    .idSanPham(sp.getId())
                    .tenSanPham(sp.getTenSanPham())
                    .maSanPham(sp.getMaSanPham())
                    .anhSanPham(mainImg)
                    .soDanhGia(totalCount)
                    .diemTrungBinh(roundedAvg)
                    .moiNhat(latestDate)
                    .soSao5(c5)
                    .soSao4(c4)
                    .soSao3(c3)
                    .soSao2(c2)
                    .soSao1(c1)
                    .coHinhAnh(withImgs)
                    .chuaPhanHoi(unrep)
                    .build());
        }

        result.sort((a, b) -> {
            if (a.getMoiNhat() == null && b.getMoiNhat() == null) return b.getIdSanPham().compareTo(a.getIdSanPham());
            if (a.getMoiNhat() == null) return 1;
            if (b.getMoiNhat() == null) return -1;
            return b.getMoiNhat().compareTo(a.getMoiNhat());
        });

        return result;
    }

    @Transactional(readOnly = true)
    public ThongKeDanhGiaSanPhamDTO getThongKeChiTietSanPham(Long idSanPham) {
        SanPham sp = sanPhamRepository.findById(idSanPham)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm id: " + idSanPham));

        List<DanhGiaSanPham> reviews = danhGiaSanPhamRepository.findBySanPhamIdAndTrangThaiOrderByNgayTaoDesc(idSanPham, 1);
        long total = reviews.size();
        double avg = reviews.stream().mapToInt(DanhGiaSanPham::getSoSao).average().orElse(5.0);
        double roundedAvg = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();

        long c5 = 0, c4 = 0, c3 = 0, c2 = 0, c1 = 0, withImgs = 0, unrep = 0;
        LocalDateTime latest = null;

        if (!reviews.isEmpty()) {
            latest = reviews.get(0).getNgayTao();
            for (DanhGiaSanPham r : reviews) {
                int s = r.getSoSao() != null ? r.getSoSao() : 5;
                if (s == 5) c5++;
                else if (s == 4) c4++;
                else if (s == 3) c3++;
                else if (s == 2) c2++;
                else if (s == 1) c1++;

                if (r.getHinhAnh() != null && !r.getHinhAnh().trim().isEmpty() && !r.getHinhAnh().equals("[]")) {
                    withImgs++;
                }
                if (r.getPhanHoiAdmin() == null || r.getPhanHoiAdmin().trim().isEmpty()) {
                    unrep++;
                }
            }
        }

        List<HinhAnhSanPham> imgs = hinhAnhSanPhamRepository.findBySanPhamId(sp.getId());
        String mainImg = null;
        if (!imgs.isEmpty()) {
            mainImg = imgs.stream()
                    .filter(img -> Boolean.TRUE.equals(img.getLaAnhChinh()))
                    .map(HinhAnhSanPham::getDuongDanAnh)
                    .findFirst()
                    .orElse(imgs.get(0).getDuongDanAnh());
        }

        return ThongKeDanhGiaSanPhamDTO.builder()
                .idSanPham(sp.getId())
                .tenSanPham(sp.getTenSanPham())
                .maSanPham(sp.getMaSanPham())
                .anhSanPham(mainImg)
                .soDanhGia(total)
                .diemTrungBinh(roundedAvg)
                .moiNhat(latest)
                .soSao5(c5)
                .soSao4(c4)
                .soSao3(c3)
                .soSao2(c2)
                .soSao1(c1)
                .coHinhAnh(withImgs)
                .chuaPhanHoi(unrep)
                .build();
    }

    @Transactional(readOnly = true)
    public List<DanhGiaSanPhamDTO> getAllDanhGia(String keyword, Integer soSao, Integer trangThai, Boolean daPhanHoi, Long idSanPham) {
        List<DanhGiaSanPham> all = danhGiaSanPhamRepository.findAllByOrderByNgayTaoDesc();

        String kw = (keyword != null) ? keyword.trim().toLowerCase() : "";

        return all.stream()
                .filter(r -> {
                    if (idSanPham != null && (r.getSanPham() == null || !r.getSanPham().getId().equals(idSanPham))) {
                        return false;
                    }
                    if (soSao != null && !r.getSoSao().equals(soSao)) {
                        return false;
                    }
                    if (trangThai != null && !r.getTrangThai().equals(trangThai)) {
                        return false;
                    }
                    if (daPhanHoi != null) {
                        boolean hasReply = r.getPhanHoiAdmin() != null && !r.getPhanHoiAdmin().trim().isEmpty();
                        if (daPhanHoi && !hasReply) return false;
                        if (!daPhanHoi && hasReply) return false;
                    }
                    if (!kw.isEmpty()) {
                        String spName = r.getSanPham() != null && r.getSanPham().getTenSanPham() != null ? r.getSanPham().getTenSanPham().toLowerCase() : "";
                        String spCode = r.getSanPham() != null && r.getSanPham().getMaSanPham() != null ? r.getSanPham().getMaSanPham().toLowerCase() : "";
                        String uName = r.getNguoiDung() != null && r.getNguoiDung().getHoTen() != null ? r.getNguoiDung().getHoTen().toLowerCase() : "";
                        String uUser = r.getNguoiDung() != null && r.getNguoiDung().getTenDangNhap() != null ? r.getNguoiDung().getTenDangNhap().toLowerCase() : "";
                        String uPhone = r.getNguoiDung() != null && r.getNguoiDung().getSoDienThoai() != null ? r.getNguoiDung().getSoDienThoai().toLowerCase() : "";
                        String content = r.getNoiDung() != null ? r.getNoiDung().toLowerCase() : "";
                        String orderCode = r.getHoaDon() != null && r.getHoaDon().getMaHoaDon() != null ? r.getHoaDon().getMaHoaDon().toLowerCase() : "";

                        return spName.contains(kw) || spCode.contains(kw) || uName.contains(kw) || uUser.contains(kw) || uPhone.contains(kw) || content.contains(kw) || orderCode.contains(kw);
                    }
                    return true;
                })
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DanhGiaSanPhamDTO> getDanhSachDanhGiaBySanPham(Long idSanPham, Integer soSao, Integer trangThai) {
        List<DanhGiaSanPham> list;

        if (soSao != null && trangThai != null) {
            list = danhGiaSanPhamRepository.findBySanPhamIdAndSoSaoAndTrangThaiOrderByNgayTaoDesc(idSanPham, soSao, trangThai);
        } else if (soSao != null) {
            list = danhGiaSanPhamRepository.findBySanPhamIdAndSoSaoOrderByNgayTaoDesc(idSanPham, soSao);
        } else if (trangThai != null) {
            list = danhGiaSanPhamRepository.findBySanPhamIdAndTrangThaiOrderByNgayTaoDesc(idSanPham, trangThai);
        } else {
            list = danhGiaSanPhamRepository.findBySanPhamIdOrderByNgayTaoDesc(idSanPham);
        }

        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional
    public DanhGiaSanPhamDTO taoDanhGia(TaoDanhGiaRequest request) {
        SanPham sp = null;
        if (request.getIdSanPham() != null) {
            sp = sanPhamRepository.findById(request.getIdSanPham()).orElse(null);
            if (sp == null) {
                // Kiểm tra nếu idSanPham truyền vào là ID biến thể (SanPhamChiTiet)
                var variantOpt = sanPhamChiTietRepository.findById(request.getIdSanPham());
                if (variantOpt.isPresent() && variantOpt.get().getSanPham() != null) {
                    sp = variantOpt.get().getSanPham();
                }
            }
            if (sp == null) {
                // Kiểm tra nếu idSanPham truyền vào là ID chi tiết hóa đơn (HoaDonChiTiet)
                var detailOpt = hoaDonChiTietRepository.findById(request.getIdSanPham());
                if (detailOpt.isPresent() && detailOpt.get().getSanPhamChiTiet() != null && detailOpt.get().getSanPhamChiTiet().getSanPham() != null) {
                    sp = detailOpt.get().getSanPhamChiTiet().getSanPham();
                }
            }
        }

        if (sp == null && request.getIdHoaDon() != null) {
            var details = hoaDonChiTietRepository.findByHoaDonId(request.getIdHoaDon());
            if (!details.isEmpty() && details.get(0).getSanPhamChiTiet() != null && details.get(0).getSanPhamChiTiet().getSanPham() != null) {
                sp = details.get(0).getSanPhamChiTiet().getSanPham();
            }
        }

        if (sp == null) {
            List<SanPham> list = sanPhamRepository.findAll();
            if (!list.isEmpty()) {
                sp = list.get(0);
            } else {
                throw new RuntimeException("Không tìm thấy sản phẩm hợp lệ để đánh giá!");
            }
        }

        NguoiDung user = null;
        if (request.getIdNguoiDung() != null) {
            user = nguoiDungRepository.findById(request.getIdNguoiDung()).orElse(null);
        }

        HoaDon order = null;
        if (request.getIdHoaDon() != null) {
            order = hoaDonRepository.findById(request.getIdHoaDon()).orElse(null);
            if (user == null && order != null && order.getKhachHang() != null) {
                user = order.getKhachHang();
            }
        }

        int stars = (request.getSoSao() != null && request.getSoSao() >= 1 && request.getSoSao() <= 5) ? request.getSoSao() : 5;

        DanhGiaSanPham entity = DanhGiaSanPham.builder()
                .sanPham(sp)
                .nguoiDung(user)
                .hoaDon(order)
                .soSao(stars)
                .noiDung(request.getNoiDung())
                .hinhAnh(request.getHinhAnh())
                .trangThai(1)
                .ngayTao(LocalDateTime.now())
                .build();

        entity = danhGiaSanPhamRepository.save(entity);
        return convertToDTO(entity);
    }

    @Transactional
    public DanhGiaSanPhamDTO phanHoiDanhGia(Long id, PhanHoiDanhGiaRequest request) {
        DanhGiaSanPham dg = danhGiaSanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá id: " + id));

        dg.setPhanHoiAdmin(request.getPhanHoiAdmin());
        dg.setThoiGianPhanHoi(LocalDateTime.now());

        dg = danhGiaSanPhamRepository.save(dg);
        return convertToDTO(dg);
    }

    @Transactional
    public DanhGiaSanPhamDTO xoaPhanHoi(Long id) {
        DanhGiaSanPham dg = danhGiaSanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá id: " + id));

        dg.setPhanHoiAdmin(null);
        dg.setThoiGianPhanHoi(null);

        dg = danhGiaSanPhamRepository.save(dg);
        return convertToDTO(dg);
    }

    @Transactional
    public DanhGiaSanPhamDTO doiTrangThai(Long id, Integer trangThai) {
        DanhGiaSanPham dg = danhGiaSanPhamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá id: " + id));

        dg.setTrangThai(trangThai != null ? trangThai : (dg.getTrangThai() == 1 ? 0 : 1));
        dg = danhGiaSanPhamRepository.save(dg);
        return convertToDTO(dg);
    }

    @Transactional
    public void xoaDanhGia(Long id) {
        if (!danhGiaSanPhamRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy đánh giá id: " + id);
        }
        danhGiaSanPhamRepository.deleteById(id);
    }

    private DanhGiaSanPhamDTO convertToDTO(DanhGiaSanPham dg) {
        List<HinhAnhSanPham> imgs = dg.getSanPham() != null ? hinhAnhSanPhamRepository.findBySanPhamId(dg.getSanPham().getId()) : Collections.emptyList();
        String mainImg = null;
        if (!imgs.isEmpty()) {
            mainImg = imgs.stream()
                    .filter(img -> Boolean.TRUE.equals(img.getLaAnhChinh()))
                    .map(HinhAnhSanPham::getDuongDanAnh)
                    .findFirst()
                    .orElse(imgs.get(0).getDuongDanAnh());
        }

        return DanhGiaSanPhamDTO.builder()
                .id(dg.getId())
                .idSanPham(dg.getSanPham() != null ? dg.getSanPham().getId() : null)
                .tenSanPham(dg.getSanPham() != null ? dg.getSanPham().getTenSanPham() : null)
                .maSanPham(dg.getSanPham() != null ? dg.getSanPham().getMaSanPham() : null)
                .anhSanPham(mainImg)
                .idNguoiDung(dg.getNguoiDung() != null ? dg.getNguoiDung().getId() : null)
                .tenNguoiDung(dg.getNguoiDung() != null ? (dg.getNguoiDung().getHoTen() != null ? dg.getNguoiDung().getHoTen() : dg.getNguoiDung().getTenDangNhap()) : "Khách hàng")
                .soDienThoaiNguoiDung(dg.getNguoiDung() != null ? dg.getNguoiDung().getSoDienThoai() : null)
                .anhDaiDienNguoiDung(dg.getNguoiDung() != null ? dg.getNguoiDung().getAnhDaiDien() : null)
                .idHoaDon(dg.getHoaDon() != null ? dg.getHoaDon().getId() : null)
                .maHoaDon(dg.getHoaDon() != null ? dg.getHoaDon().getMaHoaDon() : null)
                .soSao(dg.getSoSao())
                .noiDung(dg.getNoiDung())
                .hinhAnh(dg.getHinhAnh())
                .phanHoiAdmin(dg.getPhanHoiAdmin())
                .thoiGianPhanHoi(dg.getThoiGianPhanHoi())
                .trangThai(dg.getTrangThai())
                .ngayTao(dg.getNgayTao())
                .build();
    }
}
