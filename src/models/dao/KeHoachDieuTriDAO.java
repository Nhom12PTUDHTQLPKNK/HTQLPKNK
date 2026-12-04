package models.dao;

import controllers.NhatKyKiemToan;
import models.entity.KeHoachDieuTri;
import sql.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KeHoachDieuTriDAO {

    public String getNextMaKeHoach() throws SQLException {
        String sql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, SUBSTRING(maKeHoach, 5, 20))), 0) + 1 "
                + "FROM KeHoachDieuTri WHERE maKeHoach LIKE 'KHDT[0-9]%'";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            rs.next();
            return String.format("KHDT%03d", rs.getInt(1));
        }
    }

    public boolean insert(KeHoachDieuTri khdt) throws SQLException {
        String sql = "INSERT INTO KeHoachDieuTri (maKeHoach, maBenhAn, maNhanVien, maDichVu, ngayLap, ghiChu, soLankham, thoiGianDuKien, tongChiPhiDuKien, trangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, khdt.getMaKeHoach());
            stmt.setString(2, khdt.getMaBenhAnValue());
            stmt.setString(3, khdt.getMaNhanVienValue());
            stmt.setString(4, khdt.getMaDichVuValue());
            stmt.setDate(5, khdt.getNgayLap() != null ? new java.sql.Date(khdt.getNgayLap().getTime()) : null);
            stmt.setString(6, khdt.getGhiChu());
            stmt.setInt(7, khdt.getSoLankham() != null ? khdt.getSoLankham() : 0);
            stmt.setString(8, khdt.getThoiGianDuKien());
            stmt.setDouble(9, khdt.getTongChiPhiDuKien() != null ? khdt.getTongChiPhiDuKien() : 0.0);
            stmt.setString(10, khdt.getTrangThai());
            boolean saved = stmt.executeUpdate() > 0;
            if (saved) NhatKyKiemToan.event("CREATE", "Kế hoạch điều trị " + khdt.getMaKeHoach());
            return saved;
        }
    }

    public boolean update(KeHoachDieuTri khdt) throws SQLException {
        String sql = "UPDATE KeHoachDieuTri SET maBenhAn = ?, maNhanVien = ?, maDichVu = ?, ngayLap = ?, ghiChu = ?, "
                + "soLankham = ?, thoiGianDuKien = ?, tongChiPhiDuKien = ?, trangThai = ? WHERE maKeHoach = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, khdt.getMaBenhAnValue());
            stmt.setString(2, khdt.getMaNhanVienValue());
            stmt.setString(3, khdt.getMaDichVuValue());
            stmt.setDate(4, khdt.getNgayLap() == null ? null : new java.sql.Date(khdt.getNgayLap().getTime()));
            stmt.setString(5, khdt.getGhiChu());
            stmt.setInt(6, khdt.getSoLankham() == null ? 0 : khdt.getSoLankham());
            stmt.setString(7, khdt.getThoiGianDuKien());
            stmt.setDouble(8, khdt.getTongChiPhiDuKien() == null ? 0.0 : khdt.getTongChiPhiDuKien());
            stmt.setString(9, khdt.getTrangThai());
            stmt.setString(10, khdt.getMaKeHoach());
            boolean updated = stmt.executeUpdate() > 0;
            if (updated) NhatKyKiemToan.event("UPDATE", "Kế hoạch điều trị " + khdt.getMaKeHoach());
            return updated;
        }
    }

    public List<KeHoachDieuTri> getByBenhAn(String maBenhAn) {
        List<KeHoachDieuTri> list = new ArrayList<>();
        String sql = "SELECT * FROM KeHoachDieuTri WHERE maBenhAn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, maBenhAn);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    KeHoachDieuTri k = new KeHoachDieuTri();
                    k.setMaKeHoach(rs.getString("maKeHoach"));
                    k.setMaBenhAn(new models.entity.HoSoBenhAn(rs.getString("maBenhAn")));
                    k.setMaNhanVien(new models.entity.NhanVien(rs.getString("maNhanVien")));
                    k.setMaDichVu(new models.entity.DichVu(rs.getString("maDichVu")));
                    k.setNgayLap(rs.getDate("ngayLap"));
                    k.setGhiChu(rs.getString("ghiChu"));
                    k.setSoLankham(rs.getInt("soLankham"));
                    k.setThoiGianDuKien(rs.getString("thoiGianDuKien"));
                    k.setTongChiPhiDuKien(rs.getDouble("tongChiPhiDuKien"));
                    k.setTrangThai(rs.getString("trangThai"));
                    list.add(k);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
 // Lấy thông tin tổng quan và chi tiết kế hoạch điều trị theo mã bệnh án / mã lịch hẹn
    public List<Object[]> getChiTietKeHoachByBenhAn(String maBenhAn) {
        List<Object[]> list = new ArrayList<>();
        String sql = 
            "SELECT ctd.maRang, r.tinhTrang, r.chanDoan, dv.tenDichVu, ctd.soLuong, dv.donGia, (ctd.soLuong * dv.donGia) AS thanhTien " +
            "FROM ChiTietChiDinh ctd " +
            "JOIN HoSoBenhAn ba ON ctd.maBenhAn = ba.maBenhAn " +
            "LEFT JOIN ChiTietKhamRang r ON ba.maBenhAn = r.maBenhAn AND ctd.maRang = r.maRang " +
            "JOIN DichVu dv ON ctd.maDichVu = dv.maDichVu " +
            "WHERE ba.maBenhAn = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, maBenhAn);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        false,
                        rs.getInt("maRang"),
                        rs.getString("tinhTrang"),
                        rs.getString("chanDoan"),
                        rs.getString("tenDichVu")
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
