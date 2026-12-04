package views;

import models.dao.VatTuDAO;
import models.entity.VatTu;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ManHinhDanhMucVatTu extends JPanel {

    private static final Color BLUE_ACTION = new Color(19, 102, 214);
    private static final Color BLUE_HEADER = new Color(17, 100, 212);
    private static final Color BLUE_SOFT_BTN = new Color(232, 241, 253);
    private static final Color BANNER_BG = new Color(224, 238, 255);
    private static final Color BG_PAGE = new Color(245, 248, 252);
    private static final Color BORDER_GRAY = new Color(214, 224, 238);
    private static final Color TEXT_DARK = new Color(24, 39, 75);
    private static final Color TEXT_MUTED = new Color(110, 124, 145);

    private static final Color GREEN_FG = new Color(26, 127, 70);
    private static final Color GREEN_BG = new Color(219, 247, 231);
    private static final Color RED_FG = new Color(185, 38, 48);
    private static final Color RED_BG = new Color(255, 228, 232);

    private static final String SEARCH_PLACEHOLDER = "Tìm mã VT, tên vật tư, đơn vị tính...";

    private final VatTuDAO dao = new VatTuDAO();
    private final List<VatTu> allSupplies = new ArrayList<>();
    private final List<VatTu> filteredSupplies = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã VT", "Tên vật tư", "Đơn vị tính", "Tồn kho", "Ngày sử dụng", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    private JTextField txtSearch;
    private JLabel lblCount;
    private JTextField tfCode;
    private JTextField tfName;
    private JTextField tfUnit;
    private JTextField tfStock;
    private JTextField tfUsageDate;
    private boolean isEditingExisting = false;

    public ManHinhDanhMucVatTu() {
        setLayout(new BorderLayout(0, 12));
        setBackground(BG_PAGE);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        add(createTopBanner(), BorderLayout.NORTH);
        add(createMainSplit(), BorderLayout.CENTER);

        reload();
        prepareNewForm();
    }

    private JPanel createTopBanner() {
        JPanel banner = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BANNER_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);

        JLabel iconLabel = new JLabel();
        ImageIcon icon = loadSupplyIcon(42, 42);
        if (icon != null) {
            iconLabel.setIcon(icon);
        } else {
            iconLabel.setText("✚");
            iconLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 28));
            iconLabel.setForeground(BLUE_ACTION);
        }

        JLabel title = new JLabel("Quản Lý Vật Tư");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(TEXT_DARK);

        left.add(iconLabel);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        right.setOpaque(false);

        txtSearch = new JTextField(SEARCH_PLACEHOLDER, 24);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setForeground(TEXT_MUTED);
        txtSearch.setBackground(Color.WHITE);
        txtSearch.setPreferredSize(new Dimension(250, 36));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(4, 10, 4, 10)
        ));
        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (SEARCH_PLACEHOLDER.equals(txtSearch.getText())) {
                    txtSearch.setText("");
                    txtSearch.setForeground(TEXT_DARK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().trim().isEmpty()) {
                    txtSearch.setText(SEARCH_PLACEHOLDER);
                    txtSearch.setForeground(TEXT_MUTED);
                }
            }
        });
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JButton btnSearch = createSolidButton("Tìm", BLUE_ACTION, Color.WHITE, new Dimension(72, 36));
        btnSearch.addActionListener(e -> applyFilter());

        right.add(txtSearch);
        right.add(btnSearch);

        banner.add(left, BorderLayout.WEST);
        banner.add(right, BorderLayout.EAST);
        return banner;
    }

    private JPanel createMainSplit() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.68;
        gbc.insets = new Insets(0, 0, 0, 12);
        main.add(createLeftTableCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.32;
        gbc.insets = new Insets(0, 0, 0, 0);
        main.add(createRightFormCard(), gbc);

        return main;
    }

    private JPanel createLeftTableCard() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(10, 10, 10, 10)
        ));

        styleSupplyTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_GRAY));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(scroll, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;
            int modelRow = table.convertRowIndexToModel(row);
            String code = String.valueOf(model.getValueAt(modelRow, 0));
            VatTu found = findSupplyByCode(code);
            if (found != null) {
                fillFormFromSupply(found);
            }
        });

        lblCount = new JLabel("Hiển thị 0 / 0 vật tư");
        lblCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCount.setForeground(TEXT_MUTED);

        wrapper.add(card, BorderLayout.CENTER);
        wrapper.add(lblCount, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel createRightFormCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel title = new JLabel("Thông Tin Vật Tư");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(TEXT_DARK);
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        tfCode = createFormField(false);
        tfCode.setBackground(new Color(244, 246, 250));
        tfCode.setForeground(TEXT_MUTED);

        tfName = createFormField(true);
        tfUnit = createFormField(true);
        tfStock = createFormField(true);
        tfUsageDate = createFormField(true);

        fields.add(createFieldGroup("Mã vật tư", tfCode));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createFieldGroup("Tên vật tư", tfName));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createFieldGroup("Đơn vị tính", tfUnit));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createFieldGroup("Tồn kho", tfStock));
        fields.add(Box.createVerticalStrut(10));
        fields.add(createFieldGroup("Ngày sử dụng", tfUsageDate));

        card.add(fields, BorderLayout.CENTER);

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonGrid.setOpaque(false);

        JButton btnSave = createSolidButton("Lưu", BLUE_ACTION, Color.WHITE, new Dimension(0, 36));
        JButton btnReset = createSolidButton("Làm mới", BLUE_SOFT_BTN, BLUE_ACTION, new Dimension(0, 36));
        JButton btnEdit = createSolidButton("Sửa", GREEN_BG, GREEN_FG, new Dimension(0, 36));
        JButton btnDelete = createSolidButton("Xóa", RED_BG, RED_FG, new Dimension(0, 36));

        btnSave.addActionListener(e -> saveSupply());
        btnReset.addActionListener(e -> {
            table.clearSelection();
            prepareNewForm();
            reload();
        });
        btnEdit.addActionListener(e -> startEditSelected());
        btnDelete.addActionListener(e -> deleteSelected());

        buttonGrid.add(btnSave);
        buttonGrid.add(btnReset);
        buttonGrid.add(btnEdit);
        buttonGrid.add(btnDelete);

        card.add(buttonGrid, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {
        JPanel group = new JPanel(new BorderLayout(0, 4));
        group.setOpaque(false);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JTextField createFormField(boolean editable) {
        JTextField field = new JTextField();
        field.setEditable(editable);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(0, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    private void styleSupplyTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(232, 242, 255));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new Color(235, 240, 247));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, false, false, row, col);
                setOpaque(true);
                setBackground(BLUE_HEADER);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setHorizontalAlignment(col == 3 || col == 4 || col == 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });

        int[] widths = {95, 200, 110, 90, 120, 125};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer codeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(isSelected ? TEXT_DARK : BLUE_ACTION);
                setBackground(isSelected ? tbl.getSelectionBackground() : Color.WHITE);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        table.getColumnModel().getColumn(0).setCellRenderer(codeRenderer);

        // Giữ nguyên màu chữ/nền mặc định ở cột Trạng thái (col == 5)
        DefaultTableCellRenderer textRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setForeground(TEXT_DARK);
                setBackground(isSelected ? tbl.getSelectionBackground() : Color.WHITE);
                setHorizontalAlignment(col == 3 || col == 4 || col == 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        for (int i = 1; i <= 5; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(textRenderer);
        }
    }

    private void reload() {
        allSupplies.clear();
        try {
            allSupplies.addAll(dao.getAllOrThrow());
            applyFilter();
        } catch (SQLException ex) {
            BoCongCuGiaoDien.warn(this, "Không tải được danh mục vật tư từ SQL Server: " + ex.getMessage());
        }
    }

    private void applyFilter() {
        String raw = txtSearch == null ? "" : txtSearch.getText().trim();
        String keyword = SEARCH_PLACEHOLDER.equals(raw) ? "" : raw.toLowerCase(Locale.ROOT);

        filteredSupplies.clear();
        for (VatTu item : allSupplies) {
            String hay = (safe(item.getMaVatTuValue()) + " " + safe(item.getTenVatTu()) + " " + safe(item.getDonViTinh())).toLowerCase(Locale.ROOT);
            if (keyword.isEmpty() || hay.contains(keyword)) {
                filteredSupplies.add(item);
            }
        }

        model.setRowCount(0);
        for (VatTu item : filteredSupplies) {
            int stock = item.getSoLuongTon();
            model.addRow(new Object[]{
                    item.getMaVatTuValue(),
                    item.getTenVatTu(),
                    item.getDonViTinh(),
                    stock,
                    formatDate(item.getNgaySuDung()),
                    resolveStockStatus(stock)
            });
        }

        if (lblCount != null) {
            lblCount.setText("Hiển thị " + filteredSupplies.size() + " / " + allSupplies.size() + " vật tư");
        }
    }

    private void prepareNewForm() {
        isEditingExisting = false;
        if (tfCode != null) tfCode.setText(generateNextSupplyCode());
        if (tfName != null) tfName.setText("");
        if (tfUnit != null) tfUnit.setText("");
        if (tfStock != null) tfStock.setText("0");
        if (tfUsageDate != null) tfUsageDate.setText(dateFormat.format(new Date()));
    }

    private void fillFormFromSupply(VatTu item) {
        isEditingExisting = true;
        tfCode.setText(safe(item.getMaVatTuValue()));
        tfName.setText(safe(item.getTenVatTu()));
        tfUnit.setText(safe(item.getDonViTinh()));
        tfStock.setText(String.valueOf(item.getSoLuongTon()));
        tfUsageDate.setText(formatDate(item.getNgaySuDung()));
    }

    private void startEditSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            BoCongCuGiaoDien.warn(this, "Vui lòng chọn vật tư cần sửa.");
            return;
        }
        String code = String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
        VatTu found = findSupplyByCode(code);
        if (found != null) {
            fillFormFromSupply(found);
            tfName.requestFocusInWindow();
        }
    }

    private void saveSupply() {
        String code = tfCode.getText().trim();
        if (code.isEmpty()) {
            code = generateNextSupplyCode();
            tfCode.setText(code);
        }
        String name = tfName.getText().trim();
        String unit = tfUnit.getText().trim();
        String stockText = tfStock.getText().trim();
        String dateText = tfUsageDate.getText().trim();

        if (name.isEmpty() || unit.isEmpty()) {
            BoCongCuGiaoDien.warn(this, "Tên vật tư và đơn vị tính không được để trống.");
            return;
        }

        int stock;
        try {
            stock = Integer.parseInt(stockText);
            if (stock < 0) {
                BoCongCuGiaoDien.warn(this, "Tồn kho phải là số nguyên không âm.");
                return;
            }
        } catch (NumberFormatException ex) {
            BoCongCuGiaoDien.warn(this, "Tồn kho phải là số nguyên không âm.");
            return;
        }

        Date parsedDate;
        try {
            dateFormat.setLenient(false);
            parsedDate = dateText.isEmpty() ? new Date() : dateFormat.parse(dateText);
        } catch (Exception ex) {
            BoCongCuGiaoDien.warn(this, "Ngày sử dụng không hợp lệ (định dạng dd/MM/yyyy).");
            return;
        }

        VatTu existing = findSupplyByCode(code);
        boolean updateMode = isEditingExisting && existing != null;

        VatTu target = updateMode ? existing : new VatTu();
        target.setMaVatTuValue(code);
        target.setTenVatTu(name);
        target.setDonViTinh(unit);
        target.setSoLuongTon(stock);
        target.setNgaySuDung(new java.sql.Date(parsedDate.getTime()));

        try {
            boolean saved = updateMode ? dao.update(target) : dao.insert(target);
            if (!saved) {
                throw new SQLException("Không tìm thấy bản ghi cần lưu.");
            }
            reload();
            prepareNewForm();
        } catch (SQLException ex) {
            BoCongCuGiaoDien.warn(this, "Không lưu được vật tư: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            BoCongCuGiaoDien.warn(this, "Vui lòng chọn vật tư cần xóa.");
            return;
        }
        String code = String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
        if (!BoCongCuGiaoDien.confirm(this, "Xóa vật tư " + code + "?")) {
            return;
        }
        try {
            if (!dao.delete(code)) {
                throw new SQLException("Không tìm thấy vật tư.");
            }
            reload();
            prepareNewForm();
        } catch (SQLException ex) {
            BoCongCuGiaoDien.warn(this, "Không xóa được vật tư: " + ex.getMessage());
        }
    }

    private String generateNextSupplyCode() {
        String prefix = "VT";
        int width = 3;
        int maxNum = 0;
        Pattern pattern = Pattern.compile("^([A-Za-z]+?)(\\d+)$");
        for (VatTu item : allSupplies) {
            if (item == null || item.getMaVatTuValue() == null) continue;
            Matcher m = pattern.matcher(item.getMaVatTuValue().trim());
            if (m.matches()) {
                prefix = m.group(1).toUpperCase(Locale.ROOT);
                width = Math.max(width, m.group(2).length());
                maxNum = Math.max(maxNum, Integer.parseInt(m.group(2)));
            }
        }
        return prefix + String.format(Locale.ROOT, "%0" + width + "d", maxNum + 1);
    }

    private VatTu findSupplyByCode(String code) {
        for (VatTu item : allSupplies) {
            if (safe(item.getMaVatTuValue()).equals(code)) {
                return item;
            }
        }
        return null;
    }

    private String resolveStockStatus(int stock) {
        if (stock <= 0) return "Hết hàng";
        if (stock <= 10) return "Sắp hết";
        return "Còn hàng";
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        return dateFormat.format(date);
    }

    private ImageIcon loadSupplyIcon(int width, int height) {
        String[] candidates = {"/img/medical-supplies.png", "/icons/medical-supplies.png", "src/img/medical-supplies.png", "img/medical-supplies.png"};
        for (String path : candidates) {
            try {
                java.net.URL url = getClass().getResource(path);
                ImageIcon raw;
                if (url != null) {
                    raw = new ImageIcon(url);
                } else {
                    File f = new File(path);
                    if (!f.exists()) continue;
                    raw = new ImageIcon(f.getPath());
                }
                if (raw.getIconWidth() > 0) {
                    Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaled);
                }
            } catch (Exception ignored) { }
        }
        return null;
    }

    private JButton createSolidButton(String text, Color bg, Color fg, Dimension size) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isRollover() ? bg.darker() : bg;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setPreferredSize(size);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
