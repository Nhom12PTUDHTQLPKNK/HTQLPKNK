package models.dao;

import sql.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn dữ liệu cho bảng tổng hợp quy trình lâm sàng. */
public class QuyTrinhLamSangDAO {
    public List<Object[]> getRows(String workflow) throws SQLException {
        String sql = queryFor(workflow);
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            int columnCount = result.getMetaData().getColumnCount();
            while (result.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) row[i] = result.getObject(i + 1);
                rows.add(row);
            }
        }
        return rows;
    }

    private String queryFor(String workflow) {
        if ("TREATMENT_PLAN".equals(workflow))
            return "SELECT maKeHoach,maBenhAn,maNhanVien,maDichVu,ngayLap,soLankham,thoiGianDuKien,tongChiPhiDuKien,trangThai,ghiChu FROM ("+
                    "SELECT CONCAT('CD-',ctd.maChiDinh) maKeHoach,ctd.maBenhAn,hs.maNhanVien,ctd.maDichVu,"+
                    "hs.ngayKham ngayLap,ctd.soLuong soLankham,N'Chưa xác định' thoiGianDuKien,"+
                    "CAST(ctd.soLuong*ISNULL(dv.donGia,0)+ISNULL((SELECT SUM(vt.donGia*vt.soLuong) FROM ChiTietChiDinhVatTu vt " +
                    "WHERE vt.maChiDinh=ctd.maChiDinh),0) AS FLOAT) tongChiPhiDuKien,"+
                    "COALESCE(hs.trangThai,N'Đã chỉ định') trangThai,"+
                    "CONCAT(CASE WHEN ctd.maRang IS NULL THEN N'Chung / không gắn răng' ELSE CONCAT(N'Răng ',ctd.maRang) END,"+
                    "CASE WHEN NULLIF(ctd.ghiChu,N'') IS NULL THEN N'' ELSE CONCAT(N' · ',ctd.ghiChu) END,"+
                    "CASE WHEN NULLIF(r.tinhTrang,N'') IS NULL THEN N'' ELSE CONCAT(N' · Tình trạng: ',r.tinhTrang) END,"+
                    "CASE WHEN NULLIF(r.chanDoan,N'') IS NULL THEN N'' ELSE CONCAT(N' · Chẩn đoán: ',r.chanDoan) END) ghiChu " +
                    "FROM ChiTietChiDinh ctd JOIN HoSoBenhAn hs ON hs.maBenhAn=ctd.maBenhAn " +
                    "LEFT JOIN DichVu dv ON dv.maDichVu=ctd.maDichVu " +
                    "LEFT JOIN ChiTietKhamRang r ON r.maBenhAn=ctd.maBenhAn AND r.maRang=ctd.maRang " +
                    "UNION ALL " +
                    "SELECT p.maKeHoach,p.maBenhAn,p.maNhanVien,p.maDichVu,p.ngayLap,p.soLankham,p.thoiGianDuKien,"+
                    "p.tongChiPhiDuKien,p.trangThai,p.ghiChu FROM KeHoachDieuTri p " +
                    "WHERE NOT EXISTS(SELECT 1 FROM ChiTietChiDinh c WHERE c.maBenhAn=p.maBenhAn)) plans ORDER BY ngayLap DESC,maKeHoach";
        if ("PRESCRIPTION".equals(workflow))
            return "SELECT maDonThuoc, maBenhAn, maNhanVien, maKhachHang, maThuoc, tenThuoc, ngayKe, soLuong, cachDung FROM DonThuoc ORDER BY ngayKe DESC";
        if ("FOLLOW_UP".equals(workflow))
            return "SELECT lh.maLichHen, lh.maKhachHang, kh.tenKH, lh.maNhanVien, nv.tenNhanVien, lh.ngayHen, lh.gioKham, lh.trangThai, lh.ghiChu FROM LichHen lh LEFT JOIN KhachHang kh ON kh.maKhachHang = lh.maKhachHang LEFT JOIN NhanVien nv ON nv.maNhanVien = lh.maNhanVien WHERE lh.ghiChu LIKE N'%Tái khám%' ORDER BY lh.ngayHen DESC";
        throw new IllegalArgumentException("Quy trình không được hỗ trợ: " + workflow);
    }
}
