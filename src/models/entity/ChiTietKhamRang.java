
package models.entity;

public class ChiTietKhamRang {

    private int maChiTietKham;
    private HoSoBenhAn benhAn;
    private int maRang;
    private String tinhTrang;
    private String mucDo;
    private String trieuChung;
    private String chanDoan;
    private String ghiChu;

    // Constructor mặc định
    public ChiTietKhamRang() {
    }

    // Constructor đầy đủ
    public ChiTietKhamRang(int maChiTietKham, HoSoBenhAn maBenhAn,
            int maRang, String tinhTrang, String mucDo,
            String trieuChung, String chanDoan, String ghiChu) {

        this.maChiTietKham = maChiTietKham;
        this.benhAn = maBenhAn;
        this.maRang = maRang;
        this.tinhTrang = tinhTrang;
        this.mucDo = mucDo;
        this.trieuChung = trieuChung;
        this.chanDoan = chanDoan;
        this.ghiChu = ghiChu;
    }

    // Constructor thêm mới
    public ChiTietKhamRang(HoSoBenhAn maBenhAn, int maRang,
            String tinhTrang, String mucDo,
            String trieuChung, String chanDoan, String ghiChu) {

        this.benhAn = maBenhAn;
        this.maRang = maRang;
        this.tinhTrang = tinhTrang;
        this.mucDo = mucDo;
        this.trieuChung = trieuChung;
        this.chanDoan = chanDoan;
        this.ghiChu = ghiChu;
    }

    public int getMaChiTietKham() {
        return maChiTietKham;
    }

    public void setMaChiTietKham(int maChiTietKham) {
        this.maChiTietKham = maChiTietKham;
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

    public int getMaRang() {
        return maRang;
    }

    public void setMaRang(int maRang) {
        this.maRang = maRang;
    }

    public String getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(String tinhTrang) {
        this.tinhTrang = tinhTrang;
    }

    public String getMucDo() {
        return mucDo;
    }

    public void setMucDo(String mucDo) {
        this.mucDo = mucDo;
    }

    public String getTrieuChung() {
        return trieuChung;
    }

    public void setTrieuChung(String trieuChung) {
        this.trieuChung = trieuChung;
    }

    public String getChanDoan() {
        return chanDoan;
    }

    public void setChanDoan(String chanDoan) {
        this.chanDoan = chanDoan;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    @Override
    public String toString() {
        return "ChiTietKhamRang{" + "maChiTietKham=" + maChiTietKham + ", benhAn=" + benhAn + ", maRang=" + maRang + ", tinhTrang='" + tinhTrang + '\'' + ", mucDo='" + mucDo + '\'' + ", chanDoan='" + chanDoan + '\'' + '}';
    }
}
