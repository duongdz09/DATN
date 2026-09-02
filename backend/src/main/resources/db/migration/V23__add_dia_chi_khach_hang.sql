-- =========================================================================
-- V23__add_dia_chi_khach_hang.sql
-- Thêm bảng dia_chi_khach_hang và seed dữ liệu sổ địa chỉ thực tế cho khách hàng
-- =========================================================================

IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'dia_chi_khach_hang')
BEGIN
    CREATE TABLE dia_chi_khach_hang (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        id_nguoi_dung BIGINT NOT NULL,
        ten_nguoi_nhan NVARCHAR(100) NOT NULL,
        so_dien_thoai_nhan NVARCHAR(20) NOT NULL,
        tinh_thanh_pho NVARCHAR(100),
        quan_huyen NVARCHAR(100),
        phuong_xa NVARCHAR(100),
        dia_chi_chi_tiet NVARCHAR(255),
        dia_chi_day_du NVARCHAR(500) NOT NULL,
        ten_goi_nho NVARCHAR(50) DEFAULT N'Nhà riêng',
        la_mac_dinh BIT DEFAULT 0 NOT NULL,
        ngay_tao DATETIME2(6) DEFAULT CURRENT_TIMESTAMP,
        ngay_cap_nhat DATETIME2(6),
        CONSTRAINT fk_dia_chi_nguoi_dung FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung(id) ON DELETE CASCADE
    );

    CREATE INDEX idx_dia_chi_nguoi_dung ON dia_chi_khach_hang(id_nguoi_dung);
END;

-- Seed dữ liệu địa chỉ thật cho khách hàng quyentq118 (ID = 7 nếu có, hoặc tìm theo ten_dang_nhap)
DECLARE @userIdQuyen BIGINT;
SELECT @userIdQuyen = id FROM nguoi_dung WHERE ten_dang_nhap = 'quyentq118' OR email = 'quyentq118@gmail.com';

IF @userIdQuyen IS NOT NULL AND NOT EXISTS (SELECT * FROM dia_chi_khach_hang WHERE id_nguoi_dung = @userIdQuyen)
BEGIN
    -- Địa chỉ 1: Nhà riêng (Mặc định) - Hà Nội
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdQuyen,
        N'Quyến Trần Quang',
        '0988889999',
        N'Thành phố Hà Nội',
        N'Quận Cầu Giấy',
        N'Phường Quan Hoa',
        N'Số 18, Đường Cầu Giấy',
        N'Số 18, Đường Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Thành phố Hà Nội',
        N'Nhà riêng (Mặc định)',
        1,
        CURRENT_TIMESTAMP
    );

    -- Địa chỉ 2: Văn phòng làm việc - TP. Hồ Chí Minh
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdQuyen,
        N'Quyến Trần Quang',
        '0988889999',
        N'Thành phố Hồ Chí Minh',
        N'Quận 1',
        N'Phường Bến Nghé',
        N'Tòa nhà Titanium, 235 Đồng Khởi',
        N'Tòa nhà Titanium, 235 Đồng Khởi, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh',
        N'Văn phòng làm việc',
        0,
        CURRENT_TIMESTAMP
    );

    -- Địa chỉ 3: Quê quán - Vĩnh Phúc
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdQuyen,
        N'Quyến Trần Quang',
        '0988889999',
        N'Tỉnh Vĩnh Phúc',
        N'Huyện Vĩnh Tường',
        N'Thị trấn Tứ Trưng',
        N'TDP Vĩnh Thịnh 1',
        N'TDP Vĩnh Thịnh 1, Thị trấn Tứ Trưng, Huyện Vĩnh Tường, Tỉnh Vĩnh Phúc',
        N'Quê quán',
        0,
        CURRENT_TIMESTAMP
    );
END;

-- Seed dữ liệu cho các khách hàng khác nếu có
DECLARE @userIdKhiem BIGINT;
SELECT @userIdKhiem = id FROM nguoi_dung WHERE ten_dang_nhap = 'khiemnv';
IF @userIdKhiem IS NOT NULL AND NOT EXISTS (SELECT * FROM dia_chi_khach_hang WHERE id_nguoi_dung = @userIdKhiem)
BEGIN
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdKhiem,
        N'Nguyễn Văn Khiêm',
        '0912345678',
        N'Thành phố Hà Nội',
        N'Quận Hoàn Kiếm',
        N'Phường Hàng Bài',
        N'Số 45, Phố Huế',
        N'Số 45, Phố Huế, Phường Hàng Bài, Quận Hoàn Kiếm, Thành phố Hà Nội',
        N'Nhà riêng (Mặc định)',
        1,
        CURRENT_TIMESTAMP
    );

    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdKhiem,
        N'Nguyễn Văn Khiêm',
        '0912345678',
        N'Thành phố Đà Nẵng',
        N'Quận Hải Châu',
        N'Phường Thạch Thang',
        N'Số 12 Bạch Đằng',
        N'Số 12 Bạch Đằng, Phường Thạch Thang, Quận Hải Châu, Thành phố Đà Nẵng',
        N'Chi nhánh Đà Nẵng',
        0,
        CURRENT_TIMESTAMP
    );
END;

DECLARE @userIdHoang BIGINT;
SELECT @userIdHoang = id FROM nguoi_dung WHERE ten_dang_nhap = 'hoangth';
IF @userIdHoang IS NOT NULL AND NOT EXISTS (SELECT * FROM dia_chi_khach_hang WHERE id_nguoi_dung = @userIdHoang)
BEGIN
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdHoang,
        N'Trần Huy Hoàng',
        '0987654321',
        N'Thành phố Hà Nội',
        N'Quận Cầu Giấy',
        N'Phường Quan Hoa',
        N'Số 88, Đường Cầu Giấy',
        N'Số 88, Đường Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Thành phố Hà Nội',
        N'Nhà riêng (Mặc định)',
        1,
        CURRENT_TIMESTAMP
    );
END;

DECLARE @userIdPhuong BIGINT;
SELECT @userIdPhuong = id FROM nguoi_dung WHERE ten_dang_nhap = 'phuongltt';
IF @userIdPhuong IS NOT NULL AND NOT EXISTS (SELECT * FROM dia_chi_khach_hang WHERE id_nguoi_dung = @userIdPhuong)
BEGIN
    INSERT INTO dia_chi_khach_hang (id_nguoi_dung, ten_nguoi_nhan, so_dien_thoai_nhan, tinh_thanh_pho, quan_huyen, phuong_xa, dia_chi_chi_tiet, dia_chi_day_du, ten_goi_nho, la_mac_dinh, ngay_tao)
    VALUES (
        @userIdPhuong,
        N'Lê Thị Thanh Phương',
        '0934567890',
        N'Thành phố Hồ Chí Minh',
        N'Quận 1',
        N'Phường Bến Nghé',
        N'Số 120, Đường Nguyễn Huệ',
        N'Số 120, Đường Nguyễn Huệ, Phường Bến Nghé, Quận 1, Thành phố Hồ Chí Minh',
        N'Nhà riêng (Mặc định)',
        1,
        CURRENT_TIMESTAMP
    );
END;
