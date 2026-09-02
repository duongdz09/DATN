-- V25: Add hang_thanh_vien_ap_dung to voucher table and seed tier-exclusive vouchers
IF NOT EXISTS (
    SELECT * FROM sys.columns 
    WHERE object_id = OBJECT_ID(N'[dbo].[voucher]') 
    AND name = 'hang_thanh_vien_ap_dung'
)
BEGIN
    ALTER TABLE [dbo].[voucher]
    ADD [hang_thanh_vien_ap_dung] NVARCHAR(50) DEFAULT 'ALL';
END;
GO

-- Seed tier-exclusive vouchers if not already present
IF NOT EXISTS (SELECT 1 FROM [dbo].[voucher] WHERE [ma_voucher] = 'SILVERVIP50K')
BEGIN
    INSERT INTO [dbo].[voucher] ([ma_voucher], [ten_voucher], [loai_voucher], [gia_tri_giam], [gia_tri_giam_toi_da], [don_toi_thieu], [so_luong], [ngay_bat_dau], [ngay_ket_thuc], [trang_thai], [hang_thanh_vien_ap_dung])
    VALUES ('SILVERVIP50K', N'Ưu đãi đặc quyền Hạng Bạc (SILVER)', 1, 50000, NULL, 500000, 100, DATEADD(day, -5, GETDATE()), DATEADD(day, 90, GETDATE()), 1, 'SILVER');
END;

IF NOT EXISTS (SELECT 1 FROM [dbo].[voucher] WHERE [ma_voucher] = 'GOLDVIP100K')
BEGIN
    INSERT INTO [dbo].[voucher] ([ma_voucher], [ten_voucher], [loai_voucher], [gia_tri_giam], [gia_tri_giam_toi_da], [don_toi_thieu], [so_luong], [ngay_bat_dau], [ngay_ket_thuc], [trang_thai], [hang_thanh_vien_ap_dung])
    VALUES ('GOLDVIP100K', N'Ưu đãi đặc quyền Hạng Vàng (GOLD)', 1, 100000, NULL, 800000, 100, DATEADD(day, -5, GETDATE()), DATEADD(day, 90, GETDATE()), 1, 'GOLD');
END;

IF NOT EXISTS (SELECT 1 FROM [dbo].[voucher] WHERE [ma_voucher] = 'DIAMONDVIP200K')
BEGIN
    INSERT INTO [dbo].[voucher] ([ma_voucher], [ten_voucher], [loai_voucher], [gia_tri_giam], [gia_tri_giam_toi_da], [don_toi_thieu], [so_luong], [ngay_bat_dau], [ngay_ket_thuc], [trang_thai], [hang_thanh_vien_ap_dung])
    VALUES ('DIAMONDVIP200K', N'Đặc quyền VIP Kim Cương (DIAMOND)', 1, 200000, NULL, 1200000, 100, DATEADD(day, -5, GETDATE()), DATEADD(day, 90, GETDATE()), 1, 'DIAMOND');
END;
GO
