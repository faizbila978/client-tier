package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import com.formdev.flatlaf.FlatClientProperties;

import model.KategoriProduk;
import model.Pemasok;
import model.ProdukTani;
import model.Satuan;
import net.miginfocom.swing.MigLayout;

public class StokProdukDialog extends JDialog {

    private final JTextField kodeField = new JTextField(22);
    private final JTextField namaField = new JTextField(22);
    private final JComboBox<KategoriProduk> kategoriCombo = new JComboBox<>();
    private final JComboBox<Satuan> satuanCombo = new JComboBox<>();
    private final JComboBox<Pemasok> pemasokCombo = new JComboBox<>();
    private final JSpinner stokSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JSpinner minimumSpinner = new JSpinner(new SpinnerNumberModel(5, 0, 100000, 1));
    private final JButton saveButton = new JButton("Simpan");
    private final JButton cancelButton = new JButton("Batal");

    private final ProdukTani produk;

    public StokProdukDialog(JFrame owner, ProdukTani produkToEdit,
            List<KategoriProduk> kategoriList,
            List<Satuan> satuanList,
            List<Pemasok> pemasokList) {
        super(owner, produkToEdit == null ? "Tambah Produk Stok Saat Ini" : "Kelola / Ubah Stok Produk", true);
        this.produk = produkToEdit != null ? produkToEdit : new ProdukTani();

        for (KategoriProduk k : kategoriList) {
            kategoriCombo.addItem(k);
        }
        for (Satuan s : satuanList) {
            satuanCombo.addItem(s);
        }
        for (Pemasok p : pemasokList) {
            pemasokCombo.addItem(p);
        }

        setupUI();

        if (produkToEdit != null) {
            kodeField.setText(produkToEdit.getKodeBarang());
            namaField.setText(produkToEdit.getNamaBarang());
            stokSpinner.setValue(Math.max(0, produkToEdit.getStok()));
            minimumSpinner.setValue(Math.max(0, produkToEdit.getStokMinimum()));
            selectKategori(produkToEdit.getIdKategoriProduk());
            selectSatuan(produkToEdit.getIdSatuan());
            selectPemasok(produkToEdit.getIdPemasok());
        }
    }

    private void setupUI() {
        setLayout(new MigLayout("fill, insets 24 26 20 26", "[right]16[grow]", "[]10[]10[]10[]10[]10[]10[]18[]"));

        add(new JLabel("Kode Barang"));
        add(kodeField, "growx, h 30!, wrap");

        add(new JLabel("Nama Produk"));
        add(namaField, "growx, h 30!, wrap");

        add(new JLabel("Kategori"));
        add(kategoriCombo, "growx, h 30!, wrap");

        add(new JLabel("Satuan"));
        add(satuanCombo, "growx, h 30!, wrap");

        add(new JLabel("Pemasok"));
        add(pemasokCombo, "growx, h 30!, wrap");

        add(new JLabel("Stok Saat Ini"));
        add(stokSpinner, "growx, h 30!, wrap");

        add(new JLabel("Stok Minimum"));
        add(minimumSpinner, "growx, h 30!, wrap");

        saveButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveButton.setBackground(new Color(220, 220, 220));
        saveButton.setForeground(UiStyleHelper.TEXT_PRIMARY);
        saveButton.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");

        cancelButton.setBackground(Color.WHITE);
        cancelButton.setForeground(UiStyleHelper.TEXT_PRIMARY);
        cancelButton.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #8C8C8C");
        cancelButton.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new MigLayout("insets 0", "[]10[]"));
        btnPanel.add(cancelButton, "h 32!, w 86!");
        btnPanel.add(saveButton, "h 32!, w 96!");
        add(btnPanel, "span, right");

        setMinimumSize(new Dimension(470, 390));
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void selectKategori(int id) {
        for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
            if (kategoriCombo.getItemAt(i).getId() == id) {
                kategoriCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSatuan(int id) {
        for (int i = 0; i < satuanCombo.getItemCount(); i++) {
            if (satuanCombo.getItemAt(i).getId() == id) {
                satuanCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectPemasok(int id) {
        for (int i = 0; i < pemasokCombo.getItemCount(); i++) {
            if (pemasokCombo.getItemAt(i).getId() == id) {
                pemasokCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public boolean validateInput() {
        if (kodeField.getText().trim().isEmpty() || namaField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Kode Barang dan Nama Produk wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (kategoriCombo.getSelectedItem() == null
                || satuanCombo.getSelectedItem() == null
                || pemasokCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                    "Kategori, Satuan, dan Pemasok wajib dipilih.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    public ProdukTani getProduk() {
        produk.setKodeBarang(kodeField.getText().trim());
        produk.setNamaBarang(namaField.getText().trim());

        KategoriProduk k = (KategoriProduk) kategoriCombo.getSelectedItem();
        Satuan s = (Satuan) satuanCombo.getSelectedItem();
        Pemasok p = (Pemasok) pemasokCombo.getSelectedItem();

        if (k != null) {
            produk.setIdKategoriProduk(k.getId());
            produk.setNamaKategori(k.getNamaKategori());
        }
        if (s != null) {
            produk.setIdSatuan(s.getId());
            produk.setNamaSatuan(s.getNamaSatuan());
        }
        if (p != null) {
            produk.setIdPemasok(p.getId());
            produk.setNamaPemasok(p.getNamaPemasok());
        }
        produk.setStok(((Number) stokSpinner.getValue()).intValue());
        produk.setStokMinimum(((Number) minimumSpinner.getValue()).intValue());
        return produk;
    }
}
