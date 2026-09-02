-- Migration V21: Seed rich realistic reviews for all 30 products with real users, orders, photos, and admin replies

-- 1. Xóa các dữ liệu đánh giá cũ nếu có để tạo mới đồng bộ
DELETE FROM danh_gia_san_pham;

-- 2. Chèn 50+ đánh giá thực tế cho 30 sản phẩm
-- Người dùng:
-- id 4: khiemnv (Nguyễn Văn Khiêm)
-- id 5: hoangth (Trần Huy Hoàng)
-- id 6: phuongltt (Lê Thị Thanh Phương)
-- id 7: quyentq118 (Quyến Trần Quang)
-- id 2: staff1 (Nguyễn Văn Nhân)
-- id 3: staff2 (Lê Thị Viên)

-- Sản phẩm 1: Giày Thể Thao Nike Air Force 1 '07 LV8 (SP-16A17278)
INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
VALUES 
(1, 4, 1, 5, N'Giày Nike AF1 chuẩn xịn, form ôm chân cực đẹp, da mềm dễ lau chùi. Đóng gói 2 lớp hộp rất cẩn thận, shop giao siêu nhanh!', N'["/thuGiayModelGeminiAI/thuGiay01/tong01/ketQua01.png","/thuGiayModelGeminiAI/thuGiay01/tong02/ketQua02.png"]', N'GOFIT chân thành cảm ơn anh Khiêm đã tin tưởng và ủng hộ shop. Chúc anh có những trải nghiệm thật tuyệt vời cùng đôi AF1 này ạ!', DATEADD(hour, -10, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

(1, 7, 19, 5, N'Màu trắng phối chi tiết LV8 nhìn ngoài đời đẹp hơn trên ảnh nhiều. Đi êm, size chuẩn theo bảng size shop hướng dẫn.', N'["/thuGiayModelGeminiAI/thuGiay01/tong03/ketQua03.png"]', N'Cảm ơn anh Quyến rất nhiều ạ. Shop luôn sẵn sàng hỗ trợ anh trong các đơn hàng tiếp theo!', DATEADD(hour, -8, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

(1, 5, 5, 4, N'Giày đẹp xuất sắc, chất lượng không có gì để chê. Trừ 1 sao vì bên vận chuyển giao trễ hơn dự kiến nửa ngày.', NULL, N'Dạ GOFIT xin lỗi quý khách vì sự chậm trễ từ phía đơn vị vận chuyển. Shop sẽ làm việc lại với shipper để nâng cao tốc độ giao hàng hơn ạ.', DATEADD(hour, -6, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 2: Giày Chạy Bộ Adidas Terrex Agravic Speed (SP-5F93F460)
(2, 5, 2, 5, N'Đế Continental bám đường cực tốt, đệm Lightstrike Pro siêu nảy trợ lực chạy bộ rất đã. Trọng lượng nhẹ bất ngờ!', N'["/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua04.png"]', N'Cảm ơn anh Hoàng đã đánh giá chi tiết! Mẫu Terrex này là một trong những dòng chạy trail tốt nhất hiện nay của Adidas đấy ạ.', DATEADD(hour, -12, GETDATE()), 1, DATEADD(day, -6, GETDATE())),

(2, 6, 6, 5, N'Mua tặng bạn trai chạy marathon, bạn trai khen nức nở. Màu sắc nổi bật, thoáng khí tốt không bị bí mồ hôi.', NULL, N'GOFIT rất vui vì bạn trai chị Phương yêu thích sản phẩm ạ! Cảm ơn chị đã lựa chọn GOFIT.', DATEADD(hour, -5, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

(2, 7, 31, 4, N'Đế gai chạy dốc và địa hình gồ ghề rất an tâm. Khuyên mọi người nên tăng 0.5 size nếu mu bàn chân dày.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 3: Giày Thể Thao Puma Homura OG (SP-057E2E76)
(3, 6, 3, 5, N'Thiết kế retro cổ điển cực chất, phối đồ street style hay đi làm đều hợp. Mang vào êm ái cả ngày không đau gót.', N'["/thuGiayModelGeminiAI/thuGiay16/tong01/ketQua16.png"]', N'Cảm ơn chị Phương đã dành thời gian feedback cho GOFIT! Rất mong được tiếp tục phục vụ chị ạ.', DATEADD(hour, -18, GETDATE()), 1, DATEADD(day, -8, GETDATE())),

(3, 4, 7, 4, N'Chất liệu da lộn kết hợp lưới thoáng mát, đường may tỉ mỉ sắc nét. Nhân viên tư vấn chọn size rất nhiệt tình.', NULL, NULL, NULL, 1, DATEADD(day, -5, GETDATE())),

-- Sản phẩm 4: Giày Đi Học Biti''s Hunter Street (SP-DF20E28B)
(4, 4, 4, 5, N'Hàng Biti''s Việt Nam chất lượng đỉnh cao, đi học đi chơi đều tiện. Giá cả quá hợp lý so với chất lượng!', N'["/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png"]', N'Cảm ơn bạn đã luôn ủng hộ hàng Việt Nam chất lượng cao tại GOFIT Store!', DATEADD(hour, -15, GETDATE()), 1, DATEADD(day, -7, GETDATE())),

(4, 5, 9, 5, N'Đế cao su êm ái chống trơn trượt tốt, vải canvas dày dặn nhưng không hề cứng chân. Đã mua đôi thứ 2 tại shop.', NULL, N'GOFIT cảm ơn anh Hoàng rất nhiều vì đã luôn đồng hành cùng shop ạ!', DATEADD(hour, -9, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

(4, 6, 17, 4, N'Form dáng vừa vặn, màu sắc trung tính dễ mix đồ. Giao hàng nhanh đóng gói cẩn thận.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 5: Giày Chạy Bộ Nike Structure 26 (SP-AC371703)
(5, 5, NULL, 5, N'Độ ổn định cao cho người chạy tiếp đất lệch trong. Đệm êm, nâng đỡ vòm chân rất chuẩn xác.', N'["/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua08.png"]', N'Cảm ơn quý khách! Dòng Structure 26 chuyên hỗ trợ ổn định cổ chân rất được ưa chuộng tại GOFIT ạ.', DATEADD(hour, -20, GETDATE()), 1, DATEADD(day, -10, GETDATE())),

(5, 6, NULL, 4, N'Giày chạy bộ êm ái, bọc gót chắc chắn. Đi bộ nhiều cũng không thấy mỏi bàn chân.', NULL, NULL, NULL, 1, DATEADD(day, -7, GETDATE())),

-- Sản phẩm 6: Giày Chạy Địa Hình Nike ACG Pegasus Trail (SP-13E37616)
(6, 7, NULL, 5, N'Dòng ACG chống nước nhẹ tốt, đế gai bám đất bám đá xuất sắc. Màu sắc rêu đất nhìn cực ngầu!', N'["/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua10.png"]', N'Cảm ơn bạn! Mẫu Nike ACG luôn là chân ái của các tín đồ trekking và chạy địa hình ạ.', DATEADD(hour, -14, GETDATE()), 1, DATEADD(day, -8, GETDATE())),

(6, 4, NULL, 5, N'Đệm React êm ái vượt trội, đi trời mưa không lo trơn trượt. Đáng đồng tiền bát gạo.', NULL, NULL, NULL, 1, DATEADD(day, -4, GETDATE())),

-- Sản phẩm 7: Giày Chạy Địa Hình Salomon Speedcross 6 (SP-C4D720EE)
(7, 4, NULL, 5, N'Vua chạy địa hình là đây! Gai đế sâu bám bùn đất cực đỉnh, hệ thống dây Quicklace tiện lợi không sợ tuột.', N'["/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua26.png"]', N'Salomon Speedcross 6 luôn là sự lựa chọn hàng đầu cho các giải chạy địa hình. Cảm ơn anh đã tin chọn GOFIT!', DATEADD(hour, -11, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

(7, 5, NULL, 4, N'Ôm chân khít khao, hỗ trợ mắt cá chân tuyệt vời. Ai chân bè nên cân nhắc tăng size nhé.', NULL, NULL, NULL, 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 8: Giày Tập Luyện Nike Free Metcon 7 (SP-FD1C4E17)
(8, 6, NULL, 5, N'Mẫu giày tập gym, cardio, squat đỉnh nhất từng dùng. Phần gót rộng giữ thăng bằng tốt, mũi chân linh hoạt.', N'["/thuGiayModelGeminiAI/thuGiay09/tong01/ketQua09.png"]', N'GOFIT cảm ơn bạn! Free Metcon kết hợp hoàn hảo giữa độ ổn định nâng tạ và độ linh hoạt khi chạy ngắn ạ.', DATEADD(hour, -8, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

(8, 7, NULL, 5, N'Đế bám sàn tập cực tốt, thiết kế dây khóa hông giữ chặt bàn chân khi đổi hướng đột ngột.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 9: Giày Tập Luyện Reebok Nano X (SP-F49D5B59)
(9, 4, NULL, 5, N'Dòng Nano của Reebok chuyên cho Crossfit và Gym. Đế phẳng, mũi giày rộng cho ngón chân xòe tự nhiên khi deadlift.', N'["/thuGiayModelGeminiAI/thuGiay22/tong01/ketQua22.png"]', N'Cảm ơn anh Khiêm! Reebok Nano X luôn là biểu tượng trong phòng gym ạ.', DATEADD(hour, -7, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

(9, 5, NULL, 4, N'Vải dệt Flexweave bền bỉ chịu ma sát tốt, tập tạ nặng rất đầm chân.', NULL, NULL, NULL, 1, DATEADD(day, -1, GETDATE())),

-- Sản phẩm 10: Giày Chạy Bộ Reebok Floatride Energy (SP-2453288D)
(10, 6, NULL, 5, N'Đệm bọt Floatride nảy và êm ngang ngửa Boost nhưng trọng lượng nhẹ hơn nhiều. Giá rất hời!', N'["/thuGiayModelGeminiAI/thuGiay08/tong01/ketQua08.png"]', N'Cảm ơn chị Phương! Floatride Energy luôn được đánh giá là đôi giày chạy bộ đáng mua nhất phân khúc tầm trung ạ.', DATEADD(hour, -16, GETDATE()), 1, DATEADD(day, -9, GETDATE())),

-- Sản phẩm 11: Giày Chạy Bộ Salomon Aero Glide 2 (SP-1FAB77A9)
(11, 7, NULL, 5, N'Đế dày max cushion siêu êm ái, chạy 10km về chân vẫn không bị ê mỏi. Upper siêu thoáng.', N'["/thuGiayModelGeminiAI/thuGiay04/tong01/ketQua04.png"]', N'Cảm ơn bạn đã phản hồi! Aero Glide 2 sinh ra để bảo vệ tối đa khớp gối khi chạy cự ly dài đấy ạ.', DATEADD(hour, -10, GETDATE()), 1, DATEADD(day, -6, GETDATE())),

-- Sản phẩm 12: Giày Hiking Adidas Terrex Freehiker GORE-TEX (SP-3AFBDF31)
(12, 4, NULL, 5, N'Leo núi Ba Vì và Tà Xùa về giày vẫn như mới. Lớp chống nước Gore-tex lội suối vô tư, đệm Boost đi êm ru.', N'["/thuGiayModelGeminiAI/thuGiay10/tong01/ketQua10.png"]', N'GOFIT chúc anh có thêm nhiều chuyến trekking thú vị và an toàn cùng Terrex Freehiker nhé!', DATEADD(hour, -12, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

(12, 5, NULL, 4, N'Cổ giày ôm sát chống cát sỏi lọt vào. Giày cách nhiệt và chống ẩm rất tốt.', NULL, NULL, NULL, 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 13: Giày Địa Hình Reebok Trail Outdoor (SP-5B22B0E6)
(13, 6, NULL, 5, N'Đế gai cao su bền bỉ, phong cách outdoor bụi bặm phối đồ gorpcore cực đẹp.', N'["/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua26.png"]', N'Cảm ơn bạn! Phong cách Gorpcore đang cực hot và mẫu này đáp ứng hoàn hảo cả về thẩm mỹ lẫn công năng ạ.', DATEADD(hour, -8, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

-- Sản phẩm 14: Giày Tập Luyện Biti''s Hunter Training (SP-2FE9CA51)
(14, 7, NULL, 5, N'Biti''s làm giày tập ngày càng tốt. Đế bám sàn, trọng lượng nhẹ, giá học sinh sinh viên.', N'["/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png"]', N'Cảm ơn bạn đã ủng hộ sản phẩm Việt Nam tại GOFIT ạ!', DATEADD(hour, -5, GETDATE()), 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 15: Giày Bóng Rổ Nike Giannis Freak 8 EP (SP-BC5337CF)
(15, 4, NULL, 5, N'Độ bám sân gỗ và sân bê tông cực bén, dừng đột ngột và bứt tốc không bị trượt. Đệm Zoom Air nảy.', N'["/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua07.png"]', N'Cảm ơn bạn! Bản EP đế cao su XDR siêu bền cho sân ngoài trời Việt Nam luôn là lựa chọn số 1 ạ.', DATEADD(hour, -9, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

-- Sản phẩm 16: Giày Chạy Bộ Biti''s Hunter Running (SP-C6085C0C)
(16, 5, NULL, 4, N'Giày chạy nhẹ nhàng, thiết kế bắt mắt. Phù hợp chạy cự ly 5km - 10km hàng ngày.', NULL, N'GOFIT cảm ơn đóng góp quý báu của anh Hoàng ạ!', DATEADD(hour, -4, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 17: Giày Bóng Rổ Adidas Jabbar Hi (SP-ACAEE098)
(17, 6, NULL, 5, N'Huyền thoại Kareem Abdul-Jabbar tái sinh! Cổ cao bảo vệ mắt cá chân, da thật cao cấp sờ rất đã tay.', N'["/thuGiayModelGeminiAI/thuGiay03/tong01/ketQua03.png"]', N'Cảm ơn bạn! Đôi này mang giá trị sưu tầm văn hóa bóng rổ rất lớn của Adidas đấy ạ.', DATEADD(hour, -14, GETDATE()), 1, DATEADD(day, -7, GETDATE())),

-- Sản phẩm 18: Giày Bóng Rổ Reebok Basketball (SP-81905CF4)
(18, 7, NULL, 5, N'Cảm giác ôm chân đầm, bảo vệ tiếp đất an toàn cho các pha tranh chấp trên không.', N'["/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua07.png"]', N'Cảm ơn bạn đã tin chọn GOFIT Store!', DATEADD(hour, -6, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 19: Giày Bóng Rổ Puma Hali-1 Low (SP-8509874C)
(19, 4, NULL, 5, N'Mẫu Puma bóng rổ mới nhất với đệm Nitro Foam nhẹ và đàn hồi. Cắt bóng linh hoạt.', N'["/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua14.png"]', N'Cảm ơn anh Khiêm! Nitro Foam của Puma đang làm mưa làm gió trong làng bóng rổ hiện nay ạ.', DATEADD(hour, -11, GETDATE()), 1, DATEADD(day, -6, GETDATE())),

-- Sản phẩm 20: Giày Chạy Địa Hình Puma Flare Pro (SP-4C7A8355)
(20, 5, NULL, 4, N'Đế PumaGrip chống trượt tuyệt hảo trên mọi bề mặt trơn ướt. Rất hài lòng.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 21: Giày Sneaker Adidas Japan Forum (SP-4D21A471)
(21, 6, NULL, 5, N'Quá đẹp cho một đôi sneaker vintage! Da mềm, quai dán tạo điểm nhấn cổ điển cá tính.', N'["/thuGiayModelGeminiAI/thuGiay02/tong01/anhKetQua02.png"]', N'Cảm ơn chị Phương! Dòng Forum của Adidas luôn đứng đầu danh sách bán chạy về độ thời thượng ạ.', DATEADD(hour, -13, GETDATE()), 1, DATEADD(day, -7, GETDATE())),

-- Sản phẩm 22: Giày Sneaker Nike Air Force 1 '07 (SP-A53F68B6)
(22, 7, NULL, 5, N'Đôi giày quốc dân không thể thiếu trong tủ đồ. Đi êm, tôn dáng, phối với quần ống suông siêu đẹp.', N'["/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua14.png"]', N'Cảm ơn bạn! AF1 luôn là item huyền thoại trường tồn với thời gian ạ.', DATEADD(hour, -7, GETDATE()), 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 23: Giày Slip-On Biti''s Hunter Street Black (SP-FFFA0100)
(23, 4, NULL, 5, N'Tiện lợi xỏ chân là đi ngay, không mất công buộc dây. Đế êm đi bộ nguyên ngày làm việc thoải mái.', N'["/thuGiayModelGeminiAI/thuGiay07/tong01/ketQua07.png"]', N'Cảm ơn anh Khiêm đã yêu thích sự tiện dụng của dòng Slip-On Biti''s Hunter ạ!', DATEADD(hour, -9, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

-- Sản phẩm 24: Giày Sneaker Biti''s Hunter Street Red Accent (SP-905204DC)
(24, 5, NULL, 5, N'Chi tiết điểm nhấn đỏ tinh tế, chất vải thoáng khí, đế đệm thế hệ mới êm hơn nhiều so với bản cũ.', N'["/thuGiayModelGeminiAI/thuGiay02/tong01/anhKetQua02.png"]', N'Cảm ơn bạn đã tiếp tục ủng hộ các phiên bản mới của Biti''s tại GOFIT!', DATEADD(hour, -15, GETDATE()), 1, DATEADD(day, -8, GETDATE())),

-- Sản phẩm 25: Giày Sneaker Reebok Classic Leather (SP-531E14DB)
(25, 6, NULL, 5, N'Da thật mềm mịn, thiết kế tối giản thanh lịch không bao giờ lỗi mốt. Dễ lau chùi bảo quản.', N'["/thuGiayModelGeminiAI/thuGiay21/tong01/giay21.webp"]', N'Cảm ơn bạn! Classic Leather là di sản bất hủ của Reebok trong suốt nhiều thập kỷ qua ạ.', DATEADD(hour, -10, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

-- Sản phẩm 26: Giày Sneaker Salomon Vanilla Ice (SP-8B4FB071)
(26, 7, NULL, 5, N'Phối màu Vanilla Ice siêu sang chảnh! Lên chân cực kỳ nổi bật và thanh thoát.', N'["/thuGiayModelGeminiAI/thuGiay25/tong01/giay25.webp"]', N'Cảm ơn quý khách! Phiên bản màu Vanilla Ice này số lượng có hạn và đang rất được săn đón ạ.', DATEADD(hour, -8, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

(26, 4, NULL, 4, N'Giày đẹp nhẹ, đệm lót OrthoLite thoáng khí khử mùi tốt. Giao hàng nhanh đóng gói cẩn thận.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 27: Giày Slip-On Biti''s Hunter Street White (SP-4CE7A2BF)
(27, 5, NULL, 5, N'Màu trắng tinh tế, phong cách tối giản thanh lịch. Rất êm chân khi đi dạo phố hay làm việc.', N'["/thuGiayModelGeminiAI/thuGiay27/tong01/ketQua27.png"]', N'Cảm ơn bạn đã lựa chọn mẫu Slip-On White tinh tế của GOFIT Store ạ!', DATEADD(hour, -12, GETDATE()), 1, DATEADD(day, -6, GETDATE())),

(27, 6, NULL, 5, N'Xỏ chân nhanh chóng, không bị cọ xát gót chân. Rất ưng ý.', NULL, NULL, NULL, 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 28: Giày Chạy Địa Hình Salomon Speedcross 6 Pro (SP-F8F35D4F)
(28, 7, NULL, 5, N'Bản Pro nâng cấp hệ thống bám đường và khung Sensifit ôm trọn bàn chân. Chạy địa hình dốc đứng rất vững chãi!', N'["/thuGiayModelGeminiAI/thuGiay26/tong01/ketQua26.png"]', N'Cảm ơn bạn! Phiên bản Speedcross 6 Pro được tối ưu hóa cho các vận động viên chuyên nghiệp ạ.', DATEADD(hour, -9, GETDATE()), 1, DATEADD(day, -4, GETDATE())),

(28, 4, NULL, 4, N'Chất liệu vải chống rách Ripstop cực bền. Gai đế cao su Contagrip bám siêu chắc.', NULL, NULL, NULL, 1, DATEADD(day, -2, GETDATE())),

-- Sản phẩm 29: Giày Tập Gym Puma PWR-NITRO SQD 2 (SP-A8CA1207)
(29, 5, NULL, 5, N'Công nghệ đệm Nitro SQD hai mật độ hỗ trợ squat và deadlift cực vững. Thiết kế hầm hố hiện đại.', N'["/thuGiayModelGeminiAI/thuGiay14/tong01/ketQua14.png"]', N'Puma PWR-NITRO SQD 2 là vũ khí đắc lực cho những buổi tập chân nặng. Cảm ơn anh đã tin dùng sản phẩm của GOFIT!', DATEADD(hour, -14, GETDATE()), 1, DATEADD(day, -7, GETDATE())),

(29, 6, NULL, 5, N'Phần hông giày có lớp bọc cao su hỗ trợ leo dây và chống mài mòn hoàn hảo. Đáng tiền!', NULL, NULL, NULL, 1, DATEADD(day, -3, GETDATE())),

-- Sản phẩm 30: Giày Tập Gym Adidas Dropset Control (SP-CFE01423)
(30, 7, NULL, 5, N'Độ ổn định tuyệt vời khi nâng tạ nặng. Đế phẳng gót cứng tạo cảm giác tiếp đất rất an toàn và chắc chắn.', N'["/thuGiayModelGeminiAI/thuGiay05/tong01/ketQua05.png"]', N'Cảm ơn quý khách! Dropset Control được Adidas thiết kế riêng cho các bài tập strength training đấy ạ.', DATEADD(hour, -11, GETDATE()), 1, DATEADD(day, -5, GETDATE())),

(30, 4, NULL, 4, N'Giày tập rất tốt, thoáng khí, ôm chân vừa vặn. Shop tư vấn nhiệt tình, đóng gói hộp 2 lớp đẹp mắt.', NULL, N'GOFIT rất cảm ơn lời khen và sự ủng hộ của anh Khiêm ạ!', DATEADD(hour, -3, GETDATE()), 1, DATEADD(day, -1, GETDATE()));
