package controller;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.KategoriApiClient;
import model.Kategori;
import view.DataProdukPanel;
import view.MainFrame;
import worker.kategori.DeleteKategoriWorker;
import worker.kategori.LoadKategoriWorker;
import worker.kategori.SaveKategoriWorker;
import worker.kategori.UpdateKategoriWorker;

public class KategoriController {
    private final MainFrame frame;
    private final DataProdukPanel panel;
    private final KategoriApiClient apiClient = new KategoriApiClient();
    private final Runnable onKategoriChanged;

    private List<Kategori> allKategori = new ArrayList<>();
    private List<Kategori> displayedKategori = new ArrayList<>();
    private Kategori selectedKategori = null;

    public KategoriController(MainFrame frame, Runnable onKategoriChanged) {
        this.frame = frame;
        this.panel = frame.getDataProdukPanel();
        this.onKategoriChanged = onKategoriChanged;
        setupListeners();
    }

    private void setupListeners() {
        panel.getBaruKategoriBtn().addActionListener(e -> resetForm());
        panel.getSimpanKategoriBtn().addActionListener(e -> saveOrUpdate());
        panel.getHapusKategoriBtn().addActionListener(e -> deleteSelected());
        panel.getRefreshKategoriBtn().addActionListener(e -> loadAllKategori(false));

        panel.getKategoriTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getKategoriTable().getSelectedRow();
                if (row >= 0 && row < displayedKategori.size()) {
                    selectedKategori = displayedKategori.get(row);
                    panel.getNamaKategoriField().setText(selectedKategori.getNamaKategori());
                    panel.getProdukTaniCheck().setSelected(selectedKategori.isProdukTani());
                }
            }
        });

        panel.getSearchKategoriField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    public void loadAllKategori(boolean silentError) {
        new LoadKategoriWorker(frame, apiClient, silentError, list -> {
            allKategori = list != null ? list : new ArrayList<>();
            applyFilter();
        }).execute();
    }

    private void applyFilter() {
        String kw = panel.getSearchKategoriField().getText().trim().toLowerCase();
        displayedKategori = new ArrayList<>();
        for (Kategori k : allKategori) {
            if (kw.isEmpty() || (k.getNamaKategori() != null && k.getNamaKategori().toLowerCase().contains(kw))) {
                displayedKategori.add(k);
            }
        }
        panel.getKategoriTableModel().setKategoriList(displayedKategori);
    }

    public void resetForm() {
        selectedKategori = null;
        panel.getKategoriTable().clearSelection();
        panel.getNamaKategoriField().setText("");
        panel.getProdukTaniCheck().setSelected(true);
        panel.getNamaKategoriField().requestFocusInWindow();
    }

    private void saveOrUpdate() {
        String nama = panel.getNamaKategoriField().getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Nama kategori wajib diisi!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori payload = new Kategori();
        payload.setNamaKategori(nama);
        payload.setProdukTani(panel.getProdukTaniCheck().isSelected());

        Runnable afterSuccess = () -> {
            resetForm();
            loadAllKategori(true);
            if (onKategoriChanged != null) {
                onKategoriChanged.run();
            }
        };

        if (selectedKategori == null) {
            new SaveKategoriWorker(frame, apiClient, payload, afterSuccess).execute();
        } else {
            payload.setId(selectedKategori.getId());
            new UpdateKategoriWorker(frame, apiClient, payload, afterSuccess).execute();
        }
    }

    private void deleteSelected() {
        if (selectedKategori == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih salah satu kategori pada tabel terlebih dahulu untuk dihapus.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus kategori '" + selectedKategori.getNamaKategori() + "'?",
                "Konfirmasi Hapus Kategori",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new DeleteKategoriWorker(frame, apiClient, selectedKategori, () -> {
                resetForm();
                loadAllKategori(true);
                if (onKategoriChanged != null) {
                    onKategoriChanged.run();
                }
            }).execute();
        }
    }
}
