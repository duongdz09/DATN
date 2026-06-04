package com.titanium.shoeshop.config;

import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
    private final VaiTroRepository vaiTroRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DotGiamGiaRepository dotGiamGiaRepository;
    private final HoaDonRepository hoaDonRepository;
    private final HoaDonChiTietRepository hoaDonChiTietRepository;
    private final VoucherRepository voucherRepository;
    private final DoiTraHangRepository doiTraHangRepository;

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

        // 8. Seed SanPham & SanPhamChiTiet
        if (sanPhamRepository.count() == 0 && thuongHieuRepository.count() > 0) {
            List<ThuongHieu> brands = thuongHieuRepository.findAll();
            List<DanhMuc> cats = danhMucRepository.findAll();
            List<DeGiay> soles = deGiayRepository.findAll();
            List<ChatLieu> mats = chatLieuRepository.findAll();
            List<CoGiay> collars = coGiayRepository.findAll();
            List<KichCo> sizes = kichCoRepository.findAll();
            List<MauSac> colors = mauSacRepository.findAll();

            // Product 1: Nike Air Max 90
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
                    .build();
            sp1 = sanPhamRepository.save(sp1);
            hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp1).duongDanAnh("https://images.unsplash.com/photo-1542291026-7eec264c27ff").laAnhChinh(true).thuTuHienThi(1).build());

            // Add variants sp1
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-RED-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đỏ")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2500000")).soLuongTon(15).mucTonKhoToiThieu(5).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-BLK-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2400000")).soLuongTon(22).mucTonKhoToiThieu(5).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp1).maSku("NKE-AM90-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2800000")).giaBan(new BigDecimal("2500000")).soLuongTon(3).mucTonKhoToiThieu(5).build());

            // Product 2: Adidas Ultraboost 22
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
                    .build();
            sp2 = sanPhamRepository.save(sp2);
            hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp2).duongDanAnh("https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a").laAnhChinh(true).thuTuHienThi(1).build());

            // Add variants sp2
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-WHT-39").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 39).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3900000")).soLuongTon(8).mucTonKhoToiThieu(3).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-BLK-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3900000")).soLuongTon(12).mucTonKhoToiThieu(3).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp2).maSku("ADI-UB22-BLU-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Xanh Dương")).findFirst().get()).giaNiemYet(new BigDecimal("4500000")).giaBan(new BigDecimal("3800000")).soLuongTon(0).mucTonKhoToiThieu(3).build());

            // Product 3: Puma Cali Classic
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
            hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp3).duongDanAnh("https://images.unsplash.com/photo-1608231387042-66d1773070a5").laAnhChinh(true).thuTuHienThi(1).build());

            // Add variants sp3
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp3).maSku("PMA-CALI-WHT-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2200000")).giaBan(new BigDecimal("1950000")).soLuongTon(20).mucTonKhoToiThieu(5).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp3).maSku("PMA-CALI-WHT-41").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 41).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("2200000")).giaBan(new BigDecimal("1950000")).soLuongTon(18).mucTonKhoToiThieu(5).build());

            // Product 4: Biti's Hunter Street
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
            hinhAnhSanPhamRepository.save(HinhAnhSanPham.builder().sanPham(sp4).duongDanAnh("https://images.unsplash.com/photo-1600185365483-26d7a4cc7519").laAnhChinh(true).thuTuHienThi(1).build());

            // Add variants sp4
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp4).maSku("BTS-HTS-BLK-40").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 40).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Đen")).findFirst().get()).giaNiemYet(new BigDecimal("950000")).giaBan(new BigDecimal("850000")).soLuongTon(30).mucTonKhoToiThieu(10).build());
            sanPhamChiTietRepository.save(SanPhamChiTiet.builder().sanPham(sp4).maSku("BTS-HTS-WHT-42").kichCo(sizes.stream().filter(s -> s.getGiaTri() == 42).findFirst().get()).mauSac(colors.stream().filter(c -> c.getTenMau().equals("Trắng")).findFirst().get()).giaNiemYet(new BigDecimal("950000")).giaBan(new BigDecimal("850000")).soLuongTon(25).mucTonKhoToiThieu(10).build());
        }

        // 9. Seed DotGiamGia (Promotions)
        if (dotGiamGiaRepository.count() == 0) {
            List<SanPham> products = sanPhamRepository.findAll();
            if (products.size() >= 4) {
                // 9.1 Active Promotion
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Khuyến mãi Chào Hè 2026")
                        .giaTriGiam(15)
                        .ngayBatDau(LocalDateTime.now().minusDays(2))
                        .ngayKetThuc(LocalDateTime.now().plusDays(28))
                        .trangThai(1)
                        .sanPhams(Arrays.asList(products.get(0), products.get(1))) // Nike, Adidas
                        .build());

                // 9.2 Upcoming Promotion
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Siêu Sale Mùa Thu 2026")
                        .giaTriGiam(20)
                        .ngayBatDau(LocalDateTime.now().plusDays(10))
                        .ngayKetThuc(LocalDateTime.now().plusDays(40))
                        .trangThai(1)
                        .sanPhams(Arrays.asList(products.get(2))) // Puma
                        .build());

                // 9.3 Expired Promotion
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Khuyến mãi Tết Ất Tỵ 2025")
                        .giaTriGiam(10)
                        .ngayBatDau(LocalDateTime.now().minusDays(90))
                        .ngayKetThuc(LocalDateTime.now().minusDays(60))
                        .trangThai(1)
                        .sanPhams(Arrays.asList(products.get(3))) // Bitis
                        .build());

                // 9.4 Inactive Promotion
                dotGiamGiaRepository.save(DotGiamGia.builder()
                        .tenChienDich("Sự kiện Chạy bộ 2026")
                        .giaTriGiam(5)
                        .ngayBatDau(LocalDateTime.now().minusDays(1))
                        .ngayKetThuc(LocalDateTime.now().plusDays(10))
                        .trangThai(0) // Tạm khóa
                        .sanPhams(Arrays.asList(products.get(1))) // Adidas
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

                // 10.1 Order 1: POS cash Completed
                SanPhamChiTiet var1 = variants.stream().filter(v -> v.getMaSku().equals("NKE-AM90-RED-40")).findFirst().get();
                HoaDon hd1 = HoaDon.builder()
                        .maHoaDon("HD-POS-001")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("Mua trực tiếp tại quầy POS")
                        .ngayTao(LocalDateTime.now().minusDays(2))
                        .phuongThucThanhToan("Tiền mặt")
                        .trangThai(3) // Đã giao / Hoàn thành
                        .ghiChu("Khách mua lẻ thanh toán tiền mặt tại quầy")
                        .khachHang(customer1)
                        .nhanVien(staff1)
                        .tongTien(var1.getGiaBan())
                        .build();
                hd1 = hoaDonRepository.save(hd1);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd1).sanPhamChiTiet(var1).soLuong(1).donGia(var1.getGiaBan()).build());

                // 10.2 Order 2: Online COD, Shipping (trangthai=2)
                SanPhamChiTiet var2 = variants.stream().filter(v -> v.getMaSku().equals("NKE-AM90-BLK-42")).findFirst().get();
                HoaDon hd2 = HoaDon.builder()
                        .maHoaDon("HD-WEB-002")
                        .hoTenNguoiNhan(customer2.getHoTen())
                        .soDienThoaiNhan(customer2.getSoDienThoai())
                        .diaChiGiao("456 Đường Lê Lợi, Quận Gò Vấp, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusHours(5))
                        .phuongThucThanhToan("COD")
                        .trangThai(2) // Đang giao
                        .ghiChu("Khách nhận buổi chiều sau 5h")
                        .khachHang(customer2)
                        .nhanVien(null)
                        .tongTien(var2.getGiaBan().multiply(BigDecimal.valueOf(2)))
                        .build();
                hd2 = hoaDonRepository.save(hd2);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd2).sanPhamChiTiet(var2).soLuong(2).donGia(var2.getGiaBan()).build());

                // 10.3 Order 3: Online COD, Pending Confirmation (trangthai=0)
                SanPhamChiTiet var3 = variants.stream().filter(v -> v.getMaSku().equals("ADI-UB22-WHT-39")).findFirst().get();
                HoaDon hd3 = HoaDon.builder()
                        .maHoaDon("HD-WEB-003")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("789 Trần Hưng Đạo, Quận 1, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusMinutes(45))
                        .phuongThucThanhToan("COD")
                        .trangThai(0) // Chờ xác nhận
                        .ghiChu("Đơn đặt hàng trực tuyến mới tinh")
                        .khachHang(customer3)
                        .nhanVien(null)
                        .tongTien(var3.getGiaBan())
                        .build();
                hd3 = hoaDonRepository.save(hd3);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd3).sanPhamChiTiet(var3).soLuong(1).donGia(var3.getGiaBan()).build());

                // 10.4 Order 4: Online Bank Transfer, Packing/Confirmed (trangthai=1)
                SanPhamChiTiet var4 = variants.stream().filter(v -> v.getMaSku().equals("PMA-CALI-WHT-41")).findFirst().get();
                HoaDon hd4 = HoaDon.builder()
                        .maHoaDon("HD-WEB-004")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("123 Phố Huế, Quận Hai Bà Trưng, Hà Nội")
                        .ngayTao(LocalDateTime.now().minusDays(1))
                        .phuongThucThanhToan("Chuyển khoản")
                        .trangThai(1) // Chờ giao hàng
                        .ghiChu("Đã chuyển khoản qua ngân hàng Techcombank")
                        .khachHang(customer1)
                        .nhanVien(staff2)
                        .tongTien(var4.getGiaBan())
                        .build();
                hd4 = hoaDonRepository.save(hd4);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd4).sanPhamChiTiet(var4).soLuong(1).donGia(var4.getGiaBan()).build());

                // 10.5 Order 5: Online PayPal, Completed (trangthai=3)
                SanPhamChiTiet var5 = variants.stream().filter(v -> v.getMaSku().equals("BTS-HTS-BLK-40")).findFirst().get();
                HoaDon hd5 = HoaDon.builder()
                        .maHoaDon("HD-WEB-005")
                        .hoTenNguoiNhan(customer3.getHoTen())
                        .soDienThoaiNhan(customer3.getSoDienThoai())
                        .diaChiGiao("66 Đường số 9, Quận 7, TP. HCM")
                        .ngayTao(LocalDateTime.now().minusDays(3))
                        .phuongThucThanhToan("PayPal")
                        .trangThai(3) // Đã giao / Hoàn thành
                        .ghiChu("Đã thanh toán qua Paypal quốc tế")
                        .khachHang(customer3)
                        .nhanVien(staff1)
                        .tongTien(var5.getGiaBan())
                        .build();
                hd5 = hoaDonRepository.save(hd5);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd5).sanPhamChiTiet(var5).soLuong(1).donGia(var5.getGiaBan()).build());

                // 10.6 Order 6: Online COD, Cancelled (trangthai=4)
                HoaDon hd6 = HoaDon.builder()
                        .maHoaDon("HD-WEB-006")
                        .hoTenNguoiNhan(customer1.getHoTen())
                        .soDienThoaiNhan(customer1.getSoDienThoai())
                        .diaChiGiao("123 Phố Huế, Quận Hai Bà Trưng, Hà Nội")
                        .ngayTao(LocalDateTime.now().minusDays(5))
                        .phuongThucThanhToan("COD")
                        .trangThai(4) // Đã hủy
                        .ghiChu("Khách gọi điện xin hủy đơn do đi công tác đột xuất")
                        .khachHang(customer1)
                        .nhanVien(null)
                        .tongTien(var1.getGiaBan())
                        .build();
                hd6 = hoaDonRepository.save(hd6);
                hoaDonChiTietRepository.save(HoaDonChiTiet.builder().hoaDon(hd6).sanPhamChiTiet(var1).soLuong(1).donGia(var1.getGiaBan()).build());
            }
        }

        // 11. Seed DoiTraHang (Returns & Exchanges)
        if (doiTraHangRepository.count() == 0) {
            List<HoaDon> orders = hoaDonRepository.findAll();
            if (orders.size() >= 5) {
                HoaDon hd1 = orders.stream().filter(h -> h.getMaHoaDon().equals("HD-POS-001")).findFirst().orElse(null);
                HoaDon hd5 = orders.stream().filter(h -> h.getMaHoaDon().equals("HD-WEB-005")).findFirst().orElse(null);
                
                NguoiDung staff1 = nguoiDungRepository.findByTenDangNhap("staff1").orElse(null);

                if (hd1 != null && !hd1.getChiTietHoaDons().isEmpty()) {
                    HoaDonChiTiet dt1 = hd1.getChiTietHoaDons().get(0);
                    // Đổi hàng: đổi từ size 40 sang size 41
                    List<SanPhamChiTiet> variants = sanPhamChiTietRepository.findAll();
                    SanPhamChiTiet newVar = variants.stream()
                            .filter(v -> v.getSanPham().getId().equals(dt1.getSanPhamChiTiet().getSanPham().getId()) && v.getKichCo().getGiaTri() == 41)
                            .findFirst().orElse(null);

                    doiTraHangRepository.save(DoiTraHang.builder()
                            .maYeuCau("DT-00000001")
                            .hoaDon(hd1)
                            .hoaDonChiTiet(dt1)
                            .soLuong(1)
                            .kieuYeuCau(1) // Đổi hàng
                            .lyDo("Size 40 hơi chật, đổi sang size 41")
                            .ngayTao(LocalDateTime.now().minusDays(1))
                            .ngayXuLy(LocalDateTime.now())
                            .trangThai(2) // Đã hoàn thành
                            .sanPhamChiTietMoi(newVar)
                            .phiDoiTra(BigDecimal.ZERO)
                            .tienHoanTra(BigDecimal.ZERO)
                            .ghiChu("Đã đổi hàng thành công tại quầy")
                            .nhanVien(staff1)
                            .build());
                }

                if (hd5 != null && !hd5.getChiTietHoaDons().isEmpty()) {
                    HoaDonChiTiet dt5 = hd5.getChiTietHoaDons().get(0);
                    // Trả hàng: rách da
                    doiTraHangRepository.save(DoiTraHang.builder()
                            .maYeuCau("DT-00000002")
                            .hoaDon(hd5)
                            .hoaDonChiTiet(dt5)
                            .soLuong(1)
                            .kieuYeuCau(0) // Trả hàng hoàn tiền
                            .lyDo("Đế giày bị bong keo nhẹ")
                            .ngayTao(LocalDateTime.now().minusHours(4))
                            .trangThai(0) // Chờ xử lý
                            .phiDoiTra(BigDecimal.ZERO)
                            .tienHoanTra(dt5.getDonGia())
                            .ghiChu("Khách gửi bưu điện yêu cầu hoàn tiền")
                            .nhanVien(null)
                            .build());
                }
            }
        }
    }
}
