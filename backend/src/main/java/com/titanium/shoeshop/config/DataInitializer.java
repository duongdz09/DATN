package com.titanium.shoeshop.config;

import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ThuongHieuRepository thuongHieuRepository;
    private final DanhMucRepository danhMucRepository;
    private final DeGiayRepository deGiayRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final CoGiayRepository coGiayRepository;
    private final KichCoRepository kichCoRepository;
    private final MauSacRepository mauSacRepository;
    private final SanPhamRepository sanPhamRepository;
    private final SanPhamChiTietRepository sanPhamChiTietRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;

    @Override
    public void run(String... args) throws Exception {
        // 1. Seed ThuongHieu (Brands)
        if (thuongHieuRepository.count() == 0) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Nike").xuatXu("USA").moTa("Nike Inc. - Just do it.").build());
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Adidas").xuatXu("Germany").moTa("Adidas AG - Impossible is nothing.").build());
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Puma").xuatXu("Germany").moTa("Puma SE.").build());
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Biti's Hunter").xuatXu("Vietnam").moTa("Biti's - Nâng niu bàn chân Việt.").build());
        }

        // 2. Seed DanhMuc (Categories)
        if (danhMucRepository.count() == 0) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Chạy Bộ").duongDanTinh("giay-chay-bo").build());
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Bóng Rổ").duongDanTinh("giay-bong-ro").build());
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Sneaker").duongDanTinh("giay-sneaker").build());
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Lười").duongDanTinh("giay-luoi").build());
        }

        // 3. Seed DeGiay (Soles)
        if (deGiayRepository.count() == 0) {
            deGiayRepository.save(DeGiay.builder().tenDeGiay("Đế Cao Su").build());
            deGiayRepository.save(DeGiay.builder().tenDeGiay("Đế Phylon").build());
            deGiayRepository.save(DeGiay.builder().tenDeGiay("Đế Carbon").build());
            deGiayRepository.save(DeGiay.builder().tenDeGiay("Đế TPU").build());
        }

        // 4. Seed ChatLieu (Materials)
        if (chatLieuRepository.count() == 0) {
            chatLieuRepository.save(ChatLieu.builder().tenChatLieu("Da Thật").build());
            chatLieuRepository.save(ChatLieu.builder().tenChatLieu("Vải Lưới (Mesh)").build());
            chatLieuRepository.save(ChatLieu.builder().tenChatLieu("Da Lộn (Suede)").build());
            chatLieuRepository.save(ChatLieu.builder().tenChatLieu("Canvas").build());
        }

        // 5. Seed CoGiay (Collar Heights)
        if (coGiayRepository.count() == 0) {
            coGiayRepository.save(CoGiay.builder().tenCoGiay("Cổ Thấp (Low-top)").build());
            coGiayRepository.save(CoGiay.builder().tenCoGiay("Cổ Trung (Mid-top)").build());
            coGiayRepository.save(CoGiay.builder().tenCoGiay("Cổ Cao (High-top)").build());
        }

        // 6. Seed KichCo (Sizes)
        if (kichCoRepository.count() == 0) {
            for (int size : Arrays.asList(38, 39, 40, 41, 42, 43)) {
                kichCoRepository.save(KichCo.builder().giaTri(size).build());
            }
        }

        // 7. Seed MauSac (Colors)
        if (mauSacRepository.count() == 0) {
            mauSacRepository.save(MauSac.builder().tenMau("Trắng").maHex("#FFFFFF").build());
            mauSacRepository.save(MauSac.builder().tenMau("Đen").maHex("#000000").build());
            mauSacRepository.save(MauSac.builder().tenMau("Đỏ").maHex("#FF0000").build());
            mauSacRepository.save(MauSac.builder().tenMau("Xanh Dương").maHex("#0000FF").build());
            mauSacRepository.save(MauSac.builder().tenMau("Xám").maHex("#808080").build());
        }

        // 8. Seed SanPham & SanPhamChiTiet (A Nike shoe)
        if (sanPhamRepository.count() == 0 && thuongHieuRepository.count() > 0) {
            ThuongHieu brand = thuongHieuRepository.findAll().get(0); // Nike
            DanhMuc cat = danhMucRepository.findAll().get(2); // Sneaker
            DeGiay sole = deGiayRepository.findAll().get(0); // Cao su
            ChatLieu mat = chatLieuRepository.findAll().get(1); // Mesh
            CoGiay collar = coGiayRepository.findAll().get(0); // Low-top

            SanPham sp = SanPham.builder()
                    .tenSanPham("Giày Thể Thao Nike Air Max 90")
                    .duongDanTinh("giay-the-thao-nike-air-max-90")
                    .thuongHieu(brand)
                    .danhMuc(cat)
                    .deGiay(sole)
                    .chatLieu(mat)
                    .coGiay(collar)
                    .moTaChiTiet("Giày thể thao chạy bộ Nike Air Max 90 cao cấp, đệm khí êm ái, thích hợp hoạt động thể thao ngoài trời và đi làm hàng ngày.")
                    .khoiLuongGram(380)
                    .tieuDeSeo("Giày Nike Air Max 90 Chính Hãng, Giá Tốt")
                    .moTaSeo("Mua Giày Nike Air Max 90 Chính Hãng đệm khí siêu êm ái, hỗ trợ vận chuyển nhanh toàn quốc.")
                    .trangThai((byte) 1)
                    .build();

            sp = sanPhamRepository.save(sp);

            // Add images
            hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder()
                    .sanPham(sp)
                    .duongDanAnh("https://images.unsplash.com/photo-1542291026-7eec264c27ff") // Nike shoe red image
                    .laAnhChinh(true)
                    .thuTuHienThi(1)
                    .build());

            // Add variants
            List<KichCo> sizes = kichCoRepository.findAll();
            List<MauSac> colors = mauSacRepository.findAll();

            if (sizes.size() >= 2 && colors.size() >= 2) {
                // Red, size 40
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder()
                        .sanPham(sp)
                        .maSku("NKE-AM90-RED-40")
                        .kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().orElse(sizes.get(0)))
                        .mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().orElse(colors.get(0)))
                        .giaNiemYet(new BigDecimal("2800000"))
                        .giaBan(new BigDecimal("2500000"))
                        .soLuongTon(15)
                        .mucTonKhoToiThieu(5)
                        .build());

                // Black, size 42
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder()
                        .sanPham(sp)
                        .maSku("NKE-AM90-BLK-42")
                        .kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().orElse(sizes.get(0)))
                        .mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().orElse(colors.get(0)))
                        .giaNiemYet(new BigDecimal("2800000"))
                        .giaBan(new BigDecimal("2400000"))
                        .soLuongTon(22)
                        .mucTonKhoToiThieu(5)
                        .build());
            }
        }
    }
}
