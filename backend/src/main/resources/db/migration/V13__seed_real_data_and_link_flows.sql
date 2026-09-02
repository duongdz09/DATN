-- Migration V13: Seed real data for Work Schedule & Customer Completed Orders for Review Testing

-- 1. Seed Work Schedule (lich_lam_viec) for current week (August 10 - August 17, 2026) for active staff
IF EXISTS (SELECT * FROM nguoi_dung WHERE id = 1) AND NOT EXISTS (SELECT * FROM lich_lam_viec WHERE ngay_lam_viec >= '2026-08-10')
BEGIN
    -- Staff ID 1 (Admin/NV1)
    INSERT INTO lich_lam_viec (id_nhan_vien, ngay_lam_viec, loai_ca, ten_ca, gio_bat_dau, gio_ket_thuc, so_gio, ghi_chu, trang_thai)
    VALUES 
    (1, '2026-08-10', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Trực ca sáng đầu tuần', 2),
    (1, '2026-08-11', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Ca làm việc thứ 3', 2),
    (1, '2026-08-12', N'CA_CHIEU', N'Ca chiều', '13:00', '17:00', 4.00, N'Hỗ trợ kiểm kho ca chiều', 2),
    (1, '2026-08-13', N'CA_CHIEU', N'Ca chiều', '13:00', '17:00', 4.00, N'Ca chiều thứ 5', 2),
    (1, '2026-08-14', N'CA_TOI', N'Ca tối', '18:00', '22:00', 4.00, N'Phụ trách thu ngân ca tối', 2),
    (1, '2026-08-15', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Ca làm việc thứ 7', 2),
    (1, '2026-08-16', N'CA_TOI', N'Ca tối', '18:00', '22:00', 4.00, N'Trực ca tối Chủ Nhật', 1);

    -- Staff ID 2 or 3 (NV2 / NV3)
    IF EXISTS (SELECT * FROM nguoi_dung WHERE id = 2)
    BEGIN
        INSERT INTO lich_lam_viec (id_nhan_vien, ngay_lam_viec, loai_ca, ten_ca, gio_bat_dau, gio_ket_thuc, so_gio, ghi_chu, trang_thai)
        VALUES 
        (2, '2026-08-10', N'CA_CHIEU', N'Ca chiều', '13:00', '17:00', 4.00, N'Bán hàng ca chiều', 2),
        (2, '2026-08-11', N'CA_TOI', N'Ca tối', '18:00', '22:00', 4.00, N'Ca tối thứ 3', 2),
        (2, '2026-08-12', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Ca sáng thứ 4', 2),
        (2, '2026-08-13', N'NGAY_NGHI', N'Nghỉ phép', NULL, NULL, 0.00, N'Nghỉ phép cá nhân', 2),
        (2, '2026-08-14', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Ca sáng thứ 6', 2),
        (2, '2026-08-15', N'CA_CHIEU', N'Ca chiều', '13:00', '17:00', 4.00, N'Ca chiều thứ 7', 2),
        (2, '2026-08-16', N'CA_SANG', N'Ca sáng', '08:00', '12:00', 4.00, N'Ca sáng Chủ Nhật', 2);
    END;
END;

-- 2. Ensure Customer completed orders (trang_thai = 3) exist for Review Testing
IF EXISTS (SELECT * FROM nguoi_dung WHERE id IN (1, 2)) AND NOT EXISTS (SELECT * FROM hoa_don WHERE trang_thai = 3 AND ma_hoa_don LIKE 'HD-REVIEW-%')
BEGIN
    -- Order 1: Completed Order HD-REVIEW-101 for Customer (id_khach_hang = 2)
    INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, id_nhan_vien, tong_tien, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, phuong_thuc_thanh_toan, trang_thai, ngay_tao)
    VALUES ('HD-REVIEW-101', 2, 1, 2380000, N'Nguyễn Văn An', '0988123456', N'Số 123 Đường Cầu Giấy, Phường Dịch Vọng, Quận Cầu Giấy, Hà Nội | Giao Hàng Nhanh', N'Tiền mặt khi nhận hàng (COD)', 3, '2026-08-14 10:30:00');

    DECLARE @hdId1 BIGINT = SCOPE_IDENTITY();

    INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
    SELECT TOP 1 @hdId1, spct.id, 1, 2380000, 1500000
    FROM san_pham_chi_tiet spct WHERE spct.id_san_pham = 1;

    -- Order 2: Completed Order HD-REVIEW-102
    INSERT INTO hoa_don (ma_hoa_don, id_khach_hang, id_nhan_vien, tong_tien, ho_ten_nguoi_nhan, so_dien_thoai_nhan, dia_chi_giao, phuong_thuc_thanh_toan, trang_thai, ngay_tao)
    VALUES ('HD-REVIEW-102', 2, 1, 3000000, N'Trần Thị Mai', '0912345678', N'Số 45 Lê Lợi, Quận 1, TP Hồ Chí Minh | Viettel Post', N'Chuyển khoản ngân hàng (VNPAY)', 3, '2026-08-15 14:20:00');

    DECLARE @hdId2 BIGINT = SCOPE_IDENTITY();

    INSERT INTO hoa_don_chi_tiet (id_hoa_don, id_san_pham_chi_tiet, so_luong, don_gia, gia_nhap)
    SELECT TOP 1 @hdId2, spct.id, 1, 3000000, 2000000
    FROM san_pham_chi_tiet spct WHERE spct.id_san_pham = 2;
END;
