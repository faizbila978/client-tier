package controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.BarangKeluarApiClient;
import api.ProdukApiClient;
import model.BarangKeluar;
import model.BarangKeluarDetail;
import model.JenisBarangKeluar;
import model.Produk;
import view.BarangKeluarPanel;
import view.MainFrame;
import worker.barangkeluar.DeleteBarangKeluarWorker;
import worker.barangkeluar.LoadBarangKeluarWorker;
import worker.barangkeluar.SaveBarangKeluarWorker;
import worker.barangkeluar.UpdateBarangKeluarWorker;

public class BarangKeluarController {
    private final MainFrame frame;
    private final BarangKeluarPanel panel;
    private final BarangKeluarApiClient bkApi = new BarangKeluarApiClient();
    private final ProdukApiClient produkApi = new ProdukApiClient();
    private final Runnable onTransaksiChanged;

    private List<BarangKeluar> allRiwayat = new ArrayList<>();
    private List<BarangKeluar> displayedRiwayat = new ArrayList<>();
    private BarangKeluar editingTransaksi = null;

    public BarangKeluarController(MainFrame frame, Runnable onTransaksiChanged) {
        this.frame = frame;
        this.panel = frame.getBarangKeluarPanel();
        this.onTransaksiChanged = onTransaksiChanged;
        setupListeners();
    }

    private void setupListeners() {
        panel.getTambahItemBtn().addActionListener(e -> addCurrentItemToDraft());
        panel.getHapusItemBtn().addActionListener(e -> removeSelectedDraftItem());
        panel.getBaruBtn().addActionListener(e -> resetForm());
        panel.getSimpanBtn().addActionListener(e -> saveOrUpdateTransaksi());
        panel.getHapusTransaksiBtn().addActionListener(e -> deleteSelectedTransaksi());
        panel.getRefreshBtn().addActionListener(e -> loadData(false));

        panel.getRiwayatTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getRiwayatTable().getSelectedRow();
                if (row >= 0 && row < displayedRiwayat.size()) {
                    populateFormForEdit(displayedRiwayat.get(row));
                }
            }
        });

        panel.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    public void loadData(boolean silentError) {
        JenisBarangKeluar prevJenis = (JenisBarangKeluar) panel.getJenisKeluarCombo().getSelectedItem();
        Produk prevProduk = (Produk) panel.getProdukCombo().getSelectedItem();

        new LoadBarangKeluarWorker(frame, bkApi, produkApi, silentError, bundle -> {
            allRiwayat = bundle.riwayatList() != null ? bundle.riwayatList() : new ArrayList<>();
            applyFilter();

            DefaultComboBoxModel<JenisBarangKeluar> jenisModel = new DefaultComboBoxModel<>();
            for (JenisBarangKeluar j : bundle.jenisList()) {
                jenisModel.addElement(j);
            }
            panel.getJenisKeluarCombo().setModel(jenisModel);
            if (prevJenis != null) {
                selectJenisById(prevJenis.getId());
            }

            DefaultComboBoxModel<Produk> produkModel = new DefaultComboBoxModel<>();
            for (Produk p : bundle.produkList()) {
                produkModel.addElement(p);
            }
            panel.getProdukCombo().setModel(produkModel);
            if (prevProduk != null) {
                selectProdukById(prevProduk.getId());
            }
        }).execute();
    }

    private void applyFilter() {
        String kw = panel.getSearchField().getText().trim().toLowerCase();
        displayedRiwayat = new ArrayList<>();
        for (BarangKeluar bk : allRiwayat) {
            if (kw.isEmpty()
                    || contains(bk.getNoTransaksi(), kw)
                    || contains(bk.getTanggal(), kw)
                    || contains(bk.getJenisKeluar(), kw)
                    || contains(bk.getProdukRingkasan(), kw)
                    || contains(bk.getKeterangan(), kw)) {
                displayedRiwayat.add(bk);
            }
        }
        panel.getRiwayatTableModel().setBarangKeluarList(displayedRiwayat);
    }

    private boolean contains(String source, String kw) {
        return source != null && source.toLowerCase().contains(kw);
    }

    private void addCurrentItemToDraft() {
        Produk selectedProduk = (Produk) panel.getProdukCombo().getSelectedItem();
        int qty = (Integer) panel.getJumlahSpinner().getValue();

        if (selectedProduk == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih produk terlebih dahulu!",
                    "Validasi Item",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (qty <= 0) {
            JOptionPane.showMessageDialog(frame,
                    "Jumlah keluar harus lebih dari 0!",
                    "Validasi Item",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int existingDraftQty = 0;
        for (BarangKeluarDetail d : panel.getDraftTableModel().getItems()) {
            if (d.getIdProdukTani() == selectedProduk.getId()) {
                existingDraftQty += d.getJumlahBarangKeluar();
            }
        }

        int previousOwnedQty = getPreviousOwnedQty(selectedProduk.getId());
        int maxAvailable = selectedProduk.getStok() + previousOwnedQty;

        if (existingDraftQty + qty > maxAvailable) {
            JOptionPane.showMessageDialog(frame,
                    "Stok produk '" + selectedProduk.getNamaBarang() + "' tidak mencukupi!\n"
                            + "Tersedia: " + maxAvailable + " " + selectedProduk.getNamaSatuan()
                            + ", total diminta: " + (existingDraftQty + qty),
                    "Stok Tidak Mencukupi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        BarangKeluarDetail item = new BarangKeluarDetail(
                selectedProduk.getId(),
                selectedProduk.getKodeBarang(),
                selectedProduk.getNamaBarang(),
                selectedProduk.getNamaSatuan(),
                qty);
        panel.getDraftTableModel().addOrMergeItem(item);
        panel.updateDraftVisibility();
        panel.getJumlahSpinner().setValue(1);
    }

    private int getPreviousOwnedQty(int idProduk) {
        if (editingTransaksi == null || editingTransaksi.getItems() == null) {
            return 0;
        }
        int sum = 0;
        for (BarangKeluarDetail d : editingTransaksi.getItems()) {
            if (d.getIdProdukTani() == idProduk) {
                sum += d.getJumlahBarangKeluar();
            }
        }
        return sum;
    }

    private void removeSelectedDraftItem() {
        int row = panel.getDraftTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Pilih item pada daftar draft yang ingin dihapus.");
            return;
        }
        panel.getDraftTableModel().removeAt(row);
        panel.updateDraftVisibility();
    }

    private void populateFormForEdit(BarangKeluar bk) {
        editingTransaksi = bk;
        panel.getModeBadgeLabel().setText("Mode: Edit Transaksi " + bk.getNoTransaksi());
        panel.getTanggalField().setText(bk.getTanggal());
        selectJenisById(bk.getIdJenisBarangKeluar());
        panel.getKeteranganField().setText(bk.getKeterangan() != null ? bk.getKeterangan() : "");

        panel.getDraftTableModel().setItems(bk.getItems());
        panel.updateDraftVisibility();

        if (bk.getItems() != null && !bk.getItems().isEmpty()) {
            BarangKeluarDetail first = bk.getItems().get(0);
            selectProdukById(first.getIdProdukTani());
            panel.getJumlahSpinner().setValue(Math.max(1, first.getJumlahBarangKeluar()));
        }
    }

    public void resetForm() {
        editingTransaksi = null;
        panel.getRiwayatTable().clearSelection();
        panel.getModeBadgeLabel().setText("Mode: Transaksi Baru");
        panel.getTanggalField().setText(LocalDate.now().toString());
        if (panel.getJenisKeluarCombo().getItemCount() > 0) {
            panel.getJenisKeluarCombo().setSelectedIndex(0);
        }
        if (panel.getProdukCombo().getItemCount() > 0) {
            panel.getProdukCombo().setSelectedIndex(0);
        }
        panel.getJumlahSpinner().setValue(1);
        panel.getKeteranganField().setText("");
        panel.getDraftTableModel().clear();
        panel.updateDraftVisibility();
    }

    private void saveOrUpdateTransaksi() {
        String tanggal = panel.getTanggalField().getText().trim();
        JenisBarangKeluar jenis = (JenisBarangKeluar) panel.getJenisKeluarCombo().getSelectedItem();
        String keterangan = panel.getKeteranganField().getText().trim();

        if (!tanggal.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(frame,
                    "Format tanggal harus YYYY-MM-DD (contoh: " + LocalDate.now() + ").",
                    "Validasi Tanggal",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (jenis == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih jenis barang keluar terlebih dahulu!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<BarangKeluarDetail> itemsToSave = panel.getDraftTableModel().getItems();
        if (itemsToSave.isEmpty()) {
            // Jika pengguna langsung klik Simpan tanpa Tambah Item, ambil item tunggal dari form
            Produk selectedProduk = (Produk) panel.getProdukCombo().getSelectedItem();
            int qty = (Integer) panel.getJumlahSpinner().getValue();
            if (selectedProduk == null || qty <= 0) {
                JOptionPane.showMessageDialog(frame,
                        "Pilih produk dan masukkan jumlah keluar (> 0) atau klik 'Tambah Item'.",
                        "Validasi Item",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            itemsToSave = new ArrayList<>();
            itemsToSave.add(new BarangKeluarDetail(
                    selectedProduk.getId(),
                    selectedProduk.getKodeBarang(),
                    selectedProduk.getNamaBarang(),
                    selectedProduk.getNamaSatuan(),
                    qty));
        }

        BarangKeluar payload = new BarangKeluar();
        payload.setTanggal(tanggal);
        payload.setIdJenisBarangKeluar(jenis.getId());
        payload.setKeterangan(keterangan);
        payload.setItems(itemsToSave);

        Runnable afterSuccess = () -> {
            resetForm();
            loadData(true);
            if (onTransaksiChanged != null) {
                onTransaksiChanged.run();
            }
        };

        if (editingTransaksi == null) {
            new SaveBarangKeluarWorker(frame, bkApi, payload, afterSuccess).execute();
        } else {
            payload.setId(editingTransaksi.getId());
            new UpdateBarangKeluarWorker(frame, bkApi, payload, afterSuccess).execute();
        }
    }

    private void deleteSelectedTransaksi() {
        if (editingTransaksi == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih salah satu transaksi pada tabel Riwayat Barang Keluar untuk dihapus.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus transaksi " + editingTransaksi.getNoTransaksi()
                        + " (" + editingTransaksi.getProdukRingkasan() + ")?\n"
                        + "Stok produk terkait akan dikembalikan secara otomatis.",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new DeleteBarangKeluarWorker(frame, bkApi, editingTransaksi, () -> {
                resetForm();
                loadData(true);
                if (onTransaksiChanged != null) {
                    onTransaksiChanged.run();
                }
            }).execute();
        }
    }

    private void selectJenisById(int id) {
        JComboBox<JenisBarangKeluar> combo = panel.getJenisKeluarCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectProdukById(int id) {
        JComboBox<Produk> combo = panel.getProdukCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
