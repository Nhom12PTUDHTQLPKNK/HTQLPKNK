package views;

import controllers.DieuKhienBenhNhan;
import controllers.XuatBangPDF;
import models.dao.HoSoBenhAnDAO;
import models.entity.HoSoBenhAn;
import models.entity.KhachHang;
import models.entity.NhanVien;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.HierarchyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManHinhHoSoBenhAn extends JPanel {

    private static final Color BLUE = new Color(0x1E6FD9), BLUE_SOFT = new Color(0xE6F0FD), BLUE_DEEP = new Color(0x0A3A8C),
            TEAL = new Color(0x0E7490), TEAL_SOFT = new Color(0xE0F2FE),
            BG = new Color(0xF4F7FC), TEXT = new Color(0x1F2A44), MUTED = new Color(0x6B7794), LINE = new Color(0xE3E8F2),
            RED = new Color(0xD92D3F), RED_SOFT = new Color(0xFDECEE), GREEN = new Color(0x1B8F4C),
            GREEN_SOFT = new Color(0xE3F6EA);

    private static final Font F = new Font("Segoe UI", Font.PLAIN, 13), FB = F.deriveFont(Font.BOLD);
    private static final String[] COLS = {"Mã HS", "Mã khách hàng", "Chẩn đoán", "Nha sĩ", "Trạng thái"};
    private static final int[] WIDTHS = {95, 130, 260, 170, 145};
    private static final Map<String, Image> IMG_CACHE = new HashMap<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JLabel lblCount;

    private JTextField txtRecordId, txtDiagnosis;
    private JComboBox<LuaChonKhachHang> cbCustomer;
    private JComboBox<LuaChonNhaSi> cbDoctor;
    private JComboBox<String> cbStatus;

    private boolean isEditing = false;
    private int selectedRowIndex = -1;
    private final HoSoBenhAnDAO medicalRecordDAO = new HoSoBenhAnDAO();
    private final DieuKhienBenhNhan patientController = new DieuKhienBenhNhan();

    public ManHinhHoSoBenhAn() {
        setLayout(new BorderLayout(0, 16));
        setBackground(BG);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel head = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(219, 234, 254),
                        getWidth(), 0, new Color(239, 246, 255)
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        head.setOpaque(false);
        head.setBorder(new EmptyBorder(18, 22, 18, 22));
        head.setPreferredSize(new Dimension(0, 96));

        JLabel lblTitle = lbl("Quản Lý Hồ Sơ Bệnh Án", F.deriveFont(Font.BOLD, 23f), TEXT);
        JLabel lblFolderIcon = new JLabel(icon("folder.png", 44, 44));
        lblFolderIcon.setPreferredSize(new Dimension(44, 44));

        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleBox.setOpaque(false);
        titleBox.add(lblFolderIcon);
        titleBox.add(lblTitle);

        txtSearch = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(F);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(
                            "Tìm mã HS, mã KH, chẩn đoán...",
                            getInsets().left,
                            (getHeight() + fm.getAscent() - fm.getDescent()) / 2
                    );
                    g2.dispose();
                }
            }
        };
        txtSearch.setFont(F);
        txtSearch.setForeground(TEXT);
        txtSearch.setPreferredSize(new Dimension(260, 40));
        border(txtSearch, LINE);
        txtSearch.addActionListener(e -> performSearch());

        JButton btnSearch = createButton("Tìm", BLUE, Color.WHITE, 92, 40);
        btnSearch.addActionListener(e -> performSearch());

        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toolbarPanel.setOpaque(false);
        toolbarPanel.add(txtSearch);
        toolbarPanel.add(btnSearch);

        head.add(titleBox, BorderLayout.CENTER);
        head.add(toolbarPanel, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        String[] columns = COLS;
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        XuatBangPDF.install(table, "Hồ sơ bệnh án");
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);
        styleTable(table);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadDataToFormForEdit(false);
            }
        });

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, false, row, col);
                setFont(col == 0 ? FB : F);
                setForeground(col == 0 ? BLUE_DEEP : TEXT);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setBackground(isSelected ? BLUE_SOFT : (row % 2 == 0 ? Color.WHITE : new Color(0xFAFBFE)));
                return this;
            }
        };

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, isSelected, false, row, col);
                setFont(F);
                setForeground(TEXT);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setBackground(isSelected ? BLUE_SOFT : (row % 2 == 0 ? Color.WHITE : new Color(0xFAFBFE)));
                return this;
            }
        };

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(tbl, value, false, false, row, col);
                setOpaque(true);
                setBackground(BLUE);
                setForeground(Color.WHITE);
                setFont(FB);
                setHorizontalAlignment(col == 0 || col == 1 || col == 4 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };

        for (int i = 0; i < columns.length; i++) {
            TableColumn tc = table.getColumnModel().getColumn(i);
            tc.setPreferredWidth(WIDTHS[i]);
            tc.setHeaderRenderer(headerRenderer);
            if (i == 4) {
                tc.setCellRenderer(new TrangThaiHuyHieu());
            } else if (i == 0 || i == 1) {
                tc.setCellRenderer(centerRenderer);
            } else {
                tc.setCellRenderer(leftRenderer);
            }
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Color.WHITE);

        lblCount = lbl("", F, MUTED);
        lblCount.setBorder(new EmptyBorder(8, 8, 2, 0));

        TheThongTin tableCard = new TheThongTin(null);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        tableCard.add(scrollPane, BorderLayout.CENTER);
        tableCard.add(lblCount, BorderLayout.SOUTH);

        JPanel formPanel = createInlineFormPanel();

        JPanel centerContainer = new JPanel(new BorderLayout(14, 0));
        centerContainer.setOpaque(false);
        centerContainer.add(tableCard, BorderLayout.CENTER);
        centerContainer.add(formPanel, BorderLayout.EAST);
        add(centerContainer, BorderLayout.CENTER);

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                refreshCustomerOptions();
                refreshDentistOptions();
            }
        });

        loadDataFromDatabase();
    }

    private JPanel createInlineFormPanel() {
        TheThongTin panel = new TheThongTin(BLUE);
        panel.setPreferredSize(new Dimension(350, 0));
        panel.setMinimumSize(new Dimension(330, 0));
        panel.setLayout(new BorderLayout(0, 12));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel lblFormTitle = lbl("Thông Tin Bệnh Án", F.deriveFont(Font.BOLD, 16f), TEXT);
        body.add(lblFormTitle);
        body.add(Box.createVerticalStrut(14));

        txtRecordId = addFieldToForm(body, "Mã hồ sơ");
        txtRecordId.setEditable(false);
        txtRecordId.setBackground(new Color(0xF8FAFC));

        body.add(createFieldLabel("Khách hàng"));
        body.add(Box.createVerticalStrut(4));
        cbCustomer = new JComboBox<>();
        cbCustomer.setFont(F);
        cbCustomer.setBackground(Color.WHITE);
        cbCustomer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbCustomer.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(cbCustomer);
        body.add(Box.createVerticalStrut(12));

        txtDiagnosis = addFieldToForm(body, "Chẩn đoán");

        body.add(createFieldLabel("Nha sĩ phụ trách"));
        body.add(Box.createVerticalStrut(4));
        cbDoctor = new JComboBox<>();
        cbDoctor.setFont(F);
        cbDoctor.setBackground(Color.WHITE);
        cbDoctor.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbDoctor.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(cbDoctor);
        body.add(Box.createVerticalStrut(12));

        body.add(createFieldLabel("Trạng thái"));
        body.add(Box.createVerticalStrut(4));
        cbStatus = new JComboBox<>(new String[]{"Đang điều trị", "Hoàn thành"});
        cbStatus.setFont(F);
        cbStatus.setBackground(Color.WHITE);
        cbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(cbStatus);

        JScrollPane scrollForm = new JScrollPane(body);
        scrollForm.setBorder(null);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.getVerticalScrollBar().setUnitIncrement(14);
        scrollForm.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JButton btnSave = createButton("Lưu", BLUE, Color.WHITE, 130, 40);
        JButton btnClear = createButton("Làm mới", BLUE_SOFT, BLUE_DEEP, 130, 40);
        JButton btnEdit = createButton("Sửa", GREEN_SOFT, GREEN, 130, 40);
        JButton btnDelete = createButton("Xóa", RED_SOFT, RED, 130, 40);

        btnSave.addActionListener(e -> performSave());
        btnClear.addActionListener(e -> clearForm());
        btnEdit.addActionListener(e -> handleEditClick());
        btnDelete.addActionListener(e -> performDelete());

        JPanel row1 = new JPanel(new GridLayout(1, 2, 10, 0));
        row1.setOpaque(false);
        row1.add(btnSave);
        row1.add(btnClear);

        JPanel row2 = new JPanel(new GridLayout(1, 2, 10, 0));
        row2.setOpaque(false);
        row2.add(btnEdit);
        row2.add(btnDelete);

        JPanel btnBox = new JPanel(new GridLayout(2, 1, 0, 8));
        btnBox.setOpaque(false);
        btnBox.add(row1);
        btnBox.add(row2);

        panel.add(scrollForm, BorderLayout.CENTER);
        panel.add(btnBox, BorderLayout.SOUTH);

        return panel;
    }

    private static Image img(String name) {
        return IMG_CACHE.computeIfAbsent(name, n -> {
            java.net.URL u = ManHinhHoSoBenhAn.class.getResource("/img/" + n);
            if (u != null) return new ImageIcon(u).getImage();
            File f = new File("src/img/" + n);
            return f.exists() ? new ImageIcon(f.getAbsolutePath()).getImage() : null;
        });
    }

    private static ImageIcon icon(String n, int w, int h) {
        Image i = img(n);
        return i == null ? new ImageIcon(new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)) : new ImageIcon(i.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private JLabel createFieldLabel(String text) {
        return lbl(text, F.deriveFont(Font.BOLD, 12f), TEXT);
    }

    private JLabel lbl(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void border(JTextField t, Color c) {
        t.setBorder(BorderFactory.createCompoundBorder(new LineBorder(c, 1, true), new EmptyBorder(7, 10, 7, 10)));
    }

    private JTextField addFieldToForm(JPanel form, String labelText) {
        form.add(createFieldLabel(labelText));
        form.add(Box.createVerticalStrut(4));
        JTextField txt = new JTextField();
        txt.setFont(F);
        txt.setForeground(TEXT);
        txt.setDisabledTextColor(MUTED);
        txt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txt.setAlignmentX(Component.LEFT_ALIGNMENT);
        border(txt, LINE);
        txt.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { border(txt, BLUE); }
            @Override public void focusLost(FocusEvent e) { border(txt, LINE); }
        });
        form.add(txt);
        form.add(Box.createVerticalStrut(12));
        return txt;
    }

    private JButton createButton(String text, Color bg, Color fg, int width, int height) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!isEnabled() ? LINE : (getModel().isRollover() ? getBackground().darker() : getBackground()));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FB);
        btn.setBackground(bg);
        btn.setForeground(fg);
        if (width != Integer.MAX_VALUE) btn.setPreferredSize(new Dimension(width, height));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setFont(F);
        table.setForeground(TEXT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(BLUE_SOFT);
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void performSearch() {
        String keyword = txtSearch.getText().trim();
        if (keyword.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(keyword)));
        }
        updateCountLabel();
    }

    private void updateCountLabel() {
        int total = tableModel.getRowCount();
        int shown = table.getRowCount();
        lblCount.setText("Hiển thị " + shown + " / " + total + " hồ sơ bệnh án");
    }

    private void clearForm() {
        isEditing = false;
        selectedRowIndex = -1;
        txtRecordId.setEnabled(true);
        txtRecordId.setEditable(false);
        txtRecordId.setText("");
        txtDiagnosis.setText("");
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
        txtSearch.setText("");
        rowSorter.setRowFilter(null);
        refreshCustomerOptions();
        if (cbCustomer.getItemCount() > 0) cbCustomer.setSelectedIndex(0);
        refreshDentistOptions();
        if (cbDoctor.getItemCount() > 0) cbDoctor.setSelectedIndex(0);
        setNextRecordId();
        updateCountLabel();
    }

    private void handleEditClick() {
        if (table.getSelectedRow() == -1) {
            if (isEditing && !txtRecordId.getText().trim().isEmpty()) {
                txtDiagnosis.requestFocusInWindow();
                txtDiagnosis.selectAll();
                return;
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn hồ sơ bệnh án cần sửa trên bảng!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        loadDataToFormForEdit(true);
    }

    private void loadDataToFormForEdit(boolean focusDiagnosis) {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) return;
        selectedRowIndex = table.convertRowIndexToModel(viewRow);
        String recordId = String.valueOf(tableModel.getValueAt(selectedRowIndex, 0));
        String customerId = String.valueOf(tableModel.getValueAt(selectedRowIndex, 1));

        refreshCustomerOptions();
        refreshDentistOptions();

        txtRecordId.setText(recordId);
        txtRecordId.setEditable(false);
        txtRecordId.setEnabled(false);
        selectCustomer(customerId);
        txtDiagnosis.setText(String.valueOf(tableModel.getValueAt(selectedRowIndex, 2)));

        for (HoSoBenhAn record : medicalRecordDAO.getAll()) {
            if (recordId.equals(record.getMaBenhAnValue())) {
                selectDoctor(record.getMaNhanVienValue());
                break;
            }
        }
        cbStatus.setSelectedItem(tableModel.getValueAt(selectedRowIndex, 4));
        isEditing = true;

        if (focusDiagnosis) {
            txtDiagnosis.requestFocusInWindow();
            txtDiagnosis.selectAll();
        }
    }

    private void performSave() {
        String id = txtRecordId.getText().trim();
        LuaChonKhachHang selectedCustomer = (LuaChonKhachHang) cbCustomer.getSelectedItem();
        String custId = selectedCustomer == null ? "" : selectedCustomer.id.trim();
        String diagnosis = txtDiagnosis.getText().trim();
        LuaChonNhaSi selectedDoctor = (LuaChonNhaSi) cbDoctor.getSelectedItem();
        String doctor = selectedDoctor == null ? "" : selectedDoctor.id;
        String status = (String) cbStatus.getSelectedItem();

        if (!isEditing) {
            try {
                id = medicalRecordDAO.getNextMaBenhAn();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Không thể tạo mã hồ sơ: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        if (custId.isEmpty() || selectedCustomer == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn khách hàng trong danh sách!",
                    "Thiếu khách hàng",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (selectedDoctor == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chưa có nhân viên nào mang vai trò nha sĩ. Vui lòng cập nhật nhân viên trước.",
                    "Thiếu nha sĩ",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            if (!medicalRecordDAO.customerExists(custId)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không tìm thấy khách hàng " + custId + " trong hệ thống.",
                        "Không tìm thấy khách hàng",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            Date examDate = new Date();
            String examResult = "";
            if (isEditing) {
                for (HoSoBenhAn current : medicalRecordDAO.getAll()) {
                    if (id.equals(current.getMaBenhAnValue())) {
                        if (current.getNgayKham() != null) examDate = current.getNgayKham();
                        examResult = current.getKetQuaKham();
                        break;
                    }
                }
            }
            HoSoBenhAn record = new HoSoBenhAn(id, new KhachHang(custId), new NhanVien(doctor), examDate, examResult, diagnosis, status);
            boolean saved = isEditing ? medicalRecordDAO.update(record) : medicalRecordDAO.insert(record);
            if (!saved) throw new SQLException("Bản ghi không tồn tại hoặc không được lưu.");
            clearForm();
            loadDataFromDatabase();
            JOptionPane.showMessageDialog(this, "Đã lưu hồ sơ bệnh án vào SQL Server.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể lưu hồ sơ bệnh án: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performDelete() {
        int viewRow = table.getSelectedRow();
        String id = "";
        if (viewRow != -1) {
            id = String.valueOf(tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0));
        } else if (isEditing && !txtRecordId.getText().trim().isEmpty()) {
            id = txtRecordId.getText().trim();
        }

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa trên bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hồ sơ " + id + "?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (!medicalRecordDAO.delete(id)) throw new SQLException("Không tìm thấy hồ sơ bệnh án.");
                clearForm();
                loadDataFromDatabase();
                JOptionPane.showMessageDialog(this, "Đã xóa hồ sơ bệnh án.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Không thể xóa hồ sơ bệnh án: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void loadDataFromDatabase() {
        tableModel.setRowCount(0);
        List<HoSoBenhAn> records = medicalRecordDAO.getAll();
        for (HoSoBenhAn record : records) {
            tableModel.addRow(new Object[]{
                    record.getMaBenhAnValue(),
                    record.getMaKhachHangValue(),
                    record.getChuanDoan(),
                    record.getTenNhanVien() == null ? record.getMaNhanVienValue() : record.getTenNhanVien(),
                    record.getTrangThai()
            });
        }
        refreshCustomerOptions();
        refreshDentistOptions();
        if (!isEditing) setNextRecordId();
        updateCountLabel();
    }

    public void refreshCustomerOptions() {
        String selectedId = cbCustomer == null || cbCustomer.getSelectedItem() == null
                ? null
                : ((LuaChonKhachHang) cbCustomer.getSelectedItem()).id;
        cbCustomer.removeAllItems();
        try {
            List<KhachHang> patients = patientController.getPatients();
            for (KhachHang kh : patients) {
                if (kh != null && kh.getMaKhachHangValue() != null) {
                    cbCustomer.addItem(new LuaChonKhachHang(
                            kh.getMaKhachHangValue(),
                            kh.getTenKH(),
                            kh.getSdt()
                    ));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách khách hàng: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
        if (selectedId != null) {
            selectCustomer(selectedId);
        } else if (cbCustomer.getItemCount() > 0) {
            cbCustomer.setSelectedIndex(0);
        }
    }

    private void selectCustomer(String id) {
        if (id == null) return;
        for (int i = 0; i < cbCustomer.getItemCount(); i++) {
            if (id.equalsIgnoreCase(cbCustomer.getItemAt(i).id)) {
                cbCustomer.setSelectedIndex(i);
                return;
            }
        }
        cbCustomer.addItem(new LuaChonKhachHang(id, "", ""));
        cbCustomer.setSelectedIndex(cbCustomer.getItemCount() - 1);
    }

    private void refreshDentistOptions() {
        String selectedId = cbDoctor == null || cbDoctor.getSelectedItem() == null ? null : ((LuaChonNhaSi) cbDoctor.getSelectedItem()).id;
        cbDoctor.removeAllItems();
        try {
            for (String[] dentist : medicalRecordDAO.getDentists()) {
                cbDoctor.addItem(new LuaChonNhaSi(dentist[0], dentist[1]));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách nha sĩ: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
        if (selectedId != null) selectDoctor(selectedId);
    }

    private void selectDoctor(String id) {
        for (int i = 0; i < cbDoctor.getItemCount(); i++) {
            if (cbDoctor.getItemAt(i).id.equals(id)) {
                cbDoctor.setSelectedIndex(i);
                return;
            }
        }
    }

    private void setNextRecordId() {
        try {
            txtRecordId.setText(medicalRecordDAO.getNextMaBenhAn());
        } catch (SQLException ex) {
            txtRecordId.setText("Tự tạo khi lưu");
        }
    }

    private static class TrangThaiHuyHieu extends JComponent implements TableCellRenderer {
        private String text = "";
        private Color fg = BLUE, bg = BLUE_SOFT, row = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            text = value == null ? "" : value.toString();
            if ("Hoàn thành".equalsIgnoreCase(text)) {
                fg = GREEN;
                bg = GREEN_SOFT;
            } else {
                fg = TEAL;
                bg = TEAL_SOFT;
            }
            this.row = isSelected ? BLUE_SOFT : (row % 2 == 0 ? Color.WHITE : new Color(0xFAFBFE));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(row);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (!text.isEmpty()) {
                g2.setFont(FB.deriveFont(12f));
                FontMetrics fm = g2.getFontMetrics();
                int h = 26;
                int w = Math.min(fm.stringWidth(text) + 24, getWidth() - 16);
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;
                g2.setColor(bg);
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(fg);
                g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    private static class TheThongTin extends JPanel {
        private final Color accent;

        TheThongTin(Color accent) {
            this.accent = accent;
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1, h = getHeight() - 1;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w, h, 16, 16);
            if (accent != null) {
                g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));
                g2.setColor(accent);
                g2.fillRect(0, 0, 5, h);
                g2.setClip(null);
            }
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, w, h, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class LuaChonKhachHang {
        private final String id;
        private final String name;
        private final String phone;

        private LuaChonKhachHang(String id, String name, String phone) {
            this.id = id == null ? "" : id.trim();
            this.name = name == null ? "" : name.trim();
            this.phone = phone == null ? "" : phone.trim();
        }

        @Override
        public String toString() {
            String ten = name.isEmpty() ? "Chưa có tên" : name;
            String sdt = phone.isEmpty() ? "Chưa có SĐT" : phone;
            return id + " - " + ten + " - " + sdt;
        }
    }

    private static class LuaChonNhaSi {
        private final String id;
        private final String name;

        private LuaChonNhaSi(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override public String toString() { return name; }
    }
}
