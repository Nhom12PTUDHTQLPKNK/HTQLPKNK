package models.dao;

/** Query definitions for date based clinic reports. */
public final class BaoCaoPhongKhamDAO {
    private BaoCaoPhongKhamDAO() {}

    public static String periodExpression(String column, String period) {
        if ("MONTH".equals(period)) return "CONVERT(CHAR(7), " + column + ", 126)";
        if ("YEAR".equals(period)) return "CONVERT(CHAR(4), YEAR(" + column + "))";
        return "CONVERT(VARCHAR(10), " + column + ", 103)";
    }

    public static String revenueDebtQuery(String key) {
        return "SELECT " + key + " AS ky, COUNT(*) AS soHoaDon, "
                + "SUM(CASE WHEN H.tongTienTruocGiam > 0 THEN H.tongThanhToan ELSE "
                + "COALESCE(SV.tienDichVu,0)+COALESCE(VT.tienVatTu,0)+COALESCE(TH.tienThuoc,0) END) AS doanhThu, "
                + "SUM(COALESCE(P.daThu, 0)) AS daThu, "
                + "SUM(CASE WHEN (CASE WHEN H.tongTienTruocGiam > 0 THEN H.tongThanhToan ELSE "
                + "COALESCE(SV.tienDichVu,0)+COALESCE(VT.tienVatTu,0)+COALESCE(TH.tienThuoc,0) END) - COALESCE(P.daThu,0) > 0 "
                + "THEN (CASE WHEN H.tongTienTruocGiam > 0 THEN H.tongThanhToan ELSE "
                + "COALESCE(SV.tienDichVu,0)+COALESCE(VT.tienVatTu,0)+COALESCE(TH.tienThuoc,0) END) - COALESCE(P.daThu,0) ELSE 0 END) AS congNo, "
                + "SUM(COALESCE(CP.chiPhiThuoc,THN.chiPhiThuocCu,0)) AS chiPhi "
                + "FROM HoaDon H "
                + "LEFT JOIN (SELECT C.maBenhAn, SUM(CAST(C.soLuong AS DECIMAL(18,2))*D.donGia) AS tienDichVu "
                + "FROM ChiTietChiDinh C JOIN DichVu D ON C.maDichVu=D.maDichVu GROUP BY C.maBenhAn) SV ON H.maBenhAn=SV.maBenhAn "
                + "LEFT JOIN (SELECT maHoaDon, SUM(CAST(soLuong AS DECIMAL(18,2))*donGia) AS tienVatTu FROM ChiTietHoaDon WHERE maVatTu IS NOT NULL GROUP BY maHoaDon) VT ON H.maHoaDon=VT.maHoaDon "
                + "LEFT JOIN (SELECT maBenhAn, SUM(CAST(D.soLuong AS DECIMAL(18,2))*T.GiaBan) AS tienThuoc FROM DonThuoc D JOIN THUOC T ON D.maThuoc=T.MaThuoc GROUP BY maBenhAn) TH ON H.maBenhAn=TH.maBenhAn "
                + "LEFT JOIN (SELECT maHoaDon, SUM(CAST(soLuong AS DECIMAL(18,2))*donGiaNhap) AS chiPhiThuoc FROM ChiTietHoaDonThuoc GROUP BY maHoaDon) CP ON H.maHoaDon=CP.maHoaDon "
                + "LEFT JOIN (SELECT D.maBenhAn, SUM(CAST(D.soLuong AS DECIMAL(18,2))*T.GiaNhap) AS chiPhiThuocCu FROM DonThuoc D JOIN THUOC T ON D.maThuoc=T.MaThuoc GROUP BY D.maBenhAn) THN ON H.maBenhAn=THN.maBenhAn "
                + "LEFT JOIN (SELECT maHoaDon, SUM(daThanhToan) AS daThu FROM PhieuThanhToan GROUP BY maHoaDon) P ON H.maHoaDon=P.maHoaDon "
                + "WHERE H.ngayLap >= ? AND H.ngayLap < DATEADD(DAY,1,?) "
                + "GROUP BY " + key + " ORDER BY MIN(H.ngayLap)";
    }

    public static String serviceDentistQuery(String key) {
        return "SELECT " + key + " AS ky, N.maNhanVien, N.tenNhanVien, D.maDichVu, "
                + "COALESCE(D.tenDichVu, N'Chưa ghi nhận dịch vụ') AS tenDichVu, "
                + "COUNT(DISTINCT BA.maBenhAn) AS soHoSo, SUM(COALESCE(CT.soLuong, 0)) AS soLuong, "
                + "SUM(COALESCE(CT.soLuong, 0) * COALESCE(CT.donGia, 0)) AS doanhThu "
                + "FROM HoSoBenhAn BA INNER JOIN NhanVien N ON BA.maNhanVien = N.maNhanVien "
                + "LEFT JOIN HoaDon H ON H.maBenhAn = BA.maBenhAn "
                + "LEFT JOIN ChiTietHoaDon CT ON CT.maHoaDon = H.maHoaDon "
                + "LEFT JOIN DichVu D ON D.maDichVu = CT.maDichVu "
                + "WHERE BA.ngayKham >= ? AND BA.ngayKham < DATEADD(DAY, 1, ?) "
                + "AND (N.chucVu LIKE N'%Bác sĩ%' OR N.chucVu LIKE N'%Nha sĩ%') "
                + "GROUP BY " + key + ", N.maNhanVien, N.tenNhanVien, D.maDichVu, D.tenDichVu "
                + "ORDER BY MIN(BA.ngayKham), N.tenNhanVien, D.tenDichVu";
    }
}
