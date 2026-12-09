package models.dao;

import controllers.NhatKyKiemToan;
import models.entity.ChiTietChiDinh;
import sql.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChiTietChiDinhDAO {

    // ================= THÊM CHI TIẾT CHỈ ĐỊNH =================
    public boolean insert(ChiTietChiDinh ctd) throws SQLException {
        String sql = "INSERT INTO ChiTietChiDinh (maBenhAn, maDichVu, maRang, soLuong, donVi, ghiChu) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ctd.getMaBenhAnValue());
            stmt.setString(2, ctd.getMaDichVuValue());

            if (ctd.getMaRang() != null) {
                stmt.setInt(3, ctd.getMaRang());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }

            stmt.setInt(4, ctd.getSoLuong());
            stmt.setString(5, ctd.getDonVi());
            stmt.setString(6, ctd.getGhiChu());

            boolean saved = stmt.executeUpdate() > 0;

            if (saved) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        ctd.setMaChiDinh(rs.getInt(1));
                    }
                }

                NhatKyKiemToan.event("CREATE",
                        "Thêm chỉ định dịch vụ " + ctd.getMaDichVuValue()
                        + " - Bệnh án " + ctd.getMaBenhAnValue());
            }

            return saved;
        }
    }

    // ================= CẬP NHẬT CHI TIẾT CHỈ ĐỊNH =================
    public boolean update(ChiTietChiDinh ctd) throws SQLException {
        String sql = "UPDATE ChiTietChiDinh SET maBenhAn = ?, maDichVu = ?, maRang = ?, soLuong = ?, donVi = ?, ghiChu = ? WHERE maChiDinh = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ctd.getMaBenhAnValue());
            stmt.setString(2, ctd.getMaDichVuValue());

            if (ctd.getMaRang() != null) {
                stmt.setInt(3, ctd.getMaRang());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }

            stmt.setInt(4, ctd.getSoLuong());
            stmt.setString(5, ctd.getDonVi());
            stmt.setString(6, ctd.getGhiChu());
            stmt.setInt(7, ctd.getMaChiDinh());

            boolean updated = stmt.executeUpdate() > 0;

            if (updated) {
                NhatKyKiemToan.event("UPDATE",
                        "Cập nhật chi tiết chỉ định mã: " + ctd.getMaChiDinh());
            }

            return updated;
        }
    }

    // ================= XÓA CHI TIẾT CHỈ ĐỊNH =================
    public boolean delete(int maChiDinh) throws SQLException {
        String sql = "DELETE FROM ChiTietChiDinh WHERE maChiDinh = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maChiDinh);

            boolean deleted = stmt.executeUpdate() > 0;

            if (deleted) {
                NhatKyKiemToan.event("DELETE",
                        "Xóa chi tiết chỉ định mã: " + maChiDinh);
            }

            return deleted;
        }
    }

    /** Xóa chỉ định cùng các bản ghi phụ thuộc, nhưng luôn giữ lại ít nhất một chỉ định trong bệnh án. */
    public boolean deleteIfMoreThanOne(int maChiDinh) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            boolean oldAutoCommit = conn.getAutoCommit();
            int oldIsolation = conn.getTransactionIsolation();
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            conn.setAutoCommit(false);
            try {
                String maBenhAn;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT maBenhAn FROM ChiTietChiDinh WITH (UPDLOCK, HOLDLOCK) WHERE maChiDinh = ?")) {
                    ps.setInt(1, maChiDinh);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.commit();
                            return false;
                        }
                        maBenhAn = rs.getString("maBenhAn");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM ChiTietChiDinh WITH (UPDLOCK, HOLDLOCK) WHERE maBenhAn = ?")) {
                    ps.setString(1, maBenhAn);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) <= 1) {
                            throw new SQLException("Bệnh án phải còn ít nhất một chỉ định điều trị.");
                        }
                    }
                }

                // Xóa kế hoạch gắn với chỉ định trước; vật tư liên quan chỉ định
                // được cơ sở dữ liệu xóa theo khóa ngoại ON DELETE CASCADE.
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM KeHoachDieuTri WHERE maChiDinh = ?")) {
                    ps.setInt(1, maChiDinh);
                    ps.executeUpdate();
                }

                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ChiTietChiDinh WHERE maChiDinh = ? AND maBenhAn = ?")) {
                    ps.setInt(1, maChiDinh);
                    ps.setString(2, maBenhAn);
                    deleted = ps.executeUpdate() > 0;
                }
                conn.commit();
                if (deleted) {
                    NhatKyKiemToan.event("DELETE", "Xóa chỉ định và kế hoạch điều trị mã: " + maChiDinh);
                }
                return deleted;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setTransactionIsolation(oldIsolation);
                conn.setAutoCommit(oldAutoCommit);
            }
        }
    }

    // ================= TÌM THEO MÃ CHI TIẾT CHỈ ĐỊNH =================
    public ChiTietChiDinh findByMaChiDinh(int maChiDinh) throws SQLException {
        String sql = "SELECT * FROM ChiTietChiDinh WHERE maChiDinh = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, maChiDinh);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapChiTietChiDinh(rs);
                }
            }
        }
        return null;
    }

    // ================= LẤY DANH SÁCH THEO BỆNH ÁN =================
    public List<ChiTietChiDinh> findByMaBenhAn(String maBenhAn) throws SQLException {
        List<ChiTietChiDinh> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietChiDinh WHERE maBenhAn = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, maBenhAn);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapChiTietChiDinh(rs));
                }
            }
        }
        return list;
    }

    // ================= LẤY TẤT CẢ DANH SÁCH =================
    public List<ChiTietChiDinh> getAll() throws SQLException {
        List<ChiTietChiDinh> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietChiDinh";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapChiTietChiDinh(rs));
            }
        }
        return list;
    }

    // ================= ÁNH XẠ RESULTSET =================
    private ChiTietChiDinh mapChiTietChiDinh(ResultSet rs) throws SQLException {
        ChiTietChiDinh ctd = new ChiTietChiDinh();

        ctd.setMaChiDinh(rs.getInt("maChiDinh"));
        ctd.setMaBenhAn(new models.entity.HoSoBenhAn(rs.getString("maBenhAn")));
        ctd.setMaDichVu(new models.entity.DichVu(rs.getString("maDichVu")));

        int maRang = rs.getInt("maRang");
        ctd.setMaRang(rs.wasNull() ? null : maRang);

        ctd.setSoLuong(rs.getInt("soLuong"));
        ctd.setDonVi(rs.getString("donVi"));
        ctd.setGhiChu(rs.getString("ghiChu"));

        return ctd;
    }
}
