package models.entity;

import java.util.Date;

/**
 * Entity class cho bảng KeHoachDieuTri
 */
public class KeHoachDieuTri {
    private String maKeHoach;
    private HoSoBenhAn benhAn;
    private NhanVien nhanVien;
    private DichVu dichVu;
    private Date ngayLap;
    private String ghiChu;
    private Integer soLankham;
    private String thoiGianDuKien;
    private Double tongChiPhiDuKien;
    private String trangThai;

    public KeHoachDieuTri() {}

    public String getMaKeHoach() { return maKeHoach; }
    public void setMaKeHoach(String maKeHoach) { this.maKeHoach = maKeHoach; }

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

    public DichVu getMaDichVu() { return dichVu; }
    public String getMaDichVuValue() { return dichVu == null ? null : dichVu.getMaDichVu(); }
    public void setMaDichVu(DichVu maDichVu) { this.dichVu = maDichVu; }
    public void setMaDichVuValue(String maDichVu) {
        if (maDichVu == null) { this.dichVu = null; return; }
        if (this.dichVu == null) this.dichVu = new DichVu();
        this.dichVu.setMaDichVu(maDichVu);
    }
    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }

    public Date getNgayLap() { return ngayLap; }
    public void setNgayLap(Date ngayLap) { this.ngayLap = ngayLap; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public Integer getSoLankham() { return soLankham; }
    public void setSoLankham(Integer soLankham) { this.soLankham = soLankham; }

    public String getThoiGianDuKien() { return thoiGianDuKien; }
    public void setThoiGianDuKien(String thoiGianDuKien) { this.thoiGianDuKien = thoiGianDuKien; }

    public Double getTongChiPhiDuKien() { return tongChiPhiDuKien; }
    public void setTongChiPhiDuKien(Double tongChiPhiDuKien) { this.tongChiPhiDuKien = tongChiPhiDuKien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return "KeHoachDieuTri{" + "maKeHoach='" + maKeHoach + '\'' + ", benhAn=" + benhAn + ", nhanVien=" + nhanVien + ", dichVu=" + dichVu + ", tongChiPhiDuKien=" + tongChiPhiDuKien + ", trangThai='" + trangThai + '\'' + '}';
    }
}