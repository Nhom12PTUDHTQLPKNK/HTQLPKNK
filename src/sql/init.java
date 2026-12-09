package sql;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.stream.Collectors;

public class init {

    private static final String URL = "jdbc:sqlserver://localhost:1433;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "sapassword";
    private static void initDefaultAdmin() {
        String checkSql = "SELECT COUNT(*) FROM TaiKhoan WHERE tenDN = 'admin'";
        String insertNv = "IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE maNhanVien = 'NV-004') " +
                          "INSERT INTO NhanVien (maNhanVien, tenNhanVien, chucVu) VALUES ('NV-004', N'BS. Phạm Quốc Dũng', N'Quản lý')";
        String insertTk = "INSERT INTO TaiKhoan (tenDN, matKhau, quyen, maNhanVien, trangThai) VALUES ('admin', '123456', 'QUAN_LY', 'NV-004', 1)";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(checkSql);
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate(insertNv);
                stmt.executeUpdate(insertTk);
                System.out.println(">>> Đã khởi tạo tài khoản admin mặc định (admin / 123456)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        initDatabase("phongkhamnhakhoainit.sql");
    }

    private static void applySqlResource(Statement stmt, String resourceName) throws Exception {
        // Các script thành phần đã được gộp vào một file; tên cũ được dùng để
        // chọn đúng phần nội dung tương ứng trong file tổng.
        String mergedResource = "phongkhamnhakhoainit.sql";
        InputStream inputStream = init.class.getResourceAsStream(mergedResource);
        if (inputStream == null) {
            inputStream = init.class.getResourceAsStream("/sql/" + mergedResource);
        }
        if (inputStream == null) {
            throw new IllegalArgumentException("Không tìm thấy file SQL tổng: " + mergedResource);
        }

        String mergedScript;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            mergedScript = reader.lines().collect(Collectors.joining("\n"));
        }

        String requestedFile = resourceName == null ? "" : resourceName.replace('\\', '/');
        requestedFile = requestedFile.substring(requestedFile.lastIndexOf('/') + 1);
        String sqlScript = mergedScript;
        if (!mergedResource.equalsIgnoreCase(requestedFile)) {
            String marker = "-- GỘP TỪ FILE: " + requestedFile;
            int sectionStart = mergedScript.indexOf(marker);
            if (sectionStart < 0) {
                throw new IllegalArgumentException("Không tìm thấy phần SQL " + requestedFile
                        + " trong file tổng " + mergedResource);
            }
            sectionStart = mergedScript.indexOf('\n', sectionStart);
            if (sectionStart < 0) sectionStart = mergedScript.length();
            else sectionStart++;

            int nextSection = mergedScript.indexOf("-- GỘP TỪ FILE:", sectionStart);
            sqlScript = mergedScript.substring(sectionStart,
                    nextSection < 0 ? mergedScript.length() : nextSection);
        }

        for (String sql : sqlScript.split("(?i)\\bGO\\b")) {
            String trimmedSql = sql.trim();
            if (!trimmedSql.isEmpty()) stmt.execute(trimmedSql);
        }
    }

    public static void initDatabase(String resourceName) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // The SQL script drops and recreates every table. Run it only for a
            // first-time setup so normal application launches preserve user data.
            boolean databaseExists;
            try (PreparedStatement checkDatabase = conn.prepareStatement(
                    "SELECT 1 FROM sys.databases WHERE name = ?")) {
                checkDatabase.setString(1, "QuanLyPhongKhamNhaKhoa");
                try (ResultSet rs = checkDatabase.executeQuery()) {
                    databaseExists = rs.next();
                }
            }
            if (databaseExists) {
                stmt.executeUpdate("IF COL_LENGTH('QuanLyPhongKhamNhaKhoa.dbo.HoSoBenhAn','soDotDieuTri') IS NULL "
                        + "ALTER TABLE QuanLyPhongKhamNhaKhoa.dbo.HoSoBenhAn ADD soDotDieuTri INT NOT NULL "
                        + "CONSTRAINT DF_HoSoBenhAn_soDotDieuTri DEFAULT (1) WITH VALUES");
                stmt.executeUpdate("IF COL_LENGTH('QuanLyPhongKhamNhaKhoa.dbo.DonThuoc','dotDieuTri') IS NULL "
                        + "ALTER TABLE QuanLyPhongKhamNhaKhoa.dbo.DonThuoc ADD dotDieuTri INT NOT NULL "
                        + "CONSTRAINT DF_DonThuoc_dotDieuTri DEFAULT (1) WITH VALUES");
                stmt.executeUpdate("IF OBJECT_ID('QuanLyPhongKhamNhaKhoa.dbo.PhieuXuatVatTu','U') IS NULL "
                        + "EXEC(N'USE QuanLyPhongKhamNhaKhoa; CREATE TABLE dbo.PhieuXuatVatTu ("
                        + "maPhieuXuat BIGINT IDENTITY(1,1) PRIMARY KEY, maHoaDon VARCHAR(20) NOT NULL, "
                        + "maVatTu VARCHAR(20) NOT NULL, soLuong INT NOT NULL, "
                        + "ngayXuat DATETIME NOT NULL CONSTRAINT DF_PhieuXuatVatTu_ngayXuat DEFAULT GETDATE(), "
                        + "CONSTRAINT FK_PhieuXuatVatTu_HoaDon FOREIGN KEY(maHoaDon) REFERENCES dbo.HoaDon(maHoaDon), "
                        + "CONSTRAINT FK_PhieuXuatVatTu_VatTu FOREIGN KEY(maVatTu) REFERENCES dbo.VatTu(maVatTu), "
                        + "CONSTRAINT UQ_PhieuXuatVatTu_HoaDon_VatTu UNIQUE(maHoaDon,maVatTu), "
                        + "CONSTRAINT CK_PhieuXuatVatTu_SoLuong CHECK(soLuong>0))')");
                // Hủy lịch đã quá thời điểm hẹn và gỡ xác nhận sớm khỏi lịch tương lai.
                stmt.executeUpdate("UPDATE QuanLyPhongKhamNhaKhoa.dbo.LichHen "
                        + "SET trangThai = CASE "
                        + "WHEN ngayHen < CAST(GETDATE() AS DATE) "
                        + "OR (ngayHen = CAST(GETDATE() AS DATE) "
                        + "AND TRY_CONVERT(time, gioKham) < CAST(GETDATE() AS time)) THEN N'Đã hủy' "
                        + "WHEN ngayHen > CAST(GETDATE() AS DATE) AND trangThai = N'Đã xác nhận' THEN N'Chờ xác nhận' "
                        + "ELSE trangThai END "
                        + "WHERE ngayHen < CAST(GETDATE() AS DATE) "
                        + "OR (ngayHen = CAST(GETDATE() AS DATE) AND TRY_CONVERT(time, gioKham) < CAST(GETDATE() AS time)) "
                        + "OR (ngayHen > CAST(GETDATE() AS DATE) AND trangThai = N'Đã xác nhận')");
                applySqlResource(stmt, "migration_hang_thanh_vien_tich_diem.sql");
                applySqlResource(stmt, "migration_gia_thuoc_vattu.sql");
                applySqlResource(stmt, "migration_kehoach_chidinh.sql");
                ensureTreatmentPlanIndicationColumn(stmt);
                System.out.println(">>> Cơ sở dữ liệu đã tồn tại; giữ nguyên dữ liệu và đã kiểm tra cấu trúc kế hoạch điều trị.");
                return;
            }

            applySqlResource(stmt, resourceName);

            System.out.println(">>> Khởi tạo cơ sở dữ liệu SQL Server thành công!");
            initDefaultAdmin();

        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi khởi tạo cơ sở dữ liệu:");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Lỗi đọc file script:");
            e.printStackTrace();
        }
    }

    /** Fallback schema check for older installations where the merged migration may not have run. */
    private static void ensureTreatmentPlanIndicationColumn(Statement stmt) throws SQLException {
        stmt.execute("USE [QuanLyPhongKhamNhaKhoa]");
        stmt.execute("IF OBJECT_ID(N'dbo.KeHoachDieuTri', N'U') IS NOT NULL "
                + "AND COL_LENGTH(N'dbo.KeHoachDieuTri', N'maChiDinh') IS NULL "
                + "ALTER TABLE dbo.KeHoachDieuTri ADD maChiDinh INT NULL");
        stmt.execute("IF OBJECT_ID(N'dbo.FK_KeHoachDieuTri_ChiTietChiDinh', N'F') IS NULL "
                + "AND OBJECT_ID(N'dbo.ChiTietChiDinh', N'U') IS NOT NULL "
                + "ALTER TABLE dbo.KeHoachDieuTri ADD CONSTRAINT FK_KeHoachDieuTri_ChiTietChiDinh "
                + "FOREIGN KEY (maChiDinh) REFERENCES dbo.ChiTietChiDinh(maChiDinh) ON DELETE CASCADE");
    }
}
