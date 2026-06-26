-- ============================================================================
-- DATABASE: HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ BÁN GIÀY TITANIUM
-- MÔ TẢ: Hỗ trợ thuộc tính tĩnh (size, màu, đế giày, chất liệu, cổ giày), đợt giảm giá, 
--        tích hợp Chat AI, đổi trả, xuất-nhập kho, giỏ hàng, hóa đơn tài chính độc lập.
-- ============================================================================

CREATE DATABASE DB_Web_Viet;
GO
USE DB_Web_Viet;
GO

-------------------------------------------------------------------------------
-- I. QUẢN LÝ DANH TÍNH, VAI TRÒ & BẢO MẬT (IAM)
-------------------------------------------------------------------------------

-- Bảng định nghĩa các nhóm vai trò (Vd: ROLE_ADMIN, ROLE_STAFF, ROLE_CUSTOMER)
CREATE TABLE vai_tro (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_vai_tro VARCHAR(50) UNIQUE NOT NULL, -- Tên vai trò (Vd: 'ROLE_ADMIN')
    mo_ta NVARCHAR(255)                      -- Mô tả vai trò
);

-- Bảng lưu trữ thông tin người dùng (Cả nhân viên và khách hàng)
CREATE TABLE nguoi_dung (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ten_dang_nhap VARCHAR(50) UNIQUE NOT NULL, -- Tên đăng nhập
    mat_khau VARCHAR(255) NOT NULL,            -- Mật khẩu đã mã hóa (Bcrypt)
    email VARCHAR(100) UNIQUE NOT NULL,
    ho_ten NVARCHAR(100),                      -- Họ tên đầy đủ
    so_dien_thoai VARCHAR(20),
    anh_dai_dien VARCHAR(500),
    id_vai_tro INT NOT NULL FOREIGN KEY REFERENCES vai_tro(id), -- Vai trò của người dùng (Không được NULL)
    diem_tich_luy INT DEFAULT 0,               -- Điểm tích lũy (Dành cho khách hàng)
    hang_thanh_vien VARCHAR(20) DEFAULT 'BRONZE', -- Hạng thành viên (Bronze, Silver, Gold...)
    trang_thai_hoat_dong BIT DEFAULT 1,        -- Trạng thái tài khoản (1: Đang hoạt động)
    so_lan_dang_nhap_sai INT DEFAULT 0,        -- Số lần đăng nhập sai (Để chống Brute-force)
    khoa_den_thoi_gian DATETIME NULL,          -- Thời gian khóa tài khoản đến khi nào
    ngay_tao DATETIME DEFAULT GETDATE(),
    phien_ban INT DEFAULT 0                    -- Dùng cho Optimistic Locking (Tránh xung đột dữ liệu)
);

-- Bảng lưu Refresh Token để duy trì phiên đăng nhập an toàn (JWT)
CREATE TABLE token_lam_moi (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Bắt buộc phải có người dùng
    chuoi_token VARCHAR(500) UNIQUE NOT NULL,
    ngay_het_han DATETIME NOT NULL,            -- Ngày hết hạn của Token
    da_thu_hoi BIT DEFAULT 0                   -- Token đã bị thu hồi hay chưa
);

-- Sổ địa chỉ của người dùng (Khách hàng có thể có nhiều địa chỉ)
CREATE TABLE dia_chi_nguoi_dung (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Bắt buộc thuộc về người dùng
    ten_nguoi_nhan NVARCHAR(100),              -- Tên người nhận hàng
    sdt_nguoi_nhan VARCHAR(20),                -- SĐT người nhận
    id_tinh_thanh INT,                         -- Mã Tỉnh/Thành phố (Theo chuẩn vận chuyển)
    id_quan_huyen INT,                         -- Mã Quận/Huyện
    ma_phuong_xa VARCHAR(20),                  -- Mã Phường/Xã
    dia_chi_chi_tiet NVARCHAR(500),            -- Số nhà, tên đường chi tiết
    la_mac_dinh BIT DEFAULT 0                  -- Có phải địa chỉ mặc định không
);

-------------------------------------------------------------------------------
-- II. QUẢN LÝ THÔNG TIN SẢN PHẨM (PIM)
-------------------------------------------------------------------------------

-- Bảng lưu thông tin thương hiệu giày (Vd: Nike, Adidas, Biti's)
CREATE TABLE thuong_hieu (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ten_thuong_hieu NVARCHAR(100) NOT NULL,
    xuat_xu NVARCHAR(100),                     -- Xuất xứ thương hiệu
    mo_ta NVARCHAR(MAX)
);

-- Bảng phân loại sản phẩm (Vd: Giày chạy bộ, Giày bóng rổ, Giày lười)
CREATE TABLE danh_muc (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_danh_muc_cha BIGINT NULL FOREIGN KEY REFERENCES danh_muc(id), -- Hỗ trợ danh mục đa cấp
    ten_danh_muc NVARCHAR(100) NOT NULL,
    duong_dan_tinh VARCHAR(100) UNIQUE         -- Đường dẫn thân thiện (Vd: 'giay-chay-bo')
);

-- Bảng lưu trữ loại đế giày (Thuộc tính giày chuyên biệt)
CREATE TABLE de_giay (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_de_giay NVARCHAR(100) NOT NULL         -- Vd: Đế Cao su, Đế Carbon, Đế Phylon, Đế TPU...
);

-- Bảng lưu trữ chất liệu giày (Thuộc tính giày chuyên biệt)
CREATE TABLE chat_lieu (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_chat_lieu NVARCHAR(100) NOT NULL       -- Vd: Da thật, Vải lưới (Mesh), Canvas, Da lộn (Suede)...
);

-- Bảng lưu trữ loại cổ giày (Thuộc tính giày chuyên biệt)
CREATE TABLE co_giay (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_co_giay NVARCHAR(100) NOT NULL         -- Vd: Cổ thấp (Low-top), Cổ trung (Mid-top), Cổ cao (High-top)...
);

-- Bảng thông tin sản phẩm chính
CREATE TABLE san_pham (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_thuong_hieu BIGINT NOT NULL FOREIGN KEY REFERENCES thuong_hieu(id), -- Thương hiệu bắt buộc
    id_danh_muc BIGINT NOT NULL FOREIGN KEY REFERENCES danh_muc(id),     -- Danh mục bắt buộc
    id_de_giay INT NOT NULL FOREIGN KEY REFERENCES de_giay(id),          -- Loại đế giày bắt buộc
    id_chat_lieu INT NOT NULL FOREIGN KEY REFERENCES chat_lieu(id),      -- Chất liệu bắt buộc
    id_co_giay INT NOT NULL FOREIGN KEY REFERENCES co_giay(id),          -- Thiết kế cổ giày bắt buộc
    ten_san_pham NVARCHAR(255) NOT NULL,       -- Tên giày
    duong_dan_tinh VARCHAR(255) UNIQUE,        -- Slug chuẩn SEO
    mo_ta_chi_tiet NVARCHAR(MAX),              -- Mô tả chi tiết sản phẩm
    khoi_luong_gram INT DEFAULT 500,           -- Cân nặng (Để tính phí vận chuyển)
    tieu_de_seo NVARCHAR(255),                 -- Tiêu đề SEO
    mo_ta_seo NVARCHAR(500),                   -- Mô tả SEO
    trang_thai TINYINT DEFAULT 1,              -- Trạng thái (1: Đang bán, 0: Tạm ẩn)
    phien_ban INT DEFAULT 0
);

-- Bảng lưu trữ kích cỡ giày tĩnh (Vd: 38, 39, 40, 41, 42)
CREATE TABLE kich_co (
    id INT PRIMARY KEY IDENTITY(1,1),
    gia_tri INT NOT NULL                       -- Giá trị size
);

-- Bảng lưu trữ màu sắc giày tĩnh (Vd: Đỏ, Đen, Trắng)
CREATE TABLE mau_sac (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_mau NVARCHAR(50) NOT NULL,             -- Tên hiển thị của màu
    ma_hex VARCHAR(10)                         -- Mã màu dạng HEX dùng để hiển thị UI ở FE
);

-- Bảng lưu chi tiết sản phẩm (Vd: Giày Nike Air Max - Size 42 - Màu Đỏ)
CREATE TABLE san_pham_chi_tiet (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_san_pham BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham(id), -- Thuộc về sản phẩm nào
    ma_sku VARCHAR(100) UNIQUE NOT NULL,       -- Mã định danh duy nhất (Vd: NKE-AM-42-RED)
    id_kich_co INT NOT NULL FOREIGN KEY REFERENCES kich_co(id), -- Liên kết đến bảng kích cỡ tĩnh (Không được NULL)
    id_mau_sac INT NOT NULL FOREIGN KEY REFERENCES mau_sac(id), -- Liên kết đến bảng màu sắc tĩnh (Không được NULL)
    gia_ban DECIMAL(18,2) NOT NULL,            -- Giá bán hiện tại
    gia_niem_yet DECIMAL(18,2),                -- Giá cũ (Dùng để hiển thị gạch chéo giảm giá)
    so_luong_ton INT DEFAULT 0 CHECK (so_luong_ton >= 0), -- Số lượng tồn kho thực tế (Chống bán âm hàng)
    so_luong_tam_giu INT DEFAULT 0 CHECK (so_luong_tam_giu >= 0), -- Số lượng tạm giữ kho
    muc_ton_kho_toi_thieu INT DEFAULT 5,       -- Ngưỡng báo động sắp hết hàng
    phien_ban INT DEFAULT 0
);

-- Bảng lưu hình ảnh của sản phẩm
CREATE TABLE hinh_anh_san_pham (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_san_pham BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham(id), -- Phải thuộc về 1 sản phẩm
    duong_dan_anh VARCHAR(500) NOT NULL,
    la_anh_chinh BIT DEFAULT 0,                -- Có phải ảnh đại diện chính không
    thu_tu_hien_thi INT                        -- Thứ tự hiển thị ảnh
);

-- Bảng lưu đợt giảm giá (Các chương trình khuyến mãi theo thời gian)
CREATE TABLE dot_giam_gia (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ten_dot_giam_gia NVARCHAR(150) NOT NULL,   -- Vd: Khuyến mãi Hè 2026, Black Friday...
    ngay_bat_dau DATETIME NOT NULL,
    ngay_ket_thuc DATETIME NOT NULL,
    gia_tri_giam DECIMAL(18,2) NOT NULL,       -- Giá trị giảm giá trực tiếp
    loai_giam_gia VARCHAR(20) NOT NULL CHECK (loai_giam_gia IN ('PHAN_TRAM', 'SO_TIEN')), -- Phần trăm (%) hoặc Số tiền cụ thể
    trang_thai BIT DEFAULT 1,                  -- Trạng thái kích hoạt (1: Đang chạy, 0: Tạm ngưng)
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Chi tiết đợt giảm giá (Áp dụng đợt giảm giá cho những biến thể sản phẩm cụ thể)
CREATE TABLE chi_tiet_dot_giam_gia (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_dot_giam_gia BIGINT NOT NULL FOREIGN KEY REFERENCES dot_giam_gia(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    UNIQUE (id_dot_giam_gia, id_san_pham_chi_tiet) -- Tránh trùng lặp biến thể trong cùng một đợt giảm giá
);

-------------------------------------------------------------------------------
-- III. CHUỒI CUNG ỨNG - NHẬP HÀNG (SCM - GOODS RECEIPT)
-------------------------------------------------------------------------------

-- Bảng thông tin nhà cung cấp giày
CREATE TABLE nha_cung_cap (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ten_nha_cung_cap NVARCHAR(200) NOT NULL,
    ma_nha_cung_cap VARCHAR(50) UNIQUE,        -- Mã nhà cung cấp (Vd: NIKE-VN)
    trang_thai BIT DEFAULT 1
);

-- Đơn nhập hàng (Nhập hàng từ nhà cung cấp trực tiếp về kho của cửa hàng)
CREATE TABLE don_nhap_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nha_cung_cap BIGINT NOT NULL FOREIGN KEY REFERENCES nha_cung_cap(id),
    id_nhan_vien BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Nhân viên nhập hàng
    ma_don_nhap VARCHAR(50) UNIQUE NOT NULL,   -- Mã đơn nhập hàng
    tong_tien DECIMAL(18,2),                   -- Tổng tiền nhập hàng
    trang_thai VARCHAR(50),                    -- Trạng thái (DRAFT, ORDERED, RECEIVED)
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Chi tiết các món hàng trong đơn nhập
CREATE TABLE chi_tiet_don_nhap (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_nhap BIGINT NOT NULL FOREIGN KEY REFERENCES don_nhap_hang(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    so_luong INT NOT NULL,                     -- Số lượng nhập
    gia_nhap DECIMAL(18,2) NOT NULL            -- Giá nhập thực tế (Để tính lợi nhuận)
);

-------------------------------------------------------------------------------
-- IV. QUẢN LÝ ĐƠN HÀNG, THANH TOÁN & VẬN CHUYỂN (OMS)
-------------------------------------------------------------------------------

-- Bảng quản lý phương thức thanh toán (COD, Ví Momo, Thẻ tín dụng...)
CREATE TABLE phuong_thuc_thanh_toan (
    id INT PRIMARY KEY IDENTITY(1,1),
    ten_phuong_thuc NVARCHAR(100) NOT NULL,   -- Tên phương thức (Vd: Ví điện tử MoMo, Tiền mặt)
    ma_phuong_thuc VARCHAR(50) UNIQUE NOT NULL, -- Mã giao thức (Vd: MOMO, PAYPAL, COD, CASH, BANK_TRANSFER)
    trang_thai BIT DEFAULT 1
);

-- Bảng lưu mã giảm giá (Voucher áp dụng tại bước checkout)
CREATE TABLE ma_giam_gia (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ma_code VARCHAR(50) UNIQUE NOT NULL,       -- Mã code khách nhập (Vd: GIAM50K)
    loai_giam_gia VARCHAR(20),                 -- Loại giảm (Phần trăm hoặc Số tiền cố định)
    gia_tri_giam DECIMAL(18,2),
    gia_tri_don_toi_thieu DECIMAL(18,2),       -- Giá trị đơn hàng tối thiểu để áp dụng
    gioi_han_su_dung INT,                      -- Giới hạn số lần sử dụng
    so_lan_da_dung INT DEFAULT 0,              -- Số lần đã sử dụng thực tế
    ngay_het_han DATETIME                      -- Ngày hết hạn mã
);

-- Bảng thông tin đơn hàng chính (Quản lý trạng thái giao nhận và tiến độ đặt hàng)
CREATE TABLE don_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Cho phép NULL nếu khách mua tại quầy không cần tài khoản
    ma_don_hang VARCHAR(50) UNIQUE NOT NULL,   -- Mã đơn hàng (Dùng để tra cứu)
    don_vi_van_chuyen NVARCHAR(100) NULL,      -- Tên đối tác vận chuyển từ API (Vd: Giao Hàng Nhanh, Viettel Post)
    id_ma_giam_gia BIGINT NULL FOREIGN KEY REFERENCES ma_giam_gia(id), -- Cho phép NULL nếu không áp dụng voucher
    
    -- Thông tin giao nhận lưu trực tiếp để giữ lịch sử khi địa chỉ người dùng thay đổi
    ten_nguoi_nhan NVARCHAR(100) NULL,         -- Tên người nhận hàng (có thể NULL khi mua tại quầy)
    sdt_nguoi_nhan VARCHAR(20) NULL,           -- SĐT người nhận
    dia_chi_nguoi_nhan NVARCHAR(500) NULL,     -- Địa chỉ giao hàng chi tiết

    ma_van_don VARCHAR(100) NULL,              -- Mã vận đơn được trả về từ đơn vị vận chuyển (GHN, GHTK...) để tra cứu hành trình

    loai_hoa_don VARCHAR(50) NOT NULL DEFAULT 'ONLINE', -- Loại hóa đơn ('ONLINE' hoặc 'TAI_QUAY')
    
    tong_tien_hang DECIMAL(18,2) NOT NULL,     -- Tiền hàng tạm tính
    phi_van_chuyen DECIMAL(18,2) DEFAULT 0,    -- Phí vận chuyển
    so_tien_giam DECIMAL(18,2) DEFAULT 0,      -- Số tiền được giảm giá
    tong_tien_thanh_toan DECIMAL(18,2) NOT NULL, -- Tổng tiền khách phải trả cuối cùng
    id_phuong_thuc_thanh_toan INT NOT NULL FOREIGN KEY REFERENCES phuong_thuc_thanh_toan(id), -- Phương thức thanh toán (Khóa ngoại)
    trang_thai_thanh_toan VARCHAR(50),         -- Trạng thái (PENDING, PAID, FAILED)
    trang_thai_don_hang VARCHAR(50),           -- Trạng thái (PENDING, SHIPPING, COMPLETED, CANCELLED...)
    ngay_thanh_toan DATETIME,                  -- Thời điểm thanh toán thành công
    ngay_hoan_thanh DATETIME,                  -- Thời điểm hoàn tất đơn hàng
    ngay_tao DATETIME DEFAULT GETDATE(),
    phien_ban INT DEFAULT 0
);

-- Chi tiết các sản phẩm trong đơn hàng
CREATE TABLE chi_tiet_don_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_hang BIGINT NOT NULL FOREIGN KEY REFERENCES don_hang(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    so_luong INT NOT NULL,                     -- Số lượng mua
    gia_ban DECIMAL(18,2) NOT NULL             -- Giá bán tại thời điểm mua (Tránh bị đổi giá sau này)
);

-- Bảng Hóa đơn (Chứng từ tài chính xuất khi khách hoàn thành thanh toán - Bán online và POS tại quầy)
CREATE TABLE hoa_don (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ma_hoa_don VARCHAR(50) UNIQUE NOT NULL,      -- Mã hóa đơn tài chính (Vd: HD-2026-0001)
    id_don_hang BIGINT NULL FOREIGN KEY REFERENCES don_hang(id), -- Liên kết đến đơn hàng gốc (NULL nếu bán tại quầy không qua đặt hàng)
    id_nguoi_dung BIGINT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Khách hàng (NULL nếu khách vãng lai mua tại POS)
    id_nhan_vien BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Nhân viên (thu ngân) thực hiện lập hóa đơn
    id_phuong_thuc_thanh_toan INT NOT NULL FOREIGN KEY REFERENCES phuong_thuc_thanh_toan(id), -- Phương thức thanh toán
    
    tong_tien_hang DECIMAL(18,2) NOT NULL,       -- Tiền hàng trước giảm giá
    so_tien_giam DECIMAL(18,2) DEFAULT 0,        -- Số tiền được khấu trừ
    phi_van_chuyen DECIMAL(18,2) DEFAULT 0,      -- Phí vận chuyển (chỉ áp dụng nếu giao hàng từ quầy)
    tong_tien_thanh_toan DECIMAL(18,2) NOT NULL, -- Số tiền thực tế khách đã trả cho hóa đơn này
    
    ngay_tao DATETIME DEFAULT GETDATE(),
    trang_thai VARCHAR(50) NOT NULL DEFAULT 'DA_THANH_TOAN', -- Trạng thái hóa đơn (DA_THANH_TOAN, HUY)
    ghi_chu NVARCHAR(500)
);

-- Chi tiết các món hàng được xuất trên hóa đơn (Hóa đơn tài chính)
CREATE TABLE chi_tiet_hoa_don (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_hoa_don BIGINT NOT NULL FOREIGN KEY REFERENCES hoa_don(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    so_luong INT NOT NULL CHECK (so_luong > 0),
    gia_ban DECIMAL(18,2) NOT NULL               -- Giá bán thực tế in trên hóa đơn
);

-- Bảng lưu vết lịch sử thay đổi trạng thái đơn hàng (Tracking)
CREATE TABLE lich_su_trang_thai_don (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_hang BIGINT NOT NULL FOREIGN KEY REFERENCES don_hang(id),
    trang_thai VARCHAR(50),                    -- Trạng thái mới (Vd: 'SHIPPING')
    ghi_chu NVARCHAR(500),                     -- Ghi chú cho khách hàng hoặc nhân viên
    nguoi_cap_nhat BIGINT,                     -- Người cập nhật trạng thái
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Nhật ký thanh toán (Lưu log từ các cổng thanh toán Momo, ZaloPay...)
CREATE TABLE thanh_toan (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_hang BIGINT NOT NULL FOREIGN KEY REFERENCES don_hang(id),
    ma_giao_dich VARCHAR(100),                 -- Mã giao dịch của đối tác (Vd: Mã MoMo)
    so_tien DECIMAL(18,2),
    nha_cung_cap VARCHAR(50),                  -- Nhà cung cấp (MOMO, PAYPAL, BANK...)
    phan_hoi_goc NVARCHAR(MAX),                -- Lưu toàn bộ JSON phản hồi để đối soát khi lỗi
    trang_thai VARCHAR(50),
    ngay_tao DATETIME DEFAULT GETDATE()
);

-------------------------------------------------------------------------------
-- V. QUẢN LÝ GIỎ HÀNG (CART)
-------------------------------------------------------------------------------

-- Bảng lưu giỏ hàng của người dùng (Để đồng bộ giỏ hàng đa thiết bị)
CREATE TABLE gio_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT UNIQUE NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Mỗi người dùng có một giỏ hàng duy nhất
    ngay_tao DATETIME DEFAULT GETDATE(),
    ngay_cap_nhat DATETIME DEFAULT GETDATE()
);

-- Chi tiết sản phẩm trong giỏ hàng
CREATE TABLE chi_tiet_gio_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_gio_hang BIGINT NOT NULL FOREIGN KEY REFERENCES gio_hang(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    so_luong INT NOT NULL CHECK (so_luong > 0), -- Số lượng sản phẩm thêm vào giỏ hàng phải lớn hơn 0
    UNIQUE (id_gio_hang, id_san_pham_chi_tiet) -- Tránh trùng lặp biến thể sản phẩm trong cùng giỏ hàng
);

-------------------------------------------------------------------------------
-- VI. CHUỒI CUNG ỨNG - XUẤT HÀNG (SCM - GOODS ISSUE)
-- Lưu ý: Đặt sau phần đơn hàng vì cần tham chiếu khóa ngoại tới bảng `don_hang`
-------------------------------------------------------------------------------

-- Đơn xuất hàng (Xuất kho để đi giao hàng hoặc xuất hủy hàng lỗi, trả nhà cung cấp)
CREATE TABLE don_xuat_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    ma_don_xuat VARCHAR(50) UNIQUE NOT NULL,   -- Mã phiếu xuất kho
    id_don_hang BIGINT NULL FOREIGN KEY REFERENCES don_hang(id), -- NULL nếu xuất hủy/xuất trả nhà cung cấp không qua đơn hàng bán
    id_nhan_vien BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- Nhân viên thực hiện xuất kho
    tong_tien DECIMAL(18,2),                   -- Tổng giá trị hàng xuất
    ghi_chu NVARCHAR(500),                     -- Lý do xuất hàng (Bán hàng, xuất hủy hàng lỗi, trả NCC...)
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Chi tiết các món hàng xuất kho
CREATE TABLE chi_tiet_don_xuat (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_xuat BIGINT NOT NULL FOREIGN KEY REFERENCES don_xuat_hang(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id),
    so_luong INT NOT NULL,                     -- Số lượng xuất
    gia_xuat DECIMAL(18,2) NOT NULL            -- Giá xuất thực tế tại thời điểm xuất
);

-------------------------------------------------------------------------------
-- VII. MARKETING & TƯƠNG TÁC KHÁCH HÀNG (CRM)
-------------------------------------------------------------------------------

-- Danh sách yêu thích (Lưu lại các đôi giày khách thích xem sau)
CREATE TABLE danh_sach_yeu_thich (
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id),
    id_san_pham BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham(id),
    PRIMARY KEY (id_nguoi_dung, id_san_pham)
);

-- Đánh giá sản phẩm (Review & Rating)
CREATE TABLE danh_gia_san_pham (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_san_pham BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham(id),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id),
    id_don_hang BIGINT NOT NULL FOREIGN KEY REFERENCES don_hang(id), -- Review phải gắn với 1 đơn hàng đã mua
    diem_danh_gia TINYINT CHECK (diem_danh_gia BETWEEN 1 AND 5), -- Đánh giá từ 1 đến 5 sao
    binh_luan NVARCHAR(MAX),
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Ảnh thực tế từ người mua hàng khi đánh giá (Review rich content)
CREATE TABLE hinh_anh_danh_gia (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_danh_gia BIGINT NOT NULL FOREIGN KEY REFERENCES danh_gia_san_pham(id),
    duong_dan_anh VARCHAR(500) NOT NULL
);

-------------------------------------------------------------------------------
-- VIII. HỆ THỐNG CHAT & HỖ TRỢ KHÁCH HÀNG (TÍCH HỢP CHAT AI)
-------------------------------------------------------------------------------

-- Kênh Chat (Mỗi khách hàng có 1 kênh chat với shop)
CREATE TABLE kenh_chat (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- ID khách hàng (Bắt buộc)
    id_nhan_vien BIGINT NULL FOREIGN KEY REFERENCES nguoi_dung(id),  -- ID nhân viên đang hỗ trợ (NULL nếu là AI hỗ trợ hoặc chưa có người tiếp nhận)
    trang_thai VARCHAR(20),                                     -- Trạng thái (OPEN, CLOSED)
    ngay_tao DATETIME DEFAULT GETDATE()
);

-- Các tin nhắn trong kênh chat
CREATE TABLE tin_nhan_chat (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_kenh_chat BIGINT NOT NULL FOREIGN KEY REFERENCES kenh_chat(id),
    id_nguoi_gui BIGINT NULL FOREIGN KEY REFERENCES nguoi_dung(id), -- NULL đại diện cho tin nhắn do AI Bot gửi
    loai_nguoi_gui VARCHAR(20) NOT NULL CHECK (loai_nguoi_gui IN ('KHACH_HANG', 'NHAN_VIEN', 'AI')), -- Phân biệt vai trò người gửi
    noi_dung_tin_nhan NVARCHAR(MAX),
    ngay_gui DATETIME DEFAULT GETDATE()
);

-- Yêu cầu trả hàng (Return/Refund)
CREATE TABLE yeu_cau_tra_hang (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_don_hang BIGINT NOT NULL FOREIGN KEY REFERENCES don_hang(id),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id),
    id_san_pham_chi_tiet BIGINT NOT NULL FOREIGN KEY REFERENCES san_pham_chi_tiet(id), -- Chi tiết giày được yêu cầu trả (để lấy SKU)
    so_luong INT NOT NULL DEFAULT 1,                            -- Số lượng giày yêu cầu trả
    ly_do NVARCHAR(MAX),                                        -- Lý do trả hàng (Vd: Giày bị lỗi, nhầm size)
    trang_thai VARCHAR(50),                                     -- Trạng thái (REQUESTED, APPROVED, REFUNDED)
    ngay_tao DATETIME DEFAULT GETDATE()
);

-------------------------------------------------------------------------------
-- IX. HỆ THỐNG THÔNG BÁO (SYSTEM)
-------------------------------------------------------------------------------

-- Bảng thông báo cho người dùng (Đơn hàng mới, Khuyến mãi mới...)
CREATE TABLE thong_bao (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    id_nguoi_dung BIGINT NOT NULL FOREIGN KEY REFERENCES nguoi_dung(id),
    tieu_de NVARCHAR(255),
    noi_dung NVARCHAR(MAX),
    da_doc BIT DEFAULT 0,                                       -- Đã đọc hay chưa
    ngay_tao DATETIME DEFAULT GETDATE()
);

-------------------------------------------------------------------------------
-- X. TỐI ƯU HÓA TRUY VẤN (INDEXES)
-------------------------------------------------------------------------------
CREATE INDEX idx_ma_don_hang ON don_hang(ma_don_hang);
CREATE INDEX idx_ma_sku ON san_pham_chi_tiet(ma_sku);
CREATE INDEX idx_duong_dan_tinh_sp ON san_pham(duong_dan_tinh);