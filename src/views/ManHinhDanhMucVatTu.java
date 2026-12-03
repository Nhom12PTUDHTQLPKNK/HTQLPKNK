package views;

import models.dao.VatTuDAO;
import models.entity.VatTu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Date;

/** SQL backed catalog maintenance screen for clinic supplies. */
public class ManHinhDanhMucVatTu extends JPanel {
    private final VatTuDAO dao = new VatTuDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã vật tư", "Tên vật tư", "Đơn vị tính", "Tồn kho", "Ngày sử dụng"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    public ManHinhDanhMucVatTu() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BoCongCuGiaoDien.BG_CANVAS);
        JPanel root = BoCongCuGiaoDien.pageRoot();
        add(root, BorderLayout.CENTER);
        JPanel actions = BoCongCuGiaoDien.toolbar();
        JButton add = BoCongCuGiaoDien.button("Thêm vật tư", BoCongCuGiaoDien.BLUE_PRIMARY, 115);
        JButton edit = BoCongCuGiaoDien.button("Sửa", BoCongCuGiaoDien.GREEN_ACCENT, 75);
        JButton delete = BoCongCuGiaoDien.button("Xóa", BoCongCuGiaoDien.RED_ACCENT, 75);
        JButton refresh = BoCongCuGiaoDien.button("Làm mới", BoCongCuGiaoDien.PINK_ACCENT, 90);
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(refresh);
        root.add(BoCongCuGiaoDien.pageHeader("Danh mục vật tư", actions), BorderLayout.NORTH);
        BoCongCuGiaoDien.styleTable(table);
        table.setAutoCreateRowSorter(true);
        root.add(BoCongCuGiaoDien.scroll(table), BorderLayout.CENTER);
        add.addActionListener(e -> editRow(null));
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> reload());
        reload();
    }

    private void reload() {
        model.setRowCount(0);
        try {
            for (VatTu item : dao.getAllOrThrow()) model.addRow(new Object[]{item.getMaVatTu(), item.getTenVatTu(),
                    item.getDonViTinh(), item.getSoLuongTon(), item.getNgaySuDung()});
        } catch (SQLException ex) { BoCongCuGiaoDien.warn(this, "Không tải được danh mục vật tư từ SQL Server: " + ex.getMessage()); }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { BoCongCuGiaoDien.warn(this, "Vui lòng chọn vật tư cần sửa."); return; }
        int modelRow = table.convertRowIndexToModel(row);
        VatTu item = new VatTu();
        item.setMaVatTu(String.valueOf(model.getValueAt(modelRow, 0)));
        item.setTenVatTu(String.valueOf(model.getValueAt(modelRow, 1)));
        item.setDonViTinh(String.valueOf(model.getValueAt(modelRow, 2)));
        item.setSoLuongTon(Integer.valueOf(String.valueOf(model.getValueAt(modelRow, 3))));
        editRow(item);
    }

    private void editRow(VatTu existing) {
        JTextField code = new JTextField(existing == null ? "" : existing.getMaVatTu());
        JTextField name = new JTextField(existing == null ? "" : existing.getTenVatTu());
        JTextField unit = new JTextField(existing == null ? "" : existing.getDonViTinh());
        JTextField qty = new JTextField(existing == null ? "0" : String.valueOf(existing.getSoLuongTon()));
        code.setEnabled(existing == null);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Mã vật tư:")); form.add(code);
        form.add(new JLabel("Tên vật tư:")); form.add(name);
        form.add(new JLabel("Đơn vị tính:")); form.add(unit);
        form.add(new JLabel("Tồn kho:")); form.add(qty);
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Thêm vật tư" : "Sửa vật tư",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            int stock = Integer.parseInt(qty.getText().trim());
            if (stock < 0 || code.getText().trim().isEmpty() || name.getText().trim().isEmpty() || unit.getText().trim().isEmpty())
                throw new IllegalArgumentException("Mã, tên, đơn vị phải có giá trị và tồn kho không âm.");
            VatTu item = existing == null ? new VatTu() : existing;
            item.setMaVatTu(code.getText().trim()); item.setTenVatTu(name.getText().trim());
            item.setDonViTinh(unit.getText().trim()); item.setSoLuongTon(stock);
            item.setNgaySuDung(existing == null ? java.sql.Date.valueOf(java.time.LocalDate.now()) : existing.getNgaySuDung());
            boolean saved = existing == null ? dao.insert(item) : dao.update(item);
            if (!saved) throw new SQLException("Không tìm thấy bản ghi cần cập nhật.");
            reload();
        } catch (NumberFormatException ex) { BoCongCuGiaoDien.warn(this, "Tồn kho phải là số nguyên không âm."); }
        catch (IllegalArgumentException | SQLException ex) { BoCongCuGiaoDien.warn(this, "Không lưu được vật tư: " + ex.getMessage()); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { BoCongCuGiaoDien.warn(this, "Vui lòng chọn vật tư cần xóa."); return; }
        String code = String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
        if (!BoCongCuGiaoDien.confirm(this, "Xóa vật tư " + code + "?")) return;
        try { if (!dao.delete(code)) throw new SQLException("Không tìm thấy vật tư."); reload(); }
        catch (SQLException ex) { BoCongCuGiaoDien.warn(this, "Không xóa được vật tư: " + ex.getMessage()); }
    }
}
