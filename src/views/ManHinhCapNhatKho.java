package views;

import controllers.NhatKyKiemToan;
import controllers.BoNhoKho;
import controllers.BoNhoKho.MatHang;
import controllers.BoNhoKho.GiaoDichKho;
import controllers.BoNhoKho.TrangThaiGiaoDichKho;
import controllers.BoNhoKho.LoaiGiaoDichKho;
import controllers.XuatBangPDF;
import controllers.TruongChonNgay;
import models.dao.VatTuDAO;
import models.dao.LoThuocDAO;
import models.dao.LoThuocDAO.LoThuoc;
import controllers.BoNhoKho.LoThuocSnapshot;
import java.math.BigDecimal;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import views.BoCongCuGiaoDien;

public class ManHinhCapNhatKho extends JPanel {

    private static final String[] COLS = {
        "Mã GD", "Thời gian lập", "Loại", "Mã hàng", "Tên hàng", "Lô hàng",
        "Hạn sử dụng", "Số lượng", "ĐVT", "Giá nhập / ĐVT", "Thành tiền", "Lý do / Ghi chú", "Trạng thái"
    };
    private static final Class<?>[] TYPES = {
        String.class, String.class, String.class, String.class, String.class,
        String.class, String.class, Integer.class, String.class, BigDecimal.class, BigDecimal.class, String.class, String.class
    };
    private static final int COL_STATUS = 12;
    private static final String ALL = "Tất cả";

    private final BoNhoKho store = BoNhoKho.getInstance();
    private final String currentUser;

    private final DefaultTableModel model = BoCongCuGiaoDien.readOnlyModel(COLS, TYPES);
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    private final JTextField txtSearch = BoCongCuGiaoDien.textField();
    private final JComboBox<String> cbStatusFilter = new JComboBox<>();

    private final JComboBox<LoaiGiaoDichKho> cbType = new JComboBox<LoaiGiaoDichKho>(LoaiGiaoDichKho.values());
    private final JComboBox<MatHang> cbItem = new JComboBox<MatHang>();
    private final JComboBox<String> cbLot = new JComboBox<String>();
    private final TruongChonNgay txtExpiry = new TruongChonNgay();
    private final JTextField txtQty = BoCongCuGiaoDien.textField();
    private final JTextField txtReason = BoCongCuGiaoDien.textField();
    
    private final JLabel lblLot = BoCongCuGiaoDien.fieldLabel("Lô hàng:");
    private final JLabel lblExpiry = BoCongCuGiaoDien.fieldLabel("Hạn sử dụng (dd/MM/yyyy, nếu có):");
    private final JLabel lblQty = BoCongCuGiaoDien.fieldLabel("Số lượng:");
    private final JLabel lblReason = BoCongCuGiaoDien.fieldLabel("Nguồn nhập / ghi chú:");
    private final JLabel lblStockInfo = new JLabel(" ");
    private final JLabel lblPriceInfo = new JLabel(" ");
    private final JLabel lblSelected = new JLabel("Chọn giao dịch trong bảng để xác nhận / hủy.");
    
    private final JButton btnCreate = BoCongCuGiaoDien.button("Tạo giao dịch", BoCongCuGiaoDien.BLUE_PRIMARY, Integer.MAX_VALUE);
    private final JButton btnConfirm = BoCongCuGiaoDien.button("Xác nhận", BoCongCuGiaoDien.GREEN_ACCENT, Integer.MAX_VALUE);
    private final JButton btnCancel = BoCongCuGiaoDien.button("Hủy giao dịch", BoCongCuGiaoDien.RED_ACCENT, Integer.MAX_VALUE);
    private final JButton btnClear = BoCongCuGiaoDien.button("Làm mới", BoCongCuGiaoDien.PINK_ACCENT, Integer.MAX_VALUE);

    private boolean adjusting = false;
    private final Map<String, LoThuoc> sqlLots = new HashMap<>();
    private final Runnable refreshListener = () -> BoCongCuGiaoDien.onEdt(() -> {
        refreshItemChoices();
        reloadAll();
    });

    public ManHinhCapNhatKho() {
        this(NhatKyKiemToan.currentUser());
    }

    public ManHinhCapNhatKho(String currentUser) {
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(BoCongCuGiaoDien.BG_CANVAS);

        JPanel root = BoCongCuGiaoDien.pageRoot();
        add(root, BorderLayout.CENTER);

        // 1. Toolbar & Header
        JPanel tb = BoCongCuGiaoDien.toolbar();
        txtSearch.setPreferredSize(new Dimension(180, 36));
        txtSearch.setToolTipText("Tìm theo mã GD, mã/tên hàng, lô, lý do...");
        txtSearch.addActionListener(e -> applyFilter());

        cbStatusFilter.addItem(ALL);
        for (TrangThaiGiaoDichKho s : TrangThaiGiaoDichKho.values()) {
            cbStatusFilter.addItem(s.getLabel());
        }
        BoCongCuGiaoDien.styleCombo(cbStatusFilter);
        cbStatusFilter.setPreferredSize(new Dimension(140, 36));
        cbStatusFilter.addActionListener(e -> applyFilter());

        JButton btnSearch = BoCongCuGiaoDien.button("Tìm", BoCongCuGiaoDien.BLUE_PRIMARY, 75);
        btnSearch.addActionListener(e -> applyFilter());
        tb.add(txtSearch);
        tb.add(cbStatusFilter);
        tb.add(btnSearch);

        root.add(BoCongCuGiaoDien.pageHeader(
            "Cập Nhật Kho - Nhập, Xuất, Điều Chỉnh", tb
        ), BorderLayout.NORTH);

        // 2. Center Content (Table + Form)
        JPanel center = new JPanel(new BorderLayout(15, 0));
        center.setOpaque(false);

        table.setRowSorter(sorter);
        BoCongCuGiaoDien.styleTable(table);
        BoCongCuGiaoDien.setColumnWidths(table, 75, 140, 85, 70, 160, 80, 95, 65, 70, 105, 120, 180, 100);
        table.getColumnModel().getColumn(COL_STATUS).setCellRenderer(statusRenderer());
        XuatBangPDF.install(table, "Giao dịch kho");

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                syncSelectedTxn();
            }
        });

        center.add(BoCongCuGiaoDien.scroll(table), BorderLayout.CENTER);
        center.add(buildForm(), BorderLayout.EAST);
        root.add(center, BorderLayout.CENTER);

        // Load current medicine lots from SQL before displaying the warehouse screen.
        reloadMedicineLotsFromSql();
        syncForm();
        reloadAll();
    }

    private JPanel buildForm() {
        JPanel p = BoCongCuGiaoDien.card();
        p.setPreferredSize(new Dimension(360, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Lập giao dịch kho");
        title.setFont(BoCongCuGiaoDien.font(Font.BOLD, 15));
        title.setForeground(BoCongCuGiaoDien.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(title);
        p.add(Box.createVerticalStrut(8));

        BoCongCuGiaoDien.styleCombo(cbType);
        BoCongCuGiaoDien.styleCombo(cbItem);
        BoCongCuGiaoDien.styleCombo(cbLot);
        cbLot.setEditable(true);
        cbItem.setPrototypeDisplayValue(null);

        // Cùng bề rộng hiển thị với ô ngày hẹn trong form đặt lịch.
        txtExpiry.setPreferredSize(new Dimension(300, 34));
        txtExpiry.setMaximumSize(new Dimension(300, 34));
        txtExpiry.setAlignmentX(Component.LEFT_ALIGNMENT);

        addRow(p, BoCongCuGiaoDien.fieldLabel("Loại giao dịch:"), cbType);
        addRow(p, BoCongCuGiaoDien.fieldLabel("Mặt hàng (thuốc / vật tư / thiết bị):"), cbItem);
        addRow(p, lblLot, cbLot);
        addRow(p, lblExpiry, txtExpiry);
        addRow(p, lblQty, txtQty);
        addRow(p, lblReason, txtReason);

        lblStockInfo.setFont(BoCongCuGiaoDien.font(Font.BOLD, 12));
        lblStockInfo.setForeground(BoCongCuGiaoDien.BLUE_PRIMARY);
        lblStockInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblStockInfo);
        lblPriceInfo.setFont(BoCongCuGiaoDien.font(Font.PLAIN, 12));
        lblPriceInfo.setForeground(BoCongCuGiaoDien.MUTED);
        lblPriceInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblPriceInfo);
        p.add(Box.createVerticalStrut(10));

        p.add(BoCongCuGiaoDien.buttonRow(btnCreate, btnClear));
        p.add(Box.createVerticalStrut(14));

        lblSelected.setFont(BoCongCuGiaoDien.font(Font.PLAIN, 12));
        lblSelected.setForeground(BoCongCuGiaoDien.MUTED);
        lblSelected.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lblSelected);
        p.add(Box.createVerticalStrut(6));
        p.add(BoCongCuGiaoDien.buttonRow(btnConfirm, btnCancel));
        p.add(Box.createVerticalGlue());

        // Event Listeners
        cbType.addActionListener(e -> syncForm());
        cbItem.addActionListener(e -> syncForm());
        cbLot.addActionListener(e -> {
            if (!adjusting) { syncItemToSelectedLot(); onLotChanged(); }
        });
        cbLot.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) { refreshLotChoicesFromSql(); }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });

        JTextComponent editorComponent = (JTextComponent) cbLot.getEditor().getEditorComponent();
        editorComponent.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!adjusting) onLotChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!adjusting) onLotChanged(); }
            @Override public void changedUpdate(DocumentEvent e) {}
        });

        btnCreate.addActionListener(e -> onCreate());
        btnConfirm.addActionListener(e -> onConfirm());
        btnCancel.addActionListener(e -> onCancel());
        btnClear.addActionListener(e -> clearForm());

        btnConfirm.setEnabled(false);
        btnCancel.setEnabled(false);
        return p;
    }

    private static void addRow(JPanel p, JLabel l, JComponent c) {
        p.add(l);
        p.add(Box.createVerticalStrut(2));
        p.add(c);
        p.add(Box.createVerticalStrut(8));
    }

    private MatHang selectedItem() {
        return (MatHang) cbItem.getSelectedItem();
    }

    private LoaiGiaoDichKho selectedType() {
        return (LoaiGiaoDichKho) cbType.getSelectedItem();
    }

    private String lotText() {
        Object o = cbLot.getEditor().getItem();
        if (o == null) return "";
        String value = o.toString().trim();
        LoThuoc lot = sqlLots.get(value.toUpperCase());
        return lot == null ? value : lot.soLo;
    }

    private LoThuoc selectedSqlLot() {
        Object editorValue = cbLot.getEditor().getItem();
        return editorValue == null ? null : sqlLots.get(editorValue.toString().trim().toUpperCase());
    }

    private void syncForm() {
        if (adjusting) return;
        adjusting = true;
        try {
            LoaiGiaoDichKho type = selectedType();
            MatHang item = selectedItem();
            if (type == LoaiGiaoDichKho.NHAP) {
                lblQty.setText("Số lượng nhập (từ 1):");
                lblReason.setText("Nguồn nhập / ghi chú (không bắt buộc):");
            } else if (type == LoaiGiaoDichKho.XUAT) {
                lblQty.setText("Số lượng xuất (từ 1):");
                lblReason.setText("Lý do / bộ phận nhận (không bắt buộc):");
            } else {
                lblQty.setText("Số lượng điều chỉnh tăng (từ 1):");
                lblReason.setText("Lý do điều chỉnh (không bắt buộc):");
            }
            cbLot.removeAllItems();
            if (item != null) {
                if (item.getCategory() == BoNhoKho.DanhMucKho.THUOC) {
                    loadSqlLotChoices();
                    selectDefaultLotForItem(item);
                } else {
                    cbLot.addItem(BoNhoKho.NO_LOT);
                }
                if (item.getCategory() != BoNhoKho.DanhMucKho.THUOC && cbLot.getItemCount() > 0) {
                    cbLot.setSelectedIndex(0);
                } else if (item.getCategory() != BoNhoKho.DanhMucKho.THUOC || cbLot.getItemCount() == 0) {
                    cbLot.setSelectedItem("");
                }
            }
        } finally {
            adjusting = false;
        }
        onLotChanged();
    }

    private void loadSqlLotChoices() {
        sqlLots.clear();
        try {
            for (LoThuoc lot : new LoThuocDAO().listLots()) {
                String display = lot.soLo + "  |  " + lot.maThuoc + " - " + lot.tenThuoc;
                sqlLots.put(display.toUpperCase(), lot);
                cbLot.addItem(display);
            }
        } catch (java.sql.SQLException ex) {
            lblStockInfo.setText("Không tải được lô hàng từ SQL Server.");
            if (isShowing()) BoCongCuGiaoDien.warn(this, "Không tải được danh sách lô hàng: " + ex.getMessage());
        }
    }

    private void selectDefaultLotForItem(MatHang item) {
        for (Map.Entry<String, LoThuoc> entry : sqlLots.entrySet()) {
            LoThuoc lot = entry.getValue();
            if (item.getCode().equalsIgnoreCase(lot.maThuoc)
                    && (selectedType() != LoaiGiaoDichKho.XUAT || lot.soLuongTon > 0)) {
                cbLot.setSelectedItem(entry.getKey());
                return;
            }
        }
        cbLot.setSelectedItem("");
    }

    /** Requeries dbo.LoThuoc at dropdown-open time so newly created/updated SQL lots appear immediately. */
    private void refreshLotChoicesFromSql() {
        MatHang item = selectedItem();
        if (adjusting || item == null || item.getCategory() != BoNhoKho.DanhMucKho.THUOC) return;
        String current = lotText();
        adjusting = true;
        try {
            cbLot.removeAllItems();
            loadSqlLotChoices();
            boolean restored = false;
            if (!current.isEmpty()) for (Map.Entry<String, LoThuoc> entry : sqlLots.entrySet()) {
                if (current.equalsIgnoreCase(entry.getValue().soLo)
                        && item.getCode().equalsIgnoreCase(entry.getValue().maThuoc)) {
                    cbLot.setSelectedItem(entry.getKey());
                    restored = true;
                    break;
                }
            }
            if (!restored) selectDefaultLotForItem(item);
        } finally { adjusting = false; }
        onLotChanged();
    }

    private void syncItemToSelectedLot() {
        LoThuoc lot = selectedSqlLot();
        if (lot == null || (selectedItem() != null && lot.maThuoc.equalsIgnoreCase(selectedItem().getCode()))) return;
        adjusting = true;
        try {
            for (int i = 0; i < cbItem.getItemCount(); i++) {
                if (lot.maThuoc.equalsIgnoreCase(cbItem.getItemAt(i).getCode())) {
                    cbItem.setSelectedIndex(i);
                    break;
                }
            }
        } finally { adjusting = false; }
    }

    private void onLotChanged() {
        MatHang item = selectedItem();
        LoaiGiaoDichKho type = selectedType();
        if (item == null) {
            lblStockInfo.setText(" ");
            return;
        }
        String lot = lotText();
        LoThuoc sqlLot = selectedSqlLot();
        LocalDate known = sqlLot == null ? store.expiryOf(item.getCode(), lot) : sqlLot.hanSuDung;
        if (known != null) {
            txtExpiry.setText(BoCongCuGiaoDien.fmt(known));
            txtExpiry.setEditable(false);
        } else {
            if (!txtExpiry.isEditable()) {
                txtExpiry.setText("");
            }
            txtExpiry.setEditable(type != LoaiGiaoDichKho.XUAT);
        }
        updateStockInfo();
        updatePriceInfo();
    }

    private void updatePriceInfo() {
        MatHang item=selectedItem();
        if(item==null||item.getCategory()!=BoNhoKho.DanhMucKho.THUOC) { lblPriceInfo.setText(" "); return; }
        try {
            BigDecimal price=new LoThuocDAO().purchasePrice(item.getCode(),lotText());
            lblPriceInfo.setText("Giá nhập theo lô: "+String.format(java.util.Locale.forLanguageTag("vi-VN"),"%,.0f đ / "+item.getUnit(),price));
        } catch(java.sql.SQLException ex) { lblPriceInfo.setText("Không đọc được giá nhập của lô."); }
    }

    private void updateStockInfo() {
        MatHang item = selectedItem();
        if (item == null) {
            lblStockInfo.setText(" ");
            return;
        }
        String lot = lotText();
        int total = store.totalQty(item.getCode());
        int inLot = store.lotQty(item.getCode(), lot);
        if (item.getCategory() == BoNhoKho.DanhMucKho.THUOC) {
            total = 0;
            for (LoThuoc row : sqlLots.values()) if (item.getCode().equalsIgnoreCase(row.maThuoc)) total += row.soLuongTon;
            LoThuoc selectedLot = selectedSqlLot();
            if (selectedLot != null && item.getCode().equalsIgnoreCase(selectedLot.maThuoc)) inLot = selectedLot.soLuongTon;
        } else if (item.getCategory() == BoNhoKho.DanhMucKho.VAT_TU) {
            try {
                for (models.entity.VatTu row : new VatTuDAO().getAllOrThrow()) if (item.getCode().equalsIgnoreCase(row.getMaVatTuValue())) {
                    total = row.getSoLuongTon() == null ? 0 : row.getSoLuongTon();
                    inLot = total;
                    break;
                }
            } catch (java.sql.SQLException ex) { lblStockInfo.setText("Không đọc được tồn vật tư từ SQL Server."); }
        }
        String lotPart = (lot.isEmpty() || BoNhoKho.NO_LOT.equals(lot)) ? "" : " | Lô " + lot.toUpperCase() + ": " + inLot;
        lblStockInfo.setText("Tồn hiện tại: " + total + " " + item.getUnit() + lotPart);
    }

    private void clearForm() {
        txtQty.setText("");
        txtReason.setText("");
        txtExpiry.setText("");
        table.clearSelection();
        syncForm();
    }

    private void onCreate() {
        MatHang item = selectedItem();
        if (item == null) {
            BoCongCuGiaoDien.warn(this, "Vui lòng chọn mặt hàng.");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
            if(qty<1) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            BoCongCuGiaoDien.warn(this, "Số lượng phải là số nguyên từ 1 trở lên.");
            return;
        }
        LocalDate expiry;
        try {
            expiry = BoCongCuGiaoDien.parseDate(txtExpiry.getText());
            if (!txtExpiry.getText().trim().isEmpty() && !txtExpiry.isValidDate()) throw new DateTimeParseException("Ngày không hợp lệ", txtExpiry.getText(), 0);
        } catch (DateTimeParseException ex) {
            BoCongCuGiaoDien.warn(this, "Hạn sử dụng phải đúng định dạng dd/MM/yyyy (ví dụ 31/12/2027).");
            return;
        }
        try {
            if(item.getCategory()==BoNhoKho.DanhMucKho.THUOC && (lotText().isEmpty()||BoNhoKho.NO_LOT.equals(lotText())))
                throw new IllegalArgumentException("Thuốc phải chọn lô hàng đã tạo trong Danh mục thuốc chuẩn > Lô hàng.");
            BigDecimal unitCost;
            if (selectedType() == LoaiGiaoDichKho.XUAT) {
                unitCost = BigDecimal.ZERO;
            } else if (item.getCategory() == BoNhoKho.DanhMucKho.THUOC) {
                unitCost = new LoThuocDAO().purchasePrice(item.getCode(), lotText());
            } else if (item.getCategory() == BoNhoKho.DanhMucKho.VAT_TU) {
                unitCost = new VatTuDAO().getPurchasePrice(item.getCode());
            } else {
                unitCost = store.purchasePrice(item.getCode());
            }
            GiaoDichKho t = store.create(selectedType(), item.getCode(), lotText(), expiry, qty, txtReason.getText(), currentUser, unitCost);
            NhatKyKiemToan.event("CREATE", "Tạo giao dịch kho " + t.getId() + " (" + t.getType().getLabel() + ") - "
                    + item.getCode() + ", SL " + t.getDelta() + ", lô " + t.getLotNo());
            BoCongCuGiaoDien.info(this, "Đã tạo giao dịch " + t.getId() + " (Chờ xác nhận).\nTồn kho sẽ thay đổi sau khi bạn bấm \"Xác nhận\".");
            clearForm();
            selectTxn(t.getId());
        } catch (IllegalArgumentException ex) {
            BoCongCuGiaoDien.warn(this, ex.getMessage());
        } catch (java.sql.SQLException ex) {
            ex.printStackTrace();
            BoCongCuGiaoDien.warn(this, "Không đọc được giá nhập của thuốc/vật tư từ SQL Server. Kiểm tra giá trong danh mục kho rồi thử lại.");
        }
    }

    private void onConfirm() {
        String id = selectedTxnId();
        if (id == null) {
            BoCongCuGiaoDien.warn(this, "Vui lòng chọn giao dịch cần xác nhận.");
            return;
        }
        if (!BoCongCuGiaoDien.confirm(this, "Xác nhận giao dịch " + id + "?\nTồn kho sẽ được cập nhật và không thể hoàn tác (chỉ có thể điều chỉnh).")) {
            return;
        }
        try {
            store.validatePending(id);
            GiaoDichKho pending = store.transaction(id);
            if (pending != null) {
                MatHang item=store.item(pending.getItemCode());
                if(item!=null&&item.getCategory()==BoNhoKho.DanhMucKho.THUOC) {
                    new LoThuocDAO().applyDelta(pending.getItemCode(),pending.getLotNo(),pending.getDelta(),pending.getExpiry(),item.getUnit());
                } else if(item!=null&&item.getCategory()==BoNhoKho.DanhMucKho.VAT_TU) {
                    VatTuDAO dao=new VatTuDAO();
                    boolean updated=pending.getDelta()>0?dao.increaseInventory(pending.getItemCode(),pending.getDelta())
                            :dao.deductInventory(pending.getItemCode(),-pending.getDelta());
                    if(!updated) throw new java.sql.SQLException("Không đủ tồn hoặc không tìm thấy mặt hàng trong SQL Server.");
                }
            }
            GiaoDichKho t = store.confirm(id, currentUser);
            NhatKyKiemToan.event("CONFIRM", "Xác nhận giao dịch kho " + t.getId() + " (" + t.getType().getLabel() + ") - "
                    + t.getItemCode() + ", biến động " + t.getDelta());
        } catch (java.sql.SQLException ex) {
            BoCongCuGiaoDien.warn(this, "Không thể cập nhật tồn kho trên SQL Server. Phiếu chưa được xác nhận.\n" + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            BoCongCuGiaoDien.warn(this, ex.getMessage());
        }
    }

    private void onCancel() {
        String id = selectedTxnId();
        if (id == null) {
            BoCongCuGiaoDien.warn(this, "Vui lòng chọn giao dịch cần hủy.");
            return;
        }
        if (!BoCongCuGiaoDien.confirm(this, "Hủy giao dịch " + id + "?")) {
            return;
        }
        try {
            store.cancel(id, currentUser);
            NhatKyKiemToan.event("CANCEL", "Hủy giao dịch kho " + id);
        } catch (IllegalArgumentException ex) {
            BoCongCuGiaoDien.warn(this, ex.getMessage());
        }
    }

    private void reloadAll() {
        String keep = selectedTxnId();
        MatHang selItem = selectedItem();
        model.setRowCount(0);
        List<GiaoDichKho> list = store.transactions();
        for (int i = list.size() - 1; i >= 0; i--) {
            GiaoDichKho t = list.get(i);
            MatHang it = store.item(t.getItemCode());
            LocalDate exp = store.expiryOf(t.getItemCode(), t.getLotNo());
            if (exp == null) exp = t.getExpiry();
            model.addRow(new Object[]{
                t.getId(), t.getCreatedAt().format(BoCongCuGiaoDien.DATE_TIME_FMT), t.getType().getLabel(),
                t.getItemCode(), it == null ? "" : it.getName(), t.getLotNo(), BoCongCuGiaoDien.fmt(exp),
                t.getDelta(), it == null ? "" : it.getUnit(), t.getDonGiaNhap(), t.getThanhTien(), t.getReason(),
                t.getStatus().getLabel()
            });
        }
        if (keep != null) selectTxn(keep);
        syncSelectedTxn();
        if (selItem != null) updateStockInfo();
    }

    private void applyFilter() {
        List<RowFilter<DefaultTableModel, Object>> fs = new ArrayList<>();
        String kw = txtSearch.getText().trim();
        if (!kw.isEmpty()) {
            fs.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kw)));
        }
        String st = (String) cbStatusFilter.getSelectedItem();
        if (st != null && !ALL.equals(st)) {
            fs.add(RowFilter.regexFilter("^" + Pattern.quote(st) + "$", COL_STATUS));
        }
        sorter.setRowFilter(fs.isEmpty() ? null : RowFilter.andFilter(fs));
    }

    private String selectedTxnId() {
        int r = table.getSelectedRow();
        if (r == -1) return null;
        return String.valueOf(model.getValueAt(table.convertRowIndexToModel(r), 0));
    }

    private void selectTxn(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (id.equals(model.getValueAt(i, 0))) {
                int v = table.convertRowIndexToView(i);
                if (v >= 0) {
                    table.setRowSelectionInterval(v, v);
                    table.scrollRectToVisible(table.getCellRect(v, 0, true));
                }
                return;
            }
        }
    }

    private void syncSelectedTxn() {
        String id = selectedTxnId();
        GiaoDichKho t = id == null ? null : store.transaction(id);
        boolean pending = t != null && t.getStatus() == TrangThaiGiaoDichKho.CHO_XAC_NHAN;
        btnConfirm.setEnabled(pending);
        btnCancel.setEnabled(pending);
        if (t == null) {
            lblSelected.setText("Chọn giao dịch trong bảng để xác nhận / hủy.");
        } else {
            lblSelected.setText("Đang chọn: " + t.getId() + " - " + t.getStatus().getLabel());
        }
    }

    private static BoCongCuGiaoDien.BoVeChuMau statusRenderer() {
        Map<String, Color> m = new HashMap<>();
        m.put(TrangThaiGiaoDichKho.CHO_XAC_NHAN.getLabel(), BoCongCuGiaoDien.ORANGE_ACCENT);
        m.put(TrangThaiGiaoDichKho.DA_XAC_NHAN.getLabel(), BoCongCuGiaoDien.GREEN_ACCENT);
        m.put(TrangThaiGiaoDichKho.DA_HUY.getLabel(), BoCongCuGiaoDien.MUTED);
        return new BoCongCuGiaoDien.BoVeChuMau(m);
    }

    private void reloadMedicineLotsFromSql() {
        reloadCatalogFromSql(true);
    }

    private void reloadCatalogFromSql(boolean showError) {
        try {
            List<LoThuoc> lots=new LoThuocDAO().listLots();
            List<LoThuocSnapshot> snapshots=new ArrayList<>();
            for(LoThuoc lot:lots) snapshots.add(new LoThuocSnapshot(lot.maThuoc,lot.tenThuoc,lot.soLo,lot.donViTinh,lot.hanSuDung,lot.soLuongTon,lot.giaNhap));
            String keep=selectedItem()==null?null:selectedItem().getCode();
            adjusting=true;
            store.replaceMedicineLots(snapshots);
            List<MatHang> catalog = new ArrayList<>();
            java.util.Map<String, String[]> medicineInfo = new java.util.LinkedHashMap<>();
            String medicineSql = "SELECT MaThuoc, TenThuoc, COALESCE(NULLIF(QuyCachDongGoi,N''),N'Đơn vị') DonViTinh FROM THUOC WHERE TrangThai = 1 ORDER BY MaThuoc";
            try (java.sql.Connection c = sql.DBConnection.getConnection(); java.sql.PreparedStatement p = c.prepareStatement(medicineSql); java.sql.ResultSet rs = p.executeQuery()) {
                while (rs.next()) medicineInfo.put(rs.getString("MaThuoc"), new String[]{rs.getString("TenThuoc"), rs.getString("DonViTinh")});
            }
            for (LoThuoc lot : lots) medicineInfo.put(lot.maThuoc, new String[]{lot.tenThuoc, lot.donViTinh});
            for (java.util.Map.Entry<String, String[]> entry : medicineInfo.entrySet())
                catalog.add(new MatHang(entry.getKey(), entry.getValue()[0], BoNhoKho.DanhMucKho.THUOC, entry.getValue()[1], 0));
            for (models.entity.VatTu vt : new VatTuDAO().getAllOrThrow())
                catalog.add(new MatHang(vt.getMaVatTuValue(), vt.getTenVatTu(), BoNhoKho.DanhMucKho.VAT_TU, vt.getDonViTinh(), 0));
            store.replaceCatalog(catalog);
            refreshItemChoices();
            if(keep!=null)for(int i=0;i<cbItem.getItemCount();i++)if(cbItem.getItemAt(i).getCode().equals(keep)){cbItem.setSelectedIndex(i);break;}
            adjusting=false;
        } catch(java.sql.SQLException ex) {
            adjusting=false;
            store.replaceCatalog(new ArrayList<MatHang>());
            refreshItemChoices();
            if(showError && isShowing()) BoCongCuGiaoDien.warn(this,"Không tải được danh mục thuốc/vật tư và lô từ SQL Server: "+ex.getMessage());
        }
    }

    /** Refreshes the SQL catalog each time this screen is opened from the main menu. */
    public void refreshDataFromSql() {
        reloadCatalogFromSql(true);
        reloadAll();
    }

    private void refreshItemChoices() {
        String keep=selectedItem()==null?null:selectedItem().getCode();
        adjusting=true;
        try {
            cbItem.removeAllItems();
            for(MatHang item:store.items()) cbItem.addItem(item);
            if(keep!=null) for(int i=0;i<cbItem.getItemCount();i++)
                if(cbItem.getItemAt(i).getCode().equals(keep)){cbItem.setSelectedIndex(i);break;}
        } finally { adjusting=false; }
        syncForm();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        store.addListener(refreshListener);
        syncForm();
        reloadAll();
    }

    @Override
    public void removeNotify() {
        store.removeListener(refreshListener);
        super.removeNotify();
    }
}
