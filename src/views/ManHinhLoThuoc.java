package views;

import controllers.NhatKyKiemToan;
import controllers.BoNhoKho;
import controllers.BoNhoKho.LoThuocSnapshot;
import controllers.TruongChonNgay;
import models.dao.LoThuocDAO;
import models.dao.LoThuocDAO.LoThuoc;
import models.dao.LoThuocDAO.ThuocLuaChon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Creates and displays medicine lots used by the warehouse adjustment screen. */
public class ManHinhLoThuoc extends JPanel {
    private final LoThuocDAO dao = new LoThuocDAO();
    private final JComboBox<ThuocLuaChon> cbMedicine = new JComboBox<>();
    private final JTextField txtLot = BoCongCuGiaoDien.textField();
    private final TruongChonNgay txtExpiry = new TruongChonNgay();
    private final JTextField txtQty = BoCongCuGiaoDien.textField();
    private final JTextField txtUnit = BoCongCuGiaoDien.textField();
    private final JTextField txtCost = BoCongCuGiaoDien.textField();
    private final JTextField txtRetail = BoCongCuGiaoDien.textField();
    private final JTextField txtSupplier = BoCongCuGiaoDien.textField();
    private final JTextField txtNote = BoCongCuGiaoDien.textField();
    private final DefaultTableModel model = BoCongCuGiaoDien.readOnlyModel(
            new String[]{"Mã thuốc","Tên thuốc","Số lô","Hạn sử dụng","Tồn lô","ĐVT","Giá nhập","Giá bán","Giá trị tồn","Nhà cung cấp"},
            String.class,String.class,String.class,String.class,Integer.class,String.class,BigDecimal.class,BigDecimal.class,BigDecimal.class,String.class);
    private final JTable table = new JTable(model);

    public ManHinhLoThuoc() {
        setLayout(new BorderLayout());
        setBackground(BoCongCuGiaoDien.BG_CANVAS);
        JPanel root=BoCongCuGiaoDien.pageRoot();
        add(root,BorderLayout.CENTER);
        JButton refresh=BoCongCuGiaoDien.button("Làm mới",BoCongCuGiaoDien.PINK_ACCENT,95);
        refresh.addActionListener(e->reload());
        root.add(BoCongCuGiaoDien.pageHeader("Quản lý lô hàng",refresh),BorderLayout.NORTH);

        JPanel body=new JPanel(new BorderLayout(14,0)); body.setOpaque(false);
        body.add(buildForm(),BorderLayout.WEST);
        table.setAutoCreateRowSorter(true);
        BoCongCuGiaoDien.styleTable(table);
        BoCongCuGiaoDien.setColumnWidths(table,75,170,100,100,75,85,110,110,125,150);
        body.add(BoCongCuGiaoDien.scroll(table),BorderLayout.CENTER);
        root.add(body,BorderLayout.CENTER);
        cbMedicine.addActionListener(e->copyMedicinePrices());
        reload();
    }

    private JPanel buildForm() {
        JPanel card=BoCongCuGiaoDien.card();
        card.setPreferredSize(new Dimension(330,0));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16,18,16,18));
        JLabel title=new JLabel("Thông tin lô nhập"); title.setFont(BoCongCuGiaoDien.font(Font.BOLD,15));
        title.setForeground(BoCongCuGiaoDien.TEXT_DARK); title.setAlignmentX(Component.LEFT_ALIGNMENT); card.add(title);
        card.add(Box.createVerticalStrut(12));
        BoCongCuGiaoDien.styleCombo(cbMedicine);
        txtExpiry.setPreferredSize(new Dimension(290,34)); txtExpiry.setMaximumSize(new Dimension(290,34));
        txtExpiry.setAlignmentX(Component.LEFT_ALIGNMENT);
        row(card,"Thuốc:",cbMedicine); row(card,"Mã lô:",txtLot); row(card,"Hạn sử dụng (dd/MM/yyyy):",txtExpiry);
        row(card,"Số lượng ban đầu:",txtQty); row(card,"Đơn vị tính:",txtUnit);
        row(card,"Giá nhập mỗi đơn vị (VNĐ):",txtCost); row(card,"Giá bán mỗi đơn vị (VNĐ):",txtRetail);
        row(card,"Nhà cung cấp:",txtSupplier); row(card,"Ghi chú:",txtNote);
        JButton save=BoCongCuGiaoDien.button("Tạo lô",BoCongCuGiaoDien.BLUE_PRIMARY,Integer.MAX_VALUE);
        save.setAlignmentX(Component.LEFT_ALIGNMENT); save.addActionListener(e->createLot());
        card.add(Box.createVerticalStrut(10)); card.add(save); card.add(Box.createVerticalGlue());
        return card;
    }

    private static void row(JPanel p,String label,JComponent field) {
        JLabel l=BoCongCuGiaoDien.fieldLabel(label); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(l); p.add(Box.createVerticalStrut(3)); p.add(field); p.add(Box.createVerticalStrut(7));
    }

    private void copyMedicinePrices() {
        ThuocLuaChon m=(ThuocLuaChon)cbMedicine.getSelectedItem();
        if(m==null)return;
        txtUnit.setText(m.donViTinh==null||m.donViTinh.trim().isEmpty()?"Đơn vị":m.donViTinh.trim());
        txtCost.setText(m.giaNhap==null?"0":m.giaNhap.stripTrailingZeros().toPlainString());
        txtRetail.setText(m.giaBan==null?"0":m.giaBan.stripTrailingZeros().toPlainString());
    }

    private void createLot() {
        ThuocLuaChon medicine=(ThuocLuaChon)cbMedicine.getSelectedItem();
        String lot=txtLot.getText().trim();
        if(medicine==null||lot.isEmpty()||txtUnit.getText().trim().isEmpty()) {
            BoCongCuGiaoDien.warn(this,"Chọn thuốc, nhập mã lô và đơn vị tính trước khi lưu."); return;
        }
        int qty; BigDecimal cost,retail; LocalDate expiry;
        try {
            qty=Integer.parseInt(txtQty.getText().trim());
            cost=new BigDecimal(txtCost.getText().trim().replace(",",""));
            retail=new BigDecimal(txtRetail.getText().trim().replace(",",""));
            expiry=BoCongCuGiaoDien.parseDate(txtExpiry.getText());
            if(qty<0||cost.signum()<=0||retail.signum()<0)throw new NumberFormatException();
            if(!txtExpiry.getText().trim().isEmpty()&&expiry==null)throw new DateTimeParseException("Ngày không hợp lệ",txtExpiry.getText(),0);
        } catch(DateTimeParseException ex) {
            BoCongCuGiaoDien.warn(this,"Hạn sử dụng phải đúng định dạng dd/MM/yyyy."); return;
        } catch(NumberFormatException ex) {
            BoCongCuGiaoDien.warn(this,"Giá nhập phải lớn hơn 0; số lượng và giá bán không được âm."); return;
        }
        if(expiry!=null&&expiry.isBefore(LocalDate.now())) { BoCongCuGiaoDien.warn(this,"Hạn sử dụng không thể ở trước ngày hiện tại."); return; }
        try {
            dao.createLot(medicine.maThuoc,lot,expiry,qty,txtUnit.getText(),cost,retail,txtSupplier.getText(),txtNote.getText());
            BoNhoKho.getInstance().addMedicineLot(new LoThuocSnapshot(
                    medicine.maThuoc,medicine.tenThuoc,lot,txtUnit.getText().trim(),expiry,qty,cost));
            NhatKyKiemToan.event("CREATE","Tạo lô hàng "+medicine.maThuoc+" / "+lot+", SL "+qty+", giá nhập "+cost);
            BoCongCuGiaoDien.info(this,"Đã lưu lô hàng vào SQL Server. Lô hàng sẽ xuất hiện trong màn hình cập nhật kho.");
            txtLot.setText(""); txtQty.setText(""); txtExpiry.setText(""); txtSupplier.setText(""); txtNote.setText("");
            reload();
        } catch(SQLException ex) {
            BoCongCuGiaoDien.warn(this,"Không thể lưu lô thuốc: "+ex.getMessage());
        }
    }

    private void reload() {
        model.setRowCount(0);
        try {
            List<ThuocLuaChon> medicines=dao.medicines();
            Object selected=cbMedicine.getSelectedItem();
            cbMedicine.removeAllItems(); for(ThuocLuaChon m:medicines)cbMedicine.addItem(m);
            if(selected!=null) for(int i=0;i<cbMedicine.getItemCount();i++) if(cbMedicine.getItemAt(i).maThuoc.equals(((ThuocLuaChon)selected).maThuoc))cbMedicine.setSelectedIndex(i);
            if(cbMedicine.getSelectedItem()==null&&cbMedicine.getItemCount()>0)cbMedicine.setSelectedIndex(0);
            for(LoThuoc l:dao.listLots()) {
                BigDecimal value=l.giaNhap.multiply(BigDecimal.valueOf(l.soLuongTon));
                model.addRow(new Object[]{l.maThuoc,l.tenThuoc,l.soLo,BoCongCuGiaoDien.fmt(l.hanSuDung),l.soLuongTon,l.donViTinh,l.giaNhap,l.giaBan,value,l.nhaCungCap});
            }
            copyMedicinePrices();
        } catch(SQLException ex) {
            BoCongCuGiaoDien.warn(this,"Không tải được danh sách thuốc/lô từ SQL Server: "+ex.getMessage());
        }
    }

    @Override public void addNotify() { super.addNotify(); reload(); }
}
