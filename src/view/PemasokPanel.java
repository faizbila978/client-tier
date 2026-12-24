package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import net.miginfocom.swing.MigLayout;
import api.DellthaTaniApiClient;
import model.*;
import worker.Tugas;

public class PemasokPanel extends JPanel {
    private final DellthaTaniApiClient api = new DellthaTaniApiClient();
    private final String[] kunci = { "kode_pemasok", "nama_pemasok", "kontak_person", "no_telepon", "alamat" };
    private final JTextField[] f = new JTextField[5];
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "Kode", "Nama", "Kontak", "Telepon", "Alamat" }, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private java.util.List<Pemasok> data = java.util.List.of();

    public PemasokPanel() {
        setBackground(UiStyleHelper.BG_PAGE);
        setLayout(new MigLayout("fill, insets 24 28 24 28", "[][grow]", ""));
        add(UiStyleHelper.createPageTitle("Data Pemasok"), "span, wrap");
        String[] label = { "Kode", "Nama Pemasok", "Kontak Person", "No. Telepon", "Alamat" };
        for (int i = 0; i < 5; i++) {
            f[i] = new JTextField();
            add(new JLabel(label[i]));
            add(f[i], "growx, wrap");
        }
        JButton baru = new JButton("Baru"), simpan = new JButton("Simpan"), hapus = new JButton("Hapus");
        add(baru, "span, split 3");
        add(simpan);
        add(hapus, "wrap");
        add(UiStyleHelper.wrapTable(table), "span, grow, push");
        baru.addActionListener(e -> table.clearSelection());
        simpan.addActionListener(e -> simpan());
        hapus.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && JOptionPane.showConfirmDialog(this, "Hapus pemasok ini?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                ubah("DELETE", "/pemasok/" + data.get(r).getId(), null);
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            for (int i = 0; i < 5; i++) {
                f[i].setText(r < 0 ? "" : String.valueOf(model.getValueAt(r, i)));
            }
        });
    }

    private void simpan() {
        var body = new java.util.HashMap<String, String>();
        for (int i = 0; i < 5; i++) {
            body.put(kunci[i], f[i].getText().trim());
        }
        int r = table.getSelectedRow();
        ubah(r < 0 ? "POST" : "PUT", "/pemasok" + (r < 0 ? "" : "/" + data.get(r).getId()), body);
    }

    private void ubah(String method, String path, Object body) {
        new Tugas<>(() -> { api.kirim(method, path, body); return true; }, ok -> muat()).execute();
    }

    public void muat() {
        new Tugas<>(api::getPemasokList, list -> {
            data = list;
            model.setRowCount(0);
            for (Pemasok p : list) {
                model.addRow(new Object[] { p.getKodePemasok(), p.getNamaPemasok(),
                        p.getKontakPerson(), p.getNoTelepon(), p.getAlamat() });
            }
        }).execute();
    }
}
