package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng DonThuoc
 */
public class DonThuoc {
    private String maDonThuoc;
    private HoSoBenhAn benhAn;
    private NhanVien nhanVien;
    private KhachHang khachHang;
    private Thuoc thuoc;
    private String tenThuoc;
    private Date ngayKe;
    private String ghiChu;
    private int soLuong;
    private String cachDung;

    public DonThuoc() {}

    public DonThuoc(String maDonThuoc, HoSoBenhAn maBenhAn, NhanVien maNhanVien, KhachHang maKhachHang, Thuoc maThuoc, String tenThuoc, Date ngayKe, String ghiChu, int soLuong, String cachDung) {
        this.maDonThuoc = maDonThuoc;
        this.benhAn = maBenhAn;
        this.nhanVien = maNhanVien;
        this.khachHang = maKhachHang;
        this.thuoc = maThuoc;
        this.tenThuoc = tenThuoc;
        this.ngayKe = ngayKe;
        this.ghiChu = ghiChu;
        this.soLuong = soLuong;
        this.cachDung = cachDung;
    }

    public String getMaDonThuoc() { return maDonThuoc; }
    public void setMaDonThuoc(String maDonThuoc) { this.maDonThuoc = maDonThuoc; }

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

    public Thuoc getMaThuoc() { return thuoc; }
    public String getMaThuocValue() { return thuoc == null ? null : thuoc.getMaThuoc(); }
    public void setMaThuoc(Thuoc maThuoc) { this.thuoc = maThuoc; }
    public void setMaThuocValue(String maThuoc) {
        if (maThuoc == null) { this.thuoc = null; return; }
        if (this.thuoc == null) this.thuoc = new Thuoc();
        this.thuoc.setMaThuoc(maThuoc);
    }
    public Thuoc getThuoc() { return thuoc; }
    public void setThuoc(Thuoc thuoc) { this.thuoc = thuoc; }

    public String getTenThuoc() { return tenThuoc; }
    public void setTenThuoc(String tenThuoc) { this.tenThuoc = tenThuoc; }

    public Date getNgayKe() { return ngayKe; }
    public void setNgayKe(Date ngayKe) { this.ngayKe = ngayKe; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public String getCachDung() { return cachDung; }
    public void setCachDung(String cachDung) { this.cachDung = cachDung; }

    @Override
    public String toString() {
        return "DonThuoc{" + "maDonThuoc='" + maDonThuoc + '\'' + ", benhAn=" + benhAn + ", nhanVien=" + nhanVien + ", khachHang=" + khachHang + ", thuoc=" + thuoc + ", tenThuoc='" + tenThuoc + '\'' + ", soLuong=" + soLuong + '}';
    }
}