package views;

import controllers.DieuKhienMaQRKhachHang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.awt.image.BufferedImage;

/** Thẻ khách hàng có mã QR, dùng chung trong màn hình tra cứu và quản lý. */
final class TheKhachHang extends JPanel implements Printable {
    private static final int CARD_WIDTH = 520;
    private static final int CARD_HEIGHT = 320;
    private final String customerId, customerName, phone, tier;
    private final int points;
    private final BufferedImage qr;

    private TheKhachHang(String customerId, String customerName, String phone, int points, String tier,
                         BufferedImage qr) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.points = points;
        this.tier = tier;
        this.qr = qr;
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setMinimumSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false);
    }

    static void previewAndPrint(Component owner, String customerId, String customerName, String phone,
                                int points, String tier) {
        if (customerId == null || customerId.trim().isEmpty()) {
            JOptionPane.showMessageDialog(owner, "Không tìm thấy mã khách hàng.", "Không thể tạo thẻ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            TheKhachHang card = new TheKhachHang(customerId.trim(), customerName, phone, points, tier,
                    DieuKhienMaQRKhachHang.createQrImage(customerId));
            JPanel preview = new JPanel(new BorderLayout(0, 12));
            preview.setBorder(new EmptyBorder(14, 14, 6, 14));
            preview.add(card, BorderLayout.CENTER);
            preview.add(new JLabel("Mã QR chứa mã khách hàng để tra cứu nhanh.", SwingConstants.CENTER), BorderLayout.SOUTH);
            int result = JOptionPane.showOptionDialog(owner, preview, "Xem trước thẻ khách hàng",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                    new String[]{"In thẻ", "Đóng"}, "In thẻ");
            if (result == 0) print(owner, card, customerName);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(owner, "Không thể tạo thẻ khách hàng: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void print(Component owner, TheKhachHang card, String name) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Thẻ khách hàng - " + (name == null ? "" : name));
        PageFormat page = job.defaultPage();
        page.setOrientation(PageFormat.LANDSCAPE);
        job.setPrintable(card, page);
        if (!job.printDialog()) return;
        try {
            job.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(owner, "Không thể in thẻ: " + ex.getMessage(), "Lỗi in", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, w - 1, h - 1, 24, 24);
        g.setPaint(new GradientPaint(0, 0, new Color(0xE8F2FF), w, 0, new Color(0xFCEAF2)));
        g.fillRoundRect(0, 0, w - 1, 78, 24, 24);
        g.setColor(new Color(0xDCE5F1));
        g.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);

        g.setColor(new Color(0x173B72));
        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.drawString("PHÒNG KHÁM NHA KHOA", 24, 34);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(new Color(0x52627A));
        g.drawString("THẺ KHÁCH HÀNG", 25, 58);

        g.setColor(new Color(0x23334D));
        g.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g.drawString("Họ và tên", 26, 112);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g.drawString(clip(customerName, 27), 26, 140);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g.setColor(new Color(0x53627A));
        g.drawString("Mã khách hàng: " + customerId, 26, 178);
        g.drawString("Điện thoại: " + (phone == null || phone.trim().isEmpty() ? "—" : phone), 26, 205);
        g.drawString("Hạng thành viên: " + (tier == null ? "Thành viên" : tier), 26, 232);
        g.drawString("Điểm tích lũy: " + points, 26, 259);

        int qrSize = Math.min(150, Math.max(90, h - 104));
        g.drawImage(qr, w - qrSize - 24, 100, qrSize, qrSize, null);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g.setColor(new Color(0x6B7794));
        g.drawString("Quét QR để tìm khách hàng", w - qrSize - 27, 272);
        g.dispose();
    }

    private static String clip(String value, int max) {
        if (value == null || value.trim().isEmpty()) return "Khách hàng";
        String text = value.trim();
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;
        Graphics2D g = (Graphics2D) graphics.create();
        double scale = Math.min((pageFormat.getImageableWidth() - 20) / CARD_WIDTH,
                (pageFormat.getImageableHeight() - 20) / CARD_HEIGHT);
        scale = Math.min(1.0, scale);
        double x = pageFormat.getImageableX() + (pageFormat.getImageableWidth() - CARD_WIDTH * scale) / 2;
        double y = pageFormat.getImageableY() + (pageFormat.getImageableHeight() - CARD_HEIGHT * scale) / 2;
        g.translate(x, y);
        g.scale(scale, scale);
        setSize(CARD_WIDTH, CARD_HEIGHT);
        paint(g);
        g.dispose();
        return PAGE_EXISTS;
    }
}
