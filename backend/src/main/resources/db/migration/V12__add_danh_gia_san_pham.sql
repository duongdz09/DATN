-- Migration V12: Add danh_gia_san_pham table and initial seed data

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'danh_gia_san_pham')
BEGIN
    CREATE TABLE danh_gia_san_pham (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        id_san_pham BIGINT NOT NULL,
        id_nguoi_dung BIGINT NULL,
        id_hoa_don BIGINT NULL,
        so_sao INT NOT NULL CHECK (so_sao >= 1 AND so_sao <= 5),
        noi_dung NVARCHAR(1000) NULL,
        hinh_anh NVARCHAR(MAX) NULL,
        phan_hoi_admin NVARCHAR(1000) NULL,
        thoi_gian_phan_hoi DATETIME2(6) NULL,
        trang_thai INT NOT NULL DEFAULT 1, -- 1: Hiển thị, 0: Ẩn
        ngay_tao DATETIME2(6) NOT NULL DEFAULT GETDATE(),
        CONSTRAINT fk_danh_gia_san_pham FOREIGN KEY (id_san_pham) REFERENCES san_pham(id) ON DELETE CASCADE,
        CONSTRAINT fk_danh_gia_nguoi_dung FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id) ON DELETE SET NULL,
        CONSTRAINT fk_danh_gia_hoa_don FOREIGN KEY (id_hoa_don) REFERENCES hoa_don(id) ON DELETE SET NULL
    );
END;

-- Seed initial reviews for existing products to populate Admin UI matching reference screenshot
IF EXISTS (SELECT 1 FROM san_pham WHERE id = 1) AND NOT EXISTS (SELECT * FROM danh_gia_san_pham WHERE id_san_pham = 1)
BEGIN
    -- Product 1: Nike Air Force 1 Low White (id 1)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (1, 2, NULL, 5, N'Giày đi rất êm chân, đúng size, giao hàng cực kỳ nhanh chóng. Rất hài lòng!', N'["https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=400"]', N'Cảm ơn bạn đã tin tưởng và ủng hộ GOFIT! Đừng quên theo dõi shop để cập nhật nhiều mẫu mới nhé.', '2026-05-06 17:00:00', 1, '2026-05-06 16:00:00');

    -- Product 2: Adidas Ultraboost Light (id 2)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (2, 3, NULL, 4, N'Giày đẹp, đế đệm êm chạy bộ thích lắm. Tuy nhiên đóng gói hộp hơi móp nhẹ.', NULL, N'Cảm ơn bạn đã phản hồi. Shop sẽ rút kinh nghiệm đóng gói bọc xốp cẩn thận hơn ạ!', '2026-05-07 18:00:00', 1, '2026-05-07 17:00:00');

    -- Product 3: Converse Chuck 70 High (id 3)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (3, 2, NULL, 4, N'Kiểu dáng cổ điển phối đồ rất đẹp, vải dày dặn.', NULL, NULL, NULL, 1, '2026-05-08 18:00:00');

    -- Product 4: Vans Old Skool Black White (id 4)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (4, 3, NULL, 3, N'Đế hơi cứng lúc mới đi nhưng dáng đẹp, giao đúng mẫu.', NULL, NULL, NULL, 1, '2026-05-09 19:00:00');

    -- Product 5: Puma RS-X Reinvention (id 5)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (5, 2, NULL, 5, N'Mẫu Puma này đẹp xuất sắc, phối màu thời trang!', NULL, N'Shop cảm ơn bạn rất nhiều ạ!', '2026-08-10 21:00:00', 1, '2026-08-10 20:00:00');

    -- Product 6: Asics Gel-Kayano 30 (id 6)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (6, 3, NULL, 4, N'Hỗ trợ bàn chân siêu tốt, đi tập cả ngày không mỏi.', NULL, NULL, NULL, 1, '2026-05-12 22:00:00');

    -- Product 7: Skechers Go Walk 6 (id 7)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (7, 2, NULL, 2, N'Màu sắc bên ngoài nhạt hơn ảnh chụp một chút.', NULL, N'Dạ shop cảm ơn góp ý của bạn, do ánh sáng studio chụp nên ảnh có thể chênh 5% ạ.', '2026-08-13 23:30:00', 1, '2026-08-13 23:00:00');

    -- Product 8: Biti''s Hunter X Midnight (id 8)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (8, 3, NULL, 3, N'Hàng Việt Nam chất lượng khá tốt, đế khá bền.', NULL, NULL, NULL, 1, '2026-05-15 00:00:00');

    -- Product 9: Ananas Basas Bumper Gum (id 9)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (9, 2, NULL, 5, N'Đế Bumper viền cao đi rất cá tính!', NULL, NULL, NULL, 1, '2026-05-16 01:00:00');

    -- Product 10: Giày Sneaker Nam HOKA Bondi 7 (id 10)
    INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
    VALUES (10, 3, NULL, 1, N'Shop gửi nhầm size 42 thay vì 41, cần hỗ trợ đổi lại gấp.', NULL, N'Dạ shop rất xin lỗi bạn! Nhân viên shop đã gọi hỗ trợ đổi tận nhà miễn phí cho bạn rồi ạ.', '2026-07-12 21:00:00', 1, '2026-07-12 20:52:00');
END;
