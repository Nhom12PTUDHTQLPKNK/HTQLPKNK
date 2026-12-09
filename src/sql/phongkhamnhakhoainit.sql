-- ============================================================================
-- KỊCH BẢN KHỞI TẠO CƠ SỞ DỮ LIỆU HOÀN CHỈNH (RESET & TẠO MỚI 100%)
-- Hệ thống: Quản Lý Phòng Khám Nha Khoa Smile Dental
-- ============================================================================

-- ----------------------------------------------------------------------------
-- PHẦN 1: TẠO DATABASE VÀ LÀM SẠCH BẢNG CŨ (NẾU ĐÃ TỒN TẠI)
-- ----------------------------------------------------------------------------
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'QuanLyPhongKhamNhaKhoa')
BEGIN
    CREATE DATABASE QuanLyPhongKhamNhaKhoa;
END
GO

USE QuanLyPhongKhamNhaKhoa;

GO



-- Xóa bảng theo đúng thứ tự từ Bảng Con (có FK) đến Bảng Cha (Độc lập)
IF OBJECT_ID('ChiTietChiDinhVatTu', 'U') IS NOT NULL DROP TABLE ChiTietChiDinhVatTu;
IF OBJECT_ID('ChiTietHoaDonDichVu', 'U') IS NOT NULL DROP TABLE ChiTietHoaDonDichVu;
IF OBJECT_ID('ChiTietChiDinh', 'U') IS NOT NULL DROP TABLE ChiTietChiDinh;
IF OBJECT_ID('ChiTietKhamRang', 'U') IS NOT NULL DROP TABLE ChiTietKhamRang;
IF OBJECT_ID('DanhMucTinhTrangRang', 'U') IS NOT NULL DROP TABLE DanhMucTinhTrangRang;
IF OBJECT_ID('ChiTietHoaDonThuoc', 'U') IS NOT NULL DROP TABLE ChiTietHoaDonThuoc;
IF OBJECT_ID('LoThuoc', 'U') IS NOT NULL DROP TABLE LoThuoc;
IF OBJECT_ID('PhieuThanhToan', 'U') IS NOT NULL DROP TABLE PhieuThanhToan;
IF OBJECT_ID('ChiTietHoaDon', 'U') IS NOT NULL DROP TABLE ChiTietHoaDon;
IF OBJECT_ID('HoaDon', 'U') IS NOT NULL DROP TABLE HoaDon;
IF OBJECT_ID('DonThuoc', 'U') IS NOT NULL DROP TABLE DonThuoc;
IF OBJECT_ID('KeHoachDieuTri', 'U') IS NOT NULL DROP TABLE KeHoachDieuTri;
IF OBJECT_ID('THUOCLIEUDUNG', 'U') IS NOT NULL DROP TABLE THUOCLIEUDUNG;
IF OBJECT_ID('THUOCCHIDINH', 'U') IS NOT NULL DROP TABLE THUOCCHIDINH;
IF OBJECT_ID('THUOCLUUY', 'U') IS NOT NULL DROP TABLE THUOCLUUY;
IF OBJECT_ID('THUOC', 'U') IS NOT NULL DROP TABLE THUOC;
IF OBJECT_ID('HoSoBenhAn', 'U') IS NOT NULL DROP TABLE HoSoBenhAn;
IF OBJECT_ID('LichHen', 'U') IS NOT NULL DROP TABLE LichHen;
IF OBJECT_ID('TaiKhoan', 'U') IS NOT NULL DROP TABLE TaiKhoan;
IF OBJECT_ID('ChucVuQuyen', 'U') IS NOT NULL DROP TABLE ChucVuQuyen;
IF OBJECT_ID('LichLamViec', 'U') IS NOT NULL DROP TABLE LichLamViec;
IF OBJECT_ID('DUONGDUNG', 'U') IS NOT NULL DROP TABLE DUONGDUNG;
IF OBJECT_ID('DANGBAOCHE', 'U') IS NOT NULL DROP TABLE DANGBAOCHE;
IF OBJECT_ID('NHOMTHUOC', 'U') IS NOT NULL DROP TABLE NHOMTHUOC;
IF OBJECT_ID('RANG', 'U') IS NOT NULL DROP TABLE RANG;
IF OBJECT_ID('KhuyenMai', 'U') IS NOT NULL DROP TABLE KhuyenMai;
IF OBJECT_ID('VatTu', 'U') IS NOT NULL DROP TABLE VatTu;
IF OBJECT_ID('DichVu', 'U') IS NOT NULL DROP TABLE DichVu;
IF OBJECT_ID('NhanVien', 'U') IS NOT NULL DROP TABLE NhanVien;
IF OBJECT_ID('KhachHang', 'U') IS NOT NULL DROP TABLE KhachHang;
IF OBJECT_ID('ChucVu', 'U') IS NOT NULL DROP TABLE ChucVu;
IF OBJECT_ID('DanhMucLoaiDieuTri', 'U') IS NOT NULL DROP TABLE DanhMucLoaiDieuTri;
IF OBJECT_ID('AuditLog', 'U') IS NOT NULL DROP TABLE AuditLog;
GO


GO

-- ----------------------------------------------------------------------------
-- PHẦN 2: TẠO CÁC BẢNG ĐỘC LẬP (BẢNG CHA)
-- ----------------------------------------------------------------------------

-- 1. Bảng Khách Hàng
CREATE TABLE KhachHang (
    maKhachHang VARCHAR(20) PRIMARY KEY,
    tenKH NVARCHAR(100) NOT NULL,
    gioiTinh NVARCHAR(10),
    diaChi NVARCHAR(255),
    ngaySinh DATE,
    sdt VARCHAR(15),
    tienSuBenh NVARCHAR(MAX),
    diemTichLuy INT NOT NULL CONSTRAINT DF_KhachHang_diemTichLuy DEFAULT 0,
    hangThanhVien AS (CASE
        WHEN diemTichLuy >= 200 THEN N'Vàng'
        WHEN diemTichLuy >= 100 THEN N'Bạc'
        WHEN diemTichLuy >= 50 THEN N'Đồng'
        ELSE N'Thành viên'
    END) PERSISTED,
    CONSTRAINT CK_KhachHang_diemTichLuy CHECK (diemTichLuy >= 0)
);

-- Danh mục chức vụ dùng chung cho hồ sơ nhân viên
CREATE TABLE ChucVu (
    tenChucVu NVARCHAR(50) PRIMARY KEY,
    moTa NVARCHAR(255) NULL,
    trangThai BIT NOT NULL DEFAULT 1
);
INSERT INTO ChucVu (tenChucVu) VALUES
(N'Nha sĩ trưởng'), (N'Nha sĩ'), (N'Y tá'), (N'Lễ tân'), (N'Quản lý'), (N'Admin');

CREATE TABLE ChucVuQuyen (
    tenChucVu NVARCHAR(50) NOT NULL,
    maQuyen NVARCHAR(40) NOT NULL,
    CONSTRAINT PK_ChucVuQuyen PRIMARY KEY (tenChucVu, maQuyen),
    CONSTRAINT FK_ChucVuQuyen_ChucVu FOREIGN KEY (tenChucVu) REFERENCES ChucVu(tenChucVu) ON UPDATE CASCADE ON DELETE CASCADE
);
INSERT INTO ChucVuQuyen (tenChucVu, maQuyen) VALUES
(N'Nha sĩ trưởng',N'D_BA'),(N'Nha sĩ trưởng',N'D_GOI'),(N'Nha sĩ trưởng',N'D_KM'),(N'Nha sĩ trưởng',N'D_LLV'),(N'Nha sĩ trưởng',N'D_NV'),(N'Nha sĩ trưởng',N'BOOK'),(N'Nha sĩ trưởng',N'S_KH'),(N'Nha sĩ trưởng',N'S_KM'),(N'Nha sĩ trưởng',N'S_KHO'),(N'Nha sĩ trưởng',N'ST_DV'),
(N'Nha sĩ',N'D_BA'),(N'Nha sĩ',N'D_GOI'),(N'Nha sĩ',N'D_KM'),(N'Nha sĩ',N'D_LLV'),(N'Nha sĩ',N'BOOK'),(N'Nha sĩ',N'S_KH'),(N'Nha sĩ',N'S_KM'),(N'Nha sĩ',N'S_KHO'),
(N'Lễ tân',N'D_GOI'),(N'Lễ tân',N'D_KM'),(N'Lễ tân',N'D_LLV'),(N'Lễ tân',N'BOOK'),(N'Lễ tân',N'PAY'),(N'Lễ tân',N'S_KH'),(N'Lễ tân',N'S_KM'),(N'Lễ tân',N'ST_DT'),(N'Lễ tân',N'ST_KH'),
(N'Y tá',N'D_BA'),(N'Y tá',N'D_KHO'),(N'Y tá',N'D_LLV'),(N'Y tá',N'S_KH'),(N'Y tá',N'S_KHO'),
(N'Quản lý',N'D_BA'),(N'Quản lý',N'D_GOI'),(N'Quản lý',N'D_KM'),(N'Quản lý',N'D_LLV'),(N'Quản lý',N'D_KHO'),(N'Quản lý',N'D_NV'),(N'Quản lý',N'BOOK'),(N'Quản lý',N'PAY'),(N'Quản lý',N'S_KH'),(N'Quản lý',N'S_KM'),(N'Quản lý',N'S_KHO'),(N'Quản lý',N'ST_DT'),(N'Quản lý',N'ST_KH'),(N'Quản lý',N'ST_DV'),(N'Quản lý',N'ST_KHO'),
(N'Admin',N'HOME'),(N'Admin',N'ACCOUNT'),(N'Admin',N'HELP'),(N'Admin',N'D_BA'),(N'Admin',N'D_GOI'),(N'Admin',N'D_KM'),(N'Admin',N'D_LLV'),(N'Admin',N'D_KHO'),(N'Admin',N'D_NV'),(N'Admin',N'BOOK'),(N'Admin',N'PAY'),(N'Admin',N'S_KH'),(N'Admin',N'S_KM'),(N'Admin',N'S_KHO'),(N'Admin',N'ST_DT'),(N'Admin',N'ST_KH'),(N'Admin',N'ST_DV'),(N'Admin',N'ST_KHO');

CREATE TABLE DanhMucLoaiDieuTri (
    maLoaiDieuTri VARCHAR(10) NOT NULL PRIMARY KEY,
    tenLoaiDieuTri NVARCHAR(80) NOT NULL UNIQUE,
    moTa NVARCHAR(255) NULL,
    trangThai BIT NOT NULL CONSTRAINT DF_DanhMucLoaiDieuTri_trangThai DEFAULT 1
);
INSERT INTO DanhMucLoaiDieuTri (maLoaiDieuTri, tenLoaiDieuTri) VALUES
('LDT001', N'Nha khoa tổng quát'), ('LDT002', N'Thẩm mỹ'), ('LDT003', N'Chỉnh nha'),
('LDT004', N'Tiểu phẫu'), ('LDT005', N'Phục hình sứ');

-- 2. Bảng Nhân Viên
CREATE TABLE NhanVien (
    maNhanVien VARCHAR(20) PRIMARY KEY,
    tenNhanVien NVARCHAR(100) NOT NULL,
    ngaySinh DATE,
    sdt VARCHAR(15),
    chucVu NVARCHAR(50),
    lichLamViec VARCHAR(20),
    trinhDo NVARCHAR(50),
    mucLuong FLOAT,
    hinhAnh NVARCHAR(1000) NULL,
    CONSTRAINT FK_NhanVien_ChucVu FOREIGN KEY (chucVu) REFERENCES ChucVu(tenChucVu),
    CONSTRAINT CK_NhanVien_NotAdminRole CHECK (chucVu IS NULL OR UPPER(LTRIM(RTRIM(chucVu))) <> 'ADMIN')
);

-- 3. Bảng Dịch Vụ
CREATE TABLE DichVu (
    maDichVu VARCHAR(20) PRIMARY KEY,
    tenDichVu NVARCHAR(100) NOT NULL,
    loaiDieuTri NVARCHAR(50),
    donGia FLOAT,
    donViTinh NVARCHAR(20),
    moTa NVARCHAR(MAX),
    hinhAnh NVARCHAR(500) NULL
	);







-- 4. Bảng Vật Tư
CREATE TABLE VatTu (
    maVatTu VARCHAR(20) PRIMARY KEY,
    tenVatTu NVARCHAR(100) NOT NULL,
    donViTinh NVARCHAR(20),
    soLuongTon INT,
    giaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_VatTu_giaBan DEFAULT 1000,
    giaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_VatTu_giaNhap DEFAULT 1000,
    ngaySuDung DATE,
    CONSTRAINT CK_VatTu_GiaNhap CHECK (giaNhap > 0)
);

-- 5. Bảng Khuyến Mãi
CREATE TABLE KhuyenMai (
    maKhuyenMai VARCHAR(20) PRIMARY KEY,
    tenKhuyenMai NVARCHAR(100),
    giaTriGiam FLOAT CONSTRAINT CK_KhuyenMai_giaTriGiam CHECK (giaTriGiam IS NULL OR giaTriGiam BETWEEN 0 AND 100),
    ngayBatDau DATE,
    ngayKetThuc DATE,
    trangThai BIT
);

-- 6. Bảng Nhóm Thuốc
CREATE TABLE NHOMTHUOC (
    MaNhomThuoc VARCHAR(10) PRIMARY KEY,
    TenNhomThuoc NVARCHAR(100) NOT NULL UNIQUE,
    MoTa NVARCHAR(500)
);

-- 7. Bảng Dạng Bảo Chế
CREATE TABLE DANGBAOCHE (
    MaDangBaoChe VARCHAR(10) PRIMARY KEY,
    TenDangBaoChe NVARCHAR(100) NOT NULL UNIQUE,
    MoTa NVARCHAR(255)
);

-- 8. Bảng Đường Dùng
CREATE TABLE DUONGDUNG (
    MaDuongDung VARCHAR(10) PRIMARY KEY,
    TenDuongDung NVARCHAR(100) NOT NULL UNIQUE,
    MoTa NVARCHAR(255)
);

-- 9. Bảng Răng (Sơ đồ răng FDI)
CREATE TABLE RANG (
    MaRang INT PRIMARY KEY,
    TenRang NVARCHAR(100) NOT NULL,
    Ham NVARCHAR(50) NOT NULL,
    ViTri NVARCHAR(50) NOT NULL,
    PhanLoai NVARCHAR(100) NOT NULL,
    MoTaChung NVARCHAR(500) NULL,
    GhiChu NVARCHAR(500) NULL
);

SELECT Ham, COUNT(*) AS SoLuongRang
FROM RANG
GROUP BY Ham;


SELECT COUNT(*) AS TongSoRang
FROM RANG;


-- 10. Nhật ký hệ thống (Audit Log)
CREATE TABLE dbo.AuditLog (
    AuditId BIGINT IDENTITY(1,1) PRIMARY KEY,
    OccurredAt DATETIME2 NOT NULL,
    SessionId VARCHAR(36) NOT NULL,
    Username NVARCHAR(100) NOT NULL,
    UserRole NVARCHAR(100) NOT NULL,
    ActionName NVARCHAR(80) NOT NULL,
    Detail NVARCHAR(MAX) NOT NULL,
    DurationSeconds BIGINT NOT NULL
);
GO

-- ----------------------------------------------------------------------------
-- PHẦN 3: TẠO CÁC BẢNG PHỤ THUỘC (BẢNG CON CÓ KHÓA NGOẠI)
-- ----------------------------------------------------------------------------

-- 11. Bảng Lịch Làm Việc
CREATE TABLE LichLamViec (
    maLichLamViec VARCHAR(20) PRIMARY KEY,
    maNhanVien VARCHAR(20),
    ngayLamViec DATE,
    gioBatDau VARCHAR(10),
    gioKetThuc VARCHAR(10),
    trangThai NVARCHAR(50),
    CONSTRAINT FK_LichLamViec_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien) ON DELETE SET NULL
);

-- 12. Bảng Lịch Hẹn (Đã bổ sung cột gioKham)
CREATE TABLE LichHen (
    maLichHen VARCHAR(20) PRIMARY KEY,
    maKhachHang VARCHAR(20),
    maNhanVien VARCHAR(20),
    ngayHen DATE,
    gioKham VARCHAR(10),
    trangThai NVARCHAR(50),
    ghiChu NVARCHAR(MAX),
    CONSTRAINT FK_LichHen_KhachHang FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang) ON DELETE CASCADE,
    CONSTRAINT FK_LichHen_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien) ON DELETE SET NULL
);

-- 13. Bảng Tài Khoản
CREATE TABLE TaiKhoan (
    tenDN VARCHAR(50) PRIMARY KEY,
    matKhau VARCHAR(255) NOT NULL,
    trangThai BIT DEFAULT 1,
    quyen NVARCHAR(50),
    maNhanVien VARCHAR(20) UNIQUE,
    qrPayload VARCHAR(255),
    qrImage VARBINARY(MAX),
    CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien) ON DELETE CASCADE,
    CONSTRAINT FK_TaiKhoan_ChucVu FOREIGN KEY (quyen) REFERENCES ChucVu(tenChucVu),
    CONSTRAINT CK_TaiKhoan_AdminRole CHECK (
        (LOWER(tenDN) = 'admin' AND tenDN COLLATE Latin1_General_100_BIN2 = 'admin'
            AND quyen IS NOT NULL AND UPPER(LTRIM(RTRIM(quyen))) = 'ADMIN') OR
        (LOWER(tenDN) <> 'admin' AND (quyen IS NULL OR UPPER(LTRIM(RTRIM(quyen))) <> 'ADMIN'))
    )
);

-- 14. Bảng Thuốc
CREATE TABLE THUOC (
    MaThuoc VARCHAR(20) PRIMARY KEY,
    TenThuoc NVARCHAR(200) NOT NULL,
    HoatChatChinh NVARCHAR(200) NOT NULL,
    MaNhomThuoc VARCHAR(10) NOT NULL,
    MaDangBaoChe VARCHAR(10) NOT NULL,
    MaDuongDung VARCHAR(10) NOT NULL,
    NhaSanXuat NVARCHAR(150),
    NuocSanXuat NVARCHAR(100),
    GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaNhap DEFAULT 1000,
    GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaBan DEFAULT 1000,
    QuyCachDongGoi NVARCHAR(150),
    MoTa NVARCHAR(1000),
    HinhAnh NVARCHAR(500),
    TrangThai BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_THUOC_NHOMTHUOC FOREIGN KEY (MaNhomThuoc) REFERENCES NHOMTHUOC(MaNhomThuoc),
    CONSTRAINT FK_THUOC_DANGBAOCHE FOREIGN KEY (MaDangBaoChe) REFERENCES DANGBAOCHE(MaDangBaoChe),
    CONSTRAINT FK_THUOC_DUONGDUNG FOREIGN KEY (MaDuongDung) REFERENCES DUONGDUNG(MaDuongDung),
    CONSTRAINT CK_THUOC_GiaNhap CHECK (GiaNhap > 0)
);

-- Lô thuốc lưu riêng tồn, hạn dùng và giá theo từng lô nhập.
CREATE TABLE LoThuoc (
    MaThuoc VARCHAR(20) NOT NULL,
    SoLo NVARCHAR(50) NOT NULL,
    HanSuDung DATE NULL,
    SoLuongTon INT NOT NULL CONSTRAINT DF_LoThuoc_SoLuongTon DEFAULT 0,
    DonViTinh NVARCHAR(100) NOT NULL CONSTRAINT DF_LoThuoc_DonViTinh DEFAULT N'Đơn vị',
    GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaNhap DEFAULT 1000,
    GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaBan DEFAULT 1000,
    NhaCungCap NVARCHAR(200) NULL,
    GhiChu NVARCHAR(500) NULL,
    NgayTao DATETIME2 NOT NULL CONSTRAINT DF_LoThuoc_NgayTao DEFAULT SYSDATETIME(),
    CONSTRAINT PK_LoThuoc PRIMARY KEY (MaThuoc, SoLo),
    CONSTRAINT FK_LoThuoc_THUOC FOREIGN KEY (MaThuoc) REFERENCES THUOC(MaThuoc),
    CONSTRAINT CK_LoThuoc_Gia CHECK (SoLuongTon >= 0 AND GiaNhap > 0 AND GiaBan >= 0)
);

-- 15. Bảng Thuốc Liều Dùng
CREATE TABLE THUOCLIEUDUNG (
    MaLieuDung INT IDENTITY(1,1) PRIMARY KEY,
    MaThuoc VARCHAR(20) NOT NULL,
    DoiTuong NVARCHAR(100) NOT NULL,
    LieuDung NVARCHAR(500) NOT NULL,
    TanSuat NVARCHAR(200),
    ThoiGianSuDung NVARCHAR(200),
    HuongDanSuDung NVARCHAR(1000),
    CONSTRAINT FK_THUOCLIEUDUNG_THUOC FOREIGN KEY (MaThuoc) REFERENCES THUOC(MaThuoc) ON DELETE CASCADE
);

-- 16. Bảng Thuốc Chỉ Định
CREATE TABLE THUOCCHIDINH (
    MaChiDinh INT IDENTITY(1,1) PRIMARY KEY,
    MaThuoc VARCHAR(20) NOT NULL,
    NoiDungChiDinh NVARCHAR(1000) NOT NULL,
    CONSTRAINT FK_THUOCCHIDINH_THUOC FOREIGN KEY (MaThuoc) REFERENCES THUOC(MaThuoc) ON DELETE CASCADE
);

-- 17. Bảng Thuốc Lưu Ý
CREATE TABLE THUOCLUUY (
    MaLuuY INT IDENTITY(1,1) PRIMARY KEY,
    MaThuoc VARCHAR(20) NOT NULL,
    LoaiLuuY NVARCHAR(100) NOT NULL,
    NoiDung NVARCHAR(1000) NOT NULL,
    CONSTRAINT FK_THUOCLUUY_THUOC FOREIGN KEY (MaThuoc) REFERENCES THUOC(MaThuoc) ON DELETE CASCADE
);

-- 18. Bảng Hồ Sơ Bệnh Án
CREATE TABLE HoSoBenhAn (
    maBenhAn VARCHAR(20) PRIMARY KEY,
    maKhachHang VARCHAR(20),
    maNhanVien VARCHAR(20),
    ngayKham DATE,
    ketQuaKham NVARCHAR(MAX),
    chuanDoan NVARCHAR(MAX),
    trangThai NVARCHAR(50),
    soDotDieuTri INT NOT NULL CONSTRAINT DF_HoSoBenhAn_soDotDieuTri DEFAULT (1),
    CONSTRAINT FK_HoSoBenhAn_KhachHang FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang),
    CONSTRAINT FK_HoSoBenhAn_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien)
);

-- 19. Bảng Kế Hoạch Điều Trị
CREATE TABLE KeHoachDieuTri (
    maKeHoach VARCHAR(20) PRIMARY KEY,
    maChiDinh INT NULL,
    maBenhAn VARCHAR(20),
    maNhanVien VARCHAR(20),
    maDichVu VARCHAR(20),
    ngayLap DATE,
    ghiChu NVARCHAR(MAX),
    soLankham INT,
    thoiGianDuKien VARCHAR(50),
    tongChiPhiDuKien FLOAT,
    trangThai NVARCHAR(50),
    CONSTRAINT FK_KeHoachDieuTri_HoSoBenhAn FOREIGN KEY (maBenhAn) REFERENCES HoSoBenhAn(maBenhAn),
    CONSTRAINT FK_KeHoachDieuTri_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien),
    CONSTRAINT FK_KeHoachDieuTri_DichVu FOREIGN KEY (maDichVu) REFERENCES DichVu(maDichVu)
);

-- 20. Bảng Đơn Thuốc
CREATE TABLE DonThuoc (
    maDonThuoc VARCHAR(20) PRIMARY KEY,
    maBenhAn VARCHAR(20),
    maNhanVien VARCHAR(20),
    maKhachHang VARCHAR(20),
    maThuoc VARCHAR(20),
    tenThuoc NVARCHAR(200),
    ngayKe DATE,
    ghiChu NVARCHAR(MAX),
    soLuong INT,
    cachDung NVARCHAR(MAX),
    dotDieuTri INT NOT NULL CONSTRAINT DF_DonThuoc_dotDieuTri DEFAULT (1),
    CONSTRAINT FK_DonThuoc_HoSoBenhAn FOREIGN KEY (maBenhAn) REFERENCES HoSoBenhAn(maBenhAn),
    CONSTRAINT FK_DonThuoc_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien),
    CONSTRAINT FK_DonThuoc_KhachHang FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang),
    CONSTRAINT FK_DonThuoc_Thuoc FOREIGN KEY (maThuoc) REFERENCES THUOC(MaThuoc)
);

-- 21. Bảng Hóa Đơn
CREATE TABLE HoaDon (
    maHoaDon VARCHAR(20) PRIMARY KEY,
    maBenhAn VARCHAR(20),
    maKhachHang VARCHAR(20),
    maNhanVien VARCHAR(20),
    maKhuyenMai VARCHAR(20),
    ngayLap DATE,
    loaiHoaDon NVARCHAR(40) NOT NULL DEFAULT N'Hóa đơn khám chữa bệnh',
    tongTienTruocGiam DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_tongTienTruocGiam DEFAULT 0,
    giamHangThanhVien DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_giamHangThanhVien DEFAULT 0,
    giamKhuyenMai DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_giamKhuyenMai DEFAULT 0,
    tongThanhToan DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_tongThanhToan DEFAULT 0,
    diemDaCong BIT NOT NULL CONSTRAINT DF_HoaDon_diemDaCong DEFAULT 0,
    CONSTRAINT FK_HoaDon_HoSoBenhAn FOREIGN KEY (maBenhAn) REFERENCES HoSoBenhAn(maBenhAn),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang),
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien),
    CONSTRAINT FK_HoaDon_KhuyenMai FOREIGN KEY (maKhuyenMai) REFERENCES KhuyenMai(maKhuyenMai),
    CONSTRAINT CK_HoaDon_GiamGia CHECK (
        tongTienTruocGiam >= 0 AND giamHangThanhVien >= 0 AND giamKhuyenMai >= 0
        AND tongThanhToan >= 0
        AND giamHangThanhVien + giamKhuyenMai <= tongTienTruocGiam
        AND tongThanhToan = tongTienTruocGiam - giamHangThanhVien - giamKhuyenMai
    )
);

-- 22. Bảng Chi Tiết Hóa Đơn
CREATE TABLE ChiTietHoaDon (
    maHoaDon VARCHAR(20),
    maDichVu VARCHAR(20),
    maVatTu VARCHAR(20),
    soLuong INT,
    donGia FLOAT,
    CONSTRAINT PK_ChiTietHoaDon PRIMARY KEY (maHoaDon, maDichVu, maVatTu),
    CONSTRAINT FK_ChiTietHoaDon_HoaDon FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon),
    CONSTRAINT FK_ChiTietHoaDon_DichVu FOREIGN KEY (maDichVu) REFERENCES DichVu(maDichVu),
    CONSTRAINT FK_ChiTietHoaDon_VatTu FOREIGN KEY (maVatTu) REFERENCES VatTu(maVatTu)
);

-- Phiếu xuất vật tư được tạo tự động khi hóa đơn điều trị được thanh toán.
CREATE TABLE PhieuXuatVatTu (
    maPhieuXuat BIGINT IDENTITY(1,1) PRIMARY KEY,
    maHoaDon VARCHAR(20) NOT NULL,
    maVatTu VARCHAR(20) NOT NULL,
    soLuong INT NOT NULL,
    ngayXuat DATETIME NOT NULL CONSTRAINT DF_PhieuXuatVatTu_ngayXuat DEFAULT GETDATE(),
    CONSTRAINT FK_PhieuXuatVatTu_HoaDon FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon),
    CONSTRAINT FK_PhieuXuatVatTu_VatTu FOREIGN KEY (maVatTu) REFERENCES VatTu(maVatTu),
    CONSTRAINT UQ_PhieuXuatVatTu_HoaDon_VatTu UNIQUE (maHoaDon,maVatTu),
    CONSTRAINT CK_PhieuXuatVatTu_SoLuong CHECK (soLuong>0)
);

CREATE TABLE ChiTietHoaDonDichVu (
    maHoaDon VARCHAR(20) NOT NULL,
    maDichVu VARCHAR(20) NOT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietHoaDonDichVu PRIMARY KEY (maHoaDon,maDichVu),
    CONSTRAINT FK_ChiTietHoaDonDichVu_HoaDon FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon),
    CONSTRAINT FK_ChiTietHoaDonDichVu_DichVu FOREIGN KEY (maDichVu) REFERENCES DichVu(maDichVu),
    CONSTRAINT CK_ChiTietHoaDonDichVu_SoLuong CHECK (soLuong>0 AND donGia>=0)
);

-- Giá thuốc được chốt theo từng hóa đơn để báo cáo không thay đổi khi cập nhật bảng giá.
CREATE TABLE ChiTietHoaDonThuoc (
    maHoaDon VARCHAR(20) NOT NULL,
    maThuoc VARCHAR(20) NOT NULL,
    soLuong INT NOT NULL,
    donGiaBan DECIMAL(18,2) NOT NULL,
    donGiaNhap DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietHoaDonThuoc PRIMARY KEY (maHoaDon, maThuoc),
    CONSTRAINT FK_ChiTietHoaDonThuoc_HoaDon FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon),
    CONSTRAINT FK_ChiTietHoaDonThuoc_THUOC FOREIGN KEY (maThuoc) REFERENCES THUOC(MaThuoc)
);

-- 23. Bảng Phiếu Thanh Toán
CREATE TABLE PhieuThanhToan (
    maPhieu VARCHAR(20) PRIMARY KEY,
    maHoaDon VARCHAR(20),
    maKhachHang VARCHAR(20),
    maNhanVien VARCHAR(20),
    ngayThanhToan DATE,
    hinhThucThanhToan NVARCHAR(50),
    daThanhToan FLOAT,
    soTienConLai FLOAT,
    ghiChu NVARCHAR(MAX),
    CONSTRAINT FK_PhieuThanhToan_HoaDon FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon),
    CONSTRAINT FK_PhieuThanhToan_KhachHang FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang),
    CONSTRAINT FK_PhieuThanhToan_NhanVien FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien)
);
GO


--24 Chi tiết khám răng  
CREATE TABLE ChiTietKhamRang (
    maChiTietKham INT IDENTITY(1,1) PRIMARY KEY,

    maBenhAn VARCHAR(20) NOT NULL,
    maRang INT NULL,

    tinhTrang NVARCHAR(100),
    mucDo NVARCHAR(50),
    trieuChung NVARCHAR(MAX),
    chanDoan NVARCHAR(MAX),
    ghiChu NVARCHAR(MAX),

    CONSTRAINT FK_ChiTietKhamRang_HoSo
        FOREIGN KEY (maBenhAn)
        REFERENCES HoSoBenhAn(maBenhAn),

    CONSTRAINT FK_ChiTietKhamRang_RANG
        FOREIGN KEY (maRang)
        REFERENCES RANG(MaRang),

    CONSTRAINT UQ_ChiTietKhamRang
        UNIQUE (maBenhAn, maRang)
);
GO

CREATE TABLE DanhMucTinhTrangRang (
    maTinhTrang VARCHAR(10) NOT NULL PRIMARY KEY,
    tenTinhTrang NVARCHAR(100) NOT NULL UNIQUE,
    trangThai BIT NOT NULL CONSTRAINT DF_DanhMucTinhTrangRang_trangThai DEFAULT 1
);
INSERT DanhMucTinhTrangRang (maTinhTrang, tenTinhTrang) VALUES
('TTR001', N'Bình thường'), ('TTR002', N'Sâu răng'), ('TTR003', N'Viêm nướu'),
('TTR004', N'Mẻ răng'), ('TTR005', N'Mất răng'), ('TTR006', N'Đã điều trị'),
('TTR007', N'Viêm tủy'), ('TTR008', N'Mòn cổ răng'), ('TTR009', N'Răng khôn mọc lệch');
GO



-- 25 Chi tiết chỉ định 
CREATE TABLE ChiTietChiDinh (
    maChiDinh INT IDENTITY(1,1) PRIMARY KEY,

    maBenhAn VARCHAR(20) NOT NULL,
    maDichVu VARCHAR(20) NOT NULL,
    maRang INT NULL,

    soLuong INT NOT NULL DEFAULT 1,
    donVi NVARCHAR(50),
    ghiChu NVARCHAR(MAX),

    CONSTRAINT FK_ChiTietChiDinh_HoSo
        FOREIGN KEY (maBenhAn)
        REFERENCES HoSoBenhAn(maBenhAn),

    CONSTRAINT FK_ChiTietChiDinh_DichVu
        FOREIGN KEY (maDichVu)
        REFERENCES DichVu(maDichVu),

    CONSTRAINT FK_ChiTietChiDinh_RANG
        FOREIGN KEY (maRang)
        REFERENCES RANG(MaRang)
);
GO

-- Vật tư sử dụng được ghi gắn với từng chỉ định và chốt đơn giá tại thời điểm thêm.
CREATE TABLE ChiTietChiDinhVatTu (
    maChiDinh INT NOT NULL,
    maVatTu VARCHAR(20) NOT NULL,
    soLuong INT NOT NULL,
    donGia DECIMAL(18,2) NOT NULL,
    CONSTRAINT PK_ChiTietChiDinhVatTu PRIMARY KEY (maChiDinh, maVatTu),
    CONSTRAINT FK_ChiTietChiDinhVatTu_ChiDinh FOREIGN KEY (maChiDinh) REFERENCES ChiTietChiDinh(maChiDinh) ON DELETE CASCADE,
    CONSTRAINT FK_ChiTietChiDinhVatTu_VatTu FOREIGN KEY (maVatTu) REFERENCES VatTu(maVatTu),
    CONSTRAINT CK_ChiTietChiDinhVatTu_SoLuong CHECK (soLuong > 0 AND donGia >= 0)
);
GO
-- ----------------------------------------------------------------------------
-- PHẦN 4: CHÈN DỮ LIỆU MẪU ĐẦY ĐỦ VÀ NGUYÊN BẢN
-- ----------------------------------------------------------------------------

-- 1. NhanVien
INSERT INTO NhanVien (maNhanVien, tenNhanVien, ngaySinh, sdt, chucVu, lichLamViec, trinhDo, mucLuong) VALUES
('NV001', N'Nguyễn Minh Tuấn', '1985-03-12', '0901234001', N'Nha sĩ trưởng', N'Thứ 2 - Thứ 7', N'Thạc sĩ Răng Hàm Mặt', 30000000.0),
('NV002', N'Trần Ngọc Mai', '1990-07-21', '0901234002', N'Nha sĩ', N'Thứ 2 - Thứ 6', N'Đại học Răng Hàm Mặt', 22000000.0),
('NV003', N'Lê Hoàng Nam', '1988-11-05', '0901234003', N'Nha sĩ', N'Thứ 2 - Thứ 7', N'Đại học Răng Hàm Mặt', 23000000.0),
('NV004', N'Phạm Thu Hà', '1995-02-18', '0901234004', N'Lễ tân', N'Thứ 2 - Thứ 7', N'Cao đẳng', 10000000.0),
('NV005', N'Võ Quốc Bảo', '1992-09-09', '0901234005', N'Y tá', N'Thứ 2 - Thứ 7', N'Cao đẳng Y tá', 12000000.0);

-- 2. KhachHang
INSERT INTO KhachHang (maKhachHang, tenKH, gioiTinh, diaChi, ngaySinh, sdt, tienSuBenh, diemTichLuy) VALUES
('KH001', N'Nguyễn Thị Thanh Trúc', N'Nữ', N'Số 12 Nguyễn Trãi, Q.1', '2002-05-14', '0911000001', N'Không', 120),
('KH002', N'Trần Văn Hoàng', N'Nam', N'Số 45 Lê Lợi, Q.1', '1998-08-20', '0911000002', N'Không', 80),
('KH003', N'Lê Thị Mỹ Linh', N'Nữ', N'Số 88 Cách Mạng Tháng 8, Q.3', '2000-12-01', '0911000003', N'Dị ứng nhẹ', 150),
('KH004', N'Phạm Minh Khang', N'Nam', N'Số 102 Võ Văn Tần, Q.3', '1995-04-10', '0911000004', N'Không', 60),
('KH005', N'Võ Ngọc Ánh', N'Nữ', N'Số 15 Điện Biên Phủ, Q.Bình Thạnh', '2001-09-25', '0911000005', N'Răng nhạy cảm', 200),
('KH006', N'Đặng Quốc Huy', N'Nam', N'Số 77 Đinh Bộ Lĩnh, Q.Bình Thạnh', '1999-01-16', '0911000006', N'Không', 40),
('KH007', N'Bùi Khánh Vy', N'Nữ', N'Số 23 Hoàng Văn Thụ, Q.Phú Nhuận', '2003-06-30', '0911000007', N'Không', 90),
('KH008', N'Đỗ Thành Đạt', N'Nam', N'Số 56 Phan Xích Long, Q.Phú Nhuận', '1997-10-08', '0911000008', N'Viêm lợi trước đây', 110),
('KH009', N'Hoàng Thu Thảo', N'Nữ', N'Số 90 Lý Thường Kiệt, Q.10', '1996-02-22', '0911000009', N'Không', 70),
('KH010', N'Phan Gia Bảo', N'Nam', N'Số 14 Ba Tháng Hai, Q.10', '2004-07-19', '0911000010', N'Không', 30);

-- 3. TaiKhoan
INSERT INTO TaiKhoan (tenDN, matKhau, trangThai, quyen, maNhanVien) VALUES
('admin', N'123456', 1, N'Admin', 'NV001'),
('bsmai', N'123456', 1, N'Nha sĩ', 'NV002'),
('bsnam', N'123456', 1, N'Nha sĩ', 'NV003'),
('letan', N'123456', 1, N'Lễ tân', 'NV004'),
('yta', N'123456', 1, N'Y tá', 'NV005');

-- 4. LichLamViec
;WITH Ngay AS (
    SELECT CONVERT(DATE, '2026-12-01') AS ngayLamViec
    UNION ALL
    SELECT DATEADD(DAY, 1, ngayLamViec) FROM Ngay WHERE ngayLamViec < '2026-12-31'
), BacSi AS (
    SELECT 'NV001' AS maNhanVien, '08:00' AS gioBatDau, '12:00' AS gioKetThuc, 6 AS soNgayTuan
    UNION ALL SELECT 'NV002', '13:30', '17:30', 5
    UNION ALL SELECT 'NV003', '08:00', '12:00', 6
), Lich AS (
    SELECT B.maNhanVien, N.ngayLamViec, B.gioBatDau, B.gioKetThuc,
           ROW_NUMBER() OVER (ORDER BY N.ngayLamViec, B.maNhanVien) AS stt
    FROM Ngay N CROSS JOIN BacSi B
    WHERE (DATEDIFF(DAY, '19000101', N.ngayLamViec) % 7) < B.soNgayTuan
)
INSERT INTO LichLamViec (maLichLamViec, maNhanVien, ngayLamViec, gioBatDau, gioKetThuc, trangThai)
SELECT 'LLV26' + RIGHT('000' + CONVERT(VARCHAR(3), stt), 3), maNhanVien, ngayLamViec,
       gioBatDau, gioKetThuc, N'Đã xếp lịch'
FROM Lich
OPTION (MAXRECURSION 31);




IF NOT EXISTS (SELECT 1 FROM DichVu)
BEGIN
    INSERT INTO DichVu
    (maDichVu, tenDichVu, loaiDieuTri, donGia, donViTinh, moTa, hinhAnh)
    VALUES
    ('DV001', N'Lấy cao răng', N'Nha khoa tổng quát', 200000, N'Lần', N'Làm sạch cao răng', N'/img/DICHVU/laycaorang.png'),
    ('DV002', N'Trám răng', N'Nha khoa tổng quát', 350000, N'Răng', N'Phục hồi răng sâu', N'/img/DICHVU/tramrang.png'),
    ('DV003', N'Tẩy trắng răng', N'Thẩm mỹ', 1500000, N'Liệu trình', N'Làm trắng răng', N'/img/DICHVU/taytrang.png'),
    ('DV004', N'Nhổ răng', N'Tiểu phẫu', 500000, N'Răng', N'Loại bỏ răng bị tổn thương', N'/img/DICHVU/rang.png'),
    ('DV005', N'Khám tổng quát', N'Khám tổng quát', 100000, N'Lần', N'Kiểm tra sức khỏe răng miệng', N'/img/DICHVU/khamtongquat.png'),
    ('DV006', N'Niềng răng', N'Chỉnh nha', 25000000, N'Gói', N'Điều chỉnh vị trí răng', N'/img/DICHVU/niengrang.png');
END;



-- 6. VatTu
INSERT INTO VatTu (maVatTu, tenVatTu, donViTinh, soLuongTon, giaBan, giaNhap, ngaySuDung) VALUES
-- Giá bán tham khảo công khai; giá nhập mẫu là ước tính dương thấp hơn giá bán.
('VT001', N'Găng tay y tế', N'Hộp', 50, 91000, 75000, '2026-10-01'),
('VT002', N'Khẩu trang y tế', N'Hộp', 80, 69000, 35000, '2026-10-01'),
('VT003', N'Bông y tế', N'Gói', 100, 45000, 35500, '2026-10-01'),
('VT004', N'Vật liệu trám răng', N'Tuýp', 30, 469000, 400000, '2026-10-01'),
('VT005', N'Dụng cụ khám răng', N'Bộ', 20, 95000, 80000, '2026-10-01');

-- 7. KhuyenMai
INSERT INTO KhuyenMai (maKhuyenMai, tenKhuyenMai, giaTriGiam, ngayBatDau, ngayKetThuc, trangThai) VALUES
('KM001', N'Ưu đãi khách hàng mới', 10.0, '2026-10-01', '2026-12-31', 1),
('KM002', N'Ưu đãi sinh viên', 5.0, '2026-09-01', '2026-12-31', 1),
('KM003', N'Khuyến mãi cuối năm', 15.0, '2026-11-01', '2026-12-31', 0);

-- 8. RANG (32 Răng FDI chuẩn)
INSERT INTO RANG (MaRang, TenRang, Ham, ViTri, PhanLoai, MoTaChung, GhiChu) VALUES
(11, N'Răng cửa giữa', N'Hàm trên', N'Bên phải', N'Răng cửa', N'Răng cửa giữa hàm trên bên phải, nằm cạnh đường giữa cung hàm.', N'Răng số 1 theo thứ tự FDI của cung hàm trên bên phải.'),
(12, N'Răng cửa bên', N'Hàm trên', N'Bên phải', N'Răng cửa', N'Răng cửa bên hàm trên bên phải, nằm phía ngoài răng cửa giữa.', N'Răng số 2 theo thứ tự FDI của cung hàm trên bên phải.'),
(13, N'Răng nanh', N'Hàm trên', N'Bên phải', N'Răng nanh', N'Răng nanh hàm trên bên phải, có thân răng nhọn.', N'Răng số 3 theo thứ tự FDI của cung hàm trên bên phải.'),
(14, N'Răng tiền hàm thứ nhất', N'Hàm trên', N'Bên phải', N'Răng tiền hàm', N'Răng tiền hàm thứ nhất hàm trên bên phải.', N'Răng số 4 theo thứ tự FDI của cung hàm trên bên phải.'),
(15, N'Răng tiền hàm thứ hai', N'Hàm trên', N'Bên phải', N'Răng tiền hàm', N'Răng tiền hàm thứ hai hàm trên bên phải.', N'Răng số 5 theo thứ tự FDI của cung hàm trên bên phải.'),
(16, N'Răng hàm lớn thứ nhất', N'Hàm trên', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ nhất hàm trên bên phải, đảm nhiệm chức năng nghiền thức ăn.', N'Răng số 6 theo thứ tự FDI của cung hàm trên bên phải.'),
(17, N'Răng hàm lớn thứ hai', N'Hàm trên', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ hai hàm trên bên phải.', N'Răng số 7 theo thứ tự FDI của cung hàm trên bên phải.'),
(18, N'Răng khôn', N'Hàm trên', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ ba hàm trên bên phải.', N'Răng số 8 theo thứ tự FDI của cung hàm trên bên phải.'),
(21, N'Răng cửa giữa', N'Hàm trên', N'Bên trái', N'Răng cửa', N'Răng cửa giữa hàm trên bên trái, nằm cạnh đường giữa cung hàm.', N'Răng số 1 theo thứ tự FDI của cung hàm trên bên trái.'),
(22, N'Răng cửa bên', N'Hàm trên', N'Bên trái', N'Răng cửa', N'Răng cửa bên hàm trên bên trái, nằm phía ngoài răng cửa giữa.', N'Răng số 2 theo thứ tự FDI của cung hàm trên bên trái.'),
(23, N'Răng nanh', N'Hàm trên', N'Bên trái', N'Răng nanh', N'Răng nanh hàm trên bên trái, có thân răng nhọn.', N'Răng số 3 theo thứ tự FDI của cung hàm trên bên trái.'),
(24, N'Răng tiền hàm thứ nhất', N'Hàm trên', N'Bên trái', N'Răng tiền hàm', N'Răng tiền hàm thứ nhất hàm trên bên trái.', N'Răng số 4 theo thứ tự FDI của cung hàm trên bên trái.'),
(25, N'Răng tiền hàm thứ hai', N'Hàm trên', N'Bên trái', N'Răng tiền hàm', N'Răng tiền hàm thứ hai hàm trên bên trái.', N'Răng số 5 theo thứ tự FDI của cung hàm trên bên trái.'),
(26, N'Răng hàm lớn thứ nhất', N'Hàm trên', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ nhất hàm trên bên trái, đảm nhiệm chức năng nghiền thức ăn.', N'Răng số 6 theo thứ tự FDI của cung hàm trên bên trái.'),
(27, N'Răng hàm lớn thứ hai', N'Hàm trên', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ hai hàm trên bên trái.', N'Răng số 7 theo thứ tự FDI của cung hàm trên bên trái.'),
(28, N'Răng khôn', N'Hàm trên', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ ba hàm trên bên trái.', N'Răng số 8 theo thứ tự FDI của cung hàm trên bên trái.'),
(31, N'Răng cửa giữa', N'Hàm dưới', N'Bên trái', N'Răng cửa', N'Răng cửa giữa hàm dưới bên trái, nằm cạnh đường giữa cung hàm.', N'Răng số 1 theo thứ tự FDI của cung hàm dưới bên trái.'),
(32, N'Răng cửa bên', N'Hàm dưới', N'Bên trái', N'Răng cửa', N'Răng cửa bên hàm dưới bên trái, nằm phía ngoài răng cửa giữa.', N'Răng số 2 theo thứ tự FDI của cung hàm dưới bên trái.'),
(33, N'Răng nanh', N'Hàm dưới', N'Bên trái', N'Răng nanh', N'Răng nanh hàm dưới bên trái, có thân răng nhọn.', N'Răng số 3 theo thứ tự FDI của cung hàm dưới bên trái.'),
(34, N'Răng tiền hàm thứ nhất', N'Hàm dưới', N'Bên trái', N'Răng tiền hàm', N'Răng tiền hàm thứ nhất hàm dưới bên trái.', N'Răng số 4 theo thứ tự FDI của cung hàm dưới bên trái.'),
(35, N'Răng tiền hàm thứ hai', N'Hàm dưới', N'Bên trái', N'Răng tiền hàm', N'Răng tiền hàm thứ hai hàm dưới bên trái.', N'Răng số 5 theo thứ tự FDI của cung hàm dưới bên trái.'),
(36, N'Răng hàm lớn thứ nhất', N'Hàm dưới', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ nhất hàm dưới bên trái, đảm nhiệm chức năng nghiền thức ăn.', N'Răng số 6 theo thứ tự FDI của cung hàm dưới bên trái.'),
(37, N'Răng hàm lớn thứ hai', N'Hàm dưới', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ hai hàm dưới bên trái.', N'Răng số 7 theo thứ tự FDI của cung hàm dưới bên trái.'),
(38, N'Răng khôn', N'Hàm dưới', N'Bên trái', N'Răng hàm', N'Răng hàm lớn thứ ba hàm dưới bên trái.', N'Răng số 8 theo thứ tự FDI của cung hàm dưới bên trái.'),
(41, N'Răng cửa giữa', N'Hàm dưới', N'Bên phải', N'Răng cửa', N'Răng cửa giữa hàm dưới bên phải, nằm cạnh đường giữa cung hàm.', N'Răng số 1 theo thứ tự FDI của cung hàm dưới bên phải.'),
(42, N'Răng cửa bên', N'Hàm dưới', N'Bên phải', N'Răng cửa', N'Răng cửa bên hàm dưới bên phải, nằm phía ngoài răng cửa giữa.', N'Răng số 2 theo thứ tự FDI của cung hàm dưới bên phải.'),
(43, N'Răng nanh', N'Hàm dưới', N'Bên phải', N'Răng nanh', N'Răng nanh hàm dưới bên phải, có thân răng nhọn.', N'Răng số 3 theo thứ tự FDI của cung hàm dưới bên phải.'),
(44, N'Răng tiền hàm thứ nhất', N'Hàm dưới', N'Bên phải', N'Răng tiền hàm', N'Răng tiền hàm thứ nhất hàm dưới bên phải.', N'Răng số 4 theo thứ tự FDI của cung hàm dưới bên phải.'),
(45, N'Răng tiền hàm thứ hai', N'Hàm dưới', N'Bên phải', N'Răng tiền hàm', N'Răng tiền hàm thứ hai hàm dưới bên phải.', N'Răng số 5 theo thứ tự FDI của cung hàm dưới bên phải.'),
(46, N'Răng hàm lớn thứ nhất', N'Hàm dưới', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ nhất hàm dưới bên phải, đảm nhiệm chức năng nghiền thức ăn.', N'Răng số 6 theo thứ tự FDI của cung hàm dưới bên phải.'),
(47, N'Răng hàm lớn thứ hai', N'Hàm dưới', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ hai hàm dưới bên phải.', N'Răng số 7 theo thứ tự FDI của cung hàm dưới bên phải.'),
(48, N'Răng khôn', N'Hàm dưới', N'Bên phải', N'Răng hàm', N'Răng hàm lớn thứ ba hàm dưới bên phải.', N'Răng số 8 theo thứ tự FDI của cung hàm dưới bên phải.');

-- 9. LichHen (Có cột gioKham)
INSERT INTO LichHen (maLichHen, maKhachHang, maNhanVien, ngayHen, gioKham, trangThai, ghiChu) VALUES
('LH001', 'KH001', 'NV002', '2026-10-24', '08:30', N'Hoàn thành', N'Lấy cao răng'),
('LH002', 'KH002', 'NV003', '2026-10-24', '09:15', N'Đã xác nhận', N'Khám tổng quát'),
('LH003', 'KH003', 'NV002', '2026-10-24', '10:00', N'Chờ xác nhận', N'Trám răng'),
('LH004', 'KH004', 'NV001', '2026-10-24', '14:00', N'Đã xác nhận', N'Tư vấn chỉnh nha'),
('LH005', 'KH005', 'NV003', '2026-10-25', '15:30', N'Đã xác nhận', N'Tẩy trắng răng'),
('LH006', 'KH006', 'NV002', '2026-10-25', '09:00', N'Chờ xác nhận', N'Khám răng'),
('LH007', 'KH007', 'NV003', '2026-10-22', '10:30', N'Hoàn thành', N'Lấy cao răng'),
('LH008', 'KH008', 'NV002', '2026-10-23', '14:30', N'Hoàn thành', N'Trám răng'),
('LH009', 'KH009', 'NV001', '2026-10-26', '16:00', N'Đã xác nhận', N'Tư vấn nha khoa'),
('LH010', 'KH010', 'NV003', '2026-10-26', '08:00', N'Chờ xác nhận', N'Khám tổng quát');

-- 10 lịch hẹn mẫu bổ sung, dùng ngày tương đối để luôn gần ngày khởi tạo.
INSERT INTO LichHen (maLichHen, maKhachHang, maNhanVien, ngayHen, gioKham, trangThai, ghiChu) VALUES
('LH011', 'KH004', 'NV001', DATEADD(DAY, -2, CAST(GETDATE() AS DATE)), '08:15', N'Hoàn thành', N'Tái khám và kiểm tra răng'),
('LH012', 'KH009', 'NV002', DATEADD(DAY, -1, CAST(GETDATE() AS DATE)), '09:00', N'Đã xác nhận', N'Lấy cao răng'),
('LH013', 'KH002', 'NV003', CAST(GETDATE() AS DATE), '10:30', N'Chờ xác nhận', N'Khám tổng quát'),
('LH014', 'KH006', 'NV001', CAST(GETDATE() AS DATE), '13:45', N'Đã xác nhận', N'Tư vấn điều trị'),
('LH015', 'KH008', 'NV002', DATEADD(DAY, 1, CAST(GETDATE() AS DATE)), '08:45', N'Chờ xác nhận', N'Trám răng'),
('LH016', 'KH003', 'NV003', DATEADD(DAY, 2, CAST(GETDATE() AS DATE)), '09:30', N'Đã xác nhận', N'Tẩy trắng răng'),
('LH017', 'KH010', 'NV001', DATEADD(DAY, 3, CAST(GETDATE() AS DATE)), '11:00', N'Chờ xác nhận', N'Tư vấn chỉnh nha'),
('LH018', 'KH005', 'NV002', DATEADD(DAY, 4, CAST(GETDATE() AS DATE)), '14:15', N'Đã xác nhận', N'Khám răng định kỳ'),
('LH019', 'KH007', 'NV003', DATEADD(DAY, 5, CAST(GETDATE() AS DATE)), '15:00', N'Chờ xác nhận', N'Kiểm tra răng'),
('LH020', 'KH001', 'NV001', DATEADD(DAY, 6, CAST(GETDATE() AS DATE)), '16:30', N'Đã xác nhận', N'Tư vấn nha khoa');

UPDATE LichHen
SET trangThai = CASE
    WHEN ngayHen < CAST(GETDATE() AS DATE)
      OR (ngayHen = CAST(GETDATE() AS DATE)
          AND TRY_CONVERT(time, gioKham) < CAST(GETDATE() AS time)) THEN N'Đã hủy'
    WHEN ngayHen > CAST(GETDATE() AS DATE)
      AND trangThai = N'Đã xác nhận' THEN N'Chờ xác nhận'
    ELSE trangThai
END
WHERE ngayHen < CAST(GETDATE() AS DATE)
   OR (ngayHen = CAST(GETDATE() AS DATE)
       AND TRY_CONVERT(time, gioKham) < CAST(GETDATE() AS time))
   OR (ngayHen > CAST(GETDATE() AS DATE)
       AND trangThai = N'Đã xác nhận');

-- 10. HoSoBenhAn
INSERT INTO HoSoBenhAn (maBenhAn, maKhachHang, maNhanVien, ngayKham, ketQuaKham, chuanDoan, trangThai) VALUES
('BA001', 'KH001', 'NV002', '2026-10-24', N'Răng sạch sau điều trị', N'Cao răng', N'Hoàn thành'),
('BA002', 'KH002', 'NV003', '2026-10-23', N'Có một răng sâu nhẹ', N'Sâu răng', N'Đang điều trị'),
('BA003', 'KH003', 'NV002', '2026-10-22', N'Răng hàm có lỗ sâu', N'Sâu răng hàm', N'Đang điều trị'),
('BA004', 'KH004', 'NV001', '2026-10-21', N'Cần tư vấn chỉnh nha', N'Lệch khớp cắn', N'Đang điều trị'),
('BA005', 'KH005', 'NV003', '2026-10-20', N'Răng nhạy cảm nhẹ', N'Răng nhạy cảm', N'Hoàn thành'),
('BA006', 'KH007', 'NV002', '2026-10-19', N'Cao răng mức độ nhẹ', N'Cao răng', N'Hoàn thành'),
('BA007', 'KH008', 'NV003', '2026-10-23', N'Viêm lợi nhẹ', N'Viêm lợi', N'Đang điều trị');

-- 12. DANH MỤC THUỐC GỐC (GIỮ NGUYÊN BẢN 100%)
INSERT INTO NHOMTHUOC (MaNhomThuoc, TenNhomThuoc, MoTa) VALUES
('NT001', N'Kháng sinh', N'Thuốc kháng khuẩn sử dụng trong điều trị nhiễm khuẩn răng miệng'),
('NT002', N'Giảm đau - Hạ sốt', N'Thuốc hỗ trợ giảm đau và hạ sốt'),
('NT003', N'Kháng viêm', N'Thuốc hỗ trợ kiểm soát tình trạng viêm'),
('NT004', N'Sát khuẩn', N'Dung dịch sát khuẩn và vệ sinh khoang miệng'),
('NT005', N'Gây tê nha khoa', N'Thuốc sử dụng trong gây tê khi thực hiện thủ thuật'),
('NT006', N'Corticosteroid', N'Thuốc chống viêm corticosteroid');

INSERT INTO DANGBAOCHE (MaDangBaoChe, TenDangBaoChe, MoTa) VALUES
('DBC001', N'Viên nén', N'Thuốc dạng viên nén'),
('DBC002', N'Viên nang', N'Thuốc dạng viên nang'),
('DBC003', N'Dung dịch', N'Thuốc dạng dung dịch'),
('DBC004', N'Gel bôi', N'Thuốc dạng gel dùng tại chỗ'),
('DBC005', N'Ống tiêm', N'Thuốc dạng dung dịch tiêm'),
('DBC006', N'Viên sủi', N'Thuốc dạng viên sủi');

INSERT INTO DUONGDUNG (MaDuongDung, TenDuongDung, MoTa) VALUES
('DD001', N'Đường uống', N'Sử dụng thuốc qua đường uống'),
('DD002', N'Súc miệng', N'Sử dụng bằng cách súc miệng'),
('DD003', N'Dùng ngoài', N'Sử dụng trực tiếp tại vị trí cần điều trị'),
('DD004', N'Tiêm', N'Sử dụng bằng đường tiêm theo chỉ định chuyên môn'),
('DD005', N'Bôi tại chỗ', N'Sử dụng trực tiếp tại vùng cần điều trị');

-- Giá bán mẫu theo đơn vị kê đơn; tham khảo giá công khai cho cùng hoạt chất/hàm lượng/quy cách nếu có.
-- Một số thương hiệu/quy cách chưa có giá công khai phù hợp nên dùng giá mẫu để demo, cần rà lại trước khi vận hành thực tế.
INSERT INTO THUOC (
    MaThuoc, TenThuoc, HoatChatChinh,
    MaNhomThuoc, MaDangBaoChe, MaDuongDung,
    NhaSanXuat, NuocSanXuat, QuyCachDongGoi,
    MoTa, HinhAnh, TrangThai, GiaNhap, GiaBan
) VALUES
('TH001', N'Amoxicillin 500mg', N'Amoxicillin', 'NT001', 'DBC001', 'DD001', N'GSK', N'Việt Nam', N'Hộp 10 vỉ x 10 viên', N'Kháng sinh nhóm Penicillin, sử dụng trong một số trường hợp nhiễm khuẩn răng miệng theo chỉ định nha sĩ.', N'/img/thuoc/amoxicillin.png', 1, 75000, 78750),
('TH002', N'Metronidazole 250mg', N'Metronidazole', 'NT001', 'DBC001', 'DD001', N'Domesco', N'Việt Nam', N'Hộp 10 vỉ x 10 viên', N'Thuốc kháng khuẩn được sử dụng trong một số trường hợp nhiễm khuẩn kỵ khí.', N'/img/thuoc/metronidazole.png', 1, 35000, 36750),
('TH003', N'Clindamycin 300mg', N'Clindamycin', 'NT001', 'DBC002', 'DD001', N'Pfizer', N'Mỹ', N'Hộp 10 vỉ x 10 viên', N'Kháng sinh nhóm Lincosamide, sử dụng theo chỉ định chuyên môn.', N'/img/thuoc/clindamycin.png', 1, 180000, 189000),
('TH004', N'Paracetamol 500mg', N'Paracetamol', 'NT002', 'DBC001', 'DD001', N'Stada', N'Việt Nam', N'Hộp 10 vỉ x 10 viên', N'Thuốc giảm đau và hạ sốt.', N'/img/thuoc/paracetamol.png', 1, 30000, 31500),
('TH005', N'Ibuprofen 400mg', N'Ibuprofen', 'NT003', 'DBC001', 'DD001', N'Abbott', N'Mỹ', N'Hộp 10 vỉ x 10 viên', N'Thuốc giảm đau, kháng viêm không steroid.', N'/img/thuoc/ibuprofen.png', 1, 60000, 63000),
('TH006', N'Chlorhexidine 0.12%', N'Chlorhexidine', 'NT004', 'DBC003', 'DD002', N'Colgate', N'Mỹ', N'Chai 250ml', N'Dung dịch sát khuẩn khoang miệng, hỗ trợ kiểm soát mảng bám.', N'/img/thuoc/chlorhexidine.png', 1, 40000, 42000),
('TH007', N'Povidone Iodine 10%', N'Povidone Iodine', 'NT004', 'DBC003', 'DD003', N'Betadine', N'Việt Nam', N'Chai 100ml', N'Dung dịch sát khuẩn dùng ngoài.', N'/img/thuoc/povidone.png', 1, 15000, 15750),
('TH008', N'Dexamethasone 0.5mg', N'Dexamethasone', 'NT006', 'DBC001', 'DD001', N'Pharbaco', N'Việt Nam', N'Hộp 10 vỉ x 20 viên', N'Thuốc corticosteroid có tác dụng chống viêm.', N'/img/thuoc/dexamethasone.png', 1, 25000, 26250),
('TH009', N'Lidocaine 2%', N'Lidocaine', 'NT005', 'DBC005', 'DD004', N'Pharmaceutical', N'Việt Nam', N'Hộp 10 ống x 2ml', N'Thuốc gây tê tại chỗ sử dụng trong thủ thuật nha khoa.', N'/img/thuoc/lidocaine.png', 1, 30000, 31500),
('TH010', N'Gel Lidocaine 2%', N'Lidocaine', 'NT005', 'DBC004', 'DD005', N'Pharmaceutical', N'Việt Nam', N'Tuýp 15g - 30g', N'Chế phẩm gây tê tại chỗ dạng gel.', N'/img/thuoc/gel-lidocaine.png', 1, 40000, 42000);

INSERT INTO LoThuoc (MaThuoc, SoLo, HanSuDung, SoLuongTon, DonViTinh, GiaNhap, GiaBan, NhaCungCap, GhiChu) VALUES
('TH001', N'A101', DATEADD(DAY, 400, CAST(GETDATE() AS DATE)), 1200, N'Hộp', 75000, 78750, N'Công ty Dược phẩm ABC', N'Lô mẫu'),
('TH001', N'A102', DATEADD(DAY, 20, CAST(GETDATE() AS DATE)), 100, N'Hộp', 75000, 78750, N'Công ty Dược phẩm ABC', N'Lô mẫu'),
('TH002', N'MT2301', DATEADD(DAY, 300, CAST(GETDATE() AS DATE)), 120, N'Hộp', 35000, 36750, N'Công ty Dược phẩm ABC', N'Lô mẫu'),
('TH004', N'PA0907', DATEADD(DAY, -10, CAST(GETDATE() AS DATE)), 40, N'Hộp', 30000, 31500, N'Công ty Dược phẩm XYZ', N'Lô mẫu hết hạn'),
('TH004', N'PA1105', DATEADD(DAY, 500, CAST(GETDATE() AS DATE)), 500, N'Hộp', 30000, 31500, N'Công ty Dược phẩm XYZ', N'Lô mẫu'),
('TH009', N'LD77', DATEADD(DAY, 200, CAST(GETDATE() AS DATE)), 0, N'Hộp 10 ống', 30000, 31500, N'Công ty Dược phẩm ABC', N'Lô mẫu');

INSERT INTO THUOCLIEUDUNG (MaThuoc, DoiTuong, LieuDung, TanSuat, ThoiGianSuDung, HuongDanSuDung) VALUES
('TH001', N'Người lớn', N'Theo liều lượng được nha sĩ hoặc bác sĩ kê đơn', N'Theo chỉ định', N'Theo liệu trình được kê đơn', N'Uống thuốc theo đơn, tuân thủ đầy đủ liệu trình điều trị'),
('TH002', N'Người lớn', N'Theo liều lượng được nha sĩ hoặc bác sĩ kê đơn', N'Theo chỉ định', N'Theo liệu trình được kê đơn', N'Uống thuốc theo hướng dẫn của nhân viên y tế'),
('TH003', N'Người lớn', N'Theo liều lượng được nha sĩ hoặc bác sĩ kê đơn', N'Theo chỉ định', N'Theo liệu trình được kê đơn', N'Sử dụng đúng đơn thuốc, không tự ý ngừng thuốc'),
('TH004', N'Người lớn', N'Theo hướng dẫn sử dụng hoặc chỉ định của bác sĩ', N'Theo hướng dẫn', N'Tùy tình trạng sử dụng', N'Kiểm tra thành phần thuốc để tránh sử dụng đồng thời nhiều sản phẩm chứa Paracetamol'),
('TH005', N'Người lớn', N'Theo hướng dẫn sử dụng hoặc chỉ định của bác sĩ', N'Theo hướng dẫn', N'Tùy tình trạng sử dụng', N'Sử dụng theo hướng dẫn chuyên môn, lưu ý các chống chỉ định và cảnh báo của thuốc'),
('TH006', N'Người lớn', N'Theo hướng dẫn trên sản phẩm hoặc chỉ định của nha sĩ', N'Theo hướng dẫn', N'Theo liệu trình chăm sóc răng miệng', N'Dùng để súc miệng, không nuốt dung dịch'),
('TH007', N'Người lớn', N'Theo chỉ định của nhân viên y tế', N'Theo hướng dẫn', N'Tùy mục đích sử dụng', N'Dùng ngoài theo hướng dẫn chuyên môn, tránh tự ý sử dụng'),
('TH008', N'Người lớn', N'Theo đơn kê của bác sĩ', N'Theo chỉ định', N'Theo liệu trình được kê đơn', N'Không tự ý tăng giảm liều hoặc kéo dài thời gian sử dụng'),
('TH009', N'Người bệnh tại phòng khám', N'Do nha sĩ hoặc nhân viên y tế xác định', N'Tùy thủ thuật', N'Tùy quy trình điều trị', N'Thuốc tiêm gây tê, chỉ được sử dụng bởi nhân viên y tế có chuyên môn'),
('TH010', N'Người bệnh tại phòng khám', N'Theo chỉ định của nha sĩ', N'Tùy thủ thuật', N'Tùy quy trình điều trị', N'Gel gây tê tại chỗ, sử dụng theo hướng dẫn của nha sĩ');

INSERT INTO THUOCCHIDINH (MaThuoc, NoiDungChiDinh) VALUES
('TH001', N'Một số trường hợp nhiễm khuẩn răng miệng do vi khuẩn nhạy cảm.'),
('TH002', N'Một số trường hợp nhiễm khuẩn do vi khuẩn kỵ khí trong nha khoa.'),
('TH003', N'Một số trường hợp nhiễm khuẩn răng miệng khi có chỉ định phù hợp.'),
('TH004', N'Hỗ trợ giảm đau sau các thủ thuật nha khoa.'),
('TH005', N'Hỗ trợ giảm đau và viêm trong một số tình trạng nha khoa.'),
('TH006', N'Hỗ trợ kiểm soát vi khuẩn và mảng bám trong khoang miệng.'),
('TH007', N'Sát khuẩn ngoài da theo chỉ định chuyên môn.'),
('TH008', N'Một số tình trạng viêm cần điều trị bằng corticosteroid.'),
('TH009', N'Gây tê tại chỗ trong các thủ thuật nha khoa.'),
('TH010', N'Gây tê tại chỗ theo chỉ định chuyên môn.');

INSERT INTO THUOCLUUY (MaThuoc, LoaiLuuY, NoiDung) VALUES
('TH001', N'Chống chỉ định', N'Không sử dụng khi dị ứng với Penicillin hoặc thành phần thuốc.'),
('TH002', N'Lưu ý', N'Cần kiểm tra tương tác thuốc và tình trạng sức khỏe của bệnh nhân.'),
('TH003', N'Cảnh báo', N'Cần lưu ý nguy cơ viêm đại tràng liên quan đến kháng sinh.'),
('TH004', N'Cảnh báo', N'Tránh sử dụng đồng thời nhiều chế phẩm có chứa Paracetamol vượt liều cho phép.');

-- 13. DonThuoc
INSERT INTO DonThuoc (maDonThuoc, maBenhAn, maNhanVien, maKhachHang, maThuoc, tenThuoc, ngayKe, ghiChu, soLuong, cachDung) VALUES
('DT001', 'BA002', 'NV003', 'KH002', 'TH001', N'Paracetamol', '2026-10-23', N'Đơn thuốc mẫu', 6, N'Dùng theo chỉ định của bác sĩ'),
('DT002', 'BA003', 'NV002', 'KH003', 'TH004', N'Nước súc miệng', '2026-10-22', N'Vệ sinh răng miệng', 1, N'Sử dụng theo hướng dẫn'),
('DT003', 'BA007', 'NV003', 'KH008', 'TH003', N'Vitamin C', '2026-10-23', N'Đơn thuốc mẫu', 10, N'Dùng theo chỉ định của bác sĩ');

-- 14. HoaDon
INSERT INTO HoaDon (maHoaDon, maBenhAn, maKhachHang, maNhanVien, maKhuyenMai, ngayLap) VALUES
('HD001', 'BA001', 'KH001', 'NV002', 'KM001', '2026-10-24'),
('HD002', 'BA002', 'KH002', 'NV003', NULL, '2026-10-23'),
('HD003', 'BA003', 'KH003', 'NV002', 'KM002', '2026-10-22'),
('HD004', 'BA005', 'KH005', 'NV003', NULL, '2026-10-20'),
('HD005', 'BA006', 'KH007', 'NV002', 'KM001', '2026-10-19'),
('HD006', 'BA007', 'KH008', 'NV003', NULL, '2026-10-23');

-- 15. ChiTietHoaDon
INSERT INTO ChiTietHoaDon (maHoaDon, maDichVu, maVatTu, soLuong, donGia) VALUES
('HD001', 'DV001', 'VT001', 1, 200000.0),
('HD002', 'DV002', 'VT004', 1, 350000.0),
('HD003', 'DV002', 'VT004', 1, 350000.0),
('HD004', 'DV003', 'VT002', 1, 1500000.0),
('HD005', 'DV001', 'VT003', 1, 200000.0),
('HD006', 'DV005', 'VT005', 1, 100000.0);

-- 16. PhieuThanhToan
INSERT INTO PhieuThanhToan (maPhieu, maHoaDon, maKhachHang, maNhanVien, ngayThanhToan, hinhThucThanhToan, daThanhToan, soTienConLai, ghiChu) VALUES
('PTT001', 'HD001', 'KH001', 'NV004', '2026-10-24', N'Tiền mặt', 200000.0, 0.0, N'Đã thanh toán'),
('PTT002', 'HD002', 'KH002', 'NV004', '2026-10-23', N'Chuyển khoản', 350000.0, 0.0, N'Đã thanh toán'),
('PTT003', 'HD003', 'KH003', 'NV004', '2026-10-22', N'Tiền mặt', 0.0, 350000.0, N'Chưa thanh toán'),
('PTT004', 'HD004', 'KH005', 'NV004', '2026-10-20', N'Chuyển khoản', 1500000.0, 0.0, N'Đã thanh toán'),
('PTT005', 'HD005', 'KH007', 'NV004', '2026-10-19', N'Tiền mặt', 200000.0, 0.0, N'Đã thanh toán'),
('PTT006', 'HD006', 'KH008', 'NV004', '2026-10-23', N'Tiền mặt', 0.0, 100000.0, N'Chưa thanh toán');

-- Phiếu mẫu 7 ngày gần nhất để biểu đồ doanh thu có dữ liệu khi cài đặt lần đầu.
-- Ngày được tính từ ngày chạy script để luôn khớp với thời điểm khởi tạo.
INSERT INTO PhieuThanhToan (maPhieu, maHoaDon, maKhachHang, maNhanVien, ngayThanhToan, hinhThucThanhToan, daThanhToan, soTienConLai, ghiChu) VALUES
('PTT007', 'HD001', 'KH001', 'NV004', DATEADD(DAY, -6, CAST(GETDATE() AS DATE)), N'Tiền mặt', 200000.0, 0.0, N'Thanh toán mẫu'),
('PTT008', 'HD002', 'KH002', 'NV004', DATEADD(DAY, -5, CAST(GETDATE() AS DATE)), N'Chuyển khoản', 350000.0, 0.0, N'Thanh toán mẫu'),
('PTT009', 'HD003', 'KH003', 'NV004', DATEADD(DAY, -4, CAST(GETDATE() AS DATE)), N'Tiền mặt', 350000.0, 0.0, N'Thanh toán mẫu'),
('PTT010', 'HD004', 'KH005', 'NV004', DATEADD(DAY, -3, CAST(GETDATE() AS DATE)), N'Chuyển khoản', 1500000.0, 0.0, N'Thanh toán mẫu'),
('PTT011', 'HD005', 'KH007', 'NV004', DATEADD(DAY, -2, CAST(GETDATE() AS DATE)), N'Tiền mặt', 200000.0, 0.0, N'Thanh toán mẫu'),
('PTT012', 'HD006', 'KH008', 'NV004', DATEADD(DAY, -1, CAST(GETDATE() AS DATE)), N'Tiền mặt', 100000.0, 0.0, N'Thanh toán mẫu'),
('PTT013', 'HD001', 'KH001', 'NV004', CAST(GETDATE() AS DATE), N'Tiền mặt', 200000.0, 0.0, N'Thanh toán mẫu');

-- Dời dữ liệu phục vụ báo biểu về các ngày gần thời điểm khởi tạo.
-- Nhờ vậy báo cáo mặc định 30 ngày có nhiều mốc ngày và dữ liệu nhiều nha sĩ/dịch vụ.
UPDATE HoSoBenhAn
SET ngayKham = DATEADD(DAY, CASE maBenhAn
    WHEN 'BA001' THEN -1 WHEN 'BA002' THEN -3 WHEN 'BA003' THEN -5
    WHEN 'BA004' THEN -8 WHEN 'BA005' THEN -12 WHEN 'BA006' THEN -18
    WHEN 'BA007' THEN -22 END, CAST(GETDATE() AS DATE))
WHERE maBenhAn IN ('BA001','BA002','BA003','BA004','BA005','BA006','BA007');

UPDATE HoaDon
SET ngayLap = DATEADD(DAY, CASE maHoaDon
    WHEN 'HD001' THEN -1 WHEN 'HD002' THEN -3 WHEN 'HD003' THEN -5
    WHEN 'HD004' THEN -12 WHEN 'HD005' THEN -18 WHEN 'HD006' THEN -22 END, CAST(GETDATE() AS DATE))
WHERE maHoaDon IN ('HD001','HD002','HD003','HD004','HD005','HD006');

UPDATE DonThuoc
SET ngayKe = DATEADD(DAY, CASE maDonThuoc
    WHEN 'DT001' THEN -3 WHEN 'DT002' THEN -5 WHEN 'DT003' THEN -22 END, CAST(GETDATE() AS DATE))
WHERE maDonThuoc IN ('DT001','DT002','DT003');

-- Bổ sung các đơn thuốc mẫu đa dạng theo thuốc, nha sĩ, số lượng và ngày kê.
INSERT INTO DonThuoc (maDonThuoc, maBenhAn, maNhanVien, maKhachHang, maThuoc, tenThuoc, ngayKe, ghiChu, soLuong, cachDung)
SELECT V.maDonThuoc, V.maBenhAn, V.maNhanVien, V.maKhachHang, V.maThuoc, T.TenThuoc,
       DATEADD(DAY, -V.soNgayTruoc, CAST(GETDATE() AS DATE)), N'Dữ liệu mẫu báo biểu', V.soLuong, N'Dùng theo chỉ định của bác sĩ'
FROM (VALUES
    ('DT101','BA001','NV002','KH001','TH001',  6,  1),
    ('DT102','BA002','NV003','KH002','TH002', 10,  2),
    ('DT103','BA003','NV002','KH003','TH004',  1,  4),
    ('DT104','BA004','NV001','KH004','TH003', 12,  6),
    ('DT105','BA005','NV003','KH005','TH005',  8,  8),
    ('DT106','BA006','NV002','KH007','TH006',  2, 10),
    ('DT107','BA007','NV003','KH008','TH007',  5, 12),
    ('DT108','BA001','NV002','KH001','TH008',  3, 14),
    ('DT109','BA002','NV003','KH002','TH009',  2, 17),
    ('DT110','BA003','NV002','KH003','TH010',  1, 20),
    ('DT111','BA005','NV003','KH005','TH001', 14, 24),
    ('DT112','BA007','NV003','KH008','TH004',  2, 28)
) V(maDonThuoc,maBenhAn,maNhanVien,maKhachHang,maThuoc,soLuong,soNgayTruoc)
JOIN THUOC T ON T.MaThuoc=V.maThuoc;
GO

-- Các hóa đơn mẫu đã được tính điểm trong dữ liệu ban đầu, không cộng lại khi chạy giao dịch mới.
UPDATE h
SET diemDaCong = 1
FROM HoaDon h
WHERE EXISTS (SELECT 1 FROM PhieuThanhToan p WHERE p.maHoaDon = h.maHoaDon AND p.daThanhToan > 0);
GO

-- Điểm chỉ được cập nhật tự động trong trigger thanh toán.
CREATE TRIGGER dbo.TR_KhachHang_BaoVeDiemTichLuy
ON dbo.KhachHang
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF UPDATE(diemTichLuy)
       AND ISNULL(TRY_CONVERT(INT, SESSION_CONTEXT(N'capNhatDiemTuThanhToan')), 0) <> 1
       AND EXISTS (
           SELECT 1 FROM inserted i
           JOIN deleted d ON d.maKhachHang = i.maKhachHang
           WHERE ISNULL(i.diemTichLuy, 0) <> ISNULL(d.diemTichLuy, 0)
       )
    BEGIN
        ;THROW 51001, N'Điểm tích lũy chỉ được cộng tự động khi thanh toán hóa đơn.', 1;
    END
END;
GO

-- Cộng điểm đúng một lần khi hóa đơn đã thanh toán đủ. 50.000 đồng = 1 điểm.
CREATE TRIGGER dbo.TR_PhieuThanhToan_CongDiemKhachHang
ON dbo.PhieuThanhToan
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @HoaDonDuocCong TABLE (
        maBenhAn VARCHAR(20),
        maKhachHang VARCHAR(20),
        tongTienTruocGiam DECIMAL(18,2)
    );

    ;WITH BenhAnLienQuan AS (
        SELECT DISTINCT h.maBenhAn
        FROM inserted i JOIN dbo.HoaDon h ON h.maHoaDon=i.maHoaDon
        WHERE h.maBenhAn IS NOT NULL
    ), TinhTrangHoaDon AS (
        SELECT h.maHoaDon,h.maBenhAn,h.maKhachHang,h.tongThanhToan,h.tongTienTruocGiam,
               ISNULL(SUM(p.daThanhToan),0) AS daThu
        FROM dbo.HoaDon h
        JOIN BenhAnLienQuan b ON b.maBenhAn=h.maBenhAn
        LEFT JOIN dbo.PhieuThanhToan p ON p.maHoaDon=h.maHoaDon
        GROUP BY h.maHoaDon,h.maBenhAn,h.maKhachHang,h.tongThanhToan,h.tongTienTruocGiam
    ), BenhAnDaThanhToan AS (
        SELECT maBenhAn
        FROM TinhTrangHoaDon
        GROUP BY maBenhAn
        HAVING MIN(CASE WHEN daThu>=tongThanhToan THEN 1 ELSE 0 END)=1
    )
    UPDATE h
    SET diemDaCong = 1
    OUTPUT inserted.maBenhAn,inserted.maKhachHang,inserted.tongTienTruocGiam
    INTO @HoaDonDuocCong(maBenhAn,maKhachHang,tongTienTruocGiam)
    FROM dbo.HoaDon h WITH (UPDLOCK, ROWLOCK)
    JOIN BenhAnDaThanhToan d ON d.maBenhAn=h.maBenhAn
    WHERE h.diemDaCong=0;

    IF EXISTS (SELECT 1 FROM @HoaDonDuocCong WHERE tongTienTruocGiam>0)
    BEGIN
        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan', @value=1;

        UPDATE kh
        SET diemTichLuy = kh.diemTichLuy + d.diemCong
        FROM dbo.KhachHang kh
        JOIN (
            SELECT maKhachHang,CONVERT(INT,FLOOR(SUM(tongTienTruocGiam)/50000.0)) AS diemCong
            FROM @HoaDonDuocCong GROUP BY maKhachHang
        ) d ON d.maKhachHang = kh.maKhachHang;

        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan', @value=NULL;
    END
END;
GO






 


-- ============================================================================
-- GỘP TỪ FILE: danhmuc_combobox.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF OBJECT_ID(N'dbo.NHOMTHUOC', N'U') IS NULL
    CREATE TABLE dbo.NHOMTHUOC (MaNhomThuoc VARCHAR(10) NOT NULL PRIMARY KEY, TenNhomThuoc NVARCHAR(100) NOT NULL UNIQUE, MoTa NVARCHAR(500) NULL);
IF OBJECT_ID(N'dbo.DANGBAOCHE', N'U') IS NULL
    CREATE TABLE dbo.DANGBAOCHE (MaDangBaoChe VARCHAR(10) NOT NULL PRIMARY KEY, TenDangBaoChe NVARCHAR(100) NOT NULL UNIQUE, MoTa NVARCHAR(255) NULL);
IF OBJECT_ID(N'dbo.DUONGDUNG', N'U') IS NULL
    CREATE TABLE dbo.DUONGDUNG (MaDuongDung VARCHAR(10) NOT NULL PRIMARY KEY, TenDuongDung NVARCHAR(100) NOT NULL UNIQUE, MoTa NVARCHAR(255) NULL);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC)
    INSERT dbo.NHOMTHUOC VALUES ('NT001', N'Kháng sinh', N''), ('NT002', N'Giảm đau - Hạ sốt', N''), ('NT003', N'Kháng viêm', N''), ('NT004', N'Sát khuẩn', N''), ('NT005', N'Gây tê nha khoa', N''), ('NT006', N'Corticosteroid', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE)
    INSERT dbo.DANGBAOCHE VALUES ('DBC001', N'Viên nén', N''), ('DBC002', N'Viên nang', N''), ('DBC003', N'Dung dịch', N''), ('DBC004', N'Gel bôi', N''), ('DBC005', N'Ống tiêm', N''), ('DBC006', N'Viên sủi', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG)
    INSERT dbo.DUONGDUNG VALUES ('DD001', N'Đường uống', N''), ('DD002', N'Súc miệng', N''), ('DD003', N'Dùng ngoài', N''), ('DD004', N'Tiêm', N''), ('DD005', N'Bôi tại chỗ', N'');
GO

IF OBJECT_ID(N'dbo.DanhMucLoaiDieuTri', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DanhMucLoaiDieuTri (
        maLoaiDieuTri VARCHAR(10) NOT NULL PRIMARY KEY,
        tenLoaiDieuTri NVARCHAR(80) NOT NULL UNIQUE,
        moTa NVARCHAR(255) NULL,
        trangThai BIT NOT NULL CONSTRAINT DF_DanhMucLoaiDieuTri_trangThai DEFAULT 1
    );
END;
GO
IF NOT EXISTS (SELECT 1 FROM dbo.DanhMucLoaiDieuTri)
    INSERT dbo.DanhMucLoaiDieuTri (maLoaiDieuTri, tenLoaiDieuTri) VALUES
    ('LDT001', N'Nha khoa tổng quát'), ('LDT002', N'Thẩm mỹ'), ('LDT003', N'Chỉnh nha'),
    ('LDT004', N'Tiểu phẫu'), ('LDT005', N'Phục hình sứ');
GO

IF OBJECT_ID(N'dbo.DanhMucGioiTinh', N'U') IS NOT NULL
    DROP TABLE dbo.DanhMucGioiTinh;
GO

-- ============================================================================
-- GỘP TỪ FILE: danhmucchucvu.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF OBJECT_ID(N'dbo.ChucVu', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ChucVu (
        tenChucVu NVARCHAR(50) NOT NULL PRIMARY KEY,
        moTa NVARCHAR(255) NULL,
        trangThai BIT NOT NULL CONSTRAINT DF_ChucVu_trangThai DEFAULT 1
    );
END;
GO

MERGE dbo.ChucVu AS target
USING (VALUES
    (N'Nha sĩ trưởng'), (N'Nha sĩ'), (N'Y tá'), (N'Lễ tân'), (N'Quản lý'), (N'Admin')
) AS source(tenChucVu)
ON target.tenChucVu = source.tenChucVu
WHEN NOT MATCHED THEN INSERT (tenChucVu) VALUES (source.tenChucVu);
GO

INSERT INTO dbo.ChucVu (tenChucVu)
SELECT DISTINCT nv.chucVu
FROM dbo.NhanVien nv
WHERE nv.chucVu IS NOT NULL AND LTRIM(RTRIM(nv.chucVu)) <> N''
  AND NOT EXISTS (SELECT 1 FROM dbo.ChucVu cv WHERE cv.tenChucVu = nv.chucVu);
GO

INSERT INTO dbo.ChucVu (tenChucVu)
SELECT DISTINCT tk.quyen
FROM dbo.TaiKhoan tk
WHERE tk.quyen IS NOT NULL AND LTRIM(RTRIM(tk.quyen)) <> N''
  AND NOT EXISTS (SELECT 1 FROM dbo.ChucVu cv WHERE cv.tenChucVu = tk.quyen);
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_NhanVien_ChucVu')
    ALTER TABLE dbo.NhanVien ADD CONSTRAINT FK_NhanVien_ChucVu
        FOREIGN KEY (chucVu) REFERENCES dbo.ChucVu(tenChucVu);
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_TaiKhoan_ChucVu')
    ALTER TABLE dbo.TaiKhoan ADD CONSTRAINT FK_TaiKhoan_ChucVu
        FOREIGN KEY (quyen) REFERENCES dbo.ChucVu(tenChucVu);
GO

IF COL_LENGTH(N'dbo.NhanVien', N'hinhAnh') IS NULL
    ALTER TABLE dbo.NhanVien ADD hinhAnh NVARCHAR(1000) NULL;
GO
IF COL_LENGTH(N'dbo.HoaDon', N'loaiHoaDon') IS NULL
    ALTER TABLE dbo.HoaDon ADD loaiHoaDon NVARCHAR(40) NOT NULL
        CONSTRAINT DF_HoaDon_loaiHoaDon DEFAULT N'Hóa đơn khám chữa bệnh';
GO

-- ============================================================================
-- GỘP TỪ FILE: danhmucthuoc.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF OBJECT_ID(N'dbo.NHOMTHUOC', N'U') IS NULL
    CREATE TABLE dbo.NHOMTHUOC (
        MaNhomThuoc VARCHAR(10) NOT NULL PRIMARY KEY,
        TenNhomThuoc NVARCHAR(100) NOT NULL UNIQUE,
        MoTa NVARCHAR(500) NULL
    );
GO
IF OBJECT_ID(N'dbo.DANGBAOCHE', N'U') IS NULL
    CREATE TABLE dbo.DANGBAOCHE (
        MaDangBaoChe VARCHAR(10) NOT NULL PRIMARY KEY,
        TenDangBaoChe NVARCHAR(100) NOT NULL UNIQUE,
        MoTa NVARCHAR(255) NULL
    );
GO
IF OBJECT_ID(N'dbo.DUONGDUNG', N'U') IS NULL
    CREATE TABLE dbo.DUONGDUNG (
        MaDuongDung VARCHAR(10) NOT NULL PRIMARY KEY,
        TenDuongDung NVARCHAR(100) NOT NULL UNIQUE,
        MoTa NVARCHAR(255) NULL
    );
GO

IF OBJECT_ID(N'dbo.THUOC', N'U') IS NULL
    CREATE TABLE dbo.THUOC (
        MaThuoc VARCHAR(20) NOT NULL PRIMARY KEY,
        TenThuoc NVARCHAR(200) NOT NULL,
        HoatChatChinh NVARCHAR(200) NOT NULL,
        MaNhomThuoc VARCHAR(10) NOT NULL,
        MaDangBaoChe VARCHAR(10) NOT NULL,
        MaDuongDung VARCHAR(10) NOT NULL,
        NhaSanXuat NVARCHAR(150) NULL,
        NuocSanXuat NVARCHAR(100) NULL,
        GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaNhap DEFAULT 1000,
        GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaBan DEFAULT 1000,
        QuyCachDongGoi NVARCHAR(150) NULL,
        MoTa NVARCHAR(1000) NULL,
        HinhAnh NVARCHAR(500) NULL,
        TrangThai BIT NOT NULL CONSTRAINT DF_THUOC_TrangThai DEFAULT 1,
        CONSTRAINT FK_THUOC_NHOMTHUOC FOREIGN KEY (MaNhomThuoc) REFERENCES dbo.NHOMTHUOC(MaNhomThuoc),
        CONSTRAINT FK_THUOC_DANGBAOCHE FOREIGN KEY (MaDangBaoChe) REFERENCES dbo.DANGBAOCHE(MaDangBaoChe),
        CONSTRAINT FK_THUOC_DUONGDUNG FOREIGN KEY (MaDuongDung) REFERENCES dbo.DUONGDUNG(MaDuongDung)
    );
GO

IF COL_LENGTH('dbo.THUOC', 'GiaNhap') IS NULL
    ALTER TABLE dbo.THUOC ADD GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaNhap DEFAULT 1000;
GO

IF COL_LENGTH('dbo.THUOC', 'GiaBan') IS NULL
    ALTER TABLE dbo.THUOC ADD GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaBan DEFAULT 0;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT001') INSERT dbo.NHOMTHUOC VALUES ('NT001', N'Kháng sinh', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT002') INSERT dbo.NHOMTHUOC VALUES ('NT002', N'Giảm đau - Hạ sốt', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT003') INSERT dbo.NHOMTHUOC VALUES ('NT003', N'Kháng viêm', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT004') INSERT dbo.NHOMTHUOC VALUES ('NT004', N'Sát khuẩn', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT005') INSERT dbo.NHOMTHUOC VALUES ('NT005', N'Gây tê nha khoa', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.NHOMTHUOC WHERE MaNhomThuoc='NT006') INSERT dbo.NHOMTHUOC VALUES ('NT006', N'Corticosteroid', N'');
GO

IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC001') INSERT dbo.DANGBAOCHE VALUES ('DBC001', N'Viên nén', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC002') INSERT dbo.DANGBAOCHE VALUES ('DBC002', N'Viên nang', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC003') INSERT dbo.DANGBAOCHE VALUES ('DBC003', N'Dung dịch', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC004') INSERT dbo.DANGBAOCHE VALUES ('DBC004', N'Gel bôi', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC005') INSERT dbo.DANGBAOCHE VALUES ('DBC005', N'Ống tiêm', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DANGBAOCHE WHERE MaDangBaoChe='DBC006') INSERT dbo.DANGBAOCHE VALUES ('DBC006', N'Viên sủi', N'');
GO

IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG WHERE MaDuongDung='DD001') INSERT dbo.DUONGDUNG VALUES ('DD001', N'Đường uống', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG WHERE MaDuongDung='DD002') INSERT dbo.DUONGDUNG VALUES ('DD002', N'Súc miệng', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG WHERE MaDuongDung='DD003') INSERT dbo.DUONGDUNG VALUES ('DD003', N'Dùng ngoài', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG WHERE MaDuongDung='DD004') INSERT dbo.DUONGDUNG VALUES ('DD004', N'Tiêm', N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DUONGDUNG WHERE MaDuongDung='DD005') INSERT dbo.DUONGDUNG VALUES ('DD005', N'Bôi tại chỗ', N'');
GO

-- ============================================================================
-- GỘP TỪ FILE: migration_chuc_vu_quyen.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF OBJECT_ID(N'dbo.ChucVu', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ChucVu (
        tenChucVu NVARCHAR(50) NOT NULL CONSTRAINT PK_ChucVu PRIMARY KEY,
        moTa NVARCHAR(255) NULL,
        trangThai BIT NOT NULL CONSTRAINT DF_ChucVu_trangThai DEFAULT 1
    );
END;
GO

MERGE dbo.ChucVu AS target
USING (VALUES (N'Nha sĩ trưởng'),(N'Nha sĩ'),(N'Y tá'),(N'Lễ tân'),(N'Quản lý'),(N'Admin')) source(tenChucVu)
ON target.tenChucVu=source.tenChucVu
WHEN NOT MATCHED THEN INSERT(tenChucVu) VALUES(source.tenChucVu);
GO

INSERT INTO dbo.ChucVu(tenChucVu)
SELECT DISTINCT roleName.tenChucVu
FROM (
    SELECT chucVu AS tenChucVu FROM dbo.NhanVien WHERE chucVu IS NOT NULL AND LTRIM(RTRIM(chucVu))<>N''
    UNION
    SELECT quyen FROM dbo.TaiKhoan WHERE quyen IS NOT NULL AND LTRIM(RTRIM(quyen))<>N''
) roleName
WHERE NOT EXISTS(SELECT 1 FROM dbo.ChucVu cv WHERE cv.tenChucVu=roleName.tenChucVu);
GO

-- Chỉ tài khoản admin cố định được giữ chức vụ Admin.
IF (SELECT COUNT(*) FROM dbo.TaiKhoan WHERE LOWER(tenDN)='admin') > 1
    THROW 50002, N'Cơ sở dữ liệu có nhiều tài khoản tên admin khác kiểu chữ; cần hợp nhất trước khi áp dụng.', 1;
UPDATE dbo.TaiKhoan SET tenDN='admin'
WHERE LOWER(tenDN)='admin' AND tenDN COLLATE Latin1_General_100_BIN2 <> 'admin';
UPDATE dbo.NhanVien SET chucVu=N'Lễ tân'
WHERE UPPER(LTRIM(RTRIM(ISNULL(chucVu,N''))))=N'ADMIN';
UPDATE dbo.TaiKhoan SET quyen=N'Lễ tân'
WHERE UPPER(LTRIM(RTRIM(ISNULL(quyen,N''))))=N'ADMIN' AND LOWER(tenDN)<>'admin';
UPDATE dbo.TaiKhoan SET quyen=N'Admin' WHERE LOWER(tenDN)='admin';
GO

IF NOT EXISTS (SELECT 1 FROM dbo.TaiKhoan WHERE LOWER(tenDN)='admin')
    THROW 50001, N'Cần có tài khoản admin cố định trước khi áp dụng phân quyền chức vụ.', 1;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_NhanVien_ChucVu')
    ALTER TABLE dbo.NhanVien ADD CONSTRAINT FK_NhanVien_ChucVu
        FOREIGN KEY(chucVu) REFERENCES dbo.ChucVu(tenChucVu);
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_NhanVien_NotAdminRole')
    ALTER TABLE dbo.NhanVien WITH CHECK ADD CONSTRAINT CK_NhanVien_NotAdminRole
        CHECK (chucVu IS NULL OR UPPER(LTRIM(RTRIM(chucVu)))<>'ADMIN');
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_TaiKhoan_ChucVu')
    ALTER TABLE dbo.TaiKhoan ADD CONSTRAINT FK_TaiKhoan_ChucVu
        FOREIGN KEY(quyen) REFERENCES dbo.ChucVu(tenChucVu);
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name=N'CK_TaiKhoan_AdminRole')
    ALTER TABLE dbo.TaiKhoan WITH CHECK ADD CONSTRAINT CK_TaiKhoan_AdminRole
        CHECK ((LOWER(tenDN)='admin' AND tenDN COLLATE Latin1_General_100_BIN2='admin'
                    AND quyen IS NOT NULL AND UPPER(LTRIM(RTRIM(quyen)))='ADMIN') OR
               (LOWER(tenDN)<>'admin' AND (quyen IS NULL OR UPPER(LTRIM(RTRIM(quyen)))<>'ADMIN')));
GO

IF OBJECT_ID(N'dbo.ChucVuQuyen', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ChucVuQuyen (
        tenChucVu NVARCHAR(50) NOT NULL,
        maQuyen NVARCHAR(40) NOT NULL,
        CONSTRAINT PK_ChucVuQuyen PRIMARY KEY (tenChucVu, maQuyen),
        CONSTRAINT FK_ChucVuQuyen_ChucVu FOREIGN KEY (tenChucVu)
            REFERENCES dbo.ChucVu(tenChucVu) ON UPDATE CASCADE ON DELETE CASCADE
    );
END;
GO

INSERT INTO dbo.ChucVuQuyen(tenChucVu, maQuyen)
SELECT p.tenChucVu, p.maQuyen
FROM (VALUES
    (N'Nha sĩ trưởng',N'D_BA'),(N'Nha sĩ trưởng',N'D_GOI'),(N'Nha sĩ trưởng',N'D_KM'),(N'Nha sĩ trưởng',N'D_LLV'),(N'Nha sĩ trưởng',N'D_NV'),(N'Nha sĩ trưởng',N'BOOK'),(N'Nha sĩ trưởng',N'S_KH'),(N'Nha sĩ trưởng',N'S_KM'),(N'Nha sĩ trưởng',N'S_KHO'),(N'Nha sĩ trưởng',N'ST_DV'),
    (N'Nha sĩ',N'D_BA'),(N'Nha sĩ',N'D_GOI'),(N'Nha sĩ',N'D_KM'),(N'Nha sĩ',N'D_LLV'),(N'Nha sĩ',N'BOOK'),(N'Nha sĩ',N'S_KH'),(N'Nha sĩ',N'S_KM'),(N'Nha sĩ',N'S_KHO'),
    (N'Lễ tân',N'D_GOI'),(N'Lễ tân',N'D_KM'),(N'Lễ tân',N'D_LLV'),(N'Lễ tân',N'BOOK'),(N'Lễ tân',N'PAY'),(N'Lễ tân',N'S_KH'),(N'Lễ tân',N'S_KM'),(N'Lễ tân',N'ST_DT'),(N'Lễ tân',N'ST_KH'),
    (N'Y tá',N'D_BA'),(N'Y tá',N'D_KHO'),(N'Y tá',N'D_LLV'),(N'Y tá',N'S_KH'),(N'Y tá',N'S_KHO'),
    (N'Quản lý',N'HOME'),(N'Quản lý',N'ACCOUNT'),(N'Quản lý',N'HELP'),(N'Quản lý',N'D_BA'),(N'Quản lý',N'D_GOI'),(N'Quản lý',N'D_KM'),(N'Quản lý',N'D_LLV'),(N'Quản lý',N'D_KHO'),(N'Quản lý',N'D_NV'),(N'Quản lý',N'BOOK'),(N'Quản lý',N'PAY'),(N'Quản lý',N'S_KH'),(N'Quản lý',N'S_KM'),(N'Quản lý',N'S_KHO'),(N'Quản lý',N'ST_DT'),(N'Quản lý',N'ST_KH'),(N'Quản lý',N'ST_DV'),(N'Quản lý',N'ST_KHO'),
    (N'Admin',N'HOME'),(N'Admin',N'ACCOUNT'),(N'Admin',N'HELP'),(N'Admin',N'D_BA'),(N'Admin',N'D_GOI'),(N'Admin',N'D_KM'),(N'Admin',N'D_LLV'),(N'Admin',N'D_KHO'),(N'Admin',N'D_NV'),(N'Admin',N'BOOK'),(N'Admin',N'PAY'),(N'Admin',N'S_KH'),(N'Admin',N'S_KM'),(N'Admin',N'S_KHO'),(N'Admin',N'ST_DT'),(N'Admin',N'ST_KH'),(N'Admin',N'ST_DV'),(N'Admin',N'ST_KHO')
) p(tenChucVu,maQuyen)
WHERE EXISTS (SELECT 1 FROM dbo.ChucVu cv WHERE cv.tenChucVu=p.tenChucVu)
  AND NOT EXISTS (SELECT 1 FROM dbo.ChucVuQuyen q WHERE q.tenChucVu=p.tenChucVu AND q.maQuyen=p.maQuyen);
GO

-- ============================================================================
-- GỘP TỪ FILE: migration_gia_thuoc_vattu.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF COL_LENGTH('dbo.THUOC', 'GiaNhap') IS NULL
    ALTER TABLE dbo.THUOC
    ADD GiaNhap DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_THUOC_GiaNhap DEFAULT 1000;
GO

IF COL_LENGTH('dbo.THUOC', 'GiaBan') IS NULL
    ALTER TABLE dbo.THUOC ADD GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_THUOC_GiaBan DEFAULT 0;
GO

IF OBJECT_ID(N'dbo.LoThuoc', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.LoThuoc (
        MaThuoc VARCHAR(20) NOT NULL,
        SoLo NVARCHAR(50) NOT NULL,
        HanSuDung DATE NULL,
        SoLuongTon INT NOT NULL CONSTRAINT DF_LoThuoc_SoLuongTon DEFAULT 0,
        DonViTinh NVARCHAR(100) NOT NULL CONSTRAINT DF_LoThuoc_DonViTinh DEFAULT N'Đơn vị',
        GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaNhap DEFAULT 1000,
        GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaBan DEFAULT 1000,
        NhaCungCap NVARCHAR(200) NULL,
        GhiChu NVARCHAR(500) NULL,
        NgayTao DATETIME2 NOT NULL CONSTRAINT DF_LoThuoc_NgayTao DEFAULT SYSDATETIME(),
        CONSTRAINT PK_LoThuoc PRIMARY KEY (MaThuoc, SoLo),
        CONSTRAINT FK_LoThuoc_THUOC FOREIGN KEY (MaThuoc) REFERENCES dbo.THUOC(MaThuoc),
        CONSTRAINT CK_LoThuoc_Gia CHECK (SoLuongTon >= 0 AND GiaNhap > 0 AND GiaBan >= 0)
    );
END;
GO

-- Cho phép chỉ định lấy cao răng không gắn với một răng cụ thể trên CSDL đã có.
IF OBJECT_ID(N'dbo.ChiTietChiDinh', N'U') IS NOT NULL
   AND COL_LENGTH(N'dbo.ChiTietChiDinh', N'maRang') IS NOT NULL
BEGIN
    ALTER TABLE dbo.ChiTietChiDinh ALTER COLUMN maRang INT NULL;
END;
GO

IF OBJECT_ID(N'dbo.ChiTietChiDinhVatTu', N'U') IS NULL
   AND OBJECT_ID(N'dbo.ChiTietChiDinh', N'U') IS NOT NULL
   AND OBJECT_ID(N'dbo.VatTu', N'U') IS NOT NULL
BEGIN
    CREATE TABLE dbo.ChiTietChiDinhVatTu (
        maChiDinh INT NOT NULL,
        maVatTu VARCHAR(20) NOT NULL,
        soLuong INT NOT NULL,
        donGia DECIMAL(18,2) NOT NULL,
        CONSTRAINT PK_ChiTietChiDinhVatTu PRIMARY KEY (maChiDinh, maVatTu),
        CONSTRAINT FK_ChiTietChiDinhVatTu_ChiDinh FOREIGN KEY (maChiDinh) REFERENCES dbo.ChiTietChiDinh(maChiDinh) ON DELETE CASCADE,
        CONSTRAINT FK_ChiTietChiDinhVatTu_VatTu FOREIGN KEY (maVatTu) REFERENCES dbo.VatTu(maVatTu),
        CONSTRAINT CK_ChiTietChiDinhVatTu_SoLuong CHECK (soLuong > 0 AND donGia >= 0)
    );
END;
GO

IF OBJECT_ID(N'dbo.ChiTietHoaDonDichVu', N'U') IS NULL
   AND OBJECT_ID(N'dbo.HoaDon', N'U') IS NOT NULL
   AND OBJECT_ID(N'dbo.DichVu', N'U') IS NOT NULL
BEGIN
    CREATE TABLE dbo.ChiTietHoaDonDichVu (
        maHoaDon VARCHAR(20) NOT NULL,
        maDichVu VARCHAR(20) NOT NULL,
        soLuong INT NOT NULL,
        donGia DECIMAL(18,2) NOT NULL,
        CONSTRAINT PK_ChiTietHoaDonDichVu PRIMARY KEY (maHoaDon,maDichVu),
        CONSTRAINT FK_ChiTietHoaDonDichVu_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon(maHoaDon),
        CONSTRAINT FK_ChiTietHoaDonDichVu_DichVu FOREIGN KEY (maDichVu) REFERENCES dbo.DichVu(maDichVu),
        CONSTRAINT CK_ChiTietHoaDonDichVu_SoLuong CHECK (soLuong>0 AND donGia>=0)
    );
END;
GO


-- Giá nhập theo bảng giá người dùng cung cấp; giá bán cao hơn đúng 5%.
IF OBJECT_ID(N'dbo.AppMigrationHistory',N'U') IS NULL
    CREATE TABLE dbo.AppMigrationHistory(
        migrationCode NVARCHAR(100) NOT NULL PRIMARY KEY,
        appliedAt DATETIME2 NOT NULL CONSTRAINT DF_AppMigrationHistory_appliedAt DEFAULT SYSDATETIME()
    );
GO

IF NOT EXISTS(SELECT 1 FROM dbo.AppMigrationHistory WHERE migrationCode=N'MED_PRICES_5_PERCENT_2026')
BEGIN
UPDATE t
SET GiaNhap=p.GiaNhap, GiaBan=CAST(p.GiaNhap*1.05 AS DECIMAL(18,2))
FROM dbo.THUOC t
JOIN (VALUES
    ('TH001',CAST(75000 AS DECIMAL(18,2))),
    ('TH002',CAST(35000 AS DECIMAL(18,2))),
    ('TH003',CAST(180000 AS DECIMAL(18,2))),
    ('TH004',CAST(30000 AS DECIMAL(18,2))),
    ('TH005',CAST(60000 AS DECIMAL(18,2))),
    ('TH006',CAST(40000 AS DECIMAL(18,2))),
    ('TH007',CAST(15000 AS DECIMAL(18,2))),
    ('TH008',CAST(25000 AS DECIMAL(18,2))),
    ('TH009',CAST(30000 AS DECIMAL(18,2))),
    ('TH010',CAST(40000 AS DECIMAL(18,2)))
) p(MaThuoc,GiaNhap) ON p.MaThuoc=t.MaThuoc;

UPDATE l
SET GiaNhap=t.GiaNhap, GiaBan=t.GiaBan
FROM dbo.LoThuoc l JOIN dbo.THUOC t ON t.MaThuoc=l.MaThuoc
WHERE l.MaThuoc IN ('TH001','TH002','TH003','TH004','TH005','TH006','TH007','TH008','TH009','TH010');
INSERT INTO dbo.AppMigrationHistory(migrationCode) VALUES(N'MED_PRICES_5_PERCENT_2026');
END;
GO

IF COL_LENGTH('dbo.VatTu', 'giaBan') IS NULL
    ALTER TABLE dbo.VatTu
    ADD giaBan DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_VatTu_giaBan DEFAULT 1000;
GO

IF COL_LENGTH('dbo.VatTu', 'giaNhap') IS NULL
    ALTER TABLE dbo.VatTu
    ADD giaNhap DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_VatTu_giaNhap DEFAULT 1000;
GO

-- Giá tham khảo cho 5 vật tư mẫu; chỉ bổ sung giá còn thiếu/0, không ghi đè giá đã nhập.
UPDATE v
SET giaBan = CASE WHEN ISNULL(v.giaBan, 0) <= 0 THEN p.giaBan ELSE v.giaBan END,
    giaNhap = CASE WHEN ISNULL(v.giaNhap, 0) <= 0 THEN p.giaNhap ELSE v.giaNhap END
FROM dbo.VatTu v
JOIN (VALUES
    ('VT001', CAST(91000 AS DECIMAL(18,2)), CAST(75000 AS DECIMAL(18,2))),
    ('VT002', CAST(69000 AS DECIMAL(18,2)), CAST(35000 AS DECIMAL(18,2))),
    ('VT003', CAST(45000 AS DECIMAL(18,2)), CAST(35500 AS DECIMAL(18,2))),
    ('VT004', CAST(469000 AS DECIMAL(18,2)), CAST(400000 AS DECIMAL(18,2))),
    ('VT005', CAST(95000 AS DECIMAL(18,2)), CAST(80000 AS DECIMAL(18,2)))
) p(maVatTu, giaBan, giaNhap) ON p.maVatTu = v.maVatTu
WHERE ISNULL(v.giaBan, 0) <= 0 OR ISNULL(v.giaNhap, 0) <= 0;
GO

-- Đảm bảo dữ liệu cũ/tùy chỉnh cũng có giá nhập dương trước khi bật ràng buộc.
UPDATE dbo.THUOC
SET GiaNhap = CASE WHEN ISNULL(GiaNhap, 0) <= 0 THEN CASE WHEN ISNULL(GiaBan, 0) > 0 THEN GiaBan * 0.8 ELSE 1000 END ELSE GiaNhap END,
    GiaBan = CASE WHEN ISNULL(GiaBan, 0) <= 0 THEN CASE WHEN ISNULL(GiaNhap, 0) > 0 THEN GiaNhap * 1.25 ELSE 1000 END ELSE GiaBan END;

UPDATE dbo.VatTu
SET giaNhap = CASE WHEN ISNULL(giaNhap, 0) <= 0 THEN CASE WHEN ISNULL(giaBan, 0) > 0 THEN giaBan * 0.8 ELSE 1000 END ELSE giaNhap END,
    giaBan = CASE WHEN ISNULL(giaBan, 0) <= 0 THEN CASE WHEN ISNULL(giaNhap, 0) > 0 THEN giaNhap * 1.25 ELSE 1000 END ELSE giaBan END;

UPDATE l
SET GiaNhap = CASE WHEN ISNULL(l.GiaNhap, 0) <= 0 THEN CASE WHEN ISNULL(t.GiaNhap, 0) > 0 THEN t.GiaNhap ELSE 1000 END ELSE l.GiaNhap END,
    GiaBan = CASE WHEN ISNULL(l.GiaBan, 0) <= 0 THEN CASE WHEN ISNULL(t.GiaBan, 0) > 0 THEN t.GiaBan ELSE 1000 END ELSE l.GiaBan END
FROM dbo.LoThuoc l JOIN dbo.THUOC t ON t.MaThuoc = l.MaThuoc;

-- Thay các DEFAULT 0 đã được cài ở những bản init cũ bằng giá dương.
IF OBJECT_ID(N'dbo.DF_THUOC_GiaNhap', N'D') IS NOT NULL ALTER TABLE dbo.THUOC DROP CONSTRAINT DF_THUOC_GiaNhap;
IF OBJECT_ID(N'dbo.DF_THUOC_GiaBan', N'D') IS NOT NULL ALTER TABLE dbo.THUOC DROP CONSTRAINT DF_THUOC_GiaBan;
ALTER TABLE dbo.THUOC ADD CONSTRAINT DF_THUOC_GiaNhap DEFAULT 1000 FOR GiaNhap;
ALTER TABLE dbo.THUOC ADD CONSTRAINT DF_THUOC_GiaBan DEFAULT 1000 FOR GiaBan;

IF OBJECT_ID(N'dbo.DF_VatTu_giaNhap', N'D') IS NOT NULL ALTER TABLE dbo.VatTu DROP CONSTRAINT DF_VatTu_giaNhap;
IF OBJECT_ID(N'dbo.DF_VatTu_giaBan', N'D') IS NOT NULL ALTER TABLE dbo.VatTu DROP CONSTRAINT DF_VatTu_giaBan;
ALTER TABLE dbo.VatTu ADD CONSTRAINT DF_VatTu_giaNhap DEFAULT 1000 FOR giaNhap;
ALTER TABLE dbo.VatTu ADD CONSTRAINT DF_VatTu_giaBan DEFAULT 1000 FOR giaBan;

IF OBJECT_ID(N'dbo.DF_LoThuoc_GiaNhap', N'D') IS NOT NULL ALTER TABLE dbo.LoThuoc DROP CONSTRAINT DF_LoThuoc_GiaNhap;
IF OBJECT_ID(N'dbo.DF_LoThuoc_GiaBan', N'D') IS NOT NULL ALTER TABLE dbo.LoThuoc DROP CONSTRAINT DF_LoThuoc_GiaBan;
ALTER TABLE dbo.LoThuoc ADD CONSTRAINT DF_LoThuoc_GiaNhap DEFAULT 1000 FOR GiaNhap;
ALTER TABLE dbo.LoThuoc ADD CONSTRAINT DF_LoThuoc_GiaBan DEFAULT 1000 FOR GiaBan;

IF OBJECT_ID(N'dbo.CK_VatTu_GiaNhap', N'C') IS NULL
    ALTER TABLE dbo.VatTu ADD CONSTRAINT CK_VatTu_GiaNhap CHECK (giaNhap > 0);
IF OBJECT_ID(N'dbo.CK_THUOC_GiaNhap', N'C') IS NULL
    ALTER TABLE dbo.THUOC ADD CONSTRAINT CK_THUOC_GiaNhap CHECK (GiaNhap > 0);
IF OBJECT_ID(N'dbo.CK_LoThuoc_Gia', N'C') IS NOT NULL
    ALTER TABLE dbo.LoThuoc DROP CONSTRAINT CK_LoThuoc_Gia;
ALTER TABLE dbo.LoThuoc ADD CONSTRAINT CK_LoThuoc_Gia CHECK (SoLuongTon >= 0 AND GiaNhap > 0 AND GiaBan >= 0);
GO

IF OBJECT_ID(N'dbo.ChiTietHoaDonThuoc', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.ChiTietHoaDonThuoc (
        maHoaDon VARCHAR(20) NOT NULL,
        maThuoc VARCHAR(20) NOT NULL,
        soLuong INT NOT NULL,
        donGiaBan DECIMAL(18,2) NOT NULL,
        donGiaNhap DECIMAL(18,2) NOT NULL,
        CONSTRAINT PK_ChiTietHoaDonThuoc PRIMARY KEY (maHoaDon, maThuoc),
        CONSTRAINT FK_ChiTietHoaDonThuoc_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon(maHoaDon),
        CONSTRAINT FK_ChiTietHoaDonThuoc_THUOC FOREIGN KEY (maThuoc) REFERENCES dbo.THUOC(MaThuoc)
    );
END;
GO

-- Đồng bộ một số lô mẫu đang có trong màn hình kho vào CSDL mới nâng cấp.
IF NOT EXISTS (SELECT 1 FROM dbo.LoThuoc WHERE MaThuoc='TH001' AND SoLo=N'A101')
    INSERT dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu)
    SELECT 'TH001',N'A101',DATEADD(DAY,400,CAST(GETDATE() AS DATE)),1200,N'Viên',GiaNhap,GiaBan,N'Công ty Dược phẩm ABC',N'Lô mẫu' FROM dbo.THUOC WHERE MaThuoc='TH001';
IF NOT EXISTS (SELECT 1 FROM dbo.LoThuoc WHERE MaThuoc='TH001' AND SoLo=N'A102')
    INSERT dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu)
    SELECT 'TH001',N'A102',DATEADD(DAY,20,CAST(GETDATE() AS DATE)),100,N'Viên',GiaNhap,GiaBan,N'Công ty Dược phẩm ABC',N'Lô mẫu' FROM dbo.THUOC WHERE MaThuoc='TH001';
IF NOT EXISTS (SELECT 1 FROM dbo.LoThuoc WHERE MaThuoc='TH002' AND SoLo=N'MT2301')
    INSERT dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu)
    SELECT 'TH002',N'MT2301',DATEADD(DAY,300,CAST(GETDATE() AS DATE)),120,N'Viên',GiaNhap,GiaBan,N'Công ty Dược phẩm ABC',N'Lô mẫu' FROM dbo.THUOC WHERE MaThuoc='TH002';
IF NOT EXISTS (SELECT 1 FROM dbo.LoThuoc WHERE MaThuoc='TH004' AND SoLo=N'PA0907')
    INSERT dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu)
    SELECT 'TH004',N'PA0907',DATEADD(DAY,-10,CAST(GETDATE() AS DATE)),40,N'Viên',GiaNhap,GiaBan,N'Công ty Dược phẩm XYZ',N'Lô mẫu hết hạn' FROM dbo.THUOC WHERE MaThuoc='TH004';
IF NOT EXISTS (SELECT 1 FROM dbo.LoThuoc WHERE MaThuoc='TH004' AND SoLo=N'PA1105')
    INSERT dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu)
    SELECT 'TH004',N'PA1105',DATEADD(DAY,500,CAST(GETDATE() AS DATE)),500,N'Viên',GiaNhap,GiaBan,N'Công ty Dược phẩm XYZ',N'Lô mẫu' FROM dbo.THUOC WHERE MaThuoc='TH004';

IF OBJECT_ID(N'dbo.TR_PhieuThanhToan_CongDiemKhachHang',N'TR') IS NOT NULL
    DROP TRIGGER dbo.TR_PhieuThanhToan_CongDiemKhachHang;
GO

CREATE TRIGGER dbo.TR_PhieuThanhToan_CongDiemKhachHang
ON dbo.PhieuThanhToan
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @HoaDonDuocCong TABLE(maBenhAn VARCHAR(20),maKhachHang VARCHAR(20),tongTienTruocGiam DECIMAL(18,2));
    ;WITH BenhAnLienQuan AS (
        SELECT DISTINCT h.maBenhAn FROM inserted i JOIN dbo.HoaDon h ON h.maHoaDon=i.maHoaDon WHERE h.maBenhAn IS NOT NULL
    ), TinhTrangHoaDon AS (
        SELECT h.maHoaDon,h.maBenhAn,h.maKhachHang,h.tongThanhToan,h.tongTienTruocGiam,ISNULL(SUM(p.daThanhToan),0) daThu
        FROM dbo.HoaDon h JOIN BenhAnLienQuan b ON b.maBenhAn=h.maBenhAn
        LEFT JOIN dbo.PhieuThanhToan p ON p.maHoaDon=h.maHoaDon
        GROUP BY h.maHoaDon,h.maBenhAn,h.maKhachHang,h.tongThanhToan,h.tongTienTruocGiam
    ), BenhAnDaThanhToan AS (
        SELECT maBenhAn FROM TinhTrangHoaDon GROUP BY maBenhAn
        HAVING MIN(CASE WHEN daThu>=tongThanhToan THEN 1 ELSE 0 END)=1
    )
    UPDATE h SET diemDaCong=1
    OUTPUT inserted.maBenhAn,inserted.maKhachHang,inserted.tongTienTruocGiam
    INTO @HoaDonDuocCong(maBenhAn,maKhachHang,tongTienTruocGiam)
    FROM dbo.HoaDon h WITH (UPDLOCK,ROWLOCK)
    JOIN BenhAnDaThanhToan b ON b.maBenhAn=h.maBenhAn
    WHERE h.diemDaCong=0;

    IF EXISTS(SELECT 1 FROM @HoaDonDuocCong WHERE tongTienTruocGiam>0)
    BEGIN
        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan',@value=1;
        UPDATE kh SET diemTichLuy=kh.diemTichLuy+d.diemCong
        FROM dbo.KhachHang kh
        JOIN (SELECT maKhachHang,CONVERT(INT,FLOOR(SUM(tongTienTruocGiam)/50000.0)) diemCong
              FROM @HoaDonDuocCong GROUP BY maKhachHang) d ON d.maKhachHang=kh.maKhachHang;
        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan',@value=NULL;
    END
END;
GO

-- ============================================================================
-- GỘP TỪ FILE: migration_hang_thanh_vien_tich_diem.sql
-- ============================================================================
-- Nâng cấp CSDL hiện có, không xóa dữ liệu.
USE QuanLyPhongKhamNhaKhoa;
GO

UPDATE dbo.KhachHang SET diemTichLuy = 0 WHERE diemTichLuy IS NULL OR diemTichLuy < 0;
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID(N'dbo.KhachHang') AND name=N'diemTichLuy' AND is_nullable=1)
    ALTER TABLE dbo.KhachHang ALTER COLUMN diemTichLuy INT NOT NULL;
IF NOT EXISTS (
    SELECT 1 FROM sys.default_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.KhachHang')
      AND parent_column_id = COLUMNPROPERTY(OBJECT_ID(N'dbo.KhachHang'), N'diemTichLuy', 'ColumnId')
)
    ALTER TABLE dbo.KhachHang ADD CONSTRAINT DF_KhachHang_diemTichLuy DEFAULT 0 FOR diemTichLuy;
IF COL_LENGTH(N'dbo.KhachHang', N'hangThanhVien') IS NULL
    ALTER TABLE dbo.KhachHang ADD hangThanhVien AS (CASE
        WHEN diemTichLuy >= 200 THEN N'Vàng'
        WHEN diemTichLuy >= 100 THEN N'Bạc'
        WHEN diemTichLuy >= 50 THEN N'Đồng'
        ELSE N'Thành viên'
    END) PERSISTED;
GO

IF COL_LENGTH(N'dbo.HoaDon', N'tongTienTruocGiam') IS NULL
    ALTER TABLE dbo.HoaDon ADD tongTienTruocGiam DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_tongTienTruocGiam DEFAULT 0;
IF COL_LENGTH(N'dbo.HoaDon', N'giamHangThanhVien') IS NULL
    ALTER TABLE dbo.HoaDon ADD giamHangThanhVien DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_giamHangThanhVien DEFAULT 0;
IF COL_LENGTH(N'dbo.HoaDon', N'giamKhuyenMai') IS NULL
    ALTER TABLE dbo.HoaDon ADD giamKhuyenMai DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_giamKhuyenMai DEFAULT 0;
IF COL_LENGTH(N'dbo.HoaDon', N'tongThanhToan') IS NULL
    ALTER TABLE dbo.HoaDon ADD tongThanhToan DECIMAL(18,2) NOT NULL CONSTRAINT DF_HoaDon_tongThanhToan DEFAULT 0;
IF COL_LENGTH(N'dbo.HoaDon', N'diemDaCong') IS NULL
    ALTER TABLE dbo.HoaDon ADD diemDaCong BIT NOT NULL CONSTRAINT DF_HoaDon_diemDaCong DEFAULT 0;
GO

-- Không cộng bù hoặc cộng lặp cho các hóa đơn đã thanh toán trước khi nâng cấp.
UPDATE h SET diemDaCong = 1
FROM dbo.HoaDon h
WHERE EXISTS (SELECT 1 FROM dbo.PhieuThanhToan p WHERE p.maHoaDon=h.maHoaDon AND p.daThanhToan>0);
GO

IF OBJECT_ID(N'dbo.TR_KhachHang_BaoVeDiemTichLuy', N'TR') IS NOT NULL
    DROP TRIGGER dbo.TR_KhachHang_BaoVeDiemTichLuy;
GO
CREATE TRIGGER dbo.TR_KhachHang_BaoVeDiemTichLuy
ON dbo.KhachHang
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF UPDATE(diemTichLuy)
       AND ISNULL(TRY_CONVERT(INT, SESSION_CONTEXT(N'capNhatDiemTuThanhToan')), 0) <> 1
       AND EXISTS (
           SELECT 1 FROM inserted i
           JOIN deleted d ON d.maKhachHang=i.maKhachHang
           WHERE ISNULL(i.diemTichLuy,0)<>ISNULL(d.diemTichLuy,0)
       )
    BEGIN
        ;THROW 51001, N'Điểm tích lũy chỉ được cộng tự động khi thanh toán hóa đơn.', 1;
    END
END;
GO

IF OBJECT_ID(N'dbo.TR_PhieuThanhToan_CongDiemKhachHang', N'TR') IS NOT NULL
    DROP TRIGGER dbo.TR_PhieuThanhToan_CongDiemKhachHang;
GO
CREATE TRIGGER dbo.TR_PhieuThanhToan_CongDiemKhachHang
ON dbo.PhieuThanhToan
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @HoaDonDuocCong TABLE (
        maHoaDon VARCHAR(20) PRIMARY KEY,
        maKhachHang VARCHAR(20),
        diemCong INT
    );

    ;WITH HoaDonDaThanhToan AS (
        SELECT h.maHoaDon
        FROM dbo.HoaDon h
        JOIN (SELECT DISTINCT maHoaDon FROM inserted WHERE maHoaDon IS NOT NULL) i ON i.maHoaDon=h.maHoaDon
        JOIN dbo.PhieuThanhToan p ON p.maHoaDon=h.maHoaDon
        WHERE h.maKhachHang IS NOT NULL
        GROUP BY h.maHoaDon, h.tongThanhToan
        HAVING SUM(ISNULL(p.daThanhToan,0)) > 0
           AND SUM(ISNULL(p.daThanhToan,0)) >= h.tongThanhToan
    )
    UPDATE h
    SET diemDaCong=1
    OUTPUT inserted.maHoaDon, inserted.maKhachHang,
           CONVERT(INT, FLOOR(inserted.tongTienTruocGiam / 50000.0))
    INTO @HoaDonDuocCong(maHoaDon,maKhachHang,diemCong)
    FROM dbo.HoaDon h WITH (UPDLOCK, ROWLOCK)
    JOIN HoaDonDaThanhToan d ON d.maHoaDon=h.maHoaDon
    WHERE h.diemDaCong=0;

    IF EXISTS (SELECT 1 FROM @HoaDonDuocCong WHERE diemCong>0)
    BEGIN
        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan', @value=1;
        UPDATE kh
        SET diemTichLuy=kh.diemTichLuy+d.diemCong
        FROM dbo.KhachHang kh
        JOIN (
            SELECT maKhachHang,SUM(diemCong) AS diemCong
            FROM @HoaDonDuocCong WHERE diemCong>0
            GROUP BY maKhachHang
        ) d ON d.maKhachHang=kh.maKhachHang;
        EXEC sys.sp_set_session_context @key=N'capNhatDiemTuThanhToan', @value=NULL;
    END
END;
GO

-- ============================================================================
-- GỘP TỪ FILE: migration_kham_khong_can_chon_rang.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

-- Cho phép lưu tình trạng khám tổng quát không gắn với một răng cụ thể.
ALTER TABLE dbo.ChiTietKhamRang ALTER COLUMN maRang INT NULL;
GO

IF OBJECT_ID(N'dbo.DanhMucTinhTrangRang', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DanhMucTinhTrangRang (
        maTinhTrang VARCHAR(10) NOT NULL PRIMARY KEY,
        tenTinhTrang NVARCHAR(100) NOT NULL UNIQUE,
        trangThai BIT NOT NULL CONSTRAINT DF_DanhMucTinhTrangRang_trangThai DEFAULT 1
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM dbo.DanhMucTinhTrangRang)
    INSERT dbo.DanhMucTinhTrangRang (maTinhTrang, tenTinhTrang) VALUES
    ('TTR001', N'Bình thường'), ('TTR002', N'Sâu răng'), ('TTR003', N'Viêm nướu'),
    ('TTR004', N'Mẻ răng'), ('TTR005', N'Mất răng'), ('TTR006', N'Đã điều trị'),
    ('TTR007', N'Viêm tủy'), ('TTR008', N'Mòn cổ răng'), ('TTR009', N'Răng khôn mọc lệch');
GO

-- ============================================================================
-- GỘP TỪ FILE: migration_kehoach_chidinh.sql
-- ============================================================================
USE QuanLyPhongKhamNhaKhoa;
GO

IF COL_LENGTH(N'dbo.KeHoachDieuTri',N'maChiDinh') IS NULL
    ALTER TABLE dbo.KeHoachDieuTri ADD maChiDinh INT NULL;
GO

IF OBJECT_ID(N'dbo.FK_KeHoachDieuTri_ChiTietChiDinh',N'F') IS NULL
    ALTER TABLE dbo.KeHoachDieuTri ADD CONSTRAINT FK_KeHoachDieuTri_ChiTietChiDinh
        FOREIGN KEY(maChiDinh) REFERENCES dbo.ChiTietChiDinh(maChiDinh) ON DELETE CASCADE;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.KeHoachDieuTri')
               AND name=N'UX_KeHoachDieuTri_maChiDinh')
    CREATE UNIQUE INDEX UX_KeHoachDieuTri_maChiDinh
        ON dbo.KeHoachDieuTri(maChiDinh) WHERE maChiDinh IS NOT NULL;
GO
