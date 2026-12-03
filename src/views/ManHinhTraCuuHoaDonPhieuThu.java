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
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class ManHinhTraCuuHoaDonPhieuThu extends JPanel {

    private static final Color BG_CANVAS = new Color(243, 248, 253);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 29, 69);
    private static final Color TEXT_MUTED = new Color(91, 112, 145);
    private static final Color BORDER_LIGHT = new Color(224, 233, 243);

    private static final Color BLUE_PRIMARY = new Color(37, 99, 235);
    private static final Color BLUE_DARK = new Color(29, 78, 216);
    private static final Color BLUE_HOVER = new Color(29, 78, 216);
    private static final Color BLUE_TINT = new Color(239, 246, 255);
    private static final Color BLUE_TINT_ALT = new Color(219, 234, 254);

    private static final Color SLATE_BTN = new Color(74, 88, 105);
    private static final Color SLATE_HOVER = new Color(54, 65, 78);
    private static final Color GREEN_ACCENT = new Color(22, 163, 74);

    private static final DecimalFormat MONEY_FMT = new DecimalFormat("#,##0.##");

    public ManHinhTraCuuHoaDonPhieuThu() {
        setLayout(new BorderLayout());
        setBackground(BG_CANVAS);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(TEXT_DARK);

        tabs.addTab("Hóa đơn", createInvoiceTabPanel());
        tabs.addTab("Phiếu thu", createPaymentTabPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createInvoiceTabPanel() {
        String[] columns = {
                "Mã hóa đơn",
                "Mã KH",
                "Khách hàng",
                "Nhân viên lập",
                "Khuyến mãi",
                "Ngày lập",
                "Tổng tiền"
        };

        String[][] filterChips = {
                {"Tất cả", "ALL"},
                {"Có khuyến mãi", "PROMO"},
                {"Không khuyến mãi", "NO_PROMO"}
        };

        return new TraCuuNghiepVuPanel(
                "Tra Cứu Hóa Đơn",
                "Tra cứu hóa đơn theo khách hàng, nhân viên lập, khuyến mãi và tổng tiền",
                "HỒ SƠ HÓA ĐƠN",
                "Chọn một hóa đơn trong bảng để xem chi tiết",
                "Chưa có hóa đơn được chọn",
                "Số hóa đơn tìm thấy",
                "Tổng giá trị hóa đơn",
                columns,
                filterChips,
                CauTruyVanTimKiemDAO.invoiceLookup(),
                true);
    }

    private JPanel createPaymentTabPanel() {
        String[] columns = {
                "Mã phiếu",
                "Mã hóa đơn",
                "Mã KH",
                "Khách hàng",
                "Nhân viên thu",
                "Ngày thanh toán",
                "Hình thức",
                "Đã thanh toán",
                "Còn lại",
                "Ghi chú"
        };

        String[][] filterChips = {
                {"Tất cả", "ALL"},
                {"Còn dư nợ", "UNPAID"},
                {"Đã tất toán", "PAID"}
        };

        return new TraCuuNghiepVuPanel(
                "Tra Cứu Phiếu Thu",
                "Tra cứu giao dịch thu tiền, số đã thanh toán và số dư hóa đơn",
                "HỒ SƠ PHIẾU THU",
                "Chọn một phiếu thu trong bảng để xem chi tiết",
                "Chưa có phiếu thu được chọn",
                "Số phiếu thu tìm thấy",
                "Tổng đã thanh toán",
                columns,
                filterChips,
                CauTruyVanTimKiemDAO.paymentLookup(),
                false);
    }

    private static final class TraCuuNghiepVuPanel extends JPanel {

        private final String pageTitle;
        private final String pageSubtitle;
        private final String detailHeading;
        private final String detailDefaultHint;
        private final String detailPlaceholderText;
        private final String statLeftTitle;
        private final String statRightTitle;
        private final String[] columns;
        private final String[][] filterChips;
        private final String sqlQuery;
        private final boolean isInvoiceMode;

        private DefaultTableModel tableModel;
        private JTable table;
        private TableRowSorter<DefaultTableModel> rowSorter;
        private JTextField txtSearch;

        private JLabel lblStatLeft;
        private JLabel lblStatRight;
        private JLabel lblResultCount;

        private JComboBox<String> cboDateFilter;
        private JSpinner spFromDate;
        private JSpinner spToDate;
        private JToggleButton firstFilterButton;

        private JPanel detailHost;
        private JPanel detailPlaceholder;
        private JScrollPane detailScroll;
        private JPanel detailContent;
        private JLabel lblDetailHint;
        private JLabel lblAvatarText;
        private JLabel lblPrimaryTitle;
        private JLabel lblSecondarySub;
        private JLabel lblLine1;
        private JLabel lblLine2;
        private JLabel lblLine3;
        private JLabel lblLine4;
        private JLabel lblLine5;

        private String selectedFilterKey = "ALL";
        private String selectedPrimaryId;
        private SwingWorker<List<Object[]>, Void> currentLoader;

        TraCuuNghiepVuPanel(
                String pageTitle,
                String pageSubtitle,
                String detailHeading,
                String detailDefaultHint,
                String detailPlaceholderText,
                String statLeftTitle,
                String statRightTitle,
                String[] columns,
                String[][] filterChips,
                String sqlQuery,
                boolean isInvoiceMode) {
            this.pageTitle = pageTitle;
            this.pageSubtitle = pageSubtitle;
            this.detailHeading = detailHeading;
            this.detailDefaultHint = detailDefaultHint;
            this.detailPlaceholderText = detailPlaceholderText;
            this.statLeftTitle = statLeftTitle;
            this.statRightTitle = statRightTitle;
            this.columns = columns;
            this.filterChips = filterChips;
            this.sqlQuery = sqlQuery;
            this.isInvoiceMode = isInvoiceMode;

            setLayout(new BorderLayout(0, 12));
            setBackground(BG_CANVAS);
            setBorder(new EmptyBorder(18, 24, 18, 24));

            JPanel topContainer = new JPanel();
            topContainer.setOpaque(false);
            topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
            topContainer.add(createHeaderBanner());
            topContainer.add(Box.createVerticalStrut(12));
            topContainer.add(createStatsPanel());
            topContainer.add(Box.createVerticalStrut(12));
            topContainer.add(createFilterPanel());

            add(topContainer, BorderLayout.NORTH);
            add(createMainContent(), BorderLayout.CENTER);

            loadData();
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

        private JPanel createHeaderBanner() {
            JPanel headerPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    GradientPaint gradient = new GradientPaint(
                            0, 0, BLUE_TINT_ALT,
                            getWidth(), 0, BLUE_TINT);

                    g2.setPaint(gradient);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                    g2.setColor(new Color(191, 219, 254));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                    g2.dispose();
                }
            };

            headerPanel.setOpaque(false);
            headerPanel.setLayout(new BorderLayout(12, 0));
            headerPanel.setBorder(new EmptyBorder(12, 18, 12, 18));
            headerPanel.setPreferredSize(new Dimension(0, 88));

            JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            leftPanel.setOpaque(false);

            JLabel logoLabel = createImageLabel("logo5.png", 50, 50);

            JPanel titleBox = new JPanel();
            titleBox.setOpaque(false);
            titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

            JLabel title = new JLabel(pageTitle);
            title.setFont(new Font("Segoe UI", Font.BOLD, 22));
            title.setForeground(TEXT_DARK);

            JLabel subtitle = new JLabel(pageSubtitle);
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subtitle.setForeground(TEXT_MUTED);

            titleBox.add(title);
            titleBox.add(Box.createVerticalStrut(2));
            titleBox.add(subtitle);

            leftPanel.add(logoLabel);
            leftPanel.add(titleBox);
            headerPanel.add(leftPanel, BorderLayout.WEST);

            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
            searchPanel.setOpaque(false);

            JLabel searchLabel = new JLabel("Tìm kiếm:");
            searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            searchLabel.setForeground(TEXT_DARK);

            txtSearch = new JTextField(17);
            txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            txtSearch.setPreferredSize(new Dimension(190, 35));
            txtSearch.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT),
                    new EmptyBorder(4, 9, 4, 9)));
            txtSearch.addActionListener(e -> applyFilters());

            JButton btnSearch = createButton("Tra cứu", BLUE_PRIMARY, BLUE_HOVER, 88);
            btnSearch.addActionListener(e -> applyFilters());

            JButton btnRefresh = createButton("Tải lại", SLATE_BTN, SLATE_HOVER, 88);
            btnRefresh.addActionListener(e -> resetPage());

            searchPanel.add(searchLabel);
            searchPanel.add(txtSearch);
            searchPanel.add(btnSearch);
            searchPanel.add(btnRefresh);

            headerPanel.add(searchPanel, BorderLayout.EAST);
            return headerPanel;
        }

        private JPanel createStatsPanel() {
            JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
            panel.setOpaque(false);

            lblStatLeft = new JLabel("0");
            lblStatRight = new JLabel("0 đ");

            panel.add(createStatCard(
                    statLeftTitle,
                    lblStatLeft,
                    "Theo từ khóa và bộ lọc hiện tại",
                    "ok.png",
                    new Color(232, 242, 255),
                    BLUE_PRIMARY));

            panel.add(createStatCard(
                    statRightTitle,
                    lblStatRight,
                    "Cộng dồn theo kết quả đang hiển thị",
                    "yes.png",
                    new Color(230, 248, 238),
                    GREEN_ACCENT));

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
            lblTitle.setForeground(TEXT_MUTED);

            value.setFont(new Font("Segoe UI", Font.BOLD, 24));
            value.setForeground(accent);

            JLabel lblDescription = new JLabel(description);
            lblDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblDescription.setForeground(TEXT_MUTED);

            textPanel.add(lblTitle);
            textPanel.add(Box.createVerticalStrut(3));
            textPanel.add(value);
            textPanel.add(Box.createVerticalStrut(2));
            textPanel.add(lblDescription);

            card.add(image, BorderLayout.WEST);
            card.add(textPanel, BorderLayout.CENTER);
            return card;
        }

        private JToggleButton createFilterChipButton(String label, String key, boolean selectedDefault) {
            final Color normalBg = Color.WHITE;
            final Color hoverBg = new Color(235, 243, 255);
            final Color selectedBg = BLUE_PRIMARY;
            final Color normalBorder = BORDER_LIGHT;
            final Color selectedBorder = BLUE_PRIMARY;
            final Color normalFg = TEXT_MUTED;
            final Color selectedFg = Color.WHITE;

            JToggleButton button = new JToggleButton(label) {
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
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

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
            button.setSelected(selectedDefault);
            button.addActionListener(e -> {
                selectedFilterKey = key;
                applyFilters();
            });
            return button;
        }

        private JPanel createFilterPanel() {
            JPanel outer = new JPanel(new BorderLayout(8, 7));
            outer.setOpaque(false);

            JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
            chipPanel.setOpaque(false);

            ButtonGroup group = new ButtonGroup();
            for (int i = 0; i < filterChips.length; i++) {
                String label = filterChips[i][0];
                String key = filterChips[i][1];
                boolean isFirst = i == 0;
                JToggleButton btn = createFilterChipButton(label, key, isFirst);
                if (isFirst) {
                    firstFilterButton = btn;
                }
                group.add(btn);
                chipPanel.add(btn);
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

            outer.add(chipPanel, BorderLayout.WEST);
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
            lblResultCount.setForeground(TEXT_MUTED);

            tableTitle.add(title, BorderLayout.WEST);
            tableTitle.add(lblResultCount, BorderLayout.EAST);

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
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int viewRow = table.getSelectedRow();
                    if (viewRow >= 0) {
                        int modelRow = table.convertRowIndexToModel(viewRow);
                        showDetail(modelRow);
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

            JLabel heading = new JLabel(detailHeading);
            heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
            heading.setForeground(TEXT_DARK);
            heading.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblDetailHint = new JLabel(detailDefaultHint);
            lblDetailHint.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblDetailHint.setForeground(TEXT_MUTED);
            lblDetailHint.setAlignmentX(Component.LEFT_ALIGNMENT);

            top.add(heading);
            top.add(Box.createVerticalStrut(6));
            top.add(lblDetailHint);

            detailPlaceholder = new JPanel();
            detailPlaceholder.setBackground(Color.WHITE);
            detailPlaceholder.setLayout(new BoxLayout(detailPlaceholder, BoxLayout.Y_AXIS));
            detailPlaceholder.add(Box.createVerticalGlue());

            JLabel largeLogo = createImageLabel("logo1.png", 170, 170);
            largeLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel placeholderText = new JLabel(detailPlaceholderText);
            placeholderText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            placeholderText.setForeground(TEXT_MUTED);
            placeholderText.setAlignmentX(Component.CENTER_ALIGNMENT);

            detailPlaceholder.add(largeLogo);
            detailPlaceholder.add(Box.createVerticalStrut(12));
            detailPlaceholder.add(placeholderText);
            detailPlaceholder.add(Box.createVerticalGlue());

            detailContent = new JPanel();
            detailContent.setOpaque(false);
            detailContent.setLayout(new BoxLayout(detailContent, BoxLayout.Y_AXIS));

            JPanel topCard = createInnerCard();
            JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
            avatarRow.setOpaque(false);

            lblAvatarText = new JLabel(isInvoiceMode ? "HĐ" : "PT", SwingConstants.CENTER);
            lblAvatarText.setOpaque(true);
            lblAvatarText.setBackground(BLUE_TINT_ALT);
            lblAvatarText.setForeground(BLUE_PRIMARY);
            lblAvatarText.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblAvatarText.setPreferredSize(new Dimension(43, 43));

            JPanel titleInfo = new JPanel();
            titleInfo.setOpaque(false);
            titleInfo.setLayout(new BoxLayout(titleInfo, BoxLayout.Y_AXIS));

            lblPrimaryTitle = new JLabel("--");
            lblPrimaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblPrimaryTitle.setForeground(TEXT_DARK);

            lblSecondarySub = new JLabel("--");
            lblSecondarySub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblSecondarySub.setForeground(TEXT_MUTED);

            titleInfo.add(lblPrimaryTitle);
            titleInfo.add(Box.createVerticalStrut(4));
            titleInfo.add(lblSecondarySub);

            avatarRow.add(lblAvatarText);
            avatarRow.add(titleInfo);
            topCard.add(avatarRow, BorderLayout.CENTER);

            JPanel infoCard = createInnerCard();
            infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));

            JLabel infoTitle = new JLabel("CHI TIẾT GIAO DỊCH");
            infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            infoTitle.setForeground(BLUE_PRIMARY);
            infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblLine1 = detailLabel("--");
            lblLine2 = detailLabel("--");
            lblLine3 = detailLabel("--");
            lblLine4 = detailLabel("--");
            lblLine5 = detailLabel("--");

            infoCard.add(infoTitle);
            infoCard.add(Box.createVerticalStrut(9));
            infoCard.add(lblLine1);
            infoCard.add(Box.createVerticalStrut(6));
            infoCard.add(lblLine2);
            infoCard.add(Box.createVerticalStrut(6));
            infoCard.add(lblLine3);
            infoCard.add(Box.createVerticalStrut(6));
            infoCard.add(lblLine4);
            infoCard.add(Box.createVerticalStrut(6));
            infoCard.add(lblLine5);

            detailContent.add(topCard);
            detailContent.add(Box.createVerticalStrut(10));
            detailContent.add(infoCard);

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

        private JPanel createInnerCard() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(new Color(249, 251, 255));
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT),
                    new EmptyBorder(10, 10, 10, 10)));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            return panel;
        }

        private JLabel detailLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setForeground(TEXT_DARK);
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            return label;
        }

        private void resetPage() {
            txtSearch.setText("");
            selectedFilterKey = "ALL";
            if (firstFilterButton != null) {
                firstFilterButton.setSelected(true);
            }
            if (cboDateFilter != null) {
                cboDateFilter.setSelectedIndex(0);
            }
            table.clearSelection();
            resetDetailPanel();
            loadData();
        }

        private void resetDetailPanel() {
            selectedPrimaryId = null;
            lblDetailHint.setText(detailDefaultHint);
            detailHost.removeAll();
            detailHost.add(detailPlaceholder, BorderLayout.CENTER);
            detailHost.revalidate();
            detailHost.repaint();
        }

        private void restoreSelection() {
            if (selectedPrimaryId == null) {
                return;
            }
            for (int vRow = 0; vRow < table.getRowCount(); vRow++) {
                int mRow = table.convertRowIndexToModel(vRow);
                if (selectedPrimaryId.equals(String.valueOf(tableModel.getValueAt(mRow, 0)))) {
                    table.setRowSelectionInterval(vRow, vRow);
                    showDetail(mRow);
                    return;
                }
            }
            resetDetailPanel();
        }

        private void loadData() {
            if (currentLoader != null && !currentLoader.isDone()) {
                currentLoader.cancel(true);
            }

            currentLoader = new SwingWorker<List<Object[]>, Void>() {
                @Override
                protected List<Object[]> doInBackground() throws Exception {
                    List<Object[]> rows = new ArrayList<>();
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sqlQuery);
                         ResultSet rs = ps.executeQuery()) {

                        ResultSetMetaData meta = rs.getMetaData();
                        int colCount = meta.getColumnCount();
                        Map<String, Integer> colMap = new HashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            String label = meta.getColumnLabel(i);
                            String name = meta.getColumnName(i);
                            if (label != null && !label.isEmpty()) {
                                colMap.putIfAbsent(label.toLowerCase(), i);
                            }
                            if (name != null && !name.isEmpty()) {
                                colMap.putIfAbsent(name.toLowerCase(), i);
                            }
                        }

                        while (rs.next()) {
                            if (isInvoiceMode) {
                                String maHD = pickStr(rs, colMap, new String[]{"mahoadon", "mahd"}, 1);
                                String maKH = pickStr(rs, colMap, new String[]{"makhachhang", "makh"}, 2);
                                String tenKH = pickStr(rs, colMap, new String[]{"tenkh", "tenkhachhang", "hoten"}, 3);
                                String tenNV = pickStr(rs, colMap, new String[]{"tennhanvien", "nhanvienlap", "tennv"}, 4);
                                String km = pickStr(rs, colMap, new String[]{"tenkhuyenmai", "khuyenmai"}, 5);
                                Date ngayLap = pickDate(rs, colMap, new String[]{"ngaylap", "ngaytao", "ngay"}, 6);
                                BigDecimal tongTien = pickMoney(rs, colMap, new String[]{"tongtien", "thanhtien"}, 7);

                                rows.add(new Object[]{
                                        maHD,
                                        maKH,
                                        tenKH,
                                        tenNV,
                                        km.isEmpty() ? "Không áp dụng" : km,
                                        ngayLap,
                                        tongTien
                                });
                            } else {
                                String maPhieu = pickStr(rs, colMap, new String[]{"maphieu", "maphieuthu", "mapt"}, 1);
                                String maHD = pickStr(rs, colMap, new String[]{"mahoadon", "mahd"}, 2);
                                String maKH = pickStr(rs, colMap, new String[]{"makhachhang", "makh"}, 3);
                                String tenKH = pickStr(rs, colMap, new String[]{"tenkh", "tenkhachhang", "hoten"}, 4);
                                String tenNV = pickStr(rs, colMap, new String[]{"tennhanvien", "nhanvienthu", "tennv"}, 5);
                                Date ngayTT = pickDate(rs, colMap, new String[]{"ngaythanhtoan", "ngaythu", "ngay"}, 6);
                                String hinhThuc = pickStr(rs, colMap, new String[]{"hinhthucthanhtoan", "hinhthuc", "phuongthuc"}, 7);
                                BigDecimal daTra = pickMoney(rs, colMap, new String[]{"dathanhtoan", "sotienthu", "sotien"}, 8);
                                BigDecimal conLai = pickMoney(rs, colMap, new String[]{"conlai", "sodu", "du"}, 9);
                                String ghiChu = pickStr(rs, colMap, new String[]{"ghichu", "mota"}, 10);

                                rows.add(new Object[]{
                                        maPhieu,
                                        maHD,
                                        maKH,
                                        tenKH,
                                        tenNV,
                                        ngayTT,
                                        hinhThuc.isEmpty() ? "--" : hinhThuc,
                                        daTra,
                                        conLai,
                                        ghiChu
                                });
                            }
                        }
                    }
                    return rows;
                }

                @Override
                protected void done() {
                    if (isCancelled()) {
                        return;
                    }
                    try {
                        List<Object[]> loaded = get();
                        tableModel.setRowCount(0);
                        for (Object[] r : loaded) {
                            tableModel.addRow(r);
                        }
                    } catch (Exception ex) {
                        tableModel.setRowCount(0);
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        JOptionPane.showMessageDialog(
                                TraCuuNghiepVuPanel.this,
                                "Không thể tải dữ liệu từ SQL Server!\n" + cause.getMessage(),
                                "Lỗi SQL",
                                JOptionPane.ERROR_MESSAGE);
                    }
                    applyFilters();
                    restoreSelection();
                }
            };

            currentLoader.execute();
        }

        private String pickStr(ResultSet rs, Map<String, Integer> colMap, String[] keys, int fallbackIdx) {
            for (String k : keys) {
                Integer idx = colMap.get(k.toLowerCase());
                if (idx != null) {
                    Object v = readObj(rs, idx);
                    if (v != null) {
                        return v.toString().trim();
                    }
                }
            }
            Object fb = readObj(rs, fallbackIdx);
            return fb == null ? "" : fb.toString().trim();
        }

        private Date pickDate(ResultSet rs, Map<String, Integer> colMap, String[] keys, int fallbackIdx) {
            for (String k : keys) {
                Integer idx = colMap.get(k.toLowerCase());
                if (idx != null) {
                    LocalDate ld = toLocalDate(readObj(rs, idx));
                    if (ld != null) {
                        return Date.valueOf(ld);
                    }
                }
            }
            LocalDate fb = toLocalDate(readObj(rs, fallbackIdx));
            return fb == null ? null : Date.valueOf(fb);
        }

        private BigDecimal pickMoney(ResultSet rs, Map<String, Integer> colMap, String[] keys, int fallbackIdx) {
            for (String k : keys) {
                Integer idx = colMap.get(k.toLowerCase());
                if (idx != null) {
                    BigDecimal bd = toBigDecimal(readObj(rs, idx));
                    if (bd != null) {
                        return bd;
                    }
                }
            }
            BigDecimal fb = toBigDecimal(readObj(rs, fallbackIdx));
            return fb == null ? BigDecimal.ZERO : fb;
        }

        private BigDecimal toBigDecimal(Object val) {
            if (val == null) {
                return null;
            }
            if (val instanceof BigDecimal) {
                return (BigDecimal) val;
            }
            if (val instanceof Number) {
                return BigDecimal.valueOf(((Number) val).doubleValue());
            }
            String s = val.toString().replace(",", "").replace("đ", "").trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(s);
            } catch (Exception ignored) {
                return null;
            }
        }

        private Object readObj(ResultSet rs, int idx) {
            try {
                return rs.getObject(idx);
            } catch (SQLException ex) {
                return null;
            }
        }

        private void applyFilters() {
            if (rowSorter == null) {
                return;
            }
            final String keyword = txtSearch == null ? "" : txtSearch.getText().trim();
            final String filterKey = selectedFilterKey;
            final int dateCol = isInvoiceMode ? 5 : 5;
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
                        boolean matched = false;
                        for (int i = 0; i < entry.getValueCount(); i++) {
                            Object v = entry.getValue(i);
                            if (v != null && Pattern.compile(Pattern.quote(keyword), Pattern.CASE_INSENSITIVE)
                                    .matcher(v.toString()).find()) {
                                matched = true;
                                break;
                            }
                        }
                        if (!matched) {
                            return false;
                        }
                    }

                    if (isInvoiceMode) {
                        String promo = String.valueOf(entry.getValue(4)).trim();
                        boolean hasPromo = !promo.isEmpty()
                                && !"không áp dụng".equalsIgnoreCase(promo)
                                && !"không có".equalsIgnoreCase(promo)
                                && !"-".equals(promo);
                        if ("PROMO".equals(filterKey) && !hasPromo) {
                            return false;
                        }
                        if ("NO_PROMO".equals(filterKey) && hasPromo) {
                            return false;
                        }
                    } else {
                        BigDecimal remain = toBigDecimal(entry.getValue(8));
                        double remVal = remain == null ? 0.0 : remain.doubleValue();
                        if ("UNPAID".equals(filterKey) && remVal <= 0.0) {
                            return false;
                        }
                        if ("PAID".equals(filterKey) && remVal > 0.0) {
                            return false;
                        }
                    }

                    if (finalFrom != null && finalTo != null) {
                        LocalDate rowDate = toLocalDate(entry.getValue(dateCol));
                        if (rowDate != null && (rowDate.isBefore(finalFrom) || rowDate.isAfter(finalTo))) {
                            return false;
                        }
                    }
                    return true;
                }
            });

            updateStats();
            lblResultCount.setText(table.getRowCount() + " kết quả");
        }

        private void updateStats() {
            int count = table.getRowCount();
            BigDecimal sumMoney = BigDecimal.ZERO;
            int moneyCol = isInvoiceMode ? 6 : 7;

            for (int i = 0; i < count; i++) {
                int mRow = table.convertRowIndexToModel(i);
                BigDecimal val = toBigDecimal(tableModel.getValueAt(mRow, moneyCol));
                if (val != null) {
                    sumMoney = sumMoney.add(val);
                }
            }

            lblStatLeft.setText(String.valueOf(count));
            lblStatRight.setText(MONEY_FMT.format(sumMoney) + " đ");
        }

        private void showDetail(int mRow) {
            selectedPrimaryId = String.valueOf(tableModel.getValueAt(mRow, 0));
            lblDetailHint.setText("Thông tin đang được chọn");

            if (isInvoiceMode) {
                String maHD = selectedPrimaryId;
                String maKH = String.valueOf(tableModel.getValueAt(mRow, 1));
                String tenKH = String.valueOf(tableModel.getValueAt(mRow, 2));
                String tenNV = String.valueOf(tableModel.getValueAt(mRow, 3));
                String km = String.valueOf(tableModel.getValueAt(mRow, 4));
                String ngayLap = formatDate(tableModel.getValueAt(mRow, 5));
                String tongTien = MONEY_FMT.format(toBigDecimalOrZero(tableModel.getValueAt(mRow, 6))) + " đ";

                lblPrimaryTitle.setText(maHD);
                lblSecondarySub.setText("Khách hàng: " + (tenKH.isEmpty() ? maKH : tenKH));
                lblLine1.setText("Mã khách hàng: " + (maKH.isEmpty() ? "--" : maKH));
                lblLine2.setText("Nhân viên lập: " + (tenNV.isEmpty() ? "--" : tenNV));
                lblLine3.setText("Khuyến mãi: " + (km.isEmpty() ? "--" : km));
                lblLine4.setText("Ngày lập: " + ngayLap);
                lblLine5.setText("Tổng tiền: " + tongTien);
            } else {
                String maPhieu = selectedPrimaryId;
                String maHD = String.valueOf(tableModel.getValueAt(mRow, 1));
                String maKH = String.valueOf(tableModel.getValueAt(mRow, 2));
                String tenKH = String.valueOf(tableModel.getValueAt(mRow, 3));
                String tenNV = String.valueOf(tableModel.getValueAt(mRow, 4));
                String ngayTT = formatDate(tableModel.getValueAt(mRow, 5));
                String hinhThuc = String.valueOf(tableModel.getValueAt(mRow, 6));
                String daTra = MONEY_FMT.format(toBigDecimalOrZero(tableModel.getValueAt(mRow, 7))) + " đ";
                String conLai = MONEY_FMT.format(toBigDecimalOrZero(tableModel.getValueAt(mRow, 8))) + " đ";
                String ghiChu = String.valueOf(tableModel.getValueAt(mRow, 9));

                lblPrimaryTitle.setText(maPhieu + " • HĐ " + maHD);
                lblSecondarySub.setText("Khách hàng: " + (tenKH.isEmpty() ? maKH : tenKH));
                lblLine1.setText("Nhân viên thu: " + (tenNV.isEmpty() ? "--" : tenNV));
                lblLine2.setText("Ngày thanh toán: " + ngayTT + " | " + hinhThuc);
                lblLine3.setText("Đã thanh toán: " + daTra);
                lblLine4.setText("Còn lại: " + conLai);
                lblLine5.setText("Ghi chú: " + (ghiChu.isEmpty() ? "--" : ghiChu));
            }

            if (detailHost.getComponentCount() == 0 || detailHost.getComponent(0) != detailScroll) {
                detailHost.removeAll();
                detailHost.add(detailScroll, BorderLayout.CENTER);
            }
            detailHost.revalidate();
            detailHost.repaint();
        }

        private BigDecimal toBigDecimalOrZero(Object v) {
            BigDecimal bd = toBigDecimal(v);
            return bd == null ? BigDecimal.ZERO : bd;
        }

        private String formatDate(Object value) {
            LocalDate d = toLocalDate(value);
            if (d != null) {
                return new SimpleDateFormat("dd/MM/yyyy").format(Date.valueOf(d));
            }
            return value == null ? "--" : value.toString();
        }

        private LocalDate toLocalDate(Object value) {
            if (value instanceof Date) {
                return ((Date) value).toLocalDate();
            }
            if (value instanceof Timestamp) {
                return ((Timestamp) value).toLocalDateTime().toLocalDate();
            }
            if (value instanceof java.util.Date) {
                return new Date(((java.util.Date) value).getTime()).toLocalDate();
            }
            if (value != null) {
                String s = value.toString().trim();
                if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
                    try {
                        return LocalDate.parse(s.substring(0, 10));
                    } catch (Exception ignored) {
                    }
                }
            }
            return null;
        }

        private LocalDate getSpinnerDate(JSpinner spinner) {
            java.util.Date value = (java.util.Date) spinner.getValue();
            return new Date(value.getTime()).toLocalDate();
        }

        private JButton createButton(String text, Color background, Color hoverBackground, int width) {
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
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    Color fill = pressed ? hoverBackground.darker() : (hovered ? hoverBackground : background);
                    g2.setColor(fill);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            button.setFont(new Font("Segoe UI", Font.BOLD, 13));
            button.setForeground(Color.WHITE);
            button.setPreferredSize(new Dimension(width, 35));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setOpaque(false);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return button;
        }

        private void styleTable(JTable t) {
            t.setRowHeight(40);
            t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            t.setForeground(TEXT_DARK);
            t.setGridColor(new Color(238, 242, 247));
            t.setSelectionBackground(BLUE_TINT_ALT);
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
                private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");

                @Override
                public Component getTableCellRendererComponent(
                        JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                    super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    if (val instanceof java.util.Date) {
                        setText(fmt.format((java.util.Date) val));
                    }
                    return this;
                }
            };

            DefaultTableCellRenderer moneyRenderer = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                    super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    BigDecimal bd = toBigDecimal(val);
                    if (bd != null) {
                        setText(MONEY_FMT.format(bd) + " đ");
                    }
                    return this;
                }
            };

            if (isInvoiceMode) {
                t.getColumnModel().getColumn(5).setCellRenderer(dateRenderer);
                t.getColumnModel().getColumn(6).setCellRenderer(moneyRenderer);
            } else {
                t.getColumnModel().getColumn(5).setCellRenderer(dateRenderer);
                t.getColumnModel().getColumn(7).setCellRenderer(moneyRenderer);
                t.getColumnModel().getColumn(8).setCellRenderer(moneyRenderer);
            }
        }
    }
}