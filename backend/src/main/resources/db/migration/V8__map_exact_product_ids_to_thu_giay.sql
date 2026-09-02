-- ==========================================
-- V8__map_exact_product_ids_to_thu_giay.sql
-- Re-populate bo_thu_giay_ai table with exact Product ID to thuGiayXX mapping
-- ==========================================

TRUNCATE TABLE bo_thu_giay_ai;

INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_01', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', N'Bộ thử Gemini (SP 1) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_02', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', N'Bộ thử Gemini (SP 1) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_03', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', N'Bộ thử Gemini (SP 1) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_04', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', N'Bộ thử Gemini (SP 1) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_05', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', N'Bộ thử Gemini (SP 1) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_1_06', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', N'Bộ thử Gemini (SP 1) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_01', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong01/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', N'Bộ thử Gemini (SP 2) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_02', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong02/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', N'Bộ thử Gemini (SP 2) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_03', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong03/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', N'Bộ thử Gemini (SP 2) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_04', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong04/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', N'Bộ thử Gemini (SP 2) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_05', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong05/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', N'Bộ thử Gemini (SP 2) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_2_06', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong06/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', N'Bộ thử Gemini (SP 2) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_01', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong01/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua01.png', N'Bộ thử Gemini (SP 3) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_02', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong02/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/ketQua02.png', N'Bộ thử Gemini (SP 3) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_03', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong03/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/ketQua03.png', N'Bộ thử Gemini (SP 3) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_04', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong04/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/ketQua04.png', N'Bộ thử Gemini (SP 3) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_05', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong05/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/ketQua05.png', N'Bộ thử Gemini (SP 3) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_3_06', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong06/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/ketQua06.png', N'Bộ thử Gemini (SP 3) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_01', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong01/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', N'Bộ thử Gemini (SP 4) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_02', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong02/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', N'Bộ thử Gemini (SP 4) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_03', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong03/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', N'Bộ thử Gemini (SP 4) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_04', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong04/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', N'Bộ thử Gemini (SP 4) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_05', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong05/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', N'Bộ thử Gemini (SP 4) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_4_06', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong06/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', N'Bộ thử Gemini (SP 4) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_01', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong01/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua01.png', N'Bộ thử Gemini (SP 5) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_02', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong02/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/ketQua02.png', N'Bộ thử Gemini (SP 5) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_03', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong03/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/ketQua03.png', N'Bộ thử Gemini (SP 5) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_04', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong04/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/ketQua04.png', N'Bộ thử Gemini (SP 5) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_05', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong05/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/ketQua05.png', N'Bộ thử Gemini (SP 5) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_5_06', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong06/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/ketQua06.png', N'Bộ thử Gemini (SP 5) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_01', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong01/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua01.png', N'Bộ thử Gemini (SP 6) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_02', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong02/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/ketQua02.png', N'Bộ thử Gemini (SP 6) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_03', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong03/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/ketQua03.png', N'Bộ thử Gemini (SP 6) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_04', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong04/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/ketQua04.png', N'Bộ thử Gemini (SP 6) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_05', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong05/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/ketQua05.png', N'Bộ thử Gemini (SP 6) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_6_06', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong06/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/ketQua06.png', N'Bộ thử Gemini (SP 6) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_01', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong01/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', N'Bộ thử Gemini (SP 7) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_02', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong02/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', N'Bộ thử Gemini (SP 7) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_03', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong03/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', N'Bộ thử Gemini (SP 7) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_04', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong04/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', N'Bộ thử Gemini (SP 7) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_05', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong05/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', N'Bộ thử Gemini (SP 7) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_7_06', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong06/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', N'Bộ thử Gemini (SP 7) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_01', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong01/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay09/tong01/ketQua01.png', N'Bộ thử Gemini (SP 8) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_02', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong02/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay09/tong02/ketQua02.png', N'Bộ thử Gemini (SP 8) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_03', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong03/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay09/tong03/ketQua03.png', N'Bộ thử Gemini (SP 8) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_04', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong04/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay09/tong04/ketQua04.png', N'Bộ thử Gemini (SP 8) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_05', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong05/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay09/tong05/ketQua05.png', N'Bộ thử Gemini (SP 8) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_8_06', NULL, '/thuGiayModelGeminiAI/thuGiay09/tong06/giay09.avif', '/thuGiayModelGeminiAI/thuGiay09/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay09/tong06/ketQua06.png', N'Bộ thử Gemini (SP 8) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_01', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong01/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua01.png', N'Bộ thử Gemini (SP 9) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_02', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong02/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay22/tong02/ketQua02.png', N'Bộ thử Gemini (SP 9) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_03', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong03/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay22/tong03/ketQua03.png', N'Bộ thử Gemini (SP 9) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_04', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong04/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay22/tong04/ketQua04.png', N'Bộ thử Gemini (SP 9) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_05', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong05/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay22/tong05/ketQua05.png', N'Bộ thử Gemini (SP 9) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_9_06', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong06/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay22/tong06/ketQua06.png', N'Bộ thử Gemini (SP 9) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_01', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong01/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua01.png', N'Bộ thử Gemini (SP 10) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_02', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong02/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay08/tong02/ketQua02.png', N'Bộ thử Gemini (SP 10) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_03', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong03/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay08/tong03/ketQua03.png', N'Bộ thử Gemini (SP 10) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_04', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong04/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay08/tong04/ketQua04.png', N'Bộ thử Gemini (SP 10) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_05', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong05/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay08/tong05/ketQua05.png', N'Bộ thử Gemini (SP 10) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_10_06', NULL, '/thuGiayModelGeminiAI/thuGiay08/tong06/giay08.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay08/tong06/ketQua06.png', N'Bộ thử Gemini (SP 10) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_01', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong01/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', N'Bộ thử Gemini (SP 11) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_02', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong02/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', N'Bộ thử Gemini (SP 11) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_03', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong03/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', N'Bộ thử Gemini (SP 11) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_04', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong04/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', N'Bộ thử Gemini (SP 11) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_05', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong05/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', N'Bộ thử Gemini (SP 11) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_11_06', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong06/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', N'Bộ thử Gemini (SP 11) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_01', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong01/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua01.png', N'Bộ thử Gemini (SP 12) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_02', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong02/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay10/tong02/ketQua02.png', N'Bộ thử Gemini (SP 12) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_03', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong03/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay10/tong03/ketQua03.png', N'Bộ thử Gemini (SP 12) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_04', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong04/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay10/tong04/ketQua04.png', N'Bộ thử Gemini (SP 12) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_05', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong05/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay10/tong05/ketQua05.png', N'Bộ thử Gemini (SP 12) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_12_06', NULL, '/thuGiayModelGeminiAI/thuGiay10/tong06/giay10.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay10/tong06/ketQua06.png', N'Bộ thử Gemini (SP 12) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_01', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong01/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', N'Bộ thử Gemini (SP 13) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_02', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong02/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', N'Bộ thử Gemini (SP 13) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_03', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong03/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', N'Bộ thử Gemini (SP 13) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_04', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong04/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', N'Bộ thử Gemini (SP 13) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_05', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong05/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', N'Bộ thử Gemini (SP 13) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_13_06', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong06/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', N'Bộ thử Gemini (SP 13) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_01', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong01/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua01.png', N'Bộ thử Gemini (SP 14) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_02', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong02/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay22/tong02/ketQua02.png', N'Bộ thử Gemini (SP 14) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_03', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong03/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay22/tong03/ketQua03.png', N'Bộ thử Gemini (SP 14) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_04', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong04/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay22/tong04/ketQua04.png', N'Bộ thử Gemini (SP 14) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_05', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong05/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay22/tong05/ketQua05.png', N'Bộ thử Gemini (SP 14) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_14_06', NULL, '/thuGiayModelGeminiAI/thuGiay22/tong06/giay22.webp', '/thuGiayModelGeminiAI/thuGiay22/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay22/tong06/ketQua06.png', N'Bộ thử Gemini (SP 14) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_01', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong01/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', N'Bộ thử Gemini (SP 15) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_02', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong02/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', N'Bộ thử Gemini (SP 15) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_03', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong03/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', N'Bộ thử Gemini (SP 15) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_04', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong04/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', N'Bộ thử Gemini (SP 15) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_05', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong05/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', N'Bộ thử Gemini (SP 15) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_15_06', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong06/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', N'Bộ thử Gemini (SP 15) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_01', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong01/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', N'Bộ thử Gemini (SP 16) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_02', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong02/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', N'Bộ thử Gemini (SP 16) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_03', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong03/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', N'Bộ thử Gemini (SP 16) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_04', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong04/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', N'Bộ thử Gemini (SP 16) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_05', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong05/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', N'Bộ thử Gemini (SP 16) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_16_06', NULL, '/thuGiayModelGeminiAI/thuGiay04/tong06/giay04.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', N'Bộ thử Gemini (SP 16) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_01', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong01/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay03/tong01/ketQua01.png', N'Bộ thử Gemini (SP 17) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_02', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong02/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay03/tong02/ketQua02.png', N'Bộ thử Gemini (SP 17) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_03', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong03/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong03/ketQua03.png', N'Bộ thử Gemini (SP 17) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_04', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong04/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay03/tong04/ketQua04.png', N'Bộ thử Gemini (SP 17) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_05', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong05/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay03/tong05/ketQua05.png', N'Bộ thử Gemini (SP 17) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_17_06', NULL, '/thuGiayModelGeminiAI/thuGiay03/tong06/giay03.avif', '/thuGiayModelGeminiAI/thuGiay03/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay03/tong06/ketQua06.png', N'Bộ thử Gemini (SP 17) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_01', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong01/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', N'Bộ thử Gemini (SP 18) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_02', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong02/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', N'Bộ thử Gemini (SP 18) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_03', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong03/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', N'Bộ thử Gemini (SP 18) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_04', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong04/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', N'Bộ thử Gemini (SP 18) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_05', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong05/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', N'Bộ thử Gemini (SP 18) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_18_06', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong06/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', N'Bộ thử Gemini (SP 18) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_01', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong01/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua01.png', N'Bộ thử Gemini (SP 19) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_02', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong02/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay14/tong02/ketQua02.png', N'Bộ thử Gemini (SP 19) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_03', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong03/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay14/tong03/ketQua03.png', N'Bộ thử Gemini (SP 19) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_04', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong04/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay14/tong04/ketQua04.png', N'Bộ thử Gemini (SP 19) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_05', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong05/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay14/tong05/ketQua05.png', N'Bộ thử Gemini (SP 19) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_19_06', NULL, '/thuGiayModelGeminiAI/thuGiay14/tong06/giay14.avif', '/thuGiayModelGeminiAI/thuGiay14/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay14/tong06/ketQua06.png', N'Bộ thử Gemini (SP 19) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_01', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong01/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', N'Bộ thử Gemini (SP 20) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_02', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong02/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', N'Bộ thử Gemini (SP 20) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_03', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong03/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', N'Bộ thử Gemini (SP 20) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_04', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong04/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', N'Bộ thử Gemini (SP 20) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_05', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong05/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', N'Bộ thử Gemini (SP 20) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_20_06', NULL, '/thuGiayModelGeminiAI/thuGiay07/tong06/giay07.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', N'Bộ thử Gemini (SP 20) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_01', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong01/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/ketQua01.png', N'Bộ thử Gemini (SP 21) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_02', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong02/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/anhKetQua02.png', N'Bộ thử Gemini (SP 21) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_03', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong03/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/ketQua03.png', N'Bộ thử Gemini (SP 21) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_04', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong04/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/ketQua04.png', N'Bộ thử Gemini (SP 21) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_05', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong05/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/ketQua05.png', N'Bộ thử Gemini (SP 21) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_21_06', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong06/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/ketQua06.png', N'Bộ thử Gemini (SP 21) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_01', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', N'Bộ thử Gemini (SP 22) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_02', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', N'Bộ thử Gemini (SP 22) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_03', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', N'Bộ thử Gemini (SP 22) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_04', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', N'Bộ thử Gemini (SP 22) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_05', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', N'Bộ thử Gemini (SP 22) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_22_06', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', N'Bộ thử Gemini (SP 22) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_01', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong01/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', N'Bộ thử Gemini (SP 23) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_02', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong02/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', N'Bộ thử Gemini (SP 23) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_03', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong03/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', N'Bộ thử Gemini (SP 23) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_04', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong04/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', N'Bộ thử Gemini (SP 23) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_05', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong05/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', N'Bộ thử Gemini (SP 23) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_23_06', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong06/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', N'Bộ thử Gemini (SP 23) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_01', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong01/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua01.png', N'Bộ thử Gemini (SP 24) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_02', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong02/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay16/tong02/ketQua02.png', N'Bộ thử Gemini (SP 24) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_03', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong03/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay16/tong03/ketQua03.png', N'Bộ thử Gemini (SP 24) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_04', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong04/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay16/tong04/ketQua04.png', N'Bộ thử Gemini (SP 24) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_05', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong05/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay16/tong05/ketQua05.png', N'Bộ thử Gemini (SP 24) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_24_06', NULL, '/thuGiayModelGeminiAI/thuGiay16/tong06/giay16.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay16/tong06/ketQua06.png', N'Bộ thử Gemini (SP 24) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_01', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong01/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', N'Bộ thử Gemini (SP 25) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_02', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong02/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', N'Bộ thử Gemini (SP 25) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_03', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong03/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', N'Bộ thử Gemini (SP 25) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_04', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong04/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', N'Bộ thử Gemini (SP 25) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_05', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong05/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', N'Bộ thử Gemini (SP 25) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_25_06', NULL, '/thuGiayModelGeminiAI/thuGiay01/tong06/anhGiay01.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', N'Bộ thử Gemini (SP 25) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_01', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong01/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay02/tong01/ketQua01.png', N'Bộ thử Gemini (SP 26) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_02', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong02/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong02/anhKetQua02.png', N'Bộ thử Gemini (SP 26) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_03', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong03/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay02/tong03/ketQua03.png', N'Bộ thử Gemini (SP 26) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_04', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong04/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay02/tong04/ketQua04.png', N'Bộ thử Gemini (SP 26) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_05', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong05/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay02/tong05/ketQua05.png', N'Bộ thử Gemini (SP 26) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_26_06', NULL, '/thuGiayModelGeminiAI/thuGiay02/tong06/anhGiay02.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay02/tong06/ketQua06.png', N'Bộ thử Gemini (SP 26) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_01', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong01/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', N'Bộ thử Gemini (SP 27) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_02', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong02/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', N'Bộ thử Gemini (SP 27) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_03', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong03/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', N'Bộ thử Gemini (SP 27) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_04', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong04/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', N'Bộ thử Gemini (SP 27) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_05', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong05/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', N'Bộ thử Gemini (SP 27) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_27_06', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong06/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', N'Bộ thử Gemini (SP 27) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_01', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong01/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', N'Bộ thử Gemini (SP 28) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_02', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong02/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', N'Bộ thử Gemini (SP 28) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_03', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong03/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', N'Bộ thử Gemini (SP 28) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_04', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong04/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', N'Bộ thử Gemini (SP 28) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_05', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong05/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', N'Bộ thử Gemini (SP 28) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_28_06', NULL, '/thuGiayModelGeminiAI/thuGiay26/tong06/giay26.webp', '/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', N'Bộ thử Gemini (SP 28) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_01', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong01/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay17/tong01/ketQua01.png', N'Bộ thử Gemini (SP 29) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_02', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong02/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay17/tong02/ketQua02.png', N'Bộ thử Gemini (SP 29) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_03', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong03/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay17/tong03/ketQua03.png', N'Bộ thử Gemini (SP 29) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_04', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong04/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay17/tong04/ketQua04.png', N'Bộ thử Gemini (SP 29) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_05', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong05/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay17/tong05/ketQua05.png', N'Bộ thử Gemini (SP 29) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_29_06', NULL, '/thuGiayModelGeminiAI/thuGiay17/tong06/giay17.avif', '/thuGiayModelGeminiAI/thuGiay17/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay17/tong06/ketQua06.png', N'Bộ thử Gemini (SP 29) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_01', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong01/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay05/tong01/ketQua01.png', N'Bộ thử Gemini (SP 30) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_02', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong02/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay05/tong02/ketQua02.png', N'Bộ thử Gemini (SP 30) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_03', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong03/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay05/tong03/ketQua03.png', N'Bộ thử Gemini (SP 30) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_04', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong04/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay05/tong04/ketQua04.png', N'Bộ thử Gemini (SP 30) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_05', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong05/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong05/ketQua05.png', N'Bộ thử Gemini (SP 30) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_30_06', NULL, '/thuGiayModelGeminiAI/thuGiay05/tong06/giay05.avif', '/thuGiayModelGeminiAI/thuGiay05/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay05/tong06/ketQua06.png', N'Bộ thử Gemini (SP 30) - Dáng Ngồi Ghế', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_01', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong01/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', '/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', N'Bộ thử Gemini (SP 31) - Dáng Đứng', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_02', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong02/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', '/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', N'Bộ thử Gemini (SP 31) - Dáng Ngồi Cạnh Ô Tô', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_03', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong03/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', '/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', N'Bộ thử Gemini (SP 31) - Dáng Tập Gym', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_04', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong04/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', '/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', N'Bộ thử Gemini (SP 31) - Dáng Đi Bộ', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_05', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong05/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', '/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', N'Bộ thử Gemini (SP 31) - Dáng Thể Thao', 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, san_pham_id, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, ten_bo_thu, trang_thai)
VALUES ('TRYON_SP_31_06', NULL, '/thuGiayModelGeminiAI/thuGiay12/tong06/giay12.webp', '/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', '/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', N'Bộ thử Gemini (SP 31) - Dáng Ngồi Ghế', 1);