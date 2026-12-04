package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng HoSoBenhAn
 */
public class HoSoBenhAn {
    private String maBenhAn;
    private KhachHang khachHang;
    private NhanVien nhanVien;
    private String tenNhanVien;
    private Date ngayKham;
    private String ketQuaKham;
    private String chuanDoan;
    private String trangThai;

    public HoSoBenhAn() {}
    public HoSoBenhAn(String maBenhAn) { this.maBenhAn = maBenhAn; }

    public HoSoBenhAn(String maBenhAn, KhachHang maKhachHang, NhanVien maNhanVien, Date ngayKham, String ketQuaKham, String chuanDoan, String trangThai) {
        this.maBenhAn = maBenhAn;
        this.khachHang = maKhachHang;
        this.nhanVien = maNhanVien;
        this.ngayKham = ngayKham;
        this.ketQuaKham = ketQuaKham;
        this.chuanDoan = chuanDoan;
        this.trangThai = trangThai;
    }

    public String getMaBenhAn() { return maBenhAn; }
    public String getMaBenhAnValue() { return maBenhAn; }
    public void setMaBenhAnValue(String value) { this.maBenhAn = value; }
    public void setMaBenhAn(String maBenhAn) { this.maBenhAn = maBenhAn; }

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

    public String getTenNhanVien() { return tenNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }

    public Date getNgayKham() { return ngayKham; }
    public void setNgayKham(Date ngayKham) { this.ngayKham = ngayKham; }

    public String getKetQuaKham() { return ketQuaKham; }
    public void setKetQuaKham(String ketQuaKham) { this.ketQuaKham = ketQuaKham; }

    public String getChuanDoan() { return chuanDoan; }
    public void setChuanDoan(String chuanDoan) { this.chuanDoan = chuanDoan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return "HoSoBenhAn{" + "maBenhAn='" + maBenhAn + '\'' + ", khachHang=" + khachHang + ", nhanVien=" + nhanVien + ", ngayKham=" + ngayKham + ", chuanDoan='" + chuanDoan + '\'' + ", trangThai='" + trangThai + '\'' + '}';
    }
}
