package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.LichLamViecDTO;
import com.titanium.shoeshop.entity.LichLamViec;
import com.titanium.shoeshop.entity.NguoiDung;
import com.titanium.shoeshop.repository.LichLamViecRepository;
import com.titanium.shoeshop.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LichLamViecService {

    private final LichLamViecRepository lichLamViecRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Transactional
    public Map<String, Object> getLichTuan(Long idNhanVien, LocalDate dateInWeek) {
        try {
            if (dateInWeek == null) {
                dateInWeek = LocalDate.now();
            }

            LocalDate tuNgay = dateInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate denNgay = dateInWeek.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

            List<LichLamViec> list;
            if (idNhanVien != null) {
                list = lichLamViecRepository.findByNhanVien_IdAndNgayLamViecBetweenOrderByNgayLamViecAsc(idNhanVien, tuNgay, denNgay);
            } else {
                list = lichLamViecRepository.findByNgayLamViecBetweenOrderByNgayLamViecAsc(tuNgay, denNgay);
            }

            if (list == null || list.isEmpty()) {
                list = seedMockLichTuan(idNhanVien, tuNgay);
            }

            BigDecimal tongGioDuKien = BigDecimal.ZERO;
            int countCaSang = 0;
            int countCaChieu = 0;
            int countCaToi = 0;
            int countTodayShifts = 0;

            LocalDate today = LocalDate.now();

            if (list != null) {
                for (LichLamViec l : list) {
                    if (l != null && l.getLoaiCa() != null && !"NGAY_NGHI".equalsIgnoreCase(l.getLoaiCa())) {
                        tongGioDuKien = tongGioDuKien.add(l.getSoGio() != null ? l.getSoGio() : BigDecimal.ZERO);
                        if ("CA_SANG".equalsIgnoreCase(l.getLoaiCa())) countCaSang++;
                        else if ("CA_CHIEU".equalsIgnoreCase(l.getLoaiCa())) countCaChieu++;
                        else if ("CA_TOI".equalsIgnoreCase(l.getLoaiCa())) countCaToi++;

                        if (today.equals(l.getNgayLamViec())) {
                            countTodayShifts++;
                        }
                    }
                }
            }

            List<LichLamViecDTO> dtoList = new ArrayList<>();
            if (list != null) {
                for (LichLamViec l : list) {
                    if (l != null) {
                        dtoList.add(convertToDTO(l));
                    }
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("tuNgay", tuNgay.toString());
            response.put("denNgay", denNgay.toString());
            response.put("tongGioDuKien", tongGioDuKien);
            response.put("dinhMucNgay", new BigDecimal("4.0"));
            response.put("countCaSang", countCaSang);
            response.put("countCaChieu", countCaChieu);
            response.put("countCaToi", countCaToi);
            response.put("countTodayShifts", countTodayShifts);
            response.put("danhSachLich", dtoList);

            return response;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi tải lịch làm việc: " + e.getMessage(), e);
        }
    }

    @Transactional
    public List<LichLamViec> seedMockLichTuan(Long idNhanVien, LocalDate startMonday) {
        NguoiDung nhanVien;
        if (idNhanVien != null) {
            nhanVien = nguoiDungRepository.findById(idNhanVien).orElse(null);
        } else {
            nhanVien = nguoiDungRepository.findAll().stream().findFirst().orElse(null);
        }

        if (nhanVien == null) return Collections.emptyList();

        List<LichLamViec> result = new ArrayList<>();
        String[] loaiCas = {"CA_SANG", "CA_CHIEU", "CA_SANG", "CA_TOI", "CA_CHIEU", "CA_SANG", "CA_TOI"};
        String[] tenCas = {"Ca sáng (8h - 12h)", "Ca chiều (12h - 17h)", "Ca sáng (8h - 12h)", "Ca tối (17h - 22h)", "Ca chiều (12h - 17h)", "Ca sáng (8h - 12h)", "Ca tối (17h - 22h)"};
        String[] gioBDs = {"08:00", "12:00", "08:00", "17:00", "12:00", "08:00", "17:00"};
        String[] gioKTs = {"12:00", "17:00", "12:00", "22:00", "17:00", "12:00", "22:00"};
        double[] gios = {4.0, 5.0, 4.0, 5.0, 5.0, 4.0, 5.0};

        for (int i = 0; i < 7; i++) {
            LocalDate d = startMonday.plusDays(i);
            LichLamViec l = LichLamViec.builder()
                    .nhanVien(nhanVien)
                    .ngayLamViec(d)
                    .loaiCa(loaiCas[i])
                    .tenCa(tenCas[i])
                    .gioBatDau(gioBDs[i])
                    .gioKetThuc(gioKTs[i])
                    .soGio(BigDecimal.valueOf(gios[i]))
                    .ghiChu("Ca phân công tiêu chuẩn")
                    .trangThai(1)
                    .build();
            result.add(lichLamViecRepository.save(l));
        }

        return result;
    }

    private LichLamViecDTO convertToDTO(LichLamViec l) {
        String ten = null;
        try {
            if (l.getNhanVien() != null) {
                ten = l.getNhanVien().getHoTen();
            }
        } catch (Exception ignored) {}

        return LichLamViecDTO.builder()
                .id(l.getId())
                .idNhanVien(l.getNhanVien() != null ? l.getNhanVien().getId() : null)
                .tenNhanVien(ten)
                .ngayLamViec(l.getNgayLamViec())
                .loaiCa(l.getLoaiCa())
                .tenCa(l.getTenCa())
                .gioBatDau(l.getGioBatDau())
                .gioKetThuc(l.getGioKetThuc())
                .soGio(l.getSoGio())
                .ghiChu(l.getGhiChu())
                .trangThai(l.getTrangThai())
                .build();
    }
}
