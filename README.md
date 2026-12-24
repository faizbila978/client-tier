# Client-Tier (Java Swing) - MyGudang (Toko Delltha Tani)

Aplikasi desktop **Client-Tier (Java Swing + FlatLaf + MigLayout + SwingWorker + Java-WebSocket)** untuk sistem **MyGudang - Toko Delltha Tani**.

## Struktur Paket (MVC + Worker + API)
- `src/MyGudangApp.java` — Main entry point aplikasi.
- `src/model/` — Representasi entitas (`Produk`, `Kategori`, `Satuan`, `Pemasok`, `JenisBarangKeluar`, `BarangKeluar`, `BarangKeluarDetail`, `DashboardSummary`).
- `src/view/` — Tampilan UI responsif berbasis `MigLayout` & `ComponentAdapter`:
  - `MainFrame.java` (Frame utama bersama + sidebar responsif + indikator status WebSocket & `JProgressBar`)
  - `DashboardPanel.java` (Kartu ringkasan stok responsif 4/2/1 kolom + Transaksi Terbaru)
  - `DataProdukPanel.java` (Modul 1 Da'i Tri Wibowo: Sub-modul **Produk**, **Kategori**, **Satuan**)
  - `BarangKeluarPanel.java` (Modul 2 Da'i Tri Wibowo: Pencatatan & CRUD **Barang Keluar** single/multi-item)
- `src/view/tablemodel/` — Implementasi `AbstractTableModel` untuk setiap `JTable`.
- `src/controller/` — Pengendali interaksi MVC & pendengar event Realtime WebSocket (`produk_updated`, `kategori_updated`, `satuan_updated`, `barang_keluar_updated`).
- `src/worker/` — Asynchronous background thread (`SwingWorker`) agar UI tidak pernah mengalami *freezing*.
- `src/api/` — HTTP REST Client (`java.net.http.HttpClient` + `Gson`) dan `WebSocketClientHandler`.

## Cara Menjalankan
1. Pastikan MySQL & Apache (Laragon) aktif dan database `db_delltha_tani` sudah diimpor.
2. Pastikan server `web-socket-kelompok1` berjalan (`node server.js` pada `ws://localhost:3000`).
3. Buka folder `client-tier` di VS Code (dengan Extension Pack for Java), lalu jalankan `MyGudangApp.java` (bisa dijalankan 2 instance sekaligus untuk menguji sinkronisasi realtime antar client).
