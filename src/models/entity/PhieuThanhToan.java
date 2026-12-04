package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng PhieuThanhToan
 */
public class PhieuThanhToan {
    private String maPhieu;
    private HoaDon hoaDon;
    private KhachHang khachHang;
    private NhanVien nhanVien;
    private Date ngayThanhToan;
    private String hinhThucThanhToan;
    private Double daThanhToan;
    private Double soTienConLai;
    private String ghiChu;

    public PhieuThanhToan() {}

    public String getMaPhieu() { return maPhieu; }
    public void setMaPhieu(String maPhieu) { this.maPhieu = maPhieu; }

    public HoaDon getMaHoaDon() { return hoaDon; }
    public String getMaHoaDonValue() { return hoaDon == null ? null : hoaDon.getMaHoaDon(); }
    public void setMaHoaDon(HoaDon maHoaDon) { this.hoaDon = maHoaDon; }
    public void setMaHoaDonValue(String maHoaDon) {
        if (maHoaDon == null) { this.hoaDon = null; return; }
        if (this.hoaDon == null) this.hoaDon = new HoaDon();
        this.hoaDon.setMaHoaDon(maHoaDon);
    }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }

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

    public Date getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(Date ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }

    public String getHinhThucThanhToan() { return hinhThucThanhToan; }
    public void setHinhThucThanhToan(String hinhThucThanhToan) { this.hinhThucThanhToan = hinhThucThanhToan; }

    public Double getDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(Double daThanhToan) { this.daThanhToan = daThanhToan; }

    public Double getSoTienConLai() { return soTienConLai; }
    public void setSoTienConLai(Double soTienConLai) { this.soTienConLai = soTienConLai; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    @Override
    public String toString() {
        return "PhieuThanhToan{" + "maPhieu='" + maPhieu + '\'' + ", hoaDon=" + hoaDon + ", khachHang=" + khachHang + ", nhanVien=" + nhanVien + ", daThanhToan=" + daThanhToan + ", soTienConLai=" + soTienConLai + ", hinhThucThanhToan='" + hinhThucThanhToan + '\'' + '}';
    }
}