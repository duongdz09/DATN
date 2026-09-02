-- ==========================================
-- V7__populate_all_156_ai_tryon_sets.sql
-- Populate all 156 (26 products x 6 pose models) try-on sets into bo_thu_giay_ai
-- ==========================================

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_01', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', N'Bộ thử Gemini 01 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_02', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', N'Bộ thử Gemini 01 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_03', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', N'Bộ thử Gemini 01 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_04', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', N'Bộ thử Gemini 01 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_05', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', N'Bộ thử Gemini 01 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01_06', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', N'Bộ thử Gemini 01 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_01', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong01/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/ketQua01.png', N'Bộ thử Gemini 02 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_02', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong02/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/anhKetQua02.png', N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_03', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong03/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/ketQua03.png', N'Bộ thử Gemini 02 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_04', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong04/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/ketQua04.png', N'Bộ thử Gemini 02 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_05', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong05/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/ketQua05.png', N'Bộ thử Gemini 02 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02_06', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong06/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/ketQua06.png', N'Bộ thử Gemini 02 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_01', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong01/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay03/tong01/ketQua01.png', N'Bộ thử Gemini 03 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_02', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong02/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay03/tong02/ketQua02.png', N'Bộ thử Gemini 03 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_03', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong03/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong03/ketQua03.png', N'Bộ thử Gemini 03 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_04', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong04/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay03/tong04/ketQua04.png', N'Bộ thử Gemini 03 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_05', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong05/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay03/tong05/ketQua05.png', N'Bộ thử Gemini 03 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03_06', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong06/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay03/tong06/ketQua06.png', N'Bộ thử Gemini 03 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_01', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong01/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', N'Bộ thử Gemini 04 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_02', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong02/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', N'Bộ thử Gemini 04 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_03', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong03/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', N'Bộ thử Gemini 04 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_04', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong04/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', N'Bộ thử Gemini 04 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_05', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong05/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', N'Bộ thử Gemini 04 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04_06', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong06/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', N'Bộ thử Gemini 04 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_01', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong01/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay05/tong01/ketQua01.png', N'Bộ thử Gemini 05 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_02', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong02/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay05/tong02/ketQua02.png', N'Bộ thử Gemini 05 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_03', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong03/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay05/tong03/ketQua03.png', N'Bộ thử Gemini 05 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_04', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong04/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay05/tong04/ketQua04.png', N'Bộ thử Gemini 05 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_05', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong05/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong05/ketQua05.png', N'Bộ thử Gemini 05 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05_06', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong06/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay05/tong06/ketQua06.png', N'Bộ thử Gemini 05 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_01', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong01/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay06/tong01/ketQua01.png', N'Bộ thử Gemini 06 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_02', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong02/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay06/tong02/ketQua02.png', N'Bộ thử Gemini 06 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_03', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong03/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay06/tong03/ketQua03.png', N'Bộ thử Gemini 06 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_04', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong04/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay06/tong04/tong04.png', N'Bộ thử Gemini 06 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_05', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong05/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay06/tong05/ketQua05.png', N'Bộ thử Gemini 06 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06_06', NULL, '/thuGiayModelGeminiAI/thuGiay06/tong06/giay06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay06/tong06/ketQua06.png', N'Bộ thử Gemini 06 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_01', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong01/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', N'Bộ thử Gemini 07 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_02', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong02/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', N'Bộ thử Gemini 07 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_03', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong03/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', N'Bộ thử Gemini 07 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_04', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong04/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', N'Bộ thử Gemini 07 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_05', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong05/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', N'Bộ thử Gemini 07 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_07_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_07_06', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong06/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', N'Bộ thử Gemini 07 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_01', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong01/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua01.png', N'Bộ thử Gemini 08 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_02', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong02/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/ketQua02.png', N'Bộ thử Gemini 08 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_03', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong03/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/ketQua03.png', N'Bộ thử Gemini 08 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_04', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong04/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/ketQua04.png', N'Bộ thử Gemini 08 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_05', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong05/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/ketQua05.png', N'Bộ thử Gemini 08 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_08_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_08_06', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong06/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/ketQua06.png', N'Bộ thử Gemini 08 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_01', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong01/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay09/tong01/ketQua01.png', N'Bộ thử Gemini 09 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_02', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong02/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay09/tong02/ketQua02.png', N'Bộ thử Gemini 09 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_03', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong03/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay09/tong03/ketQua03.png', N'Bộ thử Gemini 09 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_04', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong04/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay09/tong04/ketQua04.png', N'Bộ thử Gemini 09 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_05', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong05/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay09/tong05/ketQua05.png', N'Bộ thử Gemini 09 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_09_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_09_06', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong06/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay09/tong06/ketQua06.png', N'Bộ thử Gemini 09 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_01', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong01/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua01.png', N'Bộ thử Gemini 10 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_02', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong02/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/ketQua02.png', N'Bộ thử Gemini 10 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_03', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong03/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/ketQua03.png', N'Bộ thử Gemini 10 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_04', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong04/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/ketQua04.png', N'Bộ thử Gemini 10 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_05', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong05/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/ketQua05.png', N'Bộ thử Gemini 10 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_10_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_10_06', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong06/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/ketQua06.png', N'Bộ thử Gemini 10 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_01', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong01/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay11/tong01/ketQua01.png', N'Bộ thử Gemini 11 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_02', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong02/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay11/tong02/ketQua02.png', N'Bộ thử Gemini 11 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_03', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong03/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay11/tong03/ketQua03.png', N'Bộ thử Gemini 11 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_04', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong04/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay11/tong04/ketQua04.png', N'Bộ thử Gemini 11 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_05', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong05/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay11/tong05/ketQua05.png', N'Bộ thử Gemini 11 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_11_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_11_06', NULL, '/thuGiayModelGeminiAI/thuGiay11/tong06/giay11.webp', '/thuGiayModelGeminiAI/thuGiay11/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay11/tong06/ketQua06.png', N'Bộ thử Gemini 11 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_01', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong01/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', N'Bộ thử Gemini 12 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_02', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong02/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', N'Bộ thử Gemini 12 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_03', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong03/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', N'Bộ thử Gemini 12 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_04', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong04/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', N'Bộ thử Gemini 12 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_05', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong05/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', N'Bộ thử Gemini 12 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_12_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_12_06', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong06/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', N'Bộ thử Gemini 12 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_01', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong01/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay13/tong01/ketQua01.png', N'Bộ thử Gemini 13 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_02', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong02/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay13/tong02/ketQua02.png', N'Bộ thử Gemini 13 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_03', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong03/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay13/tong03/ketQua03.png', N'Bộ thử Gemini 13 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_04', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong04/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay13/tong04/ketQua04.png', N'Bộ thử Gemini 13 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_05', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong05/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay13/tong05/ketQua05.png', N'Bộ thử Gemini 13 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_13_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_13_06', NULL, '/thuGiayModelGeminiAI/thuGiay13/tong06/giay13.webp', '/thuGiayModelGeminiAI/thuGiay13/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay13/tong06/ketQua06.png', N'Bộ thử Gemini 13 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_01', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong01/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua01.png', N'Bộ thử Gemini 14 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_02', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong02/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay14/tong02/ketQua02.png', N'Bộ thử Gemini 14 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_03', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong03/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay14/tong03/ketQua03.png', N'Bộ thử Gemini 14 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_04', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong04/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay14/tong04/ketQua04.png', N'Bộ thử Gemini 14 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_05', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong05/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay14/tong05/ketQua05.png', N'Bộ thử Gemini 14 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_14_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_14_06', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong06/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay14/tong06/ketQua06.png', N'Bộ thử Gemini 14 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_01', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong01/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay15/tong01/ketQua01.png', N'Bộ thử Gemini 15 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_02', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong02/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay15/tong02/ketQua02.png', N'Bộ thử Gemini 15 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_03', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong03/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay15/tong03/ketQua03.png', N'Bộ thử Gemini 15 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_04', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong04/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay15/tong04/ketQua04.png', N'Bộ thử Gemini 15 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_05', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong05/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay15/tong05/ketQua05.png', N'Bộ thử Gemini 15 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_15_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_15_06', NULL, '/thuGiayModelGeminiAI/thuGiay15/tong06/giay15.avif', '/thuGiayModelGeminiAI/thuGiay15/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay15/tong06/ketQua06.png', N'Bộ thử Gemini 15 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_01', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong01/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua01.png', N'Bộ thử Gemini 16 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_02', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong02/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/ketQua02.png', N'Bộ thử Gemini 16 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_03', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong03/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/ketQua03.png', N'Bộ thử Gemini 16 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_04', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong04/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/ketQua04.png', N'Bộ thử Gemini 16 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_05', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong05/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/ketQua05.png', N'Bộ thử Gemini 16 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_16_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_16_06', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong06/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/ketQua06.png', N'Bộ thử Gemini 16 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_01', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong01/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay17/tong01/ketQua01.png', N'Bộ thử Gemini 17 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_02', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong02/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay17/tong02/ketQua02.png', N'Bộ thử Gemini 17 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_03', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong03/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay17/tong03/ketQua03.png', N'Bộ thử Gemini 17 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_04', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong04/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay17/tong04/ketQua04.png', N'Bộ thử Gemini 17 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_05', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong05/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay17/tong05/ketQua05.png', N'Bộ thử Gemini 17 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_17_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_17_06', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong06/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay17/tong06/ketQua06.png', N'Bộ thử Gemini 17 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_01', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong01/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay18/tong01/ketQua01.png', N'Bộ thử Gemini 18 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_02', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong02/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay18/tong02/ketQua02.png', N'Bộ thử Gemini 18 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_03', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong03/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay18/tong03/ketQua03.png', N'Bộ thử Gemini 18 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_04', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong04/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay18/tong04/ketQua04.png', N'Bộ thử Gemini 18 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_05', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong05/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay18/tong05/ketQua05.png', N'Bộ thử Gemini 18 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_18_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_18_06', NULL, '/thuGiayModelGeminiAI/thuGiay18/tong06/giay18.avif', '/thuGiayModelGeminiAI/thuGiay18/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay18/tong06/ketQua06.png', N'Bộ thử Gemini 18 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_01', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong01/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay19/tong01/ketQua01.png', N'Bộ thử Gemini 19 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_02', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong02/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay19/tong02/ketQua02.png', N'Bộ thử Gemini 19 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_03', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong03/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay19/tong03/ketQua03.png', N'Bộ thử Gemini 19 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_04', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong04/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay19/tong04/ketQua04.png', N'Bộ thử Gemini 19 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_05', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong05/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay19/tong05/ketQua05.png', N'Bộ thử Gemini 19 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_19_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_19_06', NULL, '/thuGiayModelGeminiAI/thuGiay19/tong06/giay19.webp', '/thuGiayModelGeminiAI/thuGiay19/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay19/tong06/ketQua06.png', N'Bộ thử Gemini 19 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_01', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong01/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay20/tong01/ketQua01.png', N'Bộ thử Gemini 20 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_02', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong02/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay20/tong02/ketQua02.png', N'Bộ thử Gemini 20 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_03', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong03/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay20/tong03/ketQua03.png', N'Bộ thử Gemini 20 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_04', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong04/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay20/tong04/ketQua04.png', N'Bộ thử Gemini 20 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_05', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong05/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay20/tong05/ketQua05.png', N'Bộ thử Gemini 20 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_20_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_20_06', NULL, '/thuGiayModelGeminiAI/thuGiay20/tong06/giay20.webp', '/thuGiayModelGeminiAI/thuGiay20/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay20/tong06/ketQua06.png', N'Bộ thử Gemini 20 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_01', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong01/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay21/tong01/ketQua01.png', N'Bộ thử Gemini 21 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_02', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong02/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay21/tong02/ketQua02.png', N'Bộ thử Gemini 21 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_03', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong03/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay21/tong03/ketQua03.png', N'Bộ thử Gemini 21 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_04', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong04/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay21/tong04/ketQua04.png', N'Bộ thử Gemini 21 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_05', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong05/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay21/tong05/ketQua05.png', N'Bộ thử Gemini 21 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_21_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_21_06', NULL, '/thuGiayModelGeminiAI/thuGiay21/tong06/giay21.webp', '/thuGiayModelGeminiAI/thuGiay21/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay21/tong06/ketQua06.png', N'Bộ thử Gemini 21 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_01', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong01/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua01.png', N'Bộ thử Gemini 22 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_02', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong02/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay22/tong02/ketQua02.png', N'Bộ thử Gemini 22 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_03', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong03/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay22/tong03/ketQua03.png', N'Bộ thử Gemini 22 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_04', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong04/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay22/tong04/ketQua04.png', N'Bộ thử Gemini 22 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_05', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong05/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay22/tong05/ketQua05.png', N'Bộ thử Gemini 22 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_22_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_22_06', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong06/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay22/tong06/ketQua06.png', N'Bộ thử Gemini 22 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_01', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong01/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay23/tong01/ketQua01.png', N'Bộ thử Gemini 23 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_02', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong02/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay23/tong02/ketQua02.png', N'Bộ thử Gemini 23 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_03', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong03/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay23/tong03/ketQua03.png', N'Bộ thử Gemini 23 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_04', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong04/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay23/tong04/ketQua04.png', N'Bộ thử Gemini 23 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_05', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong05/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay23/tong05/ketQua05.png', N'Bộ thử Gemini 23 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_23_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_23_06', NULL, '/thuGiayModelGeminiAI/thuGiay23/tong06/giay23.jpg', '/thuGiayModelGeminiAI/thuGiay23/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay23/tong06/ketQua06.png', N'Bộ thử Gemini 23 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_01', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong01/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay24/tong01/ketQua01.png', N'Bộ thử Gemini 24 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_02', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong02/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay24/tong02/ketQua02.png', N'Bộ thử Gemini 24 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_03', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong03/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay24/tong03/ketQua03.png', N'Bộ thử Gemini 24 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_04', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong04/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay24/tong04/ketQua04.png', N'Bộ thử Gemini 24 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_05', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong05/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay24/tong05/ketQua05.png', N'Bộ thử Gemini 24 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_24_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_24_06', NULL, '/thuGiayModelGeminiAI/thuGiay24/tong06/giay24.webp', '/thuGiayModelGeminiAI/thuGiay24/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay24/tong06/ketQua06.png', N'Bộ thử Gemini 24 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_01', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong01/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay25/tong01/ketQua01.png', N'Bộ thử Gemini 25 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_02', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong02/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay25/tong02/ketQua02.png', N'Bộ thử Gemini 25 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_03', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong03/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay25/tong03/ketQua03.png', N'Bộ thử Gemini 25 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_04', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong04/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay25/tong04/ketQua04.png', N'Bộ thử Gemini 25 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_05', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong05/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay25/tong05/ketQua05.png', N'Bộ thử Gemini 25 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_25_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_25_06', NULL, '/thuGiayModelGeminiAI/thuGiay25/tong06/giay25.webp', '/thuGiayModelGeminiAI/thuGiay25/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay25/tong06/ketQua06.png', N'Bộ thử Gemini 25 - Dáng Ngồi Ghế', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_01', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong01/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', N'Bộ thử Gemini 26 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_02', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong02/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', N'Bộ thử Gemini 26 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_03', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong03/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', N'Bộ thử Gemini 26 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_04', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong04/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', N'Bộ thử Gemini 26 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_05', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong05/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', N'Bộ thử Gemini 26 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_26_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_26_06', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong06/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', N'Bộ thử Gemini 26 - Dáng Ngồi Ghế', 1);
END;
