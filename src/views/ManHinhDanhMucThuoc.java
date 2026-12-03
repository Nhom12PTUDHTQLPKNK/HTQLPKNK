package views;

import controllers.NhatKyKiemToan;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import sql.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ManHinhDanhMucThuoc extends JPanel {

    // Color Palette
    private static final Color BLUE = new Color(11, 95, 204);
    private static final Color BLUE_DARK = new Color(0, 91, 190);
    private static final Color NAVY = new Color(15, 29, 69);
    private static final Color BG = new Color(243, 248, 253);
    private static final Color BORDER = new Color(218, 230, 245);
    private static final Color TEXT = new Color(35, 55, 95);
    private static final Color MUTED = new Color(100, 116, 145);
    private static final Color LIGHT_BLUE = new Color(232, 243, 255);
    private static final Color GREEN = new Color(24, 117, 58);
    private static final Color GREEN_BG = new Color(222, 250, 235);
    private static final Color RED = new Color(180, 35, 45);
    private static final Color PINK = new Color(174, 35, 86);
    private static final Color PINK_BG = new Color(255, 239, 245);

    private final List<DuLieuThuoc> medicines = new ArrayList<DuLieuThuoc>();
    private final List<DuLieuThuoc> filteredMedicines = new ArrayList<DuLieuThuoc>();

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

    /** Wraps the medicine catalog and its reference screens under the same in-page menu. */
    public JPanel createWorkspaceScreen() {
        JPanel workspace = new JPanel(new BorderLayout(0, 8));
        workspace.setBackground(BG);
        CardLayout pages = new CardLayout();
        JPanel pagePanel = new JPanel(pages);
        pagePanel.setBackground(BG);
        pagePanel.add(this, "MEDICINE_CATALOG");
        pagePanel.add(createReferenceManagementScreen("Danh mục nhóm thuốc", "Quản lý nhóm phân loại thuốc.", "NHOMTHUOC", "MaNhomThuoc", "TenNhomThuoc", "MoTa"), "MEDICINE_GROUPS");
        pagePanel.add(createReferenceManagementScreen("Danh mục dạng bào chế", "Quản lý dạng bào chế thuốc.", "DANGBAOCHE", "MaDangBaoChe", "TenDangBaoChe", "MoTa"), "MEDICINE_FORMS");
        pagePanel.add(createReferenceManagementScreen("Danh mục cách sử dụng", "Quản lý cách sử dụng thuốc.", "DUONGDUNG", "MaDuongDung", "TenDuongDung", "MoTa"), "MEDICINE_ROUTES");
        pagePanel.add(new ManHinhLoThuoc(), "MEDICINE_LOTS");

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setOpaque(false);
        menuWrapper.setBorder(new EmptyBorder(8, 14, 0, 14));
        JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(3, 8, 3, 8)));
        String[][] items = {
            {"Danh mục thuốc chuẩn", "MEDICINE_CATALOG"}, {"Nhóm thuốc", "MEDICINE_GROUPS"},
            {"Dạng bào chế", "MEDICINE_FORMS"}, {"Cách sử dụng", "MEDICINE_ROUTES"}, {"Lô hàng", "MEDICINE_LOTS"}
        };
        Map<String, JButton> buttons = new LinkedHashMap<>();
        for (String[] item : items) {
            JButton button = createButton(item[0], false);
            button.setIconTextGap(8);
            button.addActionListener(e -> { pages.show(pagePanel, item[1]); setWorkspaceMenuActive(buttons, button); });
            buttons.put(item[1], button);
            menu.add(button);
        }
        menuWrapper.add(menu, BorderLayout.CENTER);
        workspace.add(menuWrapper, BorderLayout.NORTH);
        workspace.add(pagePanel, BorderLayout.CENTER);
        setWorkspaceMenuActive(buttons, buttons.get("MEDICINE_CATALOG"));
        return workspace;
    }

    private void setWorkspaceMenuActive(Map<String, JButton> buttons, JButton selected) {
        for (JButton button : buttons.values()) {
            boolean active = button == selected;
            button.setBackground(active ? BLUE : Color.WHITE);
            button.setForeground(active ? Color.WHITE : NAVY);
            button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(active ? BLUE : BORDER), new EmptyBorder(7, 10, 7, 10)));
        }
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
        java.util.List<String> values = new ArrayList<String>();
        try (java.sql.Connection c = DBConnection.getConnection(); java.sql.PreparedStatement p = c.prepareStatement(sql);
             java.sql.ResultSet r = p.executeQuery()) {
            while (r.next()) values.add(r.getString(1));
        } catch (SQLException ignored) { values.addAll(java.util.Arrays.asList(fallback)); }
        combo.removeAllItems(); combo.addItem("Tất cả");
        for (String value : values) combo.addItem(value);
        combo.setSelectedIndex(0);
    }

    // Header
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 62));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("", SwingConstants.CENTER);
        ImageIcon logoIcon = loadImage("/img/logo3.png", 52, 52);
        if (logoIcon != null) {
            logo.setIcon(logoIcon);
        } else {
            logo.setText("✚");
            logo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
            logo.setForeground(PINK);
        }

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Danh mục thuốc chuẩn");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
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
        JPanel screen = new JPanel(new BorderLayout(0, 14));
        screen.setBackground(BG);
        screen.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel(description);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        screen.add(heading, BorderLayout.NORTH);
        screen.add(createReferencePanel(titleText, table, keyColumn, nameColumn, descriptionColumn), BorderLayout.CENTER);
        return screen;
    }

    private JPanel createReferencePanel(String title, String table, String keyColumn, String nameColumn, String descriptionColumn) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(NAVY);
        panel.add(heading, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Mã", "Tên danh mục", "Mô tả"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tableView = new JTable(model);
        styleTable(tableView);
        panel.add(new JScrollPane(tableView), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton add = createIconButton("Thêm", "/img/add.png", "+", PINK, PINK_BG);
        JButton edit = createIconButton("Sửa", "/img/pen.png", "✎", BLUE_DARK, LIGHT_BLUE);
        JButton delete = createIconButton("Xóa", "/img/xoa.png", "✕", RED, new Color(255, 230, 235));
        JButton refresh = createIconButton("Làm mới", "/img/capnhat.png", "↻", BLUE_DARK, LIGHT_BLUE);
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);

        Runnable reload = () -> {
            model.setRowCount(0);
            String sql = "SELECT " + keyColumn + ", " + nameColumn + ", " + descriptionColumn + " FROM dbo." + table + " ORDER BY " + nameColumn;
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3)});
            } catch (SQLException ex) { JOptionPane.showMessageDialog(panel, "Không tải được " + title + ": " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE); }
        };
        Runnable create = () -> editReference(panel, title, table, keyColumn, nameColumn, descriptionColumn, null, null, null, reload);
        add.addActionListener(e -> create.run());
        edit.addActionListener(e -> {
            int row = tableView.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(panel, "Chọn một dòng cần sửa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE); return; }
            int mr = tableView.convertRowIndexToModel(row);
            editReference(panel, title, table, keyColumn, nameColumn, descriptionColumn, String.valueOf(model.getValueAt(mr, 0)), String.valueOf(model.getValueAt(mr, 1)), String.valueOf(model.getValueAt(mr, 2)), reload);
        });
        delete.addActionListener(e -> {
            int row = tableView.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(panel, "Chọn một dòng cần xóa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE); return; }
            int mr = tableView.convertRowIndexToModel(row);
            String key = String.valueOf(model.getValueAt(mr, 0));
            String name = String.valueOf(model.getValueAt(mr, 1));
            if (JOptionPane.showConfirmDialog(panel, "Xóa mục '" + name + "'?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try (Connection conn = DBConnection.getConnection()) {
                if (isReferenceInUse(conn, table, key, name)) {
                    JOptionPane.showMessageDialog(panel, "Không thể xóa vì lựa chọn này đang được dữ liệu khác sử dụng.", "Danh mục đang được sử dụng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo." + table + " WHERE " + keyColumn + " = ?")) {
                    ps.setString(1, key);
                    ps.executeUpdate();
                }
                NhatKyKiemToan.event("DELETE", title + " - mã " + key);
                reload.run();
                refreshMedicineReferenceData();
            } catch (SQLException ex) { JOptionPane.showMessageDialog(panel, "Không thể xóa mục: " + ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE); }
        });
        refresh.addActionListener(e -> reload.run());
        reload.run();
        return panel;
    }

    private void editReference(Component parent, String title, String table, String keyColumn, String nameColumn, String descriptionColumn,
                               String oldKey, String oldName, String oldDescription, Runnable reload) {
        boolean editing = oldKey != null;
        JTextField key = new JTextField(editing ? oldKey : "", 18);
        JTextField name = new JTextField(editing ? oldName : "", 24);
        JTextField description = new JTextField(editing ? oldDescription : "", 24);
        key.setEditable(!editing);
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Mã danh mục:")); form.add(key);
        form.add(new JLabel("Tên danh mục:")); form.add(name);
        form.add(new JLabel("Mô tả:")); form.add(description);
        if (JOptionPane.showConfirmDialog(parent, form, (editing ? "Sửa " : "Thêm ") + title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (key.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Mã và tên danh mục không được để trống.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE); return;
        }
        String sql = editing ? "UPDATE dbo." + table + " SET " + nameColumn + " = ?, " + descriptionColumn + " = ? WHERE " + keyColumn + " = ?"
                             : "INSERT INTO dbo." + table + " (" + keyColumn + ", " + nameColumn + ", " + descriptionColumn + ") VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (editing) updateDependentNames(conn, table, oldName, name.getText().trim());
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    if (editing) { ps.setString(1, name.getText().trim()); ps.setString(2, description.getText().trim()); ps.setString(3, oldKey); }
                    else { ps.setString(1, key.getText().trim()); ps.setString(2, name.getText().trim()); ps.setString(3, description.getText().trim()); }
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
            NhatKyKiemToan.event(editing ? "UPDATE" : "CREATE", title + " - mã " + key.getText().trim());
            reload.run();
            refreshMedicineReferenceData();
        } catch (SQLException ex) { JOptionPane.showMessageDialog(parent, "Không thể lưu danh mục: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateDependentNames(Connection conn, String table, String oldName, String newName) throws SQLException {
        String sql = null;
        if ("DanhMucLoaiDieuTri".equals(table)) sql = "UPDATE dbo.DichVu SET loaiDieuTri = ? WHERE loaiDieuTri = ?";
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

    private boolean isReferenceInUse(Connection conn, String table, String key, String name) throws SQLException {
        String sourceTable;
        String sourceColumn;
        String sourceValue;
        switch (table) {
            case "NHOMTHUOC": sourceTable = "THUOC"; sourceColumn = "MaNhomThuoc"; sourceValue = key; break;
            case "DANGBAOCHE": sourceTable = "THUOC"; sourceColumn = "MaDangBaoChe"; sourceValue = key; break;
            case "DUONGDUNG": sourceTable = "THUOC"; sourceColumn = "MaDuongDung"; sourceValue = key; break;
            case "DanhMucLoaiDieuTri": sourceTable = "DichVu"; sourceColumn = "loaiDieuTri"; sourceValue = name; break;
            default: return false;
        }
        String sql = "SELECT COUNT(*) FROM dbo." + sourceTable + " WHERE " + sourceColumn + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sourceValue);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    // Filter TheThongTin
    private JPanel createFilterCard() {
        JPanel card = createCard();
        card.setBackground(new Color(255, 240, 245)); 
        card.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);

        cbGroup = new JComboBox<String>(new String[]{
            "Tất cả", "Kháng sinh", "Giảm đau - Hạ sốt", "Kháng viêm", "Sát khuẩn", "Gây tê nha khoa", "Corticosteroid"
        });
        cbForm = new JComboBox<String>(new String[]{
            "Tất cả", "Viên nén", "Viên nang", "Dung dịch", "Gel bôi", "Ống tiêm", "Viên sủi"
        });
        cbRoute = new JComboBox<String>(new String[]{
            "Tất cả", "Đường uống", "Súc miệng", "Dùng ngoài", "Tiêm", "Bôi tại chỗ"
        });
        cbStatus = new JComboBox<String>(new String[]{"Tất cả", "Đang kinh doanh", "Ngừng kinh doanh"});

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
        txtSearch.setForeground(new Color(150, 150, 150)); 
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSearch.setBorder(new EmptyBorder(0, 12, 0, 12));

        txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (txtSearch.getText().equals("Tìm theo tên thuốc, hoạt chất, mã...")) {
                    txtSearch.setText("");
                    txtSearch.setForeground(NAVY);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    txtSearch.setText("Tìm theo tên thuốc, hoạt chất, mã...");
                    txtSearch.setForeground(new Color(150, 150, 150));
                }
            }
        });

        JPanel searchBox = new JPanel(new BorderLayout(6, 0));
        searchBox.setBackground(new Color(243, 248, 253));
        searchBox.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(0, 8, 0, 8)));
        searchBox.setPreferredSize(new Dimension(230, 40));

     // Icon tìm kiếm từ thư mục img
        java.net.URL searchImgUrl = getClass().getResource("/img/timkiem.png");

        JLabel searchIcon;

        if (searchImgUrl != null) {
            ImageIcon originalIcon = new ImageIcon(searchImgUrl);

            Image scaledImage = originalIcon.getImage()
                    .getScaledInstance(22, 22, Image.SCALE_SMOOTH);

            searchIcon = new JLabel(new ImageIcon(scaledImage));
        } else {
            searchIcon = new JLabel("⌕");
        }

        searchIcon.setHorizontalAlignment(SwingConstants.CENTER);
        searchIcon.setPreferredSize(new Dimension(28, 28));
        
        

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(txtSearch, BorderLayout.CENTER);

        JButton btnSearch = new JButton("  Tìm kiếm");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSearch.setBackground(PINK); 
        btnSearch.setForeground(Color.WHITE);             
        btnSearch.setOpaque(true);
        btnSearch.setContentAreaFilled(true);
        btnSearch.setFocusPainted(false);
        btnSearch.setPreferredSize(new Dimension(140, 41));
        btnSearch.setBorder(BorderFactory.createLineBorder(new Color(210, 40, 110), 1));
        btnSearch.setUI(new javax.swing.plaf.basic.BasicButtonUI());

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
        for (java.awt.Component comp : fieldPanel.getComponents()) {
            if (comp instanceof JLabel) {
                comp.setFont(font);
                comp.setForeground(color);
            }
        }
    }

    // Main Content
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

    // Table Area
    private JPanel createTableArea() {
        JPanel card = createCard();

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);

        JButton btnAdd = createIconButton("Thêm thuốc", "/img/add.png", "+", PINK, new Color(255, 230, 240));
        JButton btnEdit = createIconButton("Sửa", "/img/pen.png", "✎", PINK, new Color(255, 230, 240));
        JButton btnDelete = createIconButton("Xóa", "/img/xoa.png", "✕", RED, new Color(255, 230, 235));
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

    // Pagination Panel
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
        lblPage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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

    // Detail Area
    private JPanel createDetailArea() {
        JPanel card = createCard();

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JLabel title = new JLabel("Thông tin thuốc");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(NAVY);

        JButton btnEdit = createIconButton("Sửa", "/img/edit.png", "✎", PINK, new Color(255, 230, 240));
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

    // Medicine Summary
    private JPanel createMedicineSummary() {
        JPanel summary = new JPanel(new BorderLayout(12, 0));
        summary.setOpaque(false);
        summary.setPreferredSize(new Dimension(0, 150));
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblImage = new JLabel("", SwingConstants.CENTER);
        lblImage.setOpaque(true);
        lblImage.setBackground(new Color(247, 250, 255));
        lblImage.setBorder(BorderFactory.createLineBorder(BORDER));
        lblImage.setPreferredSize(new Dimension(155, 140));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        lblMedicineCode = new JLabel("Mã thuốc: --");
        lblMedicineCode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMedicineCode.setForeground(MUTED);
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
        lblStatus.setForeground(MUTED);
        lblStatus.setOpaque(true);
        lblStatus.setBackground(new Color(242, 245, 249));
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
        tabs.setBackground(new Color(15, 29, 69));
        
        tabs.setOpaque(true);
        tabs.setBackground(Color.WHITE);

        tabs.addTab("Thông tin chung", createGeneralTab());
        tabs.addTab("Liều dùng", createDosageTab());
        tabs.addTab("Chỉ định", createIndicationTab());
        tabs.addTab("Lưu ý", createCautionTab());

        tabs.setPreferredSize(new Dimension(0, 500));
        tabs.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tăng khoảng cách bên trong tiêu đề tab
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {

            @Override
            protected int calculateTabWidth(
                    int placement, int index, FontMetrics metrics) {

                return super.calculateTabWidth(placement, index, metrics) + 35;
            }

            @Override
            protected Insets getTabInsets(int placement, int index) {
                return new Insets(10, 18, 10, 18);
            }
        });
        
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
                highlight = new Color(15, 29, 69);
                lightHighlight = new Color(15, 29, 69);
                shadow = new Color(15, 29, 69);
                darkShadow = new Color(15, 29, 69);
            }

            @Override
            protected void paintTabBackground(
                    Graphics g, int placement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {

            	g.setColor(new Color(15, 29, 69));
            	g.fillRect(x, y, w - 4, h);
            }

            @Override
            protected void paintTabBorder(
                    Graphics g, int placement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {
                // Không vẽ viền tab
            }

            @Override
            protected void paintText(
                    Graphics g, int placement, Font font,
                    FontMetrics metrics, int tabIndex,
                    String title, Rectangle textRect,
                    boolean isSelected) {

                g.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g.setColor(Color.WHITE);

                super.paintText(g, placement, font, metrics,
                        tabIndex, title, textRect, isSelected);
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
    }

    // ĐÃ SỬA: Hàm tải dữ liệu an toàn khớp với cấu trúc bảng SQL thực tế của bạn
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

                // Tải bổ sung thông tin chi tiết an toàn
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

    private void loadDetailDataForMedicine(Connection conn, DuLieuThuoc m) {
        m.adultDosage = "";
        m.childDosage = "";
        m.frequency = "";
        m.duration = "";
        m.dosageNote = "";
        m.indication = "";
        m.caution = "";

        // 1. Lấy thông tin liều dùng từ bảng THUOCLIEUDUNG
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
        } catch (SQLException e) { /* Bỏ qua lỗi nhỏ nếu chưa có dữ liệu chi tiết */ }

        // 2. Lấy chỉ định từ bảng THUOCCHIDINH
        String sqlCD = "SELECT NoiDungChiDinh FROM THUOCCHIDINH WHERE MaThuoc = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCD)) {
            ps.setString(1, m.code);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    m.indication = appendText(m.indication, rs.getString("NoiDungChiDinh"));
                }
            }
        } catch (SQLException e) { }

        // 3. Lấy lưu ý từ bảng THUOCLUUY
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
        } catch (SQLException e) { }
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

        lblImage.setIcon(null);
        lblImage.setText("");
        if (m.imagePath != null && !m.imagePath.trim().isEmpty()) {
            ImageIcon icon = loadImage(m.imagePath, 145, 130);
            if (icon != null) {
                lblImage.setIcon(icon);
            } else {
                lblImage.setText("Không có ảnh");
                lblImage.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                lblImage.setForeground(MUTED);
            }
        } else {
            lblImage.setText("Chưa có ảnh");
            lblImage.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            lblImage.setForeground(MUTED);
        }
    }

    private void clearDetail() {
        selectedMedicine = null;
        if (lblMedicineCode == null) return;

        lblMedicineCode.setText("Mã thuốc: --");
        lblMedicineName.setText("Chưa chọn thuốc");
        lblActiveIngredient.setText("Hoạt chất: --");
        lblStatus.setText("Chưa chọn thuốc");
        lblStatus.setForeground(MUTED);
        lblStatus.setBackground(new Color(242, 245, 249));

        for (JLabel label : generalValues) label.setText("--");
        for (JLabel label : dosageValues) label.setText("--");

        txtDescription.setText("");
        txtDosageNote.setText("");
        txtIndication.setText("");
        txtCaution.setText("");
        lblImage.setIcon(null);
        lblImage.setText("Chưa chọn thuốc");
        lblImage.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblImage.setForeground(MUTED);
    }

    private void openMedicineDialog(DuLieuThuoc medicine) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            medicine == null ? "Thêm thuốc mới" : "Cập nhật thông tin thuốc", true);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextField tfCode = new JTextField(medicine != null ? medicine.code : "");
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
        JTextField tfPurchasePrice = new JTextField(medicine != null && medicine.purchasePrice != null ? medicine.purchasePrice.toPlainString() : "0");
        JTextField tfSalePrice = new JTextField(medicine != null && medicine.salePrice != null ? medicine.salePrice.toPlainString() : "0");
        
        if (medicine != null) {
            tfCode.setEditable(false);
        }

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

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = createButton("Lưu", true);
        JButton btnCancel = createButton("Hủy", false);

        btnSave.addActionListener(e -> {
            String code = tfCode.getText().trim();
            String name = tfName.getText().trim();
            if (code.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Mã thuốc và Tên thuốc không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            MucHopChon selectedGroup = (MucHopChon) cbGroupDialog.getSelectedItem();
            MucHopChon selectedForm = (MucHopChon) cbFormDialog.getSelectedItem();
            MucHopChon selectedRoute = (MucHopChon) cbRouteDialog.getSelectedItem();

            if (selectedGroup == null || selectedForm == null || selectedRoute == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng cấu hình đầy đủ trong CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            java.math.BigDecimal purchasePrice, salePrice;
            try {
                purchasePrice = new java.math.BigDecimal(tfPurchasePrice.getText().trim().replace(",", ""));
                salePrice = new java.math.BigDecimal(tfSalePrice.getText().trim().replace(",", ""));
                if (purchasePrice.signum() < 0 || salePrice.signum() < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Giá nhập và giá bán phải là số không âm.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (saveOrUpdateMedicineToDB(code, name, tfActive.getText().trim(), selectedGroup.key, selectedForm.key, selectedRoute.key, tfManuf.getText().trim(), tfCountry.getText().trim(), purchasePrice, salePrice, medicine == null)) {
                dialog.dispose();
                loadMedicinesFromDatabase();
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        dialog.add(formPanel, BorderLayout.CENTER);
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

    private boolean saveOrUpdateMedicineToDB(String code, String name, String active, String maNhom, String maDBC, String maDD, String manuf, String country, java.math.BigDecimal purchasePrice, java.math.BigDecimal salePrice, boolean isInsert) {
        String sql = isInsert 
            ? "INSERT INTO THUOC (MaThuoc, TenThuoc, HoatChatChinh, MaNhomThuoc, MaDangBaoChe, MaDuongDung, NhaSanXuat, NuocSanXuat, GiaNhap, GiaBan, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)"
            : "UPDATE THUOC SET TenThuoc = ?, HoatChatChinh = ?, MaNhomThuoc = ?, MaDangBaoChe = ?, MaDuongDung = ?, NhaSanXuat = ?, NuocSanXuat = ?, GiaNhap = ?, GiaBan = ? WHERE MaThuoc = ?";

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
                pstmt.setString(10, code);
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
        public java.math.BigDecimal purchasePrice, salePrice;

        public DuLieuThuoc() {}
    }

    private static String formatPrice(java.math.BigDecimal price) {
        return price == null ? "0" : String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,.0f", price);
    }

    private ImageIcon loadImage(String path, int width, int height) {
        try {
            java.net.URL url = getClass().getResource(path);
            ImageIcon original;
            if (url != null) {
                original = new ImageIcon(url);
            } else {
                java.io.File file = new java.io.File(path);
                if (!file.exists()) {
                    file = new java.io.File("src/main/resources" + path);
                    if (!file.exists()) return null;
                }
                original = new ImageIcon(file.getPath());
            }
            Image image = original.getImage();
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
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(230, 200, 215)), new EmptyBorder(7, 10, 7, 10)));
        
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
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(primary ? BLUE : Color.WHITE);
        button.setForeground(primary ? Color.WHITE : NAVY);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? BLUE : BORDER), new EmptyBorder(7, 10, 7, 10)));
        return button;
    }

    private JButton createPageButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(36, 32));
        button.setBackground(selected ? BLUE : Color.WHITE);
        button.setForeground(selected ? Color.WHITE : NAVY);
        button.setBorder(BorderFactory.createLineBorder(BORDER));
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

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(NAVY);
        header.setBackground(new Color(235, 244, 255));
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
