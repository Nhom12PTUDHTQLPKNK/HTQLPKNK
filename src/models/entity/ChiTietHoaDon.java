package models.entity;

/**
 * Entity class cho bảng ChiTietHoaDon (Composite Key: maHoaDon, maDichVu, maVatTu)
 */
public class ChiTietHoaDon {
    private HoaDon hoaDon;
    private DichVu dichVu;
    private VatTu vatTu;
    private int soLuong;
    private double donGia;

    public ChiTietHoaDon() {}

    public ChiTietHoaDon(String maHoaDon, String maDichVu, String maVatTu, int soLuong, double donGia) {
        setMaHoaDon(maHoaDon);
        setMaDichVu(maDichVu);
        setMaVatTu(maVatTu);
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public String getMaHoaDon() { return hoaDon == null ? null : hoaDon.getMaHoaDon(); }
    public void setMaHoaDon(String maHoaDon) {
        if (maHoaDon == null) { this.hoaDon = null; return; }
        if (this.hoaDon == null) this.hoaDon = new HoaDon();
        this.hoaDon.setMaHoaDon(maHoaDon);
    }
    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }

    public String getMaDichVu() { return dichVu == null ? null : dichVu.getMaDichVu(); }
    public void setMaDichVu(String maDichVu) {
        if (maDichVu == null) { this.dichVu = null; return; }
        if (this.dichVu == null) this.dichVu = new DichVu();
        this.dichVu.setMaDichVu(maDichVu);
    }
    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }

    public String getMaVatTu() { return vatTu == null ? null : vatTu.getMaVatTu(); }
    public void setMaVatTu(String maVatTu) {
        if (maVatTu == null) { this.vatTu = null; return; }
        if (this.vatTu == null) this.vatTu = new VatTu();
        this.vatTu.setMaVatTu(maVatTu);
    }
    public VatTu getVatTu() { return vatTu; }
    public void setVatTu(VatTu vatTu) { this.vatTu = vatTu; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) { this.donGia = donGia; }

    public double getThanhTien() { return soLuong * donGia; }

    @Override
    public String toString() {
        return "ChiTietHoaDon{" +
                "maHoaDon='" + getMaHoaDon() + '\'' +
                ", maDichVu='" + getMaDichVu() + '\'' +
                ", soLuong=" + soLuong +
                ", donGia=" + donGia +
                '}';
    }
}