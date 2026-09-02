-- =========================================================================
-- V20__unify_product_images_and_colors_from_thu_giay.sql
-- Đồng nhất 100% Thương hiệu, Tên sản phẩm, Danh mục, Hình ảnh trong suốt và AI Try-On
-- Nguồn ảnh lấy trực tiếp từ:
-- E:\DATN_SU26\datnSu26_trienKhai\thuGiayModelGeminiAI
-- =========================================================================

-- 1. Cập nhật bảng san_pham để tên và thương hiệu khớp 100% với ảnh
UPDATE san_pham SET ten_san_pham = N'Giày Thể Thao Nike Air Force 1 ''07 LV8', id_thuong_hieu = 1, id_danh_muc = 3, mo_ta_chi_tiet = N'Nike Air Force 1 ''07 LV8 biểu tượng thời trang đường phố với đệm Air êm ái.' WHERE id = 1;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Bộ Adidas Terrex Agravic Speed', id_thuong_hieu = 2, id_danh_muc = 1, mo_ta_chi_tiet = N'Adidas Terrex Agravic Speed mang lại tốc độ bứt phá và độ bám vượt trội trên mọi cung đường chạy.' WHERE id = 2;
UPDATE san_pham SET ten_san_pham = N'Giày Thể Thao Puma Homura OG', id_thuong_hieu = 3, id_danh_muc = 3, mo_ta_chi_tiet = N'Puma Homura OG phong cách retro thể thao năng động, êm ái suốt ngày dài.' WHERE id = 3;
UPDATE san_pham SET ten_san_pham = N'Giày Đi Học Biti''s Hunter Street', id_thuong_hieu = 4, id_danh_muc = 3, mo_ta_chi_tiet = N'Biti''s Hunter Street thời trang giới trẻ, đế nhẹ đàn hồi cực tốt.' WHERE id = 4;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Bộ Nike Structure 26', id_thuong_hieu = 1, id_danh_muc = 1, mo_ta_chi_tiet = N'Nike Structure 26 hỗ trợ bàn chân tối đa, đệm bọt dày dặn chống lật cổ chân.' WHERE id = 5;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Địa Hình Nike ACG Pegasus Trail', id_thuong_hieu = 1, id_danh_muc = 4, mo_ta_chi_tiet = N'Nike ACG Pegasus Trail chinh phục mọi địa hình gồ ghề với gai đế đa hướng.' WHERE id = 6;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Địa Hình Salomon Speedcross 6', id_thuong_hieu = 5, id_danh_muc = 4, mo_ta_chi_tiet = N'Salomon Speedcross 6 đế Contagrip huyền thoại bám bùn đất tuyệt đỉnh.' WHERE id = 7;
UPDATE san_pham SET ten_san_pham = N'Giày Tập Luyện Nike Free Metcon 7', id_thuong_hieu = 1, id_danh_muc = 5, mo_ta_chi_tiet = N'Nike Free Metcon 7 linh hoạt phần mũi, vững chãi phần gót cho gymer chuyên nghiệp.' WHERE id = 8;
UPDATE san_pham SET ten_san_pham = N'Giày Tập Luyện Reebok Nano X', id_thuong_hieu = 6, id_danh_muc = 5, mo_ta_chi_tiet = N'Reebok Nano X chuẩn mực giày crossfit và tập tạ nặng đa năng.' WHERE id = 9;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Bộ Reebok Floatride Energy', id_thuong_hieu = 6, id_danh_muc = 1, mo_ta_chi_tiet = N'Reebok Floatride Energy đệm bọt siêu nhẹ nảy lực bền bỉ cự ly dài.' WHERE id = 10;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Bộ Salomon Aero Glide 2', id_thuong_hieu = 5, id_danh_muc = 1, mo_ta_chi_tiet = N'Salomon Aero Glide 2 đệm tối đa êm ái bảo vệ khớp gối khi chạy đường trường.' WHERE id = 11;
UPDATE san_pham SET ten_san_pham = N'Giày Hiking Adidas Terrex Freehiker GORE-TEX', id_thuong_hieu = 2, id_danh_muc = 4, mo_ta_chi_tiet = N'Adidas Terrex Freehiker màng chống thấm GORE-TEX đệm Boost đi bộ đường dài không mỏi.' WHERE id = 12;
UPDATE san_pham SET ten_san_pham = N'Giày Địa Hình Reebok Trail Outdoor', id_thuong_hieu = 6, id_danh_muc = 4, mo_ta_chi_tiet = N'Reebok Trail đế cao su gai địa hình chống trơn trượt hiệu quả.' WHERE id = 13;
UPDATE san_pham SET ten_san_pham = N'Giày Tập Luyện Biti''s Hunter Training', id_thuong_hieu = 4, id_danh_muc = 5, mo_ta_chi_tiet = N'Biti''s Hunter Training ôm chân thoáng khí phù hợp tập luyện thể dục hàng ngày.' WHERE id = 14;
UPDATE san_pham SET ten_san_pham = N'Giày Bóng Rổ Nike Giannis Freak 8 EP', id_thuong_hieu = 1, id_danh_muc = 2, mo_ta_chi_tiet = N'Nike Giannis Freak 8 EP bứt tốc và đổi hướng đột phá trên sân bóng rổ.' WHERE id = 15;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Bộ Biti''s Hunter Running', id_thuong_hieu = 4, id_danh_muc = 1, mo_ta_chi_tiet = N'Biti''s Hunter Running đế LiteFlex thế hệ mới siêu nhẹ êm ái.' WHERE id = 16;
UPDATE san_pham SET ten_san_pham = N'Giày Bóng Rổ Adidas Jabbar Hi', id_thuong_hieu = 2, id_danh_muc = 2, mo_ta_chi_tiet = N'Adidas Jabbar Hi thiết kế cổ cao huyền thoại bảo vệ mắt cá chân hoàn hảo.' WHERE id = 17;
UPDATE san_pham SET ten_san_pham = N'Giày Bóng Rổ Reebok Basketball', id_thuong_hieu = 6, id_danh_muc = 2, mo_ta_chi_tiet = N'Reebok Basketball đệm bọt trợ lực bật nhảy tối ưu trên sàn gỗ.' WHERE id = 18;
UPDATE san_pham SET ten_san_pham = N'Giày Bóng Rổ Puma Hali-1 Low', id_thuong_hieu = 3, id_danh_muc = 2, mo_ta_chi_tiet = N'Puma Hali-1 Low form thấp linh hoạt tốc độ cao.' WHERE id = 19;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Địa Hình Puma Flare Pro', id_thuong_hieu = 3, id_danh_muc = 4, mo_ta_chi_tiet = N'Puma Flare Pro đế ngoài PUMAGRIP bám chắc trên các cung đường đồi dốc.' WHERE id = 20;
UPDATE san_pham SET ten_san_pham = N'Giày Sneaker Adidas Japan Forum', id_thuong_hieu = 2, id_danh_muc = 3, mo_ta_chi_tiet = N'Adidas Japan Forum nét đẹp tối giản phong cách đường phố Nhật Bản.' WHERE id = 21;
UPDATE san_pham SET ten_san_pham = N'Giày Sneaker Nike Air Force 1 ''07', id_thuong_hieu = 1, id_danh_muc = 3, mo_ta_chi_tiet = N'Nike Air Force 1 ''07 thiết kế kinh điển màu trắng thanh lịch.' WHERE id = 22;
UPDATE san_pham SET ten_san_pham = N'Giày Slip-On Biti''s Hunter Street Black', id_thuong_hieu = 4, id_danh_muc = 3, mo_ta_chi_tiet = N'Biti''s Hunter Street Slip-On đen tuyền trẻ trung, tiện lợi xỏ chân.' WHERE id = 23;
UPDATE san_pham SET ten_san_pham = N'Giày Sneaker Biti''s Hunter Street Red Accent', id_thuong_hieu = 4, id_danh_muc = 3, mo_ta_chi_tiet = N'Biti''s Hunter Street phối màu cá tính năng động cho bạn trẻ.' WHERE id = 24;
UPDATE san_pham SET ten_san_pham = N'Giày Sneaker Reebok Classic Leather', id_thuong_hieu = 6, id_danh_muc = 3, mo_ta_chi_tiet = N'Reebok Classic Leather chất da cổ điển mềm mại và phong cách vượt thời gian.' WHERE id = 25;
UPDATE san_pham SET ten_san_pham = N'Giày Sneaker Salomon Vanilla Ice', id_thuong_hieu = 5, id_danh_muc = 3, mo_ta_chi_tiet = N'Salomon Vanilla Ice phong cách gorpcore thời thượng độc đáo.' WHERE id = 26;
UPDATE san_pham SET ten_san_pham = N'Giày Slip-On Biti''s Hunter Street White', id_thuong_hieu = 4, id_danh_muc = 3, mo_ta_chi_tiet = N'Biti''s Hunter Street trắng tinh khôi thời trang học đường.' WHERE id = 27;
UPDATE san_pham SET ten_san_pham = N'Giày Chạy Địa Hình Salomon Speedcross 6 Pro', id_thuong_hieu = 5, id_danh_muc = 4, mo_ta_chi_tiet = N'Salomon Speedcross 6 phiên bản nâng cấp chuyên dụng chạy trail cự ly khủng.' WHERE id = 28;
UPDATE san_pham SET ten_san_pham = N'Giày Tập Gym Puma PWR-NITRO SQD 2', id_thuong_hieu = 3, id_danh_muc = 5, mo_ta_chi_tiet = N'Puma PWR-NITRO SQD 2 công nghệ bọt kép NITRO ổn định tối đa khi tập tạ nặng và squat.' WHERE id = 29;
UPDATE san_pham SET ten_san_pham = N'Giày Tập Gym Adidas Dropset Control', id_thuong_hieu = 2, id_danh_muc = 5, mo_ta_chi_tiet = N'Adidas Dropset Control đế bằng ổn định nâng cao hiệu suất tập gym.' WHERE id = 30;

-- 2. Dọn dẹp bảng hinh_anh_san_pham và bo_thu_giay_ai cũ
DELETE FROM hinh_anh_san_pham;
DELETE FROM bo_thu_giay_ai;

-- 3. Nạp ảnh sản phẩm mới trong suốt lấy trực tiếp từ thuGiayModelGeminiAI
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (1, 7, N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (2, 7, N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (3, 9, N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (4, 7, N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (4, 8, N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', 0, 1);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (5, 11, N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (6, 7, N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (7, 10, N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (8, 8, N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (9, 7, N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (10, 8, N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (11, 7, N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (12, 7, N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (13, 10, N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (14, 11, N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (15, 9, N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (16, 8, N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (17, 7, N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (18, 6, N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (19, 10, N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (20, 9, N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (21, 7, N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (22, 7, N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (23, 8, N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (24, 7, N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (25, 11, N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (26, 7, N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (27, 7, N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (28, 10, N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (29, 10, N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', 1, 0);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (29, 6, N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', 0, 1);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (29, 8, N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', 0, 2);
INSERT INTO hinh_anh_san_pham (id_san_pham, id_mau_sac, duong_dan_anh, la_anh_chinh, thu_tu_hien_thi) VALUES (30, 11, N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', 1, 0);

-- 4. Cập nhật và bổ sung các biến thể màu cho san_pham_chi_tiet
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 1;
UPDATE spct SET ma_sku = CONCAT('NKE-AF1-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 1;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 2;
UPDATE spct SET ma_sku = CONCAT('ADI-TAS-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 2;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9 WHERE id_san_pham = 3;
UPDATE spct SET ma_sku = CONCAT('PMA-HOM-RED-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 3;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 4 AND id % 2 = 1;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8 WHERE id_san_pham = 4 AND id % 2 = 0;
UPDATE spct SET ma_sku = CONCAT('BTS-HTS-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 4 AND spct.id_mau_sac = 7;
UPDATE spct SET ma_sku = CONCAT('BTS-HTS-BLK-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 4 AND spct.id_mau_sac = 8;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11 WHERE id_san_pham = 5;
UPDATE spct SET ma_sku = CONCAT('NKE-STR26-GRY-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 5;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 6;
UPDATE spct SET ma_sku = CONCAT('NKE-ACG-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 6;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10 WHERE id_san_pham = 7;
UPDATE spct SET ma_sku = CONCAT('SLM-SC6-BLU-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 7;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8 WHERE id_san_pham = 8;
UPDATE spct SET ma_sku = CONCAT('NKE-MET7-BLK-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 8;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 9;
UPDATE spct SET ma_sku = CONCAT('RBK-NNOX-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 9;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8 WHERE id_san_pham = 10;
UPDATE spct SET ma_sku = CONCAT('RBK-FLT-BLK-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 10;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 11;
UPDATE spct SET ma_sku = CONCAT('SLM-AERO-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 11;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 12;
UPDATE spct SET ma_sku = CONCAT('ADI-TRX-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 12;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10 WHERE id_san_pham = 13;
UPDATE spct SET ma_sku = CONCAT('RBK-TRL-BLU-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 13;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11 WHERE id_san_pham = 14;
UPDATE spct SET ma_sku = CONCAT('BTS-TRN-GRY-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 14;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9 WHERE id_san_pham = 15;
UPDATE spct SET ma_sku = CONCAT('NKE-GN8-RED-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 15;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8 WHERE id_san_pham = 16;
UPDATE spct SET ma_sku = CONCAT('BTS-RUN-BLK-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 16;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 17;
UPDATE spct SET ma_sku = CONCAT('ADI-JBR-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 17;
UPDATE san_pham_chi_tiet SET id_mau_sac = 6 WHERE id_san_pham = 18;
UPDATE spct SET ma_sku = CONCAT('RBK-BB-GRN-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 18;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10 WHERE id_san_pham = 19;
UPDATE spct SET ma_sku = CONCAT('PMA-HAL1-BLU-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 19;
UPDATE san_pham_chi_tiet SET id_mau_sac = 9 WHERE id_san_pham = 20;
UPDATE spct SET ma_sku = CONCAT('PMA-FLR-RED-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 20;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 21;
UPDATE spct SET ma_sku = CONCAT('ADI-JPN-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 21;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 22;
UPDATE spct SET ma_sku = CONCAT('NKE-AF07-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 22;
UPDATE san_pham_chi_tiet SET id_mau_sac = 8 WHERE id_san_pham = 23;
UPDATE spct SET ma_sku = CONCAT('BTS-SLP-BLK-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 23;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 24;
UPDATE spct SET ma_sku = CONCAT('BTS-STR-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 24;
UPDATE san_pham_chi_tiet SET id_mau_sac = 11 WHERE id_san_pham = 25;
UPDATE spct SET ma_sku = CONCAT('RBK-CLS-GRY-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 25;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 26;
UPDATE spct SET ma_sku = CONCAT('SLM-VAN-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 26;
UPDATE san_pham_chi_tiet SET id_mau_sac = 7 WHERE id_san_pham = 27;
UPDATE spct SET ma_sku = CONCAT('BTS-HTSL-WHT-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 27;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10 WHERE id_san_pham = 28;
UPDATE spct SET ma_sku = CONCAT('SLM-SP6-BLU-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 28;
UPDATE san_pham_chi_tiet SET id_mau_sac = 10, ma_sku = 'PMA-FUS2-BLU-41' WHERE id_san_pham = 29 AND id_mau_sac NOT IN (6, 8);
IF NOT EXISTS (SELECT 1 FROM san_pham_chi_tiet WHERE id_san_pham = 29 AND id_mau_sac = 6)
  INSERT INTO san_pham_chi_tiet (id_san_pham, id_kich_co, id_mau_sac, ma_sku, gia_ban, so_luong_ton)
  VALUES (29, 4, 6, 'PMA-FUS2-GRN-41', 2100000.00, 15);
IF NOT EXISTS (SELECT 1 FROM san_pham_chi_tiet WHERE id_san_pham = 29 AND id_mau_sac = 8)
  INSERT INTO san_pham_chi_tiet (id_san_pham, id_kich_co, id_mau_sac, ma_sku, gia_ban, so_luong_ton)
  VALUES (29, 4, 8, 'PMA-FUS2-BLK-41', 2100000.00, 15);
UPDATE san_pham_chi_tiet SET id_mau_sac = 11 WHERE id_san_pham = 30;
UPDATE spct SET ma_sku = CONCAT('ADI-DRST-GRY-', kc.gia_tri) FROM san_pham_chi_tiet spct JOIN kich_co kc ON spct.id_kich_co = kc.id WHERE spct.id_san_pham = 30;

-- 5. Nạp bộ thử giày AI theo từng sản phẩm và từng biến thể màu
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_01', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_02', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_03', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_04', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_05', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_1_01_06', N'Bộ thử Gemini (SP 1 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', 1, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_01', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_02', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_03', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_04', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_05', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_2_04_06', N'Bộ thử Gemini (SP 2 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', 2, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_01', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua01.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_02', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong02/ketQua02.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_03', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong03/ketQua03.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_04', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong04/ketQua04.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_05', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong05/ketQua05.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_3_16_06', N'Bộ thử Gemini (SP 3 - Đỏ) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong06/ketQua06.png', 3, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_01', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_02', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_03', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_04', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_05', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_27_06', N'Bộ thử Gemini (SP 4 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_01', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_02', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_03', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_04', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_05', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_4_28_06', N'Bộ thử Gemini (SP 4 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', 4, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_01', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua01.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_02', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong02/ketQua02.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_03', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong03/ketQua03.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_04', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong04/ketQua04.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_05', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong05/ketQua05.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_5_08_06', N'Bộ thử Gemini (SP 5 - Xám) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong06/ketQua06.png', 5, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_01', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua01.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_02', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong02/ketQua02.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_03', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong03/ketQua03.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_04', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong04/ketQua04.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_05', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong05/ketQua05.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_6_10_06', N'Bộ thử Gemini (SP 6 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong06/ketQua06.png', 6, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_01', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_02', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_03', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_04', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_05', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_7_26_06', N'Bộ thử Gemini (SP 7 - Xanh Dương) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', 7, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_01', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong01/ketQua01.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_02', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong02/ketQua02.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_03', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong03/ketQua03.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_04', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong04/ketQua04.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_05', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong05/ketQua05.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_8_09_06', N'Bộ thử Gemini (SP 8 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong06/ketQua06.png', 8, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_01', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua01.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_02', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong02/ketQua02.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_03', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong03/ketQua03.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_04', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong04/ketQua04.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_05', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong05/ketQua05.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_9_22_06', N'Bộ thử Gemini (SP 9 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong06/ketQua06.png', 9, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_01', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong01/ketQua01.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_02', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong02/ketQua02.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_03', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong03/ketQua03.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_04', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong04/ketQua04.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_05', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong05/ketQua05.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_10_20_06', N'Bộ thử Gemini (SP 10 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong06/ketQua06.png', 10, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_01', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong01/ketQua01.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_02', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong02/ketQua02.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_03', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong03/ketQua03.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_04', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong04/ketQua04.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_05', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong05/ketQua05.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_11_24_06', N'Bộ thử Gemini (SP 11 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong06/ketQua06.png', 11, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_01', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong01/ketQua01.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_02', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong02/ketQua02.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_03', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong03/ketQua03.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_04', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong04/ketQua04.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_05', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong05/ketQua05.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_12_06_06', N'Bộ thử Gemini (SP 12 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong06/ketQua06.png', 12, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_01', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong01/ketQua01.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_02', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong02/ketQua02.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_03', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong03/ketQua03.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_04', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong04/ketQua04.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_05', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong05/ketQua05.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_13_23_06', N'Bộ thử Gemini (SP 13 - Xanh Dương) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong06/ketQua06.png', 13, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_01', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong01/ketQua01.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_02', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong02/ketQua02.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_03', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong03/ketQua03.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_04', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong04/ketQua04.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_05', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong05/ketQua05.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_14_13_06', N'Bộ thử Gemini (SP 14 - Xám) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong06/ketQua06.png', 14, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_01', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_02', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_03', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_04', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_05', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_15_07_06', N'Bộ thử Gemini (SP 15 - Đỏ) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', 15, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_01', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong01/ketQua01.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_02', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong02/ketQua02.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_03', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong03/ketQua03.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_04', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong04/ketQua04.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_05', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong05/ketQua05.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_16_11_06', N'Bộ thử Gemini (SP 16 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong06/ketQua06.png', 16, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_01', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong01/ketQua01.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_02', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong02/ketQua02.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_03', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong03/ketQua03.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_04', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong04/ketQua04.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_05', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong05/ketQua05.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_17_03_06', N'Bộ thử Gemini (SP 17 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong06/ketQua06.png', 17, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_01', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong01/ketQua01.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_02', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong02/ketQua02.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_03', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong03/ketQua03.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_04', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong04/ketQua04.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_05', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong05/ketQua05.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_18_19_06', N'Bộ thử Gemini (SP 18 - Xanh Lá) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong06/ketQua06.png', 18, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_01', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua01.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_02', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong02/ketQua02.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_03', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong03/ketQua03.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_04', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong04/ketQua04.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_05', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong05/ketQua05.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_19_14_06', N'Bộ thử Gemini (SP 19 - Xanh Dương) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong06/ketQua06.png', 19, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_01', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong01/ketQua01.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_02', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong02/ketQua02.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_03', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong03/ketQua03.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_04', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong04/ketQua04.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_05', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong05/ketQua05.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_20_18_06', N'Bộ thử Gemini (SP 20 - Đỏ) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong06/ketQua06.png', 20, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_01', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong01/ketQua01.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_02', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong02/anhKetQua02.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_03', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong03/ketQua03.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_04', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong04/ketQua04.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_05', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong05/ketQua05.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_21_02_06', N'Bộ thử Gemini (SP 21 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong06/ketQua06.png', 21, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_01', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_02', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_03', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_04', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_05', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_22_01_06', N'Bộ thử Gemini (SP 22 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', 22, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_01', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_02', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_03', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_04', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_05', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_23_28_06', N'Bộ thử Gemini (SP 23 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', 23, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_01', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_02', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_03', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_04', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_05', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_24_12_06', N'Bộ thử Gemini (SP 24 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', 24, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_01', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong01/ketQua01.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_02', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong02/ketQua02.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_03', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong03/ketQua03.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_04', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong04/ketQua04.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_05', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong05/ketQua05.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_25_21_06', N'Bộ thử Gemini (SP 25 - Xám) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong06/ketQua06.png', 25, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_01', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong01/ketQua01.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_02', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong02/ketQua02.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_03', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong03/ketQua03.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_04', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong04/ketQua04.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_05', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong05/ketQua05.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_26_25_06', N'Bộ thử Gemini (SP 26 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong06/ketQua06.png', 26, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_01', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_02', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_03', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_04', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_05', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_27_27_06', N'Bộ thử Gemini (SP 27 - Trắng) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', 27, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_01', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_02', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_03', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_04', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_05', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_28_26_06', N'Bộ thử Gemini (SP 28 - Xanh Dương) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', 28, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_01', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua01.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_02', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong02/ketQua02.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_03', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong03/ketQua03.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_04', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong04/ketQua04.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_05', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong05/ketQua05.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_14_06', N'Bộ thử Gemini (SP 29 - Xanh Dương) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong06/ketQua06.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_01', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong01/ketQua01.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_02', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong02/ketQua02.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_03', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong03/ketQua03.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_04', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong04/ketQua04.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_05', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong05/ketQua05.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_15_06', N'Bộ thử Gemini (SP 29 - Xanh Lá) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong06/ketQua06.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_01', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong01/ketQua01.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_02', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong02/ketQua02.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_03', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong03/ketQua03.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_04', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong04/ketQua04.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_05', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong05/ketQua05.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_29_17_06', N'Bộ thử Gemini (SP 29 - Đen) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong06/ketQua06.png', 29, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_01', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong01/ketQua01.png', 30, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_02', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong02/ketQua02.png', 30, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_03', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong03/ketQua03.png', 30, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_04', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong04/ketQua04.png', 30, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_05', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong05/ketQua05.png', 30, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SP_30_05_06', N'Bộ thử Gemini (SP 30 - Xám) - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong06/ketQua06.png', 30, 1);

-- 6. Nạp bộ thử mẫu chung cho toàn bộ 28 folders (TRYON_SET_01..28)
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_01', N'Bộ thử Gemini 01 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong01/anhKetQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_02', N'Bộ thử Gemini 01 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_03', N'Bộ thử Gemini 01 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_04', N'Bộ thử Gemini 01 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_05', N'Bộ thử Gemini 01 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_01_06', N'Bộ thử Gemini 01 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay01/giay_transparent_01.png', N'/thuGiayModelGeminiAI/thuGiay01/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay01/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_01', N'Bộ thử Gemini 02 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_02', N'Bộ thử Gemini 02 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong02/anhKetQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_03', N'Bộ thử Gemini 02 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_04', N'Bộ thử Gemini 02 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_05', N'Bộ thử Gemini 02 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_02_06', N'Bộ thử Gemini 02 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay02/giay_transparent_02.png', N'/thuGiayModelGeminiAI/thuGiay02/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay02/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_01', N'Bộ thử Gemini 03 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_02', N'Bộ thử Gemini 03 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_03', N'Bộ thử Gemini 03 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_04', N'Bộ thử Gemini 03 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_05', N'Bộ thử Gemini 03 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_03_06', N'Bộ thử Gemini 03 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay03/giay_transparent_03.png', N'/thuGiayModelGeminiAI/thuGiay03/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay03/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_01', N'Bộ thử Gemini 04 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_02', N'Bộ thử Gemini 04 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_03', N'Bộ thử Gemini 04 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_04', N'Bộ thử Gemini 04 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_05', N'Bộ thử Gemini 04 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_04_06', N'Bộ thử Gemini 04 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay04/giay_transparent_04.png', N'/thuGiayModelGeminiAI/thuGiay04/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay04/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_01', N'Bộ thử Gemini 05 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_02', N'Bộ thử Gemini 05 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_03', N'Bộ thử Gemini 05 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_04', N'Bộ thử Gemini 05 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_05', N'Bộ thử Gemini 05 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_05_06', N'Bộ thử Gemini 05 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay05/giay_transparent_05.png', N'/thuGiayModelGeminiAI/thuGiay05/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay05/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_01', N'Bộ thử Gemini 06 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_02', N'Bộ thử Gemini 06 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_03', N'Bộ thử Gemini 06 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_04', N'Bộ thử Gemini 06 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_05', N'Bộ thử Gemini 06 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_06_06', N'Bộ thử Gemini 06 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay06/giay_transparent_06.png', N'/thuGiayModelGeminiAI/thuGiay06/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay06/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_01', N'Bộ thử Gemini 07 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_02', N'Bộ thử Gemini 07 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_03', N'Bộ thử Gemini 07 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_04', N'Bộ thử Gemini 07 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_05', N'Bộ thử Gemini 07 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_07_06', N'Bộ thử Gemini 07 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay07/giay_transparent_07.png', N'/thuGiayModelGeminiAI/thuGiay07/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay07/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_01', N'Bộ thử Gemini 08 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_02', N'Bộ thử Gemini 08 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_03', N'Bộ thử Gemini 08 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_04', N'Bộ thử Gemini 08 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_05', N'Bộ thử Gemini 08 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_08_06', N'Bộ thử Gemini 08 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay08/giay_transparent_08.png', N'/thuGiayModelGeminiAI/thuGiay08/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay08/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_01', N'Bộ thử Gemini 09 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_02', N'Bộ thử Gemini 09 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_03', N'Bộ thử Gemini 09 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_04', N'Bộ thử Gemini 09 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_05', N'Bộ thử Gemini 09 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_09_06', N'Bộ thử Gemini 09 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay09/giay_transparent_09.png', N'/thuGiayModelGeminiAI/thuGiay09/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay09/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_01', N'Bộ thử Gemini 10 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_02', N'Bộ thử Gemini 10 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_03', N'Bộ thử Gemini 10 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_04', N'Bộ thử Gemini 10 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_05', N'Bộ thử Gemini 10 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_10_06', N'Bộ thử Gemini 10 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay10/giay_transparent_10.png', N'/thuGiayModelGeminiAI/thuGiay10/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay10/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_01', N'Bộ thử Gemini 11 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_02', N'Bộ thử Gemini 11 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_03', N'Bộ thử Gemini 11 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_04', N'Bộ thử Gemini 11 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_05', N'Bộ thử Gemini 11 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_11_06', N'Bộ thử Gemini 11 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay11/giay_transparent_11.png', N'/thuGiayModelGeminiAI/thuGiay11/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay11/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_01', N'Bộ thử Gemini 12 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_02', N'Bộ thử Gemini 12 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_03', N'Bộ thử Gemini 12 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_04', N'Bộ thử Gemini 12 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_05', N'Bộ thử Gemini 12 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_12_06', N'Bộ thử Gemini 12 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay12/giay_transparent_12.png', N'/thuGiayModelGeminiAI/thuGiay12/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay12/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_01', N'Bộ thử Gemini 13 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_02', N'Bộ thử Gemini 13 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_03', N'Bộ thử Gemini 13 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_04', N'Bộ thử Gemini 13 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_05', N'Bộ thử Gemini 13 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_13_06', N'Bộ thử Gemini 13 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay13/giay_transparent_13.png', N'/thuGiayModelGeminiAI/thuGiay13/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay13/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_01', N'Bộ thử Gemini 14 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_02', N'Bộ thử Gemini 14 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_03', N'Bộ thử Gemini 14 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_04', N'Bộ thử Gemini 14 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_05', N'Bộ thử Gemini 14 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_14_06', N'Bộ thử Gemini 14 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay14/giay_transparent_14.png', N'/thuGiayModelGeminiAI/thuGiay14/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay14/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_01', N'Bộ thử Gemini 15 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_02', N'Bộ thử Gemini 15 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_03', N'Bộ thử Gemini 15 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_04', N'Bộ thử Gemini 15 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_05', N'Bộ thử Gemini 15 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_15_06', N'Bộ thử Gemini 15 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay15/giay_transparent_15.png', N'/thuGiayModelGeminiAI/thuGiay15/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay15/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_01', N'Bộ thử Gemini 16 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_02', N'Bộ thử Gemini 16 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_03', N'Bộ thử Gemini 16 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_04', N'Bộ thử Gemini 16 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_05', N'Bộ thử Gemini 16 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_16_06', N'Bộ thử Gemini 16 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay16/giay_transparent_16.png', N'/thuGiayModelGeminiAI/thuGiay16/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay16/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_01', N'Bộ thử Gemini 17 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_02', N'Bộ thử Gemini 17 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_03', N'Bộ thử Gemini 17 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_04', N'Bộ thử Gemini 17 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_05', N'Bộ thử Gemini 17 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_17_06', N'Bộ thử Gemini 17 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay17/giay_transparent_17.png', N'/thuGiayModelGeminiAI/thuGiay17/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay17/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_01', N'Bộ thử Gemini 18 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_02', N'Bộ thử Gemini 18 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_03', N'Bộ thử Gemini 18 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_04', N'Bộ thử Gemini 18 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_05', N'Bộ thử Gemini 18 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_18_06', N'Bộ thử Gemini 18 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay18/giay_transparent_18.png', N'/thuGiayModelGeminiAI/thuGiay18/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay18/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_01', N'Bộ thử Gemini 19 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_02', N'Bộ thử Gemini 19 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_03', N'Bộ thử Gemini 19 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_04', N'Bộ thử Gemini 19 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_05', N'Bộ thử Gemini 19 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_19_06', N'Bộ thử Gemini 19 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay19/giay_transparent_19.png', N'/thuGiayModelGeminiAI/thuGiay19/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay19/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_01', N'Bộ thử Gemini 20 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_02', N'Bộ thử Gemini 20 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_03', N'Bộ thử Gemini 20 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_04', N'Bộ thử Gemini 20 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_05', N'Bộ thử Gemini 20 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_20_06', N'Bộ thử Gemini 20 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay20/giay_transparent_20.png', N'/thuGiayModelGeminiAI/thuGiay20/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay20/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_01', N'Bộ thử Gemini 21 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_02', N'Bộ thử Gemini 21 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_03', N'Bộ thử Gemini 21 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_04', N'Bộ thử Gemini 21 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_05', N'Bộ thử Gemini 21 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_21_06', N'Bộ thử Gemini 21 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay21/giay_transparent_21.png', N'/thuGiayModelGeminiAI/thuGiay21/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay21/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_01', N'Bộ thử Gemini 22 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_02', N'Bộ thử Gemini 22 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_03', N'Bộ thử Gemini 22 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_04', N'Bộ thử Gemini 22 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_05', N'Bộ thử Gemini 22 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_22_06', N'Bộ thử Gemini 22 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay22/giay_transparent_22.png', N'/thuGiayModelGeminiAI/thuGiay22/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay22/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_01', N'Bộ thử Gemini 23 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_02', N'Bộ thử Gemini 23 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_03', N'Bộ thử Gemini 23 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_04', N'Bộ thử Gemini 23 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_05', N'Bộ thử Gemini 23 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_23_06', N'Bộ thử Gemini 23 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay23/giay_transparent_23.png', N'/thuGiayModelGeminiAI/thuGiay23/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay23/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_01', N'Bộ thử Gemini 24 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_02', N'Bộ thử Gemini 24 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_03', N'Bộ thử Gemini 24 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_04', N'Bộ thử Gemini 24 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_05', N'Bộ thử Gemini 24 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_24_06', N'Bộ thử Gemini 24 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay24/giay_transparent_24.png', N'/thuGiayModelGeminiAI/thuGiay24/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay24/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_01', N'Bộ thử Gemini 25 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_02', N'Bộ thử Gemini 25 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_03', N'Bộ thử Gemini 25 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_04', N'Bộ thử Gemini 25 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_05', N'Bộ thử Gemini 25 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_25_06', N'Bộ thử Gemini 25 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay25/giay_transparent_25.png', N'/thuGiayModelGeminiAI/thuGiay25/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay25/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_01', N'Bộ thử Gemini 26 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_02', N'Bộ thử Gemini 26 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_03', N'Bộ thử Gemini 26 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_04', N'Bộ thử Gemini 26 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_05', N'Bộ thử Gemini 26 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_26_06', N'Bộ thử Gemini 26 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay26/giay_transparent_26.png', N'/thuGiayModelGeminiAI/thuGiay26/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay26/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_01', N'Bộ thử Gemini 27 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_02', N'Bộ thử Gemini 27 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_03', N'Bộ thử Gemini 27 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_04', N'Bộ thử Gemini 27 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_05', N'Bộ thử Gemini 27 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_27_06', N'Bộ thử Gemini 27 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay27/giay_transparent_27.png', N'/thuGiayModelGeminiAI/thuGiay27/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay27/tong06/ketQua06.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_01', N'Bộ thử Gemini 28 - Dáng Đứng', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong01/model01.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong01/ketQua01.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_02', N'Bộ thử Gemini 28 - Dáng Ngồi Cạnh Ô Tô', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong02/model02.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong02/ketQua02.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_03', N'Bộ thử Gemini 28 - Dáng Tập Gym', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong03/model03.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong03/ketQua03.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_04', N'Bộ thử Gemini 28 - Dáng Đi Bộ', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong04/model04.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong04/ketQua04.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_05', N'Bộ thử Gemini 28 - Dáng Thể Thao', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong05/model05.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong05/ketQua05.png', NULL, 1);
INSERT INTO bo_thu_giay_ai (ma_bo_thu, ten_bo_thu, duong_dan_anh_giay, duong_dan_anh_model, duong_dan_anh_ket_qua, san_pham_id, trang_thai)
VALUES (N'TRYON_SET_28_06', N'Bộ thử Gemini 28 - Dáng Ngồi Ghế', N'/thuGiayModelGeminiAI/thuGiay28/giay_transparent_28.png', N'/thuGiayModelGeminiAI/thuGiay28/tong06/model06.avif', N'/thuGiayModelGeminiAI/thuGiay28/tong06/ketQua06.png', NULL, 1);