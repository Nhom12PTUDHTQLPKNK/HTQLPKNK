package views;

import controllers.TruongChonNgay;
import models.dao.DuLieuThamChieuDAO;
import models.dao.LichLamViecDAO;
import models.entity.LichLamViec;
import sql.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ManHinhPhanCaLamViec extends JPanel {

    private static final Color BG_CANVAS = new Color(243, 248, 253);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 29, 69);
    private static final Color BORDER_LIGHT = new Color(224, 233, 243);
    private static final Color MUTED = new Color(91, 112, 145);

    private static final Color BLUE_PRIMARY = new Color(37, 99, 235);
    private static final Color BLUE_DARK = new Color(29, 78, 216);
    private static final Color BLUE_HOVER = new Color(29, 78, 216);
    private static final Color BLUE_TINT = new Color(239, 246, 255);
    private static final Color BLUE_TINT_ALT = new Color(219, 234, 254);

    private static final Color GREEN_ACCENT = new Color(22, 163, 74);
    private static final Color ORANGE_ACCENT = new Color(217, 119, 6);
    private static final Color RED_ACCENT = new Color(220, 38, 38);
    private static final Color SLATE_ACCENT = new Color(74, 88, 105);

    private JTextField txtShiftId;
    private JComboBox<NhanVienItem> cbStaff;
    private TruongChonNgay txtDate;
    private JComboBox<MucCaLamViec> cbShiftTime;
    private JButton btnCreate, btnUpdate, btnDelete, btnClear;
    private final LichLamViecDAO scheduleDAO = new LichLamViecDAO();

    private LocalDate currentWeekStart;
    private JLabel lblWeekTitle;
    private JPanel gridWeekPanel;
    private boolean isEditing = false;

    public static class NhanVienItem {
        private final String maNhanVien;
        private final String tenNhanVien;
        private final String chucVu;

        public NhanVienItem(String maNhanVien, String tenNhanVien, String chucVu) {
            this.maNhanVien = maNhanVien == null ? "" : maNhanVien.trim();
            this.tenNhanVien = tenNhanVien == null ? "" : tenNhanVien.trim();
            this.chucVu = chucVu == null ? "" : chucVu.trim();
        }

        public String getMaNhanVien() {
            return maNhanVien;
        }

        public String getMaNhanVienValue() {
            return maNhanVien;
        }

        public String getTenNhanVien() {
            return tenNhanVien;
        }

        public String getChucVu() {
            return chucVu;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder(maNhanVien);
            if (!tenNhanVien.isEmpty()) {
                sb.append(" - ").append(tenNhanVien);
            }
            if (!chucVu.isEmpty()) {
                sb.append(" (").append(chucVu).append(")");
            }
            return sb.toString();
        }
    }

    public static class MucCaLamViec {
        private String gioBatDau;
        private String gioKetThuc;

        public MucCaLamViec(String gioBatDau, String gioKetThuc) {
            this.gioBatDau = gioBatDau;
            this.gioKetThuc = gioKetThuc;
        }

        public String getGioBatDau() {
            return gioBatDau;
        }

        public String getGioKetThuc() {
            return gioKetThuc;
        }

        @Override
        public String toString() {
            return "Ca trực: " + gioBatDau + " - " + gioKetThuc;
        }
    }

    public ManHinhPhanCaLamViec() {
        currentWeekStart = LocalDate.now().with(WeekFields.of(Locale.getDefault()).dayOfWeek(), 1);

        setLayout(new BorderLayout(0, 12));
        setBackground(BG_CANVAS);
        setBorder(new EmptyBorder(18, 24, 18, 24));

        add(createHeaderPanel(), BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new BorderLayout(12, 0));
        centerContainer.setOpaque(false);

        JPanel weekContainerCard = createCardPanel();
        weekContainerCard.setLayout(new BorderLayout(0, 8));
        weekContainerCard.setBorder(new EmptyBorder(12, 12, 10, 12));

        gridWeekPanel = new JPanel(new GridLayout(1, 7, 8, 0));
        gridWeekPanel.setOpaque(false);
        weekContainerCard.add(gridWeekPanel, BorderLayout.CENTER);

        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 4));
        legendPanel.setOpaque(false);
        legendPanel.add(createLegendItem(BLUE_TINT_ALT, new Color(147, 197, 253), "Đã xếp lịch (Có thể sửa/xóa)"));
        legendPanel.add(createLegendItem(new Color(238, 242, 246), new Color(185, 198, 210), "Đã làm / Đang làm (Khóa CRUD)"));
        weekContainerCard.add(legendPanel, BorderLayout.SOUTH);

        centerContainer.add(weekContainerCard, BorderLayout.CENTER);
        centerContainer.add(createFormPanel(), BorderLayout.EAST);

        add(centerContainer, BorderLayout.CENTER);

        renderWeekGrid();
        clearForm();
    }

    private JPanel createHeaderPanel() {
        JPanel headerCard = new JPanel(new BorderLayout(12, 0)) {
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

        headerCard.setOpaque(false);
        headerCard.setBorder(new EmptyBorder(10, 18, 10, 18));
        headerCard.setPreferredSize(new Dimension(0, 70));

        JPanel titleBox = new JPanel(new GridBagLayout());
        titleBox.setOpaque(false);

        GridBagConstraints titleGbc = new GridBagConstraints();
        titleGbc.anchor = GridBagConstraints.WEST;

        JLabel lblIcon = new JLabel();
        ImageIcon titleIcon = loadImage("/img/rang-tiepnhan.png", 52, 52);
        lblIcon.setPreferredSize(new Dimension(52, 52));

        if (titleIcon != null) {
            lblIcon.setIcon(titleIcon);
        } else {
            lblIcon.setText("🦷");
            lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        }

        titleGbc.gridx = 0;
        titleGbc.gridy = 0;
        titleGbc.gridheight = 2;
        titleGbc.insets = new Insets(0, 0, 0, 12);
        titleBox.add(lblIcon, titleGbc);

        JLabel lblTitle = new JLabel("Phân Ca Lịch Làm Việc");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(TEXT_DARK);

        titleGbc.gridx = 1;
        titleGbc.gridy = 0;
        titleGbc.gridheight = 1;
        titleGbc.insets = new Insets(0, 0, 0, 0);
        titleBox.add(lblTitle, titleGbc);

        JLabel lblSubtitle = new JLabel("Xếp ca, cập nhật và quản lý lịch trực theo tuần");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(MUTED);

        titleGbc.gridx = 1;
        titleGbc.gridy = 1;
        titleGbc.insets = new Insets(2, 0, 0, 0);
        titleBox.add(lblSubtitle, titleGbc);

        headerCard.add(titleBox, BorderLayout.WEST);

        JPanel navWeekPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        navWeekPanel.setOpaque(false);

        JButton btnPrev = createStaticButton("‹", CARD_BG, TEXT_DARK, BLUE_TINT, true, 38);
        btnPrev.addActionListener(e -> {
            currentWeekStart = currentWeekStart.minusWeeks(1);
            updateWeekHeader();
            renderWeekGrid();
        });

        lblWeekTitle = new JLabel();
        lblWeekTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblWeekTitle.setForeground(TEXT_DARK);
        lblWeekTitle.setBorder(new EmptyBorder(0, 6, 0, 6));
        updateWeekHeader();

        JButton btnNext = createStaticButton("›", CARD_BG, TEXT_DARK, BLUE_TINT, true, 38);
        btnNext.addActionListener(e -> {
            currentWeekStart = currentWeekStart.plusWeeks(1);
            updateWeekHeader();
            renderWeekGrid();
        });

        JButton btnToday = createStaticButton("Tuần này", BLUE_PRIMARY, Color.WHITE, BLUE_HOVER, false, 92);
        btnToday.addActionListener(e -> {
            currentWeekStart = LocalDate.now().with(
                    WeekFields.of(Locale.getDefault()).dayOfWeek(), 1);
            updateWeekHeader();
            renderWeekGrid();
        });

        navWeekPanel.add(btnPrev);
        navWeekPanel.add(lblWeekTitle);
        navWeekPanel.add(btnNext);
        navWeekPanel.add(Box.createHorizontalStrut(6));
        navWeekPanel.add(btnToday);

        headerCard.add(navWeekPanel, BorderLayout.EAST);

        return headerCard;
    }

    private JPanel createCardPanel() {
        return new JPanel() {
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
    }

    private ImageIcon loadImage(String path, int width, int height) {
        try {
            java.net.URL imageURL = getClass().getResource(path);
            if (imageURL == null) {
                return null;
            }
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }

    private JPanel createLegendItem(Color fillColor, Color borderColor, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);

        JPanel colorBox = new JPanel();
        colorBox.setBackground(fillColor);
        colorBox.setPreferredSize(new Dimension(16, 16));
        colorBox.setBorder(BorderFactory.createLineBorder(borderColor));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_DARK);

        item.add(colorBox);
        item.add(lbl);
        return item;
    }

    private void updateWeekHeader() {
        LocalDate weekEnd = currentWeekStart.plusDays(6);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        lblWeekTitle.setText(currentWeekStart.format(fmt) + " – " + weekEnd.format(fmt));
    }

    private void renderWeekGrid() {
        gridWeekPanel.removeAll();

        List<LichLamViec> schedules = scheduleDAO.getAllLichLamViec();
        String[] weekDays = {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"};

        for (int i = 0; i < 7; i++) {
            LocalDate date = currentWeekStart.plusDays(i);
            JPanel dayColumn = createDayColumn(weekDays[i], date, schedules);
            gridWeekPanel.add(dayColumn);
        }

        gridWeekPanel.revalidate();
        gridWeekPanel.repaint();
    }

    private JPanel createDayColumn(String dayName, LocalDate date, List<LichLamViec> allSchedules) {
        boolean isToday = LocalDate.now().equals(date);

        JPanel column = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isToday ? BLUE_TINT : new Color(249, 251, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(isToday ? new Color(147, 197, 253) : BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        column.setOpaque(false);
        column.setLayout(new BorderLayout());
        column.setBorder(new EmptyBorder(10, 8, 10, 8));
        column.setMinimumSize(new Dimension(80, 300));

        JPanel colHeader = new JPanel();
        colHeader.setLayout(new BoxLayout(colHeader, BoxLayout.Y_AXIS));
        colHeader.setOpaque(false);

        JLabel lblName = new JLabel(dayName, SwingConstants.CENTER);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblName.setForeground(isToday ? BLUE_DARK : MUTED);
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNum = new JLabel(date.format(DateTimeFormatter.ofPattern("dd/MM")), SwingConstants.CENTER);
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNum.setForeground(isToday ? BLUE_DARK : TEXT_DARK);
        lblNum.setAlignmentX(Component.CENTER_ALIGNMENT);

        colHeader.add(lblName);
        colHeader.add(Box.createVerticalStrut(2));
        colHeader.add(lblNum);
        colHeader.add(Box.createVerticalStrut(8));
        column.add(colHeader, BorderLayout.NORTH);

        JPanel shiftsBox = new JPanel();
        shiftsBox.setLayout(new BoxLayout(shiftsBox, BoxLayout.Y_AXIS));
        shiftsBox.setOpaque(false);

        for (LichLamViec s : allSchedules) {
            if (s.getNgayLamViec() != null && s.getNgayLamViec().toLocalDate().equals(date)) {
                JComponent shiftChip = createShiftChip(s);
                shiftsBox.add(Box.createVerticalStrut(6));
                shiftsBox.add(shiftChip);
            }
        }

        JScrollPane shiftScroll = new JScrollPane(shiftsBox);
        shiftScroll.setBorder(null);
        shiftScroll.setOpaque(false);
        shiftScroll.getViewport().setOpaque(false);
        shiftScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        shiftScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        column.add(shiftScroll, BorderLayout.CENTER);

        column.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        column.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                LocalDate ngayMai = LocalDate.now().plusDays(1);
                if (!isEditing && (date.isEqual(ngayMai) || date.isAfter(ngayMai))) {
                    txtDate.setText(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            }
        });

        return column;
    }

    private String[] getStaffInfo(String maNhanVien) {
        try {
            return new DuLieuThamChieuDAO().getStaffInfo(maNhanVien);
        } catch (Exception ignored) {
            return new String[]{maNhanVien, "Nhân viên"};
        }
    }

    private void loadStaffComboBox(JComboBox<NhanVienItem> comboBox) {
        comboBox.removeAllItems();
        List<NhanVienItem> staffList = new ArrayList<>();

        String[] candidateQueries = {
                "SELECT maNhanVien, tenNhanVien, chucVu FROM NhanVien ORDER BY maNhanVien",
                "SELECT MaNhanVien, TenNhanVien, ChucVu FROM NhanVien ORDER BY MaNhanVien",
                "SELECT * FROM NhanVien"
        };

        for (String sql : candidateQueries) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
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
                    String maNV = pickCol(rs, colMap, new String[]{"manhanvien", "manv", "ma"}, 1);
                    String tenNV = pickCol(rs, colMap, new String[]{"tennhanvien", "hoten", "tennv", "ten"}, 2);
                    String chucVu = pickCol(rs, colMap, new String[]{"chucvu", "vaitro"}, 3);
                    if (!maNV.isEmpty()) {
                        staffList.add(new NhanVienItem(maNV, tenNV, chucVu));
                    }
                }
                if (!staffList.isEmpty()) {
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        if (staffList.isEmpty()) {
            for (LichLamViec s : scheduleDAO.getAllLichLamViec()) {
                String maNV = s.getMaNhanVienValue() == null ? "" : s.getMaNhanVienValue().trim();
                if (!maNV.isEmpty() && !containsStaff(staffList, maNV)) {
                    String[] info = getStaffInfo(maNV);
                    staffList.add(new NhanVienItem(maNV, info[0], info[1]));
                }
            }
        }

        for (NhanVienItem item : staffList) {
            comboBox.addItem(item);
        }
    }

    private boolean containsStaff(List<NhanVienItem> list, String maNV) {
        for (NhanVienItem item : list) {
            if (maNV.equalsIgnoreCase(item.getMaNhanVienValue())) {
                return true;
            }
        }
        return false;
    }

    private String pickCol(ResultSet rs, Map<String, Integer> colMap, String[] keys, int fallbackIdx) {
        for (String k : keys) {
            Integer idx = colMap.get(k.toLowerCase());
            if (idx != null) {
                Object v = readValue(rs, idx);
                if (v != null) {
                    return v.toString().trim();
                }
            }
        }
        Object fb = readValue(rs, fallbackIdx);
        return fb == null ? "" : fb.toString().trim();
    }

    private Object readValue(ResultSet rs, int idx) {
        try {
            return rs.getObject(idx);
        } catch (SQLException ex) {
            return null;
        }
    }

    private void selectStaffById(String maNhanVien) {
        if (maNhanVien == null || maNhanVien.trim().isEmpty()) {
            if (cbStaff.getItemCount() > 0) {
                cbStaff.setSelectedIndex(0);
            }
            return;
        }
        String target = maNhanVien.trim();
        for (int i = 0; i < cbStaff.getItemCount(); i++) {
            NhanVienItem item = cbStaff.getItemAt(i);
            if (item != null && target.equalsIgnoreCase(item.getMaNhanVienValue())) {
                cbStaff.setSelectedIndex(i);
                return;
            }
        }
        String[] info = getStaffInfo(target);
        NhanVienItem custom = new NhanVienItem(target, info[0], info[1]);
        cbStaff.addItem(custom);
        cbStaff.setSelectedItem(custom);
    }

    private String getSelectedStaffId() {
        Object sel = cbStaff.getSelectedItem();
        if (sel instanceof NhanVienItem) {
            return ((NhanVienItem) sel).getMaNhanVienValue().trim();
        }
        return sel == null ? "" : sel.toString().trim();
    }

    private JComponent createShiftChip(LichLamViec s) {
        String status = s.getTrangThai() != null ? s.getTrangThai().trim() : "";
        boolean isDone = status.equals("Đã làm");
        boolean isInProgress = status.equals("Đang làm");
        boolean isLocked = isDone || isInProgress;

        final Color cardBg;
        final Color hoverBg;
        final Color cardBorder;
        final Color barColor;
        final Color statusColor;
        final String statusIcon;

        if (isDone) {
            cardBg = new Color(232, 246, 238);
            hoverBg = new Color(216, 240, 226);
            cardBorder = new Color(155, 205, 170);
            barColor = new Color(22, 163, 74);
            statusColor = new Color(22, 101, 52);
            statusIcon = "✓";
        } else if (isInProgress) {
            cardBg = new Color(238, 242, 246);
            hoverBg = new Color(226, 232, 240);
            cardBorder = new Color(185, 198, 210);
            barColor = new Color(100, 116, 139);
            statusColor = new Color(71, 85, 105);
            statusIcon = "🔒";
        } else {
            cardBg = BLUE_TINT_ALT;
            hoverBg = new Color(191, 219, 254);
            cardBorder = new Color(147, 197, 253);
            barColor = BLUE_PRIMARY;
            statusColor = BLUE_DARK;
            statusIcon = "●";
        }

        final Color[] activeFill = {cardBg};

        JPanel chipPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(activeFill[0]);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                g2.setColor(cardBorder);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.setColor(barColor);
                g2.fillRoundRect(0, 0, 4, getHeight(), 4, 4);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        chipPanel.setOpaque(false);
        chipPanel.setBorder(new EmptyBorder(8, 8, 8, 6));
        chipPanel.setPreferredSize(new Dimension(100, 106));
        chipPanel.setMinimumSize(new Dimension(70, 106));
        chipPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));

        String[] staffInfo = getStaffInfo(s.getMaNhanVienValue());
        String hoTen = staffInfo[0];
        String chucVu = staffInfo[1];
        String thoiGian = s.getGioBatDau() + " - " + s.getGioKetThuc();

        String colorHex = String.format(
                "#%02X%02X%02X",
                statusColor.getRed(),
                statusColor.getGreen(),
                statusColor.getBlue());

        JLabel lblInfo = new JLabel(
                "<html><center>"
                        + "<b>" + hoTen + "</b><br>"
                        + "<font size='2' color='#5B7091'>" + chucVu + "</font><br>"
                        + "<font size='2' color='#1D4ED8'><b>" + thoiGian + "</b></font><br>"
                        + "<font color='" + colorHex + "'><b>" + statusIcon + " " + status + "</b></font>"
                        + "</center></html>");

        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInfo.setHorizontalAlignment(SwingConstants.CENTER);

        chipPanel.add(lblInfo, BorderLayout.CENTER);
        chipPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        chipPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                activeFill[0] = hoverBg;
                chipPanel.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                activeFill[0] = cardBg;
                chipPanel.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                txtShiftId.setText(s.getMaLichLamViec());
                txtShiftId.setEnabled(false);
                selectStaffById(s.getMaNhanVienValue());

                for (int i = 0; i < cbShiftTime.getItemCount(); i++) {
                    MucCaLamViec item = cbShiftTime.getItemAt(i);
                    if (item.getGioBatDau().trim().equalsIgnoreCase(s.getGioBatDau().trim())
                            && item.getGioKetThuc().trim().equalsIgnoreCase(s.getGioKetThuc().trim())) {
                        cbShiftTime.setSelectedIndex(i);
                        break;
                    }
                }

                if (s.getNgayLamViec() != null) {
                    txtDate.setText(s.getNgayLamViec().toLocalDate().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }

                isEditing = true;
                btnCreate.setEnabled(false);

                if (isLocked) {
                    cbStaff.setEnabled(false);
                    cbShiftTime.setEnabled(false);
                    txtDate.setEditable(false);
                    btnUpdate.setEnabled(false);
                    btnDelete.setEnabled(false);
                } else {
                    cbStaff.setEnabled(true);
                    cbShiftTime.setEnabled(true);
                    txtDate.setEditable(true);
                    btnUpdate.setEnabled(true);
                    btnDelete.setEnabled(true);
                }
            }
        });

        return chipPanel;
    }

    private void loadShiftTimeComboBox(JComboBox<MucCaLamViec> comboBox) {
        comboBox.removeAllItems();
        boolean loadedFromDB = false;
        try {
            for (String[] time : new DuLieuThamChieuDAO().getShiftTimes()) {
                comboBox.addItem(new MucCaLamViec(time[0], time[1]));
                loadedFromDB = true;
            }
        } catch (Exception ignored) {
        }

        if (!loadedFromDB) {
            comboBox.addItem(new MucCaLamViec("08:00", "12:00"));
            comboBox.addItem(new MucCaLamViec("13:30", "17:30"));
            comboBox.addItem(new MucCaLamViec("18:00", "21:00"));
        }
    }

    private JPanel createFormPanel() {
        JPanel panel = createCardPanel();
        panel.setPreferredSize(new Dimension(325, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Quản lý phân công lịch");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(16));

        txtShiftId = addField(panel, "Mã phân ca (Tự động):");
        txtShiftId.setEnabled(false);

        panel.add(createFieldLabel("Nhân viên trực:"));
        panel.add(Box.createVerticalStrut(5));

        cbStaff = new JComboBox<>();
        loadStaffComboBox(cbStaff);
        cbStaff.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbStaff.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbStaff.setPreferredSize(new Dimension(280, 38));
        cbStaff.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbStaff.setBackground(Color.WHITE);
        panel.add(cbStaff);
        panel.add(Box.createVerticalStrut(14));

        JLabel lblShift = createFieldLabel("Chọn ca trực (Giờ BĐ - KT):");
        panel.add(lblShift);
        panel.add(Box.createVerticalStrut(5));

        cbShiftTime = new JComboBox<>();
        loadShiftTimeComboBox(cbShiftTime);
        cbShiftTime.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbShiftTime.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbShiftTime.setPreferredSize(new Dimension(280, 38));
        cbShiftTime.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbShiftTime.setBackground(Color.WHITE);
        panel.add(cbShiftTime);
        panel.add(Box.createVerticalStrut(14));

        txtDate = addDatePickerField(panel, "Ngày trực (dd/MM/yyyy):");

        btnCreate = createActionButton("Tạo lịch", GREEN_ACCENT, Color.WHITE, new Color(21, 128, 61), false, Integer.MAX_VALUE, 40);
        btnCreate.addActionListener(e -> performCreate());
        panel.add(btnCreate);
        panel.add(Box.createVerticalStrut(9));

        btnUpdate = createActionButton("Cập nhật", ORANGE_ACCENT, Color.WHITE, new Color(180, 83, 9), false, Integer.MAX_VALUE, 40);
        btnUpdate.addActionListener(e -> performUpdate());
        panel.add(btnUpdate);
        panel.add(Box.createVerticalStrut(9));

        btnDelete = createActionButton("Xóa lịch", RED_ACCENT, Color.WHITE, new Color(185, 28, 28), false, Integer.MAX_VALUE, 40);
        btnDelete.addActionListener(e -> performDelete());
        panel.add(btnDelete);
        panel.add(Box.createVerticalStrut(9));

        btnClear = createActionButton("Làm mới", SLATE_ACCENT, Color.WHITE, new Color(54, 65, 78), false, Integer.MAX_VALUE, 40);
        btnClear.addActionListener(e -> clearForm());
        panel.add(btnClear);

        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField addField(JPanel p, String labelText) {
        p.add(createFieldLabel(labelText));
        p.add(Box.createVerticalStrut(5));

        JTextField t = new JTextField();
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setPreferredSize(new Dimension(280, 38));
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(5, 10, 5, 10)));

        p.add(t);
        p.add(Box.createVerticalStrut(14));
        return t;
    }

    private TruongChonNgay addDatePickerField(JPanel p, String labelText) {
        p.add(createFieldLabel(labelText));
        p.add(Box.createVerticalStrut(4));
        TruongChonNgay dp = new TruongChonNgay();
        dp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        dp.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(dp);
        p.add(Box.createVerticalStrut(14));
        return dp;
    }

    private void performCreate() {
        String id = txtShiftId.getText().trim();
        String employeeId = getSelectedStaffId();
        MucCaLamViec selectedShift = (MucCaLamViec) cbShiftTime.getSelectedItem();
        String date = txtDate.getText().trim();

        if (employeeId.isEmpty() || date.isEmpty() || selectedShift == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ nhân viên, ca trực và ngày trực!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate workDate = BoCongCuGiaoDien.parseDate(date);
            if (workDate == null) {
                throw new DateTimeParseException("empty", date, 0);
            }

            LocalDate ngayMai = LocalDate.now().plusDays(1);
            if (workDate.isBefore(ngayMai)) {
                JOptionPane.showMessageDialog(this, "Chỉ được phép xếp lịch từ ngày hôm sau trở đi (" + ngayMai.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " trở đi)!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LichLamViec schedule = new LichLamViec(id, new models.entity.NhanVien(employeeId), java.sql.Date.valueOf(workDate),
                    selectedShift.getGioBatDau(), selectedShift.getGioKetThuc(), "Đã xếp lịch");

            boolean saved = scheduleDAO.insert(schedule);
            if (!saved) {
                throw new SQLException("Không thể lưu lịch làm việc vào cơ sở dữ liệu.");
            }

            clearForm();
            renderWeekGrid();
            JOptionPane.showMessageDialog(this, "Đã tạo lịch phân công thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày trực phải đúng định dạng dd/MM/yyyy.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void performUpdate() {
        String id = txtShiftId.getText().trim();
        String employeeId = getSelectedStaffId();
        MucCaLamViec selectedShift = (MucCaLamViec) cbShiftTime.getSelectedItem();
        String date = txtDate.getText().trim();

        if (employeeId.isEmpty() || date.isEmpty() || selectedShift == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn lịch cần cập nhật thông tin!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate workDate = BoCongCuGiaoDien.parseDate(date);
            if (workDate == null) {
                throw new DateTimeParseException("empty", date, 0);
            }

            LocalDate ngayMai = LocalDate.now().plusDays(1);
            if (workDate.isBefore(ngayMai)) {
                JOptionPane.showMessageDialog(this, "Ngày trực cập nhật phải từ ngày hôm sau trở đi!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LichLamViec schedule = new LichLamViec(id, new models.entity.NhanVien(employeeId), java.sql.Date.valueOf(workDate),
                    selectedShift.getGioBatDau(), selectedShift.getGioKetThuc(), "Đã xếp lịch");

            boolean updated = scheduleDAO.update(schedule);
            if (!updated) {
                throw new SQLException("Không thể cập nhật lịch làm việc.");
            }

            clearForm();
            renderWeekGrid();
            JOptionPane.showMessageDialog(this, "Đã cập nhật lịch làm việc thành công!");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày trực phải đúng định dạng dd/MM/yyyy.", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void performDelete() {
        String id = txtShiftId.getText().trim();
        if (id.isEmpty() || !isEditing) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ca trực cần xóa trên lịch!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa ca trực này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = scheduleDAO.delete(id);
                if (!deleted) {
                    throw new SQLException("Không tìm thấy lịch làm việc để xóa.");
                }
                clearForm();
                renderWeekGrid();
                JOptionPane.showMessageDialog(this, "Đã xóa lịch làm việc thành công!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Không thể xóa lịch: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        isEditing = false;
        txtShiftId.setText(scheduleDAO.generateNextId());
        txtShiftId.setEnabled(false);
        loadStaffComboBox(cbStaff);
        if (cbStaff.getItemCount() > 0) {
            cbStaff.setSelectedIndex(0);
        }
        cbStaff.setEnabled(true);
        if (cbShiftTime.getItemCount() > 0) {
            cbShiftTime.setSelectedIndex(0);
        }
        cbShiftTime.setEnabled(true);
        txtDate.setText("");
        txtDate.setEditable(true);

        btnCreate.setEnabled(true);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    private JButton createStaticButton(String text, Color bg, int width) {
        return createActionButton(text, bg, Color.WHITE, bg.darker(), false, width, 36);
    }

    private JButton createStaticButton(
            String text, Color bg, Color fg, Color hoverBg, boolean bordered, int width) {
        return createActionButton(text, bg, fg, hoverBg, bordered, width, 34);
    }

    private JButton createActionButton(
            String text, Color bg, Color fg, Color hoverBg, boolean bordered, int width, int height) {
        JButton btn = new JButton(text) {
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

                Color fill = !isEnabled()
                        ? new Color(203, 213, 225)
                        : (pressed ? hoverBg.darker() : (hovered ? hoverBg : bg));

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                if (bordered) {
                    g2.setColor(new Color(191, 219, 254));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }

                setForeground(!isEnabled() ? new Color(100, 116, 139) : fg);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg);
        if (width != Integer.MAX_VALUE) {
            btn.setPreferredSize(new Dimension(width, height));
        } else {
            btn.setPreferredSize(new Dimension(280, height));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

