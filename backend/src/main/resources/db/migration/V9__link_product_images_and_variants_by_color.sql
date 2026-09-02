-- ==========================================
-- V9__link_product_images_and_variants_by_color.sql
-- Fix product 29 and image-to-color variant mappings
-- ==========================================

-- 1. Insert Color Xanh Lá if not exists
IF NOT EXISTS (SELECT 1 FROM mau_sac WHERE ten_mau = N'Xanh Lá') AND NOT EXISTS (SELECT 1 FROM mau_sac WHERE id = 6)
BEGIN
    SET IDENTITY_INSERT mau_sac ON;
    INSERT INTO mau_sac (id, ten_mau, ma_hex) VALUES (6, N'Xanh Lá', '#7FFF00');
    SET IDENTITY_INSERT mau_sac OFF;
END;

-- 2. Link Product 29 images to their exact color variants
UPDATE hinh_anh_san_pham SET id_mau_sac = 1 WHERE id = 32; -- Trắng (PWR-NITRO White)
UPDATE hinh_anh_san_pham SET id_mau_sac = 6 WHERE id = 33; -- Xanh Lá (PWR-NITRO Green)
UPDATE hinh_anh_san_pham SET id_mau_sac = 2 WHERE id = 34; -- Đen (PWR-NITRO Black)

-- 3. Add color variants for Product 29 in san_pham_chi_tiet
IF EXISTS (SELECT 1 FROM san_pham WHERE id = 29) AND EXISTS (SELECT 1 FROM kich_co WHERE id = 4)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM san_pham_chi_tiet WHERE id_san_pham = 29 AND id_mau_sac = 1)
    BEGIN
        INSERT INTO san_pham_chi_tiet (id_san_pham, id_mau_sac, id_kich_co, gia_ban, gia_niem_yet, gia_nhap, so_luong_ton, muc_ton_kho_toi_thieu, ma_sku, phien_ban, so_luong_tam_giu)
        VALUES (29, 1, 4, 2100000, 2600000, 1500000, 10, 2, 'PMA-FUS2-TRG-41', 0, 0);
    END;

    IF NOT EXISTS (SELECT 1 FROM san_pham_chi_tiet WHERE id_san_pham = 29 AND id_mau_sac = 6)
    BEGIN
        INSERT INTO san_pham_chi_tiet (id_san_pham, id_mau_sac, id_kich_co, gia_ban, gia_niem_yet, gia_nhap, so_luong_ton, muc_ton_kho_toi_thieu, ma_sku, phien_ban, so_luong_tam_giu)
        VALUES (29, 6, 4, 2100000, 2600000, 1500000, 10, 2, 'PMA-FUS2-GRN-41', 0, 0);
    END;
END;

-- 4. Map images for other multi-image products (SP 19, SP 31, etc.)
UPDATE hinh_anh_san_pham SET id_mau_sac = 1 WHERE id_san_pham = 19 AND id = 19;
UPDATE hinh_anh_san_pham SET id_mau_sac = 2 WHERE id_san_pham = 19 AND id = 20;
UPDATE hinh_anh_san_pham SET id_mau_sac = 4 WHERE id_san_pham = 19 AND id = 21;
UPDATE hinh_anh_san_pham SET id_mau_sac = 5 WHERE id_san_pham = 19 AND id = 22;