-- =========================================================================
-- V19__delete_product_31.sql
-- Xóa sản phẩm SP-421314E1 (ID 31: Giày Thể Thao Biti’s Hunter Core LiteFoam 3.0)
-- theo yêu cầu người dùng
-- =========================================================================

-- 1. Xóa các bộ thử giày AI liên quan
DELETE FROM bo_thu_giay_ai 
WHERE san_pham_id = 31 
   OR ma_bo_thu LIKE 'TRYON_SP_31_%';

-- 2. Xóa đợt giảm giá của các biến thể
DELETE FROM dot_giam_gia_san_pham_chi_tiet 
WHERE id_san_pham_chi_tiet IN (
    SELECT id FROM san_pham_chi_tiet WHERE id_san_pham = 31
);

-- 3. Xóa chi tiết hóa đơn và các hóa đơn test
DELETE FROM hoa_don_chi_tiet 
WHERE id_san_pham_chi_tiet IN (
    SELECT id FROM san_pham_chi_tiet WHERE id_san_pham = 31
);

DELETE FROM hoa_don 
WHERE id IN (23, 27, 28)
  AND NOT EXISTS (SELECT 1 FROM hoa_don_chi_tiet WHERE id_hoa_don = hoa_don.id);

-- 4. Xóa hình ảnh của sản phẩm
DELETE FROM hinh_anh_san_pham 
WHERE id_san_pham = 31;

-- 5. Xóa biến thể chi tiết của sản phẩm
DELETE FROM san_pham_chi_tiet 
WHERE id_san_pham = 31;

-- 6. Xóa sản phẩm
DELETE FROM san_pham 
WHERE id = 31;
