package views;

import models.dao.CauTruyVanTimKiemDAO;
import sql.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.regex.Pattern;

public class ManHinhTraCuuKhuyenMai extends JPanel {

    private static final Color BLUE_PRIMARY = new Color(11, 95, 204);
    private static final Color BG_CANVAS = new Color(243, 248, 253);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 29, 69);
    private static final Color BORDER_LIGHT = new Color(224, 233, 243);
    private static final Color MUTED = new Color(91, 112, 145);
    private static final Color GREEN = new Color(22, 163, 74);

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private TableRowSorter<DefaultTableModel> rowSorter;

    private JLabel lblTotal;
    private JLabel lblActiveToday;
    private JLabel lblResultCount;

    private JComboBox<String> cboDateFilter;
    private JSpinner spFromDate;
    private JSpinner spToDate;

    private JToggleButton statusAllButton;

    private JPanel detailContent;
    private JPanel detailHost;
    private JPanel detailPlaceholder;
    private JScrollPane detailScroll;
    private Timer detailAnimation;

    private JLabel lblDetailHint;
    private JLabel lblDetailName;
    private JLabel lblDetailDiscount;
    private JLabel lblDetailStart;
    private JLabel lblDetailEnd;
    private JLabel lblDetailId;
    private JLabel lblDetailStatus;

    private String selectedStatus = "Tất cả";
    private String selectedPromotionId;

    public ManHinhTraCuuKhuyenMai() {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topContainer = new JPanel();
        topContainer.setOpaque(false);
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));

        topContainer.add(createHeaderPanel());
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(createDashboardPanel());
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(createFilterPanel());

        add(topContainer, BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadPromotions();
    }

    private ImageIcon loadImage(String fileName, int width, int height) {
        java.net.URL imageUrl = getClass().getResource("/img/" + fileName);
        if (imageUrl == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(imageUrl);
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private JLabel createImageLabel(String fileName, int width, int height) {
        JLabel label = new JLabel();
        ImageIcon icon = loadImage(fileName, width, height);
        if (icon != null) {
            label.setIcon(icon);
        }
        label.setPreferredSize(new Dimension(width, height));
        label.setMinimumSize(new Dimension(width, height));
        label.setMaximumSize(new Dimension(width, height));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(255, 232, 243),
                        getWidth(), 0, new Color(219, 234, 254));

                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout(15, 0));
        headerPanel.setBorder(new EmptyBorder(13, 18, 13, 18));
        headerPanel.setPreferredSize(new Dimension(0, 88));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 13, 0));
        leftPanel.setOpaque(false);

        JLabel logoLabel = createImageLabel("logo5.png", 50, 50);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Tra Cứu Chương Trình Khuyến Mãi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_DARK);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));

        leftPanel.add(logoLabel);
        leftPanel.add(titleBox);
        headerPanel.add(leftPanel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        searchPanel.setOpaque(false);

        txtSearch = new JTextField(17);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSearch.setPreferredSize(new Dimension(190, 35));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(4, 9, 4, 9)));

        JButton btnSearch = createButton("Tra cứu", BLUE_PRIMARY, new Color(9, 76, 166), 88);
        btnSearch.addActionListener(e -> applyFilters());

        JButton btnRefresh = createButton("Tải lại", new Color(74, 88, 105), new Color(54, 65, 78), 88);
        btnRefresh.addActionListener(e -> resetPage());

        txtSearch.addActionListener(e -> applyFilters());

        JLabel searchLabel = new JLabel("Tìm kiếm:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchLabel.setForeground(TEXT_DARK);

        searchPanel.add(searchLabel);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        headerPanel.add(searchPanel, BorderLayout.EAST);
        return headerPanel;
    }

    private void resetPage() {
        txtSearch.setText("");

        selectedStatus = "Tất cả";
        if (statusAllButton != null) {
            statusAllButton.setSelected(true);
        }

        if (cboDateFilter != null) {
            cboDateFilter.setSelectedIndex(0);
        }

        table.clearSelection();
        resetDetailPanel();
        loadPromotions();
    }

    private void resetDetailPanel() {
        selectedPromotionId = null;

        if (detailAnimation != null && detailAnimation.isRunning()) {
            detailAnimation.stop();
        }

        lblDetailHint.setText("Chọn một chương trình trong bảng để xem chi tiết");

        detailHost.removeAll();
        detailHost.add(detailPlaceholder, BorderLayout.CENTER);
        detailHost.revalidate();
        detailHost.repaint();
    }

    private void restoreSelectionAfterReload() {
        if (selectedPromotionId == null) {
            return;
        }

        for (int viewRow = 0; viewRow < table.getRowCount(); viewRow++) {
            int modelRow = table.convertRowIndexToModel(viewRow);
            if (selectedPromotionId.equals(String.valueOf(tableModel.getValueAt(modelRow, 0)))) {
                table.setRowSelectionInterval(viewRow, viewRow);
                showPromotionDetail(modelRow);
                return;
            }
        }

        resetDetailPanel();
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setOpaque(false);

        lblTotal = new JLabel("0");
        lblActiveToday = new JLabel("0");

        panel.add(createStatCard(
                "Chương trình tìm thấy",
                lblTotal,
                "Theo từ khóa và bộ lọc hiện tại",
                "ok.png",
                new Color(232, 242, 255),
                BLUE_PRIMARY));

        panel.add(createStatCard(
                "Đang áp dụng hôm nay",
                lblActiveToday,
                "Trong thời gian hiệu lực hiện tại",
                "yes.png",
                new Color(230, 248, 238),
                GREEN));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            String description,
            String imageName,
            Color background,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(background);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel image = createImageLabel(imageName, 48, 48);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(MUTED);

        value.setFont(new Font("Segoe UI", Font.BOLD, 27));
        value.setForeground(accent);

        JLabel lblDescription = new JLabel(description);
        lblDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDescription.setForeground(MUTED);

        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(value);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(lblDescription);

        card.add(image, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JToggleButton createStatusFilterButton(String status) {
        final Color normalBg = Color.WHITE;
        final Color hoverBg = new Color(235, 243, 255);
        final Color selectedBg = BLUE_PRIMARY;
        final Color normalBorder = BORDER_LIGHT;
        final Color selectedBorder = BLUE_PRIMARY;
        final Color normalFg = MUTED;
        final Color selectedFg = Color.WHITE;

        JToggleButton button = new JToggleButton(status) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = normalBg;
                Color borderCol = normalBorder;
                Color textCol = normalFg;

                if (isSelected()) {
                    fill = selectedBg;
                    borderCol = selectedBorder;
                    textCol = selectedFg;
                } else if (hovered) {
                    fill = hoverBg;
                    borderCol = new Color(147, 197, 253);
                    textCol = BLUE_PRIMARY;
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                setForeground(textCol);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(normalFg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(new EmptyBorder(6, 11, 6, 11));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setSelected(status.equals("Tất cả"));

        return button;
    }

    private JPanel createFilterPanel() {
        JPanel outer = new JPanel(new BorderLayout(8, 7));
        outer.setOpaque(false);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        statusPanel.setOpaque(false);

        String[] statuses = {
                "Tất cả",
                "Đang áp dụng",
                "Sắp diễn ra",
                "Hết hạn",
                "Tạm ngưng"
        };

        ButtonGroup group = new ButtonGroup();

        for (String status : statuses) {
            JToggleButton button = createStatusFilterButton(status);
            if (status.equals("Tất cả")) {
                statusAllButton = button;
            }
            group.add(button);
            statusPanel.add(button);

            button.addActionListener(e -> {
                selectedStatus = status;
                applyFilters();
            });
        }

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        datePanel.setOpaque(false);

        cboDateFilter = new JComboBox<>(new String[]{
                "Tất cả thời gian",
                "Hôm nay",
                "Tuần này",
                "Tùy chọn từ - đến"
        });
        cboDateFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        spFromDate = createDateSpinner();
        spToDate = createDateSpinner();
        spFromDate.setPreferredSize(new Dimension(112, 29));
        spToDate.setPreferredSize(new Dimension(112, 29));

        JLabel fromLabel = new JLabel("Từ");
        JLabel toLabel = new JLabel("Đến");
        fromLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        toLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        datePanel.add(cboDateFilter);
        datePanel.add(fromLabel);
        datePanel.add(spFromDate);
        datePanel.add(toLabel);
        datePanel.add(spToDate);

        cboDateFilter.addActionListener(e -> {
            boolean custom = cboDateFilter.getSelectedIndex() == 3;
            spFromDate.setEnabled(custom);
            spToDate.setEnabled(custom);
            applyFilters();
        });

        spFromDate.addChangeListener(e -> applyFilters());
        spToDate.addChangeListener(e -> applyFilters());

        spFromDate.setEnabled(false);
        spToDate.setEnabled(false);

        outer.add(statusPanel, BorderLayout.WEST);
        outer.add(datePanel, BorderLayout.EAST);

        return outer;
    }

    private JSpinner createDateSpinner() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return spinner;
    }

    private JComponent createMainContent() {
        JPanel main = new JPanel(new BorderLayout(12, 0));
        main.setOpaque(false);

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(10, 10, 10, 10)));

        JPanel tableTitle = new JPanel(new BorderLayout());
        tableTitle.setOpaque(false);

        JLabel title = new JLabel("Danh sách kết quả tra cứu");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);

        lblResultCount = new JLabel("0 kết quả");
        lblResultCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblResultCount.setForeground(MUTED);

        tableTitle.add(title, BorderLayout.WEST);
        tableTitle.add(lblResultCount, BorderLayout.EAST);

        String[] columns = {
                "Mã KM",
                "Tên chương trình",
                "Mức giảm",
                "Ngày bắt đầu",
                "Ngày kết thúc",
                "Trạng thái"
        };

        tableModel = new DefaultTableModel(null, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new BoVeTrangThai());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    showPromotionDetail(modelRow);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel detailCard = createDetailPanel();

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                tableCard,
                detailCard);

        split.setResizeWeight(0.70);
        split.setDividerLocation(0.70);
        split.setDividerSize(7);
        split.setBorder(null);
        split.setOpaque(false);
        split.setContinuousLayout(true);

        main.add(split, BorderLayout.CENTER);
        return main;
    }

    private JPanel createDetailPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(13, 13, 13, 13)));
        card.setPreferredSize(new Dimension(325, 400));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("HỒ SƠ KHUYẾN MÃI");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(TEXT_DARK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDetailHint = new JLabel("Chọn một chương trình trong bảng để xem chi tiết");
        lblDetailHint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDetailHint.setForeground(MUTED);
        lblDetailHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(heading);
        top.add(Box.createVerticalStrut(6));
        top.add(lblDetailHint);

        detailPlaceholder = new JPanel();
        detailPlaceholder.setBackground(Color.WHITE);
        detailPlaceholder.setLayout(new BoxLayout(detailPlaceholder, BoxLayout.Y_AXIS));
        detailPlaceholder.add(Box.createVerticalGlue());

        JLabel largeLogo = createImageLabel("logo1.png", 175, 175);
        largeLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel placeholderText = new JLabel("Chưa có chương trình được chọn");
        placeholderText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        placeholderText.setForeground(MUTED);
        placeholderText.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailPlaceholder.add(largeLogo);
        detailPlaceholder.add(Box.createVerticalStrut(12));
        detailPlaceholder.add(placeholderText);
        detailPlaceholder.add(Box.createVerticalGlue());

        detailContent = new JPanel();
        detailContent.setOpaque(false);
        detailContent.setLayout(new BoxLayout(detailContent, BoxLayout.Y_AXIS));

        JPanel promoCard = createInnerCard();
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        badgeRow.setOpaque(false);

        JLabel badge = new JLabel("KM", SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setBackground(new Color(225, 240, 255));
        badge.setForeground(BLUE_PRIMARY);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 15));
        badge.setPreferredSize(new Dimension(43, 43));

        JPanel promoInfo = new JPanel();
        promoInfo.setOpaque(false);
        promoInfo.setLayout(new BoxLayout(promoInfo, BoxLayout.Y_AXIS));

        lblDetailName = new JLabel("Chưa chọn chương trình");
        lblDetailName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDetailName.setForeground(TEXT_DARK);

        lblDetailDiscount = new JLabel("Mức giảm: --");
        lblDetailDiscount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDetailDiscount.setForeground(MUTED);

        promoInfo.add(lblDetailName);
        promoInfo.add(Box.createVerticalStrut(4));
        promoInfo.add(lblDetailDiscount);

        badgeRow.add(badge);
        badgeRow.add(promoInfo);
        promoCard.add(badgeRow, BorderLayout.CENTER);

        JPanel scheduleCard = createInnerCard();
        scheduleCard.setLayout(new BoxLayout(scheduleCard, BoxLayout.Y_AXIS));

        JLabel scheduleTitle = sectionLabel("THỜI GIAN ÁP DỤNG");
        lblDetailStart = detailLabel("Ngày bắt đầu: --");
        lblDetailEnd = detailLabel("Ngày kết thúc: --");

        JPanel startRow = createImageTextRow("logo5.png", 25, 25, lblDetailStart);
        JPanel endRow = createImageTextRow("logo3.png", 25, 25, lblDetailEnd);

        scheduleCard.add(scheduleTitle);
        scheduleCard.add(Box.createVerticalStrut(10));
        scheduleCard.add(startRow);
        scheduleCard.add(Box.createVerticalStrut(9));
        scheduleCard.add(endRow);

        JPanel statusCard = createInnerCard();
        statusCard.setLayout(new BoxLayout(statusCard, BoxLayout.Y_AXIS));

        JLabel statusTitle = sectionLabel("TRẠNG THÁI CHƯƠNG TRÌNH");
        lblDetailStatus = detailLabel("--");

        statusCard.add(statusTitle);
        statusCard.add(Box.createVerticalStrut(9));
        statusCard.add(lblDetailStatus);

        lblDetailId = detailLabel("Mã khuyến mãi: --");

        detailContent.add(promoCard);
        detailContent.add(Box.createVerticalStrut(9));
        detailContent.add(scheduleCard);
        detailContent.add(Box.createVerticalStrut(9));
        detailContent.add(statusCard);
        detailContent.add(Box.createVerticalStrut(9));
        detailContent.add(lblDetailId);

        detailScroll = new JScrollPane(detailContent);
        detailScroll.setBorder(null);
        detailScroll.setOpaque(false);
        detailScroll.getViewport().setOpaque(false);
        detailScroll.getVerticalScrollBar().setUnitIncrement(14);

        detailHost = new JPanel(new BorderLayout());
        detailHost.setOpaque(false);
        detailHost.add(detailPlaceholder, BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);
        card.add(detailHost, BorderLayout.CENTER);

        return card;
    }

    private JPanel createImageTextRow(
            String imageName,
            int imageWidth,
            int imageHeight,
            JLabel contentLabel) {

        JPanel row = new JPanel(new BorderLayout(9, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel image = createImageLabel(imageName, imageWidth, imageHeight);
        contentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentLabel.setForeground(TEXT_DARK);

        row.add(image, BorderLayout.WEST);
        row.add(contentLabel, BorderLayout.CENTER);
        return row;
    }

    private JPanel createInnerCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(249, 251, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT),
                new EmptyBorder(10, 10, 10, 10)));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(BLUE_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel detailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void loadPromotions() {
        tableModel.setRowCount(0);
        String sql = CauTruyVanTimKiemDAO.promotionLookup();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int colCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[Math.max(6, colCount)];
                for (int i = 0; i < colCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải danh sách khuyến mãi!\n" + e.getMessage(),
                    "Lỗi SQL",
                    JOptionPane.ERROR_MESSAGE);
        }

        applyFilters();
        restoreSelectionAfterReload();
    }

    private void applyFilters() {
        if (rowSorter == null) {
            return;
        }

        final String keyword = txtSearch == null ? "" : txtSearch.getText().trim();
        final String status = selectedStatus;
        final int dateMode = cboDateFilter == null ? 0 : cboDateFilter.getSelectedIndex();

        LocalDate from = null;
        LocalDate to = null;

        if (dateMode == 1) {
            from = LocalDate.now();
            to = LocalDate.now();
        } else if (dateMode == 2) {
            from = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            to = from.plusDays(6);
        } else if (dateMode == 3) {
            from = getSpinnerDate(spFromDate);
            to = getSpinnerDate(spToDate);
        }

        final LocalDate finalFrom = from;
        final LocalDate finalTo = to;

        rowSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (!keyword.isEmpty()) {
                    boolean found = false;
                    for (int i = 0; i < entry.getValueCount(); i++) {
                        Object value = entry.getValue(i);
                        if (value != null && Pattern.compile(
                                Pattern.quote(keyword),
                                Pattern.CASE_INSENSITIVE)
                                .matcher(value.toString()).find()) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        return false;
                    }
                }

                String rowStatus = String.valueOf(entry.getValue(5));
                if (!"Tất cả".equals(status) && !status.equalsIgnoreCase(rowStatus)) {
                    return false;
                }

                if (finalFrom != null && finalTo != null) {
                    LocalDate startDate = toLocalDate(entry.getValue(3));
                    LocalDate endDate = toLocalDate(entry.getValue(4));

                    if (startDate != null && endDate != null) {
                        if (endDate.isBefore(finalFrom) || startDate.isAfter(finalTo)) {
                            return false;
                        }
                    } else if (startDate != null) {
                        if (startDate.isBefore(finalFrom) || startDate.isAfter(finalTo)) {
                            return false;
                        }
                    }
                }

                return true;
            }
        });

        updateDashboard();
        lblResultCount.setText(table.getRowCount() + " kết quả");
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof Date) {
            return ((Date) value).toLocalDate();
        }
        if (value instanceof java.util.Date) {
            return new Date(((java.util.Date) value).getTime()).toLocalDate();
        }
        return null;
    }

    private LocalDate getSpinnerDate(JSpinner spinner) {
        java.util.Date value = (java.util.Date) spinner.getValue();
        return new Date(value.getTime()).toLocalDate();
    }

    private void updateDashboard() {
        int total = table.getRowCount();
        int activeToday = 0;
        LocalDate today = LocalDate.now();

        for (int i = 0; i < total; i++) {
            int modelRow = table.convertRowIndexToModel(i);
            String status = String.valueOf(tableModel.getValueAt(modelRow, 5));
            LocalDate startDate = toLocalDate(tableModel.getValueAt(modelRow, 3));
            LocalDate endDate = toLocalDate(tableModel.getValueAt(modelRow, 4));

            boolean inDateRange = (startDate == null || !today.isBefore(startDate))
                    && (endDate == null || !today.isAfter(endDate));

            if ("Đang áp dụng".equalsIgnoreCase(status) || (inDateRange && !"Đã hủy".equalsIgnoreCase(status) && !"Hết hạn".equalsIgnoreCase(status) && !"Tạm ngưng".equalsIgnoreCase(status))) {
                activeToday++;
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblActiveToday.setText(String.valueOf(activeToday));
    }

    private void showPromotionDetail(int modelRow) {
        selectedPromotionId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        String name = String.valueOf(tableModel.getValueAt(modelRow, 1));
        String discount = String.valueOf(tableModel.getValueAt(modelRow, 2));
        String startText = formatDateValue(tableModel.getValueAt(modelRow, 3));
        String endText = formatDateValue(tableModel.getValueAt(modelRow, 4));
        String status = String.valueOf(tableModel.getValueAt(modelRow, 5));

        lblDetailHint.setText("Thông tin chương trình đang được chọn");
        lblDetailName.setText(name);
        lblDetailDiscount.setText("Mức giảm: " + discount);
        lblDetailStart.setText("Ngày bắt đầu: " + startText);
        lblDetailEnd.setText("Ngày kết thúc: " + endText);
        lblDetailStatus.setText("Trạng thái: " + status);
        lblDetailId.setText("Mã khuyến mãi: " + selectedPromotionId);

        if (detailHost.getComponentCount() == 0
                || detailHost.getComponent(0) != detailScroll) {
            detailHost.removeAll();
            detailHost.add(detailScroll, BorderLayout.CENTER);
        }

        animateDetailPanel();
        detailHost.revalidate();
        detailHost.repaint();
    }

    private String formatDateValue(Object value) {
        LocalDate date = toLocalDate(value);
        if (date != null) {
            return new SimpleDateFormat("dd/MM/yyyy").format(Date.valueOf(date));
        }
        return value == null ? "--" : value.toString();
    }

    private void animateDetailPanel() {
        if (detailAnimation != null && detailAnimation.isRunning()) {
            detailAnimation.stop();
        }

        int width = Math.max(250, detailHost.getWidth());
        detailContent.setPreferredSize(new Dimension(width, 0));

        final int[] currentHeight = {0};
        int targetHeight = detailContent.getPreferredSize().height;

        detailAnimation = new Timer(12, e -> {
            currentHeight[0] += 24;
            if (currentHeight[0] >= targetHeight) {
                currentHeight[0] = targetHeight;
                detailAnimation.stop();
            }
            detailContent.setPreferredSize(new Dimension(width, currentHeight[0]));
            detailContent.revalidate();
            detailContent.repaint();
        });

        detailAnimation.start();
    }

    private JButton createButton(
            String text,
            Color background,
            Color hoverBackground,
            int width) {

        JButton button = new JButton(text) {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill = background;
                if (pressed) {
                    fill = hoverBackground.darker();
                } else if (hovered) {
                    fill = hoverBackground;
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setPreferredSize(new Dimension(width, 35));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(42);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(TEXT_DARK);
        t.setGridColor(new Color(238, 242, 247));

        t.setSelectionBackground(new Color(225, 240, 255));
        t.setSelectionForeground(TEXT_DARK);

        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);

        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBackground(new Color(245, 248, 253));
        t.getTableHeader().setForeground(TEXT_DARK);
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer dateRenderer = new DefaultTableCellRenderer() {
            private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (value instanceof java.util.Date) {
                    setText(format.format((java.util.Date) value));
                }
                return this;
            }
        };

        t.getColumnModel().getColumn(3).setCellRenderer(dateRenderer);
        t.getColumnModel().getColumn(4).setCellRenderer(dateRenderer);
    }

    private class BoVeTrangThai extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            String status = value == null ? "" : value.toString();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 10));
            label.setOpaque(true);

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(TEXT_DARK);
            } else if ("Đang áp dụng".equalsIgnoreCase(status)) {
                label.setBackground(new Color(220, 252, 231));
                label.setForeground(new Color(22, 101, 52));
            } else if ("Sắp diễn ra".equalsIgnoreCase(status)) {
                label.setBackground(new Color(219, 234, 254));
                label.setForeground(new Color(29, 78, 216));
            } else if ("Tạm ngưng".equalsIgnoreCase(status)) {
                label.setBackground(new Color(254, 243, 199));
                label.setForeground(new Color(146, 64, 14));
            } else if ("Hết hạn".equalsIgnoreCase(status)) {
                label.setBackground(new Color(254, 226, 226));
                label.setForeground(new Color(153, 27, 27));
            } else {
                label.setBackground(new Color(241, 245, 249));
                label.setForeground(MUTED);
            }

            return label;
        }
    }
}
