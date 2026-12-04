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
    public HoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getMaHoaDon() { return maHoaDon; }
    public String getMaHoaDonValue() { return maHoaDon; }
    public void setMaHoaDonValue(String value) { this.maHoaDon = value; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public HoSoBenhAn getMaBenhAn() { return benhAn; }
    public String getMaBenhAnValue() { return benhAn == null ? null : benhAn.getMaBenhAn(); }
    public void setMaBenhAn(HoSoBenhAn maBenhAn) { this.benhAn = maBenhAn; }
    public void setMaBenhAnValue(String maBenhAn) {
        if (maBenhAn == null) { this.benhAn = null; return; }
        if (this.benhAn == null) this.benhAn = new HoSoBenhAn();
        this.benhAn.setMaBenhAn(maBenhAn);
    }
    public HoSoBenhAn getBenhAn() { return benhAn; }
    public void setBenhAn(HoSoBenhAn benhAn) { this.benhAn = benhAn; }

    public KhachHang getMaKhachHang() { return khachHang; }
    public String getMaKhachHangValue() { return khachHang == null ? null : khachHang.getMaKhachHang(); }
    public void setMaKhachHang(KhachHang maKhachHang) { this.khachHang = maKhachHang; }
    public void setMaKhachHangValue(String maKhachHang) {
        if (maKhachHang == null) { this.khachHang = null; return; }
        if (this.khachHang == null) this.khachHang = new KhachHang();
        this.khachHang.setMaKhachHang(maKhachHang);
    }
    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public NhanVien getMaNhanVien() { return nhanVien; }
    public String getMaNhanVienValue() { return nhanVien == null ? null : nhanVien.getMaNhanVien(); }
    public void setMaNhanVien(NhanVien maNhanVien) { this.nhanVien = maNhanVien; }
    public void setMaNhanVienValue(String maNhanVien) {
        if (maNhanVien == null) { this.nhanVien = null; return; }
        if (this.nhanVien == null) this.nhanVien = new NhanVien();
        this.nhanVien.setMaNhanVien(maNhanVien);
    }
    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public KhuyenMai getMaKhuyenMai() { return khuyenMai; }
    public String getMaKhuyenMaiValue() { return khuyenMai == null ? null : khuyenMai.getMaKhuyenMai(); }
    public void setMaKhuyenMai(KhuyenMai maKhuyenMai) { this.khuyenMai = maKhuyenMai; }
    public void setMaKhuyenMaiValue(String maKhuyenMai) {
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
        return "HoaDon{" + "maHoaDon='" + maHoaDon + '\'' + ", benhAn=" + benhAn + ", khachHang=" + khachHang + ", nhanVien=" + nhanVien + ", khuyenMai=" + khuyenMai + ", ngayLap=" + ngayLap + '}';
    }
}