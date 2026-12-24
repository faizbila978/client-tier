package controller;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.URI;

import javax.swing.SwingUtilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import api.ApiConfig;
import api.WebSocketClientHandler;
import view.MainFrame;

public class MainController {
    private final MainFrame frame;
    private final DashboardController dashboardController;
    private final ProdukController produkController;
    private final KategoriController kategoriController;
    private final SatuanController satuanController;
    private final BarangKeluarController barangKeluarController;

    private WebSocketClientHandler wsClient;

    public MainController(MainFrame frame) {
        this.frame = frame;

        this.dashboardController = new DashboardController(frame);
        this.produkController = new ProdukController(frame, () -> {
            dashboardController.loadDashboard();
        });
        this.kategoriController = new KategoriController(frame, () -> {
            produkController.reloadReferences();
        });
        this.satuanController = new SatuanController(frame, () -> {
            produkController.reloadReferences();
        });
        this.barangKeluarController = new BarangKeluarController(frame, () -> {
            produkController.loadAllProduk(true);
            dashboardController.loadDashboard();
        });

        setupWindowCleanup();
        setupWebSocket();
        loadInitialData();
    }

    private void loadInitialData() {
        dashboardController.loadDashboard();
        produkController.reloadReferences();
        produkController.loadAllProduk(true);
        kategoriController.loadAllKategori(true);
        satuanController.loadAllSatuan(true);
        barangKeluarController.loadData(true);
    }

    private void setupWebSocket() {
        try {
            URI uri = new URI(ApiConfig.getWebSocketUrl());
            wsClient = new WebSocketClientHandler(
                    uri,
                    this::handleRealtimeMessage,
                    connected -> SwingUtilities.invokeLater(() -> frame.setWebSocketConnected(connected)));
            wsClient.connect();
        } catch (Exception e) {
            System.err.println("WebSocket init error: " + e.getMessage());
            frame.setWebSocketConnected(false);
        }
    }

    private void handleRealtimeMessage(String rawMessage) {
        System.out.println("Realtime WebSocket message: " + rawMessage);
        String event = "";
        try {
            JsonObject obj = JsonParser.parseString(rawMessage).getAsJsonObject();
            if (obj.has("event") && !obj.get("event").isJsonNull()) {
                event = obj.get("event").getAsString();
            }
        } catch (Exception ignored) {
        }

        final String evt = event;
        SwingUtilities.invokeLater(() -> {
            switch (evt) {
                case "connected" -> frame.setWebSocketConnected(true);
                case "produk_updated" -> {
                    produkController.loadAllProduk(true);
                    barangKeluarController.loadData(true);
                    dashboardController.loadDashboard();
                }
                case "kategori_updated" -> {
                    kategoriController.loadAllKategori(true);
                    produkController.reloadReferences();
                }
                case "satuan_updated" -> {
                    satuanController.loadAllSatuan(true);
                    produkController.reloadReferences();
                }
                case "barang_keluar_updated" -> {
                    barangKeluarController.loadData(true);
                    produkController.loadAllProduk(true);
                    dashboardController.loadDashboard();
                }
                case "pemasok_updated", "barang_masuk_updated" -> {
                    produkController.reloadReferences();
                    produkController.loadAllProduk(true);
                    dashboardController.loadDashboard();
                }
                default -> {
                    // Fallback sinkronisasi penuh
                    produkController.loadAllProduk(true);
                    barangKeluarController.loadData(true);
                    dashboardController.loadDashboard();
                }
            }
        });
    }

    private void setupWindowCleanup() {
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (wsClient != null) {
                    wsClient.shutdown();
                }
            }
        });
    }
<<<<<<< HEAD

    private void handleWebSocketMessage(String message) {
        SwingUtilities.invokeLater(this::refreshActiveView);
    }

    private void refreshActiveView() {
        switch (frame.getActiveMenu()) {
            case MainFrame.MENU_DATA_PEMASOK -> frame.getPemasokPanel().muat();
            case MainFrame.MENU_DASHBOARD -> loadDashboardData();
            case MainFrame.MENU_STOK_SAAT_INI -> loadStokSaatIniData();
            case MainFrame.MENU_LAPORAN_STOK -> loadLaporanStokData();
            default -> {
            }
        }
    }

    private void setupNavigationListeners() {
        for (Map.Entry<String, JButton> entry : frame.getNavButtons().entrySet()) {
            String menuKey = entry.getKey();
            entry.getValue().addActionListener(e -> {
                frame.setActiveMenu(menuKey);
                switch (menuKey) {
                    case MainFrame.MENU_DASHBOARD -> loadDashboardData();
                    case MainFrame.MENU_STOK_SAAT_INI -> loadStokSaatIniData();
                    case MainFrame.MENU_LAPORAN_STOK -> loadLaporanStokData();
                    case MainFrame.MENU_DATA_PEMASOK -> frame.getPemasokPanel().muat();
                    case MainFrame.MENU_BARANG_MASUK -> frame.getBarangMasukPanel().muat();
                    default -> {
                    }
                }
            });
        }
    }

    private void setupStokSaatIniListeners() {
        StokSaatIniPanel panel = frame.getStokSaatIniPanel();
        panel.getKategoriComboBox().addActionListener(e -> {
            if (!updatingKategoriCombo) {
                applyStokSaatIniFilter();
            }
        });
        panel.getStatusComboBox().addActionListener(e -> applyStokSaatIniFilter());

        panel.getTambahButton().addActionListener(e -> openStokProdukDialog(null));
        panel.getUbahButton().addActionListener(e -> editSelectedStokProduk());
        panel.getHapusButton().addActionListener(e -> deleteSelectedStokProduk());

        panel.getStokTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedStokProduk();
                }
            }
        });
    }

    private void setupLaporanStokListeners() {
        LaporanStokPanel panel = frame.getLaporanStokPanel();
        panel.getTampilkanButton().addActionListener(e -> loadLaporanStokData());
        panel.getCetakPdfButton().addActionListener(e -> printLaporanPdf());
    }

    private void loadDashboardData() {
        LoadDashboardWorker worker = new LoadDashboardWorker(frame, apiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    DashboardSummary summary = worker.get();
                    frame.getDashboardPanel().setSummaryValues(
                            summary.getTotalProduk(),
                            summary.getTotalPemasok(),
                            summary.getStokMenipis(),
                            summary.getStokHabis());
                    frame.getDashboardPanel().getTableModel().setData(summary.getTransaksiTerbaru());
                } catch (Exception ignored) {
                }
            }
        });
        worker.execute();
    }

    private void loadStokSaatIniData() {
        LoadStokSaatIniWorker worker = new LoadStokSaatIniWorker(frame, apiClient);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    LoadStokSaatIniWorker.Result result = worker.get();
                    allKategori = result.kategoriList;
                    allSatuan = result.satuanList;
                    allPemasok = result.pemasokList;
                    allStokSaatIni = result.stokSaatIniList;
                    populateKategoriCombo(allKategori);
                    applyStokSaatIniFilter();
                } catch (Exception ignored) {
                }
            }
        });
        worker.execute();
    }

    private void openStokProdukDialog(ProdukTani produkToEdit) {
        if (allKategori.isEmpty() || allSatuan.isEmpty() || allPemasok.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Data master (kategori, satuan, pemasok) belum termuat dari server.",
                    "Informasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StokProdukDialog dialog = new StokProdukDialog(frame, produkToEdit, allKategori, allSatuan, allPemasok);
        dialog.getSaveButton().addActionListener(e -> {
            if (!dialog.validateInput()) {
                return;
            }
            ProdukTani produk = dialog.getProduk();
            SwingWorker<Void, Void> worker = (produkToEdit == null)
                    ? new SaveProdukWorker(frame, apiClient, produk)
                    : new UpdateProdukWorker(frame, apiClient, produk);

            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    dialog.dispose();
                    loadStokSaatIniData();
                }
            });
            worker.execute();
        });
        dialog.setVisible(true);
    }

    private void editSelectedStokProduk() {
        int selectedRow = frame.getStokSaatIniPanel().getStokTable().getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedStokSaatIni.size()) {
            JOptionPane.showMessageDialog(frame,
                    "Silakan pilih produk pada tabel yang ingin diubah stoknya.",
                    "Pilih Produk", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        openStokProdukDialog(displayedStokSaatIni.get(selectedRow));
    }

    private void deleteSelectedStokProduk() {
        int selectedRow = frame.getStokSaatIniPanel().getStokTable().getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedStokSaatIni.size()) {
            JOptionPane.showMessageDialog(frame,
                    "Silakan pilih produk pada tabel yang ingin dihapus.",
                    "Pilih Produk", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ProdukTani produk = displayedStokSaatIni.get(selectedRow);
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Hapus produk: " + produk.getKodeBarang() + " - " + produk.getNamaBarang() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            DeleteProdukWorker worker = new DeleteProdukWorker(frame, apiClient, produk);
            worker.addPropertyChangeListener(evt -> {
                if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                    loadStokSaatIniData();
                }
            });
            worker.execute();
        }
    }

    private void populateKategoriCombo(List<KategoriProduk> kategoriList) {
        JComboBox<String> combo = frame.getStokSaatIniPanel().getKategoriComboBox();
        Object previousSelection = combo.getSelectedItem();

        updatingKategoriCombo = true;
        try {
            combo.removeAllItems();
            combo.addItem("Semua kategori");
            for (KategoriProduk kategori : kategoriList) {
                combo.addItem(kategori.getNamaKategori());
            }
            if (previousSelection != null) {
                combo.setSelectedItem(previousSelection);
            }
            if (combo.getSelectedIndex() < 0) {
                combo.setSelectedIndex(0);
            }
        } finally {
            updatingKategoriCombo = false;
        }
    }

    private void applyStokSaatIniFilter() {
        StokSaatIniPanel panel = frame.getStokSaatIniPanel();
        String selectedKategori = (String) panel.getKategoriComboBox().getSelectedItem();
        String selectedStatus = (String) panel.getStatusComboBox().getSelectedItem();

        displayedStokSaatIni = new ArrayList<>();
        for (ProdukTani produk : allStokSaatIni) {
            boolean matchKategori = selectedKategori == null
                    || "Semua kategori".equalsIgnoreCase(selectedKategori)
                    || (produk.getNamaKategori() != null && produk.getNamaKategori().equalsIgnoreCase(selectedKategori));

            boolean matchStatus = selectedStatus == null
                    || "Semua status".equalsIgnoreCase(selectedStatus)
                    || produk.getDisplayStatus().equalsIgnoreCase(selectedStatus);

            if (matchKategori && matchStatus) {
                displayedStokSaatIni.add(produk);
            }
        }
        panel.getTableModel().setData(displayedStokSaatIni);
    }

    private void loadLaporanStokData() {
        LaporanStokPanel panel = frame.getLaporanStokPanel();
        String dariText = panel.getDariTanggalField().getText().trim();
        String sampaiText = panel.getSampaiTanggalField().getText().trim();

        LocalDate dariTanggal;
        LocalDate sampaiTanggal;
        try {
            dariTanggal = LocalDate.parse(dariText, DATE_FORMATTER);
            sampaiTanggal = LocalDate.parse(sampaiText, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Format tanggal tidak valid. Gunakan format dd/MM/yyyy (contoh: 01/12/2026).",
                    "Format Tanggal Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dariTanggal.isAfter(sampaiTanggal)) {
            JOptionPane.showMessageDialog(frame,
                    "Dari Tanggal tidak boleh lebih besar dari Sampai Tanggal.",
                    "Periode Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LoadLaporanStokWorker worker = new LoadLaporanStokWorker(frame, apiClient, dariTanggal, sampaiTanggal);
        worker.addPropertyChangeListener(evt -> {
            if (SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    List<RekapStok> rekapList = worker.get();
                    panel.getTableModel().setData(rekapList);
                } catch (Exception ignored) {
                }
            }
        });
        worker.execute();
    }

    private void printLaporanPdf() {
        LaporanStokPanel panel = frame.getLaporanStokPanel();
        List<RekapStok> data = panel.getTableModel().getData();
        if (data == null || data.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                    "Tidak ada data rekap stok untuk diekspor ke PDF.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String dari = panel.getDariTanggalField().getText().trim();
        String sampai = panel.getSampaiTanggalField().getText().trim();
        String safeDari = dari.replace("/", "-");
        String safeSampai = sampai.replace("/", "-");
        String defaultFileName = "Laporan_Rekap_Stok_Delltha_Tani_" + safeDari + "_sd_" + safeSampai + ".pdf";

        File downloadsDir = new File(System.getProperty("user.home"), "Downloads");
        File initialDir = downloadsDir.exists() ? downloadsDir : new File(System.getProperty("user.home"));

        JFileChooser chooser = new JFileChooser(initialDir);
        chooser.setDialogTitle("Simpan Laporan Rekap Stok (PDF)");
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File(initialDir, defaultFileName));

        int choice = chooser.showSaveDialog(frame);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File targetFile = chooser.getSelectedFile();
        if (!targetFile.getName().toLowerCase().endsWith(".pdf")) {
            targetFile = new File(targetFile.getAbsolutePath() + ".pdf");
        }

        try {
            LaporanPdfExporter.exportRekapStok(targetFile, data, dari, sampai);

            int openNow = JOptionPane.showConfirmDialog(frame,
                    "Laporan PDF berhasil disimpan ke:\n" + targetFile.getAbsolutePath() + "\n\nBuka file PDF sekarang?",
                    "Download PDF Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(targetFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                    "Gagal membuat file PDF:\n" + ex.getMessage(),
                    "Error Ekspor PDF", JOptionPane.ERROR_MESSAGE);
        }
    }
=======
>>>>>>> 965cb428fd6d7457c5dc5769abdc5fa2645e6626
}
