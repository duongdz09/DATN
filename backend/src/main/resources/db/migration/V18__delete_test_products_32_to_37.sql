-- =========================================================================
-- V18__delete_test_products_32_to_37.sql
-- Xóa các sản phẩm test mới (ID 32 đến 37) theo yêu cầu người dùng:
-- - SP-25669458 (ID 32: sản phẩm mới)
-- - SP-6790EDE1 (ID 33: Sản phẩm test mới 01)
-- - SP-0745F160 (ID 34: san giày Bitis Hè 26)
-- - SP-1850D080 (ID 35: San rphamar Nike Hè 26)
-- - SP-A796EEA5 (ID 36: Giày Bitis Hè 26)
-- - SP-2335D80C (ID 37: giày Bitis den trang he 2026)
-- =========================================================================

-- 1. Xóa các bộ thử giày AI liên quan
DELETE FROM bo_thu_giay_ai 
WHERE san_pham_id IN (32, 33, 34, 35, 36, 37) 
   OR ma_bo_thu LIKE 'TRYON_SP_32_%'
   OR ma_bo_thu LIKE 'TRYON_SP_33_%'
   OR ma_bo_thu LIKE 'TRYON_SP_34_%'
   OR ma_bo_thu LIKE 'TRYON_SP_35_%'
   OR ma_bo_thu LIKE 'TRYON_SP_36_%'
   OR ma_bo_thu LIKE 'TRYON_SP_37_%';

-- 2. Xóa đợt giảm giá của các biến thể
DELETE FROM dot_giam_gia_san_pham_chi_tiet 
WHERE id_san_pham_chi_tiet IN (
    SELECT id FROM san_pham_chi_tiet WHERE id_san_pham IN (32, 33, 34, 35, 36, 37)
);

-- 3. Xóa chi tiết hóa đơn và các hóa đơn test
DELETE FROM hoa_don_chi_tiet 
WHERE id_san_pham_chi_tiet IN (
    SELECT id FROM san_pham_chi_tiet WHERE id_san_pham IN (32, 33, 34, 35, 36, 37)
);

DELETE FROM hoa_don 
WHERE id IN (25, 26, 30, 32)
  AND NOT EXISTS (SELECT 1 FROM hoa_don_chi_tiet WHERE id_hoa_don = hoa_don.id);

-- 4. Xóa hình ảnh của các sản phẩm
DELETE FROM hinh_anh_san_pham 
WHERE id_san_pham IN (32, 33, 34, 35, 36, 37);

-- 5. Xóa biến thể chi tiết của các sản phẩm
DELETE FROM san_pham_chi_tiet 
WHERE id_san_pham IN (32, 33, 34, 35, 36, 37);

-- 6. Xóa các sản phẩm
DELETE FROM san_pham 
WHERE id IN (32, 33, 34, 35, 36, 37);
