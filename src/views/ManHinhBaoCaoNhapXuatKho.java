package views;

import controllers.DieuKhienBaoCaoNgay;

public class ManHinhBaoCaoNhapXuatKho extends ManHinhBaoCaoTheoNgay {
    public ManHinhBaoCaoNhapXuatKho() {
        super("Thống Kê Nhập, Xuất & Tồn Kho",
                "Số liệu xuất thuốc lấy từ đơn kê; phiếu xuất vật tư được tạo khi thanh toán hóa đơn. Tồn kho hiển thị số hiện tại.",
                new String[]{"Kỳ", "Loại số liệu", "Mã hàng", "Tên hàng", "Số lượng", "Đơn vị / ghi chú"},
                DieuKhienBaoCaoNgay.NHAP_XUAT_KHO);
    }
}
