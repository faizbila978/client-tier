package controller;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import api.SatuanApiClient;
import model.Satuan;
import view.DataProdukPanel;
import view.MainFrame;
import worker.satuan.DeleteSatuanWorker;
import worker.satuan.LoadSatuanWorker;
import worker.satuan.SaveSatuanWorker;
import worker.satuan.UpdateSatuanWorker;

public class SatuanController {
    private final MainFrame frame;
    private final DataProdukPanel panel;
    private final SatuanApiClient apiClient = new SatuanApiClient();
    private final Runnable onSatuanChanged;

    private List<Satuan> allSatuan = new ArrayList<>();
    private List<Satuan> displayedSatuan = new ArrayList<>();
    private Satuan selectedSatuan = null;

    public SatuanController(MainFrame frame, Runnable onSatuanChanged) {
        this.frame = frame;
        this.panel = frame.getDataProdukPanel();
        this.onSatuanChanged = onSatuanChanged;
        setupListeners();
    }

    private void setupListeners() {
        panel.getBaruSatuanBtn().addActionListener(e -> resetForm());
        panel.getSimpanSatuanBtn().addActionListener(e -> saveOrUpdate());
        panel.getHapusSatuanBtn().addActionListener(e -> deleteSelected());
        panel.getRefreshSatuanBtn().addActionListener(e -> loadAllSatuan(false));

        panel.getSatuanTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = panel.getSatuanTable().getSelectedRow();
                if (row >= 0 && row < displayedSatuan.size()) {
                    selectedSatuan = displayedSatuan.get(row);
                    panel.getNamaSatuanField().setText(selectedSatuan.getNamaSatuan());
                }
            }
        });

        panel.getSearchSatuanField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
    }

    public void loadAllSatuan(boolean silentError) {
        new LoadSatuanWorker(frame, apiClient, silentError, list -> {
            allSatuan = list != null ? list : new ArrayList<>();
            applyFilter();
        }).execute();
    }

    private void applyFilter() {
        String kw = panel.getSearchSatuanField().getText().trim().toLowerCase();
        displayedSatuan = new ArrayList<>();
        for (Satuan s : allSatuan) {
            if (kw.isEmpty() || (s.getNamaSatuan() != null && s.getNamaSatuan().toLowerCase().contains(kw))) {
                displayedSatuan.add(s);
            }
        }
        panel.getSatuanTableModel().setSatuanList(displayedSatuan);
    }

    public void resetForm() {
        selectedSatuan = null;
        panel.getSatuanTable().clearSelection();
        panel.getNamaSatuanField().setText("");
        panel.getNamaSatuanField().requestFocusInWindow();
    }

    private void saveOrUpdate() {
        String nama = panel.getNamaSatuanField().getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Nama satuan wajib diisi!",
                    "Validasi Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Satuan payload = new Satuan();
        payload.setNamaSatuan(nama);

        Runnable afterSuccess = () -> {
            resetForm();
            loadAllSatuan(true);
            if (onSatuanChanged != null) {
                onSatuanChanged.run();
            }
        };

        if (selectedSatuan == null) {
            new SaveSatuanWorker(frame, apiClient, payload, afterSuccess).execute();
        } else {
            payload.setId(selectedSatuan.getId());
            new UpdateSatuanWorker(frame, apiClient, payload, afterSuccess).execute();
        }
    }

    private void deleteSelected() {
        if (selectedSatuan == null) {
            JOptionPane.showMessageDialog(frame,
                    "Pilih salah satu satuan pada tabel terlebih dahulu untuk dihapus.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus satuan '" + selectedSatuan.getNamaSatuan() + "'?",
                "Konfirmasi Hapus Satuan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            new DeleteSatuanWorker(frame, apiClient, selectedSatuan, () -> {
                resetForm();
                loadAllSatuan(true);
                if (onSatuanChanged != null) {
                    onSatuanChanged.run();
                }
            }).execute();
        }
    }
}
