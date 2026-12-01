package views;

import controllers.XuatBangPDF;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManHinhTroGiup extends JPanel {
    private static final Color NAVY = new Color(15, 29, 69);
    private static final Color BG_CANVAS = new Color(243, 248, 253);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_LIGHT = new Color(224, 233, 243);

    public ManHinhTroGiup() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("📖 Trợ giúp phím tắt hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(NAVY);
        add(title, BorderLayout.NORTH);

        String[] columns = {"Chức năng", "Phím tắt nhanh"};
        Object[][] data = {
            {"Bảng điều khiển", "F5"},
            {"Đổi mật khẩu", "Ctrl + M"},
            {"Nhật ký hoạt động", "Alt + L"},
            {"Phân quyền và tài khoản", "Ctrl + Shift + U"},
            {"Trợ giúp", "Shift + F1"},
            {"Dịch vụ nha khoa", "Ctrl + D"},
            {"Chương trình khuyến mãi", "Ctrl + O"},
            {"Khách hàng / Bệnh nhân", "Ctrl + K"},
            {"Nhân viên", "Ctrl + E"},
            {"Hồ sơ bệnh án", "Ctrl + T"},
            {"Sơ đồ răng chuẩn", "Ctrl + Shift + D"},
            {"Danh mục thuốc chuẩn", "Ctrl + Shift + M"},
            {"Cập nhật kho vật tư, thiết bị", "Ctrl + H"},
            {"Cập nhật nhân sự và tài khoản", "Ctrl + U"},
            {"Đặt lịch hẹn", "Ctrl + B"},
            {"Quản lý / xác nhận lịch hẹn", "Ctrl + N"},
            {"Khám bệnh và chỉ định", "F1"},
            {"Bán hàng và hóa đơn", "F4"},
            {"Kê đơn thuốc điện tử", "F3"},
            {"Phân ca lịch làm việc", "Ctrl + Shift + F5"},
            {"Tra cứu khách hàng, điểm tích lũy", "F6"},
            {"Tra cứu lịch hẹn", "F7"},
            {"Tra cứu khuyến mãi", "F8"},
            {"Tra cứu lịch làm việc", "F9"},
            {"Tra cứu tồn kho, thuốc", "F10"},
            {"Tra cứu hóa đơn, phiếu thu", "F11"},
            {"Doanh thu, chi phí và công nợ", "Ctrl + Shift + R"},
            {"Thống kê dịch vụ và hiệu suất nha sĩ", "Ctrl + Shift + E"},
            {"Thống kê xuất nhập tồn kho", "Ctrl + Shift + A"}
        };

        DefaultTableModel tableModel = new DefaultTableModel(data, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        XuatBangPDF.install(table, "Hướng dẫn phím tắt");
        table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        table.setForeground(NAVY);
        table.setGridColor(new Color(240, 244, 248));
        table.setSelectionBackground(new Color(225, 240, 255));
        table.setSelectionForeground(NAVY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 17));
        table.getTableHeader().setBackground(new Color(245, 248, 253));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 48));
        table.getColumnModel().getColumn(0).setPreferredWidth(650);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(1).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {{
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 16));
        }});

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scrollPane.getViewport().setBackground(CARD_BG);

        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }
}
