-- ==========================================
-- V1__init_schema.sql
-- Generated from Hibernate/JPA schema export to ensure 100% compatibility with Java entities.
-- ==========================================

-- 1. Create tables
CREATE TABLE chat_lieu (
    id INT IDENTITY NOT NULL,
    ten_chat_lieu NVARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE co_giay (
    id INT IDENTITY NOT NULL,
    ten_co_giay NVARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE danh_muc (
    id BIGINT IDENTITY NOT NULL,
    duong_dan_tinh NVARCHAR(100),
    ten_danh_muc NVARCHAR(100) NOT NULL,
    id_danh_muc_cha BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE de_giay (
    id INT IDENTITY NOT NULL,
    ten_de_giay NVARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE doi_tra_hang (
    id BIGINT IDENTITY NOT NULL,
    ghi_chu NVARCHAR(500),
    kieu_yeu_cau INT NOT NULL,
    ly_do NVARCHAR(500) NOT NULL,
    ma_yeu_cau NVARCHAR(50) NOT NULL,
    ngay_tao DATETIME2(6) NOT NULL,
    ngay_xu_ly DATETIME2(6),
    phi_doi_tra NUMERIC(38,2) NOT NULL,
    so_luong INT NOT NULL,
    tien_hoan_tra NUMERIC(38,2) NOT NULL,
    trang_thai INT NOT NULL,
    id_hoa_don BIGINT NOT NULL,
    id_hoa_don_chi_tiet BIGINT NOT NULL,
    id_nhan_vien BIGINT,
    id_san_pham_chi_tiet_moi BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE dot_giam_gia (
    id BIGINT IDENTITY NOT NULL,
    gia_tri_giam INT NOT NULL,
    ngay_bat_dau DATETIME2(6) NOT NULL,
    ngay_ket_thuc DATETIME2(6) NOT NULL,
    ngay_tao DATETIME2(6),
    phien_ban INT,
    ten_chien_dich NVARCHAR(100) NOT NULL,
    trang_thai INT,
    PRIMARY KEY (id)
);

CREATE TABLE dot_giam_gia_san_pham_chi_tiet (
    id_dot_giam_gia BIGINT NOT NULL,
    id_san_pham_chi_tiet BIGINT NOT NULL
);

CREATE TABLE hinh_anh_san_pham (
    id BIGINT IDENTITY NOT NULL,
    duong_dan_anh NVARCHAR(500) NOT NULL,
    la_anh_chinh BIT,
    thu_tu_hien_thi INT,
    id_mau_sac INT,
    id_san_pham BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE hoa_don (
    id BIGINT IDENTITY NOT NULL,
    dia_chi_giao NVARCHAR(500),
    ghi_chu NVARCHAR(500),
    ho_ten_nguoi_nhan NVARCHAR(150),
    ma_hoa_don NVARCHAR(50) NOT NULL,
    ngay_tao DATETIME2(6) NOT NULL,
    phuong_thuc_thanh_toan NVARCHAR(50),
    so_dien_thoai_nhan NVARCHAR(20),
    tien_giam_gia NUMERIC(38,2),
    tong_tien NUMERIC(38,2) NOT NULL,
    trang_thai INT NOT NULL,
    id_khach_hang BIGINT,
    id_nhan_vien BIGINT,
    id_voucher BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE hoa_don_chi_tiet (
    id BIGINT IDENTITY NOT NULL,
    don_gia NUMERIC(38,2) NOT NULL,
    gia_nhap NUMERIC(38,2),
    so_luong INT NOT NULL,
    id_hoa_don BIGINT NOT NULL,
    id_san_pham_chi_tiet BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE kenh_chat (
    id BIGINT IDENTITY NOT NULL,
    ngay_tao DATETIME2(6),
    trang_thai NVARCHAR(20),
    id_nguoi_dung BIGINT NOT NULL,
    id_nhan_vien BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE kich_co (
    id INT IDENTITY NOT NULL,
    gia_tri INT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE mau_sac (
    id INT IDENTITY NOT NULL,
    ma_hex NVARCHAR(10),
    ten_mau NVARCHAR(50) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE nguoi_dung (
    id BIGINT IDENTITY NOT NULL,
    anh_dai_dien NVARCHAR(500),
    diem_tich_luy INT,
    email NVARCHAR(100) NOT NULL,
    hang_thanh_vien NVARCHAR(20),
    ho_ten NVARCHAR(100),
    khoa_den_thoi_gian DATETIME2(6),
    mat_khau NVARCHAR(255) NOT NULL,
    ngay_tao DATETIME2(6),
    phien_ban INT,
    so_dien_thoai NVARCHAR(20),
    so_lan_dang_nhap_sai INT,
    ten_dang_nhap NVARCHAR(50) NOT NULL,
    trang_thai_hoat_dong BIT,
    id_vai_tro INT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE nha_cung_cap (
    id BIGINT IDENTITY NOT NULL,
    dia_chi NVARCHAR(500),
    email NVARCHAR(100),
    ma_nha_cung_cap NVARCHAR(50) NOT NULL,
    so_dien_thoai NVARCHAR(20),
    ten_nha_cung_cap NVARCHAR(150) NOT NULL,
    trang_thai INT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE phieu_nhap_kho (
    id BIGINT IDENTITY NOT NULL,
    ghi_chu NVARCHAR(500),
    ma_phieu_nhap NVARCHAR(50) NOT NULL,
    ngay_nhap DATETIME2(6) NOT NULL,
    tong_tien NUMERIC(38,2) NOT NULL,
    trang_thai INT NOT NULL,
    id_nha_cung_cap BIGINT NOT NULL,
    id_nhan_vien BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE phieu_nhap_kho_chi_tiet (
    id BIGINT IDENTITY NOT NULL,
    don_gia_nhap NUMERIC(38,2) NOT NULL,
    so_luong INT NOT NULL,
    id_phieu_nhap_kho BIGINT NOT NULL,
    id_san_pham_chi_tiet BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE san_pham (
    id BIGINT IDENTITY NOT NULL,
    duong_dan_tinh NVARCHAR(255),
    gioi_tinh NVARCHAR(20) CHECK (gioi_tinh IN ('NAM','NU','UNISEX')),
    khoi_luong_gram INT,
    ma_san_pham NVARCHAR(50),
    mo_ta_chi_tiet NVARCHAR(MAX),
    mo_ta_seo NVARCHAR(500),
    phien_ban INT,
    ten_san_pham NVARCHAR(255) NOT NULL,
    tieu_de_seo NVARCHAR(255),
    trang_thai SMALLINT,
    id_chat_lieu INT NOT NULL,
    id_co_giay INT NOT NULL,
    id_danh_muc BIGINT NOT NULL,
    id_de_giay INT NOT NULL,
    id_thuong_hieu BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE san_pham_chi_tiet (
    id BIGINT IDENTITY NOT NULL,
    gia_ban NUMERIC(38,2) NOT NULL,
    gia_nhap NUMERIC(38,2),
    gia_niem_yet NUMERIC(38,2),
    ma_sku NVARCHAR(100) NOT NULL,
    muc_ton_kho_toi_thieu INT,
    phien_ban INT,
    so_luong_tam_giu INT,
    so_luong_ton INT,
    id_kich_co INT NOT NULL,
    id_mau_sac INT NOT NULL,
    id_san_pham BIGINT NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE thuong_hieu (
    id BIGINT IDENTITY NOT NULL,
    mo_ta NVARCHAR(MAX),
    ten_thuong_hieu NVARCHAR(100) NOT NULL,
    xuat_xu NVARCHAR(100),
    PRIMARY KEY (id)
);

CREATE TABLE tin_nhan_chat (
    id BIGINT IDENTITY NOT NULL,
    loai_nguoi_gui NVARCHAR(20) NOT NULL,
    ngay_gui DATETIME2(6),
    noi_dung_tin_nhan NVARCHAR(MAX),
    id_kenh_chat BIGINT NOT NULL,
    id_nguoi_gui BIGINT,
    PRIMARY KEY (id)
);

CREATE TABLE vai_tro (
    id INT IDENTITY NOT NULL,
    mo_ta NVARCHAR(255),
    ten_vai_tro NVARCHAR(50) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE voucher (
    id BIGINT IDENTITY NOT NULL,
    don_toi_thieu NUMERIC(38,2) NOT NULL,
    gia_tri_giam NUMERIC(38,2) NOT NULL,
    gia_tri_giam_toi_da NUMERIC(38,2),
    loai_voucher INT NOT NULL,
    ma_voucher NVARCHAR(50) NOT NULL,
    ngay_bat_dau DATETIME2(6) NOT NULL,
    ngay_ket_thuc DATETIME2(6) NOT NULL,
    so_luong INT NOT NULL,
    ten_voucher NVARCHAR(150) NOT NULL,
    trang_thai INT NOT NULL,
    version BIGINT,
    PRIMARY KEY (id)
);

-- 2. Create unique indexes & constraints
CREATE UNIQUE NONCLUSTERED INDEX UKgr08i2so3xrm8g63ji7toyr8e 
    ON danh_muc (duong_dan_tinh) WHERE duong_dan_tinh IS NOT NULL;

ALTER TABLE doi_tra_hang 
    ADD CONSTRAINT UKdf044tw8eoilvmfehjuv8vpf4 UNIQUE (ma_yeu_cau);

ALTER TABLE dot_giam_gia 
    ADD CONSTRAINT UK7l0pihklco41pbqa05mwc6e06 UNIQUE (ten_chien_dich);

ALTER TABLE hoa_don 
    ADD CONSTRAINT UKfj4reywl4b16h0boey72lcfrd UNIQUE (ma_hoa_don);

ALTER TABLE nguoi_dung 
    ADD CONSTRAINT UKmajqh5g4djy2tp3p9dvr64brp UNIQUE (email);

ALTER TABLE nguoi_dung 
    ADD CONSTRAINT UKo0s268lrp9is6o1e4ek6m1lc6 UNIQUE (ten_dang_nhap);

ALTER TABLE nha_cung_cap 
    ADD CONSTRAINT UK2qj2a9v3gtese6o2h6akrth6o UNIQUE (ma_nha_cung_cap);

ALTER TABLE phieu_nhap_kho 
    ADD CONSTRAINT UKlab2vd6xux9q976o097r7qtrw UNIQUE (ma_phieu_nhap);

CREATE UNIQUE NONCLUSTERED INDEX UKmvtynhy83xg0occ0au2bygolt 
    ON san_pham (duong_dan_tinh) WHERE duong_dan_tinh IS NOT NULL;

CREATE UNIQUE NONCLUSTERED INDEX UKicwy2i055in7b498c5v1dq3ie 
    ON san_pham (ma_san_pham) WHERE ma_san_pham IS NOT NULL;

ALTER TABLE san_pham_chi_tiet 
    ADD CONSTRAINT UKooh5btkuiggkj0mryxj7bvnvk UNIQUE (ma_sku);

ALTER TABLE vai_tro 
    ADD CONSTRAINT UKormf7tcbj4pefwi5xbm37hc9b UNIQUE (ten_vai_tro);

ALTER TABLE voucher 
    ADD CONSTRAINT UKlrqxuxnct61jmjr43uqlcp9kg UNIQUE (ma_voucher);

-- 3. Add Foreign Key constraints
ALTER TABLE danh_muc 
    ADD CONSTRAINT FKru5gr4onfkt5doeemc6y691ax 
    FOREIGN KEY (id_danh_muc_cha) REFERENCES danh_muc;

ALTER TABLE doi_tra_hang 
    ADD CONSTRAINT FKkhivnmffw90gcwjdeetq60ggr 
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don;

ALTER TABLE doi_tra_hang 
    ADD CONSTRAINT FKoxv0e3rwa440hvb9ueihrkuru 
    FOREIGN KEY (id_hoa_don_chi_tiet) REFERENCES hoa_don_chi_tiet;

ALTER TABLE doi_tra_hang 
    ADD CONSTRAINT FK4s0rsdx9fgi83g39qybq88pue 
    FOREIGN KEY (id_nhan_vien) REFERENCES nguoi_dung;

ALTER TABLE doi_tra_hang 
    ADD CONSTRAINT FK1tafkbgnormqevjpvs2ukse3o 
    FOREIGN KEY (id_san_pham_chi_tiet_moi) REFERENCES san_pham_chi_tiet;

ALTER TABLE dot_giam_gia_san_pham_chi_tiet 
    ADD CONSTRAINT FKh0k9mv8a8hshbyb9rm4nrbgfm 
    FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet;

ALTER TABLE dot_giam_gia_san_pham_chi_tiet 
    ADD CONSTRAINT FKjegfbxppvypiauaevbnkb50c7 
    FOREIGN KEY (id_dot_giam_gia) REFERENCES dot_giam_gia;

ALTER TABLE hinh_anh_san_pham 
    ADD CONSTRAINT FKc8ubwhrwwrya85nbd3ycopfa4 
    FOREIGN KEY (id_mau_sac) REFERENCES mau_sac;

ALTER TABLE hinh_anh_san_pham 
    ADD CONSTRAINT FKghgx2im4ky85ycjh486bu2frc 
    FOREIGN KEY (id_san_pham) REFERENCES san_pham;

ALTER TABLE hoa_don 
    ADD CONSTRAINT FKaaum8u74jpb0lhwogvxwli29f 
    FOREIGN KEY (id_khach_hang) REFERENCES nguoi_dung;

ALTER TABLE hoa_don 
    ADD CONSTRAINT FKqjv0cwb78d64bf492x57nj4ec 
    FOREIGN KEY (id_nhan_vien) REFERENCES nguoi_dung;

ALTER TABLE hoa_don 
    ADD CONSTRAINT FKh16rkjfqmrcl3oo1w321yi1uf 
    FOREIGN KEY (id_voucher) REFERENCES voucher;

ALTER TABLE hoa_don_chi_tiet 
    ADD CONSTRAINT FK5adopt864mjisuy5xmgmy8iun 
    FOREIGN KEY (id_hoa_don) REFERENCES hoa_don;

ALTER TABLE hoa_don_chi_tiet 
    ADD CONSTRAINT FKqhk2nytssy2m91lhno0d64llq 
    FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet;

ALTER TABLE kenh_chat 
    ADD CONSTRAINT FKjr4sshfbgrxtv5ocrarujvir7 
    FOREIGN KEY (id_nguoi_dung) REFERENCES nguoi_dung;

ALTER TABLE kenh_chat 
    ADD CONSTRAINT FKpnc9a5c6fsbf7uq29ojfkd4mr 
    FOREIGN KEY (id_nhan_vien) REFERENCES nguoi_dung;

ALTER TABLE nguoi_dung 
    ADD CONSTRAINT FKsuvgf33tfdlh0i4vyo6edecvl 
    FOREIGN KEY (id_vai_tro) REFERENCES vai_tro;

ALTER TABLE phieu_nhap_kho 
    ADD CONSTRAINT FKkfu8v8mva687804gt4r827dle 
    FOREIGN KEY (id_nha_cung_cap) REFERENCES nha_cung_cap;

ALTER TABLE phieu_nhap_kho 
    ADD CONSTRAINT FK9wqkyy6vnt4wlgpubwoh3oybm 
    FOREIGN KEY (id_nhan_vien) REFERENCES nguoi_dung;

ALTER TABLE phieu_nhap_kho_chi_tiet 
    ADD CONSTRAINT FKscnb4iynhh4a24t5ay4a1fvm3 
    FOREIGN KEY (id_phieu_nhap_kho) REFERENCES phieu_nhap_kho;

ALTER TABLE phieu_nhap_kho_chi_tiet 
    ADD CONSTRAINT FK5t4kh69u7yrvnjsrhp085uji7 
    FOREIGN KEY (id_san_pham_chi_tiet) REFERENCES san_pham_chi_tiet;

ALTER TABLE san_pham 
    ADD CONSTRAINT FK3ullr9sbkcvnhl605u6nexf10 
    FOREIGN KEY (id_chat_lieu) REFERENCES chat_lieu;

ALTER TABLE san_pham 
    ADD CONSTRAINT FKadkf5t5ogfbtas6xgjoehxbea 
    FOREIGN KEY (id_co_giay) REFERENCES co_giay;

ALTER TABLE san_pham 
    ADD CONSTRAINT FKk8b4wwituxbxbcudtvqie796j 
    FOREIGN KEY (id_danh_muc) REFERENCES danh_muc;

ALTER TABLE san_pham 
    ADD CONSTRAINT FKsaoh7ag58rpy9jak6d0wu9etj 
    FOREIGN KEY (id_de_giay) REFERENCES de_giay;

ALTER TABLE san_pham 
    ADD CONSTRAINT FK5266y3xb83fch2ygdg6wf58qu 
    FOREIGN KEY (id_thuong_hieu) REFERENCES thuong_hieu;

ALTER TABLE san_pham_chi_tiet 
    ADD CONSTRAINT FKpmaqxy0ux3k1m3hbig35v3ch4 
    FOREIGN KEY (id_kich_co) REFERENCES kich_co;

ALTER TABLE san_pham_chi_tiet 
    ADD CONSTRAINT FKij5n0goopp1ireh8su018u039 
    FOREIGN KEY (id_mau_sac) REFERENCES mau_sac;

ALTER TABLE san_pham_chi_tiet 
    ADD CONSTRAINT FKan8cgqvo87bbk9p46t8csbhe8 
    FOREIGN KEY (id_san_pham) REFERENCES san_pham;

ALTER TABLE tin_nhan_chat 
    ADD CONSTRAINT FKj8o196pm187vdw8n9s0tia6xq 
    FOREIGN KEY (id_kenh_chat) REFERENCES kenh_chat;

ALTER TABLE tin_nhan_chat 
    ADD CONSTRAINT FKdo6uq4w4q8w94qr5jm25otqsp 
    FOREIGN KEY (id_nguoi_gui) REFERENCES nguoi_dung;
