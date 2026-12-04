package models.dao;

import sql.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** SQL access for medicine lots and their price/quantity snapshots. */
public class LoThuocDAO {
    public static final class ThuocLuaChon {
        public final String maThuoc, tenThuoc, donViTinh;
        public final BigDecimal giaNhap, giaBan;
        public ThuocLuaChon(String maThuoc, String tenThuoc, String donViTinh, BigDecimal giaNhap, BigDecimal giaBan) {
            this.maThuoc = maThuoc; this.tenThuoc = tenThuoc; this.donViTinh = donViTinh;
            this.giaNhap = giaNhap; this.giaBan = giaBan;
        }
        @Override public String toString() { return maThuoc + " - " + tenThuoc; }
    }

    public static final class LoThuoc {
        public final String maThuoc, tenThuoc, soLo, donViTinh, nhaCungCap;
        public final LocalDate hanSuDung;
        public final int soLuongTon;
        public final BigDecimal giaNhap, giaBan;
        public LoThuoc(String maThuoc, String tenThuoc, String soLo, String donViTinh, String nhaCungCap,
                       LocalDate hanSuDung, int soLuongTon, BigDecimal giaNhap, BigDecimal giaBan) {
            this.maThuoc=maThuoc; this.tenThuoc=tenThuoc; this.soLo=soLo; this.donViTinh=donViTinh;
            this.nhaCungCap=nhaCungCap; this.hanSuDung=hanSuDung; this.soLuongTon=soLuongTon;
            this.giaNhap=giaNhap; this.giaBan=giaBan;
        }
    }

    public List<ThuocLuaChon> medicines() throws SQLException {
        List<ThuocLuaChon> rows = new ArrayList<>();
        String sql = "SELECT MaThuoc, TenThuoc, COALESCE(NULLIF(QuyCachDongGoi,N''),N'Đơn vị') donViTinh, GiaNhap, GiaBan " +
                "FROM THUOC WHERE TrangThai=1 ORDER BY TenThuoc";
        try (Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) rows.add(new ThuocLuaChon(r.getString("MaThuoc"),r.getString("TenThuoc"),
                    r.getString("donViTinh"),r.getBigDecimal("GiaNhap"),r.getBigDecimal("GiaBan")));
        }
        return rows;
    }

    public List<LoThuoc> listLots() throws SQLException {
        List<LoThuoc> rows = new ArrayList<>();
        String sql = "SELECT L.MaThuoc,T.TenThuoc,L.SoLo,L.DonViTinh,L.NhaCungCap,L.HanSuDung,L.SoLuongTon,L.GiaNhap,L.GiaBan " +
                "FROM dbo.LoThuoc L JOIN dbo.THUOC T ON L.MaThuoc=T.MaThuoc ORDER BY T.TenThuoc,L.HanSuDung,L.SoLo";
        try (Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) {
                Date expiry=r.getDate("HanSuDung");
                rows.add(new LoThuoc(r.getString("MaThuoc"),r.getString("TenThuoc"),r.getString("SoLo"),
                        r.getString("DonViTinh"),r.getString("NhaCungCap"),expiry==null?null:expiry.toLocalDate(),
                        r.getInt("SoLuongTon"),r.getBigDecimal("GiaNhap"),r.getBigDecimal("GiaBan")));
            }
        }
        return rows;
    }

    public void createLot(String maThuoc, String soLo, LocalDate hanSuDung, int soLuong,
                          String donViTinh, BigDecimal giaNhap, BigDecimal giaBan, String nhaCungCap, String ghiChu)
            throws SQLException {
        if (giaNhap == null || giaNhap.signum() <= 0)
            throw new IllegalArgumentException("Giá nhập của lô thuốc phải lớn hơn 0.");
        String sql = "INSERT INTO dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NhaCungCap,GhiChu,NgayTao) " +
                "VALUES (?,?,?,?,?,?,?,?,?,GETDATE())";
        try (Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,maThuoc); p.setString(2,soLo.trim().toUpperCase());
            if(hanSuDung==null) p.setNull(3,java.sql.Types.DATE); else p.setDate(3,Date.valueOf(hanSuDung));
            p.setInt(4,soLuong); p.setString(5,donViTinh.trim()); p.setBigDecimal(6,giaNhap); p.setBigDecimal(7,giaBan);
            if(nhaCungCap==null||nhaCungCap.trim().isEmpty()) p.setNull(8,java.sql.Types.NVARCHAR); else p.setString(8,nhaCungCap.trim());
            if(ghiChu==null||ghiChu.trim().isEmpty()) p.setNull(9,java.sql.Types.NVARCHAR); else p.setString(9,ghiChu.trim());
            p.executeUpdate();
        }
    }

    public BigDecimal purchasePrice(String maThuoc, String soLo) throws SQLException {
        String sql="SELECT COALESCE((SELECT GiaNhap FROM dbo.LoThuoc WHERE MaThuoc=? AND SoLo=?),T.GiaNhap,0) " +
                "FROM dbo.THUOC T WHERE T.MaThuoc=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,maThuoc);p.setString(2,soLo);p.setString(3,maThuoc);
            try(ResultSet r=p.executeQuery()){
                if (!r.next()) throw new SQLException("Không tìm thấy thuốc " + maThuoc + ".");
                BigDecimal price = r.getBigDecimal(1);
                if (price == null || price.signum() <= 0)
                    throw new SQLException("Thuốc/lô " + maThuoc + " chưa có giá nhập lớn hơn 0.");
                return price;
            }
        }
    }

    /** Applies an already validated warehouse movement to the persisted lot balance. */
    public void applyDelta(String maThuoc, String soLo, int delta, LocalDate expiry, String unit) throws SQLException {
        String update="UPDATE dbo.LoThuoc SET SoLuongTon=SoLuongTon+? WHERE MaThuoc=? AND SoLo=? AND SoLuongTon+?>=0";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(update)){
            p.setInt(1,delta);p.setString(2,maThuoc);p.setString(3,soLo);p.setInt(4,delta);
            if(p.executeUpdate()>0)return;
        }
        if(delta<0) throw new SQLException("Không tìm thấy lô thuốc hoặc tồn SQL không đủ để xuất/điều chỉnh giảm.");
        String insert="INSERT INTO dbo.LoThuoc (MaThuoc,SoLo,HanSuDung,SoLuongTon,DonViTinh,GiaNhap,GiaBan,NgayTao) " +
                "SELECT ?,?,?,?,COALESCE(NULLIF(QuyCachDongGoi,N''),?),GiaNhap,GiaBan,GETDATE() FROM dbo.THUOC WHERE MaThuoc=?";
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement(insert)){
            p.setString(1,maThuoc);p.setString(2,soLo);
            if(expiry==null)p.setNull(3,java.sql.Types.DATE);else p.setDate(3,Date.valueOf(expiry));
            p.setInt(4,delta);p.setString(5,unit==null?"Đơn vị":unit);p.setString(6,maThuoc);
            if(p.executeUpdate()==0)throw new SQLException("Không tìm thấy thuốc " + maThuoc + " trong SQL Server.");
        }
    }
}
