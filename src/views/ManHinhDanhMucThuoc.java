package views;

import controllers.NhatKyKiemToan;
import sql.DBConnection;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ManHinhDanhMucThuoc extends JPanel {

    private static final Color BLUE = new Color(11, 95, 204);
    private static final Color BLUE_DARK = new Color(0, 82, 175);
    private static final Color NAVY = new Color(15, 29, 69);
    private static final Color BG = new Color(243, 248, 253);
    private static final Color BORDER = new Color(218, 230, 245);
    private static final Color TEXT = new Color(35, 55, 95);
    private static final Color MUTED = new Color(95, 112, 142);
    private static final Color LIGHT_BLUE = new Color(226, 240, 255);
    private static final Color GREEN = new Color(20, 108, 52);
    private static final Color GREEN_BG = new Color(216, 248, 230);
    private static final Color RED = new Color(168, 28, 38);
    private static final Color RED_BG = new Color(255, 226, 231);
    private static final Color PINK = new Color(174, 35, 86);
    private static final Color PINK_BG = new Color(255, 232, 242);

    private final List<DuLieuThuoc> medicines = new ArrayList<>();
    private final List<DuLieuThuoc> filteredMedicines = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable medicineTable;
    private JComboBox<String> cbGroup, cbForm, cbRoute, cbStatus;
    private JTextField txtSearch;
    private JLabel lblMedicineCode, lblMedicineName, lblActiveIngredient, lblStatus, lblImage, lblRowCount, lblPage;
    private JLabel[] generalValues, dosageValues;
    private JTextArea txtDescription, txtDosageNote, txtIndication, txtCaution;
    private JButton btnPrevious, btnNext;
    private int currentPage = 1, pageSize = 16;
    private DuLieuThuoc selectedMedicine;

    public ManHinhDanhMucThuoc() {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG);
        setBorder(new EmptyBorder(14, 14, 14, 14));

        add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(createFilterCard(), BorderLayout.NORTH);
        content.add(createMainContent(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        loadCategoryFilters();
        loadMedicinesFromDatabase();
        applyFilter();
    }

    private ManHinhDanhMucThuoc(boolean referenceOnly) {
        // Dùng các thành phần CRUD của màn hình này mà không tải danh mục thuốc.
    }

    public static JPanel createToothConditionManagementScreen() {
        return new ManHinhDanhMucThuoc(true).createReferenceManagementScreen(
                "Danh mục tình trạng răng", "", "DanhMucTinhTrangRang",
                "maTinhTrang", "tenTinhTrang", null);
    }

    public JPanel createWorkspaceScreen() {
        JPanel workspace = new JPanel(new BorderLayout(0, 10));
        workspace.setBackground(BG);

        CardLayout pages = new CardLayout();
        JPanel pagePanel = new JPanel(pages);
        pagePanel.setBackground(BG);
        pagePanel.add(this, "MEDICINE_CATALOG");
        pagePanel.add(createReferenceManagementScreen("Danh mục nhóm thuốc", "", "NHOMTHUOC", "MaNhomThuoc", "TenNhomThuoc", "MoTa"), "MEDICINE_GROUPS");
        pagePanel.add(createReferenceManagementScreen("Danh mục dạng bào chế", "", "DANGBAOCHE", "MaDangBaoChe", "TenDangBaoChe", "MoTa"), "MEDICINE_FORMS");
        pagePanel.add(createReferenceManagementScreen("Danh mục cách sử dụng", "", "DUONGDUNG", "MaDuongDung", "TenDuongDung", "MoTa"), "MEDICINE_ROUTES");
        pagePanel.add(new ManHinhLoThuoc(), "MEDICINE_LOTS");

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setOpaque(false);
        menuWrapper.setBorder(new EmptyBorder(10, 14, 0, 14));

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 10, 4, 10)
        ));

        String[][] items = {
            {"Danh mục thuốc", "MEDICINE_CATALOG", ManHinhMenuChinh.VIEW_MEDICINE_CATALOG},
            {"Nhóm thuốc", "MEDICINE_GROUPS", ManHinhMenuChinh.CARD_MEDICINE_GROUPS},
            {"Dạng bào chế", "MEDICINE_FORMS", ManHinhMenuChinh.CARD_MEDICINE_FORMS},
            {"Cách sử dụng", "MEDICINE_ROUTES", ManHinhMenuChinh.CARD_MEDICINE_ROUTES},
            {"Lô hàng", "MEDICINE_LOTS", ManHinhMenuChinh.CARD_MEDICINE_LOTS}
        };

        Map<String, JButton> buttons = new LinkedHashMap<>();
        for (String[] item : items) {
            String shortcutText = ManHinhMenuChinh.getShortcutText(item[2]);
            JButton button = createWorkspaceTabButton(item[0] + " (" + shortcutText + ")");
            button.addActionListener(e -> {
                pages.show(pagePanel, item[1]);
                setWorkspaceMenuActive(buttons, button);
            });
            buttons.put(item[1], button);
            menu.add(button);

            KeyStroke shortcut = ManHinhMenuChinh.getShortcutForCard(item[2]);
            if (shortcut != null) {
                String actionKey = "show." + item[1];
                pagePanel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(shortcut, actionKey);
                pagePanel.getActionMap().put(actionKey, new AbstractAction() {
                    @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                        pages.show(pagePanel, item[1]);
                        setWorkspaceMenuActive(buttons, button);
                    }
                });
            }
        }

        menuWrapper.add(menu, BorderLayout.CENTER);
        workspace.add(menuWrapper, BorderLayout.NORTH);
        workspace.add(pagePanel, BorderLayout.CENTER);
        setWorkspaceMenuActive(buttons, buttons.get("MEDICINE_CATALOG"));
        return workspace;
    }

    private JButton createWorkspaceTabButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getBackground() != null ? getBackground() : Color.WHITE;
                if (getModel().isRollover() && !bg.equals(BLUE)) {
                    bg = LIGHT_BLUE;
                } else if (getModel().isRollover() && bg.equals(BLUE)) {
                    bg = BLUE_DARK;
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void setWorkspaceMenuActive(Map<String, JButton> buttons, JButton selected) {
        for (JButton button : buttons.values()) {
            boolean active = button == selected;
            Color bg = active ? BLUE : Color.WHITE;
            Color fg = active ? Color.WHITE : NAVY;
            button.setBackground(bg);
            button.setForeground(fg);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(active ? BLUE : BORDER, 1),
                    new EmptyBorder(8, 14, 8, 14)
            ));
            button.setBorderPainted(true);
            button.repaint();
        }
    }

    private JPanel createSubBanner(String titleText) {
        JPanel banner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, LIGHT_BLUE,
                        getWidth(), 0, new Color(240, 247, 255)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(NAVY);

        banner.add(title, BorderLayout.WEST);
        return banner;
    }

    private void loadCategoryFilters() {
        loadFilterValues("SELECT TenNhomThuoc FROM NHOMTHUOC WHERE 1=1 ORDER BY TenNhomThuoc", cbGroup,
                new String[]{"Kháng sinh", "Giảm đau - Hạ sốt", "Kháng viêm", "Sát khuẩn", "Gây tê nha khoa", "Corticosteroid"});
        loadFilterValues("SELECT TenDangBaoChe FROM DANGBAOCHE WHERE 1=1 ORDER BY TenDangBaoChe", cbForm,
                new String[]{"Viên nén", "Viên nang", "Dung dịch", "Gel bôi", "Ống tiêm", "Viên sủi"});
        loadFilterValues("SELECT TenDuongDung FROM DUONGDUNG WHERE 1=1 ORDER BY TenDuongDung", cbRoute,
                new String[]{"Đường uống", "Súc miệng", "Dùng ngoài", "Tiêm", "Bôi tại chỗ"});
    }

    private void loadFilterValues(String sql, JComboBox<String> combo, String[] fallback) {
        List<String> values = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) values.add(r.getString(1));
        } catch (SQLException ignored) {
            values.addAll(Arrays.asList(fallback));
        }
        combo.removeAllItems();
        combo.addItem("Tất cả");
        for (String value : values) combo.addItem(value);
        combo.setSelectedIndex(0);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 58));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("", SwingConstants.CENTER);
        ImageIcon logoIcon = loadImage("/img/logo3.png", 60, 60);
        if (logoIcon != null) {
            logo.setIcon(logoIcon);
        } else {
            logo.setText("✚");
            logo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 34));
            logo.setForeground(PINK);
        }

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Danh mục thuốc chuẩn");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(NAVY);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        left.add(logo);
        left.add(titlePanel);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    public JPanel createReferenceManagementScreen(String titleText, String description, String table, String keyColumn,
                                                  String nameColumn, String descriptionColumn) {
        JPanel screen = new JPanel(new BorderLayout(0, 12));
        screen.setBackground(BG);
        screen.setBorder(new EmptyBorder(14, 14, 14, 14));
        screen.add(createSubBanner(titleText), BorderLayout.NORTH);
        screen.add(createReferencePanel(titleText, table, keyColumn, nameColumn, descriptionColumn), BorderLayout.CENTER);
        return screen;
    }

    private JPanel createReferencePanel(String title, String table, String keyColumn, String nameColumn, String descriptionColumn) {
        boolean statusMode = descriptionColumn == null;
        String valueColumn = statusMode ? "trangThai" : descriptionColumn;
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);

        JPanel leftCard = createCard();
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(255, 240, 245));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 14, 10, 14)
        ));
        JLabel heading = new JLabel("Bảng " + title.toLowerCase(Locale.ROOT));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(BLUE_DARK);
        topBar.add(heading, BorderLayout.WEST);
        leftCard.add(topBar, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Mã", "Tên danh mục", statusMode ? "Trạng thái" : "Mô tả"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tableView = new JTable(model);
        styleTable(tableView);
        tableView.getColumnModel().getColumn(0).setPreferredWidth(110);
        tableView.getColumnModel().getColumn(1).setPreferredWidth(210);
        tableView.getColumnModel().getColumn(2).setPreferredWidth(320);

        JScrollPane sp = new JScrollPane(tableView);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        leftCard.add(sp, BorderLayout.CENTER);

        JPanel rightCard = createSideFormCard("Thông tin danh mục");
        JTextField tfKey = createSideInput("", true);
        JTextField tfName = createSideInput("", true);
        JTextField tfDesc = statusMode ? null : createSideInput("", true);
        JComboBox<String> cbActive = statusMode ? new JComboBox<>(new String[]{"Hoạt động", "Ngưng"}) : null;
        JComponent valueInput = statusMode ? cbActive : tfDesc;

        JPanel fieldsPanel = (JPanel) rightCard.getClientProperty("fieldsPanel");
        tfKey.setEditable(false);
        tfKey.setBackground(LIGHT_BLUE);
        tfKey.setText(generateNextReferenceCode(table, keyColumn));
        fieldsPanel.add(createSideFieldGroup("Mã danh mục (tự động)", tfKey));
        fieldsPanel.add(Box.createVerticalStrut(12));
        fieldsPanel.add(createSideFieldGroup("Tên danh mục", tfName));
        fieldsPanel.add(Box.createVerticalStrut(12));
        fieldsPanel.add(createSideFieldGroup(statusMode ? "Trạng thái" : "Mô tả", valueInput));

        final String[] editingOldKey = {null};
        final String[] editingOldName = {null};

        Runnable resetForm = () -> {
            editingOldKey[0] = null;
            editingOldName[0] = null;
            tfKey.setEditable(false);
            tfKey.setBackground(LIGHT_BLUE);
            tfKey.setText(generateNextReferenceCode(table, keyColumn));
            tfName.setText("");
            if (statusMode) cbActive.setSelectedIndex(0);
            else tfDesc.setText("");
            tableView.clearSelection();
        };

        Runnable reload = () -> {
            model.setRowCount(0);
            String sql = "SELECT " + keyColumn + ", " + nameColumn + ", " + valueColumn + " FROM dbo." + table + " ORDER BY " + nameColumn;
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object value = statusMode ? (rs.getBoolean(3) ? "Hoạt động" : "Ngưng") : rs.getString(3);
                    model.addRow(new Object[]{rs.getString(1), rs.getString(2), value});
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(leftCard, "Không tải được " + title + ": " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        };

        tableView.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tableView.getSelectedRow();
            if (row < 0) return;
            int mr = tableView.convertRowIndexToModel(row);
            String k = safe(String.valueOf(model.getValueAt(mr, 0)));
            String n = safe(String.valueOf(model.getValueAt(mr, 1)));
            String d = safe(String.valueOf(model.getValueAt(mr, 2)));
            editingOldKey[0] = k;
            editingOldName[0] = n;
            tfKey.setText(k);
            tfKey.setEditable(false);
            tfKey.setBackground(LIGHT_BLUE);
            tfName.setText(n);
            if (statusMode) cbActive.setSelectedItem(d);
            else tfDesc.setText(d);
        });

        JButton[] sideBtns = (JButton[]) rightCard.getClientProperty("actionButtons");
        JButton btnSave = sideBtns[0];
        JButton btnReset = sideBtns[1];
        JButton btnEdit = sideBtns[2];
        JButton btnDelete = sideBtns[3];

        btnReset.addActionListener(e -> {
            resetForm.run();
            reload.run();
        });

        btnEdit.addActionListener(e -> {
            int row = tableView.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(leftCard, "Chọn một dòng cần sửa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int mr = tableView.convertRowIndexToModel(row);
            editingOldKey[0] = safe(String.valueOf(model.getValueAt(mr, 0)));
            editingOldName[0] = safe(String.valueOf(model.getValueAt(mr, 1)));
            tfKey.setText(editingOldKey[0]);
            tfKey.setEditable(false);
            tfKey.setBackground(LIGHT_BLUE);
            tfName.setText(editingOldName[0]);
            String value = safe(String.valueOf(model.getValueAt(mr, 2)));
            if (statusMode) cbActive.setSelectedItem(value);
            else tfDesc.setText(value);
            tfName.requestFocusInWindow();
        });

        btnSave.addActionListener(e -> {
            String k = tfKey.getText().trim();
            String n = tfName.getText().trim();
            String d = statusMode ? ("Hoạt động".equals(cbActive.getSelectedItem()) ? "1" : "0") : tfDesc.getText().trim();
            if (k.isEmpty() || n.isEmpty()) {
                JOptionPane.showMessageDialog(leftCard, "Mã và tên danh mục không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean isEditing = editingOldKey[0] != null;
            String sql = isEditing
                    ? "UPDATE dbo." + table + " SET " + nameColumn + " = ?, " + valueColumn + " = ? WHERE " + keyColumn + " = ?"
                    : "INSERT INTO dbo." + table + " (" + keyColumn + ", " + nameColumn + ", " + valueColumn + ") VALUES (?, ?, ?)";
            try (Connection conn = DBConnection.getConnection()) {
                boolean autoCommit = conn.getAutoCommit();
                conn.setAutoCommit(false);
                try {
                    if (isEditing) updateDependentNames(conn, table, editingOldName[0], n);
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        if (isEditing) {
                            ps.setString(1, n);
                            setReferenceValue(ps, 2, d, statusMode);
                            ps.setString(3, editingOldKey[0]);
                        } else {
                            ps.setString(1, k);
                            ps.setString(2, n);
                            setReferenceValue(ps, 3, d, statusMode);
                        }
                        ps.executeUpdate();
                    }
                    conn.commit();
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                } finally {
                    conn.setAutoCommit(autoCommit);
                }
                NhatKyKiemToan.event(isEditing ? "UPDATE" : "CREATE", title + " - mã " + k);
                reload.run();
                if (!statusMode) refreshMedicineReferenceData();
                resetForm.run();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(leftCard, "Không thể lưu danh mục: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tableView.getSelectedRow();
            String key = row >= 0 ? String.valueOf(model.getValueAt(tableView.convertRowIndexToModel(row), 0)) : tfKey.getText().trim();
            String name = row >= 0 ? String.valueOf(model.getValueAt(tableView.convertRowIndexToModel(row), 1)) : tfName.getText().trim();
            if (key.isEmpty()) {
                JOptionPane.showMessageDialog(leftCard, "Chọn một dòng cần xóa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (JOptionPane.showConfirmDialog(leftCard, "Xóa mục '" + name + "'?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try (Connection conn = DBConnection.getConnection()) {
                if (isReferenceInUse(conn, table, key, name)) {
                    JOptionPane.showMessageDialog(leftCard, "Không thể xóa vì lựa chọn này đang được dữ liệu khác sử dụng.", "Danh mục đang được sử dụng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo." + table + " WHERE " + keyColumn + " = ?")) {
                    ps.setString(1, key);
                    ps.executeUpdate();
                }
                NhatKyKiemToan.event("DELETE", title + " - mã " + key);
                reload.run();
                if (!statusMode) refreshMedicineReferenceData();
                resetForm.run();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(leftCard, "Không thể xóa mục: " + ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
            }
        });

        reload.run();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.67;
        gbc.insets = new Insets(0, 0, 0, 10);
        split.add(leftCard, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 0, 0, 0);
        split.add(rightCard, gbc);

        return split;
    }

    private String generateNextReferenceCode(String table, String keyColumn) {
        String prefix;
        switch (table) {
            case "NHOMTHUOC": prefix = "NT"; break;
            case "DANGBAOCHE": prefix = "DBC"; break;
            case "DUONGDUNG": prefix = "DD"; break;
            case "DanhMucLoaiDieuTri": prefix = "LDT"; break;
            case "DanhMucTinhTrangRang": prefix = "TTR"; break;
            default: prefix = "DM"; break;
        }

        int maxNumber = 0;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix) + "(\\d+)$", Pattern.CASE_INSENSITIVE);
        String sql = "SELECT " + keyColumn + " FROM dbo." + table;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String code = rs.getString(1);
                if (code == null) continue;
                Matcher matcher = pattern.matcher(code.trim());
                if (matcher.matches()) {
                    try { maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1))); }
                    catch (NumberFormatException ignored) { }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể tạo mã danh mục tự động: " + ex.getMessage(),
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
        return prefix + String.format(Locale.ROOT, "%03d", maxNumber + 1);
    }

    private JPanel createSideFormCard(String titleText) {
        JPanel card = createCard();
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(BLUE_DARK);
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        card.add(fields, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setOpaque(false);

        JButton btnSave = createButton("Lưu", true);
        JButton btnReset = createIconButton("Làm mới", "/img/capnhat.png", "↻", BLUE_DARK, LIGHT_BLUE);
        JButton btnEdit = createIconButton("Sửa", "/img/pen.png", "✎", PINK, PINK_BG);
        JButton btnDelete = createIconButton("Xóa", "/img/xoa.png", "✕", RED, RED_BG);

        Dimension btnSize = new Dimension(0, 38);
        btnSave.setPreferredSize(btnSize);
        btnReset.setPreferredSize(btnSize);
        btnEdit.setPreferredSize(btnSize);
        btnDelete.setPreferredSize(btnSize);

        grid.add(btnSave);
        grid.add(btnReset);
        grid.add(btnEdit);
        grid.add(btnDelete);
        card.add(grid, BorderLayout.SOUTH);

        card.putClientProperty("fieldsPanel", fields);
        card.putClientProperty("actionButtons", new JButton[]{btnSave, btnReset, btnEdit, btnDelete});
        return card;
    }

    private JPanel createSideFieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(BLUE_DARK);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JTextField createSideInput(String text, boolean editable) {
        JTextField field = new JTextField(text);
        field.setEditable(editable);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(editable ? NAVY : MUTED);
        field.setBackground(editable ? Color.WHITE : LIGHT_BLUE);
        field.setPreferredSize(new Dimension(0, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    private void updateDependentNames(Connection conn, String table, String oldName, String newName) throws SQLException {
        String sql = null;
        if ("DanhMucLoaiDieuTri".equals(table)) sql = "UPDATE dbo.DichVu SET loaiDieuTri = ? WHERE loaiDieuTri = ?";
        if ("DanhMucTinhTrangRang".equals(table)) sql = "UPDATE dbo.ChiTietKhamRang SET tinhTrang = ? WHERE tinhTrang = ?";
        if (sql == null || oldName.equals(newName)) return;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setString(2, oldName);
            ps.executeUpdate();
        }
    }

    private void refreshMedicineReferenceData() {
        loadCategoryFilters();
        loadMedicinesFromDatabase();
        applyFilter();
    }

    private static void setReferenceValue(PreparedStatement ps, int index, String value, boolean statusMode) throws SQLException {
        if (statusMode) ps.setBoolean(index, "1".equals(value));
        else ps.setString(index, value);
    }

    private boolean isReferenceInUse(Connection conn, String table, String key, String name) throws SQLException {
        String sourceTable;
        String sourceColumn;
        String sourceValue;
        switch (table) {
            case "NHOMTHUOC": sourceTable = "THUOC"; sourceColumn = "MaNhomThuoc"; sourceValue = key; break;
            case "DANGBAOCHE": sourceTable = "THUOC"; sourceColumn = "MaDangBaoChe"; sourceValue = key; break;
            case "DUONGDUNG": sourceTable = "THUOC"; sourceColumn = "MaDuongDung"; sourceValue = key; break;
            case "DanhMucLoaiDieuTri": sourceTable = "DichVu"; sourceColumn = "loaiDieuTri"; sourceValue = name; break;
            case "DanhMucTinhTrangRang": sourceTable = "ChiTietKhamRang"; sourceColumn = "tinhTrang"; sourceValue = name; break;
            default: return false;
        }
        String sql = "SELECT COUNT(*) FROM dbo." + sourceTable + " WHERE " + sourceColumn + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sourceValue);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    private JPanel createFilterCard() {
        JPanel card = createCard();
        card.setBackground(new Color(255, 240, 245));
        card.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);

        cbGroup = new JComboBox<>(new String[]{
            "Tất cả", "Kháng sinh", "Giảm đau - Hạ sốt", "Kháng viêm", "Sát khuẩn", "Gây tê nha khoa", "Corticosteroid"
        });
        cbForm = new JComboBox<>(new String[]{
            "Tất cả", "Viên nén", "Viên nang", "Dung dịch", "Gel bôi", "Ống tiêm", "Viên sủi"
        });
        cbRoute = new JComboBox<>(new String[]{
            "Tất cả", "Đường uống", "Súc miệng", "Dùng ngoài", "Tiêm", "Bôi tại chỗ"
        });
        cbStatus = new JComboBox<>(new String[]{"Tất cả", "Đang kinh doanh", "Ngừng kinh doanh"});

        styleCombo(cbGroup);
        styleCombo(cbForm);
        styleCombo(cbRoute);
        styleCombo(cbStatus);

        JPanel groupField = createLabeledField("Nhóm thuốc", cbGroup);
        JPanel formField = createLabeledField("Dạng bào chế", cbForm);
        JPanel routeField = createLabeledField("Cách sử dụng", cbRoute);
        JPanel statusField = createLabeledField("Trạng thái", cbStatus);

        Color labelColor = new Color(0, 102, 204);
        Font labelFont = new Font("Segoe UI", Font.BOLD, 17);

        customizeFieldLabel(groupField, labelFont, labelColor);
        customizeFieldLabel(formField, labelFont, labelColor);
        customizeFieldLabel(routeField, labelFont, labelColor);
        customizeFieldLabel(statusField, labelFont, labelColor);

        txtSearch = new JTextField("Tìm theo tên thuốc, hoạt chất, mã...");
        txtSearch.setForeground(new Color(120, 132, 152));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSearch.setBorder(new EmptyBorder(0, 12, 0, 12));

        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSearch.getText().equals("Tìm theo tên thuốc, hoạt chất, mã...")) {
                    txtSearch.setText("");
                    txtSearch.setForeground(NAVY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    txtSearch.setText("Tìm theo tên thuốc, hoạt chất, mã...");
                    txtSearch.setForeground(new Color(120, 132, 152));
                }
            }
        });

        JPanel searchBox = new JPanel(new BorderLayout(6, 0));
        searchBox.setBackground(new Color(243, 248, 253));
        searchBox.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(0, 8, 0, 8)));
        searchBox.setPreferredSize(new Dimension(230, 40));

        java.net.URL searchImgUrl = getClass().getResource("/img/timkiem.png");
        JLabel searchIcon;
        if (searchImgUrl != null) {
            ImageIcon originalIcon = new ImageIcon(searchImgUrl);
            Image scaledImage = originalIcon.getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
            searchIcon = new JLabel(new ImageIcon(scaledImage));
        } else {
            searchIcon = new JLabel("⌕");
        }
        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        searchIcon.setPreferredSize(new Dimension(28, 28));

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(txtSearch, BorderLayout.CENTER);

        JButton btnSearch = createButton("  Tìm kiếm", true);
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSearch.setBackground(PINK);
        btnSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(145, 25, 70), 1),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btnSearch.setPreferredSize(new Dimension(140, 41));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 10);

        gbc.gridx = 0; gbc.weightx = 1; filters.add(groupField, gbc);
        gbc.gridx = 1; filters.add(formField, gbc);
        gbc.gridx = 2; filters.add(routeField, gbc);
        gbc.gridx = 3; filters.add(statusField, gbc);
        gbc.gridx = 4; gbc.weightx = 1.2; filters.add(searchBox, gbc);
        gbc.gridx = 5; gbc.weightx = 0; gbc.insets = new Insets(0, 0, 0, 0); filters.add(btnSearch, gbc);

        card.add(filters, BorderLayout.CENTER);

        cbGroup.addActionListener(e -> applyFilter());
        cbForm.addActionListener(e -> applyFilter());
        cbRoute.addActionListener(e -> applyFilter());
        cbStatus.addActionListener(e -> applyFilter());
        btnSearch.addActionListener(e -> applyFilter());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        return card;
    }

    private void customizeFieldLabel(JPanel fieldPanel, Font font, Color color) {
        for (Component comp : fieldPanel.getComponents()) {
            if (comp instanceof JLabel) {
                comp.setFont(font);
                comp.setForeground(color);
            }
        }
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.gridx = 0; gbc.weightx = 0.67; gbc.insets = new Insets(0, 0, 0, 9);
        main.add(createTableArea(), gbc);

        gbc.gridx = 1; gbc.weightx = 0.33; gbc.insets = new Insets(0, 0, 0, 0);
        main.add(createDetailArea(), gbc);

        return main;
    }

    private JPanel createTableArea() {
        JPanel card = createCard();

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);

        JButton btnAdd = createIconButton("Thêm thuốc", "/img/add.png", "+", PINK, PINK_BG);
        JButton btnEdit = createIconButton("Sửa", "/img/pen.png", "✎", PINK, PINK_BG);
        JButton btnDelete = createIconButton("Xóa", "/img/xoa.png", "✕", RED, RED_BG);
        JButton btnRefresh = createIconButton("Làm mới", "/img/capnhat.png", "↻", BLUE_DARK, LIGHT_BLUE);

        btnAdd.setPreferredSize(new Dimension(145, 42));
        btnEdit.setPreferredSize(new Dimension(105, 42));
        btnDelete.setPreferredSize(new Dimension(105, 42));
        btnRefresh.setPreferredSize(new Dimension(125, 42));

        actions.add(btnAdd);
        actions.add(btnEdit);
        actions.add(btnDelete);
        actions.add(btnRefresh);
        top.add(actions, BorderLayout.NORTH);

        String[] columns = {"Mã thuốc", "Tên thuốc", "Hoạt chất chính", "Nhóm thuốc", "Dạng bào chế", "Cách sử dụng", "Giá nhập (VNĐ)", "Giá bán (VNĐ)", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };

        medicineTable = new JTable(tableModel);
        styleTable(medicineTable);

        int[] widths = {85, 155, 125, 145, 110, 105, 105, 105, 120};
        for (int i = 0; i < widths.length; i++) {
            medicineTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(medicineTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel tableBody = new JPanel(new BorderLayout(0, 10));
        tableBody.setOpaque(false);
        tableBody.add(top, BorderLayout.NORTH);
        tableBody.add(scroll, BorderLayout.CENTER);

        card.add(tableBody, BorderLayout.CENTER);
        card.add(createPaginationPanel(), BorderLayout.SOUTH);

        medicineTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = medicineTable.getSelectedRow();
            if (row < 0) { clearDetail(); return; }
            int modelRow = medicineTable.convertRowIndexToModel(row);
            String code = String.valueOf(tableModel.getValueAt(modelRow, 0));
            DuLieuThuoc medicine = findMedicine(code);
            if (medicine != null) showMedicine(medicine);
        });

        btnAdd.addActionListener(e -> openMedicineDialog(null));

        btnEdit.addActionListener(e -> {
            if (selectedMedicine == null) {
                showSelectMessage();
                return;
            }
            openMedicineDialog(selectedMedicine);
        });

        btnDelete.addActionListener(e -> {
            if (selectedMedicine == null) {
                showSelectMessage();
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa thuốc " + selectedMedicine.name + " (" + selectedMedicine.code + ")?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                deleteMedicine(selectedMedicine.code);
            }
        });

        btnRefresh.addActionListener(e -> loadMedicinesFromDatabase());

        return card;
    }

    private JPanel createPaginationPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 2, 0, 2));

        lblRowCount = new JLabel("Hiển thị 0 thuốc");
        lblRowCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRowCount.setForeground(MUTED);

        JPanel pages = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        pages.setOpaque(false);

        btnPrevious = createPageButton("‹", false);
        lblPage = new JLabel("Trang 1/1");
        lblPage.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPage.setForeground(NAVY);
        btnNext = createPageButton("›", false);

        pages.add(btnPrevious);
        pages.add(lblPage);
        pages.add(btnNext);

        bottom.add(lblRowCount, BorderLayout.WEST);
        bottom.add(pages, BorderLayout.CENTER);

        btnPrevious.addActionListener(e -> { if (currentPage > 1) { currentPage--; updateTable(); } });
        btnNext.addActionListener(e -> { if (currentPage < getTotalPages()) { currentPage++; updateTable(); } });

        return bottom;
    }

    private int getTotalPages() {
        return Math.max(1, (int) Math.ceil(filteredMedicines.size() / (double) pageSize));
    }

    private JPanel createDetailArea() {
        JPanel card = createCard();

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JLabel title = new JLabel("Thông tin thuốc");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(NAVY);

        JButton btnEdit = createIconButton("Sửa", "/img/edit.png", "✎", PINK, PINK_BG);
        btnEdit.setPreferredSize(new Dimension(85, 32));
        btnEdit.addActionListener(e -> {
            if (selectedMedicine == null) {
                showSelectMessage();
            } else {
                openMedicineDialog(selectedMedicine);
            }
        });

        heading.add(title, BorderLayout.WEST);
        heading.add(btnEdit, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(createMedicineSummary());
        body.add(Box.createVerticalStrut(12));
        body.add(createTabs());

        JScrollPane scroll = new JScrollPane(
                body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getViewport().setOpaque(true);
        scroll.setWheelScrollingEnabled(true);

        card.add(heading, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMedicineSummary() {
        JPanel summary = new JPanel(new BorderLayout(12, 0));
        summary.setOpaque(false);
        summary.setPreferredSize(new Dimension(0, 150));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblImage = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblImage.setOpaque(true);
        lblImage.setBackground(new Color(247, 250, 255));
        lblImage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblImage.setForeground(MUTED);
        lblImage.setBorder(BorderFactory.createLineBorder(BORDER));
        lblImage.setPreferredSize(new Dimension(155, 140));
        lblImage.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblImage.setToolTipText("Nhấp để chọn hoặc đổi ảnh thuốc");
        lblImage.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (selectedMedicine == null) {
                    showSelectMessage();
                    return;
                }
                chooseAndSaveMedicineImage(selectedMedicine);
            }
        });

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        lblMedicineCode = new JLabel("Mã thuốc: --");
        lblMedicineCode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMedicineCode.setForeground(BLUE_DARK);
        lblMedicineCode.setOpaque(true);
        lblMedicineCode.setBackground(LIGHT_BLUE);
        lblMedicineCode.setBorder(new EmptyBorder(6, 9, 6, 9));

        lblMedicineName = new JLabel("Chưa chọn thuốc");
        lblMedicineName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblMedicineName.setForeground(BLUE_DARK);

        lblActiveIngredient = new JLabel("Hoạt chất: --");
        lblActiveIngredient.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblActiveIngredient.setForeground(TEXT);

        lblStatus = new JLabel("Chưa chọn thuốc");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(TEXT);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(new Color(235, 240, 248));
        lblStatus.setBorder(new EmptyBorder(5, 9, 5, 9));

        info.add(lblMedicineCode);
        info.add(Box.createVerticalStrut(8));
        info.add(lblMedicineName);
        info.add(Box.createVerticalStrut(7));
        info.add(lblActiveIngredient);
        info.add(Box.createVerticalStrut(9));
        info.add(lblStatus);

        summary.add(lblImage, BorderLayout.WEST);
        summary.add(info, BorderLayout.CENTER);
        return summary;
    }

    private JTabbedPane createTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.setForeground(Color.WHITE);
        tabs.setBackground(NAVY);
        tabs.setOpaque(true);

        tabs.addTab("Thông tin chung", createGeneralTab());
        tabs.addTab("Liều dùng", createDosageTab());
        tabs.addTab("Chỉ định", createIndicationTab());
        tabs.addTab("Lưu ý", createCautionTab());

        tabs.setPreferredSize(new Dimension(0, 500));
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);

        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected int calculateTabWidth(int placement, int index, FontMetrics metrics) {
                return super.calculateTabWidth(placement, index, metrics) + 35;
            }

            @Override
            protected Insets getTabInsets(int placement, int index) {
                return new Insets(12, 18, 12, 18);
            }

            @Override
            protected void installDefaults() {
                super.installDefaults();
                highlight = NAVY;
                lightHighlight = NAVY;
                shadow = NAVY;
                darkShadow = NAVY;
            }

            @Override
            protected void paintTabBackground(Graphics g, int placement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? BLUE_DARK : NAVY);
                g.fillRect(x, y, w - 4, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int placement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            }

            @Override
            protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics, int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                g.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g.setColor(Color.WHITE);
                super.paintText(g, placement, font, metrics, tabIndex, title, textRect, isSelected);
            }
        });

        return tabs;
    }

    private JPanel createGeneralTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(8, 2, 4, 2));

        String[] names = {"Mã thuốc", "Tên thuốc", "Hoạt chất chính", "Nhóm thuốc", "Dạng bào chế", "Cách sử dụng", "Nhà sản xuất", "Nước sản xuất", "Quy cách đóng gói", "Giá nhập (VNĐ)", "Giá bán (VNĐ)", "Trạng thái"};
        generalValues = new JLabel[names.length];
        panel.add(createInfoGrid(names, generalValues), BorderLayout.NORTH);

        JPanel description = createTextInfoBox("Mô tả", 105);
        txtDescription = getTextAreaFromBox(description);
        panel.add(description, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDosageTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 2, 4, 2));

        String[] names = {"Liều dùng người lớn", "Liều dùng trẻ em", "Số lần sử dụng", "Thời gian sử dụng"};
        dosageValues = new JLabel[names.length];
        panel.add(createInfoGrid(names, dosageValues), BorderLayout.NORTH);

        JPanel note = createTextInfoBox("Hướng dẫn sử dụng", 160);
        txtDosageNote = getTextAreaFromBox(note);
        panel.add(note, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createIndicationTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 2, 4, 2));

        JPanel box = createTextInfoBox("Thông tin chỉ định", 240);
        txtIndication = getTextAreaFromBox(box);
        panel.add(box, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createCautionTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 2, 4, 2));

        JPanel box = createTextInfoBox("Chống chỉ định và lưu ý", 240);
        txtCaution = getTextAreaFromBox(box);
        panel.add(box, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createInfoGrid(String[] names, JLabel[] values) {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createLineBorder(BORDER));

        for (int i = 0; i < names.length; i++) {
            JLabel name = new JLabel(names[i]);
            name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            name.setForeground(MUTED);
            name.setOpaque(true);
            name.setBackground(new Color(246, 249, 253));
            name.setBorder(new EmptyBorder(7, 10, 7, 5));

            values[i] = new JLabel("--");
            values[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
            values[i].setForeground(TEXT);
            values[i].setBorder(new EmptyBorder(7, 10, 7, 7));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = i;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 1;
            gbc.gridx = 0; gbc.weightx = 0.38; gbc.insets = new Insets(0, 0, 1, 1);
            grid.add(name, gbc);

            gbc.gridx = 1; gbc.weightx = 0.62; gbc.insets = new Insets(0, 0, 1, 0);
            grid.add(values[i], gbc);
        }
        return grid;
    }

    private JPanel createTextInfoBox(String title, int height) {
        JPanel box = new JPanel(new BorderLayout(0, 8));
        box.setBackground(new Color(247, 250, 255));
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 11, 10, 11)));
        box.setPreferredSize(new Dimension(0, height));
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));

        JLabel heading = new JLabel("▏ " + title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heading.setForeground(NAVY);

        JTextArea area = new JTextArea();
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        box.add(heading, BorderLayout.NORTH);
        box.add(scroll, BorderLayout.CENTER);
        return box;
    }

    private JTextArea getTextAreaFromBox(JPanel box) {
        JScrollPane scroll = (JScrollPane) box.getComponent(1);
        return (JTextArea) scroll.getViewport().getView();
    }

    private void applyFilter() {
        if (tableModel == null) return;

        String group = String.valueOf(cbGroup.getSelectedItem());
        String form = String.valueOf(cbForm.getSelectedItem());
        String route = String.valueOf(cbRoute.getSelectedItem());
        String status = String.valueOf(cbStatus.getSelectedItem());
        String keyword = txtSearch.getText().trim().toLowerCase();

        if (keyword.equals("tìm theo tên thuốc, hoạt chất, mã...")) {
            keyword = "";
        }

        filteredMedicines.clear();
        for (DuLieuThuoc m : medicines) {
            if (!"Tất cả".equals(group) && !group.equals(m.group)) continue;
            if (!"Tất cả".equals(form) && !form.equals(m.form)) continue;
            if (!"Tất cả".equals(route) && !route.equals(m.route)) continue;
            if (!"Tất cả".equals(status) && !status.equals(m.status)) continue;

            String searchData = (safe(m.code) + " " + safe(m.name) + " " + safe(m.activeIngredient)).toLowerCase();
            if (!keyword.isEmpty() && !searchData.contains(keyword)) continue;

            filteredMedicines.add(m);
        }

        currentPage = 1;
        updateTable();
    }

    private void updateTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        int total = filteredMedicines.size();
        int totalPages = getTotalPages();
        if (currentPage > totalPages) currentPage = Math.max(1, totalPages);

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, total);

        for (int i = start; i < end; i++) {
            DuLieuThuoc m = filteredMedicines.get(i);
            tableModel.addRow(new Object[]{m.code, m.name, m.activeIngredient, m.group, m.form, m.route, formatPrice(m.purchasePrice), formatPrice(m.salePrice), m.status});
        }

        lblPage.setText("Trang " + currentPage + "/" + totalPages);
        lblRowCount.setText(total == 0 ? "Hiển thị 0 thuốc trong tổng số 0 thuốc" : "Hiển thị " + (start + 1) + " - " + end + " trong tổng số " + total + " thuốc");
        btnPrevious.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
        btnPrevious.repaint();
        btnNext.repaint();
    }

    public void loadMedicinesFromDatabase() {
        medicines.clear();

        String query =
            "SELECT T.MaThuoc, T.TenThuoc, T.HoatChatChinh, " +
            "N.TenNhomThuoc, DBC.TenDangBaoChe, DD.TenDuongDung, " +
            "T.NhaSanXuat, T.NuocSanXuat, T.QuyCachDongGoi, " +
            "T.MoTa, T.HinhAnh, T.TrangThai, T.GiaNhap, T.GiaBan " +
            "FROM THUOC T " +
            "LEFT JOIN NHOMTHUOC N ON T.MaNhomThuoc = N.MaNhomThuoc " +
            "LEFT JOIN DANGBAOCHE DBC ON T.MaDangBaoChe = DBC.MaDangBaoChe " +
            "LEFT JOIN DUONGDUNG DD ON T.MaDuongDung = DD.MaDuongDung " +
            "ORDER BY T.MaThuoc";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(query);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                DuLieuThuoc m = new DuLieuThuoc();
                m.code = rs.getString("MaThuoc");
                m.name = rs.getString("TenThuoc");
                m.activeIngredient = rs.getString("HoatChatChinh");
                m.group = rs.getString("TenNhomThuoc");
                m.form = rs.getString("TenDangBaoChe");
                m.route = rs.getString("TenDuongDung");
                m.manufacturer = rs.getString("NhaSanXuat");
                m.country = rs.getString("NuocSanXuat");
                m.packageInfo = rs.getString("QuyCachDongGoi");
                m.description = rs.getString("MoTa");
                m.imagePath = rs.getString("HinhAnh");
                m.status = rs.getBoolean("TrangThai") ? "Đang kinh doanh" : "Ngừng kinh doanh";
                m.purchasePrice = rs.getBigDecimal("GiaNhap");
                m.salePrice = rs.getBigDecimal("GiaBan");

                loadDetailDataForMedicine(conn, m);
                medicines.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu thuốc từ CSDL: " + e.getMessage(), "Lỗi SQL", JOptionPane.ERROR_MESSAGE);
        }

        if (medicineTable != null) {
            medicineTable.clearSelection();
        }

        clearDetail();
        applyFilter();
    }

    private String generateNextMedicineCode() {
        String prefix = "TH";
        int width = 3;
        int maxNum = 0;

        Pattern p = Pattern.compile("^([A-Za-z]+?)(\\d+)$");
        for (DuLieuThuoc m : medicines) {
            if (m == null || m.code == null) continue;
            String c = m.code.trim();
            Matcher matcher = p.matcher(c);
            if (matcher.matches()) {
                prefix = matcher.group(1).toUpperCase(Locale.ROOT);
                width = Math.max(width, matcher.group(2).length());
                try {
                    maxNum = Math.max(maxNum, Integer.parseInt(matcher.group(2)));
                } catch (NumberFormatException ignored) { }
            }
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MaThuoc FROM THUOC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String c = rs.getString(1);
                if (c == null) continue;
                Matcher matcher = p.matcher(c.trim());
                if (matcher.matches()) {
                    prefix = matcher.group(1).toUpperCase(Locale.ROOT);
                    width = Math.max(width, matcher.group(2).length());
                    try {
                        maxNum = Math.max(maxNum, Integer.parseInt(matcher.group(2)));
                    } catch (NumberFormatException ignored) { }
                }
            }
        } catch (SQLException ignored) { }

        return prefix + String.format(Locale.ROOT, "%0" + width + "d", maxNum + 1);
    }

    private void loadDetailDataForMedicine(Connection conn, DuLieuThuoc m) {
        m.adultDosage = "";
        m.childDosage = "";
        m.frequency = "";
        m.duration = "";
        m.dosageNote = "";
        m.indication = "";
        m.caution = "";

        String sqlLD = "SELECT DoiTuong, LieuDung, TanSuat, ThoiGianSuDung, HuongDanSuDung FROM THUOCLIEUDUNG WHERE MaThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlLD)) {
            ps.setString(1, m.code);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dt = rs.getString("DoiTuong");
                    String ld = rs.getString("LieuDung");
                    if (dt != null && dt.toLowerCase().contains("trẻ em")) {
                        m.childDosage = appendText(m.childDosage, ld);
                    } else {
                        m.adultDosage = appendText(m.adultDosage, ld);
                    }
                    m.frequency = appendText(m.frequency, rs.getString("TanSuat"));
                    m.duration = appendText(m.duration, rs.getString("ThoiGianSuDung"));
                    m.dosageNote = appendText(m.dosageNote, rs.getString("HuongDanSuDung"));
                }
            }
        } catch (SQLException ignored) { }

        String sqlCD = "SELECT NoiDungChiDinh FROM THUOCCHIDINH WHERE MaThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCD)) {
            ps.setString(1, m.code);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.indication = appendText(m.indication, rs.getString("NoiDungChiDinh"));
                }
            }
        } catch (SQLException ignored) { }

        String sqlLY = "SELECT LoaiLuuY, NoiDung FROM THUOCLUUY WHERE MaThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlLY)) {
            ps.setString(1, m.code);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String loai = rs.getString("LoaiLuuY");
                    String nd = rs.getString("NoiDung");
                    if (nd != null) {
                        m.caution = appendText(m.caution, (loai == null ? "" : loai + ": ") + nd);
                    }
                }
            }
        } catch (SQLException ignored) { }
    }

    private String appendText(String oldText, String newText) {
        if (newText == null || newText.trim().isEmpty()) return oldText;
        if (oldText == null || oldText.trim().isEmpty()) return newText;
        if (oldText.contains(newText)) return oldText;
        return oldText + "\n" + newText;
    }

    private DuLieuThuoc findMedicine(String code) {
        for (DuLieuThuoc m : medicines) {
            if (safe(m.code).equals(code)) return m;
        }
        return null;
    }

    private void showMedicine(DuLieuThuoc m) {
        selectedMedicine = m;

        lblMedicineCode.setText("Mã thuốc: " + safe(m.code));
        lblMedicineName.setText(safe(m.name));
        lblActiveIngredient.setText("Hoạt chất: " + safe(m.activeIngredient));

        boolean active = "Đang kinh doanh".equalsIgnoreCase(m.status);
        lblStatus.setText(active ? "● Đang kinh doanh" : "● Ngừng kinh doanh");
        lblStatus.setForeground(active ? GREEN : RED);
        lblStatus.setBackground(active ? GREEN_BG : PINK_BG);

        String[] general = {safe(m.code), safe(m.name), safe(m.activeIngredient), safe(m.group), safe(m.form), safe(m.route), safe(m.manufacturer), safe(m.country), safe(m.packageInfo), formatPrice(m.purchasePrice), formatPrice(m.salePrice), safe(m.status)};
        for (int i = 0; i < general.length; i++) generalValues[i].setText(general[i]);

        String[] dosage = {safe(m.adultDosage), safe(m.childDosage), safe(m.frequency), safe(m.duration)};
        for (int i = 0; i < dosage.length; i++) dosageValues[i].setText(dosage[i]);

        txtDescription.setText(safe(m.description));
        txtDosageNote.setText(safe(m.dosageNote));
        txtIndication.setText(safe(m.indication));
        txtCaution.setText(safe(m.caution));

        updateSummaryImagePreview(m.imagePath);
    }

    private void updateSummaryImagePreview(String imagePath) {
        lblImage.setIcon(null);
        lblImage.setText("");
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            ImageIcon icon = loadImage(imagePath, 145, 130);
            if (icon != null) {
                lblImage.setIcon(icon);
                return;
            }
        }
        lblImage.setText("Thêm ảnh thuốc");
        lblImage.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblImage.setForeground(BLUE_DARK);
    }

    private void clearDetail() {
        selectedMedicine = null;
        if (lblMedicineCode == null) return;

        lblMedicineCode.setText("Mã thuốc: --");
        lblMedicineName.setText("Chưa chọn thuốc");
        lblActiveIngredient.setText("Hoạt chất: --");
        lblStatus.setText("Chưa chọn thuốc");
        lblStatus.setForeground(TEXT);
        lblStatus.setBackground(new Color(235, 240, 248));

        for (JLabel label : generalValues) label.setText("--");
        for (JLabel label : dosageValues) label.setText("--");

        txtDescription.setText("");
        txtDosageNote.setText("");
        txtIndication.setText("");
        txtCaution.setText("");
        lblImage.setIcon(null);
        lblImage.setText("Chưa có ảnh");
        lblImage.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblImage.setForeground(MUTED);
    }

    private String chooseImageFileAndStore(Component parent, String codeHint) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn ảnh thuốc");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "File ảnh (*.jpg, *.jpeg, *.png, *.gif, *.webp)",
                "jpg", "jpeg", "png", "gif", "webp"
        ));
        int res = chooser.showOpenDialog(parent);
        if (res != JFileChooser.APPROVE_OPTION) return null;

        File selected = chooser.getSelectedFile();
        if (selected == null || !selected.exists()) return null;

        try {
            Path imgDir = Paths.get("src", "img");
            if (!Files.exists(imgDir)) {
                Files.createDirectories(imgDir);
            }
            String fileName = selected.getName();
            String ext = "";
            int dot = fileName.lastIndexOf('.');
            if (dot >= 0) ext = fileName.substring(dot);
            String cleanCode = (codeHint == null || codeHint.trim().isEmpty())
                    ? "thuoc"
                    : codeHint.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
            String targetName = cleanCode + "_" + System.currentTimeMillis() + ext;
            Path targetPath = imgDir.resolve(targetName);
            Files.copy(selected.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return "/img/" + targetName;
        } catch (IOException ex) {
            return selected.getAbsolutePath();
        }
    }

    private void chooseAndSaveMedicineImage(DuLieuThuoc m) {
        String newImgPath = chooseImageFileAndStore(this, m.code);
        if (newImgPath == null || newImgPath.trim().isEmpty()) return;

        String sql = "UPDATE THUOC SET HinhAnh = ? WHERE MaThuoc = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newImgPath);
            ps.setString(2, m.code);
            ps.executeUpdate();
            m.imagePath = newImgPath;
            NhatKyKiemToan.event("UPDATE", "Ảnh thuốc - mã " + m.code);
            updateSummaryImagePreview(newImgPath);
            JOptionPane.showMessageDialog(this, "Đã cập nhật ảnh thuốc thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể lưu ảnh thuốc: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openMedicineDialog(DuLieuThuoc medicine) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                medicine == null ? "Thêm thuốc mới" : "Cập nhật thông tin thuốc", true);
        dialog.setSize(520, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(15, 15, 10, 15));

        String initialCode = medicine != null ? medicine.code : generateNextMedicineCode();
        JTextField tfCode = new JTextField(initialCode);
        tfCode.setEditable(false);
        tfCode.setBackground(LIGHT_BLUE);
        tfCode.setForeground(NAVY);
        tfCode.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JTextField tfName = new JTextField(medicine != null ? medicine.name : "");
        JTextField tfActive = new JTextField(medicine != null ? medicine.activeIngredient : "");

        JComboBox<MucHopChon> cbGroupDialog = new JComboBox<>();
        JComboBox<MucHopChon> cbFormDialog = new JComboBox<>();
        JComboBox<MucHopChon> cbRouteDialog = new JComboBox<>();

        loadComboboxData("SELECT MaNhomThuoc, TenNhomThuoc FROM NHOMTHUOC", cbGroupDialog);
        loadComboboxData("SELECT MaDangBaoChe, TenDangBaoChe FROM DANGBAOCHE", cbFormDialog);
        loadComboboxData("SELECT MaDuongDung, TenDuongDung FROM DUONGDUNG", cbRouteDialog);

        JTextField tfManuf = new JTextField(medicine != null ? medicine.manufacturer : "");
        JTextField tfCountry = new JTextField(medicine != null ? medicine.country : "");
        JTextField tfPurchasePrice = new JTextField(medicine != null && medicine.purchasePrice != null ? medicine.purchasePrice.toPlainString() : "1000");
        JTextField tfSalePrice = new JTextField(medicine != null && medicine.salePrice != null ? medicine.salePrice.toPlainString() : "0");

        formPanel.add(new JLabel("Mã thuốc:"));
        formPanel.add(tfCode);
        formPanel.add(new JLabel("Tên thuốc:"));
        formPanel.add(tfName);
        formPanel.add(new JLabel("Hoạt chất chính:"));
        formPanel.add(tfActive);
        formPanel.add(new JLabel("Nhóm thuốc:"));
        formPanel.add(cbGroupDialog);
        formPanel.add(new JLabel("Dạng bào chế:"));
        formPanel.add(cbFormDialog);
        formPanel.add(new JLabel("Cách sử dụng:"));
        formPanel.add(cbRouteDialog);
        formPanel.add(new JLabel("Nhà sản xuất:"));
        formPanel.add(tfManuf);
        formPanel.add(new JLabel("Nước sản xuất:"));
        formPanel.add(tfCountry);
        formPanel.add(new JLabel("Giá nhập (VNĐ):"));
        formPanel.add(tfPurchasePrice);
        formPanel.add(new JLabel("Giá bán (VNĐ):"));
        formPanel.add(tfSalePrice);

        final String[] chosenImagePath = {medicine != null ? safe(medicine.imagePath) : ""};
        JPanel imageRow = new JPanel(new BorderLayout(10, 0));
        imageRow.setBorder(new EmptyBorder(0, 15, 5, 15));

        JLabel lblPreview = new JLabel(chosenImagePath[0].isEmpty() ? "Chưa có ảnh" : "", SwingConstants.CENTER);
        lblPreview.setPreferredSize(new Dimension(110, 82));
        lblPreview.setOpaque(true);
        lblPreview.setBackground(new Color(247, 250, 255));
        lblPreview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPreview.setForeground(MUTED);
        lblPreview.setBorder(BorderFactory.createLineBorder(BORDER));
        if (!chosenImagePath[0].isEmpty()) {
            ImageIcon ic = loadImage(chosenImagePath[0], 100, 74);
            if (ic != null) lblPreview.setIcon(ic);
            else lblPreview.setText("Chưa có ảnh");
        }

        JTextField tfImagePath = new JTextField(chosenImagePath[0]);
        tfImagePath.setEditable(false);
        tfImagePath.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnChooseImg = createIconButton("Thêm ảnh", "/img/add.png", "+", BLUE_DARK, LIGHT_BLUE);
        btnChooseImg.setPreferredSize(new Dimension(120, 36));
        btnChooseImg.addActionListener(e -> {
            String picked = chooseImageFileAndStore(dialog, tfCode.getText().trim());
            if (picked != null && !picked.trim().isEmpty()) {
                chosenImagePath[0] = picked;
                tfImagePath.setText(picked);
                ImageIcon ic = loadImage(picked, 100, 74);
                if (ic != null) {
                    lblPreview.setText("");
                    lblPreview.setIcon(ic);
                } else {
                    lblPreview.setIcon(null);
                    lblPreview.setText("Đã chọn ảnh");
                }
            }
        });

        JPanel rightImgBox = new JPanel(new BorderLayout(0, 6));
        rightImgBox.add(new JLabel("Hình ảnh thuốc:"), BorderLayout.NORTH);
        rightImgBox.add(tfImagePath, BorderLayout.CENTER);
        rightImgBox.add(btnChooseImg, BorderLayout.EAST);

        imageRow.add(lblPreview, BorderLayout.WEST);
        imageRow.add(rightImgBox, BorderLayout.CENTER);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.add(formPanel, BorderLayout.CENTER);
        centerWrap.add(imageRow, BorderLayout.SOUTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnSave = createButton("Lưu", true);
        JButton btnCancel = createButton("Hủy", false);

        btnSave.addActionListener(e -> {
            String code = tfCode.getText().trim();
            if (code.isEmpty() && medicine == null) {
                code = generateNextMedicineCode();
                tfCode.setText(code);
            }
            String name = tfName.getText().trim();
            if (code.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Tên thuốc không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            MucHopChon selectedGroup = (MucHopChon) cbGroupDialog.getSelectedItem();
            MucHopChon selectedForm = (MucHopChon) cbFormDialog.getSelectedItem();
            MucHopChon selectedRoute = (MucHopChon) cbRouteDialog.getSelectedItem();

            if (selectedGroup == null || selectedForm == null || selectedRoute == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng cấu hình đầy đủ trong CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            BigDecimal purchasePrice, salePrice;
            try {
                purchasePrice = new BigDecimal(tfPurchasePrice.getText().trim().replace(",", ""));
                salePrice = new BigDecimal(tfSalePrice.getText().trim().replace(",", ""));
                if (purchasePrice.signum() <= 0 || salePrice.signum() < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Giá nhập phải lớn hơn 0; giá bán không được âm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (saveOrUpdateMedicineToDB(
                    code, name, tfActive.getText().trim(),
                    selectedGroup.key, selectedForm.key, selectedRoute.key,
                    tfManuf.getText().trim(), tfCountry.getText().trim(),
                    purchasePrice, salePrice, chosenImagePath[0], medicine == null
            )) {
                dialog.dispose();
                loadMedicinesFromDatabase();
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(centerWrap, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static class MucHopChon {
        public String key;
        public String value;

        public MucHopChon(String key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public String toString() {
            return value + " (" + key + ")";
        }
    }

    private void loadComboboxData(String sql, JComboBox<MucHopChon> comboBox) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                comboBox.addItem(new MucHopChon(rs.getString(1), rs.getString(2)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean saveOrUpdateMedicineToDB(String code, String name, String active, String maNhom, String maDBC,
                                          String maDD, String manuf, String country, BigDecimal purchasePrice,
                                          BigDecimal salePrice, String imagePath, boolean isInsert) {
        String sql = isInsert
            ? "INSERT INTO THUOC (MaThuoc, TenThuoc, HoatChatChinh, MaNhomThuoc, MaDangBaoChe, MaDuongDung, NhaSanXuat, NuocSanXuat, GiaNhap, GiaBan, HinhAnh, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)"
            : "UPDATE THUOC SET TenThuoc = ?, HoatChatChinh = ?, MaNhomThuoc = ?, MaDangBaoChe = ?, MaDuongDung = ?, NhaSanXuat = ?, NuocSanXuat = ?, GiaNhap = ?, GiaBan = ?, HinhAnh = ? WHERE MaThuoc = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (isInsert) {
                pstmt.setString(1, code);
                pstmt.setString(2, name);
                pstmt.setString(3, active);
                pstmt.setString(4, maNhom);
                pstmt.setString(5, maDBC);
                pstmt.setString(6, maDD);
                pstmt.setString(7, manuf);
                pstmt.setString(8, country);
                pstmt.setBigDecimal(9, purchasePrice);
                pstmt.setBigDecimal(10, salePrice);
                pstmt.setString(11, imagePath);
            } else {
                pstmt.setString(1, name);
                pstmt.setString(2, active);
                pstmt.setString(3, maNhom);
                pstmt.setString(4, maDBC);
                pstmt.setString(5, maDD);
                pstmt.setString(6, manuf);
                pstmt.setString(7, country);
                pstmt.setBigDecimal(8, purchasePrice);
                pstmt.setBigDecimal(9, salePrice);
                pstmt.setString(10, imagePath);
                pstmt.setString(11, code);
            }
            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thuốc cần cập nhật.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            NhatKyKiemToan.event(isInsert ? "CREATE" : "UPDATE", "Thuốc - mã " + code + ", tên " + name);
            JOptionPane.showMessageDialog(this, "Lưu thông tin thuốc thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void deleteMedicine(String code) {
        String sql = "DELETE FROM THUOC WHERE MaThuoc = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String[] tables = {"THUOCLIEUDUNG", "THUOCCHIDINH", "THUOCLUUY"};
                for (String table : tables) {
                    String childSql = "DELETE FROM " + table + " WHERE MaThuoc = ?";
                    try (PreparedStatement ps = conn.prepareStatement(childSql)) {
                        ps.setString(1, code);
                        ps.executeUpdate();
                    }
                }

                int deleted;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, code);
                    deleted = ps.executeUpdate();
                }
                if (deleted == 0) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(this, "Không tìm thấy thuốc cần xóa.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                conn.commit();
                NhatKyKiemToan.event("DELETE", "Thuốc - mã " + code);
                JOptionPane.showMessageDialog(this, "Xóa thuốc thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

                selectedMedicine = null;
                loadMedicinesFromDatabase();

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể xóa thuốc: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static class DuLieuThuoc {
        public String code, name, activeIngredient, group, form, route, status;
        public String manufacturer, country, packageInfo;
        public String description;
        public String adultDosage, childDosage, frequency, duration, dosageNote;
        public String indication, caution;
        public String imagePath;
        public BigDecimal purchasePrice, salePrice;

        public DuLieuThuoc() {}
    }

    private static String formatPrice(BigDecimal price) {
        return price == null ? "0" : String.format(Locale.forLanguageTag("vi-VN"), "%,.0f", price);
    }

    private ImageIcon loadImage(String path, int width, int height) {
        try {
            java.net.URL url = getClass().getResource(path);
            ImageIcon original;
            if (url != null) {
                original = new ImageIcon(url);
            } else {
                File file = new File(path);
                if (!file.exists()) {
                    file = new File("src" + path);
                }
                if (!file.exists()) {
                    file = new File("src/main/resources" + path);
                }
                if (!file.exists()) return null;
                original = new ImageIcon(file.getPath());
            }
            Image image = original.getImage();
            if (image == null || image.getWidth(null) <= 0) return null;
            Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(12, 13, 12, 13)));
        return card;
    }

    private JPanel createLabeledField(String title, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT);
        field.setPreferredSize(new Dimension(100, 39));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(120, 39));
    }

    private JButton createIconButton(String text, String iconPath, String fallbackSymbol, Color textColor, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground() != null ? getBackground() : bgColor;
                g2.setColor(getModel().isRollover() ? base.darker() : base);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(textColor.brighter()),
                new EmptyBorder(7, 10, 7, 10)
        ));

        ImageIcon icon = loadImage(iconPath, 16, 16);
        if (icon != null) {
            button.setIcon(icon);
            button.setIconTextGap(8);
        } else {
            button.setText(fallbackSymbol + "  " + text);
        }

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return button;
    }

    private JButton createButton(String text, boolean primary) {
        Color bg = primary ? BLUE : Color.WHITE;
        Color fg = primary ? Color.WHITE : NAVY;
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground() != null ? getBackground() : bg;
                g2.setColor(getModel().isRollover() ? base.darker() : base);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER),
                new EmptyBorder(7, 12, 7, 12)
        ));
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return button;
    }

    private JButton createPageButton(String text, boolean selected) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(isEnabled() ? (selected ? BLUE : Color.WHITE) : new Color(245, 247, 250));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(36, 32));
        button.setBackground(selected ? BLUE : Color.WHITE);
        button.setForeground(NAVY);
        button.setBorder(BorderFactory.createLineBorder(BORDER));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(210, 232, 255));
        table.setSelectionForeground(NAVY);
        table.setGridColor(new Color(224, 234, 246));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, false, false, row, col);
                setOpaque(true);
                setBackground(LIGHT_BLUE);
                setForeground(BLUE_DARK);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(col == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return this;
            }
        };

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(BLUE_DARK);
        header.setBackground(LIGHT_BLUE);
        header.setDefaultRenderer(headerRenderer);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
    }

    private void showSelectMessage() {
        JOptionPane.showMessageDialog(this, "Vui lòng chọn một thuốc trong danh sách.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
