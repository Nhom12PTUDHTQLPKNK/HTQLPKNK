package controllers;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.image.BufferedImage;
import java.util.regex.Pattern;

/** Tạo và đọc payload QR dùng cho thẻ khách hàng. */
public final class DieuKhienMaQRKhachHang {
    private static final String PREFIX = "CUSTOMER|";
    private static final Pattern CUSTOMER_ID = Pattern.compile("[A-Za-z0-9_-]{1,20}");

    private DieuKhienMaQRKhachHang() { }

    public static BufferedImage createQrImage(String customerId) throws Exception {
        String id = normalizeCustomerId(customerId);
        if (id == null) throw new IllegalArgumentException("Mã khách hàng không hợp lệ.");
        BitMatrix matrix = new QRCodeWriter().encode(PREFIX + id, BarcodeFormat.QR_CODE, 220, 220);
        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    public static String customerIdFromPayload(String payload) {
        if (payload == null || !payload.startsWith(PREFIX)) return null;
        return normalizeCustomerId(payload.substring(PREFIX.length()));
    }

    private static String normalizeCustomerId(String value) {
        if (value == null) return null;
        String id = value.trim();
        return CUSTOMER_ID.matcher(id).matches() ? id : null;
    }
}
