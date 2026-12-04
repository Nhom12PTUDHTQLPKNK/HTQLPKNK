package views;

import controllers.KiemSoatTruyCap;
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

        JLabel title = new JLabel("Trợ giúp phím tắt hệ thống");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(NAVY);
        add(title, BorderLayout.NORTH);

        String[] columns = {"Chức năng", "Phím tắt nhanh"};
        String[][] entries = {
            {"Bảng điều khiển", ManHinhMenuChinh.CARD_DASHBOARD},
            {"Đổi mật khẩu", ManHinhMenuChinh.CARD_CHANGE_PASS},
            {"Nhật ký hoạt động", ManHinhMenuChinh.CARD_LOGS},
            {"Phân quyền và tài khoản", ManHinhMenuChinh.CARD_ROLE_PERMISSION},
            {"Trợ giúp", ManHinhMenuChinh.CARD_HELP},
            {"Chức vụ và quyền", ManHinhMenuChinh.CARD_JOB_TITLES},
            {"Dịch vụ nha khoa", ManHinhMenuChinh.CARD_SERVICES},
            {"Chương trình khuyến mãi", ManHinhMenuChinh.CARD_PROMOTIONS},
            {"Khách hàng / Bệnh nhân", ManHinhMenuChinh.CARD_CUSTOMERS},
            {"Nhân viên", ManHinhMenuChinh.CARD_EMPLOYEES},
            {"Hồ sơ bệnh án", ManHinhMenuChinh.CARD_MEDICAL_RECORDS},
            {"Sơ đồ răng", ManHinhMenuChinh.CARD_DENTAL_CHART},
            {"Xem sơ đồ răng", ManHinhMenuChinh.VIEW_DENTAL_CHART},
            {"Tình trạng răng", ManHinhMenuChinh.VIEW_TOOTH_CONDITIONS},
            {"Danh mục thuốc chuẩn", ManHinhMenuChinh.CARD_MEDICINES},
            {"Danh sách thuốc", ManHinhMenuChinh.VIEW_MEDICINE_CATALOG},
            {"Nhóm thuốc", ManHinhMenuChinh.CARD_MEDICINE_GROUPS},
            {"Dạng bào chế", ManHinhMenuChinh.CARD_MEDICINE_FORMS},
            {"Cách sử dụng", ManHinhMenuChinh.CARD_MEDICINE_ROUTES},
            {"Lô thuốc", ManHinhMenuChinh.CARD_MEDICINE_LOTS},
            {"Danh mục vật tư", ManHinhMenuChinh.CARD_SUPPLIES},
            {"Loại điều trị", ManHinhMenuChinh.CARD_SERVICE_TYPES},
            {"Cập nhật kho vật tư, thiết bị", ManHinhMenuChinh.CARD_INVENTORY_UPDATE},
            {"Cập nhật nhân sự và tài khoản", ManHinhMenuChinh.CARD_PERSONNEL_UPDATE},
            {"Đặt lịch hẹn", ManHinhMenuChinh.CARD_BOOKING},
            {"Quản lý / xác nhận lịch hẹn", ManHinhMenuChinh.CARD_APPOINTMENT_UPDATE},
            {"Khám bệnh và chỉ định", ManHinhMenuChinh.CARD_EXAMINATION},
            {"Lập kế hoạch điều trị", ManHinhMenuChinh.CARD_TREATMENT_PLAN},
            {"Bán hàng và hóa đơn", ManHinhMenuChinh.CARD_SALES_INVOICE},
            {"Kê đơn thuốc điện tử", ManHinhMenuChinh.CARD_PRESCRIPTION},
            {"Phân ca lịch làm việc", ManHinhMenuChinh.CARD_WORK_SHIFT},
            {"Xử lý khuyến mãi", ManHinhMenuChinh.CARD_PROMO_PROCESS},
            {"Tra cứu khách hàng, điểm tích lũy", ManHinhMenuChinh.CARD_SEARCH_CUSTOMER},
            {"Tra cứu lịch hẹn", ManHinhMenuChinh.CARD_SEARCH_APPOINTMENT},
            {"Tra cứu khuyến mãi", ManHinhMenuChinh.CARD_SEARCH_PROMO},
            {"Tra cứu lịch làm việc", ManHinhMenuChinh.CARD_SEARCH_SHIFT},
            {"Tra cứu tồn kho, thuốc", ManHinhMenuChinh.CARD_SEARCH_INVENTORY},
            {"Tra cứu hóa đơn, phiếu thu", ManHinhMenuChinh.CARD_SEARCH_INVOICE},
            {"Doanh thu, chi phí và công nợ", ManHinhMenuChinh.CARD_REPORT_REVENUE},
            {"Thống kê dịch vụ và hiệu suất nha sĩ", ManHinhMenuChinh.CARD_REPORT_SERVICE},
            {"Thống kê xuất nhập tồn kho", ManHinhMenuChinh.CARD_REPORT_WAREHOUSE}
        };

        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (String[] entry : entries) {
            String permissionCard = ManHinhMenuChinh.VIEW_TOOTH_CONDITIONS.equals(entry[1])
                    || ManHinhMenuChinh.VIEW_DENTAL_CHART.equals(entry[1])
                    ? ManHinhMenuChinh.CARD_DENTAL_CHART
                    : ManHinhMenuChinh.VIEW_MEDICINE_CATALOG.equals(entry[1])
                    ? ManHinhMenuChinh.CARD_MEDICINES : entry[1];
            if (KiemSoatTruyCap.canAccessCard(permissionCard)) {
                tableModel.addRow(new Object[]{entry[0], ManHinhMenuChinh.getShortcutText(entry[1])});
            }
        }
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
