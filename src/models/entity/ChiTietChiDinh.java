
package models.entity;

public class ChiTietChiDinh {

    private int maChiDinh;
    private HoSoBenhAn benhAn;
    private DichVu dichVu;
    private Integer maRang;
    private int soLuong;
    private String donVi;
    private String ghiChu;

    // Constructor mặc định
    public ChiTietChiDinh() {
    }

    // Constructor đầy đủ
    public ChiTietChiDinh(int maChiDinh, HoSoBenhAn maBenhAn,
            DichVu maDichVu, Integer maRang,
            int soLuong, String donVi, String ghiChu) {

        this.maChiDinh = maChiDinh;
        this.benhAn = maBenhAn;
        this.dichVu = maDichVu;
        this.maRang = maRang;
        this.soLuong = soLuong;
        this.donVi = donVi;
        this.ghiChu = ghiChu;
    }

    // Constructor thêm mới
    public ChiTietChiDinh(HoSoBenhAn maBenhAn, DichVu maDichVu,
            Integer maRang, int soLuong,
            String donVi, String ghiChu) {

        this.benhAn = maBenhAn;
        this.dichVu = maDichVu;
        this.maRang = maRang;
        this.soLuong = soLuong;
        this.donVi = donVi;
        this.ghiChu = ghiChu;
    }

    public int getMaChiDinh() {
        return maChiDinh;
    }

    public void setMaChiDinh(int maChiDinh) {
        this.maChiDinh = maChiDinh;
    }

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

    public Integer getMaRang() {
        return maRang;
    }

    public void setMaRang(Integer maRang) {
        this.maRang = maRang;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "ChiTietChiDinh{" + "maChiDinh=" + maChiDinh + ", benhAn=" + benhAn + ", dichVu=" + dichVu + ", maRang=" + maRang + ", soLuong=" + soLuong + ", donVi='" + donVi + '\'' + '}';
    }
}
