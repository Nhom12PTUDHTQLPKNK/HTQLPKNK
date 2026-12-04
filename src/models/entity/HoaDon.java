package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng HoaDon
 */
public class HoaDon {
    private String maHoaDon;
    private HoSoBenhAn benhAn;
    private KhachHang khachHang;
    private NhanVien nhanVien;
    private KhuyenMai khuyenMai;
    private Date ngayLap;

    public HoaDon() {}

    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getMaBenhAn() { return benhAn == null ? null : benhAn.getMaBenhAn(); }
    public void setMaBenhAn(String maBenhAn) {
        if (maBenhAn == null) { this.benhAn = null; return; }
        if (this.benhAn == null) this.benhAn = new HoSoBenhAn();
        this.benhAn.setMaBenhAn(maBenhAn);
    }
    public HoSoBenhAn getBenhAn() { return benhAn; }
    public void setBenhAn(HoSoBenhAn benhAn) { this.benhAn = benhAn; }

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

    public String getMaKhuyenMai() { return khuyenMai == null ? null : khuyenMai.getMaKhuyenMai(); }
    public void setMaKhuyenMai(String maKhuyenMai) {
        if (maKhuyenMai == null) { this.khuyenMai = null; return; }
        if (this.khuyenMai == null) this.khuyenMai = new KhuyenMai();
        this.khuyenMai.setMaKhuyenMai(maKhuyenMai);
    }
    public KhuyenMai getKhuyenMai() { return khuyenMai; }
    public void setKhuyenMai(KhuyenMai khuyenMai) { this.khuyenMai = khuyenMai; }

    public Date getNgayLap() { return ngayLap; }
    public void setNgayLap(Date ngayLap) { this.ngayLap = ngayLap; }

    @Override
    public String toString() {
        return "HoaDon{" +
                "maHoaDon='" + maHoaDon + '\'' +
                ", maKhachHang='" + getMaKhachHang() + '\'' +
                ", ngayLap=" + ngayLap +
                '}';
    }
}