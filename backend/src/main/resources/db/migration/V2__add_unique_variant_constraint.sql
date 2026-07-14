-- ============================================================================
-- V2__add_unique_variant_constraint.sql
-- Thêm ràng buộc duy nhất (Unique Constraint) cho tổ hợp sản phẩm + kích cỡ + màu sắc
-- ============================================================================

ALTER TABLE san_pham_chi_tiet 
ADD CONSTRAINT UQ_san_pham_bien_the UNIQUE (id_san_pham, id_kich_co, id_mau_sac);
