-- Fix Font Encoding by cleaning up rows 8..18 and re-inserting with UTF-8
DELETE FROM hoa_don_chi_tiet WHERE id_hoa_don IN (SELECT id FROM hoa_don WHERE id_khach_hang >= 8);
DELETE FROM hoa_don WHERE id_khach_hang >= 8;
DELETE FROM dia_chi_khach_hang WHERE id_nguoi_dung >= 8;
DELETE FROM nguoi_dung WHERE id >= 8;

-- 1. THÊM DANH SÁCH KHÁCH HÀNG THỰC TẾ (Nguoi Dung với id_vai_tro = 3)
INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ho_ten, email, so_dien_thoai, anh_dai_dien, diem_tich_luy, hang_thanh_vien, trang_thai_hoat_dong, id_vai_tro, ngay_tao, phien_ban)
VALUES 
('minhhn', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Hoàng Nhật Minh', 'minhhn@gmail.com', '0918234567', 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150', 850, N'Vàng', 1, 3, DATEADD(DAY, -90, GETDATE()), 0),
('trangdt', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Đỗ Thu Trang', 'trangdt@gmail.com', '0938887766', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150', 1450, N'Bạch Kim', 1, 3, DATEADD(DAY, -120, GETDATE()), 0),
('anhnv', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Nguyễn Việt Anh', 'anhnv@gmail.com', '0976543210', 'https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150', 620, N'Bạc', 1, 3, DATEADD(DAY, -75, GETDATE()), 0),
('huongpt', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Phạm Thu Hương', 'huongpt@gmail.com', '0903456789', 'https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150', 2100, N'Kim Cương', 1, 3, DATEADD(DAY, -180, GETDATE()), 0),
('tuanla', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Lê Anh Tuấn', 'tuanla@gmail.com', '0983123456', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150', 310, N'Đồng', 1, 3, DATEADD(DAY, -45, GETDATE()), 0),
('ngocdt', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Đoàn Thị Bích Ngọc', 'ngocdt@gmail.com', '0945678901', 'https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150', 920, N'Vàng', 1, 3, DATEADD(DAY, -85, GETDATE()), 0),
('ducnm', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Ngô Minh Đức', 'ducnm@gmail.com', '0966778899', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150', 1150, N'Bạch Kim', 1, 3, DATEADD(DAY, -110, GETDATE()), 0),
('linhnt', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Nguyễn Thùy Linh', 'linhnt@gmail.com', '0919876543', 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150', 480, N'Bạc', 1, 3, DATEADD(DAY, -60, GETDATE()), 0),
('dungpv', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Phạm Văn Dũng', 'dungpv@gmail.com', '0978998877', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150', 750, N'Vàng', 1, 3, DATEADD(DAY, -70, GETDATE()), 0),
('khanhhv', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Hoàng Văn Khánh', 'khanhhv@gmail.com', '0909112233', 'https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150', 380, N'Đồng', 1, 3, DATEADD(DAY, -50, GETDATE()), 0),
('maipth', '$2a$10$wEkgKk8/s56bM7gP5kZfI.Zk8X0j2yB.kL8m.yA5kZfI.Zk8X0j2y', N'Phan Thị Hồng Mai', 'maipth@gmail.com', '0933221100', 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150', 1650, N'Kim Cương', 1, 3, DATEADD(DAY, -140, GETDATE()), 0);

-- 2. SEED SỔ ĐỊA CHỈ THỰC TẾ CHO TOÀN BỘ KHÁCH HÀNG (dia_chi_khach_hang)
DECLARE @id_minh BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'minhhn');
DECLARE @id_trang BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'trangdt');
DECLARE @id_anh BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'anhnv');
DECLARE @id_huong BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'huongpt');
DECLARE @id_tuan BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'tuanla');
DECLARE @id_ngoc BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'ngocdt');
DECLARE @id_duc BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'ducnm');
DECLARE @id_linh BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'linhnt');
DECLARE @id_dung BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'dungpv');
DECLARE @id_khanh BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'khanhhv');
DECLARE @id_mai BIGINT = (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'maipth');

-- Minh
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_minh, N'Hoàng Nhật Minh', '0918234567', N'Thành phố Hà Nội', N'Quận Hai Bà Trưng', N'Phường Phạm Đình Hổ', N'Số 15, Phố Hàng Chuối', N'Số 15, Phố Hàng Chuối, Phường Phạm Đình Hổ, Quận Hai Bà Trưng, Thành phố Hà Nội', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_minh, N'Hoàng Nhật Minh', '0918234567', N'Thành phố Hà Nội', N'Quận Nam Từ Liêm', N'Phường Mễ Trì', N'Tầng 8, Tòa Keangnam Landmark 72', N'Tầng 8, Tòa Keangnam Landmark 72, Phường Mễ Trì, Quận Nam Từ Liêm, Thành phố Hà Nội', N'Văn phòng làm việc', 0, GETDATE(), GETDATE());

-- Trang
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_trang, N'Đỗ Thu Trang', '0938887766', N'Thành phố Hà Nội', N'Quận Bắc Từ Liêm', N'Phường Xuân Đỉnh', N'Biệt thự 12, Khu đô thị Ciputra', N'Biệt thự 12, Khu đô thị Ciputra, Phường Xuân Đỉnh, Quận Bắc Từ Liêm, Thành phố Hà Nội', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_trang, N'Đỗ Thu Trang', '0938887766', N'Thành phố Hà Nội', N'Quận Hai Bà Trưng', N'Phường Ngô Thì Nhậm', N'Số 104, Phố Huế', N'Số 104, Phố Huế, Phường Ngô Thì Nhậm, Quận Hai Bà Trưng, Thành phố Hà Nội', N'Cửa hàng thời trang', 0, GETDATE(), GETDATE());

-- Anh
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_anh, N'Nguyễn Việt Anh', '0976543210', N'Thành phố Hà Nội', N'Quận Long Biên', N'Phường Gia Thụy', N'Số 482, Đường Nguyễn Văn Cừ', N'Số 482, Đường Nguyễn Văn Cừ, Phường Gia Thụy, Quận Long Biên, Thành phố Hà Nội', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE());

-- Huong
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_huong, N'Phạm Thu Hương', '0903456789', N'Thành phố Hồ Chí Minh', N'Quận 2', N'Phường Thảo Điền', N'Căn hộ 1502, Masteri Thảo Điền', N'Căn hộ 1502, Masteri Thảo Điền, Phường Thảo Điền, Quận 2, Thành phố Hồ Chí Minh', N'Căn hộ (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_huong, N'Phạm Thu Hương', '0903456789', N'Thành phố Hồ Chí Minh', N'Quận 1', N'Phường Bến Nghé', N'Vincom Center, 72 Lê Thánh Tôn', N'Vincom Center, 72 Lê Thánh Tôn, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh', N'Văn phòng làm việc', 0, GETDATE(), GETDATE()),
(@id_huong, N'Bác Phạm Văn Toàn', '0912113355', N'Tỉnh Vĩnh Phúc', N'Thành phố Phúc Yên', N'Phường Hùng Vương', N'Số 35, Đường Lê Duẩn', N'Số 35, Đường Lê Duẩn, Phường Hùng Vương, Thành phố Phúc Yên, Tỉnh Vĩnh Phúc', N'Quê quán', 0, GETDATE(), GETDATE());

-- Tuan
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_tuan, N'Lê Anh Tuấn', '0983123456', N'Thành phố Hà Nội', N'Quận Thanh Xuân', N'Phường Thượng Đình', N'Số 89, Đường Nguyễn Trãi', N'Số 89, Đường Nguyễn Trãi, Phường Thượng Đình, Quận Thanh Xuân, Thành phố Hà Nội', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE());

-- Ngoc
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_ngoc, N'Đoàn Thị Bích Ngọc', '0945678901', N'Thành phố Đà Nẵng', N'Quận Hải Châu', N'Phường Hải Châu 1', N'Số 26, Đường Hùng Vương', N'Số 26, Đường Hùng Vương, Phường Hải Châu 1, Quận Hải Châu, Thành phố Đà Nẵng', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_ngoc, N'Đoàn Thị Bích Ngọc', '0945678901', N'Thành phố Đà Nẵng', N'Quận Sơn Trà', N'Phường Phước Mỹ', N'Số 88, Đường Võ Nguyên Giáp', N'Số 88, Đường Võ Nguyên Giáp, Phường Phước Mỹ, Quận Sơn Trà, Thành phố Đà Nẵng', N'Villa Sơn Trà', 0, GETDATE(), GETDATE());

-- Duc
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_duc, N'Ngô Minh Đức', '0966778899', N'Thành phố Hồ Chí Minh', N'Quận 5', N'Phường 4', N'Số 72, Đường Lê Hồng Phong', N'Số 72, Đường Lê Hồng Phong, Phường 4, Quận 5, Thành phố Hồ Chí Minh', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_duc, N'Ngô Minh Đức', '0966778899', N'Thành phố Hồ Chí Minh', N'Quận 1', N'Phường Bến Nghé', N'Tòa nhà Bitexco, Số 2 Hải Triều', N'Tòa nhà Bitexco, Số 2 Hải Triều, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh', N'Văn phòng làm việc', 0, GETDATE(), GETDATE());

-- Linh
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_linh, N'Nguyễn Thùy Linh', '0919876543', N'Thành phố Cần Thơ', N'Quận Ninh Kiều', N'Phường An Phú', N'Số 105, Đường Trần Hưng Đạo', N'Số 105, Đường Trần Hưng Đạo, Phường An Phú, Quận Ninh Kiều, Thành phố Cần Thơ', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE());

-- Dung
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_dung, N'Phạm Văn Dũng', '0978998877', N'Thành phố Hải Phòng', N'Quận Ngô Quyền', N'Phường Lạch Tray', N'Số 54, Phố Lạch Tray', N'Số 54, Phố Lạch Tray, Phường Lạch Tray, Quận Ngô Quyền, Thành phố Hải Phòng', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE());

-- Khanh
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_khanh, N'Hoàng Văn Khánh', '0909112233', N'Tỉnh Quảng Ninh', N'Thành phố Hạ Long', N'Phường Bạch Đằng', N'Số 18, Đường 25/4', N'Số 18, Đường 25/4, Phường Bạch Đằng, Thành phố Hạ Long, Tỉnh Quảng Ninh', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE());

-- Mai
INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao, ngay_cap_nhat)
VALUES 
(@id_mai, N'Phan Thị Hồng Mai', '0933221100', N'Thành phố Hồ Chí Minh', N'Quận 3', N'Phường Võ Thị Sáu', N'Số 68, Đường Pasteur', N'Số 68, Đường Pasteur, Phường Võ Thị Sáu, Quận 3, Thành phố Hồ Chí Minh', N'Nhà riêng (Mặc định)', 1, GETDATE(), GETDATE()),
(@id_mai, N'Phan Thị Hồng Mai', '0933221100', N'Thành phố Hồ Chí Minh', N'Quận 3', N'Phường 10', N'Số 250, Đường Cách Mạng Tháng 8', N'Số 250, Đường Cách Mạng Tháng 8, Phường 10, Quận 3, Thành phố Hồ Chí Minh', N'Shop thời trang', 0, GETDATE(), GETDATE());

-- 3. SEED ĐƠN HÀNG THỰC TẾ CHO TẤT CẢ KHÁCH HÀNG (hoa_don & hoa_don_chi_tiet)
DECLARE @spct_af1_den_40 BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 1);
DECLARE @spct_af1_trang_41 BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 1 AND id <> @spct_af1_den_40);
DECLARE @spct_adidas_terrex BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 2);
DECLARE @spct_puma_homura BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 3);
DECLARE @spct_bitis_street BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 4);
DECLARE @spct_nike_structure BIGINT = (SELECT TOP 1 id FROM san_pham_chi_tiet WHERE id_san_pham = 5);

IF @spct_af1_den_40 IS NULL SET @spct_af1_den_40 = 1;
IF @spct_af1_trang_41 IS NULL SET @spct_af1_trang_41 = 2;
IF @spct_adidas_terrex IS NULL SET @spct_adidas_terrex = 4;
IF @spct_puma_homura IS NULL SET @spct_puma_homura = 7;
IF @spct_bitis_street IS NULL SET @spct_bitis_street = 9;
IF @spct_nike_structure IS NULL SET @spct_nike_structure = 11;

-- Thêm đơn cho Hoàng Nhật Minh
INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-MINHHN-01', @id_minh, N'Hoàng Nhật Minh', '0918234567', N'Số 15, Phố Hàng Chuối, Phường Phạm Đình Hổ, Quận Hai Bà Trưng, Thành phố Hà Nội', 'minhhn@gmail.com', DATEADD(DAY, -15, GETDATE()), 2500000, 'VNPAY', 3, N'Giao giờ hành chính', 50000, 30000);
DECLARE @hd_minh1 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES (@hd_minh1, @spct_af1_den_40, 1, 2500000, 1800000);

INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-MINHHN-02', @id_minh, N'Hoàng Nhật Minh', '0918234567', N'Tầng 8, Tòa Keangnam Landmark 72, Phường Mễ Trì, Quận Nam Từ Liêm, Thành phố Hà Nội', 'minhhn@gmail.com', DATEADD(DAY, -2, GETDATE()), 3900000, 'COD', 2, N'Gọi trước khi giao 15 phút', 0, 30000);
DECLARE @hd_minh2 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES (@hd_minh2, @spct_adidas_terrex, 1, 3900000, 2800000);

-- Thêm đơn cho Đỗ Thu Trang
INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-TRANGDT-01', @id_trang, N'Đỗ Thu Trang', '0938887766', N'Biệt thự 12, Khu đô thị Ciputra, Phường Xuân Đỉnh, Quận Bắc Từ Liêm, Thành phố Hà Nội', 'trangdt@gmail.com', DATEADD(DAY, -30, GETDATE()), 4900000, 'VNPAY', 3, N'Đóng gói hộp quà', 100000, 0);
DECLARE @hd_trang1 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES 
(@hd_trang1, @spct_af1_trang_41, 1, 2400000, 1750000),
(@hd_trang1, @spct_af1_den_40, 1, 2500000, 1800000);

-- Thêm đơn cho Phạm Thu Hương (Khách VIP Kim Cương)
INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-HUONGPT-01', @id_huong, N'Phạm Thu Hương', '0903456789', N'Căn hộ 1502, Masteri Thảo Điền, Phường Thảo Điền, Quận 2, Thành phố Hồ Chí Minh', 'huongpt@gmail.com', DATEADD(DAY, -40, GETDATE()), 6850000, 'VNPAY', 3, N'Khách VIP giao hỏa tốc', 200000, 0);
DECLARE @hd_huong1 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES 
(@hd_huong1, @spct_adidas_terrex, 1, 3900000, 2800000),
(@hd_huong1, @spct_nike_structure, 1, 2950000, 2100000);

INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-HUONGPT-02', @id_huong, N'Phạm Thu Hương', '0903456789', N'Vincom Center, 72 Lê Thánh Tôn, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh', 'huongpt@gmail.com', DATEADD(DAY, -1, GETDATE()), 1950000, 'COD', 1, N'Giao lễ tân tòa nhà', 0, 30000);
DECLARE @hd_huong2 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES (@hd_huong2, @spct_puma_homura, 1, 1950000, 1400000);

-- Thêm đơn cho Đoàn Thị Bích Ngọc (Đà Nẵng)
INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-NGOCDT-01', @id_ngoc, N'Đoàn Thị Bích Ngọc', '0945678901', N'Số 26, Đường Hùng Vương, Phường Hải Châu 1, Quận Hải Châu, Thành phố Đà Nẵng', 'ngocdt@gmail.com', DATEADD(DAY, -20, GETDATE()), 2800000, 'VNPAY', 3, N'Đã thanh toán Online', 0, 35000);
DECLARE @hd_ngoc1 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES 
(@hd_ngoc1, @spct_puma_homura, 1, 1950000, 1400000),
(@hd_ngoc1, @spct_bitis_street, 1, 850000, 600000);

-- Thêm đơn cho Ngô Minh Đức (TP HCM)
INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, email, ngay_tao, tong_tien, phuong_thuc_thanh_toan, trang_thai, ghi_chu, tien_giam_gia, phi_ship)
VALUES ('HD-WEB-DUCNM-01', @id_duc, N'Ngô Minh Đức', '0966778899', N'Số 72, Đường Lê Hồng Phong, Phường 4, Quận 5, Thành phố Hồ Chí Minh', 'ducnm@gmail.com', DATEADD(DAY, -10, GETDATE()), 2950000, 'COD', 3, N'Kiểm tra hàng trước khi nhận', 0, 30000);
DECLARE @hd_duc1 BIGINT = SCOPE_IDENTITY();
INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
VALUES (@hd_duc1, @spct_nike_structure, 1, 2950000, 2100000);
