USE QuanLyPhongKhamNhaKhoa;
GO

IF COL_LENGTH('dbo.THUOC', 'GiaNhap') IS NULL
    ALTER TABLE dbo.THUOC
    ADD GiaNhap DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_THUOC_GiaNhap DEFAULT 0;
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
        GiaNhap DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaNhap DEFAULT 0,
        GiaBan DECIMAL(18,2) NOT NULL CONSTRAINT DF_LoThuoc_GiaBan DEFAULT 0,
        NhaCungCap NVARCHAR(200) NULL,
        GhiChu NVARCHAR(500) NULL,
        NgayTao DATETIME2 NOT NULL CONSTRAINT DF_LoThuoc_NgayTao DEFAULT SYSDATETIME(),
        CONSTRAINT PK_LoThuoc PRIMARY KEY (MaThuoc, SoLo),
        CONSTRAINT FK_LoThuoc_THUOC FOREIGN KEY (MaThuoc) REFERENCES dbo.THUOC(MaThuoc),
        CONSTRAINT CK_LoThuoc_Gia CHECK (SoLuongTon >= 0 AND GiaNhap >= 0 AND GiaBan >= 0)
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


-- Giá mẫu cho danh mục thuốc được đóng gói sẵn; chỉ lấp giá còn 0 để không ghi đè giá phòng khám đã nhập.
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 700 ELSE GiaNhap END, GiaBan=1000 WHERE MaThuoc='TH001' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 200 ELSE GiaNhap END, GiaBan=300 WHERE MaThuoc='TH002' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 8000 ELSE GiaNhap END, GiaBan=11000 WHERE MaThuoc='TH003' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 350 ELSE GiaNhap END, GiaBan=500 WHERE MaThuoc='TH004' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 420 ELSE GiaNhap END, GiaBan=600 WHERE MaThuoc='TH005' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 110000 ELSE GiaNhap END, GiaBan=142000 WHERE MaThuoc='TH006' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 35000 ELSE GiaNhap END, GiaBan=45000 WHERE MaThuoc='TH007' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 100 ELSE GiaNhap END, GiaBan=150 WHERE MaThuoc='TH008' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 9000 ELSE GiaNhap END, GiaBan=12000 WHERE MaThuoc='TH009' AND GiaBan=0;
UPDATE dbo.THUOC SET GiaNhap=CASE WHEN GiaNhap=0 THEN 22000 ELSE GiaNhap END, GiaBan=30000 WHERE MaThuoc='TH010' AND GiaBan=0;
GO

IF COL_LENGTH('dbo.VatTu', 'giaBan') IS NULL
    ALTER TABLE dbo.VatTu
    ADD giaBan DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_VatTu_giaBan DEFAULT 0;
GO

IF COL_LENGTH('dbo.VatTu', 'giaNhap') IS NULL
    ALTER TABLE dbo.VatTu
    ADD giaNhap DECIMAL(18,2) NOT NULL
        CONSTRAINT DF_VatTu_giaNhap DEFAULT 0;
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
