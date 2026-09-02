-- ==========================================
-- V4__add_ai_model_poses.sql
-- Create table for AI Model Poses and seed default data
-- ==========================================

CREATE TABLE ai_model_poses (
    id BIGINT IDENTITY(1,1) NOT NULL,
    ten_model NVARCHAR(100) NOT NULL,
    duong_dan_anh NVARCHAR(500) NOT NULL,
    danh_muc NVARCHAR(50) NOT NULL, -- LOW_TOP, HIGH_HEELS, SANDALS, PLATFORM_SANDALS
    gioi_tinh NVARCHAR(20) NOT NULL, -- MALE, FEMALE, UNISEX
    trang_thai BIT DEFAULT 1 NOT NULL,
    PRIMARY KEY (id)
);

-- Seed active 6 Gemini AI model poses
INSERT INTO ai_model_poses (ten_model, duong_dan_anh, danh_muc, gioi_tinh, trang_thai)
VALUES 
(N'Bộ thử Gemini 01 - Dáng Đứng', '/thuGiayModelGeminiAI/thuGiay01/model01.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô', '/thuGiayModelGeminiAI/thuGiay01/model02.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Bộ thử Gemini 03 - Dáng Tập Gym', '/thuGiayModelGeminiAI/thuGiay01/model03.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Bộ thử Gemini 04 - Dáng Đi Bộ', '/thuGiayModelGeminiAI/thuGiay01/model04.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Bộ thử Gemini 05 - Dáng Thể Thao', '/thuGiayModelGeminiAI/thuGiay01/model05.avif', 'LOW_TOP', 'UNISEX', 1),
(N'Bộ thử Gemini 06 - Dáng Ngồi Ghế', '/thuGiayModelGeminiAI/thuGiay01/model06.avif', 'LOW_TOP', 'UNISEX', 1);
