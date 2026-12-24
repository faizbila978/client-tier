package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import net.miginfocom.swing.MigLayout;
import api.DellthaTaniApiClient;
import model.*;
import worker.Tugas;

public class BarangMasukPanel extends JPanel {
    private final DellthaTaniApiClient api = new DellthaTaniApiClient();
    private final JComboBox<Pemasok> pemasok = new JComboBox<>();
    private final JComboBox<ProdukTani> produk = new JComboBox<>();
    private final JTextField tanggal = new JTextField(java.time.LocalDate.now().toString());
    private final JTextField kadaluarsa = new JTextField();
    private final JSpinner jumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "Produk", "Jumlah", "Kedaluwarsa" }, 0);
    private final java.util.List<java.util.Map<String, Object>> items = new java.util.ArrayList<>();

    public BarangMasukPanel() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[][grow]", ""));
        add(UiStyleHelper.createPageTitle("Barang Masuk"), "span, wrap");
        baris("Pemasok", pemasok);
        baris("Tanggal (yyyy-MM-dd)", tanggal);
        baris("Produk", produk);
        baris("Jumlah", jumlah);
        baris("Kedaluwarsa (yyyy-MM-dd)", kadaluarsa);
        JButton tambah = new JButton("Tambah Barang"), simpan = new JButton("Simpan Penerimaan");
        add(tambah, "span, split 2");
        add(simpan, "wrap");
        add(UiStyleHelper.wrapTable(new JTable(model)), "span, grow, push");
        tambah.addActionListener(e -> tambah());
        simpan.addActionListener(e -> simpan());
    }

    private void baris(String label, JComponent c) {
        add(new JLabel(label));
        add(c, "growx, wrap");
    }

    private void tambah() {
        ProdukTani p = (ProdukTani) produk.getSelectedItem();
        if (p == null) {
            return;
        }
        var item = new java.util.HashMap<String, Object>();
        item.put("idProduk", p.getId());
        item.put("jumlah", jumlah.getValue());
        String exp = kadaluarsa.getText().trim();
        item.put("tglKadaluarsa", exp.isEmpty() ? null : exp);
        items.add(item);
        model.addRow(new Object[] { p.getNamaBarang(), jumlah.getValue(), exp });
    }

    private void simpan() {
        Pemasok s = (Pemasok) pemasok.getSelectedItem();
        if (s == null || items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih pemasok dan tambahkan minimal satu barang.");
            return;
        }
        var body = java.util.Map.of("idPemasok", s.getId(), "tanggal", tanggal.getText().trim(),
                "items", new java.util.ArrayList<>(items));
        new Tugas<>(() -> { api.kirim("POST", "/barangmasuk", body); return true; }, ok -> {
            items.clear();
            model.setRowCount(0);
            JOptionPane.showMessageDialog(this, "Penerimaan tersimpan, stok bertambah.");
        }).execute();
    }

    public void muat() {
        new Tugas<>(api::getPemasokList, list -> {
            pemasok.removeAllItems();
            list.forEach(pemasok::addItem);
        }).execute();
        new Tugas<>(api::getStokSaatIni, list -> {
            produk.removeAllItems();
            list.forEach(produk::addItem);
        }).execute();
    }
}
