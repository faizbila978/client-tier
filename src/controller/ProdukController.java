package controller;

import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.KategoriApiClient;
import api.PemasokApiClient;
import api.ProdukApiClient;
import api.SatuanApiClient;
import model.Kategori;
import model.Pemasok;
import model.Produk;
import model.Satuan;
import view.DataProdukPanel;
import view.MainFrame;
import worker.produk.DeleteProdukWorker;
import worker.produk.LoadProdukReferenceWorker;
import worker.produk.LoadProdukWorker;
import worker.produk.SaveProdukWorker;
import worker.produk.UpdateProdukWorker;

public class ProdukController {
    private final MainFrame frame;
    private final DataProdukPanel panel;

    private final ProdukApiClient produkApi = new ProdukApiClient();
    private final KategoriApiClient kategoriApi = new KategoriApiClient();
    private final SatuanApiClient satuanApi = new SatuanApiClient();
    private final PemasokApiClient pemasokApi = new PemasokApiClient();

    private List<Produk> allProduk = new ArrayList<>();
    private List<Produk> displayedProduk = new ArrayList<>();
    private Produk selectedProdukForEdit = null;
    private final Runnable onDataChangedCallback;

    public ProdukController(MainFrame frame, Runnable onDataChangedCallback) {
        this.frame = frame;
        this.panel = frame.getDataProdukPanel();
        this.onDataChangedCallback = onDataChangedCallback;
        setupListeners();
    }

    private void setupListeners() {
        panel.getBaruProdukBtn().addActionListener(e -> resetForm());
        panel.getSimpanProdukBtn().addActionListener(e -> saveOrUpdateProduk());
        panel.getHapusProdukBtn().addActionListener(e -> deleteSelectedProduk());
        panel.getRefreshProdukBtn().addActionListener(e -> {
            reloadReferences();
            loadAllProduk(false);
        });

        panel.getProdukTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getProdukTable().getSelectedRow();
                if (row >= 0 && row < displayedProduk.size()) {
                    populateForm(displayedProduk.get(row));
                }
            }
        });

        panel.getSearchProdukField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    public void reloadReferences() {
        Kategori prevKat = (Kategori) panel.getKategoriCombo().getSelectedItem();
        Satuan prevSat = (Satuan) panel.getSatuanCombo().getSelectedItem();
        Pemasok prevPem = (Pemasok) panel.getPemasokCombo().getSelectedItem();

        new LoadProdukReferenceWorker(kategoriApi, satuanApi, pemasokApi, bundle -> {
            DefaultComboBoxModel<Kategori> katModel = new DefaultComboBoxModel<>();
            for (Kategori k : bundle.kategoriList()) {
                katModel.addElement(k);
            }
            panel.getKategoriCombo().setModel(katModel);
            if (prevKat != null) {
                selectKategoriById(prevKat.getId());
            }

            DefaultComboBoxModel<Satuan> satModel = new DefaultComboBoxModel<>();
            for (Satuan s : bundle.satuanList()) {
                satModel.addElement(s);
            }
            panel.getSatuanCombo().setModel(satModel);
            if (prevSat != null) {
                selectSatuanById(prevSat.getId());
            }

            DefaultComboBoxModel<Pemasok> pemModel = new DefaultComboBoxModel<>();
            for (Pemasok pm : bundle.pemasokList()) {
                pemModel.addElement(pm);
            }
            panel.getPemasokCombo().setModel(pemModel);
            if (prevPem != null) {
                selectPemasokById(prevPem.getId());
            }
        }).execute();
    }

    public void loadAllProduk(boolean silentError) {
        new LoadProdukWorker(frame, produkApi, null, silentError, list -> {
            allProduk = list != null ? list : new ArrayList<>();
            applyFilter();
        }).execute();
    }

    private void applyFilter() {
        String kw = panel.getSearchProdukField().getText().trim().toLowerCase();
        displayedProduk = new ArrayList<>();
        for (Produk p : allProduk) {
            if (kw.isEmpty()
                    || contains(p.getKodeBarang(), kw)
                    || contains(p.getNamaBarang(), kw)
                    || contains(p.getNamaKategori(), kw)
                    || contains(p.getNamaSatuan(), kw)
                    || contains(p.getNamaPemasok(), kw)
                    || contains(p.getStatusStok(), kw)) {
                displayedProduk.add(p);
            }
        }
        panel.getProdukTableModel().setProdukList(displayedProduk);
        frame.getRecordInfoLabel().setText(displayedProduk.size() + " Produk");
    }

    private boolean contains(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword);
    }

    private void populateForm(Produk p) {
        selectedProdukForEdit = p;
        panel.getKodeProdukField().setText(p.getKodeBarang());
        panel.getNamaProdukField().setText(p.getNamaBarang());
        selectKategoriById(p.getIdKategoriProduk());
        selectSatuanById(p.getIdSatuan());
        selectPemasokById(p.getIdPemasok());
        panel.getStokSpinner().setValue(p.getStok());
        panel.getStokMinSpinner().setValue(p.getStokMinimum());
    }

    public void resetForm() {
        selectedProdukForEdit = null;
        panel.getProdukTable().clearSelection();
        panel.getKodeProdukField().setText("");
        panel.getNamaProdukField().setText("");
        if (panel.getKategoriCombo().getItemCount() > 0) {
            panel.getKategoriCombo().setSelectedIndex(0);
        }
        if (panel.getSatuanCombo().getItemCount() > 0) {
            panel.getSatuanCombo().setSelectedIndex(0);
        }
        if (panel.getPemasokCombo().getItemCount() > 0) {
            panel.getPemasokCombo().setSelectedIndex(0);
        }
        panel.getStokSpinner().setValue(0);
        panel.getStokMinSpinner().setValue(0);
        panel.getKodeProdukField().requestFocusInWindow();
    }

    private void saveOrUpdateProduk() {
        String kode = panel.getKodeProdukField().getText().trim();
        String nama = panel.getNamaProdukField().getText().trim();
        Kategori kat = (Kategori) panel.getKategoriCombo().getSelectedItem();
        Satuan sat = (Satuan) panel.getSatuanCombo().getSelectedItem();
        Pemasok pem = (Pemasok) panel.getPemasokCombo().getSelectedItem();
        int stok = (Integer) panel.getStokSpinner().getValue();
        int stokMin = (Integer) panel.getStokMinSpinner().getValue();

        if (kode.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Kode produk dan Nama produk wajib diisi!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kat == null || sat == null || pem == null) {
            JOptionPane.showMessageDialog(frame,
                    "Kategori, Satuan, dan Pemasok wajib dipilih!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Produk payload = new Produk();
        payload.setKodeBarang(kode);
        payload.setNamaBarang(nama);
        payload.setIdKategoriProduk(kat.getId());
        payload.setIdSatuan(sat.getId());
        payload.setIdPemasok(pem.getId());
        payload.setStok(stok);
        payload.setStokMinimum(stokMin);

        Runnable afterSuccess = () -> {
            resetForm();
            loadAllProduk(true);
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
        };

        if (selectedProdukForEdit == null) {
            new SaveProdukWorker(frame, produkApi, payload, afterSuccess).execute();
        } else {
            payload.setId(selectedProdukForEdit.getId());
            new UpdateProdukWorker(frame, produkApi, payload, afterSuccess).execute();
        }
    }

    private void deleteSelectedProduk() {
        if (selectedProdukForEdit == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih salah satu baris produk pada tabel terlebih dahulu untuk dihapus.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus produk " + selectedProdukForEdit.getKodeBarang() + " - " + selectedProdukForEdit.getNamaBarang() + "?",
                "Konfirmasi Hapus Produk",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new DeleteProdukWorker(frame, produkApi, selectedProdukForEdit, () -> {
                resetForm();
                loadAllProduk(true);
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
            }).execute();
        }
    }

    private void selectKategoriById(int id) {
        JComboBox<Kategori> combo = panel.getKategoriCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSatuanById(int id) {
        JComboBox<Satuan> combo = panel.getSatuanCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectPemasokById(int id) {
        JComboBox<Pemasok> combo = panel.getPemasokCombo();
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
