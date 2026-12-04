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

    public ChiTietHoaDon(HoaDon maHoaDon, DichVu maDichVu, VatTu maVatTu, int soLuong, double donGia) {
        this.hoaDon = maHoaDon;
        this.dichVu = maDichVu;
        this.vatTu = maVatTu;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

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

    public VatTu getMaVatTu() { return vatTu; }
    public String getMaVatTuValue() { return vatTu == null ? null : vatTu.getMaVatTu(); }
    public void setMaVatTu(VatTu maVatTu) { this.vatTu = maVatTu; }
    public void setMaVatTuValue(String maVatTu) {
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
        return "ChiTietHoaDon{" + "hoaDon=" + hoaDon + ", dichVu=" + dichVu + ", vatTu=" + vatTu + ", soLuong=" + soLuong + ", donGia=" + donGia + '}';
    }
}