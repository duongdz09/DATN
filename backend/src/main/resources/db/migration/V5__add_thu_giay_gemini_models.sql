-- ==========================================
-- V5__add_thu_giay_gemini_models.sql
-- Add result image columns to ai_model_poses and seed Gemini AI try-on sets
-- ==========================================

IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'ai_model_poses' AND COLUMN_NAME = 'duong_dan_anh_ket_qua')
BEGIN
    ALTER TABLE ai_model_poses ADD duong_dan_anh_ket_qua NVARCHAR(500) NULL;
END;
GO

IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'ai_model_poses' AND COLUMN_NAME = 'duong_dan_anh_giay')
BEGIN
    ALTER TABLE ai_model_poses ADD duong_dan_anh_giay NVARCHAR(500) NULL;
END;
GO

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 01 - Dáng Đứng')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 01 - Dáng Đứng', '/thuGiayModelGeminiAI/thuGiay01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', 'LOW_TOP', 'UNISEX', 1);
END;

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô', '/thuGiayModelGeminiAI/thuGiay01/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', 'LOW_TOP', 'UNISEX', 1);
END;

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 03 - Dáng Tập Gym')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 03 - Dáng Tập Gym', '/thuGiayModelGeminiAI/thuGiay01/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', 'LOW_TOP', 'UNISEX', 1);
END;

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 04 - Dáng Đi Bộ')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 04 - Dáng Đi Bộ', '/thuGiayModelGeminiAI/thuGiay01/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', 'LOW_TOP', 'UNISEX', 1);
END;

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 05 - Dáng Thể Thao')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 05 - Dáng Thể Thao', '/thuGiayModelGeminiAI/thuGiay01/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', 'LOW_TOP', 'UNISEX', 1);
END;

IF NOT EXISTS (SELECT * FROM ai_model_poses WHERE ten_model = N'Bộ thử Gemini 06 - Dáng Ngồi Ghế')
BEGIN
    INSERT INTO ai_model_poses (ten_model, duong_dan_anh, duong_dan_anh_giay, duong_dan_anh_ket_qua, danh_muc, gioi_tinh, trang_thai)
    VALUES (N'Bộ thử Gemini 06 - Dáng Ngồi Ghế', '/thuGiayModelGeminiAI/thuGiay01/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', 'LOW_TOP', 'UNISEX', 1);
END;
