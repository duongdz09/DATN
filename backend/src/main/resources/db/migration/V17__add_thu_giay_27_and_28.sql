-- =========================================================================
-- V17__add_thu_giay_27_and_28.sql
-- Bổ sung và đồng bộ bộ ảnh thử giày AI mới: thuGiay27 (Trắng) và thuGiay28 (Đen)
-- =========================================================================

-- 1. Cập nhật TRYON_SP_27 (SP 27: Giày Slip-On Biti's Hunter Street Trắng -> thuGiay27)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_27_%' OR ma_bo_thu LIKE 'TRYON_SET_27_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_27_01', 27, '/thuGiayModelGeminiAI/thuGiay27/tong01/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', N'Bộ thử Gemini (SP 27) - Dáng Đứng', 1),
('TRYON_SP_27_02', 27, '/thuGiayModelGeminiAI/thuGiay27/tong02/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', N'Bộ thử Gemini (SP 27) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_27_03', 27, '/thuGiayModelGeminiAI/thuGiay27/tong03/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', N'Bộ thử Gemini (SP 27) - Dáng Tập Gym', 1),
('TRYON_SP_27_04', 27, '/thuGiayModelGeminiAI/thuGiay27/tong04/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', N'Bộ thử Gemini (SP 27) - Dáng Đi Bộ', 1),
('TRYON_SP_27_05', 27, '/thuGiayModelGeminiAI/thuGiay27/tong05/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', N'Bộ thử Gemini (SP 27) - Dáng Thể Thao', 1),
('TRYON_SP_27_06', 27, '/thuGiayModelGeminiAI/thuGiay27/tong06/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', N'Bộ thử Gemini (SP 27) - Dáng Ngồi Ghế', 1);

-- 2. Thêm bộ thử chung TRYON_SET_27
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SET_27_01', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong01/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Đứng', 1),
('TRYON_SET_27_02', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong02/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SET_27_03', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong03/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Tập Gym', 1),
('TRYON_SET_27_04', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong04/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Đi Bộ', 1),
('TRYON_SET_27_05', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong05/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Thể Thao', 1),
('TRYON_SET_27_06', NULL, '/thuGiayModelGeminiAI/thuGiay27/tong06/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', N'Bộ thử Gemini (giay27 Trắng) - Dáng Ngồi Ghế', 1);

-- 3. Cập nhật TRYON_SP_28 và TRYON_SET_28 (giay28 Đen -> thuGiay28)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_28_%' OR ma_bo_thu LIKE 'TRYON_SET_28_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_28_01', 28, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (SP 28) - Dáng Đứng', 1),
('TRYON_SP_28_02', 28, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (SP 28) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_28_03', 28, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (SP 28) - Dáng Tập Gym', 1),
('TRYON_SP_28_04', 28, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (SP 28) - Dáng Đi Bộ', 1),
('TRYON_SP_28_05', 28, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (SP 28) - Dáng Thể Thao', 1),
('TRYON_SP_28_06', 28, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (SP 28) - Dáng Ngồi Ghế', 1);

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SET_28_01', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Đứng', 1),
('TRYON_SET_28_02', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SET_28_03', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Tập Gym', 1),
('TRYON_SET_28_04', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Đi Bộ', 1),
('TRYON_SET_28_05', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Thể Thao', 1),
('TRYON_SET_28_06', NULL, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (giay28 Đen) - Dáng Ngồi Ghế', 1);

-- 4. Thêm bộ thử cho SP 37 (giày Bitis den trang he 2026)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_37_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_37_01', 37, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (SP 37) - Dáng Đứng', 1),
('TRYON_SP_37_02', 37, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (SP 37) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_37_03', 37, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (SP 37) - Dáng Tập Gym', 1),
('TRYON_SP_37_04', 37, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (SP 37) - Dáng Đi Bộ', 1),
('TRYON_SP_37_05', 37, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (SP 37) - Dáng Thể Thao', 1),
('TRYON_SP_37_06', 37, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (SP 37) - Dáng Ngồi Ghế', 1);

-- 5. Thêm bộ thử cho SP 36 (Giày Bitis Hè 26)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_36_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_36_01', 36, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (SP 36) - Dáng Đứng', 1),
('TRYON_SP_36_02', 36, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (SP 36) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_36_03', 36, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (SP 36) - Dáng Tập Gym', 1),
('TRYON_SP_36_04', 36, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (SP 36) - Dáng Đi Bộ', 1),
('TRYON_SP_36_05', 36, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (SP 36) - Dáng Thể Thao', 1),
('TRYON_SP_36_06', 36, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (SP 36) - Dáng Ngồi Ghế', 1);

-- 6. Thêm bộ thử cho SP 34 (san giày Bitis Hè 26)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_34_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_34_01', 34, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (SP 34) - Dáng Đứng', 1),
('TRYON_SP_34_02', 34, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (SP 34) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_34_03', 34, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (SP 34) - Dáng Tập Gym', 1),
('TRYON_SP_34_04', 34, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (SP 34) - Dáng Đi Bộ', 1),
('TRYON_SP_34_05', 34, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (SP 34) - Dáng Thể Thao', 1),
('TRYON_SP_34_06', 34, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (SP 34) - Dáng Ngồi Ghế', 1);

-- 7. Cập nhật SP 4 (Giày Đi Học Biti's Hunter Street) và SP 23 (Giày Slip-On Thể Thao Biti's Hunter)
DELETE FROM bo_thu_giay_ai WHERE ma_bo_thu LIKE 'TRYON_SP_4_%' OR ma_bo_thu LIKE 'TRYON_SP_23_%';

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_4_01', 4, '/thuGiayModelGeminiAI/thuGiay27/tong01/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', N'Bộ thử Gemini (SP 4) - Dáng Đứng', 1),
('TRYON_SP_4_02', 4, '/thuGiayModelGeminiAI/thuGiay27/tong02/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', N'Bộ thử Gemini (SP 4) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_4_03', 4, '/thuGiayModelGeminiAI/thuGiay27/tong03/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', N'Bộ thử Gemini (SP 4) - Dáng Tập Gym', 1),
('TRYON_SP_4_04', 4, '/thuGiayModelGeminiAI/thuGiay27/tong04/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', N'Bộ thử Gemini (SP 4) - Dáng Đi Bộ', 1),
('TRYON_SP_4_05', 4, '/thuGiayModelGeminiAI/thuGiay27/tong05/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', N'Bộ thử Gemini (SP 4) - Dáng Thể Thao', 1),
('TRYON_SP_4_06', 4, '/thuGiayModelGeminiAI/thuGiay27/tong06/giay27.webp', '/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', N'Bộ thử Gemini (SP 4) - Dáng Ngồi Ghế', 1);

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES 
('TRYON_SP_23_01', 23, '/thuGiayModelGeminiAI/thuGiay28/tong01/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', N'Bộ thử Gemini (SP 23) - Dáng Đứng', 1),
('TRYON_SP_23_02', 23, '/thuGiayModelGeminiAI/thuGiay28/tong02/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', N'Bộ thử Gemini (SP 23) - Dáng Ngồi Cạnh Ô Tô', 1),
('TRYON_SP_23_03', 23, '/thuGiayModelGeminiAI/thuGiay28/tong03/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', N'Bộ thử Gemini (SP 23) - Dáng Tập Gym', 1),
('TRYON_SP_23_04', 23, '/thuGiayModelGeminiAI/thuGiay28/tong04/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', N'Bộ thử Gemini (SP 23) - Dáng Đi Bộ', 1),
('TRYON_SP_23_05', 23, '/thuGiayModelGeminiAI/thuGiay28/tong05/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', N'Bộ thử Gemini (SP 23) - Dáng Thể Thao', 1),
('TRYON_SP_23_06', 23, '/thuGiayModelGeminiAI/thuGiay28/tong06/giay28.webp', '/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', N'Bộ thử Gemini (SP 23) - Dáng Ngồi Ghế', 1);
