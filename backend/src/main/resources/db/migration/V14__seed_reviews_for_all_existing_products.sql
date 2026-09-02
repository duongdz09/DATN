-- Migration V14: Seed reviews dynamically for all existing products in san_pham table

INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
SELECT 
    sp.id, 
    2, 
    NULL, 
    5, 
    N'Giày đi rất êm chân, đúng size, chất lượng vượt trội. Giao hàng cực kỳ nhanh chóng và đóng gói cẩn thận!', 
    N'["https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?w=400"]', 
    N'Cảm ơn quý khách đã tin tưởng và ủng hộ GOFIT! Đừng quên theo dõi shop để cập nhật nhiều mẫu giày mới nhất nhé.', 
    DATEADD(hour, -5, GETDATE()), 
    1, 
    DATEADD(day, -1, GETDATE())
FROM san_pham sp
WHERE NOT EXISTS (SELECT 1 FROM danh_gia_san_pham dg WHERE dg.id_san_pham = sp.id);

INSERT INTO danh_gia_san_pham (id_san_pham, id_nguoi_dung, id_hoa_don, so_sao, noi_dung, hinh_anh, phan_hoi_admin, thoi_gian_phan_hoi, trang_thai, ngay_tao)
SELECT 
    sp.id, 
    3, 
    NULL, 
    4, 
    N'Kiểu dáng thời trang, lên chân chuẩn form. Nhân viên tư vấn chọn size rất nhiệt tình.', 
    NULL, 
    N'Shop cảm ơn góp ý của bạn rất nhiều ạ!', 
    DATEADD(hour, -2, GETDATE()), 
    1, 
    DATEADD(day, -3, GETDATE())
FROM san_pham sp
WHERE (SELECT COUNT(*) FROM danh_gia_san_pham dg WHERE dg.id_san_pham = sp.id) < 2;
