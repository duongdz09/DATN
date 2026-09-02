-- ==========================================
-- V6__add_bo_thu_giay_ai.sql
-- Create table bo_thu_giay_ai to bind Product, Shoe Image, Model Pose, and AI Result into a 3-in-1 Block
-- ==========================================

IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'bo_thu_giay_ai')
BEGIN
    CREATE TABLE bo_thu_giay_ai (
        id BIGINT IDENTITY(1,1) NOT NULL,
        ma_bo_thu NVARCHAR(100) NOT NULL UNIQUE,
        san_pham_id BIGINT NULL,
        bien_the_id BIGINT NULL,
        duong_dan_anh_giay NVARCHAR(500) NOT NULL,
        duong_dan_anh_model NVARCHAR(500) NOT NULL,
        duong_dan_anh_ket_qua NVARCHAR(500) NOT NULL,
        ten_bo_thu NVARCHAR(200) NULL,
        trang_thai BIT DEFAULT 1 NOT NULL,
        PRIMARY KEY (id),
        CONSTRAINT FK_bo_thu_giay_ai_san_pham FOREIGN KEY (san_pham_id) REFERENCES san_pham(id) ON DELETE CASCADE,
        CONSTRAINT FK_bo_thu_giay_ai_bien_the FOREIGN KEY (bien_the_id) REFERENCES san_pham_chi_tiet(id)
    );
END;

-- Seed default 3-in-1 try-on sets (Gemini 01 to 06)
IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_01')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_01', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', N'Bộ thử Gemini 01 - Dáng Đứng', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_02')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_02', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_03')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_03', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', N'Bộ thử Gemini 03 - Dáng Tập Gym', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_04')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_04', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', N'Bộ thử Gemini 04 - Dáng Đi Bộ', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_05')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_05', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', N'Bộ thử Gemini 05 - Dáng Thể Thao', 1);
END;

IF NOT EXISTS (SELECT * FROM bo_thu_giay_ai WHERE ma_bo_thu = 'TRYON_SET_06')
BEGIN
    INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
    VALUES ('TRYON_SET_06', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', N'Bộ thử Gemini 06 - Dáng Ngồi Ghế', 1);
END;
