package com.titanium.shoeshop.config;

import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Profile("dev")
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
    private final VaiTroRepository vaiTroRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final VoucherRepository voucherRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final PhieuNhapKhoRepository phieuNhapKhoRepository;
    private final PhieuNhapKhoChiTietRepository phieuNhapKhoChiTietRepository;
    private final KenhChatRepository kenhChatRepository;
    private final TinNhanChatRepository tinNhanChatRepository;
    private final CaLamViecRepository caLamViecRepository;
    private final DiaChiKhachHangRepository diaChiKhachHangRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 0. Seed VaiTro (Roles)
        if (vaiTroRepository.count() == 0) {
            vaiTroRepository.save(VaiTro.builder().tenVaiTro("ADMIN").moTa("Quản trị hệ thống").build());
            vaiTroRepository.save(VaiTro.builder().tenVaiTro("STAFF").moTa("Nhân viên bán hàng").build());
            vaiTroRepository.save(VaiTro.builder().tenVaiTro("CUSTOMER").moTa("Khách hàng mua sắm").build());
        }

        // 0.1 Seed Users (NguoiDung)
        if (nguoiDungRepository.count() == 0) {
            VaiTro adminRole = vaiTroRepository.findByTenVaiTro("ADMIN").orElse(null);
            VaiTro customerRole = vaiTroRepository.findByTenVaiTro("CUSTOMER").orElse(null);
            VaiTro staffRole = vaiTroRepository.findByTenVaiTro("STAFF").orElse(null);
            
            if (adminRole != null) {
                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("admin")
                        .matKhau("123456")
                        .email("admin@shoeshop.com")
                        .hoTen("Quản trị viên")
                        .soDienThoai("0999999999")
                        .vaiTro(adminRole)
                        .trangThaiHoatDong(true)
                        .build());
            }

            if (staffRole != null) {
                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("staff1")
                        .matKhau("123456")
                        .email("staff1@shoeshop.com")
                        .hoTen("Nguyễn Văn Nhân")
                        .soDienThoai("0988888888")
                        .vaiTro(staffRole)
                        .trangThaiHoatDong(true)
                        .build());

                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("staff2")
                        .matKhau("123456")
                        .email("staff2@shoeshop.com")
                        .hoTen("Lê Thị Viên")
                        .soDienThoai("0977777777")
                        .vaiTro(staffRole)
                        .trangThaiHoatDong(true)
                        .build());
            }
            
            if (customerRole != null) {
                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("khiemnv")
                        .matKhau("123456")
                        .email("khiemnv@gmail.com")
                        .hoTen("Nguyễn Văn Khiêm")
                        .soDienThoai("0912345678")
                        .vaiTro(customerRole)
                        .diemTichLuy(450)
                        .hangThanhVien("GOLD")
                        .trangThaiHoatDong(true)
                        .build());

                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("hoangth")
                        .matKhau("123456")
                        .email("hoangth@gmail.com")
                        .hoTen("Trần Huy Hoàng")
                        .soDienThoai("0987654321")
                        .vaiTro(customerRole)
                        .diemTichLuy(120)
                        .hangThanhVien("SILVER")
                        .trangThaiHoatDong(true)
                        .build());

                nguoiDungRepository.save(NguoiDung.builder()
                        .tenDangNhap("phuongltt")
                        .matKhau("123456")
                        .email("phuongltt@gmail.com")
                        .hoTen("Lê Thị Thanh Phương")
                        .soDienThoai("0934567890")
                        .vaiTro(customerRole)
                        .diemTichLuy(1200)
                        .hangThanhVien("DIAMOND")
                        .trangThaiHoatDong(true)
                        .build());
            }
        }

        // 1. Seed ThuongHieu (Brands)
        if (thuongHieuRepository.findByTenThuongHieu("Nike").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Nike").xuatXu("USA").moTa("Nike Inc. - Just do it.").build());
        }
        if (thuongHieuRepository.findByTenThuongHieu("Adidas").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Adidas").xuatXu("Germany").moTa("Adidas AG - Impossible is nothing.").build());
        }
        if (thuongHieuRepository.findByTenThuongHieu("Puma").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Puma").xuatXu("Germany").moTa("Puma SE.").build());
        }
        if (thuongHieuRepository.findByTenThuongHieu("Biti's Hunter").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Biti's Hunter").xuatXu("Vietnam").moTa("Biti's - Nâng niu bàn chân Việt.").build());
        }
        if (thuongHieuRepository.findByTenThuongHieu("Salomon").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Salomon").xuatXu("France").moTa("Salomon Group - Time to play.").build());
        }
        if (thuongHieuRepository.findByTenThuongHieu("Reebok").isEmpty()) {
            thuongHieuRepository.save(ThuongHieu.builder().tenThuongHieu("Reebok").xuatXu("USA").moTa("Reebok International Limited.").build());
        }

        // 2. Seed DanhMuc (Categories)
        if (danhMucRepository.findByTenDanhMuc("Giày Chạy Bộ").isEmpty()) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Chạy Bộ").duongDanTinh("giay-chay-bo").build());
        }
        if (danhMucRepository.findByTenDanhMuc("Giày Bóng Rổ").isEmpty()) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Bóng Rổ").duongDanTinh("giay-bong-ro").build());
        }
        if (danhMucRepository.findByTenDanhMuc("Giày Sneaker").isEmpty()) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Sneaker").duongDanTinh("giay-sneaker").build());
        }
        if (danhMucRepository.findByTenDanhMuc("Giày Trail").isEmpty()) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Trail").duongDanTinh("giay-trail").build());
        }
        if (danhMucRepository.findByTenDanhMuc("Giày Tập Luyện").isEmpty()) {
            danhMucRepository.save(DanhMuc.builder().tenDanhMuc("Giày Tập Luyện").duongDanTinh("giay-tap-luyen").build());
        }

        // 3. Seed DeGiay (Soles)
        List<String> solesToSeed = Arrays.asList("Đế Cao Su", "Đế Phylon", "Đế Carbon", "Đế TPU");
        for (String soleName : solesToSeed) {
            if (deGiayRepository.findAll().stream().noneMatch(s -> s.getTenDeGiay().equalsIgnoreCase(soleName))) {
                deGiayRepository.save(DeGiay.builder().tenDeGiay(soleName).build());
            }
        }

        // 4. Seed ChatLieu (Materials)
        List<String> matsToSeed = Arrays.asList("Da Thật", "Vải Lưới (Mesh)", "Da Lộn (Suede)", "Canvas");
        for (String matName : matsToSeed) {
            if (chatLieuRepository.findAll().stream().noneMatch(m -> m.getTenChatLieu().equalsIgnoreCase(matName))) {
                chatLieuRepository.save(ChatLieu.builder().tenChatLieu(matName).build());
            }
        }

        // 5. Seed CoGiay (Collar Heights)
        List<String> collarsToSeed = Arrays.asList("Cổ Thấp (Low-top)", "Cổ Trung (Mid-top)", "Cổ Cao (High-top)");
        for (String collarName : collarsToSeed) {
            if (coGiayRepository.findAll().stream().noneMatch(c -> c.getTenCoGiay().equalsIgnoreCase(collarName))) {
                coGiayRepository.save(CoGiay.builder().tenCoGiay(collarName).build());
            }
        }

        // 6. Seed KichCo (Sizes)
        for (int size : Arrays.asList(38, 39, 40, 41, 42, 43)) {
            if (kichCoRepository.findByGiaTri(size).isEmpty()) {
                kichCoRepository.save(KichCo.builder().giaTri(size).build());
            }
        }

        // 7. Seed MauSac (Colors)
        List<String> colorsToSeed = Arrays.asList("Trắng", "Đen", "Đỏ", "Xanh Dương", "Xám");
        List<String> hexCodes = Arrays.asList("#FFFFFF", "#000000", "#FF0000", "#0000FF", "#808080");
        for (int i = 0; i < colorsToSeed.size(); i++) {
            String colorName = colorsToSeed.get(i);
            String hex = hexCodes.get(i);
            if (mauSacRepository.findByTenMau(colorName).isEmpty()) {
                mauSacRepository.save(MauSac.builder().tenMau(colorName).maHex(hex).build());
            }
        }

        // 8. Seed SanPham & SanPhamChiTiet
        if (thuongHieuRepository.count() > 0) {
            List<ThuongHieu> brands = thuongHieuRepository.findAll();
            List<DanhMuc> cats = danhMucRepository.findAll();
            List<DeGiay> soles = deGiayRepository.findAll();
            List<ChatLieu> mats = chatLieuRepository.findAll();
            List<CoGiay> collars = coGiayRepository.findAll();
            List<KichCo> sizes = kichCoRepository.findAll();
            List<MauSac> colors = mauSacRepository.findAll();

            // Product 1: Nike Air Max 90
            if (sanPhamRepository.findByDuongDanTinh("giay-the-thao-nike-air-max-90").isEmpty()) {
                SanPham sp1 = SanPham.builder()
                        .tenSanPham("Giày Thể Thao Nike Air Max 90")
                        .duongDanTinh("giay-the-thao-nike-air-max-90")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày thể thao chạy bộ Nike Air Max 90 cao cấp, đệm khí êm ái, thích hợp hoạt động thể thao ngoài trời và đi làm hàng ngày.")
                        .khoiLuongGram(380)
                        .tieuDeSeo("Giày Nike Air Max 90 Chính Hãng, Giá Tốt")
                        .moTaSeo("Mua Giày Nike Air Max 90 Chính Hãng đệm khí siêu êm ái, hỗ trợ vận chuyển nhanh toàn quốc.")
                        .trangThai((byte) 1)
                        .gioiTinh(GioiTinh.NAM)
                        .build();
                sp1 = sanPhamRepository.save(sp1);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp1).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+'07+LV8.avif").laAnhChinh(true).thuTuHienThi(1).build());

                // Add variants sp1
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-RED-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2500000")).giaNhap(new BigDecimal("1500000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2400000")).giaNhap(new BigDecimal("1400000")).soLuongTon(22).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2500000")).giaNhap(new BigDecimal("1500000")).soLuongTon(3).mucTonKhoToiThieu(5).build());
            }

            // Product 2: Adidas Ultraboost 22
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-bo-adidas-ultraboost-22").isEmpty()) {
                SanPham sp2 = SanPham.builder()
                        .tenSanPham("Giày Chạy Bộ Adidas Ultraboost 22")
                        .duongDanTinh("giay-chay-bo-adidas-ultraboost-22")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Chạy Bộ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy bộ chuyên nghiệp Adidas Ultraboost 22 nâng tầm trải nghiệm chạy bộ hàng ngày của bạn.")
                        .khoiLuongGram(310)
                        .tieuDeSeo("Giày Adidas Ultraboost 22 chính hãng")
                        .moTaSeo("Giày Adidas Ultraboost 22 đế Boost phản hồi lực cực tốt.")
                        .trangThai((byte) 1)
                        .gioiTinh(GioiTinh.NU)
                        .build();
                sp2 = sanPhamRepository.save(sp2);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp2).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif").laAnhChinh(true).thuTuHienThi(1).build());

                // Add variants sp2
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3900000")).giaNhap(new BigDecimal("2300000")).soLuongTon(8).mucTonKhoToiThieu(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-BLK-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3900000")).giaNhap(new BigDecimal("2300000")).soLuongTon(12).mucTonKhoToiThieu(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-BLU-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xanh Dương")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3800000")).giaNhap(new BigDecimal("2200000")).soLuongTon(0).mucTonKhoToiThieu(3).build());
            }

            // Product 3: Puma Cali Classic
            if (sanPhamRepository.findByDuongDanTinh("giay-sneaker-puma-cali-classic").isEmpty()) {
                SanPham sp3 = SanPham.builder()
                        .tenSanPham("Giày Sneaker Puma Cali Classic")
                        .duongDanTinh("giay-sneaker-puma-cali-classic")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Puma")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Da Thật")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày thời trang Puma Cali mang nét thiết kế cổ điển phong cách bờ Tây nước Mỹ năng động, thanh lịch.")
                        .khoiLuongGram(340)
                        .tieuDeSeo("Giày Puma Cali Classic thời thượng")
                        .moTaSeo("Độc quyền giày Puma Cali chất liệu da thật cực mềm, đế cao su bám tốt, trẻ trung.")
                        .trangThai((byte) 1)
                        .build();
                sp3 = sanPhamRepository.save(sp3);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp3).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-sneaker/Giày-Thể-Thao-Homura-OG+-Unisex.avif").laAnhChinh(true).thuTuHienThi(1).build());

                // Add variants sp3
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp3).maSku("PMA-CALI-WHT-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2200000")).giaBan(new BigDecimal("1950000")).giaNhap(new BigDecimal("1150000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp3).maSku("PMA-CALI-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2200000")).giaBan(new BigDecimal("1950000")).giaNhap(new BigDecimal("1150000")).soLuongTon(18).mucTonKhoToiThieu(5).build());
            }

            // Product 4: Biti's Hunter Street
            if (sanPhamRepository.findByDuongDanTinh("giay-di-hoc-bitis-hunter-street").isEmpty()) {
                SanPham sp4 = SanPham.builder()
                        .tenSanPham("Giày Đi Học Biti's Hunter Street")
                        .duongDanTinh("giay-di-hoc-bitis-hunter-street")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().contains("Biti's")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Canvas")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Mẫu giày Hunter Street với chất liệu Canvas nhẹ, thoáng khí, cực bền phù hợp cho học sinh đi học và đi chơi hàng ngày.")
                        .khoiLuongGram(300)
                        .tieuDeSeo("Biti's Hunter Street Canvas chính hãng")
                        .moTaSeo("Mua Biti's Hunter Street nhẹ, êm ái, giảm giá cực sâu tại ShoesShop.")
                        .trangThai((byte) 1)
                        .build();
                sp4 = sanPhamRepository.save(sp4);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp4).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Biti's Hunter/giay-sneaker/hsm009300xld__1__1527123d74094930aa1802d96480e5bb_large.webp").laAnhChinh(true).thuTuHienThi(1).build());

                // Add variants sp4
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp4).maSku("BTS-HTS-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("950000")).giaBan(new BigDecimal("850000")).giaNhap(new BigDecimal("500000")).soLuongTon(30).mucTonKhoToiThieu(10).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp4).maSku("BTS-HTS-WHT-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("950000")).giaBan(new BigDecimal("850000")).giaNhap(new BigDecimal("500000")).soLuongTon(25).mucTonKhoToiThieu(10).build());
            }

            // Product 5: Giày Chạy Bộ Nike Air Zoom Pegasus 39
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-bo-nike-air-zoom-pegasus-39").isEmpty()) {
                SanPham sp5 = SanPham.builder()
                        .tenSanPham("Giày Chạy Bộ Nike Air Zoom Pegasus 39")
                        .duongDanTinh("giay-chay-bo-nike-air-zoom-pegasus-39")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Chạy Bộ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy bộ chuyên nghiệp Nike Air Zoom Pegasus 39 với công nghệ đệm khí Zoom Air kép đem lại cảm giác êm ái, bứt tốc mạnh mẽ trên mọi nẻo đường.")
                        .khoiLuongGram(320)
                        .tieuDeSeo("Giày Chạy Bộ Nike Air Zoom Pegasus 39")
                        .moTaSeo("Mua Giày Chạy Bộ Nike Air Zoom Pegasus 39 chính hãng, hỗ trợ bứt tốc cực êm.")
                        .trangThai((byte) 1)
                        .build();
                sp5 = sanPhamRepository.save(sp5);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp5).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-chay-bo/W+NIKE+STRUCTURE+26.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp5).maSku("NKE-PEG39-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3500000")).giaBan(new BigDecimal("2950000")).giaNhap(new BigDecimal("1800000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp5).maSku("NKE-PEG39-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3500000")).giaBan(new BigDecimal("2950000")).giaNhap(new BigDecimal("1800000")).soLuongTon(10).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp5).maSku("NKE-PEG39-GRY-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get()).giaNiemYet(new BigDecimal("3500000")).giaBan(new BigDecimal("2950000")).giaNhap(new BigDecimal("1800000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp5).maSku("NKE-PEG39-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3500000")).giaBan(new BigDecimal("2900000")).giaNhap(new BigDecimal("1800000")).soLuongTon(5).mucTonKhoToiThieu(5).build());
            }

            // Product 6: Giày Trail Nike Pegasus Trail 4
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-dia-hinh-nike-pegasus-trail-4").isEmpty()) {
                SanPham sp6 = SanPham.builder()
                        .tenSanPham("Giày Chạy Địa Hình Nike Pegasus Trail 4")
                        .duongDanTinh("giay-chay-dia-hinh-nike-pegasus-trail-4")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Trail")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Thiết kế giày chạy địa hình Nike Pegasus Trail 4 giúp bám đường vượt trội trên mọi địa hình sỏi đá, bùn lầy hay dốc trơn trượt.")
                        .khoiLuongGram(330)
                        .tieuDeSeo("Giày Trail Nike Pegasus Trail 4")
                        .moTaSeo("Mua Giày Trail Nike Pegasus Trail 4 bám đường cực tốt, bền bỉ mọi địa hình.")
                        .trangThai((byte) 1)
                        .build();
                sp6 = sanPhamRepository.save(sp6);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp6).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp6).maSku("NKE-TRL4-GRY-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3200000")).giaNhap(new BigDecimal("1900000")).soLuongTon(12).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp6).maSku("NKE-TRL4-BLK-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3200000")).giaNhap(new BigDecimal("1900000")).soLuongTon(18).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp6).maSku("NKE-TRL4-RED-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3100000")).giaNhap(new BigDecimal("1900000")).soLuongTon(8).mucTonKhoToiThieu(5).build());
            }

            // Product 7: Giày Trail Salomon Speedcross 6
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-dia-hinh-salomon-speedcross-6").isEmpty()) {
                SanPham sp7 = SanPham.builder()
                        .tenSanPham("Giày Chạy Địa Hình Salomon Speedcross 6")
                        .duongDanTinh("giay-chay-dia-hinh-salomon-speedcross-6")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Salomon")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Trail")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Salomon Speedcross 6 huyền thoại chạy trail với các vấu cao su gai góc bám cực đỉnh trên địa hình lầy lội và dốc cao.")
                        .khoiLuongGram(315)
                        .tieuDeSeo("Giày Trail Salomon Speedcross 6")
                        .moTaSeo("Mua Salomon Speedcross 6 gai cao su bám đất, chống trượt siêu tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp7 = sanPhamRepository.save(sp7);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp7).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-trail/giay-chay-bo-dia-hinh-nam-salomon-speedcross-6-l47465300__1__7ca20dc9cce54cf1bb0962ac43137044_1024x1024.webp").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp7).maSku("SLM-SC6-BLK-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("4200000")).giaBan(new BigDecimal("3600000")).giaNhap(new BigDecimal("2100000")).soLuongTon(15).mucTonKhoToiThieu(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp7).maSku("SLM-SC6-GRY-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get()).giaNiemYet(new BigDecimal("4200000")).giaBan(new BigDecimal("3500000")).giaNhap(new BigDecimal("2100000")).soLuongTon(10).mucTonKhoToiThieu(3).build());
            }

            // Product 8: Giày Tập Luyện Nike Metcon 8
            if (sanPhamRepository.findByDuongDanTinh("giay-tap-luyen-nike-metcon-8").isEmpty()) {
                SanPham sp8 = SanPham.builder()
                        .tenSanPham("Giày Tập Luyện Nike Metcon 8")
                        .duongDanTinh("giay-tap-luyen-nike-metcon-8")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Tập Luyện")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Vua tập gym và CrossFit Nike Metcon 8 sở hữu gót bẹt vững chãi, chất vải siêu bền chống rách cùng thiết kế hoàn hảo cho bài squat, deadlift.")
                        .khoiLuongGram(350)
                        .tieuDeSeo("Giày Tập Gym Nike Metcon 8")
                        .moTaSeo("Mua Giày Tập Luyện Nike Metcon 8 đế phẳng vững chãi, hỗ trợ squat, tập tạ nặng.")
                        .trangThai((byte) 1)
                        .build();
                sp8 = sanPhamRepository.save(sp8);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp8).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-tap-luyen/NIKE+FREE+METCON+7.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp8).maSku("NKE-MET8-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3900000")).giaBan(new BigDecimal("3350000")).giaNhap(new BigDecimal("2000000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp8).maSku("NKE-MET8-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3900000")).giaBan(new BigDecimal("3350000")).giaNhap(new BigDecimal("2000000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp8).maSku("NKE-MET8-RED-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("3900000")).giaBan(new BigDecimal("3200000")).giaNhap(new BigDecimal("2000000")).soLuongTon(5).mucTonKhoToiThieu(5).build());
            }

            // Product 9: Giày Tập Luyện Reebok Nano X3
            if (sanPhamRepository.findByDuongDanTinh("giay-tap-luyen-reebok-nano-x3").isEmpty()) {
                SanPham sp9 = SanPham.builder()
                        .tenSanPham("Giày Tập Luyện Reebok Nano X3")
                        .duongDanTinh("giay-tap-luyen-reebok-nano-x3")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Reebok")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Tập Luyện")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày tập đa năng Reebok Nano X3 tích hợp hệ thống khung Lift and Run cải tiến mới giúp nâng tạ vững chãi và chạy ngắn cực kỳ linh hoạt.")
                        .khoiLuongGram(340)
                        .tieuDeSeo("Giày Reebok Nano X3 Tập Gym Đa Năng")
                        .moTaSeo("Mua Reebok Nano X3 chính hãng, êm ái linh hoạt khi nâng tạ hay chạy ngắn.")
                        .trangThai((byte) 1)
                        .build();
                sp9 = sanPhamRepository.save(sp9);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp9).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Reebok/giay-tap-luyen/100262811_SLC_eCom.webp").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp9).maSku("RBK-NNO3-WHT-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3600000")).giaBan(new BigDecimal("3100000")).giaNhap(new BigDecimal("1800000")).soLuongTon(14).mucTonKhoToiThieu(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp9).maSku("RBK-NNO3-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3600000")).giaBan(new BigDecimal("2990000")).giaNhap(new BigDecimal("1800000")).soLuongTon(8).mucTonKhoToiThieu(3).build());
            }

            // Product 10: Giày Chạy Bộ Nike Pegasus 40
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-bo-nike-pegasus-40").isEmpty()) {
                SanPham sp10 = SanPham.builder()
                        .tenSanPham("Giày Chạy Bộ Nike Pegasus 40")
                        .duongDanTinh("giay-chay-bo-nike-pegasus-40")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Chạy Bộ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy bộ quốc dân thế hệ 40 cải tiến phần upper thoáng khí hơn, êm ái hơn và đệm React tối ưu.")
                        .khoiLuongGram(310)
                        .tieuDeSeo("Giày Chạy Bộ Nike Pegasus 40")
                        .moTaSeo("Mua Giày Chạy Bộ Nike Pegasus 40 chính hãng hỗ trợ sải bước nhẹ nhàng.")
                        .trangThai((byte) 1)
                        .build();
                sp10 = sanPhamRepository.save(sp10);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp10).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-chay-bo/W+NIKE+STRUCTURE+26.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp10).maSku("NKE-PEG40-WHT-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3400000")).giaNhap(new BigDecimal("2000000")).soLuongTon(15).mucTonKhoToiThieu(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp10).maSku("NKE-PEG40-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3400000")).giaNhap(new BigDecimal("2000000")).soLuongTon(10).mucTonKhoToiThieu(3).build());
            }

            // Product 11: Giày Chạy Bộ Adidas Pureboost 23
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-bo-adidas-pureboost-23").isEmpty()) {
                SanPham sp11 = SanPham.builder()
                        .tenSanPham("Giày Chạy Bộ Adidas Pureboost 23")
                        .duongDanTinh("giay-chay-bo-adidas-pureboost-23")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Chạy Bộ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy bộ Adidas Pureboost 23 với đệm Boost êm ái phản hồi lực, thích hợp cho chạy ngắn hàng ngày.")
                        .khoiLuongGram(290)
                        .tieuDeSeo("Giày Adidas Pureboost 23")
                        .moTaSeo("Mua Adidas Pureboost 23 chính hãng đệm Boost phản lực cực tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp11 = sanPhamRepository.save(sp11);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp11).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp11).maSku("ADI-PB23-RED-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("2900000")).giaBan(new BigDecimal("2500000")).giaNhap(new BigDecimal("1400000")).soLuongTon(20).mucTonKhoToiThieu(3).build());
            }

            // Product 12: Giày Trail Nike Pegasus Trail 4 GORE-TEX
            if (sanPhamRepository.findByDuongDanTinh("giay-trail-nike-pegasus-trail-4-gore-tex").isEmpty()) {
                SanPham sp12 = SanPham.builder()
                        .tenSanPham("Giày Trail Nike Pegasus Trail 4 GORE-TEX")
                        .duongDanTinh("giay-trail-nike-pegasus-trail-4-gore-tex")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Trail")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy trail chống nước tuyệt đối với màng màng Gore-Tex cao cấp bám đường đất bùn lầy hiệu quả.")
                        .khoiLuongGram(330)
                        .tieuDeSeo("Giày Nike Pegasus Trail 4 Gore-Tex")
                        .moTaSeo("Mua Nike Pegasus Trail 4 Gore-Tex chống nước chạy trail bền bỉ.")
                        .trangThai((byte) 1)
                        .build();
                sp12 = sanPhamRepository.save(sp12);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp12).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp12).maSku("NKE-GTX4-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3900000")).giaNhap(new BigDecimal("2400000")).soLuongTon(12).mucTonKhoToiThieu(3).build());
            }

            // Product 13: Giày Trail Salomon Wildcross
            if (sanPhamRepository.findByDuongDanTinh("giay-trail-salomon-wildcross").isEmpty()) {
                SanPham sp13 = SanPham.builder()
                        .tenSanPham("Giày Trail Salomon Wildcross")
                        .duongDanTinh("giay-trail-salomon-wildcross")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Salomon")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Trail")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Thiết kế hầm hố bám bùn đá Contagrip chuyên dụng cho địa hình hoang dã trơn trượt ẩm ướt.")
                        .khoiLuongGram(320)
                        .tieuDeSeo("Giày Salomon Wildcross Trail")
                        .moTaSeo("Mua Salomon Wildcross bám đường Contagrip gai lồi chống trượt tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp13 = sanPhamRepository.save(sp13);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp13).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-trail/giay-chay-bo-dia-hinh-nam-salomon-speedcross-6-l47465300__1__7ca20dc9cce54cf1bb0962ac43137044_1024x1024.webp").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp13).maSku("SLM-WLD-GRY-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get()).giaNiemYet(new BigDecimal("3500000")).giaBan(new BigDecimal("3100000")).giaNhap(new BigDecimal("1800000")).soLuongTon(10).mucTonKhoToiThieu(3).build());
            }

            // Product 14: Giày Tập Luyện Reebok Nano X2
            if (sanPhamRepository.findByDuongDanTinh("giay-tap-luyen-reebok-nano-x2").isEmpty()) {
                SanPham sp14 = SanPham.builder()
                        .tenSanPham("Giày Tập Luyện Reebok Nano X2")
                        .duongDanTinh("giay-tap-luyen-reebok-nano-x2")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Reebok")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Tập Luyện")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Nano X2 kết hợp tuyệt vời giữa tính ổn định khi nâng tạ nặng và độ êm co giãn linh hoạt khi tập HIIT chạy ngắn.")
                        .khoiLuongGram(335)
                        .tieuDeSeo("Giày Reebok Nano X2 Tập Gym")
                        .moTaSeo("Mua Reebok Nano X2 chính hãng chất vải Mesh co giãn đàn hồi tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp14 = sanPhamRepository.save(sp14);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp14).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Reebok/giay-tap-luyen/100262811_SLC_eCom.webp").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp14).maSku("RBK-NNO2-WHT-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2200000")).giaNhap(new BigDecimal("1200000")).soLuongTon(15).mucTonKhoToiThieu(3).build());
            }

            // Product 15: Giày Bóng Rổ Nike LeBron Witness 7
            if (sanPhamRepository.findByDuongDanTinh("giay-bong-ro-nike-lebron-witness-7").isEmpty()) {
                SanPham sp15 = SanPham.builder()
                        .tenSanPham("Giày Bóng Rổ Nike LeBron Witness 7")
                        .duongDanTinh("giay-bong-ro-nike-lebron-witness-7")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Bóng Rổ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Cao")).findFirst().get())
                        .moTaChiTiet("Giày bóng rổ cổ cao bảo vệ cổ chân, giảm chấn Max Air phản hồi lực bật nhảy cực đỉnh từ siêu sao LeBron James.")
                        .khoiLuongGram(380)
                        .tieuDeSeo("Giày Bóng Rổ Nike LeBron Witness 7")
                        .moTaSeo("Mua Nike LeBron Witness 7 chính hãng đệm Max Air siêu êm bảo vệ cổ chân.")
                        .trangThai((byte) 1)
                        .build();
                sp15 = sanPhamRepository.save(sp15);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp15).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif").laAnhChinh(true).thuTuHienThi(1).build());

                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp15).maSku("NKE-LBW7-BLK-43").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 43).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3400000")).giaBan(new BigDecimal("2900000")).giaNhap(new BigDecimal("1750000")).soLuongTon(10).mucTonKhoToiThieu(3).build());
            }

            // Product 16: Adidas Duramo 10
            if (sanPhamRepository.findByDuongDanTinh("giay-chay-bo-adidas-duramo-10").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Chạy Bộ Adidas Duramo 10")
                        .duongDanTinh("giay-chay-bo-adidas-duramo-10")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Chạy Bộ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy bộ Adidas Duramo 10 cực kỳ êm ái nhẹ nhàng cho luyện tập hàng ngày.")
                        .khoiLuongGram(300)
                        .tieuDeSeo("Giày Adidas Duramo 10 chính hãng")
                        .moTaSeo("Mua giày Adidas Duramo 10 chính hãng đệm phylon êm ái.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("ADI-DRM10-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("2200000")).giaBan(new BigDecimal("1800000")).giaNhap(new BigDecimal("1200000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
            }

            // Product 17: Adidas Dame 8
            if (sanPhamRepository.findByDuongDanTinh("giay-bong-ro-adidas-dame-8").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Bóng Rổ Adidas Dame 8")
                        .duongDanTinh("giay-bong-ro-adidas-dame-8")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Bóng Rổ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Trung")).findFirst().get())
                        .moTaChiTiet("Giày bóng rổ Adidas Dame 8 bám sân cực tốt và đệm êm giảm chấn bảo vệ chân.")
                        .khoiLuongGram(390)
                        .tieuDeSeo("Giày Adidas Dame 8 chính hãng")
                        .moTaSeo("Mua giày bóng rổ Adidas Dame 8 chính hãng đệm êm giảm chấn cực tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-bong-ro/Jabbar_Hi_Shoes_White_JP6497_01_00_standard.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("ADI-DME8-BLU-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xanh Dương")).findFirst().get()).giaNiemYet(new BigDecimal("3800000")).giaBan(new BigDecimal("3200000")).giaNhap(new BigDecimal("2000000")).soLuongTon(18).mucTonKhoToiThieu(5).build());
            }

            // Product 18: Nike KD 15
            if (sanPhamRepository.findByDuongDanTinh("giay-bong-ro-nike-kd-15").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Bóng Rổ Nike KD 15")
                        .duongDanTinh("giay-bong-ro-nike-kd-15")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Bóng Rổ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày bóng rổ Nike KD 15 đem lại sự nhanh nhạy và bảo vệ bàn chân tốt khi di chuyển tốc độ cao.")
                        .khoiLuongGram(370)
                        .tieuDeSeo("Giày Nike KD 15 chính hãng")
                        .moTaSeo("Mua giày bóng rổ Nike KD 15 chính hãng bám sân cực tốt.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("NKE-KD15-RED-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("4200000")).giaBan(new BigDecimal("3600000")).giaNhap(new BigDecimal("2200000")).soLuongTon(12).mucTonKhoToiThieu(5).build());
            }

            // Product 19: Puma Curry 9
            if (sanPhamRepository.findByDuongDanTinh("giay-bong-ro-puma-curry-9").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Bóng Rổ Puma Curry 9")
                        .duongDanTinh("giay-bong-ro-puma-curry-9")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Puma")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Bóng Rổ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Trung")).findFirst().get())
                        .moTaChiTiet("Giày bóng rổ Puma Curry 9 thiết kế đệm cao su bám sàn đỉnh cao giúp bứt tốc linh hoạt.")
                        .khoiLuongGram(360)
                        .tieuDeSeo("Giày Puma Curry 9 chính hãng")
                        .moTaSeo("Mua giày Puma Curry 9 chính hãng bám sân chống trượt.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-bong-ro/Giày-Bóng-Rổ-All-Pro-NITRO™-2-Elite-Unisex.avif").laAnhChinh(true).thuTuHienThi(1).build());
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-bong-ro/Hali-1-Low-Basketball-Shoes-Unisex (1).avif").laAnhChinh(false).thuTuHienThi(2).build());
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-bong-ro/Hali-1-Low-Basketball-Shoes-Unisex (2).avif").laAnhChinh(false).thuTuHienThi(3).build());
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-bong-ro/Hali-1-Low-Basketball-Shoes-Unisex.avif").laAnhChinh(false).thuTuHienThi(4).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("PMA-CRY9-WHT-43").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 43).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("4000000")).giaBan(new BigDecimal("3500000")).giaNhap(new BigDecimal("2100000")).soLuongTon(10).mucTonKhoToiThieu(5).build());
            }

            // Product 20: Nike Kyrie Flytrap 6
            if (sanPhamRepository.findByDuongDanTinh("giay-bong-ro-nike-kyrie-flytrap-6").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Bóng Rổ Nike Kyrie Flytrap 6")
                        .duongDanTinh("giay-bong-ro-nike-kyrie-flytrap-6")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Bóng Rổ")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Trung")).findFirst().get())
                        .moTaChiTiet("Giày bóng rổ Nike Kyrie Flytrap 6 hỗ trợ đổi hướng di chuyển cực nhanh trên sân.")
                        .khoiLuongGram(380)
                        .tieuDeSeo("Giày Nike Kyrie Flytrap 6 chính hãng")
                        .moTaSeo("Mua giày bóng rổ Nike Kyrie Flytrap 6 hỗ trợ chuyển động nhanh.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("NKE-KYR6-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("3300000")).giaBan(new BigDecimal("2900000")).giaNhap(new BigDecimal("1700000")).soLuongTon(14).mucTonKhoToiThieu(5).build());
            }

            // Product 21: Adidas Forum Low
            if (sanPhamRepository.findByDuongDanTinh("giay-sneaker-adidas-forum-low").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Sneaker Adidas Forum Low")
                        .duongDanTinh("giay-sneaker-adidas-forum-low")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Da Thật")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày Sneaker Adidas Forum Low thiết kế thời trang cổ điển, quai dán cá tính.")
                        .khoiLuongGram(350)
                        .tieuDeSeo("Giày Adidas Forum Low chính hãng")
                        .moTaSeo("Mua giày Adidas Forum Low cổ điển.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-sneaker/GIAY_JAPAN_trang_KJ2424_HM4_hover.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("ADI-FRML-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3000000")).giaBan(new BigDecimal("2600000")).giaNhap(new BigDecimal("1500000")).soLuongTon(16).mucTonKhoToiThieu(5).build());
            }

            // Product 22: Nike Air Force 1
            if (sanPhamRepository.findByDuongDanTinh("giay-sneaker-nike-air-force-1").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Sneaker Nike Air Force 1")
                        .duongDanTinh("giay-sneaker-nike-air-force-1")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Da Thật")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày Nike Air Force 1 All White huyền thoại không lỗi mốt.")
                        .khoiLuongGram(370)
                        .tieuDeSeo("Giày Nike Air Force 1 chính hãng")
                        .moTaSeo("Mua giày Nike Air Force 1 chính hãng trắng tinh khiết.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+'07+LV8.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("NKE-AF1-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("3200000")).giaBan(new BigDecimal("2800000")).giaNhap(new BigDecimal("1600000")).soLuongTon(25).mucTonKhoToiThieu(5).build());
            }

            // Product 23: Biti's Hunter Slip-On
            if (sanPhamRepository.findByDuongDanTinh("giay-luoi-da-bitis-hunter-slip-on").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Slip-On Thể Thao Biti's Hunter")
                        .duongDanTinh("giay-luoi-da-bitis-hunter-slip-on")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().contains("Biti's")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Canvas")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày Slip-On Biti's Hunter năng động, xỏ chân dễ dàng.")
                        .khoiLuongGram(280)
                        .tieuDeSeo("Giày Slip-On Thể Thao Biti's Hunter")
                        .moTaSeo("Mua giày Slip-On Biti's Hunter nhẹ êm ái.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Biti's Hunter/giay-sneaker/hsm009300xld__1__1527123d74094930aa1802d96480e5bb_large.webp").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("BTS-SLP-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("890000")).giaBan(new BigDecimal("750000")).giaNhap(new BigDecimal("400000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
            }

            // Product 24: Puma Lazy Slip-On
            if (sanPhamRepository.findByDuongDanTinh("giay-luoi-the-thao-puma-lazy-slip-on").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Slip-On Thể Thao Puma Lazy")
                        .duongDanTinh("giay-luoi-the-thao-puma-lazy-slip-on")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Puma")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Canvas")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày Slip-On thể thao Puma thiết kế giản đơn, chất liệu vải Canvas bền bỉ.")
                        .khoiLuongGram(290)
                        .tieuDeSeo("Giày Puma Lazy Slip-On chính hãng")
                        .moTaSeo("Mua giày Slip-On Puma Lazy vải canvas bền bỉ.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-sneaker/Giày-Thể-Thao-Homura-OG+-Unisex.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("PMA-LAZY-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("1800000")).giaBan(new BigDecimal("1500000")).giaNhap(new BigDecimal("900000")).soLuongTon(12).mucTonKhoToiThieu(5).build());
            }

            // Product 25: Nike Toki Slip
            if (sanPhamRepository.findByDuongDanTinh("giay-luoi-canvas-nike-toki-slip").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Slip-On Canvas Nike Toki")
                        .duongDanTinh("giay-luoi-canvas-nike-toki-slip")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Nike")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Canvas")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Nike Toki Slip cực kỳ tối giản, ôm chân vừa vặn cho các hoạt động đi dạo.")
                        .khoiLuongGram(280)
                        .tieuDeSeo("Giày Slip-On Nike Toki chính hãng")
                        .moTaSeo("Mua giày Slip-On Nike Toki chính hãng tiện lợi.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+'07+LV8.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("NKE-TOKI-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("2400000")).giaBan(new BigDecimal("1900000")).giaNhap(new BigDecimal("1100000")).soLuongTon(14).mucTonKhoToiThieu(5).build());
            }

            // Product 26: Adidas Lite Racer Slip
            if (sanPhamRepository.findByDuongDanTinh("giay-luoi-suede-adidas-lite-racer-slip").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Slip-On Adidas Lite Racer")
                        .duongDanTinh("giay-luoi-suede-adidas-lite-racer-slip")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Adidas Lite Racer Slip chất liệu lưới cực thoáng và đế đệm êm ái Cloudfoam.")
                        .khoiLuongGram(270)
                        .tieuDeSeo("Giày Slip-On Adidas Lite Racer chính hãng")
                        .moTaSeo("Mua giày Slip-On Adidas Lite Racer êm ái thoáng mát.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-sneaker/GIAY_JAPAN_trang_KJ2424_HM4_hover.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("ADI-LTRC-GRY-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get()).giaNiemYet(new BigDecimal("2100000")).giaBan(new BigDecimal("1750000")).giaNhap(new BigDecimal("1000000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
            }

            // Product 27: Biti's Hunter Street Slip-on
            if (sanPhamRepository.findByDuongDanTinh("giay-luoi-nam-bitis-hunter-street-slip-on").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Slip-On Biti's Hunter Street")
                        .duongDanTinh("giay-luoi-nam-bitis-hunter-street-slip-on")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().contains("Biti's")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Canvas")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Mẫu giày Slip-On Hunter Street tối giản phong cách đường phố năng động.")
                        .khoiLuongGram(290)
                        .tieuDeSeo("Giày Slip-On Biti's Hunter Street chính hãng")
                        .moTaSeo("Mua giày Slip-On Biti's Hunter Street thời trang nam tính.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Biti's Hunter/giay-sneaker/hsm009300xld__1__1527123d74094930aa1802d96480e5bb_large.webp").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("BTS-HTSL-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("950000")).giaBan(new BigDecimal("800000")).giaNhap(new BigDecimal("450000")).soLuongTon(18).mucTonKhoToiThieu(5).build());
            }

            // Product 28: Salomon Sense Ride 5
            if (sanPhamRepository.findByDuongDanTinh("giay-trail-salomon-sense-ride-5").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Trail Salomon Sense Ride 5")
                        .duongDanTinh("giay-trail-salomon-sense-ride-5")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Salomon")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Trail")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày chạy trail Salomon Sense Ride 5 đa năng, hỗ trợ giảm chấn vượt trội.")
                        .khoiLuongGram(320)
                        .tieuDeSeo("Giày Trail Salomon Sense Ride 5")
                        .moTaSeo("Mua giày Salomon Sense Ride 5 chính hãng bám đường.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-trail/giay-chay-bo-dia-hinh-nam-salomon-speedcross-6-l47465300__1__7ca20dc9cce54cf1bb0962ac43137044_1024x1024.webp").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("SLM-SRD5-RED-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3800000")).giaNhap(new BigDecimal("2100000")).soLuongTon(15).mucTonKhoToiThieu(3).build());
            }

            // Product 29: Puma Fuse 2
            if (sanPhamRepository.findByDuongDanTinh("giay-tap-gym-puma-fuse-2").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Tập Gym Puma Fuse 2")
                        .duongDanTinh("giay-tap-gym-puma-fuse-2")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Puma")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Tập Luyện")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Puma Fuse 2 với thiết kế đế rộng hơn cho tư thế squat tấn vững chắc.")
                        .khoiLuongGram(340)
                        .tieuDeSeo("Giày tập Puma Fuse 2 chính hãng")
                        .moTaSeo("Mua giày tập Puma Fuse 2 đế phẳng vững tạ.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-tap-luyen/Giày-tập-luyện-nữ-PWR-NITRO™-SQD-2.avif").laAnhChinh(true).thuTuHienThi(1).build());
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-tap-luyen/Giày-tập-luyện-PWR-NITRO™-SQD-2 (1).avif").laAnhChinh(false).thuTuHienThi(2).build());
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Puma/giay-tap-luyen/Giày-tập-luyện-PWR-NITRO™-SQD-2.avif").laAnhChinh(false).thuTuHienThi(3).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("PMA-FUS2-BLK-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("2600000")).giaBan(new BigDecimal("2100000")).giaNhap(new BigDecimal("1200000")).soLuongTon(16).mucTonKhoToiThieu(5).build());
            }

            // Product 30: Adidas Dropset 2
            if (sanPhamRepository.findByDuongDanTinh("giay-tap-gym-adidas-dropset-2").isEmpty()) {
                SanPham sp = SanPham.builder()
                        .tenSanPham("Giày Tập Gym Adidas Dropset 2")
                        .duongDanTinh("giay-tap-gym-adidas-dropset-2")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().equals("Adidas")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Tập Luyện")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Cao Su")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Giày tập gym Adidas Dropset 2 hỗ trợ gót bẹt vững vàng, thoáng khí tối đa.")
                        .khoiLuongGram(350)
                        .tieuDeSeo("Giày tập Adidas Dropset 2")
                        .moTaSeo("Mua giày tập Adidas Dropset 2 chính hãng hỗ trợ nâng tạ vững.")
                        .trangThai((byte) 1)
                        .build();
                sp = sanPhamRepository.save(sp);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-tap-luyen/Dropset_Control_Training_Shoes_Grey_JQ1444_HM1.avif").laAnhChinh(true).thuTuHienThi(1).build());
                sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp).maSku("ADI-DRST-RED-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("3400000")).giaBan(new BigDecimal("2900000")).giaNhap(new BigDecimal("1600000")).soLuongTon(12).mucTonKhoToiThieu(5).build());
            }

            // Product 31: Giày Thể Thao Biti’s Hunter Core LiteFoam 3.0 - Original Edition 2K24 Nam
            if (sanPhamRepository.findByDuongDanTinh("giay-the-thao-bitis-hunter-core-litefoam-3-0-original-edition-2k24-nam").isEmpty()) {
                SanPham sp31 = SanPham.builder()
                        .tenSanPham("Giày Thể Thao Biti’s Hunter Core LiteFoam 3.0 - Original Edition 2K24 Nam")
                        .duongDanTinh("giay-the-thao-bitis-hunter-core-litefoam-3-0-original-edition-2k24-nam")
                        .thuongHieu(brands.stream().filter(b -> b.getTenThuongHieu().contains("Biti's")).findFirst().get())
                        .danhMuc(cats.stream().filter(c -> c.getTenDanhMuc().equals("Giày Sneaker")).findFirst().get())
                        .deGiay(soles.stream().filter(s -> s.getTenDeGiay().equals("Đế Phylon")).findFirst().get())
                        .chatLieu(mats.stream().filter(m -> m.getTenChatLieu().equals("Vải Lưới (Mesh)")).findFirst().get())
                        .coGiay(collars.stream().filter(c -> c.getTenCoGiay().contains("Cổ Thấp")).findFirst().get())
                        .moTaChiTiet("Biti's Hunter Core LiteFoam 3.0 thế hệ mới siêu nhẹ và đàn hồi vượt trội.")
                        .khoiLuongGram(280)
                        .tieuDeSeo("Giày Biti's Hunter Core LiteFoam 3.0")
                        .moTaSeo("Mua Giày Biti's Hunter Core LiteFoam 3.0 chính hãng.")
                        .trangThai((byte) 1)
                        .gioiTinh(GioiTinh.NAM)
                        .build();
                sp31 = sanPhamRepository.save(sp31);
                hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp31).duongDanAnh("/uploads/images/anhGiayTheoThuongHieu/Biti's Hunter/giay-sneaker/hsm009300xld__1__1527123d74094930aa1802d96480e5bb_large.webp").laAnhChinh(true).thuTuHienThi(1).build());

                // Add Images - Màu Trắng
                MauSac whiteColor = colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get();

                // Add Images - Màu Xám
                MauSac greyColor = colors.stream().filter(c -> c.getTenMau().equals("Xám")).findFirst().get();

                // Add variants
                for (int sz : Arrays.asList(39, 40, 41, 42)) {
                    sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp31).maSku("BTS-HT30-WHT-" + sz).kichCo(sizes.stream().filter(s -> s.getGiaTri() == sz).findFirst().get()).mauSac(whiteColor).giaNiemYet(new BigDecimal("1200000")).giaBan(new BigDecimal("1050000")).giaNhap(new BigDecimal("600000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
                    sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp31).maSku("BTS-HT30-GRY-" + sz).kichCo(sizes.stream().filter(s -> s.getGiaTri() == sz).findFirst().get()).mauSac(greyColor).giaNiemYet(new BigDecimal("1200000")).giaBan(new BigDecimal("1050000")).giaNhap(new BigDecimal("600000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
                }
            }
        }

        // 9. Seed DotGiamGia (Promotions)
        if (dotGiamGiaRepository.count() == 0) {
            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAll();
            if (variants.size() >= 8) {
                // 9.1 Active Promotion 1: Siêu Sale Hè Cực Khủng
                List<SanPhamChiTiet> summerVariants = variants.stream()
                        .filter(v -> {
                            String name = v.getSanPham().getTenSanPham().toLowerCase();
                            return name.contains("air max 90") || name.contains("ultraboost 22") || name.contains("pegasus 39") || name.contains("pegasus 40") || name.contains("pureboost 23");
                        }).collect(Collectors.toList());

                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Siêu Sale Hè Cực Khủng")
                        .giaTriGiam(15)
                        .ngayBatDau(LocalDateTime.now().minusDays(2))
                        .ngayKetThuc(LocalDateTime.now().plusDays(28))
                        .trangThai(1)
                        .sanPhamChiTiets(summerVariants)
                        .build());

                // 9.2 Active Promotion 2: Chinh Phục Địa Hình - Trail Sale
                List<SanPhamChiTiet> trailVariants = variants.stream()
                        .filter(v -> {
                            String name = v.getSanPham().getTenSanPham().toLowerCase();
                            return name.contains("trail") || name.contains("speedcross") || name.contains("wildcross");
                        }).collect(Collectors.toList());

                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Chinh Phục Địa Hình - Trail Sale")
                        .giaTriGiam(20)
                        .ngayBatDau(LocalDateTime.now().minusDays(2))
                        .ngayKetThuc(LocalDateTime.now().plusDays(28))
                        .trangThai(1)
                        .sanPhamChiTiets(trailVariants)
                        .build());

                // 9.3 Active Promotion 3: Bứt Phá Giới Hạn - Gym & Training Deal
                List<SanPhamChiTiet> gymVariants = variants.stream()
                        .filter(v -> {
                            String name = v.getSanPham().getTenSanPham().toLowerCase();
                            return name.contains("metcon") || name.contains("nano x3") || name.contains("nano x2");
                        }).collect(Collectors.toList());

                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Bứt Phá Giới Hạn - Gym & Training Deal")
                        .giaTriGiam(10)
                        .ngayBatDau(LocalDateTime.now().minusDays(2))
                        .ngayKetThuc(LocalDateTime.now().plusDays(28))
                        .trangThai(1)
                        .sanPhamChiTiets(gymVariants)
                        .build());

                // 9.4 Expired Promotion
                SanPhamChiTiet v4 = variants.stream().filter(v -> v.getMaSku().contains("BTS")).findFirst().orElse(variants.get(0));
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Khuyến mãi Tết Ất Tỵ 2025")
                        .giaTriGiam(10)
                        .ngayBatDau(LocalDateTime.now().minusDays(90))
                        .ngayKetThuc(LocalDateTime.now().minusDays(60))
                        .trangThai(1)
                        .sanPhamChiTiets(Arrays.asList(v4))
                        .build());

                // 9.4 Inactive Promotion
                SanPhamChiTiet v5 = variants.stream().filter(v -> v.getMaSku().equals("ADI-UB22-BLK-41")).findFirst().orElse(variants.get(4));
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Sự kiện Chạy bộ 2026")
                        .giaTriGiam(5)
                        .ngayBatDau(LocalDateTime.now().minusDays(1))
                        .ngayKetThuc(LocalDateTime.now().plusDays(10))
                        .trangThai(0) // Tạm khóa
                        .sanPhamChiTiets(Arrays.asList(v5))
                        .build());
            }
        }

        // 9.5 Seed Vouchers
        if (voucherRepository.count() == 0) {
            voucherRepository.save(Voucher.builder()
                    .maVoucher("GIAM50K")
                    .tenVoucher("Giảm 50K đơn từ 350K")
                    .loaiVoucher(1)
                    .giaTriGiam(new BigDecimal("50000"))
                    .donToiThieu(new BigDecimal("350000"))
                    .soLuong(100)
                    .ngayBatDau(LocalDateTime.now().minusDays(5))
                    .ngayKetThuc(LocalDateTime.now().plusMonths(2))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("HE2026")
                    .tenVoucher("Giảm 10% tối đa 100K đơn từ 500K")
                    .loaiVoucher(0)
                    .giaTriGiam(new BigDecimal("10"))
                    .giaTriGiamToiDa(new BigDecimal("100000"))
                    .donToiThieu(new BigDecimal("500000"))
                    .soLuong(50)
                    .ngayBatDau(LocalDateTime.now().minusDays(5))
                    .ngayKetThuc(LocalDateTime.now().plusMonths(3))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("SVIP")
                    .tenVoucher("Khách hàng siêu VIP giảm 20%")
                    .loaiVoucher(0)
                    .giaTriGiam(new BigDecimal("20"))
                    .donToiThieu(BigDecimal.ZERO)
                    .soLuong(10)
                    .ngayBatDau(LocalDateTime.now().minusDays(5))
                    .ngayKetThuc(LocalDateTime.now().plusYears(1))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("CHOIBANMOI")
                    .tenVoucher("Giảm 15% tối đa 50K cho bạn mới")
                    .loaiVoucher(0)
                    .giaTriGiam(new BigDecimal("15"))
                    .giaTriGiamToiDa(new BigDecimal("50000"))
                    .donToiThieu(BigDecimal.ZERO)
                    .soLuong(200)
                    .ngayBatDau(LocalDateTime.now().minusDays(2))
                    .ngayKetThuc(LocalDateTime.now().plusMonths(6))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("GIAM100K")
                    .tenVoucher("Giảm thẳng 100K cho đơn từ 700K")
                    .loaiVoucher(1)
                    .giaTriGiam(new BigDecimal("100000"))
                    .donToiThieu(new BigDecimal("700000"))
                    .soLuong(80)
                    .ngayBatDau(LocalDateTime.now().minusDays(1))
                    .ngayKetThuc(LocalDateTime.now().plusMonths(3))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("FREEHIP")
                    .tenVoucher("Miễn phí vận chuyển 30K đơn từ 250K")
                    .loaiVoucher(1)
                    .giaTriGiam(new BigDecimal("30000"))
                    .donToiThieu(new BigDecimal("250000"))
                    .soLuong(150)
                    .ngayBatDau(LocalDateTime.now().minusDays(5))
                    .ngayKetThuc(LocalDateTime.now().plusMonths(4))
                    .trangThai(1)
                    .build());

            voucherRepository.save(Voucher.builder()
                    .maVoucher("EXPIRED")
                    .tenVoucher("Mã giảm giá hết hạn")
                    .loaiVoucher(1)
                    .giaTriGiam(new BigDecimal("100000"))
                    .donToiThieu(new BigDecimal("200000"))
                    .soLuong(5)
                    .ngayBatDau(LocalDateTime.now().minusMonths(3))
                    .ngayKetThuc(LocalDateTime.now().minusDays(1))
                    .trangThai(1)
                    .build());
        }

        // 10. Seed HoaDon & HoaDonChiTiet (Invoices)
        if (hoaDonRepository.count() == 0) {
            List<NguoiDung> staffList = nguoiDungRepository.findAll().stream()
                    .filter(u -> u.getVaiTro().getTenVaiTro().equals("STAFF")).collect(Collectors.toList());
            List<NguoiDung> customerList = nguoiDungRepository.findAll().stream()
                    .filter(u -> u.getVaiTro().getTenVaiTro().equals("CUSTOMER")).collect(Collectors.toList());
            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAll();

            if (variants.size() >= 8 && customerList.size() >= 3) {
                NguoiDung customer1 = customerList.stream().filter(u -> u.getTenDangNhap().equals("khiemnv")).findFirst().get();
                NguoiDung customer2 = customerList.stream().filter(u -> u.getTenDangNhap().equals("hoangth")).findFirst().get();
                NguoiDung customer3 = customerList.stream().filter(u -> u.getTenDangNhap().equals("phuongltt")).findFirst().get();
                NguoiDung staff1 = staffList.stream().filter(u -> u.getTenDangNhap().equals("staff1")).findFirst().get();
                NguoiDung staff2 = staffList.stream().filter(u -> u.getTenDangNhap().equals("staff2")).findFirst().get();

                // Get variants for easy referencing
                SanPhamChiTiet varNikeRed40 = variants.stream().filter(v -> v.getMaSku().equals("NKE-AM90-RED-40")).findFirst().get();
                SanPhamChiTiet varNikeBlk42 = variants.stream().filter(v -> v.getMaSku().equals("NKE-AM90-BLK-42")).findFirst().get();
                SanPhamChiTiet varNikeWht39 = variants.stream().filter(v -> v.getMaSku().equals("NKE-AM90-WHT-39")).findFirst().get();
                SanPhamChiTiet varAdiWht39 = variants.stream().filter(v -> v.getMaSku().equals("ADI-UB22-WHT-39")).findFirst().get();
                SanPhamChiTiet varAdiBlk41 = variants.stream().filter(v -> v.getMaSku().equals("ADI-UB22-BLK-41")).findFirst().get();
                SanPhamChiTiet varPmaWht40 = variants.stream().filter(v -> v.getMaSku().equals("PMA-CALI-WHT-40")).findFirst().get();
                SanPhamChiTiet varPmaWht41 = variants.stream().filter(v -> v.getMaSku().equals("PMA-CALI-WHT-41")).findFirst().get();
                SanPhamChiTiet varBtsBlk40 = variants.stream().filter(v -> v.getMaSku().equals("BTS-HTS-BLK-40")).findFirst().get();
                SanPhamChiTiet varBtsWht42 = variants.stream().filter(v -> v.getMaSku().equals("BTS-HTS-WHT-42")).findFirst().get();

                // January 2026
                // Order 1 (HD-POS-001) - Completed
                HoaDon hd1 = HoaDon.builder()
                        .maHoaDon("HD-POS-001")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 1, 10, 10, 30))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .ghiChu("Khách mua lẻ thanh toán tiền mặt tại quầy")
                        .khachHang(customer1)
                        .nhanVien(staff1)
                        .tongTien(varNikeRed40.getGiaBan())
                        .build();
                hd1 = hoaDonRepository.save(hd1);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd1).sanPhamChiTiet(varNikeRed40).soLuong(1).donGia(varNikeRed40.getGiaBan()).giaNhap(varNikeRed40.getGiaNhap()).build());

                // Order 2 (HD-WEB-001) - Completed
                HoaDon hd2 = HoaDon.builder()
                        .maHoaDon("HD-WEB-001")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("123 Nguyễn Trãi, Quận 5, TP. HCM")
                        .ngayTao(LocalDateTime.of(2026, 1, 22, 14, 15))
                        .phuongThucThanhToan("Chuyển khoản")
                        .trangThai(3)
                        .khachHang(customer2)
                        .tongTien(varAdiWht39.getGiaBan())
                        .build();
                hd2 = hoaDonRepository.save(hd2);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd2).sanPhamChiTiet(varAdiWht39).soLuong(1).donGia(varAdiWht39.getGiaBan()).giaNhap(varAdiWht39.getGiaNhap()).build());

                // February 2026
                // Order 3 (HD-POS-002) - Completed
                HoaDon hd3 = HoaDon.builder()
                        .maHoaDon("HD-POS-002")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 2, 5, 11, 20))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer3)
                        .nhanVien(staff2)
                        .tongTien(varPmaWht40.getGiaBan().multiply(BigDecimal.valueOf(2)))
                        .build();
                hd3 = hoaDonRepository.save(hd3);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd3).sanPhamChiTiet(varPmaWht40).soLuong(2).donGia(varPmaWht40.getGiaBan()).giaNhap(varPmaWht40.getGiaNhap()).build());

                // Order 4 (HD-WEB-002) - Completed
                HoaDon hd4 = HoaDon.builder()
                        .maHoaDon("HD-WEB-002")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("123 Phố Huế, Hai Bà Trưng, Hà Nội")
                        .ngayTao(LocalDateTime.of(2026, 2, 18, 16, 45))
                        .phuongThucThanhToan("COD")
                        .trangThai(3)
                        .khachHang(customer1)
                        .tongTien(varBtsBlk40.getGiaBan())
                        .build();
                hd4 = hoaDonRepository.save(hd4);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd4).sanPhamChiTiet(varBtsBlk40).soLuong(1).donGia(varBtsBlk40.getGiaBan()).giaNhap(varBtsBlk40.getGiaNhap()).build());

                // March 2026
                // Order 5 (HD-POS-003) - Completed
                HoaDon hd5 = HoaDon.builder()
                        .maHoaDon("HD-POS-003")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 3, 12, 9, 10))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer2)
                        .nhanVien(staff1)
                        .tongTien(varNikeBlk42.getGiaBan())
                        .build();
                hd5 = hoaDonRepository.save(hd5);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd5).sanPhamChiTiet(varNikeBlk42).soLuong(1).donGia(varNikeBlk42.getGiaBan()).giaNhap(varNikeBlk42.getGiaNhap()).build());

                // Order 6 (HD-WEB-003) - Completed
                HoaDon hd6 = HoaDon.builder()
                        .maHoaDon("HD-WEB-003")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("789 Trần Hưng Đạo, Quận 1, TP. HCM")
                        .ngayTao(LocalDateTime.of(2026, 3, 25, 15, 30))
                        .phuongThucThanhToan("Chuyển khoản")
                        .trangThai(3)
                        .khachHang(customer3)
                        .tongTien(varAdiBlk41.getGiaBan())
                        .build();
                hd6 = hoaDonRepository.save(hd6);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd6).sanPhamChiTiet(varAdiBlk41).soLuong(1).donGia(varAdiBlk41.getGiaBan()).giaNhap(varAdiBlk41.getGiaNhap()).build());

                // Order 7 (HD-POS-004) - Completed
                HoaDon hd7 = HoaDon.builder()
                        .maHoaDon("HD-POS-004")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 3, 29, 18, 0))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer1)
                        .nhanVien(staff2)
                        .tongTien(varPmaWht41.getGiaBan())
                        .build();
                hd7 = hoaDonRepository.save(hd7);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd7).sanPhamChiTiet(varPmaWht41).soLuong(1).donGia(varPmaWht41.getGiaBan()).giaNhap(varPmaWht41.getGiaNhap()).build());

                // April 2026
                // Order 8 (HD-POS-005) - Completed
                HoaDon hd8 = HoaDon.builder()
                        .maHoaDon("HD-POS-005")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 4, 4, 13, 15))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer3)
                        .nhanVien(staff1)
                        .tongTien(varNikeWht39.getGiaBan())
                        .build();
                hd8 = hoaDonRepository.save(hd8);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd8).sanPhamChiTiet(varNikeWht39).soLuong(1).donGia(varNikeWht39.getGiaBan()).giaNhap(varNikeWht39.getGiaNhap()).build());

                // Order 9 (HD-WEB-004) - Completed
                HoaDon hd9 = HoaDon.builder()
                        .maHoaDon("HD-WEB-004")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("456 Đường Lê Lợi, Gò Vấp, TP. HCM")
                        .ngayTao(LocalDateTime.of(2026, 4, 15, 20, 10))
                        .phuongThucThanhToan("COD")
                        .trangThai(3)
                        .khachHang(customer2)
                        .tongTien(varBtsWht42.getGiaBan())
                        .build();
                hd9 = hoaDonRepository.save(hd9);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd9).sanPhamChiTiet(varBtsWht42).soLuong(1).donGia(varBtsWht42.getGiaBan()).giaNhap(varBtsWht42.getGiaNhap()).build());

                // May 2026
                // Order 10 (HD-POS-006) - Completed
                HoaDon hd10 = HoaDon.builder()
                        .maHoaDon("HD-POS-006")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.of(2026, 5, 10, 15, 45))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer1)
                        .nhanVien(staff2)
                        .tongTien(varAdiWht39.getGiaBan().add(varPmaWht40.getGiaBan()))
                        .build();
                hd10 = hoaDonRepository.save(hd10);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd10).sanPhamChiTiet(varAdiWht39).soLuong(1).donGia(varAdiWht39.getGiaBan()).giaNhap(varAdiWht39.getGiaNhap()).build());
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd10).sanPhamChiTiet(varPmaWht40).soLuong(1).donGia(varPmaWht40.getGiaBan()).giaNhap(varPmaWht40.getGiaNhap()).build());

                // Order 11 (HD-WEB-005) - Completed
                HoaDon hd11 = HoaDon.builder()
                        .maHoaDon("HD-WEB-005")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("66 Đường số 9, Quận 7, TP. HCM")
                        .ngayTao(LocalDateTime.of(2026, 5, 20, 10, 10))
                        .phuongThucThanhToan("PayPal")
                        .trangThai(3)
                        .khachHang(customer3)
                        .nhanVien(staff1)
                        .tongTien(varNikeRed40.getGiaBan().multiply(BigDecimal.valueOf(2)))
                        .build();
                hd11 = hoaDonRepository.save(hd11);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd11).sanPhamChiTiet(varNikeRed40).soLuong(2).donGia(varNikeRed40.getGiaBan()).giaNhap(varNikeRed40.getGiaNhap()).build());

                // Order 12 (HD-WEB-006) - Completed
                HoaDon hd12 = HoaDon.builder()
                        .maHoaDon("HD-WEB-006")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("123 Nguyễn Trãi, Quận 5, TP. HCM")
                        .ngayTao(LocalDateTime.of(2026, 5, 28, 17, 30))
                        .phuongThucThanhToan("COD")
                        .trangThai(3)
                        .khachHang(customer2)
                        .tongTien(varBtsBlk40.getGiaBan())
                        .build();
                hd12 = hoaDonRepository.save(hd12);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd12).sanPhamChiTiet(varBtsBlk40).soLuong(1).donGia(varBtsBlk40.getGiaBan()).giaNhap(varBtsBlk40.getGiaNhap()).build());

                // June 2026 (Current Month)
                // Order 13 (HD-POS-007) - Completed
                HoaDon hd13 = HoaDon.builder()
                        .maHoaDon("HD-POS-007")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.now().minusDays(3))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3)
                        .khachHang(customer1)
                        .nhanVien(staff1)
                        .tongTien(varNikeRed40.getGiaBan())
                        .build();
                hd13 = hoaDonRepository.save(hd13);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd13).sanPhamChiTiet(varNikeRed40).soLuong(1).donGia(varNikeRed40.getGiaBan()).giaNhap(varNikeRed40.getGiaNhap()).build());

                // Order 14 (HD-WEB-008) - Shipping (trangThai = 2)
                HoaDon hd14 = HoaDon.builder()
                        .maHoaDon("HD-WEB-008")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("456 Đường Lê Lợi, Gò Vấp, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusHours(8))
                        .phuongThucThanhToan("COD")
                        .trangThai(2)
                        .ghiChu("Giao giờ hành chính")
                        .khachHang(customer2)
                        .tongTien(varNikeBlk42.getGiaBan().multiply(BigDecimal.valueOf(2)))
                        .build();
                hd14 = hoaDonRepository.save(hd14);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd14).sanPhamChiTiet(varNikeBlk42).soLuong(2).donGia(varNikeBlk42.getGiaBan()).giaNhap(varNikeBlk42.getGiaNhap()).build());

                // Order 15 (HD-WEB-009) - Pending Confirmation (trangThai = 0)
                HoaDon hd15 = HoaDon.builder()
                        .maHoaDon("HD-WEB-009")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("789 Trần Hưng Đạo, Quận 1, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusMinutes(50))
                        .phuongThucThanhToan("COD")
                        .trangThai(0)
                        .ghiChu("Khách hàng mới mua trực tuyến")
                        .khachHang(customer3)
                        .tongTien(varAdiWht39.getGiaBan())
                        .build();
                hd15 = hoaDonRepository.save(hd15);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd15).sanPhamChiTiet(varAdiWht39).soLuong(1).donGia(varAdiWht39.getGiaBan()).giaNhap(varAdiWht39.getGiaNhap()).build());

                // Order 16 (HD-WEB-010) - Confirmed/Packing (trangThai = 1)
                HoaDon hd16 = HoaDon.builder()
                        .maHoaDon("HD-WEB-010")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("123 Phố Huế, Hai Bà Trưng, Hà Nội")
                        .ngayTao(LocalDateTime.now().minusDays(1))
                        .phuongThucThanhToan("Chuyển khoản")
                        .trangThai(1)
                        .khachHang(customer1)
                        .nhanVien(staff2)
                        .tongTien(varPmaWht41.getGiaBan())
                        .build();
                hd16 = hoaDonRepository.save(hd16);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd16).sanPhamChiTiet(varPmaWht41).soLuong(1).donGia(varPmaWht41.getGiaBan()).giaNhap(varPmaWht41.getGiaNhap()).build());

                // Order 17 (HD-WEB-011) - Completed
                HoaDon hd17 = HoaDon.builder()
                        .maHoaDon("HD-WEB-011")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("66 Đường số 9, Quận 7, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusDays(2))
                        .phuongThucThanhToan("PayPal")
                        .trangThai(3)
                        .khachHang(customer3)
                        .nhanVien(staff1)
                        .tongTien(varBtsBlk40.getGiaBan())
                        .build();
                hd17 = hoaDonRepository.save(hd17);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd17).sanPhamChiTiet(varBtsBlk40).soLuong(1).donGia(varBtsBlk40.getGiaBan()).giaNhap(varBtsBlk40.getGiaNhap()).build());

                // Order 18 (HD-WEB-012) - Cancelled (trangThai = 4)
                HoaDon hd18 = HoaDon.builder()
                        .maHoaDon("HD-WEB-012")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("123 Phố Huế, Hai Bà Trưng, Hà Nội")
                        .ngayTao(LocalDateTime.now().minusDays(5))
                        .phuongThucThanhToan("COD")
                        .trangThai(4)
                        .ghiChu("Khách hủy đơn do đi công tác")
                        .khachHang(customer1)
                        .tongTien(varNikeRed40.getGiaBan())
                        .build();
                hd18 = hoaDonRepository.save(hd18);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd18).sanPhamChiTiet(varNikeRed40).soLuong(1).donGia(varNikeRed40.getGiaBan()).giaNhap(varNikeRed40.getGiaNhap()).build());
            }
        }

        // 12. Seed NhaCungCap
        if (nhaCungCapRepository.count() == 0) {
            nhaCungCapRepository.save(NhaCungCap.builder()
                    .maNhaCungCap("NCC-NIKE-VN")
                    .tenNhaCungCap("Công ty TNHH Nike Việt Nam")
                    .soDienThoai("02838248888")
                    .email("contact@nike.com.vn")
                    .diaChi("Lầu 8, Tòa nhà Metropolitan, 235 Đồng Khởi, Quận 1, TP. HCM")
                    .trangThai(1)
                    .build());

            nhaCungCapRepository.save(NhaCungCap.builder()
                    .maNhaCungCap("NCC-ADI-SEA")
                    .tenNhaCungCap("Công ty TNHH Adidas Việt Nam")
                    .soDienThoai("02839156000")
                    .email("contact@adidas.com.vn")
                    .diaChi("Tầng 22, Tòa nhà Deutsches Haus, 33 Lê Duẩn, Quận 1, TP. HCM")
                    .trangThai(1)
                    .build());
        }

        // 13. Seed PhieuNhapKho (Goods Receipt Note)
        if (phieuNhapKhoRepository.count() == 0) {
            NhaCungCap nccNike = nhaCungCapRepository.findByMaNhaCungCap("NCC-NIKE-VN").orElse(null);
            NguoiDung admin = nguoiDungRepository.findByTenDangNhap("admin").orElse(null);
            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAll();

            if (nccNike != null && admin != null && !variants.isEmpty()) {
                SanPhamChiTiet varNike1 = variants.stream().filter(v -> v.getMaSku().contains("NKE-AM90-RED")).findFirst().orElse(null);
                SanPhamChiTiet varNike2 = variants.stream().filter(v -> v.getMaSku().contains("NKE-AM90-BLK")).findFirst().orElse(null);

                if (varNike1 != null && varNike2 != null) {
                    PhieuNhapKho pnk = PhieuNhapKho.builder()
                            .maPhieuNhap("PNK-2026-0001")
                            .nhaCungCap(nccNike)
                            .ngayNhap(LocalDateTime.now().minusDays(10))
                            .tongTien(new BigDecimal("29000000")) // 10*1500000 + 10*1400000 = 15000000 + 14000000 = 29000000
                            .trangThai(1) // Đã nhập kho
                            .ghiChu("Nhập bổ sung kho đầu tháng")
                            .nhanVien(admin)
                            .build();

                    pnk = phieuNhapKhoRepository.save(pnk);

                    phieuNhapKhoChiTietRepository.save(PhieuNhapKhoChiTiet.builder()
                            .phieuNhapKho(pnk)
                            .sanPhamChiTiet(varNike1)
                            .soLuong(10)
                            .donGiaNhap(new BigDecimal("1500000"))
                            .build());

                    phieuNhapKhoChiTietRepository.save(PhieuNhapKhoChiTiet.builder()
                            .phieuNhapKho(pnk)
                            .sanPhamChiTiet(varNike2)
                            .soLuong(10)
                            .donGiaNhap(new BigDecimal("1400000"))
                            .build());
                }
            }
        }

        // 14. Seed dữ liệu thực tế cho Khách hàng Quyến Trần Quang
        seedQuyenTranQuangData();
    }

    private void seedQuyenTranQuangData() {
        NguoiDung quyenUser = nguoiDungRepository.findByEmail("quyentq118@gmail.com")
                .orElseGet(() -> nguoiDungRepository.findByTenDangNhap("quyentq118").orElse(null));

        VaiTro customerRole = vaiTroRepository.findByTenVaiTro("CUSTOMER").orElse(null);

        if (quyenUser == null && customerRole != null) {
            quyenUser = NguoiDung.builder()
                    .tenDangNhap("quyentq118")
                    .matKhau("123456")
                    .email("quyentq118@gmail.com")
                    .hoTen("Quyến Trần Quang")
                    .soDienThoai("0988889999")
                    .anhDaiDien("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80")
                    .vaiTro(customerRole)
                    .diemTichLuy(1580)
                    .hangThanhVien("DIAMOND")
                    .trangThaiHoatDong(true)
                    .build();
            quyenUser = nguoiDungRepository.save(quyenUser);
        }

        if (quyenUser != null) {
            List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAll();
            NguoiDung staff1 = nguoiDungRepository.findByTenDangNhap("staff1").orElse(null);

            // 1. Tạo đơn hàng thực tế kèm các Địa chỉ giao hàng khác nhau cho Quyến Trần Quang
            if (hoaDonRepository.findByKhachHangId(quyenUser.getId()).isEmpty()) {
                // Đơn hàng 1 (Hà Nội - Đã hoàn thành)
                if (!variants.isEmpty()) {
                    SanPhamChiTiet var1 = variants.get(0);
                    HoaDon hd1 = HoaDon.builder()
                            .maHoaDon("HDWEB-QUYENTQ-01")
                            .hoTenNguoiNhan("Quyến Trần Quang")
                            .soDienThoaiNhan("0988889999")
                            .diaChiGiao("Số 18, Đường Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Thành phố Hà Nội")
                            .ngayTao(LocalDateTime.now().minusDays(15))
                            .phuongThucThanhToan("Chuyển khoản VNPAY")
                            .trangThai(3) // HOAN_THANH
                            .ghiChu("Giao hỏa tốc trong ngày")
                            .khachHang(quyenUser)
                            .phiShip(new BigDecimal("30000.00"))
                            .tongTien(var1.getGiaBan().multiply(new BigDecimal(2)))
                            .build();
                    hd1 = hoaDonRepository.save(hd1);
                    hoaDonChiTietRepository.save(HoaDonChiTiet.builder()
                            .hoaDon(hd1)
                            .sanPhamChiTiet(var1)
                            .soLuong(2)
                            .donGia(var1.getGiaBan())
                            .giaNhap(var1.getGiaNhap())
                            .build());
                }

                // Đơn hàng 2 (TP. Hồ Chí Minh - Đang giao)
                if (variants.size() > 1) {
                    SanPhamChiTiet var2 = variants.get(1);
                    HoaDon hd2 = HoaDon.builder()
                            .maHoaDon("HDWEB-QUYENTQ-02")
                            .hoTenNguoiNhan("Quyến Trần Quang")
                            .soDienThoaiNhan("0988889999")
                            .diaChiGiao("Tòa nhà Titanium, 235 Đồng Khởi, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh")
                            .ngayTao(LocalDateTime.now().minusDays(7))
                            .phuongThucThanhToan("COD")
                            .trangThai(2) // DANG_GIAO
                            .ghiChu("Giao giờ hành chính")
                            .khachHang(quyenUser)
                            .phiShip(new BigDecimal("45000.00"))
                            .tongTien(var2.getGiaBan())
                            .build();
                    hd2 = hoaDonRepository.save(hd2);
                    hoaDonChiTietRepository.save(HoaDonChiTiet.builder()
                            .hoaDon(hd2)
                            .sanPhamChiTiet(var2)
                            .soLuong(1)
                            .donGia(var2.getGiaBan())
                            .giaNhap(var2.getGiaNhap())
                            .build());
                }

                // Đơn hàng 3 (Vĩnh Phúc - Chờ giao)
                if (variants.size() > 2) {
                    SanPhamChiTiet var3 = variants.get(2);
                    HoaDon hd3 = HoaDon.builder()
                            .maHoaDon("HDWEB-QUYENTQ-03")
                            .hoTenNguoiNhan("Quyến Trần Quang")
                            .soDienThoaiNhan("0988889999")
                            .diaChiGiao("TĐP Vĩnh Thịnh 1, Thị trấn Tứ Trưng, Huyện Vĩnh Tường, Tỉnh Vĩnh Phúc")
                            .ngayTao(LocalDateTime.now().minusDays(2))
                            .phuongThucThanhToan("Chuyển khoản MBBank")
                            .trangThai(1) // CHO_GIAO
                            .ghiChu("Kiểm tra hàng trước khi thanh toán")
                            .khachHang(quyenUser)
                            .phiShip(new BigDecimal("35000.00"))
                            .tongTien(var3.getGiaBan())
                            .build();
                    hd3 = hoaDonRepository.save(hd3);
                    hoaDonChiTietRepository.save(HoaDonChiTiet.builder()
                            .hoaDon(hd3)
                            .sanPhamChiTiet(var3)
                            .soLuong(1)
                            .donGia(var3.getGiaBan())
                            .giaNhap(var3.getGiaNhap())
                            .build());
                }

                // Đơn hàng 4 (POS - Mua tại quầy)
                if (!variants.isEmpty()) {
                    SanPhamChiTiet var4 = variants.get(0);
                    HoaDon hd4 = HoaDon.builder()
                            .maHoaDon("HDPOS-QUYENTQ-04")
                            .hoTenNguoiNhan("Quyến Trần Quang")
                            .soDienThoaiNhan("0988889999")
                            .diaChiGiao("Mua trực tiếp tại quầy POS GOFIT")
                            .ngayTao(LocalDateTime.now().minusDays(1))
                            .phuongThucThanhToan("Tiền mặt")
                            .trangThai(3) // HOAN_THANH
                            .khachHang(quyenUser)
                            .nhanVien(staff1)
                            .phiShip(BigDecimal.ZERO)
                            .tongTien(var4.getGiaBan())
                            .build();
                    hd4 = hoaDonRepository.save(hd4);
                    hoaDonChiTietRepository.save(HoaDonChiTiet.builder()
                            .hoaDon(hd4)
                            .sanPhamChiTiet(var4)
                            .soLuong(1)
                            .donGia(var4.getGiaBan())
                            .giaNhap(var4.getGiaNhap())
                            .build());
                }
            }

            // Seed CaLamViec nếu chưa có
            if (caLamViecRepository.count() == 0 && staff1 != null) {
                CaLamViec ca1 = CaLamViec.builder()
                        .maCa("CA-20260817-001")
                        .nhanVien(staff1)
                        .thoiGianMo(LocalDateTime.now().minusDays(1).withHour(8).withMinute(0))
                        .thoiGianDong(LocalDateTime.now().minusDays(1).withHour(16).withMinute(0))
                        .tienDauCa(new BigDecimal("2000000.00"))
                        .doanhThuTienMat(new BigDecimal("5930000.00"))
                        .doanhThuChuyenKhoan(new BigDecimal("3000000.00"))
                        .tongThuKhac(BigDecimal.ZERO)
                        .tongChiTrongCa(BigDecimal.ZERO)
                        .tienCuoiCaHeThong(new BigDecimal("7930000.00"))
                        .tienCuoiCaThucTe(new BigDecimal("7930000.00"))
                        .chenhLech(BigDecimal.ZERO)
                        .ghiChuMoCa("Mở ca sáng đầy đủ tiền lẻ")
                        .ghiChuBanGiao("Đã bàn giao đủ doanh thu ca sáng")
                        .trangThai(3) // Đã đóng
                        .buocBanGiao(2)
                        .build();
                caLamViecRepository.save(ca1);

                CaLamViec ca2 = CaLamViec.builder()
                        .maCa("CA-20260818-001")
                        .nhanVien(staff1)
                        .thoiGianMo(LocalDateTime.now().withHour(8).withMinute(0))
                        .tienDauCa(new BigDecimal("2000000.00"))
                        .doanhThuTienMat(new BigDecimal("3500000.00"))
                        .doanhThuChuyenKhoan(new BigDecimal("4380000.00"))
                        .tongThuKhac(BigDecimal.ZERO)
                        .tongChiTrongCa(BigDecimal.ZERO)
                        .tienCuoiCaHeThong(new BigDecimal("5500000.00"))
                        .tienCuoiCaThucTe(new BigDecimal("5500000.00"))
                        .chenhLech(BigDecimal.ZERO)
                        .ghiChuMoCa("Mở ca trực ngày hôm nay")
                        .trangThai(1) // Đang hoạt động
                        .buocBanGiao(1)
                        .build();
                caLamViecRepository.save(ca2);
            }

            // 2. Tạo Kênh Chat & Lịch sử tin nhắn sống động cho Quyến Trần Quang
            if (kenhChatRepository.findActiveChannelByUserId(quyenUser.getId()).isEmpty()) {
                KenhChat channel = KenhChat.builder()
                        .nguoiDung(quyenUser)
                        .nhanVien(staff1)
                        .trangThai("OPEN")
                        .build();
                channel = kenhChatRepository.save(channel);

                tinNhanChatRepository.save(TinNhanChat.builder()
                        .kenhChat(channel)
                        .nguoiGui(quyenUser)
                        .loaiNguoiGui("KHACH_HANG")
                        .noiDungTinNhan("Xin chào shop GOFIT, cho mình hỏi đôi Nike Air Zoom Pegasus 40 màu Đen size 42 có sẵn hàng ở cơ sở Cầu Giấy không ạ?")
                        .ngayGui(LocalDateTime.now().minusMinutes(30))
                        .build());

                tinNhanChatRepository.save(TinNhanChat.builder()
                        .kenhChat(channel)
                        .loaiNguoiGui("AI_BOT")
                        .noiDungTinNhan("Chào anh Quyến Trần Quang! Mẫu Nike Air Zoom Pegasus 40 Đen size 42 hiện đang còn sẵn hàng tại cửa hàng Cầu Giấy. Anh có muốn em giữ hàng hoặc hỗ trợ giao về địa chỉ Cầu Giấy không ạ?")
                        .ngayGui(LocalDateTime.now().minusMinutes(28))
                        .build());

                tinNhanChatRepository.save(TinNhanChat.builder()
                        .kenhChat(channel)
                        .nguoiGui(quyenUser)
                        .loaiNguoiGui("KHACH_HANG")
                        .noiDungTinNhan("Tôi muốn gặp trực tiếp nhân viên tư vấn để chốt đơn giao gấp trong ngày nhé.")
                        .ngayGui(LocalDateTime.now().minusMinutes(25))
                        .build());

                tinNhanChatRepository.save(TinNhanChat.builder()
                        .kenhChat(channel)
                        .loaiNguoiGui("AI_BOT")
                        .noiDungTinNhan("Đã ghi nhận! Em đã kết nối anh với nhân viên hỗ trợ trực tiếp.")
                        .ngayGui(LocalDateTime.now().minusMinutes(24))
                        .build());

                if (staff1 != null) {
                    tinNhanChatRepository.save(TinNhanChat.builder()
                            .kenhChat(channel)
                            .nguoiGui(staff1)
                            .loaiNguoiGui("NHAN_VIEN")
                            .noiDungTinNhan("Dạ em chào anh Quyến ạ! Em đã nhận yêu cầu và sẽ cho shipper giao hỏa tốc đôi Nike Pegasus 40 size 42 đến Số 18 Cầu Giấy cho anh trong vòng 30 phút ạ!")
                            .ngayGui(LocalDateTime.now().minusMinutes(10))
                            .build());
                }
            }

            // 3. Seed Sổ Địa Chỉ Giao Nhận thực tế cho Quyến Trần Quang
            if (diaChiKhachHangRepository.findByNguoiDungIdOrderByIdDesc(quyenUser.getId()).isEmpty()) {
                diaChiKhachHangRepository.save(DiaChiKhachHang.builder()
                        .nguoiDung(quyenUser)
                        .tenNguoiNhan("Quyến Trần Quang")
                        .soDienThoaiNhan("0988889999")
                        .tinhThanhPho("Thành phố Hà Nội")
                        .quanHuyen("Quận Cầu Giấy")
                        .phuongXa("Phường Quan Hoa")
                        .diaChiChiTiet("Số 18, Đường Cầu Giấy")
                        .diaChiDayDu("Số 18, Đường Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Thành phố Hà Nội")
                        .tenGoiNho("Nhà riêng (Mặc định)")
                        .laMacDinh(true)
                        .build());

                diaChiKhachHangRepository.save(DiaChiKhachHang.builder()
                        .nguoiDung(quyenUser)
                        .tenNguoiNhan("Quyến Trần Quang")
                        .soDienThoaiNhan("0988889999")
                        .tinhThanhPho("Thành phố Hồ Chí Minh")
                        .quanHuyen("Quận 1")
                        .phuongXa("Phường Bến Nghé")
                        .diaChiChiTiet("Tòa nhà Titanium, 235 Đồng Khởi")
                        .diaChiDayDu("Tòa nhà Titanium, 235 Đồng Khởi, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh")
                        .tenGoiNho("Văn phòng làm việc")
                        .laMacDinh(false)
                        .build());

                diaChiKhachHangRepository.save(DiaChiKhachHang.builder()
                        .nguoiDung(quyenUser)
                        .tenNguoiNhan("Quyến Trần Quang")
                        .soDienThoaiNhan("0988889999")
                        .tinhThanhPho("Tỉnh Vĩnh Phúc")
                        .quanHuyen("Huyện Vĩnh Tường")
                        .phuongXa("Thị trấn Tứ Trưng")
                        .diaChiChiTiet("TDP Vĩnh Thịnh 1")
                        .diaChiDayDu("TDP Vĩnh Thịnh 1, Thị trấn Tứ Trưng, Huyện Vĩnh Tường, Tỉnh Vĩnh Phúc")
                        .tenGoiNho("Quê quán")
                        .laMacDinh(false)
                        .build());
            }
        }
    }
}