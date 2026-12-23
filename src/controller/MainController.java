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
}
