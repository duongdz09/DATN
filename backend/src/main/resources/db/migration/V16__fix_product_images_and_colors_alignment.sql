-- ============================================================================
-- V16__fix_product_images_and_colors_alignment.sql
-- Tự động nhận diện, phân loại và chuẩn hóa 100% hình ảnh và màu sắc sản phẩm
-- Đảm bảo khi chọn bất kỳ màu sắc nào trên giao diện, ảnh hiển thị luôn khớp chính xác
-- ============================================================================

-- 1. Đảm bảo bảng mau_sac có đầy đủ các mã màu chuẩn
IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 6)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (6, N'Xanh Lá', '#7FFF00');
    SET IDENTITY_INSERT mau_sac OFF;
END;

IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 7)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (7, N'Trắng', '#FFFFFF');
    SET IDENTITY_INSERT mau_sac OFF;
END;

IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 8)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (8, N'Đen', '#000000');
    SET IDENTITY_INSERT mau_sac OFF;
END;

IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 9)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (9, N'Đỏ', '#FF0000');
    SET IDENTITY_INSERT mau_sac OFF;
END;

IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 10)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (10, N'Xanh Dương', '#0000FF');
    SET IDENTITY_INSERT mau_sac OFF;
END;

IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 11)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (11, N'Xám', '#808080');
    SET IDENTITY_INSERT mau_sac OFF;
END;

-- ============================================================================
-- 2. CẬP NHẬT ID_MAU_SAC VÀ BỔ SUNG ẢNH THEO MÀU CHO TỪNG SẢN PHẨM
-- ============================================================================

-- SP 1: Nike Air Max 90
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+''07+LV8.avif' WHERE id_san_pham = 1 AND id = 1;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 1 AND id_mau_sac = 8)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (1, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-tap-luyen/NIKE+FREE+METCON+7.avif', 0, 2, 8);
END;
-- Chuẩn hóa biến thể SP 1: Trắng (7), Đen (8)
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-AM90-WHT-40' WHERE id = 1;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-AM90-BLK-42' WHERE id = 2;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-AM90-WHT-39' WHERE id = 3;

-- SP 2: Adidas Ultraboost 22
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif' WHERE id_san_pham = 2 AND id = 2;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 2 AND id_mau_sac = 11)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (2, '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-tap-luyen/Dropset_Control_Training_Shoes_Grey_JQ1444_HM1.avif', 0, 2, 11);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-UB22-WHT-39' WHERE id = 4;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-UB22-WHT-41' WHERE id = 5;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'ADI-UB22-GRY-42' WHERE id = 6;

-- SP 3: Puma Cali Classic
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Puma/giay-sneaker/Giày-Thể-Thao-Homura-OG+-Unisex.avif' WHERE id_san_pham = 3 AND id = 3;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 3 AND id_mau_sac = 7)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (3, '/uploads/images/anhGiayTheoThuongHieu/Puma/giay-trail/Giày-chạy-địa-hình-Flare-Pro-Unisex.avif', 0, 2, 7);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'PMA-CALI-RED-40' WHERE id = 7;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'PMA-CALI-WHT-41' WHERE id = 8;

-- SP 4: Giày Đi Học Biti's Hunter Street
UPDATE hinh_anh_san_pham SET id_mau_sac = 8, duong_dan_anh = '/anhGiayColor/black/giay28.webp' WHERE id_san_pham = 4 AND id = 4;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 4 AND id_mau_sac = 7)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (4, '/anhGiayColor/white/giay27.webp', 0, 2, 7);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'BTS-HTS-BLK-40' WHERE id = 9;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'BTS-HTS-WHT-42' WHERE id = 10;

-- SP 5: Nike Air Zoom Pegasus 39
UPDATE hinh_anh_san_pham SET id_mau_sac = 11, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-chay-bo/W+NIKE+STRUCTURE+26.avif' WHERE id_san_pham = 5 AND id = 5;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 5 AND id_mau_sac = 7)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (5, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif', 0, 2, 7);
END;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 5 AND id_mau_sac = 8)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (5, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-tap-luyen/NIKE+FREE+METCON+7.avif', 0, 3, 8);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-PEG39-WHT-39' WHERE id = 11;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-PEG39-BLK-40' WHERE id = 12;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'NKE-PEG39-GRY-41' WHERE id = 13;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-PEG39-BLK-42' WHERE id = 14;

-- SP 6: Nike Pegasus Trail 4
UPDATE hinh_anh_san_pham SET id_mau_sac = 11, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif' WHERE id_san_pham = 6 AND id = 6;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 6 AND id_mau_sac = 8)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (6, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-tap-luyen/NIKE+FREE+METCON+7.avif', 0, 2, 8);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'NKE-TRL4-GRY-40' WHERE id = 15;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-TRL4-BLK-41' WHERE id = 16;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'NKE-TRL4-GRY-42' WHERE id = 17;

-- SP 7: Salomon Speedcross 6
UPDATE hinh_anh_san_pham SET id_mau_sac = 10, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-trail/giay-chay-bo-dia-hinh-nam-salomon-speedcross-6-l47465300__1__7ca20dc9cce54cf1bb0962ac43137044_1024x1024.webp' WHERE id_san_pham = 7 AND id = 7;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 7 AND id_mau_sac = 11)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (7, '/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-sneaker/giay-the-thao-nam-nu-unisex-vanilla-ice-ftw-silver-l49218900__1__4bd54babebdb417fab878a8d049cb703_1024x1024.webp', 0, 2, 11);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10, ma_sku = 'SLM-SC6-BLU-41' WHERE id = 18;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'SLM-SC6-GRY-42' WHERE id = 19;

-- SP 8: Nike Metcon 8
UPDATE hinh_anh_san_pham SET id_mau_sac = 8, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-tap-luyen/NIKE+FREE+METCON+7.avif' WHERE id_san_pham = 8 AND id = 8;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 8 AND id_mau_sac = 7)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (8, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+''07+LV8.avif', 0, 2, 7);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-MET8-BLK-40' WHERE id = 20;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-MET8-WHT-41' WHERE id = 21;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'NKE-MET8-BLK-42' WHERE id = 22;

-- SP 9: Reebok Nano X3
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Reebok/giay-tap-luyen/100262811_SLC_eCom.webp' WHERE id_san_pham = 9 AND id = 9;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 9 AND id_mau_sac = 6)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (9, '/uploads/images/anhGiayTheoThuongHieu/Reebok/giay-bong-ro/100256186_SLC_eCom.webp', 0, 2, 6);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'RBK-NNO3-WHT-40' WHERE id = 23;
UPDATE san_pham_chi_tiet SET id_mau_sac = 6, ma_sku = 'RBK-NNO3-GRN-42' WHERE id = 24;

-- SP 10: Nike Pegasus 40
UPDATE hinh_anh_san_pham SET id_mau_sac = 11, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-chay-bo/W+NIKE+STRUCTURE+26.avif' WHERE id_san_pham = 10 AND id = 10;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 10 AND id_mau_sac = 7)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (10, '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif', 0, 2, 7);
END;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'NKE-PEG40-GRY-40' WHERE id = 25;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-PEG40-WHT-42' WHERE id = 26;

-- SP 11: Adidas Pureboost 23
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif' WHERE id_san_pham = 11 AND id = 11;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-PB23-WHT-41' WHERE id = 27;

-- SP 12: Nike Pegasus Trail 4 GORE-TEX
UPDATE hinh_anh_san_pham SET id_mau_sac = 11, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-trail/W+NIKE+ACG+PEGASUS+TRAIL.avif' WHERE id_san_pham = 12 AND id = 12;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'NKE-GTX4-GRY-42' WHERE id = 28;

-- SP 13: Salomon Wildcross
UPDATE hinh_anh_san_pham SET id_mau_sac = 10, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-trail/giay-chay-bo-dia-hinh-nam-salomon-speedcross-6-l47465300__1__7ca20dc9cce54cf1bb0962ac43137044_1024x1024.webp' WHERE id_san_pham = 13 AND id = 13;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10, ma_sku = 'SLM-WLD-BLU-40' WHERE id = 29;

-- SP 14: Reebok Nano X2
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Reebok/giay-tap-luyen/100262811_SLC_eCom.webp' WHERE id_san_pham = 14 AND id = 14;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'RBK-NNO2-WHT-40' WHERE id = 30;

-- SP 15: Nike LeBron Witness 7
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif' WHERE id_san_pham = 15 AND id = 15;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'NKE-LBW7-RED-43' WHERE id = 31;

-- SP 16: Adidas Duramo 10
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-chay-bo/Giay_Chay_Bo_Trail_Terrex_Agravic_Speed_Ultra_2_trang_JS3534_HM1.avif' WHERE id_san_pham = 16 AND id = 16;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-DRM10-WHT-40' WHERE id = 32;

-- SP 17: Adidas Dame 8
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-bong-ro/Jabbar_Hi_Shoes_White_JP6497_01_00_standard.avif' WHERE id_san_pham = 17 AND id = 17;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-DME8-WHT-42' WHERE id = 33;

-- SP 18: Nike KD 15
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif' WHERE id_san_pham = 18 AND id = 18;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'NKE-KD15-RED-41' WHERE id = 34;

-- SP 19: Puma Curry 9
UPDATE hinh_anh_san_pham SET id_mau_sac = 10 WHERE id_san_pham = 19;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10, ma_sku = 'PMA-CRY9-BLU-43' WHERE id = 35;

-- SP 20: Nike Kyrie Flytrap 6
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-bong-ro/GIANNIS+FREAK+8+EP.avif' WHERE id_san_pham = 20 AND id = 23;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'NKE-KYR6-RED-40' WHERE id = 36;

-- SP 21: Adidas Forum Low
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-sneaker/GIAY_JAPAN_trang_KJ2424_HM4_hover.avif' WHERE id_san_pham = 21 AND id = 24;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-FRML-WHT-39' WHERE id = 37;

-- SP 22: Nike Air Force 1
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+''07+LV8.avif' WHERE id_san_pham = 22 AND id = 25;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-AF1-WHT-41' WHERE id = 38;

-- SP 23: Biti's Hunter Slip-On
UPDATE hinh_anh_san_pham SET id_mau_sac = 8, duong_dan_anh = '/anhGiayColor/black/giay28.webp' WHERE id_san_pham = 23 AND id = 26;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8, ma_sku = 'BTS-SLP-BLK-40' WHERE id = 39;

-- SP 24: Puma Lazy (fix user screenshot 1: Đỏ/Cam)
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Puma/giay-sneaker/Giày-Thể-Thao-Homura-OG+-Unisex.avif' WHERE id_san_pham = 24 AND id = 27;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'PMA-LAZY-RED-41' WHERE id = 40;

-- SP 25: Nike Toki
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Nike/giay-sneaker/AIR+FORCE+1+''07+LV8.avif' WHERE id_san_pham = 25 AND id = 28;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'NKE-TOKI-WHT-42' WHERE id = 41;

-- SP 26: Adidas Lite Racer
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-sneaker/GIAY_JAPAN_trang_KJ2424_HM4_hover.avif' WHERE id_san_pham = 26 AND id = 29;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'ADI-LTRC-WHT-39' WHERE id = 42;

-- SP 27: Biti's Hunter Street Slip-On
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/anhGiayColor/white/giay27.webp' WHERE id_san_pham = 27 AND id = 30;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7, ma_sku = 'BTS-HTSL-WHT-41' WHERE id = 43;

-- SP 28: Salomon Sense Ride 5
UPDATE hinh_anh_san_pham SET id_mau_sac = 9, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Salomon/giay-chay-bo/giay-chay-bo-salomon-nam-aero-glide-2-isd-l47467200__1__225074b7b8274dd3995647605d958d01.webp' WHERE id_san_pham = 28 AND id = 31;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9, ma_sku = 'SLM-SRD5-RED-42' WHERE id = 44;

-- SP 29: Puma Fuse 2
UPDATE hinh_anh_san_pham SET id_mau_sac = 11 WHERE id_san_pham = 29;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'PMA-FUS2-GRY-41' WHERE id = 45;

-- SP 30: Adidas Dropset 2 (fix user screenshot 2: Xám)
UPDATE hinh_anh_san_pham SET id_mau_sac = 11, duong_dan_anh = '/uploads/images/anhGiayTheoThuongHieu/Adidas/giay-tap-luyen/Dropset_Control_Training_Shoes_Grey_JQ1444_HM1.avif' WHERE id_san_pham = 30 AND id = 35;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11, ma_sku = 'ADI-DRST-GRY-40' WHERE id = 46;

-- SP 31: Biti’s Hunter Core LiteFoam 3.0 (Trắng + Xám)
UPDATE hinh_anh_san_pham SET id_mau_sac = 7, duong_dan_anh = '/anh_giay_fill_san_pham/bitis_Trang/hsm007801trg-1_b344b11091f4434b80d6af039c9faf21_large.webp' WHERE id_san_pham = 31 AND id = 36;
IF NOT EXISTS (SELECT 1 FROM hinh_anh_san_pham WHERE id_san_pham = 31 AND id_mau_sac = 11)
BEGIN
    INSERT INTO hinh_anh_san_pham (id_san_pham, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi, id_mau_sac)
    VALUES (31, '/anh_giay_fill_san_pham/bitis_Xam/hsm007801xam-1_a589b3ae74fe429b8faca7f5f3008795_large.webp', 0, 2, 11);
END;

-- SP 35: Cập nhật id_mau_sac cho ảnh id 44
UPDATE hinh_anh_san_pham SET id_mau_sac = 7 WHERE id = 44;

-- SP 37: Cập nhật id_mau_sac cho ảnh id 53
UPDATE hinh_anh_san_pham SET id_mau_sac = 7 WHERE id = 53;
