package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng LichHen
 */
public class LichHen {
    private String maLichHen;
    private KhachHang khachHang;
    private NhanVien nhanVien;
    private Date ngayHen;
    private String gioKham;
    private String trangThai;
    private String ghiChu;

    public LichHen() {}

    public LichHen(String maLichHen, String maKhachHang, String maNhanVien, Date ngayHen, String gioKham, String trangThai, String ghiChu) {
        this.maLichHen = maLichHen;
        setMaKhachHang(maKhachHang);
        setMaNhanVien(maNhanVien);
        this.ngayHen = ngayHen;
        this.gioKham = gioKham;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public String getMaLichHen() { return maLichHen; }
    public void setMaLichHen(String maLichHen) { this.maLichHen = maLichHen; }

    public String getMaKhachHang() { return khachHang == null ? null : khachHang.getMaKhachHang(); }
    public void setMaKhachHang(String maKhachHang) {
        if (maKhachHang == null) { this.khachHang = null; return; }
        if (this.khachHang == null) this.khachHang = new KhachHang();
        this.khachHang.setMaKhachHang(maKhachHang);
    }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public String getMaNhanVien() { return nhanVien == null ? null : nhanVien.getMaNhanVien(); }
    public void setMaNhanVien(String maNhanVien) {
        if (maNhanVien == null) { this.nhanVien = null; return; }
        if (this.nhanVien == null) this.nhanVien = new NhanVien();
        this.nhanVien.setMaNhanVien(maNhanVien);
    }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public Date getNgayHen() { return ngayHen; }
    public void setNgayHen(Date ngayHen) { this.ngayHen = ngayHen; }

    public String getGioKham() { return gioKham; }
    public void setGioKham(String gioKham) { this.gioKham = gioKham; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    @Override
    public String toString() {
        return "LichHen{" +
                "maLichHen='" + maLichHen + '\'' +
                ", maKhachHang='" + getMaKhachHang() + '\'' +
                ", ngayHen=" + ngayHen +
                ", gioKham='" + gioKham + '\'' +
                ", trangThai='" + trangThai + '\'' +
                '}';
    }
}