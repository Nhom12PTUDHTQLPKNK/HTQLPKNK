package models.dao;

import sql.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads and persists supplies attached to a treatment indication. */
public class ChiTietChiDinhVatTuDAO {
    public static final class VatTuLuaChon {
        public final String maVatTu, tenVatTu, donViTinh;
        public final int tonKho;
        public final BigDecimal donGia;
        public VatTuLuaChon(String ma, String ten, String donVi, int ton, BigDecimal gia) {
            maVatTu=ma; tenVatTu=ten; donViTinh=donVi; tonKho=ton; donGia=gia==null?BigDecimal.ZERO:gia;
        }
        @Override public String toString() { return maVatTu+" - "+tenVatTu+" (tồn "+tonKho+")"; }
    }
    public static final class VatTuSuDung {
        public final VatTuLuaChon vatTu;
        public final int soLuong;
        public VatTuSuDung(VatTuLuaChon vatTu, int soLuong) { this.vatTu=vatTu; this.soLuong=soLuong; }
    }

    public List<VatTuLuaChon> getVatTuCoTheSuDung() throws SQLException {
        List<VatTuLuaChon> rows=new ArrayList<>();
        String sql="SELECT maVatTu,tenVatTu,donViTinh,ISNULL(soLuongTon,0) soLuongTon,"
                + "ROUND(ISNULL(giaBan,0)*1.05,0) giaThanhToan FROM dbo.VatTu "
                + "WHERE ISNULL(soLuongTon,0)>0 ORDER BY tenVatTu";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()) {
            while(r.next()) rows.add(new VatTuLuaChon(r.getString("maVatTu"),r.getString("tenVatTu"),
                    r.getString("donViTinh"),r.getInt("soLuongTon"),r.getBigDecimal("giaThanhToan")));
        }
        return rows;
    }

    public List<VatTuSuDung> getUsage(int maChiDinh) throws SQLException {
        List<VatTuSuDung> items = new ArrayList<>();
        String sql = "SELECT v.maVatTu,v.tenVatTu,v.donViTinh,ISNULL(v.soLuongTon,0) soLuongTon,"
                + "c.donGia,c.soLuong FROM dbo.ChiTietChiDinhVatTu c "
                + "INNER JOIN dbo.VatTu v ON v.maVatTu=c.maVatTu "
                + "WHERE c.maChiDinh=? ORDER BY v.tenVatTu";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, maChiDinh);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    VatTuLuaChon vatTu = new VatTuLuaChon(r.getString("maVatTu"), r.getString("tenVatTu"),
                            r.getString("donViTinh"), r.getInt("soLuongTon"), r.getBigDecimal("donGia"));
                    items.add(new VatTuSuDung(vatTu, r.getInt("soLuong")));
                }
            }
        }
        return items;
    }

    public void replaceUsage(int maChiDinh, List<VatTuSuDung> items) throws SQLException {
        String delete="DELETE FROM dbo.ChiTietChiDinhVatTu WHERE maChiDinh=?";
        String insert="INSERT INTO dbo.ChiTietChiDinhVatTu(maChiDinh,maVatTu,soLuong,donGia) VALUES(?,?,?,?)";
        try(Connection c=DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement check=c.prepareStatement("SELECT ISNULL(soLuongTon,0) FROM dbo.VatTu WITH (UPDLOCK,ROWLOCK) WHERE maVatTu=?")) {
                    for(VatTuSuDung item:items) {
                        check.setString(1,item.vatTu.maVatTu);
                        try(ResultSet r=check.executeQuery()) {
                            if(!r.next() || r.getInt(1)<item.soLuong)
                                throw new SQLException("Vật tư "+item.vatTu.tenVatTu+" đã hết hoặc không đủ tồn kho.");
                        }
                    }
                }
                try(PreparedStatement d=c.prepareStatement(delete);PreparedStatement p=c.prepareStatement(insert)) {
                    d.setInt(1,maChiDinh); d.executeUpdate();
                    for(VatTuSuDung item:items) {
                        p.setInt(1,maChiDinh); p.setString(2,item.vatTu.maVatTu);
                        p.setInt(3,item.soLuong); p.setBigDecimal(4,item.vatTu.donGia); p.addBatch();
                    }
                    if(!items.isEmpty()) p.executeBatch();
                }
                c.commit();
            } catch(SQLException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }
}
