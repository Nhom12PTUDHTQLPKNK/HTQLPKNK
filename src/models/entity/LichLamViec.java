package models.entity;

import java.sql.Date;

/**
 * Entity class cho bảng LichLamViec
 */
public class LichLamViec {
    private String maLichLamViec;
    private NhanVien nhanVien;
    private Date ngayLamViec;
    private String gioBatDau;
    private String gioKetThuc;
    private String trangThai;

    public LichLamViec() {}

    public LichLamViec(String maLichLamViec, NhanVien maNhanVien, Date ngayLamViec, String gioBatDau, String gioKetThuc, String trangThai) {
        this.maLichLamViec = maLichLamViec;
        this.nhanVien = maNhanVien;
        this.ngayLamViec = ngayLamViec;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.trangThai = trangThai;
    }

    public String getMaLichLamViec() { return maLichLamViec; }
    public void setMaLichLamViec(String maLichLamViec) { this.maLichLamViec = maLichLamViec; }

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

    public Date getNgayLamViec() { return ngayLamViec; }
    public void setNgayLamViec(Date ngayLamViec) { this.ngayLamViec = ngayLamViec; }

    public String getGioBatDau() { return gioBatDau; }
    public void setGioBatDau(String gioBatDau) { this.gioBatDau = gioBatDau; }

    public String getGioKetThuc() { return gioKetThuc; }
    public void setGioKetThuc(String gioKetThuc) { this.gioKetThuc = gioKetThuc; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return "LichLamViec{" + "maLichLamViec='" + maLichLamViec + '\'' + ", nhanVien=" + nhanVien + ", ngayLamViec=" + ngayLamViec + ", gioBatDau='" + gioBatDau + '\'' + ", gioKetThuc='" + gioKetThuc + '\'' + ", trangThai='" + trangThai + '\'' + '}';
    }
}
