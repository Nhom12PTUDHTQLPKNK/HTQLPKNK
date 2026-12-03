package views;

import models.dao.CauTruyVanTimKiemDAO;
import sql.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ManHinhTraCuuLichLamViec extends JPanel {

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

    private static final String[] DAY_LABELS = {
            "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật"
    };

    private static class CaLamViecItem {
        final String maLich;
        final String maNhanVien;
        final String tenNhanVien;
        final String chucVu;
        final LocalDate ngayTruc;
        final String caLam;
        final String trangThai;

        CaLamViecItem(
                String maLich,
                String maNhanVien,
                String tenNhanVien,
                String chucVu,
                LocalDate ngayTruc,
                String caLam,
                String trangThai) {
            this.maLich = maLich;
            this.maNhanVien = maNhanVien;
            this.tenNhanVien = tenNhanVien;
            this.chucVu = chucVu;
            this.ngayTruc = ngayTruc;
            this.caLam = caLam;
            this.trangThai = trangThai;
        }
    }

    private final List<CaLamViecItem> allItems = new ArrayList<>();
    private LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    private String keyword = "";
    private String selectedStatus = "Tất cả";
    private String lastErrorMessage;

    private JTextField txtSearch;
    private JComboBox<String> cboStatus;
    private JLabel lblWeekRange;
    private JLabel lblSummary;
    private JButton btnJumpDataWeek;
    private JPanel timetableGridHost;
    private SwingWorker<List<CaLamViecItem>, Void> currentWorker;

    public ManHinhTraCuuLichLamViec() {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(createHeaderBanner());
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(createFilterBar());

        add(topPanel, BorderLayout.NORTH);

        timetableGridHost = new JPanel(new BorderLayout());
        timetableGridHost.setOpaque(false);
        add(timetableGridHost, BorderLayout.CENTER);

        add(createBottomBar(), BorderLayout.SOUTH);

        loadWorkSchedules(true);
    }

    private JPanel createHeaderBanner() {
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(219, 234, 254),
                        getWidth(), 0, new Color(239, 246, 255));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(191, 219, 254));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };

        banner.setOpaque(false);
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Thời Khóa Biểu Làm Việc");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Phân ca theo thứ trong tuần và khung ca làm");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);
        banner.add(titleBox, BorderLayout.WEST);

        JPanel weekNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        weekNav.setOpaque(false);

        JButton btnPrevWeek = createActionButton("‹ Tuần trước", CARD_BG, TEXT_DARK, BLUE_TINT, true, 104);
        btnPrevWeek.addActionListener(e -> {
            weekStart = weekStart.minusWeeks(1);
            renderTimetable();
        });

        JButton btnThisWeek = createActionButton("Tuần này", BLUE_PRIMARY, Color.WHITE, BLUE_HOVER, false, 88);
        btnThisWeek.addActionListener(e -> {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            renderTimetable();
        });

        JButton btnNextWeek = createActionButton("Tuần sau ›", CARD_BG, TEXT_DARK, BLUE_TINT, true, 100);
        btnNextWeek.addActionListener(e -> {
            weekStart = weekStart.plusWeeks(1);
            renderTimetable();
        });

        btnJumpDataWeek = createActionButton("Tuần có dữ liệu", BLUE_DARK, Color.WHITE, BLUE_PRIMARY, false, 126);
        btnJumpDataWeek.setVisible(false);
        btnJumpDataWeek.addActionListener(e -> {
            LocalDate target = findNearestWeekWithData();
            if (target != null) {
                weekStart = target;
                renderTimetable();
            }
        });

        lblWeekRange = new JLabel("", SwingConstants.CENTER);
        lblWeekRange.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblWeekRange.setForeground(TEXT_DARK);
        lblWeekRange.setBorder(new EmptyBorder(0, 8, 0, 8));

        weekNav.add(btnPrevWeek);
        weekNav.add(lblWeekRange);
        weekNav.add(btnThisWeek);
        weekNav.add(btnNextWeek);
        weekNav.add(btnJumpDataWeek);
        banner.add(weekNav, BorderLayout.EAST);

        return banner;
    }

    private JPanel createFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(CARD_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(9, 14, 9, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSearch.setForeground(TEXT_DARK);

        txtSearch = new JTextField(18);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(200, 33));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(4, 10, 4, 10)));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            private void sync() {
                keyword = txtSearch.getText().trim().toLowerCase();
                renderTimetable();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                sync();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sync();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                sync();
            }
        });

        JLabel lblStatus = new JLabel("Trạng thái:");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(TEXT_DARK);

        cboStatus = new JComboBox<>(new String[]{"Tất cả"});
        cboStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboStatus.setPreferredSize(new Dimension(150, 33));
        cboStatus.addActionListener(e -> {
            Object sel = cboStatus.getSelectedItem();
            selectedStatus = sel == null ? "Tất cả" : sel.toString();
            renderTimetable();
        });

        left.add(lblSearch);
        left.add(txtSearch);
        left.add(lblStatus);
        left.add(cboStatus);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton btnFilter = createActionButton("Lọc", BLUE_PRIMARY, Color.WHITE, BLUE_HOVER, false, 78);
        btnFilter.addActionListener(e -> {
            keyword = txtSearch.getText().trim().toLowerCase();
            renderTimetable();
        });

        JButton btnReload = createActionButton("Tải lại", SLATE_BTN, Color.WHITE, SLATE_HOVER, false, 86);
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            keyword = "";
            cboStatus.setSelectedIndex(0);
            selectedStatus = "Tất cả";
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            loadWorkSchedules(true);
        });

        right.add(btnFilter);
        right.add(btnReload);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(CARD_BG);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(8, 14, 8, 14)));

        lblSummary = new JLabel("Đang tải dữ liệu lịch làm việc...");
        lblSummary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSummary.setForeground(TEXT_MUTED);

        JLabel lblTip = new JLabel("Nhấp vào từng ca màu xanh để xem chi tiết lịch trực");
        lblTip.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTip.setForeground(TEXT_MUTED);

        bottom.add(lblSummary, BorderLayout.WEST);
        bottom.add(lblTip, BorderLayout.EAST);
        return bottom;
    }

    private JButton createActionButton(
            String text, Color bg, Color fg, Color hoverBg, boolean bordered, int width) {
        JButton btn = new JButton(text) {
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
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (bordered) {
                    g2.setColor(new Color(191, 219, 254));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                setForeground(fg);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(width, 33));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadWorkSchedules(boolean autoJumpIfCurrentWeekEmpty) {
        if (currentWorker != null && !currentWorker.isDone()) {
            currentWorker.cancel(true);
        }

        lastErrorMessage = null;
        lblSummary.setText("Đang tải dữ liệu từ SQL Server...");

        currentWorker = new SwingWorker<List<CaLamViecItem>, Void>() {
            @Override
            protected List<CaLamViecItem> doInBackground() throws Exception {
                List<CaLamViecItem> rows = new ArrayList<>();
                String sql = CauTruyVanTimKiemDAO.workScheduleLookup();

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    Map<String, Integer> colIndexByLower = new HashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        String label = meta.getColumnLabel(i);
                        String name = meta.getColumnName(i);
                        if (label != null && !label.isEmpty()) {
                            colIndexByLower.putIfAbsent(label.toLowerCase(), i);
                        }
                        if (name != null && !name.isEmpty()) {
                            colIndexByLower.putIfAbsent(name.toLowerCase(), i);
                        }
                    }

                    while (rs.next()) {
                        String maLich = pickString(rs, colIndexByLower,
                                new String[]{"malichlamviec", "malich", "id"}, 1);
                        String maNV = pickString(rs, colIndexByLower,
                                new String[]{"manhanvien", "manv"}, 2);
                        String tenNV = pickString(rs, colIndexByLower,
                                new String[]{"tennhanvien", "hoten", "tennv"}, 3);
                        String chucVu = pickString(rs, colIndexByLower,
                                new String[]{"chucvu", "vaitro"}, 4);
                        LocalDate ngayTruc = pickDate(rs, colIndexByLower, colCount,
                                new String[]{"ngaylamviec", "ngaytruc", "ngay"}, 5);
                        String caLam = pickString(rs, colIndexByLower,
                                new String[]{"calam", "ca", "khunggio"}, 6);
                        String trangThai = pickString(rs, colIndexByLower,
                                new String[]{"trangthai", "status"}, 7);

                        if (caLam.isEmpty()) {
                            caLam = "Ca chính";
                        }
                        if (trangThai.isEmpty()) {
                            trangThai = "Đang trực";
                        }

                        rows.add(new CaLamViecItem(
                                maLich, maNV, tenNV, chucVu, ngayTruc, caLam, trangThai));
                    }
                }
                return rows;
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }

                allItems.clear();
                List<String> statuses = new ArrayList<>();

                try {
                    List<CaLamViecItem> loaded = get();
                    allItems.addAll(loaded);
                    for (CaLamViecItem item : allItems) {
                        if (!statuses.contains(item.trangThai)) {
                            statuses.add(item.trangThai);
                        }
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lastErrorMessage = cause instanceof SQLException
                            ? cause.getMessage()
                            : cause.getMessage();
                }

                String currentSelected = selectedStatus;
                cboStatus.removeAllItems();
                cboStatus.addItem("Tất cả");
                for (String st : statuses) {
                    cboStatus.addItem(st);
                }
                cboStatus.setSelectedItem(currentSelected);
                if (cboStatus.getSelectedItem() == null) {
                    cboStatus.setSelectedIndex(0);
                    selectedStatus = "Tất cả";
                }

                if (autoJumpIfCurrentWeekEmpty && !allItems.isEmpty() && getWeekFilteredItems().isEmpty()) {
                    LocalDate nearestWeek = findNearestWeekWithData();
                    if (nearestWeek != null) {
                        weekStart = nearestWeek;
                    }
                }

                renderTimetable();
            }
        };

        currentWorker.execute();
    }

    private String pickString(ResultSet rs, Map<String, Integer> colMap, String[] candidates, int fallbackIdx) {
        for (String key : candidates) {
            Integer idx = colMap.get(key.toLowerCase());
            if (idx != null) {
                Object val = readObj(rs, idx);
                if (val != null) {
                    return val.toString().trim();
                }
            }
        }
        Object fallback = readObj(rs, fallbackIdx);
        return fallback == null ? "" : fallback.toString().trim();
    }

    private LocalDate pickDate(ResultSet rs, Map<String, Integer> colMap, int colCount, String[] candidates, int fallbackIdx) {
        for (String key : candidates) {
            Integer idx = colMap.get(key.toLowerCase());
            if (idx != null) {
                LocalDate parsed = toLocalDate(readObj(rs, idx));
                if (parsed != null) {
                    return parsed;
                }
            }
        }
        LocalDate fallbackDate = toLocalDate(readObj(rs, fallbackIdx));
        if (fallbackDate != null) {
            return fallbackDate;
        }
        for (int i = 1; i <= colCount; i++) {
            LocalDate anyDate = toLocalDate(readObj(rs, i));
            if (anyDate != null) {
                return anyDate;
            }
        }
        return null;
    }

    private LocalDate toLocalDate(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Date) {
            return ((Date) val).toLocalDate();
        }
        if (val instanceof Timestamp) {
            return ((Timestamp) val).toLocalDateTime().toLocalDate();
        }
        if (val instanceof java.util.Date) {
            return new Date(((java.util.Date) val).getTime()).toLocalDate();
        }
        String s = val.toString().trim();
        if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
            try {
                return LocalDate.parse(s.substring(0, 10));
            } catch (Exception ignored) {
            }
        }
        if (s.length() >= 10 && s.charAt(2) == '/' && s.charAt(5) == '/') {
            try {
                return LocalDate.parse(s.substring(0, 10), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private Object readObj(ResultSet rs, int idx) {
        try {
            return rs.getObject(idx);
        } catch (SQLException ex) {
            return null;
        }
    }

    private LocalDate findNearestWeekWithData() {
        LocalDate bestWeek = null;
        long bestDistance = Long.MAX_VALUE;
        for (CaLamViecItem item : allItems) {
            if (item.ngayTruc == null) {
                continue;
            }
            LocalDate candidateWeek = item.ngayTruc.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            long dist = Math.abs(ChronoUnit.DAYS.between(weekStart, candidateWeek));
            if (dist < bestDistance) {
                bestDistance = dist;
                bestWeek = candidateWeek;
            }
        }
        return bestWeek;
    }

    private List<CaLamViecItem> getWeekFilteredItems() {
        LocalDate weekEnd = weekStart.plusDays(6);
        List<CaLamViecItem> out = new ArrayList<>();

        for (CaLamViecItem item : allItems) {
            if (item.ngayTruc == null || item.ngayTruc.isBefore(weekStart) || item.ngayTruc.isAfter(weekEnd)) {
                continue;
            }
            if (!"Tất cả".equalsIgnoreCase(selectedStatus) && !selectedStatus.equalsIgnoreCase(item.trangThai)) {
                continue;
            }
            if (!keyword.isEmpty()) {
                String hay = (item.maLich + " " + item.maNhanVien + " " + item.tenNhanVien
                        + " " + item.chucVu + " " + item.caLam + " " + item.trangThai).toLowerCase();
                if (!hay.contains(keyword)) {
                    continue;
                }
            }
            out.add(item);
        }
        return out;
    }

    private void renderTimetable() {
        LocalDate weekEnd = weekStart.plusDays(6);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        lblWeekRange.setText(weekStart.format(fmt) + " – " + weekEnd.format(fmt));

        List<CaLamViecItem> weekItems = getWeekFilteredItems();
        boolean hasDataInOtherWeek = !allItems.isEmpty() && weekItems.isEmpty() && findNearestWeekWithData() != null;
        if (btnJumpDataWeek != null) {
            btnJumpDataWeek.setVisible(hasDataInOtherWeek);
        }

        if (lastErrorMessage != null) {
            lblSummary.setForeground(new Color(180, 45, 55));
            lblSummary.setText("Lỗi tải dữ liệu SQL Server: " + lastErrorMessage);
        } else {
            lblSummary.setForeground(TEXT_MUTED);
            lblSummary.setText("Tuần đang xem: " + weekItems.size() + " ca trực | Tổng DB: " + allItems.size() + " bản ghi");
        }

        // Chỉ lấy đúng các khung ca có dữ liệu trong tuần (không thêm hàng Sáng / Chiều / Tối mặc định)
        Map<String, List<CaLamViecItem>> byShift = new LinkedHashMap<>();
        for (CaLamViecItem item : weekItems) {
            String shiftKey = item.caLam.trim();
            byShift.computeIfAbsent(shiftKey, k -> new ArrayList<>()).add(item);
        }

        List<String> shiftRows = new ArrayList<>(byShift.keySet());

        timetableGridHost.removeAll();

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));

        JPanel headerGrid = new JPanel(new GridBagLayout());
        headerGrid.setBackground(new Color(239, 246, 255));
        headerGrid.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

        GridBagConstraints hGbc = new GridBagConstraints();
        hGbc.gridy = 0;
        hGbc.fill = GridBagConstraints.BOTH;

        JLabel lblShiftCol = new JLabel("Ca làm / Thứ", SwingConstants.CENTER);
        lblShiftCol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblShiftCol.setForeground(BLUE_DARK);
        lblShiftCol.setPreferredSize(new Dimension(115, 44));
        lblShiftCol.setMinimumSize(new Dimension(115, 44));
        lblShiftCol.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_LIGHT));
        hGbc.gridx = 0;
        hGbc.weightx = 0;
        headerGrid.add(lblShiftCol, hGbc);

        LocalDate today = LocalDate.now();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("dd/MM");

        for (int d = 0; d < 7; d++) {
            LocalDate dayDate = weekStart.plusDays(d);
            boolean isToday = dayDate.equals(today);

            JPanel dayHead = new JPanel();
            dayHead.setLayout(new BoxLayout(dayHead, BoxLayout.Y_AXIS));
            dayHead.setBackground(isToday ? BLUE_TINT_ALT : new Color(245, 248, 253));
            dayHead.setBorder(BorderFactory.createMatteBorder(0, 0, 0, d < 6 ? 1 : 0, BORDER_LIGHT));
            dayHead.setPreferredSize(new Dimension(0, 44));

            JLabel l1 = new JLabel(DAY_LABELS[d], SwingConstants.CENTER);
            l1.setAlignmentX(Component.CENTER_ALIGNMENT);
            l1.setFont(new Font("Segoe UI", Font.BOLD, 12));
            l1.setForeground(isToday ? BLUE_DARK : TEXT_DARK);

            JLabel l2 = new JLabel(dayDate.format(dayFmt), SwingConstants.CENTER);
            l2.setAlignmentX(Component.CENTER_ALIGNMENT);
            l2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            l2.setForeground(isToday ? BLUE_DARK : TEXT_MUTED);

            dayHead.add(Box.createVerticalGlue());
            dayHead.add(l1);
            dayHead.add(l2);
            dayHead.add(Box.createVerticalGlue());

            hGbc.gridx = d + 1;
            hGbc.weightx = 1.0;
            headerGrid.add(dayHead, hGbc);
        }

        tableContainer.add(headerGrid, BorderLayout.NORTH);

        JPanel bodyGrid = new JPanel();
        bodyGrid.setLayout(new BoxLayout(bodyGrid, BoxLayout.Y_AXIS));
        bodyGrid.setBackground(CARD_BG);

        if (shiftRows.isEmpty()) {
            JPanel emptyBox = new JPanel(new GridBagLayout());
            emptyBox.setBackground(CARD_BG);
            JLabel lblEmpty = new JLabel("Không có ca làm việc nào trong tuần này.");
            lblEmpty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblEmpty.setForeground(TEXT_MUTED);
            emptyBox.add(lblEmpty);
            bodyGrid.add(emptyBox);
        } else {
            for (String shiftName : shiftRows) {
                JPanel rowPanel = new JPanel(new GridBagLayout());
                rowPanel.setBackground(CARD_BG);
                rowPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridy = 0;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.weighty = 1.0;

                JPanel shiftLabelCell = new JPanel(new BorderLayout());
                shiftLabelCell.setBackground(BLUE_TINT);
                shiftLabelCell.setPreferredSize(new Dimension(115, 118));
                shiftLabelCell.setMinimumSize(new Dimension(115, 118));
                shiftLabelCell.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_LIGHT));

                JLabel lblShift = new JLabel(shiftName, SwingConstants.CENTER);
                lblShift.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblShift.setForeground(BLUE_DARK);
                shiftLabelCell.add(lblShift, BorderLayout.CENTER);

                gbc.gridx = 0;
                gbc.weightx = 0;
                rowPanel.add(shiftLabelCell, gbc);

                for (int d = 0; d < 7; d++) {
                    LocalDate dayDate = weekStart.plusDays(d);
                    boolean isToday = dayDate.equals(today);
                    List<CaLamViecItem> cellItems = itemsForShiftAndDate(weekItems, shiftName, dayDate);

                    JPanel slotCell = new JPanel();
                    slotCell.setLayout(new BoxLayout(slotCell, BoxLayout.Y_AXIS));
                    slotCell.setBackground(isToday ? BLUE_TINT : CARD_BG);
                    slotCell.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 0, d < 6 ? 1 : 0, BORDER_LIGHT),
                            new EmptyBorder(6, 6, 6, 6)));
                    slotCell.setPreferredSize(new Dimension(0, 118));

                    for (CaLamViecItem item : cellItems) {
                        slotCell.add(createTimetableCard(item));
                        slotCell.add(Box.createVerticalStrut(5));
                    }

                    gbc.gridx = d + 1;
                    gbc.weightx = 1.0;
                    rowPanel.add(slotCell, gbc);
                }

                bodyGrid.add(rowPanel);
            }
        }

        JScrollPane scroll = new JScrollPane(bodyGrid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        tableContainer.add(scroll, BorderLayout.CENTER);
        timetableGridHost.add(tableContainer, BorderLayout.CENTER);
        timetableGridHost.revalidate();
        timetableGridHost.repaint();
    }

    private List<CaLamViecItem> itemsForShiftAndDate(List<CaLamViecItem> items, String shiftRow, LocalDate date) {
        List<CaLamViecItem> list = new ArrayList<>();
        for (CaLamViecItem item : items) {
            if (date.equals(item.ngayTruc) && shiftRow.equalsIgnoreCase(item.caLam.trim())) {
                list.add(item);
            }
        }
        return list;
    }

    private JPanel createTimetableCard(CaLamViecItem item) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
                g2.setColor(new Color(147, 197, 253));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
                g2.setColor(BLUE_PRIMARY);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BLUE_TINT_ALT);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(5, 9, 5, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String displayName = item.tenNhanVien.isEmpty() ? item.maNhanVien : item.tenNhanVien;
        JLabel lblName = new JLabel(displayName);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblName.setForeground(BLUE_DARK);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);

        String sub = (item.chucVu.isEmpty() ? "" : item.chucVu + " • ")
                + (item.caLam.isEmpty() ? "" : item.caLam);
        JLabel lblSub = new JLabel(sub.isEmpty() ? item.trangThai : sub);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(TEXT_DARK);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblName);
        card.add(Box.createVerticalStrut(1));
        card.add(lblSub);

        card.setToolTipText(String.format(
                "Mã lịch: %s | NV: %s (%s) | Chức vụ: %s | Ca: %s | Trạng thái: %s",
                item.maLich, item.tenNhanVien, item.maNhanVien, item.chucVu, item.caLam, item.trangThai));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(191, 219, 254));
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(BLUE_TINT_ALT);
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                String info = String.format(
                        "Mã lịch: %s%nMã nhân viên: %s%nTên nhân viên: %s%nChức vụ: %s%nNgày trực: %s%nCa làm: %s%nTrạng thái: %s",
                        item.maLich,
                        item.maNhanVien,
                        item.tenNhanVien,
                        item.chucVu,
                        item.ngayTruc == null ? "--" : item.ngayTruc.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        item.caLam,
                        item.trangThai);
                JOptionPane.showMessageDialog(
                        ManHinhTraCuuLichLamViec.this,
                        info,
                        "Chi tiết ca làm việc",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        return card;
    }
}