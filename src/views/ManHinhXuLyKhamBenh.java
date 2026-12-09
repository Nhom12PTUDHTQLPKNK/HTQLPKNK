package views;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import models.dao.ChiTietChiDinhDAO;
import models.dao.ChiTietChiDinhVatTuDAO;
import models.dao.ChiTietChiDinhVatTuDAO.VatTuLuaChon;
import models.dao.ChiTietChiDinhVatTuDAO.VatTuSuDung;
import models.dao.ChiTietKhamRangDAO;
import models.dao.DichVuDAO;
import models.dao.HoSoBenhAnDAO;
import models.dao.LichHenDAO;
import models.entity.ChiTietChiDinh;
import models.entity.HoSoBenhAn;
import sql.DBConnection;

public class ManHinhXuLyKhamBenh extends JPanel {

    private final Color BLUE = new Color(11, 95, 204);
    private final Color NAVY = new Color(15, 29, 69);
    private final Color PINK = new Color(174, 35, 86);
    private final Color BG = new Color(243, 248, 253);
    private final Color BORDER = new Color(224, 233, 243);
    private final Color TEXT = new Color(35, 55, 90);
    private final Color MUTED = new Color(74, 88, 105);

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JButton btnReception, btnExamination, btnPhieuKhamList, btnTreatmentPlan;

    private JTable tblReception, tblIndication, tblExamined;
    private DefaultTableModel receptionModel, indicationModel, examinedModel;

    private LichHenDAO lichHenDAO;

    private JLabel lblPatientCode, lblPatientName, lblAge, lblGender, lblPhone, lblDate, lblTime;
    private JLabel lblToothCode, lblToothName, lblJaw, lblPosition, lblType;
    private JComboBox<String> cboCondition, cboSeverity;
    private JTextArea txtSymptom, txtDiagnosis, txtNote;
    private ManHinhSoDoRangChuan toothSource;
    private ManHinhSoDoRangChuan.DuLieuRang selectedTooth;
    private final java.util.LinkedHashMap<Integer, ManHinhSoDoRangChuan.DuLieuRang> selectedTeeth = new java.util.LinkedHashMap<>();
    private boolean clinicalToothSelectionTouched;

    private JLabel lblToothHeaderCode;
    private JLabel lblToothHeaderName;
    private JLabel lblToothHeaderType;

    private JComboBox<String> cboFormLoaiDieuTri;
    private JComboBox<ServiceComboItem> cboFormTenDichVu;

    private JLabel lblTotalPatients;

    private JPanel cardContainer;
    private JTextField txtSearchPhieuKham;
    private JLabel lblTotalPhieuKhamCards;

    private JLabel lblPlanMaBN, lblPlanTenBN, lblPlanSdt;
    private JLabel lblPlanTongChiPhi, lblPlanTongDot, lblPlanTongDichVu;
    private DefaultTableModel planToothModel, planServiceModel;
    private JTextField txtPlanName;
    private JComboBox<String> cboPlanStatus;
    private JButton btnAddPlanService, btnAddPlanRouteStep, btnConfirmTreatmentPlan;
    private boolean treatmentPlanReadOnly;
    private JLabel lblPlanBottomCost;

    private JPanel stepsContainer;
    private List<DuLieuBuocDieuTri> routeStepsList = new ArrayList<>();
    private String currentSelectedMaLichHen = "";

    public ManHinhXuLyKhamBenh() {
        lichHenDAO = new LichHenDAO();
        setLayout(new BorderLayout());
        setBackground(BG);
        add(createMenu(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(BG);

        cardPanel.add(createReceptionPage(), "RECEPTION");
        cardPanel.add(createExaminationPage(), "EXAMINATION");
        cardPanel.add(createPhieuKhamCardPage(), "PHIEU_KHAM_CARD");
        cardPanel.add(createTreatmentPlanPage(), "TREATMENT_PLAN");

        add(cardPanel, BorderLayout.CENTER);
        showReception();
        loadReceptionData();
    }

    private ImageIcon loadMenuIcon(String path) {
        java.net.URL url = getClass().getResource(path);
        if (url == null) {
            System.err.println("Không tìm thấy icon: " + path);
            return null;
        }
        ImageIcon icon = new ImageIcon(url);
        Image img = icon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private JPanel createMenu() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(10, 16, 6, 16));

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(2, 6, 2, 6)
        ));

        btnReception = createButton("Danh sách tiếp nhận", PINK);
        btnReception.setIcon(loadMenuIcon("/img/smile.png"));

        btnExamination = createButton("Khám và chỉ định", BG);
        btnExamination.setForeground(NAVY);
        btnExamination.setIcon(loadMenuIcon("/img/smile.png"));

        btnPhieuKhamList = createButton("Danh sách phiếu khám", BG);
        btnPhieuKhamList.setForeground(NAVY);
        btnPhieuKhamList.setIcon(loadMenuIcon("/img/smile.png"));

        btnTreatmentPlan = createButton("Lập kế hoạch điều trị", BG);
        btnTreatmentPlan.setForeground(NAVY);
        btnTreatmentPlan.setIcon(loadMenuIcon("/img/smile.png"));

        JButton[] buttons = {btnReception, btnExamination, btnPhieuKhamList, btnTreatmentPlan};
        for (JButton btn : buttons) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setIconTextGap(6);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setHorizontalTextPosition(SwingConstants.RIGHT);
            btn.setVerticalAlignment(SwingConstants.CENTER);
            btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, 34));
        }

        btnReception.addActionListener(e -> {
            if (isExaminingInProgress()) return;
            showReception();
        });
        btnExamination.addActionListener(e -> showExamination());
        btnPhieuKhamList.addActionListener(e -> {
            if (isExaminingInProgress()) return;
            showPhieuKhamList();
        });
        btnTreatmentPlan.addActionListener(e -> {
            if (isExaminingInProgress()) {
                String currentMaLH = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
                if (currentMaLH.equals("--") || currentMaLH.isEmpty()) {
                    return;
                }
            }
            showTreatmentPlan();
        });

        menu.add(btnReception);
        menu.add(btnExamination);
        menu.add(btnPhieuKhamList);
        menu.add(btnTreatmentPlan);
        wrapper.add(menu, BorderLayout.CENTER);
        return wrapper;
    }

    private boolean isExaminingInProgress() {
        String currentMaLH = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
        String currentName = lblPatientName != null ? lblPatientName.getText().trim() : "";

        if (!currentMaLH.equals("--") && !currentMaLH.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn đang khám dở cho bệnh nhân: " + currentName + " (Mã lịch hẹn: " + currentMaLH + ").\nVui lòng hoàn tất hoặc lưu phiếu khám trước khi rời đi!",
                    "Cảnh báo đang khám bệnh",
                    JOptionPane.WARNING_MESSAGE
            );
            return true;
        }
        return false;
    }

    private void showTreatmentPlan() {
        if (btnAddPlanService != null) btnAddPlanService.setVisible(true);
        if (btnAddPlanRouteStep != null) btnAddPlanRouteStep.setVisible(true);
        if (btnConfirmTreatmentPlan != null) btnConfirmTreatmentPlan.setVisible(true);
        rebuildRouteStepsUI();
        cardLayout.show(cardPanel, "TREATMENT_PLAN");
        setActiveMenuButton(btnTreatmentPlan);
    }

    private void showTreatmentPlanForPatient(String maLichHen, boolean readOnly) {
        currentSelectedMaLichHen = maLichHen;
        treatmentPlanReadOnly = readOnly;
        if (btnAddPlanService != null) btnAddPlanService.setVisible(!readOnly);
        if (btnAddPlanRouteStep != null) btnAddPlanRouteStep.setVisible(!readOnly);
        if (btnConfirmTreatmentPlan != null) btnConfirmTreatmentPlan.setVisible(!readOnly);
        rebuildRouteStepsUI();
        cardLayout.show(cardPanel, "TREATMENT_PLAN");
        setActiveMenuButton(btnTreatmentPlan);
        if (maLichHen != null && !maLichHen.isEmpty()) {
            loadTreatmentPlanData(maLichHen);
        }
    }

    private void showReception() {
        cardLayout.show(cardPanel, "RECEPTION");
        setActiveMenuButton(btnReception);
        loadReceptionData();
    }

    private void showExamination() {
        cardLayout.show(cardPanel, "EXAMINATION");
        setActiveMenuButton(btnExamination);
    }

    private void showPhieuKhamList() {
        cardLayout.show(cardPanel, "PHIEU_KHAM_CARD");
        setActiveMenuButton(btnPhieuKhamList);
        loadPhieuKhamCards("");
    }

    private void setActiveMenuButton(JButton activeBtn) {
        btnReception.setBackground(BG);
        btnReception.setForeground(NAVY);
        btnExamination.setBackground(BG);
        btnExamination.setForeground(NAVY);
        btnPhieuKhamList.setBackground(BG);
        btnPhieuKhamList.setForeground(NAVY);
        btnTreatmentPlan.setBackground(BG);
        btnTreatmentPlan.setForeground(NAVY);

        activeBtn.setBackground(activeBtn == btnExamination ? BLUE : PINK);
        activeBtn.setForeground(Color.WHITE);
    }

    // TAG 1
    private JPanel createReceptionPage() {
        JPanel main = new JPanel(new BorderLayout(8, 10));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(10, 16, 14, 16));

        JPanel headerCard = new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(255, 248, 252),
                        getWidth(), getHeight(), new Color(255, 228, 241)
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(247, 190, 218));
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };

        headerCard.setOpaque(false);
        headerCard.setBorder(new EmptyBorder(8, 14, 8, 14));
        headerCard.setPreferredSize(new Dimension(0, 69));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JLabel lblIllustration = new JLabel();
        lblIllustration.setHorizontalAlignment(SwingConstants.CENTER);
        java.net.URL imageURL = getClass().getResource("/img/list.png");
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(56, 48, Image.SCALE_SMOOTH);
            lblIllustration.setIcon(new ImageIcon(scaled));
        }
        lblIllustration.setPreferredSize(new Dimension(64, 56));

        JPanel separator = new JPanel();
        separator.setBackground(new Color(235, 135, 184));
        separator.setPreferredSize(new Dimension(2, 52));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = createTitle("Danh sách bệnh nhân chờ khám");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("Quản lý tiếp nhận bệnh nhân đã xác nhận lịch hẹn và chuyển sang khám bệnh");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);
        titlePanel.add(Box.createVerticalGlue());

        leftPanel.add(lblIllustration);
        leftPanel.add(separator);
        leftPanel.add(titlePanel);
        headerCard.add(leftPanel, BorderLayout.WEST);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        filter.setOpaque(false);

        JLabel lblDate = new JLabel("Ngày khám:");
        JLabel lblKeyword = new JLabel("Từ khóa:");
        Font filterFont = new Font("Segoe UI", Font.BOLD, 12);
        lblDate.setFont(filterFont);
        lblKeyword.setFont(filterFont);
        lblDate.setForeground(NAVY);
        lblKeyword.setForeground(NAVY);

        JTextField txtDate = new JTextField(10);
        JTextField txtSearch = new JTextField(16);
        styleTextField(txtDate);
        styleTextField(txtSearch);
        txtDate.setPreferredSize(new Dimension(115, 32));
        txtSearch.setPreferredSize(new Dimension(170, 32));
        txtSearch.setToolTipText("Tìm mã BN, tên hoặc SĐT");

        JButton btnSearch = createButton("Tìm kiếm", BLUE);
        btnSearch.setPreferredSize(new Dimension(88, 32));

        JButton btnReload = createButton("Tải lại", MUTED);
        btnReload.setPreferredSize(new Dimension(80, 32));

        btnSearch.addActionListener(e -> performReceptionSearch(txtSearch.getText().trim(), txtDate.getText().trim()));
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            txtDate.setText("");
            loadReceptionData();
        });

        filter.add(lblDate);
        filter.add(txtDate);
        filter.add(lblKeyword);
        filter.add(txtSearch);
        filter.add(btnSearch);
        filter.add(btnReload);

        headerCard.add(filter, BorderLayout.EAST);
        main.add(headerCard, BorderLayout.NORTH);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 237, 247)),
                new EmptyBorder(12, 14, 10, 14)
        ));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JPanel headingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headingPanel.setOpaque(false);

        JLabel iconPatient = new JLabel("♧");
        iconPatient.setFont(new Font("Segoe UI", Font.BOLD, 18));
        iconPatient.setForeground(PINK);
        iconPatient.setPreferredSize(new Dimension(30, 28));
        iconPatient.setHorizontalAlignment(SwingConstants.CENTER);
        iconPatient.setOpaque(true);
        iconPatient.setBackground(new Color(255, 237, 245));

        JLabel lblHeading = new JLabel("Danh sách bệnh nhân");
        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeading.setForeground(NAVY);

        lblTotalPatients = new JLabel("Tổng: 0 bệnh nhân");
        lblTotalPatients.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotalPatients.setForeground(PINK);
        lblTotalPatients.setOpaque(true);
        lblTotalPatients.setBackground(new Color(255, 235, 244));
        lblTotalPatients.setBorder(new EmptyBorder(4, 10, 4, 10));

        headingPanel.add(iconPatient);
        headingPanel.add(lblHeading);
        headingPanel.add(Box.createHorizontalStrut(6));
        headingPanel.add(lblTotalPatients);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        status.setOpaque(false);

        JButton btnChoKham = createButton("Chờ khám", PINK);
        JButton btnDangKham = createButton("Đang khám", BLUE);
        JButton btnDaKham = createButton("Đã khám", MUTED);

        status.add(btnChoKham);
        status.add(btnDangKham);
        status.add(btnDaKham);

        btnChoKham.addActionListener(e -> loadReceptionDataByStatus("Đã xác nhận"));
        btnDangKham.addActionListener(e -> loadReceptionDataByStatus("Đang khám"));
        btnDaKham.addActionListener(e -> loadReceptionDataByStatus("Hoàn thành"));

        cardHeader.add(headingPanel, BorderLayout.WEST);
        cardHeader.add(status, BorderLayout.EAST);
        tableCard.add(cardHeader, BorderLayout.NORTH);

        String[] columns = {
                "STT", "Mã LH", "Họ và tên", "Tuổi", "Giới tính",
                "SĐT", "Ngày hẹn", "Giờ khám", "Dịch vụ dự kiến",
                "Bác sĩ phụ trách", "Trạng thái", "Thao tác"
        };

        receptionModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 11;
            }
        };

        tblReception = new JTable(receptionModel);
        styleTable(tblReception);
        tblReception.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblReception.setForeground(NAVY);
        tblReception.setRowHeight(36);
        tblReception.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblReception.setSelectionBackground(new Color(255, 232, 243));
        tblReception.setSelectionForeground(NAVY);
        tblReception.setShowVerticalLines(false);
        tblReception.setShowHorizontalLines(true);
        tblReception.setGridColor(new Color(232, 237, 245));
        tblReception.setIntercellSpacing(new Dimension(0, 1));
        tblReception.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader tableHeader = tblReception.getTableHeader();
        tableHeader.setPreferredSize(new Dimension(0, 36));
        tableHeader.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(35, 65, 115));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(new EmptyBorder(0, 8, 0, 5));
                return label;
            }
        };

        for (int i = 0; i < tblReception.getColumnCount(); i++) {
            tblReception.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        int[] widths = {50, 82, 175, 58, 82, 112, 108, 84, 170, 165, 115, 120};
        for (int i = 0; i < widths.length; i++) {
            tblReception.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer rowRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                label.setForeground(NAVY);
                label.setBorder(new EmptyBorder(0, 8, 0, 5));
                if (!isSelected) {
                    label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(242, 247, 255));
                }
                return label;
            }
        };

        for (int i = 0; i < tblReception.getColumnCount(); i++) {
            if (i != 10 && i != 11) {
                tblReception.getColumnModel().getColumn(i).setCellRenderer(rowRenderer);
            }
        }

        DefaultTableCellRenderer genderRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setOpaque(true);
                String gender = value == null ? "" : value.toString();
                if (!isSelected) {
                    if (gender.equalsIgnoreCase("Nữ")) {
                        label.setBackground(new Color(255, 232, 243));
                        label.setForeground(new Color(190, 40, 105));
                    } else {
                        label.setBackground(new Color(229, 241, 255));
                        label.setForeground(new Color(25, 105, 200));
                    }
                }
                label.setBorder(new EmptyBorder(4, 5, 4, 5));
                return label;
            }
        };
        tblReception.getColumnModel().getColumn(4).setCellRenderer(genderRenderer);

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                label.setOpaque(true);
                String state = value == null ? "" : value.toString();
                if (!isSelected) {
                    if (state.equalsIgnoreCase("Đã xác nhận")) {
                        label.setBackground(new Color(224, 248, 232));
                        label.setForeground(new Color(25, 145, 75));
                    } else if (state.equalsIgnoreCase("Đang khám")) {
                        label.setBackground(new Color(225, 240, 255));
                        label.setForeground(new Color(25, 105, 200));
                    } else if (state.equalsIgnoreCase("Hoàn thành")) {
                        label.setBackground(new Color(235, 245, 230));
                        label.setForeground(new Color(75, 135, 55));
                    } else {
                        label.setBackground(new Color(245, 245, 245));
                        label.setForeground(MUTED);
                    }
                }
                label.setBorder(new EmptyBorder(4, 4, 4, 4));
                return label;
            }
        };
        tblReception.getColumnModel().getColumn(10).setCellRenderer(statusRenderer);

        tblReception.getColumnModel().getColumn(11).setCellRenderer(new BoVeThaoTac("Khám bệnh"));
        tblReception.getColumnModel().getColumn(11).setCellEditor(new BoSuaThaoTac(tblReception, row -> {
            processTransferToExamination(row);
        }, "Khám bệnh"));

        JScrollPane scroll = new JScrollPane(tblReception);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 234, 245)));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));

        JButton btnStart = createButton("Chuyển sang Khám bệnh  →", PINK);
        btnStart.setPreferredSize(new Dimension(185, 34));
        btnStart.addActionListener(e -> {
            int row = tblReception.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Vui lòng chọn bệnh nhân trong danh sách!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            int modelRow = tblReception.convertRowIndexToModel(row);
            processTransferToExamination(modelRow);
        });

        footer.add(new JLabel("Chọn bệnh nhân rồi bấm \"Khám bệnh\" để bắt đầu."), BorderLayout.WEST);
        footer.add(btnStart, BorderLayout.EAST);
        tableCard.add(footer, BorderLayout.SOUTH);

        main.add(tableCard, BorderLayout.CENTER);
        return main;
    }

    // TAG 3 - DANH SÁCH PHIẾU KHÁM
    private JPanel createPhieuKhamCardPage() {
        JPanel main = new JPanel(new BorderLayout(8, 10));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(10, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(new Color(255, 250, 225));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 210, 65), 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        header.setPreferredSize(new Dimension(0, 84));

        JLabel lblIcon = new JLabel();
        lblIcon.setPreferredSize(new Dimension(64, 56));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            java.net.URL iconURL = getClass().getResource("/img/list1.png");
            if (iconURL != null) {
                ImageIcon icon = new ImageIcon(iconURL);
                Image scaled = icon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
                lblIcon.setIcon(new ImageIcon(scaled));
            } else {
                lblIcon.setText("🦷");
                lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            }
        } catch (Exception ex) {
            lblIcon.setText("🦷");
            lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        }

        JPanel iconPanel = new JPanel(new BorderLayout());
        iconPanel.setOpaque(false);
        iconPanel.add(lblIcon, BorderLayout.CENTER);
        iconPanel.setBorder(new MatteBorder(0, 0, 0, 2, new Color(255, 210, 65)));
        header.add(iconPanel, BorderLayout.WEST);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Quản lý danh sách phiếu khám");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(new Color(15, 39, 85));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Hiển thị thông tin phiếu khám, răng miệng và dịch vụ chỉ định");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(65, 78, 100));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(Box.createVerticalGlue());
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);
        titlePanel.add(Box.createVerticalGlue());
        header.add(titlePanel, BorderLayout.CENTER);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        filter.setOpaque(false);

        JLabel lblKeyword = new JLabel("Từ khóa:");
        lblKeyword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblKeyword.setForeground(new Color(15, 39, 85));

        txtSearchPhieuKham = new JTextField(16);
        styleTextField(txtSearchPhieuKham);
        txtSearchPhieuKham.setPreferredSize(new Dimension(180, 32));
        txtSearchPhieuKham.setToolTipText("Tìm kiếm theo mã lịch hẹn, tên hoặc SĐT");

        JButton btnSearch = createButton("Tìm kiếm", BLUE);
        btnSearch.setPreferredSize(new Dimension(90, 32));

        JButton btnReload = createButton("Tải lại", MUTED);
        btnReload.setPreferredSize(new Dimension(80, 32));

        btnReload.addActionListener(e -> {
            txtSearchPhieuKham.setText("");
            loadPhieuKhamCards("");
        });
        btnSearch.addActionListener(e -> loadPhieuKhamCards(txtSearchPhieuKham.getText().trim()));
        txtSearchPhieuKham.addActionListener(e -> loadPhieuKhamCards(txtSearchPhieuKham.getText().trim()));

        filter.add(lblKeyword);
        filter.add(txtSearchPhieuKham);
        filter.add(btnSearch);
        filter.add(btnReload);
        header.add(filter, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        cardContainer = new JPanel();
        cardContainer.setLayout(new BoxLayout(cardContainer, BoxLayout.Y_AXIS));
        cardContainer.setBackground(BG);

        JScrollPane scrollPane = new JScrollPane(cardContainer);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(4, 0, 0, 0));

        lblTotalPhieuKhamCards = new JLabel("Tổng số phiếu khám hiển thị: 0");
        lblTotalPhieuKhamCards.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTotalPhieuKhamCards.setForeground(MUTED);

        footer.add(lblTotalPhieuKhamCards, BorderLayout.WEST);
        main.add(footer, BorderLayout.SOUTH);

        return main;
    }

    public void loadPhieuKhamCards(String keyword) {
        if (cardContainer == null) return;
        cardContainer.removeAll();

        String sql =
                "SELECT lh.maLichHen, kh.tenKH, kh.sdt, lh.ngayHen, lh.gioKham, " +
                "       ba.maBenhAn, r.maRang, r.tinhTrang, r.mucDo, r.trieuChung, r.chanDoan, r.ghiChu AS ghiChuRang, " +
                "       dv.tenDichVu, ctd.soLuong, ctd.donVi, ctd.ghiChu AS ghiChuDV, ba.trangThai AS trangThaiBA " +
                "FROM LichHen lh " +
                "JOIN KhachHang kh ON lh.maKhachHang = kh.maKhachHang " +
                "JOIN HoSoBenhAn ba ON ba.maBenhAn = lh.maLichHen " +
                "OUTER APPLY (SELECT TOP 1 r0.maRang, r0.tinhTrang, r0.mucDo, r0.trieuChung, r0.chanDoan, r0.ghiChu FROM ChiTietKhamRang r0 WHERE r0.maBenhAn = ba.maBenhAn ORDER BY r0.maChiTietKham DESC) r " +
                "OUTER APPLY (SELECT TOP 1 c0.maDichVu, c0.soLuong, c0.donVi, c0.ghiChu FROM ChiTietChiDinh c0 WHERE c0.maBenhAn = ba.maBenhAn ORDER BY c0.maChiDinh DESC) ctd " +
                "LEFT JOIN DichVu dv ON ctd.maDichVu = dv.maDichVu ";

        if (keyword != null && !keyword.isEmpty()) {
            sql += " WHERE lh.maLichHen LIKE ? OR kh.tenKH LIKE ? OR kh.sdt LIKE ?";
        }
        sql += " ORDER BY lh.ngayHen DESC";

        int count = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
                ps.setString(3, "%" + keyword + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    count++;
                    JPanel card = createPatientCard(
                            rs.getString("maLichHen"), rs.getString("tenKH"), rs.getString("sdt"),
                            rs.getString("ngayHen"), rs.getString("gioKham"),
                            rs.getString("maRang"), rs.getString("tinhTrang"), rs.getString("mucDo"),
                            rs.getString("trieuChung"), rs.getString("chanDoan"), rs.getString("ghiChuRang"),
                            rs.getString("tenDichVu"), rs.getString("soLuong"), rs.getString("donVi"),
                            rs.getString("ghiChuDV"), rs.getString("trangThaiBA")
                    );
                    cardContainer.add(card);
                    cardContainer.add(Box.createVerticalStrut(8));
                }
            }
            if (lblTotalPhieuKhamCards != null) {
                lblTotalPhieuKhamCards.setText("Tổng số phiếu khám hiển thị: " + count);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        cardContainer.revalidate();
        cardContainer.repaint();
    }

    private JPanel createPatientCard(
            String maLichHen, String hoTen, String sdt, String ngayKhám, String hKham,
            String maRang, String tinhTrang, String mucDo, String trieuChung, String chuanDoan, String ghiChuRang,
            String tenDichVu, String soLuong, String donVi, String ghiChuDV, String trangThaiBA) {

        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        boolean isPlanned = trangThaiBA != null && (trangThaiBA.contains("Đã lập kế hoạch") || trangThaiBA.contains("Đã xác nhận kế hoạch"));
        String statusText = isPlanned ? "  [Đã lập kế hoạch]" : "";

        JLabel lblNameCode = new JLabel("<html><b>[" + (maLichHen != null ? maLichHen : "--") + "]</b> " + (hoTen != null ? hoTen : "Chưa cập nhật") + " (SĐT: " + (sdt != null ? sdt : "--") + ") <font color='" + (isPlanned ? "green" : "gray") + "'><b>" + statusText + "</b></font></html>");
        lblNameCode.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNameCode.setForeground(NAVY);

        JPanel rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeaderPanel.setOpaque(false);

        JLabel lblTimeInfo = new JLabel("📅 " + (ngayKhám != null ? ngayKhám : "--") + "   ⏰ " + (hKham != null ? hKham : "--"));
        lblTimeInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTimeInfo.setForeground(MUTED);

        if (isPlanned) {
            JButton btnViewPlan = createButton("Xem kế hoạch", new Color(0, 120, 215));
            btnViewPlan.setPreferredSize(new Dimension(118, 28));
            btnViewPlan.addActionListener(e -> showTreatmentPlanForPatient(maLichHen, true));
            rightHeaderPanel.add(btnViewPlan);
        } else {
            JButton btnPlanFromCard = createButton("Lập kế hoạch", BLUE);
            btnPlanFromCard.setPreferredSize(new Dimension(115, 28));
            btnPlanFromCard.addActionListener(e -> {
                if (maLichHen != null && !maLichHen.isEmpty()) {
                    showTreatmentPlanForPatient(maLichHen, false);
                }
            });
            rightHeaderPanel.add(btnPlanFromCard);
        }

        rightHeaderPanel.add(lblTimeInfo);
        cardHeader.add(lblNameCode, BorderLayout.WEST);
        cardHeader.add(rightHeaderPanel, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel cardBody = new JPanel(new GridLayout(1, 2, 12, 0));
        cardBody.setOpaque(false);
        Font detailFont = new Font("Segoe UI", Font.PLAIN, 12);

        JPanel toothInfoPanel = new JPanel();
        toothInfoPanel.setLayout(new BoxLayout(toothInfoPanel, BoxLayout.Y_AXIS));
        toothInfoPanel.setOpaque(false);
        toothInfoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(210, 225, 245)), "Khám răng miệng",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), BLUE
        ));

        JLabel l1 = new JLabel("• Mã răng: " + (maRang != null ? maRang : "Chưa chọn"));
        JLabel l2 = new JLabel("• Tình trạng: " + (tinhTrang != null ? tinhTrang : "--") + " (" + (mucDo != null ? mucDo : "--") + ")");
        JLabel l3 = new JLabel("• Triệu chứng: " + (trieuChung != null && !trieuChung.isEmpty() ? trieuChung : "Không có"));
        JLabel l4 = new JLabel("• Chẩn đoán: " + (chuanDoan != null && !chuanDoan.isEmpty() ? chuanDoan : "--"));
        for (JLabel lbl : new JLabel[]{l1, l2, l3, l4}) {
            lbl.setFont(detailFont);
            lbl.setForeground(NAVY);
            toothInfoPanel.add(lbl);
        }

        JPanel serviceInfoPanel = new JPanel();
        serviceInfoPanel.setLayout(new BoxLayout(serviceInfoPanel, BoxLayout.Y_AXIS));
        serviceInfoPanel.setOpaque(false);
        serviceInfoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(245, 210, 225)), "Chỉ định điều trị",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), PINK
        ));

        JLabel s1 = new JLabel("• Dịch vụ: " + (tenDichVu != null ? tenDichVu : "Chưa có chỉ định"));
        JLabel s2 = new JLabel("• Số lượng: " + (soLuong != null ? soLuong : "0") + " " + (donVi != null ? donVi : ""));
        JLabel s3 = new JLabel("• Ghi chú: " + (ghiChuRang != null ? ghiChuRang : "") + " | " + (ghiChuDV != null ? ghiChuDV : ""));
        for (JLabel lbl : new JLabel[]{s1, s2, s3}) {
            lbl.setFont(detailFont);
            lbl.setForeground(NAVY);
            serviceInfoPanel.add(lbl);
        }

        cardBody.add(toothInfoPanel);
        cardBody.add(serviceInfoPanel);
        card.add(cardBody, BorderLayout.CENTER);

        return card;
    }

    private void processTransferToExamination(int modelRow) {
        if (receptionModel == null || modelRow < 0 || modelRow >= receptionModel.getRowCount()) return;

        String currentMaLH = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
        String currentName = lblPatientName != null ? lblPatientName.getText().trim() : "";
        if (!currentMaLH.equals("--") && !currentMaLH.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn đang khám dở cho bệnh nhân: " + currentName + " (Mã lịch hẹn: " + currentMaLH + ").\nVui lòng hoàn tất hoặc lưu phiếu khám hiện tại trước khi chuyển sang bệnh nhân mới!",
                    "Đang có bệnh nhân khám dở",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Object val = receptionModel.getValueAt(modelRow, 1);
        if (val == null) return;

        String maLichHen = String.valueOf(val);
        boolean updated = lichHenDAO.updateStatus(maLichHen, "Đang khám");
        if (updated) {
            loadPatient(modelRow);
            showExamination();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật trạng thái lịch hẹn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadReceptionData() {
        loadReceptionDataByStatus("Đã xác nhận");
    }

    private void loadReceptionDataByStatus(String statusFilter) {
        if (receptionModel == null || lichHenDAO == null) return;
        receptionModel.setRowCount(0);
        try {
            List<Object[]> allAppointments = lichHenDAO.getAllAppointmentsWithPatientInfo();
            if (allAppointments == null) return;

            int stt = 1;
            for (Object[] row : allAppointments) {
                if (row == null || row.length <= 9) continue;
                String status = String.valueOf(row[9]);
                if (status.equalsIgnoreCase(statusFilter)) {
                    receptionModel.addRow(new Object[]{
                            stt++, String.valueOf(row[0]), String.valueOf(row[1]), String.valueOf(row[3]),
                            String.valueOf(row[4]), String.valueOf(row[2]), String.valueOf(row[7]),
                            String.valueOf(row[8]), String.valueOf(row[5]),
                            (row[6] == null || String.valueOf(row[6]).isEmpty()) ? "Chưa phân công" : String.valueOf(row[6]),
                            status, "Khám bệnh"
                    });
                }
            }
            updateReceptionTotalCount();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void performReceptionSearch(String keyword, String dateFilter) {
        if (receptionModel == null || lichHenDAO == null) return;
        receptionModel.setRowCount(0);
        try {
            List<Object[]> allAppointments = lichHenDAO.getAllAppointmentsWithPatientInfo();
            if (allAppointments == null) return;

            int stt = 1;
            String query = keyword != null ? keyword.toLowerCase() : "";
            String dateQ = dateFilter != null ? dateFilter.trim() : "";

            for (Object[] row : allAppointments) {
                if (row == null || row.length <= 9) continue;
                String maLichHen = String.valueOf(row[0]);
                String tenKH = String.valueOf(row[1]);
                String sdt = String.valueOf(row[2]);
                String ngayHen = String.valueOf(row[7]);
                String status = String.valueOf(row[9]);

                boolean matchKeyword = query.isEmpty() ||
                        maLichHen.toLowerCase().contains(query) ||
                        tenKH.toLowerCase().contains(query) ||
                        sdt.contains(query);

                boolean matchDate = dateQ.isEmpty() || ngayHen.contains(dateQ);
                if (matchKeyword && matchDate && (status.equalsIgnoreCase("Đã xác nhận") || status.equalsIgnoreCase("Đang khám"))) {
                    receptionModel.addRow(new Object[]{
                            stt++, maLichHen, tenKH, String.valueOf(row[3]), String.valueOf(row[4]), sdt,
                            ngayHen, String.valueOf(row[8]), String.valueOf(row[5]), String.valueOf(row[6]), status, "Khám bệnh"
                    });
                }
            }
            updateReceptionTotalCount();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateReceptionTotalCount() {
        if (lblTotalPatients != null && receptionModel != null) {
            lblTotalPatients.setText("Tổng: " + receptionModel.getRowCount() + " bệnh nhân");
        }
    }

    // TAG 2 - SƠ ĐỒ RĂNG
    private JPanel createExaminationPage() {
        JPanel main = new JPanel(new BorderLayout(8, 10));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(10, 14, 12, 14));

        main.add(createPatientHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 0, 8);

        g.gridx = 0;
        g.weightx = 0.30;
        toothSource = new ManHinhSoDoRangChuan();
        content.add(toothSource.createClinicalChartCard(this::onToothSelected, this::onAllTeethSelected), g);

        g.gridx = 1;
        g.weightx = 0.30;
        content.add(createToothForm(), g);

        g.gridx = 2;
        g.weightx = 0.40;
        g.insets = new Insets(0, 0, 0, 0);
        content.add(createRightPanel(), g);

        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel createPatientHeader() {
        JPanel panel = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(232, 243, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(125, 190, 255));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(8, 14, 8, 14));
        panel.setPreferredSize(new Dimension(0, 74));

        lblPatientCode = createValue("--");
        lblPatientName = createValue("--");
        lblAge = createValue("--");
        lblGender = createValue("--");
        lblPhone = createValue("--");
        lblDate = createValue("--");
        lblTime = createValue("--");

        JPanel iconPanel = new JPanel(new GridBagLayout());
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(64, 52));

        try {
            java.net.URL imageURL = getClass().getResource("/img/kham.png");
            if (imageURL != null) {
                ImageIcon originalIcon = new ImageIcon(imageURL);
                Image scaledImage = originalIcon.getImage().getScaledInstance(46, 46, Image.SCALE_SMOOTH);
                iconPanel.add(new JLabel(new ImageIcon(scaledImage)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JPanel separator = new JPanel();
        separator.setBackground(new Color(115, 185, 245));
        separator.setPreferredSize(new Dimension(2, 50));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(iconPanel, BorderLayout.CENTER);
        leftPanel.add(separator, BorderLayout.EAST);
        panel.add(leftPanel, BorderLayout.WEST);

        JPanel infoPanel = new JPanel(new GridLayout(1, 7, 12, 0));
        infoPanel.setOpaque(false);
        infoPanel.add(infoItem("Mã lịch hẹn", lblPatientCode));
        infoPanel.add(infoItem("Họ tên", lblPatientName));
        infoPanel.add(infoItem("Tuổi", lblAge));
        infoPanel.add(infoItem("Giới tính", lblGender));
        infoPanel.add(infoItem("Số điện thoại", lblPhone));
        infoPanel.add(infoItem("Ngày khám", lblDate));
        infoPanel.add(infoItem("Giờ khám", lblTime));
        panel.add(infoPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);

        JButton btnReloadExam = createButton("Tải lại", new Color(75, 98, 125));
        btnReloadExam.setPreferredSize(new Dimension(92, 32));
        btnReloadExam.addActionListener(e -> {
            String maLichHen = lblPatientCode.getText().trim();
            if (!maLichHen.equals("--") && !maLichHen.isEmpty()) {
                loadExistingExaminationData(maLichHen);
                JOptionPane.showMessageDialog(this, "Đã làm mới dữ liệu khám của bệnh nhân!");
            } else {
                JOptionPane.showMessageDialog(this, "Chưa chọn bệnh nhân nào để tải lại!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }
        });

        rightPanel.add(btnReloadExam);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel infoItem(String title, JLabel value) {
        JPanel item = new JPanel(new GridLayout(2, 1, 0, 2));
        item.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(NAVY);

        value.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        value.setForeground(NAVY);

        item.add(lblTitle);
        item.add(value);
        return item;
    }

    private JLabel createValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(NAVY);
        return label;
    }

    private JPanel createToothForm() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(6, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = createTitle("Thông tin răng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        panel.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel topInfoPanel = new JPanel(new BorderLayout(10, 0));
        topInfoPanel.setOpaque(false);
        topInfoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topInfoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel lblToothImage;
        java.net.URL toothUrl = getClass().getResource("/img/iconrang.png");
        if (toothUrl != null) {
            ImageIcon icon = new ImageIcon(toothUrl);
            Image scaled = icon.getImage().getScaledInstance(54, 54, Image.SCALE_SMOOTH);
            lblToothImage = new JLabel(new ImageIcon(scaled));
        } else {
            lblToothImage = new JLabel("🦷");
            lblToothImage.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        }
        lblToothImage.setOpaque(true);
        lblToothImage.setBackground(new Color(232, 242, 255));
        lblToothImage.setPreferredSize(new Dimension(58, 58));
        lblToothImage.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel namePanel = new JPanel();
        namePanel.setOpaque(false);
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));

        JPanel codeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        codeRow.setOpaque(false);
        codeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCodeTitle = new JLabel("Mã răng:");
        lblCodeTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCodeTitle.setForeground(MUTED);

        lblToothHeaderCode = new JLabel("--");
        lblToothHeaderCode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblToothHeaderCode.setForeground(BLUE);

        codeRow.add(lblCodeTitle);
        codeRow.add(lblToothHeaderCode);

        lblToothHeaderName = new JLabel("Chưa chọn răng");
        lblToothHeaderName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblToothHeaderName.setForeground(NAVY);
        lblToothHeaderName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgePanel.setBackground(new Color(228, 241, 255));
        badgePanel.setBorder(new EmptyBorder(2, 8, 2, 8));
        badgePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblToothHeaderType = new JLabel("--");
        lblToothHeaderType.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblToothHeaderType.setForeground(BLUE);
        badgePanel.add(lblToothHeaderType);

        namePanel.add(codeRow);
        namePanel.add(Box.createVerticalStrut(2));
        namePanel.add(lblToothHeaderName);
        namePanel.add(Box.createVerticalStrut(3));
        namePanel.add(badgePanel);

        topInfoPanel.add(lblToothImage, BorderLayout.WEST);
        topInfoPanel.add(namePanel, BorderLayout.CENTER);

        body.add(topInfoPanel);
        body.add(Box.createVerticalStrut(8));

        JPanel attrGrid = new JPanel(new GridLayout(5, 2, 0, 0));
        attrGrid.setBackground(Color.WHITE);
        attrGrid.setBorder(BorderFactory.createLineBorder(BORDER));
        attrGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        attrGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        lblToothCode = createValue("--");
        lblToothName = createValue("--");
        lblJaw = createValue("--");
        lblPosition = createValue("--");
        lblType = createValue("--");

        String[] attrNames = {"Mã răng", "Tên răng", "Hàm", "Vị trí", "Phân loại"};
        JLabel[] attrValues = {lblToothCode, lblToothName, lblJaw, lblPosition, lblType};

        for (int i = 0; i < attrNames.length; i++) {
            JPanel leftCell = new JPanel(new BorderLayout());
            leftCell.setBackground(Color.WHITE);
            leftCell.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(3, 8, 3, 8)));
            JLabel lblName = new JLabel(attrNames[i]);
            lblName.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblName.setForeground(MUTED);
            leftCell.add(lblName, BorderLayout.CENTER);

            JPanel rightCell = new JPanel(new BorderLayout());
            rightCell.setBackground(Color.WHITE);
            rightCell.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(3, 8, 3, 8)));
            attrValues[i].setFont(new Font("Segoe UI", Font.BOLD, 12));
            attrValues[i].setForeground(NAVY);
            rightCell.add(attrValues[i], BorderLayout.CENTER);

            attrGrid.add(leftCell);
            attrGrid.add(rightCell);
        }

        body.add(attrGrid);
        body.add(Box.createVerticalStrut(8));

        JSeparator separator = new JSeparator();
        separator.setForeground(BORDER);
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(separator);
        body.add(Box.createVerticalStrut(8));

        body.add(createFieldLabel("Tình trạng răng"));
        body.add(Box.createVerticalStrut(4));
        cboCondition = new JComboBox<>();
        loadToothConditionCatalog(cboCondition);
        styleCombo(cboCondition);
        body.add(cboCondition);
        body.add(Box.createVerticalStrut(8));

        body.add(createFieldLabel("Mức độ"));
        body.add(Box.createVerticalStrut(4));
        cboSeverity = new JComboBox<>(new String[]{"Nhẹ", "Trung bình", "Nặng"});
        styleCombo(cboSeverity);
        body.add(cboSeverity);
        body.add(Box.createVerticalStrut(8));

        body.add(createFieldLabel("Triệu chứng"));
        body.add(Box.createVerticalStrut(4));
        txtSymptom = createTextArea(2);
        body.add(createScroll(txtSymptom));
        body.add(Box.createVerticalStrut(8));

        body.add(createFieldLabel("Chẩn đoán"));
        body.add(Box.createVerticalStrut(4));
        txtDiagnosis = createTextArea(2);
        body.add(createScroll(txtDiagnosis));
        body.add(Box.createVerticalStrut(8));

        body.add(createFieldLabel("Ghi chú"));
        body.add(Box.createVerticalStrut(4));
        txtNote = createTextArea(2);
        body.add(createScroll(txtNote));

        JScrollPane bodyScroll = new JScrollPane(body);
        bodyScroll.setBorder(null);
        bodyScroll.setOpaque(false);
        bodyScroll.getViewport().setOpaque(false);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        bodyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JButton btnSaveTooth = createButton("Lưu thông tin răng", BLUE);
        btnSaveTooth.setPreferredSize(new Dimension(0, 34));
        btnSaveTooth.addActionListener(e -> saveExaminedTooth());

        panel.add(bodyScroll, BorderLayout.CENTER);
        panel.add(btnSaveTooth, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(8, 10));

        JPanel indicationPanel = new JPanel(new BorderLayout(0, 6));
        indicationPanel.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(createTitle("Chỉ định điều trị"), BorderLayout.WEST);
        JPanel indicationActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        indicationActions.setOpaque(false);
        JButton btnManageMaterials = createButton("Vật tư chỉ định", BLUE);
        btnManageMaterials.addActionListener(e -> manageSelectedIndicationMaterials());
        JButton btnAdd = createButton("+ Thêm chỉ định", PINK);
        btnAdd.addActionListener(e -> addIndication());
        indicationActions.add(btnManageMaterials);
        indicationActions.add(btnAdd);
        header.add(indicationActions, BorderLayout.EAST);
        indicationPanel.add(header, BorderLayout.NORTH);

        String[] indicationColumns = {"STT", "Dịch vụ / Chỉ định", "Răng áp dụng", "Số lượng", "Đơn vị", "Ghi chú", "Xóa", "Mã chỉ định"};
        indicationModel = new DefaultTableModel(indicationColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column == 6; }
        };

        tblIndication = new JTable(indicationModel);
        styleTable(tblIndication);
        tblIndication.removeColumn(tblIndication.getColumnModel().getColumn(7));

        tblIndication.getColumnModel().getColumn(6).setCellRenderer(new BoVeThaoTac("Xóa"));
        tblIndication.getColumnModel().getColumn(6).setCellEditor(new BoSuaThaoTac(tblIndication, row -> {
            if (row >= 0 && row < indicationModel.getRowCount()) {
                int maChiDinh = ((Number) indicationModel.getValueAt(row, 7)).intValue();
                deleteIndicationAndRefresh(maChiDinh, false);
            }
        }, "Xóa"));
        indicationPanel.add(new JScrollPane(tblIndication), BorderLayout.CENTER);

        JPanel examinedPanel = new JPanel(new BorderLayout(0, 6));
        examinedPanel.setOpaque(false);
        examinedPanel.add(createTitle("Danh sách răng đã khám"), BorderLayout.NORTH);

        String[] examinedColumns = {"Mã răng", "Tên răng", "Tình trạng", "Mức độ", "Triệu chứng", "Chẩn đoán", "Ghi chú", "Xóa"};
        examinedModel = new DefaultTableModel(examinedColumns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column == 7; }
        };

        tblExamined = new JTable(examinedModel);
        styleTable(tblExamined);

        tblExamined.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblExamined.getSelectedRow();
                if (row >= 0) {
                    int modelRow = tblExamined.convertRowIndexToModel(row);
                    String maRang = String.valueOf(examinedModel.getValueAt(modelRow, 0));
                    String tinhTrang = String.valueOf(examinedModel.getValueAt(modelRow, 2));
                    String mucDo = String.valueOf(examinedModel.getValueAt(modelRow, 3));
                    String trieuChung = String.valueOf(examinedModel.getValueAt(modelRow, 4));
                    String chanDoan = String.valueOf(examinedModel.getValueAt(modelRow, 5));
                    String ghiChu = String.valueOf(examinedModel.getValueAt(modelRow, 6));

                    boolean hasTooth = !"null".equalsIgnoreCase(maRang) && !maRang.trim().isEmpty();
                    if (lblToothHeaderCode != null) lblToothHeaderCode.setText(hasTooth ? maRang : "Tổng quát");
                    if (cboCondition != null) cboCondition.setSelectedItem(tinhTrang);
                    if (cboSeverity != null) cboSeverity.setSelectedItem(mucDo);
                    if (txtSymptom != null) txtSymptom.setText(trieuChung);
                    if (txtDiagnosis != null) txtDiagnosis.setText(chanDoan);
                    if (txtNote != null) txtNote.setText(ghiChu);

                    if (hasTooth) loadServiceInfoForTooth(maRang);
                }
            }
        });

        tblExamined.getColumnModel().getColumn(7).setCellRenderer(new BoVeThaoTac("Xóa"));
        tblExamined.getColumnModel().getColumn(7).setCellEditor(new BoSuaThaoTac(tblExamined, row -> {
            if (row >= 0 && row < examinedModel.getRowCount()) {
                examinedModel.removeRow(row);
            }
        }, "Xóa"));
        examinedPanel.add(new JScrollPane(tblExamined), BorderLayout.CENTER);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 10));
        tables.setOpaque(false);
        tables.add(indicationPanel);
        tables.add(examinedPanel);
        panel.add(tables, BorderLayout.CENTER);

        JPanel footer = new JPanel(new GridLayout(1, 2, 8, 0));
        footer.setOpaque(false);
        JButton btnPrint = createButton("In phiếu khám", Color.WHITE);
        btnPrint.setForeground(BLUE);
        btnPrint.setBorder(BorderFactory.createLineBorder(BLUE));
        btnPrint.addActionListener(e -> {
            try {
                tblExamined.print();
                saveMedicalSessionToDatabaseWithoutConfirm();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Không thể in phiếu khám!");
            }
        });

        JButton btnSaveSession = createButton("Lưu phiếu khám", BLUE);
        btnSaveSession.addActionListener(e -> saveMedicalSessionToDatabase());

        footer.add(btnPrint);
        footer.add(btnSaveSession);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void loadServiceInfoForTooth(String maRangStr) {
        String maLichHen = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
        if (maLichHen.equals("--") || maLichHen.isEmpty()) return;

        try (Connection conn = DBConnection.getConnection()) {
            if (cboFormLoaiDieuTri != null && cboFormLoaiDieuTri.getItemCount() <= 1) {
                cboFormLoaiDieuTri.removeAllItems();
                List<String> listLoai = new DichVuDAO().getDanhSachLoaiDieuTri();
                for (String l : listLoai) cboFormLoaiDieuTri.addItem(l);
            }

            String sql = "SELECT dv.loaiDieuTri, dv.tenDichVu FROM ChiTietChiDinh ctd " +
                    "JOIN DichVu dv ON ctd.maDichVu = dv.maDichVu " +
                    "WHERE ctd.maBenhAn = ? AND (ctd.maRang = ? OR ctd.maRang IS NULL)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maLichHen);
                ps.setInt(2, Integer.parseInt(maRangStr));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String loaiDT = rs.getString("loaiDieuTri");
                        String tenDV = rs.getString("tenDichVu");
                        if (cboFormLoaiDieuTri != null) cboFormLoaiDieuTri.setSelectedItem(loaiDT);
                        if (cboFormTenDichVu != null) {
                            for (int i = 0; i < cboFormTenDichVu.getItemCount(); i++) {
                                ServiceComboItem item = cboFormTenDichVu.getItemAt(i);
                                if (item != null && item.tenDV != null && item.tenDV.equals(tenDV)) {
                                    cboFormTenDichVu.setSelectedIndex(i);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ensureHoSoBenhAnExists(String maBenhAn, String maLichHen) {
        try {
            HoSoBenhAnDAO hoSoDAO = new HoSoBenhAnDAO();
            boolean exists = false;
            for (HoSoBenhAn hs : hoSoDAO.getAll()) {
                if (hs.getMaBenhAnValue().equalsIgnoreCase(maBenhAn)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                String maKhachHang = null;
                String maNhanVien = null;
                String sqlLH = "SELECT maKhachHang, maNhanVien FROM LichHen WHERE maLichHen = ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlLH)) {
                    ps.setString(1, maLichHen);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            maKhachHang = rs.getString("maKhachHang");
                            maNhanVien = rs.getString("maNhanVien");
                        }
                    }
                }

                HoSoBenhAn newHs = new HoSoBenhAn();
                newHs.setMaBenhAnValue(maBenhAn);
                String maKhachHangLienKet = maKhachHang != null ? maKhachHang : maLichHen;
                newHs.setMaKhachHang(maKhachHangLienKet == null ? null : new models.entity.KhachHang(maKhachHangLienKet));
                newHs.setMaNhanVien(maNhanVien == null ? null : new models.entity.NhanVien(maNhanVien));
                newHs.setNgayKham(new java.util.Date());
                newHs.setTrangThai("Đang khám");
                hoSoDAO.insert(newHs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadExistingExaminationData(String maLichHen) {
        if (examinedModel != null) examinedModel.setRowCount(0);
        if (indicationModel != null) indicationModel.setRowCount(0);

        try (Connection conn = DBConnection.getConnection()) {
            String sqlRang = "SELECT maRang, tinhTrang, mucDo, trieuChung, chanDoan, ghiChu FROM ChiTietKhamRang WHERE maBenhAn = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlRang)) {
                ps.setString(1, maLichHen);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Object rawCode = rs.getObject("maRang");
                        Integer code = rawCode == null ? null : ((Number) rawCode).intValue();
                        String tenRang = code == null ? "Khám tổng quát" : ChiTietKhamRangDAO.loadTeethFromDatabase(code);

                        examinedModel.addRow(new Object[]{
                                code,
                                tenRang != null ? tenRang : "Răng số " + code,
                                rs.getString("tinhTrang"),
                                rs.getString("mucDo"),
                                rs.getString("trieuChung"),
                                rs.getString("chanDoan"),
                                rs.getString("ghiChu"),
                                "Xóa"
                        });
                    }
                }
            }

            String sqlCD = "SELECT ctd.maChiDinh, ctd.maDichVu, dv.tenDichVu, ctd.maRang, ctd.soLuong, ctd.donVi, ctd.ghiChu " +
                    "FROM ChiTietChiDinh ctd " +
                    "LEFT JOIN DichVu dv ON ctd.maDichVu = dv.maDichVu " +
                    "WHERE ctd.maBenhAn = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCD)) {
                ps.setString(1, maLichHen);
                try (ResultSet rs = ps.executeQuery()) {
                    int stt = 1;
                    while (rs.next()) {
                        String tenDV = rs.getString("tenDichVu");
                        indicationModel.addRow(new Object[]{
                                stt++,
                                tenDV != null ? tenDV : rs.getString("maDichVu"),
                                rs.getObject("maRang") == null ? "Toàn hàm" : "Răng " + rs.getInt("maRang"),
                                rs.getInt("soLuong"),
                                rs.getString("donVi"),
                                rs.getString("ghiChu"),
                                "Xóa",
                                rs.getInt("maChiDinh")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<Integer> loadExaminedToothCodes(String maBenhAn) {
        List<Integer> codes = new ArrayList<>();
        if (maBenhAn == null || maBenhAn.trim().isEmpty() || "--".equals(maBenhAn) || examinedModel == null) return codes;
        for (int row = 0; row < examinedModel.getRowCount(); row++) {
            Object value = examinedModel.getValueAt(row, 0);
            if (value instanceof Number) {
                int code = ((Number) value).intValue();
                if (!codes.contains(code)) codes.add(code);
            }
        }
        return codes;
    }

    private void saveExaminedTooth() {
        String maLichHen = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
        if (maLichHen.equals("--") || maLichHen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn thông tin bệnh nhân!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (clinicalToothSelectionTouched && selectedTeeth.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bạn đã bỏ chọn hết răng. Hãy chọn ít nhất một răng trước khi lưu.", "Chưa chọn răng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        java.util.List<Integer> toothCodes = selectedTeeth.isEmpty()
                ? java.util.Collections.singletonList(selectedTooth == null ? null : selectedTooth.code)
                : new java.util.ArrayList<>(selectedTeeth.keySet());
        String tinhTrang = cboCondition != null && cboCondition.getSelectedItem() != null ? cboCondition.getSelectedItem().toString() : "";
        String mucDo = cboSeverity != null && cboSeverity.getSelectedItem() != null ? cboSeverity.getSelectedItem().toString() : "";
        String trieuChung = txtSymptom != null ? txtSymptom.getText().trim() : "";
        String chanDoan = txtDiagnosis != null ? txtDiagnosis.getText().trim() : "";
        String ghiChu = txtNote != null ? txtNote.getText().trim() : "";

        try (Connection conn = DBConnection.getConnection()) {
            ensureHoSoBenhAnExists(maLichHen, maLichHen);

            for (Integer code : toothCodes) {
            String checkSql = "SELECT COUNT(*) FROM ChiTietKhamRang WHERE maBenhAn = ? AND (maRang = ? OR (maRang IS NULL AND ? IS NULL))";
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setString(1, maLichHen);
                if (code == null) {
                    psCheck.setNull(2, java.sql.Types.INTEGER);
                    psCheck.setNull(3, java.sql.Types.INTEGER);
                } else {
                    psCheck.setInt(2, code);
                    psCheck.setInt(3, code);
                }
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        String updateSql = "UPDATE ChiTietKhamRang SET tinhTrang = ?, mucDo = ?, trieuChung = ?, chanDoan = ?, ghiChu = ? WHERE maBenhAn = ? AND (maRang = ? OR (maRang IS NULL AND ? IS NULL))";
                        try (PreparedStatement psUp = conn.prepareStatement(updateSql)) {
                            psUp.setString(1, tinhTrang);
                            psUp.setString(2, mucDo);
                            psUp.setString(3, trieuChung);
                            psUp.setString(4, chanDoan);
                            psUp.setString(5, ghiChu);
                            psUp.setString(6, maLichHen);
                            if (code == null) {
                                psUp.setNull(7, java.sql.Types.INTEGER);
                                psUp.setNull(8, java.sql.Types.INTEGER);
                            } else {
                                psUp.setInt(7, code);
                                psUp.setInt(8, code);
                            }
                            psUp.executeUpdate();
                        }
                    } else {
                        String insertSql = "INSERT INTO ChiTietKhamRang (maBenhAn, maRang, tinhTrang, mucDo, trieuChung, chanDoan, ghiChu) VALUES (?, ?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
                            psIns.setString(1, maLichHen);
                            if (code == null) psIns.setNull(2, java.sql.Types.INTEGER);
                            else psIns.setInt(2, code);
                            psIns.setString(3, tinhTrang);
                            psIns.setString(4, mucDo);
                            psIns.setString(5, trieuChung);
                            psIns.setString(6, chanDoan);
                            psIns.setString(7, ghiChu);
                            psIns.executeUpdate();
                        }
                    }
                }
            }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        loadExistingExaminationData(maLichHen);
        JOptionPane.showMessageDialog(this, "Đã lưu thông tin răng thành công!");
    }

    private void loadToothConditionCatalog(JComboBox<String> combo) {
        combo.removeAllItems();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT tenTinhTrang FROM DanhMucTinhTrangRang WHERE trangThai = 1 ORDER BY tenTinhTrang");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) combo.addItem(rs.getString(1));
        } catch (SQLException ex) {
            for (String value : new String[]{"Bình thường", "Sâu răng", "Viêm nướu", "Mẻ răng", "Mất răng", "Đã điều trị", "Viêm tủy", "Mòn cổ răng", "Răng khôn mọc lệch"}) {
                combo.addItem(value);
            }
        }
    }

    private void saveMedicalSessionToDatabase() {
        if (lblPatientCode == null) return;
        String maLichHen = lblPatientCode.getText().trim();

        if (maLichHen.equals("--") || maLichHen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn thông tin bệnh nhân!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn hoàn tất và lưu phiếu khám này?",
                "Xác nhận lưu phiếu khám",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        saveMedicalSessionToDatabaseWithoutConfirm();
    }

    private void saveMedicalSessionToDatabaseWithoutConfirm() {
        if (lblPatientCode == null) return;
        String maLichHen = lblPatientCode.getText().trim();
        if (maLichHen.equals("--") || maLichHen.isEmpty()) return;

        try {
            HoSoBenhAnDAO hoSoDAO = new HoSoBenhAnDAO();
            String maBenhAn = maLichHen;

            for (HoSoBenhAn hs : hoSoDAO.getAll()) {
                if (hs.getMaBenhAnValue().equalsIgnoreCase(maBenhAn)) {
                    hs.setTrangThai("Hoàn thành");
                    break;
                }
            }

            if (lichHenDAO != null) {
                lichHenDAO.updateStatus(maLichHen, "Hoàn thành");
            }

            if (lblPatientCode != null) lblPatientCode.setText("--");
            if (lblPatientName != null) lblPatientName.setText("--");
            if (examinedModel != null) examinedModel.setRowCount(0);
            if (indicationModel != null) indicationModel.setRowCount(0);

            JOptionPane.showMessageDialog(this, "Đã hoàn tất lưu phiếu khám thành công!");
            showPhieuKhamList();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu phiếu khám: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onToothSelected(ManHinhSoDoRangChuan.DuLieuRang tooth) {
        if (tooth == null) return;
        clinicalToothSelectionTouched = true;
        if (selectedTeeth.containsKey(tooth.code)) selectedTeeth.remove(tooth.code);
        else selectedTeeth.put(tooth.code, tooth);
        selectedTooth = tooth;
        if (lblToothCode != null) lblToothCode.setText(String.valueOf(tooth.code));
        if (lblToothName != null) lblToothName.setText(tooth.name);
        if (lblJaw != null) lblJaw.setText(tooth.jaw);
        if (lblPosition != null) lblPosition.setText(tooth.position);
        if (lblType != null) lblType.setText(tooth.type);

        if (lblToothHeaderCode != null) lblToothHeaderCode.setText(String.valueOf(tooth.code));
        if (lblToothHeaderName != null) lblToothHeaderName.setText(tooth.name);
        if (lblToothHeaderType != null) lblToothHeaderType.setText(tooth.type);

        if (cboCondition != null && cboCondition.getItemCount() > 0) cboCondition.setSelectedIndex(0);
        if (cboSeverity != null && cboSeverity.getItemCount() > 0) cboSeverity.setSelectedIndex(0);
        if (txtSymptom != null) txtSymptom.setText("");
        if (txtDiagnosis != null) txtDiagnosis.setText("");
        if (txtNote != null) txtNote.setText("");
    }

    private void onAllTeethSelected(List<ManHinhSoDoRangChuan.DuLieuRang> teeth) {
        clinicalToothSelectionTouched = true;
        selectedTeeth.clear();
        for (ManHinhSoDoRangChuan.DuLieuRang tooth : teeth) selectedTeeth.put(tooth.code, tooth);
        selectedTooth = teeth.isEmpty() ? null : teeth.get(0);
        if (lblToothCode != null) lblToothCode.setText(teeth.size() > 1 ? teeth.size() + " răng" : (selectedTooth == null ? "--" : String.valueOf(selectedTooth.code)));
        if (lblToothName != null) lblToothName.setText(teeth.size() > 1 ? "Đang chọn nhiều răng" : (selectedTooth == null ? "Chưa chọn răng" : selectedTooth.name));
        if (lblToothHeaderCode != null) lblToothHeaderCode.setText(teeth.size() > 1 ? teeth.size() + " răng" : (selectedTooth == null ? "--" : String.valueOf(selectedTooth.code)));
        if (lblToothHeaderName != null) lblToothHeaderName.setText(teeth.size() > 1 ? "Đang chọn nhiều răng" : (selectedTooth == null ? "Chưa chọn răng" : selectedTooth.name));
    }

    private void addIndication() {
        Color PINK_BG = new Color(255, 240, 245);
        Color LIGHT_BLUE = new Color(231, 241, 255);
        Color BORDER_COLOR = new Color(190, 205, 230);

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Thêm chỉ định điều trị",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setSize(620, 530);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PINK_BG);
        root.setBorder(BorderFactory.createLineBorder(NAVY, 1));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(10, 16, 10, 10));
        header.setPreferredSize(new Dimension(620, 56));

        JLabel lblTitle = new JLabel("Thêm chỉ định điều trị");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);

        JButton btnClose = new JButton("×");
        styleIndicationButton(btnClose, NAVY, Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnClose.setPreferredSize(new Dimension(36, 36));
        btnClose.setBorderPainted(false);
        btnClose.addActionListener(e -> dialog.dispose());

        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnClose, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PINK_BG);
        form.setBorder(new EmptyBorder(14, 18, 14, 18));

        JTextField txtMaDV = createIndicationField();
        txtMaDV.setEditable(false);
        txtMaDV.setBackground(LIGHT_BLUE);
        txtMaDV.setForeground(new Color(25, 75, 145));

        JComboBox<String> cboLoaiDieuTri = new JComboBox<>();
        styleComboDialog(cboLoaiDieuTri);

        JComboBox<ServiceComboItem> cboService = new JComboBox<>();
        styleComboDialog(cboService);

        JComboBox<ToothChoice> cboTooth = new JComboBox<>();
        styleComboDialog(cboTooth);
        cboTooth.addItem(new ToothChoice("-- Chọn răng đã khám --", java.util.Collections.emptyList()));
        List<Integer> examinedToothCodes = loadExaminedToothCodes(lblPatientCode == null ? "" : lblPatientCode.getText().trim());
        if (examinedToothCodes.size() > 1) {
            cboTooth.addItem(new ToothChoice("Tất cả răng đã khám (" + examinedToothCodes.size() + ")", examinedToothCodes));
        }
        for (Integer code : examinedToothCodes) {
            String toothName = ChiTietKhamRangDAO.loadTeethFromDatabase(code);
            cboTooth.addItem(new ToothChoice("Răng " + code + (toothName == null ? "" : " - " + toothName),
                    java.util.Collections.singletonList(code)));
        }

        JTextField txtUnit = createIndicationField();
        txtUnit.setEditable(false);
        txtUnit.setBackground(LIGHT_BLUE);

        List<ServiceComboItem> allServices = loadServicesFromCatalog();

        List<String> distinctLoai = new ArrayList<>();
        for (ServiceComboItem s : allServices) {
            if (s.loaiDieuTri != null && !distinctLoai.contains(s.loaiDieuTri)) {
                distinctLoai.add(s.loaiDieuTri);
            }
        }
        for (String loai : distinctLoai) {
            cboLoaiDieuTri.addItem(loai);
        }

        cboLoaiDieuTri.addActionListener(e -> {
            String selectedLoai = (String) cboLoaiDieuTri.getSelectedItem();
            cboService.removeAllItems();
            for (ServiceComboItem s : allServices) {
                if (s.loaiDieuTri != null && s.loaiDieuTri.equals(selectedLoai)) {
                    cboService.addItem(s);
                }
            }
        });

        cboService.addActionListener(e -> {
            ServiceComboItem selected = (ServiceComboItem) cboService.getSelectedItem();
            if (selected != null) {
                txtMaDV.setText(selected.maDV);
                txtUnit.setText(selected.donVi);
                boolean wholeMouth = isTeethCleaningService(selected);
                boolean toothUnit = selected.donVi != null && selected.donVi.trim().equalsIgnoreCase("răng");
                cboTooth.setEnabled(!wholeMouth || toothUnit);
            }
        });

        if (cboLoaiDieuTri.getItemCount() > 0) {
            cboLoaiDieuTri.setSelectedIndex(0);
        }

        JTextField txtQuantity = createIndicationField();
        txtQuantity.setText("1");

        JTextArea txtDescription = new JTextArea(3, 20);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDescription.setForeground(NAVY);
        txtDescription.setBackground(Color.WHITE);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane noteScroll = new JScrollPane(txtDescription);
        noteScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        noteScroll.setPreferredSize(new Dimension(340, 56));

        addIndicationRow(form, 0, "▥", "Mã chỉ định :", txtMaDV);
        addIndicationRow(form, 1, "♧", "Loại điều trị :", cboLoaiDieuTri);
        addIndicationRow(form, 2, "🦷", "Tên dịch vụ :", cboService);
        addIndicationRow(form, 3, "🦷", "Răng đã khám :", cboTooth);
        addIndicationRow(form, 4, "▱", "Số lượng :", txtQuantity);
        addIndicationRow(form, 5, "≡", "Đơn vị :", txtUnit);
        addIndicationRow(form, 6, "✎", "Ghi chú :", noteScroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 10));
        footer.setBackground(PINK_BG);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, new Color(230, 205, 218)));

        JButton btnOK = new JButton("✓ OK");
        btnOK.setPreferredSize(new Dimension(130, 36));
        styleIndicationButton(btnOK, NAVY, Color.WHITE);

        JButton btnCancel = new JButton("× Cancel");
        btnCancel.setPreferredSize(new Dimension(130, 36));
        styleIndicationButton(btnCancel, Color.WHITE, NAVY);
        btnCancel.setBorder(BorderFactory.createLineBorder(NAVY, 1));

        footer.add(btnOK);
        footer.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());

        btnOK.addActionListener(e -> {
            ServiceComboItem selected = (ServiceComboItem) cboService.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn dịch vụ!");
                return;
            }

            String soLuong = txtQuantity.getText().trim();
            String ghiChu = txtDescription.getText().trim();
            try {
                int quantity = Integer.parseInt(soLuong);
                if (quantity <= 0) throw new NumberFormatException();

                String maLichHen = lblPatientCode != null ? lblPatientCode.getText().trim() : "";
                String serviceName = selected.tenDV.toLowerCase(java.util.Locale.ROOT);
                boolean wholeMouth = isTeethCleaningService(selected) || serviceName.contains("lấy cao răng")
                        || serviceName.contains("tẩy trắng răng") || serviceName.contains("trắng răng");
                ToothChoice toothChoice = (ToothChoice) cboTooth.getSelectedItem();
                boolean toothUnit = selected.donVi != null && selected.donVi.trim().equalsIgnoreCase("răng");
                boolean toothRequired = !wholeMouth || toothUnit;
                if (toothRequired && (toothChoice == null || toothChoice.codes.isEmpty())) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng chọn răng từ bảng Răng đã khám cho dịch vụ này.", "Chưa chọn răng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean globalService = wholeMouth && !toothUnit;
                java.util.List<Integer> codes = globalService
                        ? java.util.Collections.singletonList(null) : new java.util.ArrayList<>(toothChoice.codes);
                if (!maLichHen.equals("--") && !maLichHen.isEmpty()) {
                    ensureHoSoBenhAnExists(maLichHen, maLichHen);

                    ChiTietChiDinhDAO chiDinhDAO = new ChiTietChiDinhDAO();
                    for (Integer toothCode : codes) {
                        ChiTietChiDinh ctd = new ChiTietChiDinh();
                        ctd.setMaBenhAn(new models.entity.HoSoBenhAn(maLichHen));
                        ctd.setMaDichVu(new models.entity.DichVu(selected.maDV));
                        if (toothCode != null) ctd.setMaRang(toothCode);
                        ctd.setSoLuong(globalService ? 1 : quantity);
                        ctd.setDonVi(selected.donVi);
                        ctd.setGhiChu(ghiChu);
                        if (!chiDinhDAO.insert(ctd)) throw new SQLException("Không lưu được chỉ định dịch vụ.");
                        indicationModel.addRow(new Object[]{
                                indicationModel.getRowCount() + 1,
                                selected.tenDV,
                                toothCode == null ? "Toàn hàm" : "Răng " + toothCode,
                                globalService ? 1 : quantity,
                                selected.donVi,
                                ghiChu,
                                "Xóa",
                                ctd.getMaChiDinh()
                        });
                    }
                } else if (indicationModel != null) {
                    for (Integer toothCode : codes) {
                    indicationModel.addRow(new Object[]{
                            indicationModel.getRowCount() + 1,
                            selected.tenDV,
                            toothCode == null ? "Toàn hàm" : "Răng " + toothCode,
                            globalService ? 1 : quantity,
                            selected.donVi,
                            ghiChu,
                            "Xóa",
                            0
                    });
                    }
                }
                dialog.dispose();
                int lastRow = indicationModel.getRowCount() - 1;
                int savedIndicationId = lastRow < 0 ? 0 : ((Number) indicationModel.getValueAt(lastRow, 7)).intValue();
                if (savedIndicationId > 0) SwingUtilities.invokeLater(() -> showMaterialUsageDialog(savedIndicationId));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Số lượng phải là số nguyên dương!");
                txtQuantity.requestFocus();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Lỗi khi lưu chỉ định: " + ex.getMessage());
            }
        });

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.add(root);
        dialog.setVisible(true);
    }

    private void showMaterialUsageDialog(int maChiDinh) {
        ChiTietChiDinhVatTuDAO dao = new ChiTietChiDinhVatTuDAO();
        List<VatTuLuaChon> available;
        try {
            available = dao.getVatTuCoTheSuDung();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không tải được danh sách vật tư: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Vật tư dùng cho chỉ định", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(860, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JComboBox<VatTuLuaChon> cbMaterial = new JComboBox<>();
        for (VatTuLuaChon item : available) cbMaterial.addItem(item);
        JTextField txtQty = createIndicationField();
        txtQty.setText("1");
        txtQty.setPreferredSize(new Dimension(70, 34));
        JButton add = createButton("Thêm vật tư", BLUE);
        if (available.isEmpty()) {
            add.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Hiện không còn vật tư nào trong kho để thêm. Bạn vẫn có thể xóa vật tư đã gắn với chỉ định.", "Hết vật tư", JOptionPane.INFORMATION_MESSAGE);
        }
        top.add(new JLabel("Vật tư:"));
        top.add(cbMaterial);
        top.add(new JLabel("Số lượng:"));
        top.add(txtQty);

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Mã", "Tên vật tư", "Số lượng", "ĐVT", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        List<VatTuSuDung> usages;
        try {
            usages = new ArrayList<>(dao.getUsage(maChiDinh));
            reloadMaterialUsageRows(model, usages);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không tải được vật tư đã gắn với chỉ định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        add.addActionListener(e -> {
            VatTuLuaChon item = (VatTuLuaChon) cbMaterial.getSelectedItem();
            try {
                int qty = Integer.parseInt(txtQty.getText().trim());
                if (item == null || qty < 1) throw new NumberFormatException();
                if (item.donGia == null || item.donGia.signum() <= 0)
                    throw new IllegalArgumentException("Vật tư chưa được cấu hình giá bán.");
                int oldQty = 0, found = -1;
                for (int i = 0; i < usages.size(); i++) {
                    if (usages.get(i).vatTu.maVatTu.equals(item.maVatTu)) {
                        oldQty = usages.get(i).soLuong;
                        found = i;
                        break;
                    }
                }
                if (oldQty + qty > item.tonKho) throw new IllegalArgumentException("Số lượng vượt tồn vật tư hiện tại (" + item.tonKho + ").");
                if (found >= 0) usages.set(found, new VatTuSuDung(item, oldQty + qty));
                else usages.add(new VatTuSuDung(item, qty));
                reloadMaterialUsageRows(model, usages);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Số lượng phải là số nguyên từ 1 trở lên.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });
        JButton remove = createButton("Xóa dòng", PINK);
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            usages.remove(table.convertRowIndexToModel(row));
            reloadMaterialUsageRows(model, usages);
        });
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBorder(new EmptyBorder(0, 8, 0, 8));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(remove, BorderLayout.SOUTH);
        JButton save = createButton("Lưu vật tư", BLUE);
        JButton skip = createButton("Không dùng thêm", PINK);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(skip);
        footer.add(add);
        footer.add(save);
        skip.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            try {
                dao.replaceUsage(maChiDinh, usages);
                dialog.dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Không lưu được vật tư sử dụng: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        dialog.add(top, BorderLayout.NORTH);
        dialog.add(center, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void manageSelectedIndicationMaterials() {
        int selectedRow = tblIndication == null ? -1 : tblIndication.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một chỉ định trước khi thêm vật tư.",
                    "Chưa chọn chỉ định", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblIndication.convertRowIndexToModel(selectedRow);
        Object value = indicationModel.getValueAt(modelRow, 7);
        if (!(value instanceof Number) || ((Number) value).intValue() <= 0) {
            JOptionPane.showMessageDialog(this, "Chỉ định này chưa được lưu nên chưa thể gắn vật tư.",
                    "Chỉ định chưa lưu", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showMaterialUsageDialog(((Number) value).intValue());
    }

    private static void reloadMaterialUsageRows(DefaultTableModel model, List<VatTuSuDung> usages) {
        model.setRowCount(0);
        for (VatTuSuDung usage : usages) {
            java.math.BigDecimal total = usage.vatTu.donGia.multiply(java.math.BigDecimal.valueOf(usage.soLuong));
            model.addRow(new Object[]{
                    usage.vatTu.maVatTu, usage.vatTu.tenVatTu, usage.soLuong, usage.vatTu.donViTinh,
                    usage.vatTu.donGia, total
            });
        }
    }

    private void styleComboDialog(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setForeground(NAVY);
        combo.setPreferredSize(new Dimension(340, 34));
    }

    private List<ServiceComboItem> loadServicesFromCatalog() {
        List<ServiceComboItem> services = new ArrayList<>();
        for (models.entity.DichVu service : new DichVuDAO().getAllDichVu()) {
            if (service == null) continue;
            services.add(new ServiceComboItem(
                    service.getMaDichVuValue(),
                    service.getTenDichVu(),
                    service.getLoaiDieuTri(),
                    service.getDonGia() == null ? 0 : service.getDonGia(),
                    service.getDonViTinh()));
        }
        return services;
    }

    private static class ServiceComboItem {
        public String maDV, tenDV, loaiDieuTri, donVi;
        public double donGia;

        public ServiceComboItem(String maDV, String tenDV, String donVi) {
            this.maDV = maDV;
            this.tenDV = tenDV;
            this.donVi = donVi;
        }

        public ServiceComboItem(String maDV, String tenDV, String loaiDieuTri, double donGia, String donVi) {
            this.maDV = maDV;
            this.tenDV = tenDV;
            this.loaiDieuTri = loaiDieuTri;
            this.donGia = donGia;
            this.donVi = donVi;
        }

        @Override
        public String toString() {
            return tenDV != null ? tenDV : maDV;
        }
    }

    private static class ToothChoice {
        private final String label;
        private final List<Integer> codes;

        private ToothChoice(String label, List<Integer> codes) {
            this.label = label;
            this.codes = codes;
        }

        @Override public String toString() { return label; }
    }

    private JTextField createIndicationField() {
        JTextField field = new JTextField(18);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(new Color(15, 29, 69));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 205, 230), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        field.setPreferredSize(new Dimension(340, 34));
        return field;
    }

    private void addIndicationRow(JPanel form, int row, String icon, String title, JComponent component) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(5, 4, 5, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
        lblIcon.setForeground(new Color(15, 29, 69));
        lblIcon.setPreferredSize(new Dimension(32, 32));
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(lblIcon, gbc);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(15, 29, 69));
        lblTitle.setPreferredSize(new Dimension(130, 30));

        gbc.gridx = 1;
        form.add(lblTitle, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);
        form.add(component, gbc);
    }

    private void styleIndicationButton(JButton button, Color background, Color foreground) {
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.equals(Color.WHITE) ? new Color(15, 29, 69) : background, 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void loadPatient(int modelRow) {
        if (receptionModel == null || modelRow < 0 || modelRow >= receptionModel.getRowCount()) return;

        if (lblPatientCode != null) lblPatientCode.setText(String.valueOf(receptionModel.getValueAt(modelRow, 1)));
        if (lblPatientName != null) lblPatientName.setText(String.valueOf(receptionModel.getValueAt(modelRow, 2)));
        if (lblAge != null) lblAge.setText(String.valueOf(receptionModel.getValueAt(modelRow, 3)));
        if (lblGender != null) lblGender.setText(String.valueOf(receptionModel.getValueAt(modelRow, 4)));
        if (lblPhone != null) lblPhone.setText(String.valueOf(receptionModel.getValueAt(modelRow, 5)));
        if (lblDate != null) lblDate.setText(String.valueOf(receptionModel.getValueAt(modelRow, 6)));
        if (lblTime != null) lblTime.setText(String.valueOf(receptionModel.getValueAt(modelRow, 7)));

        if (examinedModel != null) examinedModel.setRowCount(0);
        if (indicationModel != null) indicationModel.setRowCount(0);
        selectedTooth = null;
        selectedTeeth.clear();
        clinicalToothSelectionTouched = false;
        if (toothSource != null) toothSource.setSelectedToothCodes(java.util.Collections.emptySet());

        String maLichHen = lblPatientCode.getText().trim();
        if (!maLichHen.equals("--") && !maLichHen.isEmpty()) {
            loadExistingExaminationData(maLichHen);
        }

        if (lblToothHeaderCode != null) lblToothHeaderCode.setText("--");
        if (lblToothHeaderName != null) lblToothHeaderName.setText("Chưa chọn răng");
        if (lblToothHeaderType != null) lblToothHeaderType.setText("--");
    }

    private void updateSTT(DefaultTableModel model) {
        if (model == null) return;
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt(i + 1, i, 0);
        }
    }

    private void deleteIndicationAndRefresh(int maChiDinh, boolean refreshTreatmentPlan) {
        if (maChiDinh <= 0) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa chỉ định này và kế hoạch điều trị tương ứng?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = new ChiTietChiDinhDAO().deleteIfMoreThanOne(maChiDinh);
            if (!deleted) {
                JOptionPane.showMessageDialog(this, "Chỉ định không còn tồn tại hoặc đã được xóa.", "Không tìm thấy", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (refreshTreatmentPlan && currentSelectedMaLichHen != null && !currentSelectedMaLichHen.trim().isEmpty()) {
                loadTreatmentPlanData(currentSelectedMaLichHen);
            } else if (lblPatientCode != null) {
                String maBenhAn = lblPatientCode.getText().trim();
                if (!maBenhAn.isEmpty() && !"--".equals(maBenhAn)) loadExistingExaminationData(maBenhAn);
            }
        } catch (SQLException ex) {
            String message = ex.getMessage() == null ? "" : ex.getMessage();
            boolean lastItem = message.contains("ít nhất một chỉ định");
            JOptionPane.showMessageDialog(this,
                    lastItem ? message : "Không xóa được chỉ định và kế hoạch điều trị tương ứng: " + message,
                    lastItem ? "Giữ lại chỉ định" : "Lỗi",
                    lastItem ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 10, 10, 10)));
        return panel;
    }

    private JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(NAVY);
        return label;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 15);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
        return area;
    }

    private JScrollPane createScroll(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(100, 48));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        return scroll;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 8, 5, 8)));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
        combo.setPreferredSize(new Dimension(0, 30));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        boolean isLight = color.equals(Color.WHITE) || color.equals(BG) || color.equals(new Color(238, 245, 253));
        Color textColor = isLight ? NAVY : Color.WHITE;

        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(textColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setEnabled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isLight ? BORDER : color),
                new EmptyBorder(6, 11, 6, 11)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setRowHeight(32);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(225, 239, 255));
        table.setSelectionForeground(NAVY);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(238, 245, 253));
        header.setForeground(NAVY);
        header.setPreferredSize(new Dimension(0, 34));
    }

    private class BoVeThaoTac extends JButton implements javax.swing.table.TableCellRenderer {
        BoVeThaoTac(String text) {
            setUI(new BasicButtonUI());
            setText(text);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(PINK);
            setBackground(new Color(255, 239, 245));
            setFocusPainted(false);
            setOpaque(true);
            setContentAreaFilled(true);
            setBorderPainted(false);
            setBorder(new EmptyBorder(4, 8, 4, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            return this;
        }
    }

    private class BoSuaThaoTac extends DefaultCellEditor {
        private final JButton button;
        private final JTable table;
        private final java.util.function.IntConsumer action;
        private int selectedRow = -1;

        BoSuaThaoTac(JTable table, java.util.function.IntConsumer action, String text) {
            super(new JCheckBox());
            this.table = table;
            this.action = action;

            button = new JButton(text);
            button.setUI(new BasicButtonUI());
            button.setFont(new Font("Segoe UI", Font.BOLD, 11));
            button.setForeground(PINK);
            button.setBackground(new Color(255, 239, 245));
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(false);
            button.setBorder(new EmptyBorder(4, 8, 4, 8));
            button.putClientProperty("JButton.buttonType", "roundRect");

            button.addActionListener(e -> {
                int row = selectedRow;
                fireEditingStopped();
                if (row >= 0 && this.action != null) {
                    this.action.accept(row);
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
            if (row >= 0 && row < table.getRowCount()) {
                selectedRow = table.convertRowIndexToModel(row);
            } else {
                selectedRow = -1;
            }
            return button;
        }
    }

    // LẬP KẾ HOẠCH ĐIỀU TRỊ
    private JPanel createTreatmentPlanPage() {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(10, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = createTitle("Lập kế hoạch điều trị");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JLabel subtitle = new JLabel("Xây dựng lộ trình, dịch vụ, chi phí và lịch điều trị cho bệnh nhân");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton btnBack = createButton("Quay lại", Color.WHITE);
        btnBack.setPreferredSize(new Dimension(105, 34));
        btnBack.addActionListener(e -> showPhieuKhamList());
        actions.add(btnBack);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(createPlanRow(createPatientPlanCardPlan(), createPlanSummaryCardPlan(), 0.64, 0.36, 125));
        body.add(Box.createVerticalStrut(10));
        body.add(createPlanRow(createPlanToothCardPlan(), createPlanServiceCardPlan(), 0.38, 0.62, 220));
        body.add(Box.createVerticalStrut(10));
        JPanel treatmentRoute = createTreatmentRouteCardPlan();
        treatmentRoute.setPreferredSize(new Dimension(1000, 210));
        treatmentRoute.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        treatmentRoute.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(treatmentRoute);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        main.add(scroll, BorderLayout.CENTER);
        return main;
    }

    private JPanel createPatientPlanCardPlan() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(12, 0));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel heading = createTitle("Thông tin bệnh nhân");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));

        lblPlanMaBN = planText("Mã bệnh nhân: --");
        lblPlanTenBN = planText("Họ và tên: --");
        lblPlanSdt = planText("Số điện thoại: --");

        info.add(heading);
        info.add(Box.createVerticalStrut(5));
        info.add(lblPlanMaBN);
        info.add(lblPlanTenBN);
        info.add(lblPlanSdt);

        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private JPanel createPlanSummaryCardPlan() {
        JPanel card = createCard();
        card.setLayout(new GridLayout(1, 3, 8, 0));
        card.setBackground(new Color(255, 241, 247));

        lblPlanTongChiPhi = new JLabel("--", JLabel.CENTER);
        lblPlanTongDot = new JLabel("1", JLabel.CENTER);
        lblPlanTongDichVu = new JLabel("0", JLabel.CENTER);

        card.add(createSummaryItemPlan("Tổng chi phí dự kiến", lblPlanTongChiPhi));
        card.add(createSummaryItemPlan("Tổng đợt", lblPlanTongDot));
        card.add(createSummaryItemPlan("Tổng dịch vụ", lblPlanTongDichVu));
        return card;
    }

    private JPanel createSummaryItemPlan(String title, JLabel lblValue) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(NAVY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblValue.setForeground(PINK);
        lblValue.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblValue);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createPlanToothCardPlan() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(6, 8));

        JLabel lblTitle = createTitle("Tình trạng răng & chỉ định");
        card.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Chọn", "Răng", "Tình trạng", "Chẩn đoán", "Dịch vụ chỉ định", "Số lượng", "Đơn giá"};
        planToothModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return column == 0; }
            @Override public Class<?> getColumnClass(int column) { return column == 0 ? Boolean.class : String.class; }
        };

        JTable table = new JTable(planToothModel);
        styleTable(table);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel createPlanServiceCardPlan() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(0, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = createTitle("Kế hoạch điều trị");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttons.setOpaque(false);

        JButton btnAddCustomService = createButton("+ Thêm dịch vụ", PINK);
        btnAddPlanService = btnAddCustomService;
        btnAddCustomService.addActionListener(e -> openAddServiceDialog());
        buttons.add(btnAddCustomService);

        header.add(title, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);

        String[] columns = {"Dịch vụ điều trị", "Răng / Vị trí", "Số lượng", "Đơn giá", "Thành tiền", "Ngày dự kiến", "Xóa", "Mã chỉ định"};
        planServiceModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) {
                return column == 6 && !treatmentPlanReadOnly;
            }
        };

        JTable table = new JTable(planServiceModel);
        styleTable(table);
        table.removeColumn(table.getColumnModel().getColumn(7));
        table.getColumnModel().getColumn(6).setCellRenderer(new BoVeThaoTac("Xóa"));
        table.getColumnModel().getColumn(6).setCellEditor(new BoSuaThaoTac(table, row -> {
            if (row < 0 || row >= planServiceModel.getRowCount()) return;
            Object idValue = planServiceModel.getValueAt(row, 7);
            int maChiDinh = idValue instanceof Number ? ((Number) idValue).intValue() : 0;
            if (maChiDinh <= 0) {
                JOptionPane.showMessageDialog(this, "Dòng này không gắn với chỉ định có thể xóa.", "Không thể xóa", JOptionPane.WARNING_MESSAGE);
                return;
            }
            deleteIndicationAndRefresh(maChiDinh, true);
        }, "Xóa"));

        card.add(header, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel createTreatmentRouteCardPlan() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(6, 8));

        JPanel routeHeader = new JPanel(new BorderLayout());
        routeHeader.setOpaque(false);
        routeHeader.add(createTitle("Lộ trình điều trị"), BorderLayout.WEST);

        JButton btnAddRouteStep = createButton("+ Thêm đợt", PINK);
        btnAddPlanRouteStep = btnAddRouteStep;
        btnAddRouteStep.addActionListener(e -> addNewRouteStep());
        routeHeader.add(btnAddRouteStep, BorderLayout.EAST);
        card.add(routeHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setOpaque(false);

        stepsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        stepsContainer.setOpaque(false);

        routeStepsList.clear();
        routeStepsList.add(new DuLieuBuocDieuTri("Đợt 1", LocalDate.now().toString(), "Dịch vụ điều trị tổng hợp"));
        rebuildRouteStepsUI();

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(new Color(250, 252, 255));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 12, 10, 12)
        ));

        lblPlanBottomCost = new JLabel("Tổng chi phí: --");
        lblPlanBottomCost.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPlanBottomCost.setForeground(PINK);

        JButton btnConfirmRoute = createButton("Xác nhận", BLUE);
        btnConfirmTreatmentPlan = btnConfirmRoute;
        btnConfirmRoute.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConfirmRoute.addActionListener(e -> {
            if (currentSelectedMaLichHen == null || currentSelectedMaLichHen.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã phiếu khám tương ứng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (planServiceModel == null || planServiceModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Hãy thêm ít nhất một dịch vụ điều trị trước khi xác nhận kế hoạch.",
                        "Chưa có dịch vụ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection conn = DBConnection.getConnection()) {
                conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                conn.setAutoCommit(false);
                int newAppointmentCount;
                try {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE HoSoBenhAn SET trangThai = N'Đã lập kế hoạch', soDotDieuTri=? WHERE maBenhAn = ?")) {
                        ps.setInt(1, Math.max(1, routeStepsList.size()));
                        ps.setString(2, currentSelectedMaLichHen);
                        if (ps.executeUpdate() != 1) throw new SQLException("Không cập nhật được bệnh án.");
                    }
                    persistConfirmedTreatmentPlan(conn, currentSelectedMaLichHen);
                    newAppointmentCount = createTreatmentRoundAppointments(conn, currentSelectedMaLichHen);
                    conn.commit();
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                }
                JOptionPane.showMessageDialog(this,
                        "Đã xác nhận kế hoạch điều trị. Đã tạo " + newAppointmentCount
                                + " lịch hẹn mới cho các đợt; nếu đợt 1 trùng ngày khám hiện tại thì lịch hiện tại được dùng lại.");
                Window owner = SwingUtilities.getWindowAncestor(this);
                if (owner instanceof ManHinhMenuChinh) {
                    ((ManHinhMenuChinh) owner).showView(ManHinhMenuChinh.CARD_PRESCRIPTION);
                } else {
                    showPhieuKhamList();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật trạng thái: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        statusPanel.add(lblPlanBottomCost);
        statusPanel.add(Box.createVerticalStrut(10));
        statusPanel.add(btnConfirmRoute);

        content.add(new JScrollPane(stepsContainer, JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED), BorderLayout.CENTER);
        content.add(statusPanel, BorderLayout.EAST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void persistConfirmedTreatmentPlan(Connection conn, String maBenhAn) throws SQLException {
        // Đảm bảo các database cũ cũng đã có khóa nối chỉ định-kế hoạch trước khi biên dịch câu INSERT.
        try (Statement schema = conn.createStatement()) {
            schema.execute("IF COL_LENGTH(N'dbo.KeHoachDieuTri', N'maChiDinh') IS NULL "
                    + "ALTER TABLE dbo.KeHoachDieuTri ADD maChiDinh INT NULL");
            schema.execute("IF OBJECT_ID(N'dbo.FK_KeHoachDieuTri_ChiTietChiDinh', N'F') IS NULL "
                    + "ALTER TABLE dbo.KeHoachDieuTri ADD CONSTRAINT FK_KeHoachDieuTri_ChiTietChiDinh "
                    + "FOREIGN KEY (maChiDinh) REFERENCES dbo.ChiTietChiDinh(maChiDinh) ON DELETE CASCADE");
        }
        String sql = "DECLARE @base INT=(SELECT COALESCE(MAX(TRY_CONVERT(INT,SUBSTRING(maKeHoach,5,20))),0) " +
                "FROM dbo.KeHoachDieuTri WHERE maKeHoach LIKE 'KHDT[0-9]%') " +
                ";WITH pending AS (" +
                "SELECT c.maChiDinh,c.maBenhAn,h.maNhanVien,c.maDichVu,c.soLuong," +
                "CAST(c.soLuong*ISNULL(d.donGia,0)+ISNULL((SELECT SUM(vt.donGia*vt.soLuong) FROM dbo.ChiTietChiDinhVatTu vt " +
                "WHERE vt.maChiDinh=c.maChiDinh),0) AS FLOAT) tongChiPhi," +
                "CONCAT(CASE WHEN c.maRang IS NULL THEN N'Chung / không gắn răng' ELSE CONCAT(N'Răng ',c.maRang) END," +
                "CASE WHEN NULLIF(c.ghiChu,N'') IS NULL THEN N'' ELSE CONCAT(N' · ',c.ghiChu) END," +
                "CASE WHEN NULLIF(r.tinhTrang,N'') IS NULL THEN N'' ELSE CONCAT(N' · Tình trạng: ',r.tinhTrang) END," +
                "CASE WHEN NULLIF(r.chanDoan,N'') IS NULL THEN N'' ELSE CONCAT(N' · Chẩn đoán: ',r.chanDoan) END) ghiChu," +
                "ROW_NUMBER() OVER(ORDER BY c.maChiDinh) rn " +
                "FROM dbo.ChiTietChiDinh c JOIN dbo.HoSoBenhAn h ON h.maBenhAn=c.maBenhAn " +
                "JOIN dbo.DichVu d ON d.maDichVu=c.maDichVu " +
                "LEFT JOIN dbo.ChiTietKhamRang r ON r.maBenhAn=c.maBenhAn AND r.maRang=c.maRang " +
                "WHERE c.maBenhAn=? AND NOT EXISTS(SELECT 1 FROM dbo.KeHoachDieuTri k WHERE k.maChiDinh=c.maChiDinh)) " +
                "INSERT INTO dbo.KeHoachDieuTri(maKeHoach,maChiDinh,maBenhAn,maNhanVien,maDichVu,ngayLap,ghiChu," +
                "soLankham,thoiGianDuKien,tongChiPhiDuKien,trangThai) " +
                "SELECT CONCAT('KHDT',CASE WHEN @base+rn<1000 THEN RIGHT('000'+CONVERT(VARCHAR(20),@base+rn),3) " +
                "ELSE CONVERT(VARCHAR(20),@base+rn) END),maChiDinh,maBenhAn,maNhanVien,maDichVu,CAST(GETDATE() AS DATE),ghiChu," +
                "soLuong,N'Chưa xác định',tongChiPhi,N'Đã lập kế hoạch' FROM pending";
        try (PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1,maBenhAn);
            ps.executeUpdate();
        }
    }

    private static class DuLieuBuocDieuTri {
        public String title;
        public String date;
        public String service;

        public DuLieuBuocDieuTri(String title, String date, String service) {
            this.title = title;
            this.date = date;
            this.service = service;
        }
    }

    private static class CaHenDieuTri {
        final String maNhanVien;
        final String gioKham;

        CaHenDieuTri(String maNhanVien, String gioKham) {
            this.maNhanVien = maNhanVien;
            this.gioKham = gioKham;
        }
    }

    private static class CaLamNhaSi {
        final String maNhanVien;
        final LocalTime batDau;
        final LocalTime ketThuc;

        CaLamNhaSi(String maNhanVien, LocalTime batDau, LocalTime ketThuc) {
            this.maNhanVien = maNhanVien;
            this.batDau = batDau;
            this.ketThuc = ketThuc;
        }
    }

    private int createTreatmentRoundAppointments(Connection conn, String maBenhAn) throws SQLException {
        String maKhachHang;
        String maBacSiDangKham;
        String patientSql = "SELECT hs.maKhachHang, COALESCE(hs.maNhanVien, lh.maNhanVien) maNhanVien "
                + "FROM HoSoBenhAn hs LEFT JOIN LichHen lh ON lh.maLichHen=hs.maBenhAn WHERE hs.maBenhAn=?";
        try (PreparedStatement ps = conn.prepareStatement(patientSql)) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy bệnh án để xếp lịch điều trị.");
                maKhachHang = rs.getString("maKhachHang");
                maBacSiDangKham = rs.getString("maNhanVien");
            }
        }

        int created = 0;
        for (int i = 0; i < routeStepsList.size(); i++) {
            DuLieuBuocDieuTri step = routeStepsList.get(i);
            LocalDate date;
            try {
                date = LocalDate.parse(step.date.trim());
            } catch (Exception ex) {
                throw new SQLException("Ngày của " + step.title + " không hợp lệ.", ex);
            }
            if (date.isBefore(LocalDate.now())) {
                throw new SQLException(step.title + " không thể được xếp lịch vào ngày đã qua.");
            }

            String note = "Lộ trình " + maBenhAn + " - " + step.title + ": " + step.service;
            if (i == 0 && attachFirstRoundToCurrentAppointment(conn, maBenhAn, date, note)) {
                continue;
            }

            CaHenDieuTri slot = findAvailableTreatmentSlot(conn, date, maBacSiDangKham);
            if (slot == null) {
                throw new SQLException("Không có bác sĩ nào có ca làm việc và giờ trống vào ngày " + date + ".");
            }

            String maLichHen = nextTreatmentAppointmentId(conn, i + 1);
            String insertSql = "INSERT INTO LichHen(maLichHen,maKhachHang,maNhanVien,ngayHen,gioKham,trangThai,ghiChu) "
                    + "VALUES(?,?,?,?,?,N'Chờ xác nhận',?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, maLichHen);
                ps.setString(2, maKhachHang);
                ps.setString(3, slot.maNhanVien);
                ps.setDate(4, java.sql.Date.valueOf(date));
                ps.setString(5, slot.gioKham);
                ps.setString(6, note);
                ps.executeUpdate();
            }
            created++;
        }
        return created;
    }

    private boolean attachFirstRoundToCurrentAppointment(Connection conn, String maBenhAn,
            LocalDate date, String routeNote) throws SQLException {
        String sql = "SELECT ngayHen,ghiChu,trangThai FROM LichHen WITH (UPDLOCK,HOLDLOCK) WHERE maLichHen=?";
        String oldNote;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                java.sql.Date appointmentDate = rs.getDate("ngayHen");
                String status = rs.getString("trangThai");
                if (appointmentDate == null || !date.equals(appointmentDate.toLocalDate())
                        || "Đã hủy".equalsIgnoreCase(status == null ? "" : status.trim())) return false;
                oldNote = rs.getString("ghiChu");
            }
        }
        if (oldNote == null || !oldNote.contains(routeNote)) {
            String updatedNote = oldNote == null || oldNote.trim().isEmpty()
                    ? routeNote : oldNote + " | " + routeNote;
            try (PreparedStatement update = conn.prepareStatement(
                    "UPDATE LichHen SET ghiChu=? WHERE maLichHen=?")) {
                update.setString(1, updatedNote);
                update.setString(2, maBenhAn);
                update.executeUpdate();
            }
        }
        return true;
    }

    private CaHenDieuTri findAvailableTreatmentSlot(Connection conn, LocalDate date,
            String maBacSiUuTien) throws SQLException {
        String sql = "SELECT llv.maNhanVien,llv.gioBatDau,llv.gioKetThuc FROM LichLamViec llv "
                + "JOIN NhanVien nv ON nv.maNhanVien=llv.maNhanVien "
                + "WHERE llv.ngayLamViec=? AND (llv.trangThai IS NULL OR llv.trangThai NOT LIKE N'%nghỉ%') "
                + "AND (nv.chucVu LIKE N'%Nha sĩ%' OR nv.chucVu LIKE N'%Bác sĩ%') "
                + "ORDER BY CASE WHEN llv.maNhanVien=? THEN 0 ELSE 1 END,nv.tenNhanVien,llv.gioBatDau";
        String[] timeSlots = {"08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
                "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30", "17:00"};
        List<CaLamNhaSi> shifts = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            ps.setString(2, maBacSiUuTien);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String doctorId = rs.getString("maNhanVien");
                    LocalTime start = parseTreatmentShiftTime(rs.getString("gioBatDau"));
                    LocalTime end = parseTreatmentShiftTime(rs.getString("gioKetThuc"));
                    if (start != null && end != null) shifts.add(new CaLamNhaSi(doctorId, start, end));
                }
            }
        }
        for (CaLamNhaSi shift : shifts) {
            for (String timeText : timeSlots) {
                LocalTime time = LocalTime.parse(timeText);
                if (time.isBefore(shift.batDau) || !time.isBefore(shift.ketThuc)) continue;
                if (date.equals(LocalDate.now()) && !time.isAfter(LocalTime.now())) continue;
                if (!isTreatmentSlotBusy(conn, shift.maNhanVien, date, timeText)) {
                    return new CaHenDieuTri(shift.maNhanVien, timeText);
                }
            }
        }
        return null;
    }

    private boolean isTreatmentSlotBusy(Connection conn, String maNhanVien,
            LocalDate date, String gioKham) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LichHen WITH (UPDLOCK,HOLDLOCK) WHERE maNhanVien=? AND ngayHen=? "
                + "AND gioKham=? AND ISNULL(trangThai,N'')<>N'Đã hủy'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setString(3, gioKham);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    private LocalTime parseTreatmentShiftTime(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            String normalized = value.trim();
            if (normalized.length() > 5) normalized = normalized.substring(0, 5);
            if (normalized.length() == 4) {
                return LocalTime.parse(normalized, java.time.format.DateTimeFormatter.ofPattern("H:mm"));
            }
            return LocalTime.parse(normalized);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String nextTreatmentAppointmentId(Connection conn, int stepNumber) throws SQLException {
        String id;
        int attempt = 0;
        do {
            id = "LHT" + System.currentTimeMillis() + String.format("%02d", stepNumber)
                    + (attempt == 0 ? "" : attempt);
            attempt++;
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM LichHen WHERE maLichHen=?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) return id;
                }
            }
        } while (attempt < 100);
        throw new SQLException("Không tạo được mã lịch hẹn mới.");
    }

    private void addNewRouteStep() {
        int nextIndex = routeStepsList.size() + 1;
        String defaultService = (planServiceModel != null && planServiceModel.getRowCount() > 0) ?
                String.valueOf(planServiceModel.getValueAt(0, 0)) : "Dịch vụ đợt " + nextIndex;
        routeStepsList.add(new DuLieuBuocDieuTri("Đợt " + nextIndex, LocalDate.now().plusDays(nextIndex * 7 - 7).toString(), defaultService));
        rebuildRouteStepsUI();
    }

    private void rebuildRouteStepsUI() {
        if (stepsContainer == null) return;
        stepsContainer.removeAll();

        for (int i = 0; i < routeStepsList.size(); i++) {
            DuLieuBuocDieuTri stepData = routeStepsList.get(i);
            stepsContainer.add(createRouteStepCardWidget(stepData, i));
        }

        if (lblPlanTongDot != null) {
            lblPlanTongDot.setText(String.valueOf(routeStepsList.size()));
        }

        stepsContainer.revalidate();
        stepsContainer.repaint();
    }

    private JPanel createRouteStepCardWidget(DuLieuBuocDieuTri data, int index) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(235, 244, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 225, 250)),
                new EmptyBorder(8, 8, 8, 8)
        ));
        panel.setPreferredSize(new Dimension(160, 145));
        panel.setMaximumSize(new Dimension(160, 145));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblNumber = new JLabel(data.title);
        lblNumber.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNumber.setForeground(BLUE);
        lblNumber.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField datePickerRoute = new JTextField();
        datePickerRoute.setText(data.date);
        datePickerRoute.setEditable(!treatmentPlanReadOnly);
        styleTextField(datePickerRoute);
        datePickerRoute.setMaximumSize(new Dimension(140, 28));
        datePickerRoute.addActionListener(e -> data.date = datePickerRoute.getText().trim());
        datePickerRoute.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { data.date = datePickerRoute.getText().trim(); }
        });

        String patientNameText = lblPlanTenBN != null ? lblPlanTenBN.getText().replace("Họ và tên: ", "") : "--";
        JLabel lblPatient = new JLabel("BN: " + patientNameText);
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPatient.setForeground(TEXT);
        lblPatient.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblService = new JLabel(data.service);
        lblService.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblService.setForeground(MUTED);
        lblService.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(lblNumber);
        panel.add(Box.createVerticalStrut(4));
        panel.add(datePickerRoute);
        panel.add(Box.createVerticalStrut(4));
        panel.add(lblPatient);
        panel.add(Box.createVerticalStrut(2));
        panel.add(lblService);
        if (!treatmentPlanReadOnly) {
            panel.add(Box.createVerticalStrut(4));
            JButton btnDeleteStep = createButton("Xóa đợt", PINK);
            btnDeleteStep.setFont(new Font("Segoe UI", Font.BOLD, 10));
            btnDeleteStep.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnDeleteStep.setMaximumSize(new Dimension(110, 22));
            btnDeleteStep.addActionListener(e -> deleteTreatmentRouteStep(index));
            panel.add(btnDeleteStep);
        }
        panel.add(Box.createVerticalGlue());

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!treatmentPlanReadOnly) openEditRouteStepDialog(data, index);
            }
        });

        return panel;
    }

    private void deleteTreatmentRouteStep(int index) {
        if (routeStepsList.size() <= 1) {
            JOptionPane.showMessageDialog(this, "Lộ trình điều trị phải còn ít nhất một đợt.",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (index < 0 || index >= routeStepsList.size()) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa " + routeStepsList.get(index).title + " khỏi lộ trình?",
                "Xác nhận xóa đợt", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        routeStepsList.remove(index);
        for (int i = 0; i < routeStepsList.size(); i++) routeStepsList.get(i).title = "Đợt " + (i + 1);
        rebuildRouteStepsUI();
    }

    private void openEditRouteStepDialog(DuLieuBuocDieuTri data, int index) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Chỉnh sửa thông tin " + data.title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(new EmptyBorder(12, 12, 12, 12));
        form.setBackground(Color.WHITE);

        JTextField txtTitle = new JTextField(data.title);
        styleTextField(txtTitle);

        JTextField txtDate = new JTextField(data.date);
        styleTextField(txtDate);

        JComboBox<String> cboLoaiDieuTri = new JComboBox<>();
        styleCombo(cboLoaiDieuTri);

        JComboBox<ServiceComboItem> cboServices = new JComboBox<>();
        styleCombo(cboServices);

        List<ServiceComboItem> allServices = loadServicesFromCatalog();

        List<String> distinctLoai = new ArrayList<>();
        for (ServiceComboItem s : allServices) {
            if (s.loaiDieuTri != null && !distinctLoai.contains(s.loaiDieuTri)) {
                distinctLoai.add(s.loaiDieuTri);
            }
        }
        for (String loai : distinctLoai) {
            cboLoaiDieuTri.addItem(loai);
        }

        cboLoaiDieuTri.addActionListener(e -> {
            String selectedLoai = (String) cboLoaiDieuTri.getSelectedItem();
            cboServices.removeAllItems();
            for (ServiceComboItem s : allServices) {
                if (s.loaiDieuTri != null && s.loaiDieuTri.equals(selectedLoai)) {
                    cboServices.addItem(s);
                }
            }
        });

        for (ServiceComboItem item : allServices) {
            if (item.tenDV != null && item.tenDV.equals(data.service)) {
                cboLoaiDieuTri.setSelectedItem(item.loaiDieuTri);
                cboServices.setSelectedItem(item);
                break;
            }
        }

        form.add(new JLabel("Tên đợt:"));
        form.add(txtTitle);
        form.add(new JLabel("Ngày dự kiến:"));
        form.add(txtDate);

        JPanel panelServiceWrapper = new JPanel(new BorderLayout(4, 4));
        panelServiceWrapper.setOpaque(false);
        panelServiceWrapper.add(cboLoaiDieuTri, BorderLayout.NORTH);
        panelServiceWrapper.add(cboServices, BorderLayout.SOUTH);

        form.add(new JLabel("Loại điều trị & dịch vụ:"));
        form.add(panelServiceWrapper);

        JButton btnSave = createButton("Lưu thay đổi", BLUE);
        btnSave.addActionListener(e -> {
            LocalDate proposedDate;
            try {
                proposedDate = LocalDate.parse(txtDate.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Ngày dự kiến phải theo định dạng yyyy-MM-dd.");
                return;
            }
            if (index > 0 && proposedDate.isBefore(LocalDate.parse(routeStepsList.get(index - 1).date))) {
                JOptionPane.showMessageDialog(dialog, "Ngày đợt điều trị phải sau hoặc bằng ngày của đợt trước.");
                return;
            }
            if (index + 1 < routeStepsList.size() && proposedDate.isAfter(LocalDate.parse(routeStepsList.get(index + 1).date))) {
                JOptionPane.showMessageDialog(dialog, "Ngày đợt điều trị phải trước hoặc bằng ngày của đợt kế tiếp.");
                return;
            }
            data.title = txtTitle.getText().trim();
            data.date = proposedDate.toString();
            ServiceComboItem selected = (ServiceComboItem) cboServices.getSelectedItem();
            if (selected != null) {
                data.service = selected.tenDV;
            }
            rebuildRouteStepsUI();
            dialog.dispose();
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openAddServiceDialog() {
        Color PINK_BG = new Color(255, 240, 245);
        Color BORDER_COLOR = new Color(190, 205, 230);

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Thêm dịch vụ điều trị",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setSize(600, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PINK_BG);
        root.setBorder(BorderFactory.createLineBorder(NAVY, 1));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(10, 14, 10, 10));
        header.setPreferredSize(new Dimension(600, 52));

        JLabel lblTitle = new JLabel("Thêm dịch vụ điều trị");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(Color.WHITE);

        JButton btnClose = new JButton("×");
        styleIndicationButton(btnClose, NAVY, Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btnClose.setPreferredSize(new Dimension(34, 34));
        btnClose.setBorderPainted(false);
        btnClose.addActionListener(e -> dialog.dispose());

        header.add(lblTitle, BorderLayout.WEST);
        header.add(btnClose, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PINK_BG);
        form.setBorder(new EmptyBorder(12, 16, 12, 16));

        JComboBox<String> cboLoaiDieuTri = new JComboBox<>();
        styleComboDialog(cboLoaiDieuTri);

        JComboBox<ServiceComboItem> cboServices = new JComboBox<>();
        styleComboDialog(cboServices);

        JComboBox<ToothChoice> cboPlanTooth = new JComboBox<>();
        styleComboDialog(cboPlanTooth);
        cboPlanTooth.addItem(new ToothChoice("-- Chọn răng đã khám --", java.util.Collections.emptyList()));
        List<Integer> planExaminedToothCodes = loadExaminedToothCodes(currentSelectedMaLichHen);
        if (planExaminedToothCodes.size() > 1) {
            cboPlanTooth.addItem(new ToothChoice("Tất cả răng đã khám (" + planExaminedToothCodes.size() + ")", planExaminedToothCodes));
        }
        for (Integer code : planExaminedToothCodes) {
            String toothName = ChiTietKhamRangDAO.loadTeethFromDatabase(code);
            cboPlanTooth.addItem(new ToothChoice("Răng " + code + (toothName == null ? "" : " - " + toothName),
                    java.util.Collections.singletonList(code)));
        }
        JTextField txtQuantity = createIndicationField();
        txtQuantity.setText("1");

        JTextArea txtDescription = new JTextArea(2, 20);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDescription.setForeground(NAVY);
        txtDescription.setBackground(Color.WHITE);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(new EmptyBorder(6, 10, 6, 10));
        JScrollPane noteScroll = new JScrollPane(txtDescription);
        noteScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        noteScroll.setPreferredSize(new Dimension(340, 48));

        List<ServiceComboItem> allServices = loadServicesFromCatalog();

        List<String> distinctLoai = new ArrayList<>();
        for (ServiceComboItem s : allServices) {
            if (s.loaiDieuTri != null && !distinctLoai.contains(s.loaiDieuTri)) {
                distinctLoai.add(s.loaiDieuTri);
            }
        }
        for (String loai : distinctLoai) {
            cboLoaiDieuTri.addItem(loai);
        }

        cboLoaiDieuTri.addActionListener(e -> {
            String selectedLoai = (String) cboLoaiDieuTri.getSelectedItem();
            cboServices.removeAllItems();
            for (ServiceComboItem s : allServices) {
                if (s.loaiDieuTri != null && s.loaiDieuTri.equals(selectedLoai)) {
                    cboServices.addItem(s);
                }
            }
        });

        cboServices.addActionListener(e -> {
            ServiceComboItem selected = (ServiceComboItem) cboServices.getSelectedItem();
            boolean wholeMouth = isTeethCleaningService(selected);
            boolean toothUnit = selected != null && selected.donVi != null && selected.donVi.trim().equalsIgnoreCase("răng");
            cboPlanTooth.setEnabled(!wholeMouth || toothUnit);
        });

        if (cboLoaiDieuTri.getItemCount() > 0) {
            cboLoaiDieuTri.setSelectedIndex(0);
        }

        addIndicationRow(form, 0, "♧", "Loại điều trị :", cboLoaiDieuTri);
        addIndicationRow(form, 1, "🦷", "Tên dịch vụ :", cboServices);
        addIndicationRow(form, 2, "🦷", "Răng đã khám :", cboPlanTooth);
        addIndicationRow(form, 3, "▱", "Số lượng :", txtQuantity);
        addIndicationRow(form, 4, "✎", "Ghi chú :", noteScroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 10));
        footer.setBackground(PINK_BG);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, new Color(230, 205, 218)));

        JButton btnOK = new JButton("✓ Xác nhận thêm");
        btnOK.setPreferredSize(new Dimension(150, 36));
        styleIndicationButton(btnOK, NAVY, Color.WHITE);

        JButton btnCancel = new JButton("× Hủy");
        btnCancel.setPreferredSize(new Dimension(105, 36));
        styleIndicationButton(btnCancel, Color.WHITE, NAVY);
        btnCancel.setBorder(BorderFactory.createLineBorder(NAVY, 1));

        footer.add(btnOK);
        footer.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());

        btnOK.addActionListener(e -> {
            ServiceComboItem selected = (ServiceComboItem) cboServices.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn dịch vụ!");
                return;
            }

            int qty = 1;
            try {
                qty = Integer.parseInt(txtQuantity.getText().trim());
                if (qty <= 0) throw new NumberFormatException();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Số lượng phải là số nguyên dương!");
                txtQuantity.requestFocus();
                return;
            }

            boolean wholeMouth = isTeethCleaningService(selected);
            boolean toothUnit = selected.donVi != null && selected.donVi.trim().equalsIgnoreCase("răng");
            boolean globalService = wholeMouth && !toothUnit;
            ToothChoice toothChoice = (ToothChoice) cboPlanTooth.getSelectedItem();
            if (!globalService && (toothChoice == null || toothChoice.codes.isEmpty())) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn răng đã khám cho dịch vụ này.", "Chưa chọn răng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<Integer> toothCodes = globalService ? java.util.Collections.singletonList(null) : toothChoice.codes;
            if (currentSelectedMaLichHen == null || currentSelectedMaLichHen.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Hãy chọn phiếu khám trước khi thêm dịch vụ vào kế hoạch.");
                return;
            }
            int savedIndicationId = 0;
            try {
                ensureHoSoBenhAnExists(currentSelectedMaLichHen, currentSelectedMaLichHen);
                for (Integer toothCode : toothCodes) {
                    ChiTietChiDinh ctd = new ChiTietChiDinh();
                    ctd.setMaBenhAn(new models.entity.HoSoBenhAn(currentSelectedMaLichHen));
                    ctd.setMaDichVu(new models.entity.DichVu(selected.maDV));
                    if (toothCode != null) ctd.setMaRang(toothCode);
                    ctd.setSoLuong(globalService ? 1 : qty);
                    ctd.setDonVi(selected.donVi);
                    ctd.setGhiChu(txtDescription.getText().trim());
                    if (!new ChiTietChiDinhDAO().insert(ctd)) throw new SQLException("Không lưu được chỉ định dịch vụ.");
                    savedIndicationId = ctd.getMaChiDinh();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Không thể lưu dịch vụ vào bệnh án: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            loadTreatmentPlanData(currentSelectedMaLichHen);
            dialog.dispose();
            final int materialIndicationId = savedIndicationId;
            SwingUtilities.invokeLater(() -> showMaterialUsageDialog(materialIndicationId));
        });

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.add(root);
        dialog.setVisible(true);
    }

    private static boolean isTeethCleaningService(ServiceComboItem service) {
        if (service == null || service.tenDV == null) return false;
        String name = service.tenDV.toLowerCase(java.util.Locale.ROOT);
        return name.contains("cao răng") || name.contains("cạo vôi răng") || name.contains("trắng răng");
    }

    private void loadTreatmentPlanData(String maBenhAn) {
        if (maBenhAn == null || maBenhAn.equals("--") || maBenhAn.isEmpty()) return;

        // Nạp đúng danh sách răng đã khám của bệnh án hiện tại để combobox ở hộp thoại dịch vụ dùng cùng nguồn.
        loadExistingExaminationData(maBenhAn);

        try (Connection conn = DBConnection.getConnection()) {
            String sqlInfo =
                    "SELECT kh.tenKH, kh.sdt, ISNULL(hs.soDotDieuTri,1) soDotDieuTri FROM HoSoBenhAn hs " +
                    "JOIN KhachHang kh ON hs.maKhachHang = kh.maKhachHang " +
                    "WHERE hs.maBenhAn = ?";

            int treatmentRounds = 1;
            try (PreparedStatement ps = conn.prepareStatement(sqlInfo)) {
                ps.setString(1, maBenhAn);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        treatmentRounds = Math.max(1, rs.getInt("soDotDieuTri"));
                        if (lblPlanMaBN != null) lblPlanMaBN.setText("Mã bệnh nhân: " + maBenhAn);
                        if (lblPlanTenBN != null) lblPlanTenBN.setText("Họ và tên: " + rs.getString("tenKH"));
                        if (lblPlanSdt != null) lblPlanSdt.setText("Số điện thoại: " + rs.getString("sdt"));
                    }
                }
            }

            routeStepsList.clear();
            for (int round = 1; round <= treatmentRounds; round++) {
                routeStepsList.add(new DuLieuBuocDieuTri("Đợt " + round,
                        LocalDate.now().plusDays((round - 1L) * 7).toString(), "Dịch vụ điều trị tổng hợp"));
            }
            rebuildRouteStepsUI();

            if (planToothModel != null) planToothModel.setRowCount(0);
            if (planServiceModel != null) planServiceModel.setRowCount(0);
            double totalPlanCost = 0;

            String sqlDetails =
                    "SELECT ctd.maChiDinh, ctd.maRang, r.tinhTrang, r.chanDoan, dv.tenDichVu, ctd.soLuong, dv.donGia " +
                    "FROM ChiTietChiDinh ctd " +
                    "LEFT JOIN ChiTietKhamRang r ON ctd.maBenhAn = r.maBenhAn AND ctd.maRang = r.maRang " +
                    "LEFT JOIN DichVu dv ON ctd.maDichVu = dv.maDichVu " +
                    "WHERE ctd.maBenhAn = ?";

            try (PreparedStatement ps = conn.prepareStatement(sqlDetails)) {
                ps.setString(1, maBenhAn);
                try (ResultSet rs = ps.executeQuery()) {
                    boolean hasData = false;
                    while (rs.next()) {
                        hasData = true;
                        int maRang = rs.getInt("maRang");
                        int maChiDinh = rs.getInt("maChiDinh");
                        String tinhTrang = rs.getString("tinhTrang");
                        String chanDoan = rs.getString("chanDoan");
                        String tenDichVu = rs.getString("tenDichVu");
                        int quantity = rs.getInt("soLuong");
                        double unitPrice = rs.getDouble("donGia");
                        double lineTotal = unitPrice * quantity;

                        planToothModel.addRow(new Object[]{
                                false,
                                maRang > 0 ? "Răng " + maRang : "Chung / Không gắn răng",
                                tinhTrang != null && !tinhTrang.isEmpty() ? tinhTrang : "Chưa cập nhật tình trạng",
                                chanDoan != null && !chanDoan.isEmpty() ? chanDoan : "Chưa có chẩn đoán",
                                tenDichVu != null ? tenDichVu : "--", quantity, unitPrice
                        });
                        if (planServiceModel != null) planServiceModel.addRow(new Object[]{
                                tenDichVu != null ? tenDichVu : "--",
                                maRang > 0 ? "Răng " + maRang : "Chung / Không gắn răng",
                                quantity, unitPrice, lineTotal, LocalDate.now().toString(), "Xóa", maChiDinh
                        });
                        totalPlanCost += lineTotal;
                    }

                    if (!hasData) {
                        String sqlFallback = "SELECT maRang, tinhTrang, chanDoan FROM ChiTietKhamRang WHERE maBenhAn = ?";
                        try (PreparedStatement psFB = conn.prepareStatement(sqlFallback)) {
                            psFB.setString(1, maBenhAn);
                            try (ResultSet rsFB = psFB.executeQuery()) {
                                while (rsFB.next()) {
                                    planToothModel.addRow(new Object[]{
                                            false,
                                            "Răng " + rsFB.getInt("maRang"),
                                            rsFB.getString("tinhTrang") != null ? rsFB.getString("tinhTrang") : "Chưa cập nhật",
                                            rsFB.getString("chanDoan") != null ? rsFB.getString("chanDoan") : "Chưa có",
                                            "Khám tổng quát", 1, 0d
                                    });
                                }
                            }
                        }
                    }
                }
            }
            if (lblPlanTongChiPhi != null) lblPlanTongChiPhi.setText(String.format("%,.0f đ", totalPlanCost));
            if (lblPlanBottomCost != null) lblPlanBottomCost.setText(String.format("Tổng chi phí: %,.0f đ", totalPlanCost));
            if (lblPlanTongDichVu != null && planServiceModel != null) lblPlanTongDichVu.setText(String.valueOf(planServiceModel.getRowCount()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatePlanTotalsFromServiceTable() {
        double totalCost = 0;
        for (int i = 0; i < planServiceModel.getRowCount(); i++) {
            try {
                totalCost += Double.parseDouble(planServiceModel.getValueAt(i, 4).toString());
            } catch (Exception ignored) {
            }
        }
        if (planServiceModel.getRowCount() > 0) {
            if (lblPlanTongChiPhi != null) lblPlanTongChiPhi.setText(String.format("%,.0f đ", totalCost));
            if (lblPlanBottomCost != null) lblPlanBottomCost.setText(String.format("Tổng chi phí: %,.0f đ", totalCost));
        } else {
            if (lblPlanTongChiPhi != null) lblPlanTongChiPhi.setText("--");
            if (lblPlanBottomCost != null) lblPlanBottomCost.setText("Tổng chi phí: --");
        }
        if (lblPlanTongDichVu != null) lblPlanTongDichVu.setText(String.valueOf(planServiceModel.getRowCount()));
    }

    private double getPriceByServiceName(String serviceName) {
        String sql = "SELECT donGia FROM DichVu WHERE tenDichVu = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serviceName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("donGia");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 150000.0;
    }

    private JPanel createPlanRow(JPanel left, JPanel right, double leftRatio, double rightRatio, int height) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 10);

        gbc.gridx = 0;
        gbc.weightx = leftRatio;
        row.add(left, gbc);

        gbc.gridx = 1;
        gbc.weightx = rightRatio;
        gbc.insets = new Insets(0, 0, 0, 0);
        row.add(right, gbc);

        row.setPreferredSize(new Dimension(1000, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        row.setMinimumSize(new Dimension(0, height));
        return row;
    }

    private JLabel planText(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(NAVY);
        return label;
    }
}
