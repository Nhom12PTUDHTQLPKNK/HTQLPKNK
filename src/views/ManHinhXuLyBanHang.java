package views;

import controllers.NhatKyKiemToan;
import controllers.XuatBangPDF;
import controllers.DichVuBaoCao;
import controllers.DieuKhienMaQR;
import sql.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import java.io.File;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ManHinhXuLyBanHang extends JPanel {
    private static final Color BLUE_PRIMARY = new Color(11, 95, 204);
    private static final Color GREEN_ACCENT = new Color(34, 150, 83);
    private static final Color PINK_ACCENT = new Color(174, 35, 86);
    private static final Color BG_CANVAS = new Color(243, 248, 253);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 29, 69);
    private static final Color BORDER_LIGHT = new Color(224, 233, 243);
    private static final Color MUTED = new Color(91, 112, 145);

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch, txtCustomerName, txtPhone, txtNote;
    private JComboBox<String> cboPaymentMethod;
    private JComboBox<MucKhuyenMai> cboVoucher;
    private JComboBox<MucBenhNhanHopChon> cboChonBenhAn;
    private JLabel lblMembership, lblPricePreview;
    private int currentCustomerPoints;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private DefaultTableModel serviceTableModel;
    private JTable serviceTable;

    private JLabel lblStatTotalInvoices, lblStatTotalRevenue, lblStatMonthInvoices, lblStatPaidInvoices;
    private final List<String> hoaDonMoiNhat = new ArrayList<>();

    public void refreshData() {
        loadPatientMedicalRecords();
        loadInvoiceDataFromDatabase();
    }

    public void selectMedicalRecord(String maBenhAn) {
        if (maBenhAn == null || cboChonBenhAn == null) return;
        loadPatientMedicalRecords();
        for (int i = 0; i < cboChonBenhAn.getItemCount(); i++) {
            MucBenhNhanHopChon item = cboChonBenhAn.getItemAt(i);
            if (maBenhAn.equals(item.maBenhAn)) {
                cboChonBenhAn.setSelectedIndex(i);
                return;
            }
        }
    }

    public ManHinhXuLyBanHang() {
        setLayout(new BorderLayout(0, 20));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // --- 1. HEADER DẠNG CARD NGANG ---
        JPanel headerCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color pinkPastel = new Color(255, 232, 243);
                Color bluePastel = new Color(219, 234, 254);

                GradientPaint gradient = new GradientPaint(0, 0, pinkPastel, getWidth(), 0, bluePastel);
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        headerCard.setOpaque(false);
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        headerCard.setLayout(new BorderLayout());
        headerCard.setPreferredSize(new Dimension(0, 88));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        ImageIcon logoIcon = null;
        try {
            java.net.URL imgUrl = getClass().getResource("/img/logo5.png");
            if (imgUrl != null) {
                Image scaledImg = new ImageIcon(imgUrl).getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
                logoIcon = new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel lblTitle = new JLabel("Lập Hóa Đơn & Quản Lý Doanh Thu");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblTitle.setForeground(TEXT_DARK);

        if (logoIcon != null) {
            lblTitle.setIcon(logoIcon);
            lblTitle.setIconTextGap(14);
        }
        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(4));
        JPanel headerWestWrapper = new JPanel(new GridBagLayout());
        headerWestWrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        headerWestWrapper.add(titleBox, gbc);

        headerCard.add(headerWestWrapper, BorderLayout.CENTER);
        add(headerCard, BorderLayout.NORTH);

        // --- 2. CONTAINER CHÍNH CHIA 2 CỘT ---
        JSplitPane mainContentPanel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createLeftCreateFormPanel(), createRightListPanel());
        mainContentPanel.setOpaque(false);
        mainContentPanel.setBorder(null);
        mainContentPanel.setDividerSize(0);
        mainContentPanel.setResizeWeight(0.36);
        mainContentPanel.setContinuousLayout(true);
        mainContentPanel.setMinimumSize(new Dimension(0, 0));
        SwingUtilities.invokeLater(() -> mainContentPanel.setDividerLocation(0.36));
        add(mainContentPanel, BorderLayout.CENTER);

        // Tải dữ liệu ban đầu
        loadPatientMedicalRecords();
        loadAvailablePromotions();
        loadInvoiceDataFromDatabase();
    }

    // --- CỘT TRÁI: FORM LẬP HÓA ĐƠN MỚI ---
    private JPanel createLeftCreateFormPanel() {
        JPanel card = createCardContainer();
        card.setLayout(new BorderLayout());

        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setOpaque(false);

        JLabel subTitleCard = new JLabel("Lập Hóa Đơn Mới");
        subTitleCard.setFont(new Font("Segoe UI", Font.BOLD, 18));
        subTitleCard.setForeground(BLUE_PRIMARY);
        subTitleCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(subTitleCard);
        formBody.add(Box.createVerticalStrut(15));

        // Chọn Bệnh Án / Khám Bệnh
        formBody.add(createFieldLabel("Chọn Mã Bệnh Án / Khám Bệnh *"));
        formBody.add(Box.createVerticalStrut(6));

        cboChonBenhAn = new JComboBox<>();
        cboChonBenhAn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboChonBenhAn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cboChonBenhAn.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboChonBenhAn.setBackground(Color.WHITE);
        cboChonBenhAn.addActionListener(e -> {
            MucBenhNhanHopChon selected = (MucBenhNhanHopChon) cboChonBenhAn.getSelectedItem();
            if (selected != null && !selected.maBenhAn.isEmpty()) {
                loadServicesByMedicalRecord(selected.maBenhAn);
            } else {
                currentCustomerPoints = 0;
                txtCustomerName.setText("");
                txtPhone.setText("");
                lblMembership.setText("Hạng: Thành viên · giảm 5%");
                updatePricePreview();
            }
        });
        formBody.add(cboChonBenhAn);
        formBody.add(Box.createVerticalStrut(14));

        // Thông tin khách hàng
        txtCustomerName = addFieldToForm(formBody, "Tên Khách Hàng *");
        txtPhone = addFieldToForm(formBody, "Số Điện Thoại");
        lblMembership = new JLabel("Hạng: Thành viên · giảm 5%");
        lblMembership.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMembership.setForeground(BLUE_PRIMARY);
        lblMembership.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(lblMembership);
        formBody.add(Box.createVerticalStrut(12));

        // Bảng dịch vụ đã khám (Làm to, rộng rãi)
        formBody.add(createFieldLabel("Thông Tin Dịch Vụ Đã Khám"));
        formBody.add(Box.createVerticalStrut(6));

        String[] servCols = {"STT", "Dịch Vụ", "Đơn Giá", "SL", "Thành Tiền"};
        serviceTableModel = new DefaultTableModel(servCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        serviceTable = new JTable(serviceTableModel);
        styleTable(serviceTable);

        JScrollPane servScroll = new JScrollPane(serviceTable);
        servScroll.setPreferredSize(new Dimension(0, 160)); // Tăng chiều cao bảng dịch vụ cho thoáng
        servScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        servScroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        servScroll.getViewport().setBackground(CARD_BG);
        formBody.add(servScroll);
        formBody.add(Box.createVerticalStrut(14));

        // Phương thức thanh toán
        formBody.add(createFieldLabel("Phương Thức Thanh Toán"));
        formBody.add(Box.createVerticalStrut(6));

        cboPaymentMethod = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
        cboPaymentMethod.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboPaymentMethod.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cboPaymentMethod.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboPaymentMethod.setBackground(Color.WHITE);
        formBody.add(cboPaymentMethod);
        formBody.add(Box.createVerticalStrut(14));

        JLabel invoiceInfo = createFieldLabel("Tự lập hóa đơn điều trị, vật tư và hóa đơn thuốc nếu có kê đơn");
        invoiceInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(invoiceInfo);
        formBody.add(Box.createVerticalStrut(14));

        formBody.add(createFieldLabel("Voucher khuyến mãi"));
        formBody.add(Box.createVerticalStrut(6));
        cboVoucher = new JComboBox<>();
        cboVoucher.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cboVoucher.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        cboVoucher.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboVoucher.setBackground(Color.WHITE);
        cboVoucher.addActionListener(e -> updatePricePreview());
        formBody.add(cboVoucher);
        formBody.add(Box.createVerticalStrut(8));

        lblPricePreview = new JLabel("Tạm tính: 0 đ");
        lblPricePreview.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPricePreview.setForeground(TEXT_DARK);
        lblPricePreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        formBody.add(lblPricePreview);
        formBody.add(Box.createVerticalStrut(14));

        txtNote = addFieldToForm(formBody, "Ghi Chú (nếu có)");
        formBody.add(Box.createVerticalStrut(20));

        // Nút hành động to đẹp
        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btnBox.setOpaque(false);
        btnBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnReset = createStaticButton("Đặt Lại", new Color(240, 244, 248), 110, 44);
        btnReset.setForeground(TEXT_DARK);
        btnReset.addActionListener(e -> clearForm());

        JButton btnSaveOnly = createStaticButton("Lưu Hóa Đơn", GREEN_ACCENT, 145, 44);
        btnSaveOnly.addActionListener(e -> saveInvoiceToDatabase());

        JButton btnPrintInvoice = createStaticButton("In Hóa Đơn", BLUE_PRIMARY, 135, 44);
        btnPrintInvoice.addActionListener(e -> {
            if (saveInvoiceToDatabase()) for(String code:hoaDonMoiNhat) exportSavedInvoice(code);
        });

        btnBox.add(btnReset);
        btnBox.add(btnSaveOnly);
        btnBox.add(btnPrintInvoice);
        formBody.add(btnBox);

        JScrollPane mainFormScroll = new JScrollPane(formBody);
        mainFormScroll.setBorder(null);
        mainFormScroll.setOpaque(false);
        mainFormScroll.getViewport().setOpaque(false);

        card.add(mainFormScroll, BorderLayout.CENTER);
        return card;
    }

    // --- CỘT PHẢI: THỐNG KÊ & DANH SÁCH HÓA ĐƠN ---
    private JPanel createRightListPanel() {
        JPanel card = createCardContainer();
        card.setLayout(new BorderLayout(0, 15));

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setOpaque(false);

        JLabel subTitleList = new JLabel("Danh Sách Hóa Đơn Đã Lưu");
        subTitleList.setFont(new Font("Segoe UI", Font.BOLD, 18));
        subTitleList.setForeground(TEXT_DARK);
        rightHeader.add(subTitleList, BorderLayout.WEST);

        JPanel searchBox = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        searchBox.setOpaque(false);
        searchBox.setPreferredSize(new Dimension(260, 42));
        searchBox.setBorder(new EmptyBorder(6, 12, 6, 12));

        JLabel lblSearchIcon = new JLabel();
        try {
            java.net.URL imgUrl = getClass().getResource("/img/kinhlup.png");
            if (imgUrl != null) {
                Image scaledImg = new ImageIcon(imgUrl).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
                lblSearchIcon.setIcon(new ImageIcon(scaledImg));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        searchBox.add(lblSearchIcon, BorderLayout.WEST);

        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(null);
        txtSearch.setOpaque(false);
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm mã HĐ, tên khách...");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String kw = txtSearch.getText().trim();
                rowSorter.setRowFilter(kw.isEmpty() ? null : RowFilter.regexFilter("(?i)" + kw));
            }
        });
        searchBox.add(txtSearch, BorderLayout.CENTER);

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(searchBox);
        rightHeader.add(searchGroup, BorderLayout.EAST);

        card.add(rightHeader, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 80));

        lblStatTotalInvoices = new JLabel("0");
        lblStatTotalRevenue = new JLabel("0 đ");
        lblStatMonthInvoices = new JLabel("0");
        lblStatPaidInvoices = new JLabel("0");

        statsPanel.add(createMiniStatCard("Tổng HĐ", lblStatTotalInvoices, BLUE_PRIMARY, new Color(232, 242, 255)));
        statsPanel.add(createMiniStatCard("Doanh Thu", lblStatTotalRevenue, GREEN_ACCENT, new Color(238, 247, 238)));
        statsPanel.add(createMiniStatCard("Tháng Này", lblStatMonthInvoices, TEXT_DARK, new Color(240, 244, 248)));
        statsPanel.add(createMiniStatCard("Đã Xong", lblStatPaidInvoices, PINK_ACCENT, new Color(255, 232, 243)));

        String[] cols = {"Mã HĐ", "Khách Hàng", "Ngày Lập", "Tổng Tiền", "Thanh Toán", "Trạng Thái"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        XuatBangPDF.install(table, "Danh_Sach_Hoa_Don");
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        styleTable(table);
        JButton btnExportInvoice = createStaticButton("In hóa đơn PDF", BLUE_PRIMARY, 145, 38);
        btnExportInvoice.addActionListener(e -> exportSelectedInvoice());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(CARD_BG);

        JPanel centerListContainer = new JPanel(new BorderLayout(0, 12));
        centerListContainer.setOpaque(false);
        centerListContainer.add(statsPanel, BorderLayout.NORTH);
        JPanel tableArea = new JPanel(new BorderLayout(0, 8));
        tableArea.setOpaque(false);
        JPanel exportBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        exportBar.setOpaque(false);
        exportBar.add(btnExportInvoice);
        tableArea.add(exportBar, BorderLayout.NORTH);
        tableArea.add(scroll, BorderLayout.CENTER);
        centerListContainer.add(tableArea, BorderLayout.CENTER);

        card.add(centerListContainer, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCardContainer() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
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
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField addFieldToForm(JPanel form, String labelText) {
        form.add(createFieldLabel(labelText));
        form.add(Box.createVerticalStrut(6));
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); // Tăng chiều cao ô nhập liệu
        txt.setAlignmentX(Component.LEFT_ALIGNMENT);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1), new EmptyBorder(6, 12, 6, 12)
        ));
        form.add(txt);
        form.add(Box.createVerticalStrut(14));
        return txt;
    }

    private JPanel createMiniStatCard(String title, JLabel valLabel, Color accentColor, Color bgCard) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgCard);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));
        card.setLayout(new BorderLayout(0, 4));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(MUTED);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton createStaticButton(String text, Color bg, int width, int height) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(bg.equals(new Color(240, 244, 248)) ? TEXT_DARK : Color.WHITE);
        if (width != Integer.MAX_VALUE) btn.setPreferredSize(new Dimension(width, height));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadPatientMedicalRecords() {
        if (cboChonBenhAn == null) return;
        cboChonBenhAn.removeAllItems();
        cboChonBenhAn.addItem(new MucBenhNhanHopChon("", "-- Bấm vào để chọn mã bệnh án --"));

        String sql = "SELECT ba.maBenhAn, k.tenKH " +
                     "FROM HoSoBenhAn ba " +
                     "JOIN KhachHang k ON ba.maKhachHang = k.maKhachHang " +
                     "WHERE EXISTS (SELECT 1 FROM HoaDon h WHERE h.maBenhAn=ba.maBenhAn " +
                     "AND ISNULL((SELECT SUM(pt.daThanhToan) FROM PhieuThanhToan pt WHERE pt.maHoaDon=h.maHoaDon),0) < h.tongThanhToan) " +
                     "OR NOT EXISTS (SELECT 1 FROM HoaDon h WHERE h.maBenhAn=ba.maBenhAn " +
                     "AND ISNULL((SELECT SUM(pt.daThanhToan) FROM PhieuThanhToan pt WHERE pt.maHoaDon=h.maHoaDon),0) >= h.tongThanhToan) " +
                     "OR EXISTS (SELECT 1 FROM DonThuoc d WHERE d.maBenhAn=ba.maBenhAn " +
                     "GROUP BY d.maThuoc HAVING SUM(d.soLuong)>ISNULL((SELECT SUM(i.soLuong) FROM ChiTietHoaDonThuoc i " +
                     "JOIN HoaDon oldh ON oldh.maHoaDon=i.maHoaDon WHERE oldh.maBenhAn=ba.maBenhAn AND i.maThuoc=d.maThuoc),0)) " +
                     "ORDER BY ba.maBenhAn DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String maBA = rs.getString("maBenhAn");
                String tenKH = rs.getString("tenKH");
                cboChonBenhAn.addItem(new MucBenhNhanHopChon(maBA, maBA + " - " + tenKH));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void loadServicesByMedicalRecord(String maBenhAn) {
        serviceTableModel.setRowCount(0);
        if (maBenhAn == null || maBenhAn.isEmpty()) {
            txtCustomerName.setText("");
            txtPhone.setText("");
            return;
        }

        String sqlCust = "SELECT k.maKhachHang, k.tenKH, k.sdt, ISNULL(k.diemTichLuy,0) AS diemTichLuy " +
                "FROM HoSoBenhAn ba JOIN KhachHang k ON ba.maKhachHang = k.maKhachHang WHERE ba.maBenhAn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlCust)) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentCustomerPoints = rs.getInt("diemTichLuy");
                    txtCustomerName.setText(rs.getString("tenKH"));
                    txtPhone.setText(rs.getString("sdt") != null ? rs.getString("sdt") : "");
                    int discount = membershipDiscount(currentCustomerPoints);
                    lblMembership.setText("Hạng: " + membershipName(currentCustomerPoints) + " · " +
                            currentCustomerPoints + " điểm · giảm " + discount + "%");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        updatePricePreview();

        String sqlServ = "SELECT d.tenDichVu, d.donGia, c.soLuong " +
                         "FROM ChiTietChiDinh c " +
                         "JOIN DichVu d ON c.maDichVu = d.maDichVu " +
                         "WHERE c.maBenhAn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlServ)) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                int stt = 1;
                DecimalFormat df = new DecimalFormat("#,### đ");
                while (rs.next()) {
                    String tenDV = rs.getString("tenDichVu");
                    double donGia = rs.getDouble("donGia");
                    int soLuong = rs.getInt("soLuong");
                    if (soLuong <= 0) soLuong = 1;
                    double thanhTien = donGia * soLuong;

                    serviceTableModel.addRow(new Object[]{
                        stt++,
                        tenDV,
                        df.format(donGia),
                        soLuong,
                        df.format(thanhTien)
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String sqlThuoc = "SELECT t.TenThuoc, t.GiaBan, d.soLuong FROM DonThuoc d " +
                "JOIN THUOC t ON d.maThuoc=t.MaThuoc WHERE d.maBenhAn=? ORDER BY d.maDonThuoc";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlThuoc)) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                int stt = serviceTableModel.getRowCount() + 1;
                DecimalFormat df = new DecimalFormat("#,### đ");
                while (rs.next()) {
                    double donGia = rs.getDouble("GiaBan");
                    int soLuong = rs.getInt("soLuong");
                    serviceTableModel.addRow(new Object[]{stt++, "Thuốc: " + rs.getString("TenThuoc"),
                            df.format(donGia), soLuong, df.format(donGia * soLuong)});
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String sqlVatTu = "SELECT v.maVatTu,v.tenVatTu,u.soLuong,u.donGia,v.donViTinh FROM ChiTietChiDinhVatTu u " +
                "JOIN ChiTietChiDinh c ON c.maChiDinh=u.maChiDinh JOIN VatTu v ON v.maVatTu=u.maVatTu " +
                "WHERE c.maBenhAn=? ORDER BY c.maChiDinh,v.tenVatTu";
        try (Connection conn=DBConnection.getConnection();PreparedStatement ps=conn.prepareStatement(sqlVatTu)) {
            ps.setString(1,maBenhAn);
            try(ResultSet rs=ps.executeQuery()) {
                int stt=serviceTableModel.getRowCount()+1; DecimalFormat df=new DecimalFormat("#,### đ");
                while(rs.next()) {
                    double price=rs.getDouble("donGia"); int qty=rs.getInt("soLuong");
                    serviceTableModel.addRow(new Object[]{stt++,"Vật tư: "+rs.getString("tenVatTu"),df.format(price),qty,df.format(price*qty)});
                }
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    private static class MucBenhNhanHopChon {
        String maBenhAn, displayText;
        public MucBenhNhanHopChon(String maBenhAn, String displayText) {
            this.maBenhAn = maBenhAn;
            this.displayText = displayText;
        }
        @Override
        public String toString() {
            return displayText;
        }
    }

    private static class MucKhuyenMai {
        final String maKhuyenMai;
        final String tenKhuyenMai;
        final double giaTriGiam;

        MucKhuyenMai(String maKhuyenMai, String tenKhuyenMai, double giaTriGiam) {
            this.maKhuyenMai = maKhuyenMai;
            this.tenKhuyenMai = tenKhuyenMai;
            this.giaTriGiam = giaTriGiam;
        }

        @Override public String toString() {
            return maKhuyenMai.isEmpty() ? tenKhuyenMai
                    : tenKhuyenMai + " (" + String.format("%.0f", giaTriGiam) + "%)";
        }
    }

    private void loadAvailablePromotions() {
        if (cboVoucher == null) return;
        cboVoucher.removeAllItems();
        cboVoucher.addItem(new MucKhuyenMai("", "Không dùng voucher", 0));
        String sql = "SELECT maKhuyenMai, tenKhuyenMai, giaTriGiam FROM KhuyenMai " +
                "WHERE trangThai=1 AND ngayBatDau<=CAST(GETDATE() AS DATE) " +
                "AND ngayKetThuc>=CAST(GETDATE() AS DATE) ORDER BY ngayKetThuc, maKhuyenMai";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                cboVoucher.addItem(new MucKhuyenMai(rs.getString("maKhuyenMai"),
                        rs.getString("tenKhuyenMai"), rs.getDouble("giaTriGiam")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void updatePricePreview() {
        if (lblPricePreview == null || cboChonBenhAn == null) return;
        MucBenhNhanHopChon selected = (MucBenhNhanHopChon) cboChonBenhAn.getSelectedItem();
        if (selected == null || selected.maBenhAn.isEmpty()) {
            lblPricePreview.setText("Tạm tính: 0 đ");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            boolean examAlreadyPaid = hasPaidCareInvoice(conn, selected.maBenhAn);
            double subtotal = examAlreadyPaid
                    ? calculatePendingMedicineTotal(conn, selected.maBenhAn)
                    : calculateInvoiceTotal(conn, selected.maBenhAn, null);
            MucKhuyenMai voucher = (MucKhuyenMai) cboVoucher.getSelectedItem();
            long subtotalRounded = Math.max(0L, Math.round(subtotal));
            long memberDiscount = Math.round(subtotalRounded * membershipDiscount(currentCustomerPoints) / 100.0);
            long promoDiscount = Math.round((subtotalRounded - memberDiscount) *
                    (voucher == null ? 0 : voucher.giaTriGiam) / 100.0);
            long due = Math.max(0, subtotalRounded - memberDiscount - promoDiscount);
            String note = examAlreadyPaid ? "Phí khám đã thanh toán · chỉ tính thuốc chưa thanh toán<br>" : "";
            lblPricePreview.setText(String.format("<html>%sGốc: %,.0f đ  ·  Hạng: -%,.0f đ  ·  Voucher: -%,.0f đ<br><b>Khách thanh toán: %,.0f đ</b></html>",
                    note, (double) subtotalRounded, (double) memberDiscount, (double) promoDiscount, (double) due));
        } catch (SQLException ex) {
            lblPricePreview.setText("Không thể tính tạm tính: " + ex.getMessage());
        }
    }

    private static String membershipName(int points) {
        return points >= 200 ? "Vàng" : points >= 100 ? "Bạc" : points >= 50 ? "Đồng" : "Thành viên";
    }

    private static int membershipDiscount(int points) {
        return points >= 200 ? 20 : points >= 100 ? 15 : points >= 50 ? 10 : 5;
    }

    // --- TẢI DANH SÁCH HÓA ĐƠN VÀ TÍNH TỔNG TIỀN THỰC TẾ TỪ CSDL ---
    private void loadInvoiceDataFromDatabase() {
        tableModel.setRowCount(0);
        int totalCount = 0;
        double totalRev = 0;
        int monthCount = 0;
        int paidCount = 0;

        // Truy vấn lấy hóa đơn kết hợp với bảng ChiTietChiDinh và DichVu để tính đúng tổng tiền thực tế
        String sql = "SELECT h.maHoaDon, k.tenKH, h.ngayLap, " +
                     "CASE WHEN h.tongTienTruocGiam > 0 THEN h.tongThanhToan ELSE " +
                     "ISNULL((SELECT SUM(d.donGia * c.soLuong) FROM ChiTietChiDinh c JOIN DichVu d ON c.maDichVu = d.maDichVu WHERE c.maBenhAn = h.maBenhAn), 0) " +
                     "+ ISNULL((SELECT SUM(ct.donGia * ct.soLuong) FROM ChiTietHoaDon ct WHERE ct.maHoaDon = h.maHoaDon AND ct.maVatTu IS NOT NULL), 0) " +
                     "+ ISNULL((SELECT SUM(CAST(dt.soLuong AS DECIMAL(18,2))*t.GiaBan) FROM DonThuoc dt JOIN THUOC t ON dt.maThuoc=t.MaThuoc WHERE dt.maBenhAn=h.maBenhAn), 0) END AS tongTien, " +
                     "h.loaiHoaDon, (SELECT TOP 1 p.hinhThucThanhToan FROM PhieuThanhToan p WHERE p.maHoaDon=h.maHoaDon ORDER BY p.ngayThanhToan DESC) AS hinhThucThanhToan " +
                     "FROM HoaDon h " +
                     "LEFT JOIN KhachHang k ON h.maKhachHang = k.maKhachHang " +
                     "ORDER BY h.ngayLap DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            DecimalFormat df = new DecimalFormat("#,### đ");
            LocalDate now = LocalDate.now();

            while (rs.next()) {
                totalCount++;
                String maHD = rs.getString("maHoaDon");
                String tenKH = rs.getString("tenKH");
                if (tenKH == null) tenKH = "Khách lẻ";
                Date ngayLap = rs.getDate("ngayLap");
                String dateStr = ngayLap != null ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(ngayLap) : LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                double tongTien = rs.getDouble("tongTien"); // Lấy tổng tiền thực tế của bệnh án tương ứng
                totalRev += tongTien;

                if (ngayLap != null) {
                    LocalDate ld = ngayLap.toLocalDate();
                    if (ld.getMonth() == now.getMonth() && ld.getYear() == now.getYear()) {
                        monthCount++;
                    }
                }
                String method = rs.getString("hinhThucThanhToan");
                if (method != null) paidCount++;

                tableModel.addRow(new Object[]{
                    maHD,
                    tenKH,
                    dateStr,
                    df.format(tongTien),
                    method == null ? "Chưa thanh toán" : method,
                    method == null ? "Chưa thanh toán" : "Đã thanh toán"
                });
            }

            if (lblStatTotalInvoices != null) lblStatTotalInvoices.setText(String.valueOf(totalCount));
            if (lblStatTotalRevenue != null) lblStatTotalRevenue.setText(String.format("%,.0f đ", totalRev));
            if (lblStatMonthInvoices != null) lblStatMonthInvoices.setText(String.valueOf(monthCount));
            if (lblStatPaidInvoices != null) lblStatPaidInvoices.setText(String.valueOf(paidCount));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean saveInvoiceToDatabase() {
        MucBenhNhanHopChon selectedPatient = (MucBenhNhanHopChon) cboChonBenhAn.getSelectedItem();
        if (selectedPatient == null || selectedPatient.maBenhAn.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn mã bệnh án trước khi lưu hóa đơn!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String maBenhAn = selectedPatient.maBenhAn;
        String token = String.valueOf(System.currentTimeMillis());
        String maHoaDonDieuTri = "HDK" + token;
        String maHoaDonThuoc = "HDT" + token;
        String hinhThuc = String.valueOf(cboPaymentMethod.getSelectedItem());

        String maKH = "";
        String maNV = "NV001";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT maKhachHang, maNhanVien FROM HoSoBenhAn WHERE maBenhAn = ?")) {
            ps.setString(1, maBenhAn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maKH = rs.getString("maKhachHang");
                    String nv = rs.getString("maNhanVien");
                    if (nv != null) maNV = nv;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            Boolean settledExistingInvoice = settleExistingUnpaidInvoice(conn, maBenhAn, maKH, maNV, hinhThuc);
            if (settledExistingInvoice != null) return settledExistingInvoice;
            Boolean billedNewMedicine = billNewMedicinesAfterPaidInvoice(conn, maBenhAn, maKH, maNV, hinhThuc);
            if (billedNewMedicine != null) return billedNewMedicine;
            long tienDieuTri = Math.max(0L, Math.round(calculateCareInvoiceTotal(conn, maBenhAn)));
            long tienThuoc = Math.max(0L, Math.round(calculateMedicineInvoiceTotal(conn, maBenhAn)));
            long subtotal = tienDieuTri + tienThuoc;
            if (subtotal <= 0) throw new SQLException("Bệnh án chưa có dịch vụ, vật tư hoặc thuốc để lập hóa đơn.");
            int points = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT ISNULL(diemTichLuy,0) FROM KhachHang WHERE maKhachHang=?")) {
                ps.setString(1, maKH);
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) points = rs.getInt(1); }
            }
            int memberPercent = membershipDiscount(points);
            long memberDiscount = Math.round(subtotal * memberPercent / 100.0);

            MucKhuyenMai selectedVoucher = (MucKhuyenMai) cboVoucher.getSelectedItem();
            String maKhuyenMai = selectedVoucher == null ? "" : selectedVoucher.maKhuyenMai;
            double voucherPercent = 0;
            String voucherName = "";
            if (!maKhuyenMai.isEmpty()) {
                String voucherSql = "SELECT tenKhuyenMai, giaTriGiam FROM KhuyenMai WHERE maKhuyenMai=? " +
                        "AND trangThai=1 AND ngayBatDau<=CAST(GETDATE() AS DATE) " +
                        "AND ngayKetThuc>=CAST(GETDATE() AS DATE)";
                try (PreparedStatement ps = conn.prepareStatement(voucherSql)) {
                    ps.setString(1, maKhuyenMai);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Voucher đã hết hạn hoặc không còn hiệu lực. Vui lòng chọn voucher khác.");
                        voucherName = rs.getString("tenKhuyenMai");
                        voucherPercent = Math.max(0, Math.min(100, rs.getDouble("giaTriGiam")));
                    }
                }
            }

            long afterMember = Math.max(0, subtotal - memberDiscount);
            long voucherDiscount = Math.round(afterMember * voucherPercent / 100.0);
            long memberDieuTri = subtotal == 0 ? 0 : Math.round((double) memberDiscount * tienDieuTri / subtotal);
            long memberThuoc = memberDiscount - memberDieuTri;
            long afterMemberDieuTri = Math.max(0, tienDieuTri - memberDieuTri);
            long afterMemberThuoc = Math.max(0, tienThuoc - memberThuoc);
            long afterMemberTotal = afterMemberDieuTri + afterMemberThuoc;
            long voucherDieuTri = afterMemberTotal == 0 ? 0 : Math.round((double) voucherDiscount * afterMemberDieuTri / afterMemberTotal);
            long voucherThuoc = voucherDiscount - voucherDieuTri;
            long amountDieuTri = Math.max(0, afterMemberDieuTri - voucherDieuTri);
            long amountThuoc = Math.max(0, afterMemberThuoc - voucherThuoc);
            boolean gopThuocVaoHoaDonDieuTri = tienDieuTri > 0 && tienThuoc > 0;
            if (gopThuocVaoHoaDonDieuTri) maHoaDonThuoc = maHoaDonDieuTri;
            long amount = amountDieuTri + amountThuoc;
            String paymentNote = "Thanh toán bệnh án " + maBenhAn + "; giảm hạng " + memberPercent + "% (-" + memberDiscount + " đ)";
            if (!voucherName.isEmpty()) paymentNote += "; voucher " + voucherName + " (-" + voucherDiscount + " đ)";
            if (txtNote.getText() != null && !txtNote.getText().trim().isEmpty()) paymentNote += "; " + txtNote.getText().trim();

            String maKhuyenMaiDieuTri = maKhuyenMai;
            String maKhuyenMaiThuoc = maKhuyenMai;
            if (tienDieuTri > 0) {
                insertInvoice(conn,maHoaDonDieuTri,maBenhAn,maKH,maNV,maKhuyenMaiDieuTri,
                        "Hóa đơn khám chữa bệnh",gopThuocVaoHoaDonDieuTri ? subtotal : tienDieuTri,
                        gopThuocVaoHoaDonDieuTri ? memberDiscount : memberDieuTri,
                        gopThuocVaoHoaDonDieuTri ? voucherDiscount : voucherDieuTri,
                        gopThuocVaoHoaDonDieuTri ? amount : amountDieuTri);
            }

            if (tienThuoc > 0 && tienDieuTri == 0) {
                insertInvoice(conn,maHoaDonThuoc,maBenhAn,maKH,maNV,maKhuyenMaiThuoc,
                        "Hóa đơn thuốc",tienThuoc,memberThuoc,voucherThuoc,amountThuoc);
            }
            if (tienThuoc > 0) {
                try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ChiTietHoaDonThuoc (maHoaDon, maThuoc, soLuong, donGiaBan, donGiaNhap) " +
                    "SELECT ?, d.maThuoc, SUM(d.soLuong), t.GiaBan, t.GiaNhap " +
                    "FROM DonThuoc d JOIN THUOC t ON d.maThuoc=t.MaThuoc " +
                    "WHERE d.maBenhAn=? GROUP BY d.maThuoc, t.GiaBan, t.GiaNhap")) {
                    ps.setString(1, maHoaDonThuoc); ps.setString(2, maBenhAn); ps.executeUpdate();
                }
            }

            if (tienDieuTri > 0) {
                try(PreparedStatement ps=conn.prepareStatement(
                    "INSERT INTO ChiTietHoaDonDichVu(maHoaDon,maDichVu,soLuong,donGia) "+
                    "SELECT ?,c.maDichVu,SUM(c.soLuong),d.donGia FROM ChiTietChiDinh c JOIN DichVu d ON d.maDichVu=c.maDichVu "+
                    "WHERE c.maBenhAn=? GROUP BY c.maDichVu,d.donGia")) {
                    ps.setString(1,maHoaDonDieuTri);ps.setString(2,maBenhAn);ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO ChiTietHoaDon (maHoaDon,maDichVu,maVatTu,soLuong,donGia) " +
                    "SELECT ?,c.maDichVu,u.maVatTu,SUM(u.soLuong)," +
                    "SUM(u.donGia*u.soLuong)/NULLIF(SUM(u.soLuong),0) " +
                    "FROM ChiTietChiDinhVatTu u JOIN ChiTietChiDinh c ON c.maChiDinh=u.maChiDinh " +
                    "WHERE c.maBenhAn=? GROUP BY c.maDichVu,u.maVatTu")) {
                    ps.setString(1,maHoaDonDieuTri); ps.setString(2,maBenhAn); ps.executeUpdate();
                }
                applyIndicationMaterialStock(conn,maBenhAn,maHoaDonDieuTri);
            }
            if ("Chuyển khoản".equalsIgnoreCase(hinhThuc) && !showTransferQr(amount, tienDieuTri > 0 ? maHoaDonDieuTri : maHoaDonThuoc)) {
                conn.rollback(); conn.setAutoCommit(true); return false;
            }
            if(tienDieuTri>0) insertPayment(conn,maHoaDonDieuTri,maKH,maNV,hinhThuc,
                    gopThuocVaoHoaDonDieuTri ? amount : amountDieuTri,paymentNote);
            if(tienThuoc>0 && tienDieuTri==0) insertPayment(conn,maHoaDonThuoc,maKH,maNV,hinhThuc,amountThuoc,paymentNote);
            conn.commit(); conn.setAutoCommit(true);
            hoaDonMoiNhat.clear();
            if(tienDieuTri>0) hoaDonMoiNhat.add(maHoaDonDieuTri);
            if(tienThuoc>0 && tienDieuTri==0) hoaDonMoiNhat.add(maHoaDonThuoc);

            if(tienDieuTri>0) NhatKyKiemToan.event("CREATE", "Hóa đơn điều trị " + maHoaDonDieuTri + " cho bệnh án " + maBenhAn);
            if(tienThuoc>0 && tienDieuTri==0) NhatKyKiemToan.event("CREATE", "Hóa đơn thuốc " + maHoaDonThuoc + " cho bệnh án " + maBenhAn);
            JOptionPane.showMessageDialog(this, String.format("Đã lập hóa đơn và ghi nhận thanh toán.\nHóa đơn điều trị: %,.0f đ\nHóa đơn thuốc: %,.0f đ\nTổng tiền: %,.0f đ\nGiảm hạng: %,.0f đ\nGiảm voucher: %,.0f đ\nCộng điểm dự kiến: %d điểm",
                    (double)tienDieuTri,(double)tienThuoc,
                    (double) subtotal, (double) memberDiscount, (double) voucherDiscount, (int) (subtotal / 50000)));

            clearForm();
            loadInvoiceDataFromDatabase();
            loadPatientMedicalRecords();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi lưu hóa đơn vào CSDL: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Gộp thuốc mới kê vào hóa đơn điều trị còn nợ, tránh lập lại các dịch vụ đã ghi hóa đơn. */
    private Boolean settleExistingUnpaidInvoice(Connection conn, String maBenhAn, String maKH,
            String maNV, String hinhThuc) throws SQLException {
        String invoiceId = null;
        long oldTotal = 0;
        long alreadyPaid = 0;
        String findInvoice = "SELECT TOP 1 h.maHoaDon,h.tongThanhToan,h.loaiHoaDon,h.ngayLap,ISNULL(SUM(p.daThanhToan),0) daThu " +
                "FROM HoaDon h LEFT JOIN PhieuThanhToan p ON p.maHoaDon=h.maHoaDon " +
                "WHERE h.maBenhAn=? GROUP BY h.maHoaDon,h.tongThanhToan,h.loaiHoaDon,h.ngayLap " +
                "HAVING ISNULL(SUM(p.daThanhToan),0)<h.tongThanhToan " +
                "ORDER BY CASE WHEN h.loaiHoaDon=N'Hóa đơn thuốc' THEN 1 ELSE 0 END,h.ngayLap DESC";
        try (PreparedStatement ps=conn.prepareStatement(findInvoice)) {
            ps.setString(1,maBenhAn);
            try(ResultSet rs=ps.executeQuery()) {
                if(!rs.next()) return null;
                invoiceId=rs.getString("maHoaDon");
                oldTotal=rs.getLong("tongThanhToan");
                alreadyPaid=rs.getLong("daThu");
            }
        }

        List<Object[]> pendingMedicines=new ArrayList<>();
        long addedMedicineTotal=0;
        String pendingSql="SELECT d.maThuoc,t.TenThuoc,t.GiaBan,t.GiaNhap,"+
                "SUM(CAST(d.soLuong AS INT))-ISNULL((SELECT SUM(i.soLuong) FROM ChiTietHoaDonThuoc i " +
                "JOIN HoaDon oldh ON oldh.maHoaDon=i.maHoaDon WHERE oldh.maBenhAn=d.maBenhAn AND i.maThuoc=d.maThuoc),0) soLuong " +
                "FROM DonThuoc d JOIN THUOC t ON t.MaThuoc=d.maThuoc WHERE d.maBenhAn=? " +
                "GROUP BY d.maBenhAn,d.maThuoc,t.TenThuoc,t.GiaBan,t.GiaNhap " +
                "HAVING SUM(CAST(d.soLuong AS INT))>ISNULL((SELECT SUM(i.soLuong) FROM ChiTietHoaDonThuoc i " +
                "JOIN HoaDon oldh ON oldh.maHoaDon=i.maHoaDon WHERE oldh.maBenhAn=d.maBenhAn AND i.maThuoc=d.maThuoc),0)";
        try(PreparedStatement ps=conn.prepareStatement(pendingSql)) {
            ps.setString(1,maBenhAn);
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    String medicineId=rs.getString("maThuoc");
                    int quantity=rs.getInt("soLuong");
                    long price=Math.round(rs.getDouble("GiaBan"));
                    long cost=Math.round(rs.getDouble("GiaNhap"));
                    pendingMedicines.add(new Object[]{medicineId,quantity,price,cost});
                    addedMedicineTotal+=quantity*price;
                }
            }
        }

        if(addedMedicineTotal>0) {
            try(PreparedStatement update=conn.prepareStatement("UPDATE HoaDon SET tongTienTruocGiam=tongTienTruocGiam+?,tongThanhToan=tongThanhToan+? WHERE maHoaDon=?")) {
                update.setLong(1,addedMedicineTotal); update.setLong(2,addedMedicineTotal); update.setString(3,invoiceId); update.executeUpdate();
            }
            try(PreparedStatement updateMedicine=conn.prepareStatement("UPDATE ChiTietHoaDonThuoc SET soLuong=soLuong+? WHERE maHoaDon=? AND maThuoc=?");
                    PreparedStatement insert=conn.prepareStatement("INSERT INTO ChiTietHoaDonThuoc(maHoaDon,maThuoc,soLuong,donGiaBan,donGiaNhap) VALUES(?,?,?,?,?)")) {
                for(Object[] item:pendingMedicines) {
                    updateMedicine.setInt(1,((Number)item[1]).intValue()); updateMedicine.setString(2,invoiceId); updateMedicine.setString(3,(String)item[0]);
                    if(updateMedicine.executeUpdate()==0) {
                        insert.setString(1,invoiceId); insert.setString(2,(String)item[0]); insert.setInt(3,((Number)item[1]).intValue());
                        insert.setLong(4,((Number)item[2]).longValue()); insert.setLong(5,((Number)item[3]).longValue()); insert.executeUpdate();
                    }
                }
            }
        }

        long paymentDue=Math.max(0,oldTotal+addedMedicineTotal-alreadyPaid);
        if(paymentDue<=0) throw new SQLException("Hóa đơn này đã được thanh toán đầy đủ.");
        if("Chuyển khoản".equalsIgnoreCase(hinhThuc) && !showTransferQr(paymentDue,invoiceId)) {
            conn.rollback(); conn.setAutoCommit(true); return false;
        }
        insertPayment(conn,invoiceId,maKH,maNV,hinhThuc,paymentDue,
                "Thanh toán hóa đơn còn nợ"+(addedMedicineTotal>0?" và thuốc mới kê":""));
        conn.commit(); conn.setAutoCommit(true);
        hoaDonMoiNhat.clear(); hoaDonMoiNhat.add(invoiceId);
        JOptionPane.showMessageDialog(this,"Đã cập nhật thuốc mới vào hóa đơn chưa thanh toán và ghi nhận " + String.format("%,d đ",paymentDue)+".","Thành công",JOptionPane.INFORMATION_MESSAGE);
        clearForm(); loadInvoiceDataFromDatabase(); loadPatientMedicalRecords();
        return true;
    }

    /** Tạo hóa đơn thuốc riêng cho thuốc kê ở đợt mới khi bệnh án đã có hóa đơn đã trả. */
    private Boolean billNewMedicinesAfterPaidInvoice(Connection conn, String maBenhAn, String maKH,
            String maNV, String hinhThuc) throws SQLException {
        String paidInvoiceSql = "SELECT COUNT(*) FROM HoaDon h WHERE h.maBenhAn=? AND h.loaiHoaDon<>N'Hóa đơn thuốc' AND h.tongThanhToan>0 " +
                "AND ISNULL((SELECT SUM(p.daThanhToan) FROM PhieuThanhToan p WHERE p.maHoaDon=h.maHoaDon),0)>=h.tongThanhToan";
        try (PreparedStatement ps=conn.prepareStatement(paidInvoiceSql)) {
            ps.setString(1,maBenhAn);
            try (ResultSet rs=ps.executeQuery()) { if (!rs.next() || rs.getInt(1)==0) return null; }
        }

        List<Object[]> pending = new ArrayList<>();
        long subtotal=0;
        String pendingSql="SELECT d.maThuoc,t.TenThuoc,t.GiaBan,t.GiaNhap,"+
                "SUM(d.soLuong)-ISNULL((SELECT SUM(i.soLuong) FROM ChiTietHoaDonThuoc i JOIN HoaDon oldh ON oldh.maHoaDon=i.maHoaDon " +
                "WHERE oldh.maBenhAn=d.maBenhAn AND i.maThuoc=d.maThuoc),0) soLuong " +
                "FROM DonThuoc d JOIN THUOC t ON t.MaThuoc=d.maThuoc WHERE d.maBenhAn=? " +
                "GROUP BY d.maBenhAn,d.maThuoc,t.TenThuoc,t.GiaBan,t.GiaNhap " +
                "HAVING SUM(d.soLuong)>ISNULL((SELECT SUM(i.soLuong) FROM ChiTietHoaDonThuoc i JOIN HoaDon oldh ON oldh.maHoaDon=i.maHoaDon " +
                "WHERE oldh.maBenhAn=d.maBenhAn AND i.maThuoc=d.maThuoc),0)";
        try (PreparedStatement ps=conn.prepareStatement(pendingSql)) {
            ps.setString(1,maBenhAn);
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    int quantity=rs.getInt("soLuong");
                    long price=Math.round(rs.getDouble("GiaBan"));
                    pending.add(new Object[]{rs.getString("maThuoc"),quantity,price,Math.round(rs.getDouble("GiaNhap"))});
                    subtotal+=quantity*price;
                }
            }
        }
        if (pending.isEmpty()) {
            conn.rollback();
            conn.setAutoCommit(true);
            JOptionPane.showMessageDialog(this, "Phí khám đã được thanh toán và không còn thuốc mới cần lập hóa đơn.", "Không có khoản cần thu", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }

        int points=0;
        try(PreparedStatement ps=conn.prepareStatement("SELECT ISNULL(diemTichLuy,0) FROM KhachHang WHERE maKhachHang=?")) {
            ps.setString(1,maKH); try(ResultSet rs=ps.executeQuery()){if(rs.next())points=rs.getInt(1);}
        }
        int memberPercent=membershipDiscount(points);
        long memberDiscount=Math.round(subtotal*memberPercent/100.0);
        MucKhuyenMai voucher=(MucKhuyenMai)cboVoucher.getSelectedItem();
        String voucherId=voucher==null?"":voucher.maKhuyenMai;
        String voucherName=""; double voucherPercent=0;
        if(!voucherId.isEmpty()) {
            try(PreparedStatement ps=conn.prepareStatement("SELECT tenKhuyenMai,giaTriGiam FROM KhuyenMai WHERE maKhuyenMai=? AND trangThai=1 AND ngayBatDau<=CAST(GETDATE() AS DATE) AND ngayKetThuc>=CAST(GETDATE() AS DATE)")) {
                ps.setString(1,voucherId); try(ResultSet rs=ps.executeQuery()) {
                    if(!rs.next())throw new SQLException("Voucher đã hết hạn hoặc không còn hiệu lực.");
                    voucherName=rs.getString("tenKhuyenMai");voucherPercent=Math.max(0,Math.min(100,rs.getDouble("giaTriGiam")));
                }
            }
        }
        long voucherDiscount=Math.round(Math.max(0,subtotal-memberDiscount)*voucherPercent/100.0);
        long amount=Math.max(0,subtotal-memberDiscount-voucherDiscount);
        String invoiceId="HDT"+System.currentTimeMillis();
        insertInvoice(conn,invoiceId,maBenhAn,maKH,maNV,voucherId,"Hóa đơn thuốc",subtotal,memberDiscount,voucherDiscount,amount);
        try(PreparedStatement ps=conn.prepareStatement("INSERT INTO ChiTietHoaDonThuoc(maHoaDon,maThuoc,soLuong,donGiaBan,donGiaNhap) VALUES(?,?,?,?,?)")) {
            for(Object[] item:pending) {
                ps.setString(1,invoiceId);ps.setString(2,(String)item[0]);ps.setInt(3,((Number)item[1]).intValue());ps.setLong(4,((Number)item[2]).longValue());ps.setLong(5,((Number)item[3]).longValue());ps.addBatch();
            }
            ps.executeBatch();
        }
        String note="Thanh toán thuốc kê ở đợt điều trị mới";
        if(memberDiscount>0)note+="; giảm hạng "+memberPercent+"% (-"+memberDiscount+" đ)";
        if(!voucherName.isEmpty())note+="; voucher "+voucherName+" (-"+voucherDiscount+" đ)";
        if("Chuyển khoản".equalsIgnoreCase(hinhThuc)&&!showTransferQr(amount,invoiceId)){conn.rollback();conn.setAutoCommit(true);return false;}
        insertPayment(conn,invoiceId,maKH,maNV,hinhThuc,amount,note);
        conn.commit();conn.setAutoCommit(true);
        hoaDonMoiNhat.clear();hoaDonMoiNhat.add(invoiceId);
        NhatKyKiemToan.event("CREATE","Hóa đơn thuốc "+invoiceId+" cho bệnh án "+maBenhAn);
        JOptionPane.showMessageDialog(this,"Đã lập hóa đơn thuốc mới và ghi nhận thanh toán: "+String.format("%,d đ",amount),"Thành công",JOptionPane.INFORMATION_MESSAGE);
        clearForm();loadInvoiceDataFromDatabase();loadPatientMedicalRecords();
        return true;
    }

    private void insertInvoice(Connection conn,String maHoaDon,String maBenhAn,String maKH,String maNV,
            String maKhuyenMai,String loai,long subtotal,long memberDiscount,long voucherDiscount,long amount) throws SQLException {
        try(PreparedStatement ps=conn.prepareStatement("INSERT INTO HoaDon " +
                "(maHoaDon,maBenhAn,maKhachHang,maNhanVien,maKhuyenMai,ngayLap,loaiHoaDon,tongTienTruocGiam,"+
                "giamHangThanhVien,giamKhuyenMai,tongThanhToan) VALUES(?,?,?,?,?,GETDATE(),?,?,?,?,?)")) {
            ps.setString(1,maHoaDon); ps.setString(2,maBenhAn); ps.setString(3,maKH); ps.setString(4,maNV);
            if(maKhuyenMai==null||maKhuyenMai.isEmpty()) ps.setNull(5,Types.VARCHAR); else ps.setString(5,maKhuyenMai);
            ps.setString(6,loai); ps.setLong(7,subtotal); ps.setLong(8,memberDiscount); ps.setLong(9,voucherDiscount); ps.setLong(10,amount);
            ps.executeUpdate();
        }
    }

    private void insertPayment(Connection conn,String maHoaDon,String maKH,String maNV,String method,long amount,String paymentNote) throws SQLException {
        try(PreparedStatement ps=conn.prepareStatement("INSERT INTO PhieuThanhToan " +
                "(maPhieu,maHoaDon,maKhachHang,maNhanVien,ngayThanhToan,hinhThucThanhToan,daThanhToan,soTienConLai,ghiChu) " +
                "VALUES(?,?,?,?,GETDATE(),?,?,0,?)")) {
            String maPhieu="PT"+System.currentTimeMillis()+(maHoaDon.startsWith("HDT")?"T":"K");
            ps.setString(1,maPhieu); ps.setString(2,maHoaDon); ps.setString(3,maKH); ps.setString(4,maNV);
            ps.setString(5,method); ps.setLong(6,amount); ps.setString(7,paymentNote); ps.executeUpdate();
        }
    }


    private double calculateInvoiceTotal(Connection conn, String maBenhAn, String maHoaDon) throws SQLException {
        String sql = "SELECT ISNULL((SELECT SUM(d.donGia*c.soLuong) FROM ChiTietChiDinh c JOIN DichVu d ON c.maDichVu=d.maDichVu WHERE c.maBenhAn=?),0) " +
                "+ ISNULL((SELECT SUM(ct.donGia*ct.soLuong) FROM ChiTietHoaDon ct WHERE ct.maHoaDon=? AND ct.maVatTu IS NOT NULL),0) " +
                "+ ISNULL((SELECT SUM(u.donGia*u.soLuong) FROM ChiTietChiDinhVatTu u JOIN ChiTietChiDinh c ON c.maChiDinh=u.maChiDinh WHERE c.maBenhAn=?),0) " +
                "+ ISNULL((SELECT SUM(CAST(dt.soLuong AS DECIMAL(18,2))*t.GiaBan) FROM DonThuoc dt JOIN THUOC t ON dt.maThuoc=t.MaThuoc WHERE dt.maBenhAn=?),0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maBenhAn); ps.setString(2, maHoaDon); ps.setString(3, maBenhAn); ps.setString(4,maBenhAn);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getDouble(1) : 0d; }
        }
    }

    private boolean hasPaidCareInvoice(Connection conn, String maBenhAn) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM HoaDon h WHERE h.maBenhAn=? " +
                "AND h.loaiHoaDon<>N'Hóa đơn thuốc' AND h.tongThanhToan>0 " +
                "AND ISNULL((SELECT SUM(p.daThanhToan) FROM PhieuThanhToan p WHERE p.maHoaDon=h.maHoaDon),0)>=h.tongThanhToan) " +
                "THEN 1 ELSE 0 END";
        try (PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1,maBenhAn);
            try (ResultSet rs=ps.executeQuery()) { return rs.next() && rs.getBoolean(1); }
        }
    }

    private double calculatePendingMedicineTotal(Connection conn, String maBenhAn) throws SQLException {
        String sql = "SELECT ISNULL(SUM((d.tongSoLuong-ISNULL(i.soLuongDaLap,0))*t.GiaBan),0) " +
                "FROM (SELECT maBenhAn,maThuoc,SUM(soLuong) tongSoLuong FROM DonThuoc WHERE maBenhAn=? GROUP BY maBenhAn,maThuoc) d " +
                "JOIN THUOC t ON t.MaThuoc=d.maThuoc " +
                "OUTER APPLY (SELECT SUM(i.soLuong) soLuongDaLap FROM ChiTietHoaDonThuoc i JOIN HoaDon h ON h.maHoaDon=i.maHoaDon " +
                "WHERE h.maBenhAn=d.maBenhAn AND i.maThuoc=d.maThuoc) i " +
                "WHERE d.tongSoLuong>ISNULL(i.soLuongDaLap,0)";
        try (PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1,maBenhAn);
            try (ResultSet rs=ps.executeQuery()) { return rs.next() ? rs.getDouble(1) : 0d; }
        }
    }

    private double calculateCareInvoiceTotal(Connection conn,String maBenhAn) throws SQLException {
        String sql="SELECT ISNULL((SELECT SUM(d.donGia*c.soLuong) FROM ChiTietChiDinh c JOIN DichVu d ON d.maDichVu=c.maDichVu WHERE c.maBenhAn=?),0) "+
                "+ ISNULL((SELECT SUM(u.donGia*u.soLuong) FROM ChiTietChiDinhVatTu u JOIN ChiTietChiDinh c ON c.maChiDinh=u.maChiDinh WHERE c.maBenhAn=?),0)";
        try(PreparedStatement p=conn.prepareStatement(sql)) { p.setString(1,maBenhAn);p.setString(2,maBenhAn);try(ResultSet r=p.executeQuery()){return r.next()?r.getDouble(1):0d;} }
    }

    private double calculateMedicineInvoiceTotal(Connection conn,String maBenhAn) throws SQLException {
        String sql="SELECT ISNULL(SUM(CAST(d.soLuong AS DECIMAL(18,2))*t.GiaBan),0) FROM DonThuoc d JOIN THUOC t ON t.MaThuoc=d.maThuoc WHERE d.maBenhAn=?";
        try(PreparedStatement p=conn.prepareStatement(sql)) { p.setString(1,maBenhAn);try(ResultSet r=p.executeQuery()){return r.next()?r.getDouble(1):0d;} }
    }

    private void applyIndicationMaterialStock(Connection conn,String maBenhAn,String maHoaDon) throws SQLException {
        String sql="SELECT u.maVatTu,SUM(u.soLuong) soLuong FROM ChiTietChiDinhVatTu u " +
                "JOIN ChiTietChiDinh c ON c.maChiDinh=u.maChiDinh WHERE c.maBenhAn=? GROUP BY u.maVatTu";
        try(PreparedStatement q=conn.prepareStatement(sql)) {
            q.setString(1,maBenhAn);
            try(ResultSet r=q.executeQuery();PreparedStatement update=conn.prepareStatement(
                    "UPDATE VatTu SET soLuongTon=soLuongTon-? WHERE maVatTu=? AND soLuongTon>=?")) {
                try(PreparedStatement export=conn.prepareStatement(
                        "INSERT INTO PhieuXuatVatTu(maHoaDon,maVatTu,soLuong) VALUES(?,?,?)")) {
                while(r.next()) {
                    int qty=r.getInt("soLuong"); update.setInt(1,qty); update.setString(2,r.getString("maVatTu")); update.setInt(3,qty);
                    if(update.executeUpdate()!=1) throw new SQLException("Không đủ tồn vật tư "+r.getString("maVatTu")+" để lập hóa đơn.");
                    export.setString(1,maHoaDon);export.setString(2,r.getString("maVatTu"));export.setInt(3,qty);export.addBatch();
                }
                export.executeBatch();
                }
            }
        }
    }

    private boolean showTransferQr(double amount, String maHoaDon) {
        String payload = buildVietQrPayload((long)Math.ceil(amount), maHoaDon);
        byte[] png = DieuKhienMaQR.generateQrCodeBytes(payload);
        if (png == null) {
            JOptionPane.showMessageDialog(this, "Không thể tạo mã QR chuyển khoản.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        JLabel qr = new JLabel(new ImageIcon(png));
        qr.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel details = new JPanel(); details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(new JLabel("BIDV • 8822902096"));
        details.add(new JLabel("NGUYEN MINH SY LUAN"));
        details.add(new JLabel(String.format(java.util.Locale.forLanguageTag("vi-VN"), "Số tiền: %,.0f đ", amount)));
        details.add(new JLabel("Nội dung: " + maHoaDon));
        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.add(qr, BorderLayout.CENTER); body.add(details, BorderLayout.SOUTH);
        return JOptionPane.showConfirmDialog(this, body, "Quét QR và xác nhận đã nhận chuyển khoản", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private String buildVietQrPayload(long amount, String note) {
        String merchantInfo = tlv("00", "A000000727") + tlv("01", "970418") + tlv("02", "8822902096");
        String additional = tlv("08", note.length() > 25 ? note.substring(0, 25) : note);
        String payload = tlv("00", "01") + tlv("01", "12") + tlv("26", merchantInfo) +
                tlv("52", "0000") + tlv("53", "704") + tlv("54", String.valueOf(amount)) +
                tlv("58", "VN") + tlv("59", "NGUYEN MINH SY LUAN") + tlv("60", "HO CHI MINH") +
                tlv("62", additional) + "6304";
        return payload + String.format("%04X", crc16(payload));
    }

    private String tlv(String tag, String value) {
        int length = value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
        return tag + String.format("%02d", length) + value;
    }

    private int crc16(String value) {
        int crc = 0xFFFF;
        for (byte b : value.getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x1021 : crc << 1;
        }
        return crc & 0xFFFF;
    }

    private void exportSelectedInvoice() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn trong danh sách.", "In hóa đơn PDF", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        exportSavedInvoice(String.valueOf(tableModel.getValueAt(modelRow, 0)));
    }

    private void exportSavedInvoice(String maHoaDon) {
        if (maHoaDon == null || maHoaDon.trim().isEmpty()) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu hóa đơn PDF");
        chooser.setSelectedFile(new File("HoaDon_" + maHoaDon + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
            String sql = "SELECT h.maHoaDon, h.maBenhAn, h.ngayLap, k.tenKH, h.loaiHoaDon, " +
                "CASE WHEN h.tongTienTruocGiam > 0 THEN h.tongTienTruocGiam ELSE " +
                "ISNULL((SELECT SUM(d.donGia*c.soLuong) FROM ChiTietChiDinh c JOIN DichVu d ON c.maDichVu=d.maDichVu WHERE c.maBenhAn=h.maBenhAn),0) " +
                "+ ISNULL((SELECT SUM(ct.donGia*ct.soLuong) FROM ChiTietHoaDon ct WHERE ct.maHoaDon=h.maHoaDon AND ct.maVatTu IS NOT NULL),0) " +
                "+ ISNULL((SELECT SUM(CAST(dt.soLuong AS DECIMAL(18,2))*t.GiaBan) FROM DonThuoc dt JOIN THUOC t ON dt.maThuoc=t.MaThuoc WHERE dt.maBenhAn=h.maBenhAn),0) END tongTien, " +
                "h.giamHangThanhVien, h.giamKhuyenMai, h.tongThanhToan, km.tenKhuyenMai, " +
                "(SELECT TOP 1 p.hinhThucThanhToan FROM PhieuThanhToan p WHERE p.maHoaDon=h.maHoaDon ORDER BY p.ngayThanhToan DESC) hinhThucThanhToan " +
                "FROM HoaDon h LEFT JOIN KhachHang k ON h.maKhachHang=k.maKhachHang " +
                "LEFT JOIN KhuyenMai km ON h.maKhuyenMai=km.maKhuyenMai WHERE h.maHoaDon=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            int gross;
            int discount;
            int total;
            String voucherName;
            String dateText;
            String customer;
            String method;
            String invoiceType;
            String maBenhAn;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy hóa đơn " + maHoaDon);
                gross = (int) Math.round(rs.getDouble("tongTien"));
                discount = (int) Math.round(rs.getDouble("giamHangThanhVien") + rs.getDouble("giamKhuyenMai"));
                total = rs.getDouble("tongThanhToan") > 0 || gross == discount
                        ? (int) Math.round(rs.getDouble("tongThanhToan")) : gross;
                voucherName = rs.getString("tenKhuyenMai");
                java.sql.Date date = rs.getDate("ngayLap");
                dateText = date == null ? "" : date.toLocalDate().toString();
                customer = rs.getString("tenKH");
                method = rs.getString("hinhThucThanhToan");
                invoiceType = rs.getString("loaiHoaDon");
                maBenhAn = rs.getString("maBenhAn");
            }
            String promoText = "Giảm hạng thành viên" + (voucherName == null ? "" : " + " + voucherName);
            List<Object[]> details=loadInvoiceLines(conn,maHoaDon,maBenhAn,invoiceType);
            DichVuBaoCao.exportInvoice(file, maHoaDon, dateText,
                    customer == null ? "Khách lẻ" : customer,
                    invoiceType == null ? "Hóa đơn phòng khám" : invoiceType, details, gross, promoText, discount, total,
                    method == null ? "Chưa thanh toán" : method, "Nhân viên phòng khám");
            JOptionPane.showMessageDialog(this, "Đã xuất hóa đơn PDF:\n" + file.getAbsolutePath(), "In hóa đơn PDF", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xuất hóa đơn PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<Object[]> loadInvoiceLines(Connection conn,String maHoaDon,String maBenhAn,String invoiceType) throws SQLException {
        List<Object[]> lines=new ArrayList<>();
        if("Hóa đơn thuốc".equalsIgnoreCase(invoiceType)) {
            String sql="SELECT t.TenThuoc,i.soLuong,COALESCE(t.QuyCachDongGoi,N'') donVi,i.donGiaBan " +
                    "FROM ChiTietHoaDonThuoc i JOIN THUOC t ON t.MaThuoc=i.maThuoc WHERE i.maHoaDon=? ORDER BY t.TenThuoc";
            try(PreparedStatement p=conn.prepareStatement(sql)) { p.setString(1,maHoaDon);try(ResultSet r=p.executeQuery()) { while(r.next()) {
                double price=r.getDouble("donGiaBan");int qty=r.getInt("soLuong");lines.add(new Object[]{r.getString("TenThuoc"),qty,r.getString("donVi"),price,price*qty});
            } } }
        } else {
            String services="SELECT d.tenDichVu,i.soLuong,d.donViTinh,i.donGia FROM ChiTietHoaDonDichVu i JOIN DichVu d ON d.maDichVu=i.maDichVu WHERE i.maHoaDon=? ORDER BY d.tenDichVu";
            int serviceCount=0;
            try(PreparedStatement p=conn.prepareStatement(services)) { p.setString(1,maHoaDon);try(ResultSet r=p.executeQuery()) { while(r.next()) {
                double price=r.getDouble("donGia");int qty=r.getInt("soLuong");lines.add(new Object[]{r.getString("tenDichVu"),qty,r.getString("donViTinh"),price,price*qty});
                serviceCount++;
            } } }
            if(serviceCount==0) {
                String fallback="SELECT d.tenDichVu,c.soLuong,d.donViTinh,d.donGia FROM ChiTietChiDinh c JOIN DichVu d ON d.maDichVu=c.maDichVu WHERE c.maBenhAn=? ORDER BY c.maChiDinh";
                try(PreparedStatement p=conn.prepareStatement(fallback)) { p.setString(1,maBenhAn);try(ResultSet r=p.executeQuery()) { while(r.next()) {
                    double price=r.getDouble("donGia");int qty=r.getInt("soLuong");lines.add(new Object[]{r.getString("tenDichVu"),qty,r.getString("donViTinh"),price,price*qty});
                } } }
            }
            String supplies="SELECT v.tenVatTu,c.soLuong,v.donViTinh,c.donGia FROM ChiTietHoaDon c JOIN VatTu v ON v.maVatTu=c.maVatTu WHERE c.maHoaDon=? ORDER BY v.tenVatTu";
            try(PreparedStatement p=conn.prepareStatement(supplies)) { p.setString(1,maHoaDon);try(ResultSet r=p.executeQuery()) { while(r.next()) {
                double price=r.getDouble("donGia");int qty=r.getInt("soLuong");lines.add(new Object[]{"Vật tư: "+r.getString("tenVatTu"),qty,r.getString("donViTinh"),price,price*qty});
            } } }
            String medicines="SELECT t.TenThuoc,i.soLuong,COALESCE(t.QuyCachDongGoi,N'') donVi,i.donGiaBan " +
                    "FROM ChiTietHoaDonThuoc i JOIN THUOC t ON t.MaThuoc=i.maThuoc WHERE i.maHoaDon=? ORDER BY t.TenThuoc";
            try(PreparedStatement p=conn.prepareStatement(medicines)) { p.setString(1,maHoaDon);try(ResultSet r=p.executeQuery()) { while(r.next()) {
                double price=r.getDouble("donGiaBan");int qty=r.getInt("soLuong");lines.add(new Object[]{"Thuốc: "+r.getString("TenThuoc"),qty,r.getString("donVi"),price,price*qty});
            } } }
        }
        return lines;
    }

    private void clearForm() {
        if (cboChonBenhAn != null && cboChonBenhAn.getItemCount() > 0) {
            cboChonBenhAn.setSelectedIndex(0);
        }
        if (txtCustomerName != null) txtCustomerName.setText("");
        if (txtPhone != null) txtPhone.setText("");
        if (txtNote != null) txtNote.setText("");
        if (serviceTableModel != null) {
            serviceTableModel.setRowCount(0);
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(48); // Tăng chiều cao dòng bảng cho cân đối, dễ nhìn
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(TEXT_DARK);
        table.setGridColor(new Color(235, 240, 248));
        table.setSelectionBackground(new Color(232, 242, 255));
        table.setSelectionForeground(TEXT_DARK);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(new Color(38, 56, 101));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 48)); // Tăng chiều cao header bảng
        header.setOpaque(true);
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
                lbl.setForeground(Color.WHITE);
                lbl.setBackground(new Color(38, 56, 101));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(75, 91, 130)));
                return lbl;
            }
        });
    }
}
