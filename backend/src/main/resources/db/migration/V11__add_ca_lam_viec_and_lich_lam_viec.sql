-- ==========================================
-- V11__add_ca_lam_viec_and_lich_lam_viec.sql
-- Shift Management, Shift Handover, and Work Schedule Tables
-- ==========================================

-- 1. Table ca_lam_viec
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[ca_lam_viec]') AND type in (N'U'))
BEGIN
    CREATE TABLE dbo.ca_lam_viec (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        ma_ca NVARCHAR(50) NOT NULL UNIQUE,
        id_nhan_vien BIGINT NOT NULL,
        thoi_gian_mo DATETIME2(6) NOT NULL,
        thoi_gian_dong DATETIME2(6) NULL,
        tien_dau_ca NUMERIC(38,2) NOT NULL DEFAULT 0,
        doanh_thu_tien_mat NUMERIC(38,2) NOT NULL DEFAULT 0,
        doanh_thu_chuyen_khoan NUMERIC(38,2) NOT NULL DEFAULT 0,
        tong_thu_khac NUMERIC(38,2) NOT NULL DEFAULT 0,
        tong_chi_trong_ca NUMERIC(38,2) NOT NULL DEFAULT 0,
        tien_cuoi_ca_he_thong NUMERIC(38,2) NOT NULL DEFAULT 0,
        tien_cuoi_ca_thuc_te NUMERIC(38,2) NOT NULL DEFAULT 0,
        chenh_lech NUMERIC(38,2) NOT NULL DEFAULT 0,
        ghi_chu_mo_ca NVARCHAR(500) NULL,
        ghi_chu_ban_giao NVARCHAR(500) NULL,
        trang_thai INT NOT NULL DEFAULT 1, -- 1: Đang hoạt động, 2: Đang bàn giao (Chờ xác nhận), 3: Đã hoàn thành, 4: Bị hủy
        buoc_ban_giao INT NOT NULL DEFAULT 1, -- 1: Đóng ca, 2: Bàn giao, 3: Xác nhận, 4: Hoàn thành
        id_nhan_vien_nhan_ca BIGINT NULL,
        CONSTRAINT FK_ca_lam_viec_nhan_vien FOREIGN KEY (id_nhan_vien) REFERENCES dbo.nguoi_dung(id),
        CONSTRAINT FK_ca_lam_viec_nhan_vien_nhan FOREIGN KEY (id_nhan_vien_nhan_ca) REFERENCES dbo.nguoi_dung(id)
    );
END;

-- 2. Table phieu_thu_chi_ca
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[phieu_thu_chi_ca]') AND type in (N'U'))
BEGIN
    CREATE TABLE dbo.phieu_thu_chi_ca (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        id_ca_lam_viec BIGINT NOT NULL,
        loai_giao_dich INT NOT NULL, -- 1: Thu phát sinh, 2: Chi phát sinh
        so_tien NUMERIC(38,2) NOT NULL,
        ly_do NVARCHAR(500) NOT NULL,
        ngay_tao DATETIME2(6) NOT NULL,
        nguoi_tao NVARCHAR(100) NULL,
        CONSTRAINT FK_phieu_thu_chi_ca_ca_lam_viec FOREIGN KEY (id_ca_lam_viec) REFERENCES dbo.ca_lam_viec(id)
    );
END;

-- 3. Table lich_lam_viec
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[lich_lam_viec]') AND type in (N'U'))
BEGIN
    CREATE TABLE dbo.lich_lam_viec (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        id_nhan_vien BIGINT NOT NULL,
        ngay_lam_viec DATE NOT NULL,
        loai_ca NVARCHAR(50) NOT NULL, -- 'CA_SANG', 'CA_CHIEU', 'CA_TOI', 'NGAY_NGHI'
        ten_ca NVARCHAR(100) NOT NULL,
        gio_bat_dau NVARCHAR(10) NULL,
        gio_ket_thuc NVARCHAR(10) NULL,
        so_gio NUMERIC(5,2) NOT NULL DEFAULT 0,
        ghi_chu NVARCHAR(500) NULL,
        trang_thai INT NOT NULL DEFAULT 1, -- 1: Đã phân công, 2: Hoàn thành, 3: Vắng
        CONSTRAINT FK_lich_lam_viec_nhan_vien FOREIGN KEY (id_nhan_vien) REFERENCES dbo.nguoi_dung(id)
    );
END;
