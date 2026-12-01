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
