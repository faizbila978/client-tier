package worker.barangkeluar;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.BarangKeluarApiClient;
import model.BarangKeluar;
import view.MainFrame;

public class SaveBarangKeluarWorker extends SwingWorker<BarangKeluar, Void> {
    private final MainFrame frame;
    private final BarangKeluarApiClient apiClient;
    private final BarangKeluar barangKeluar;
    private final Runnable onSuccess;

    public SaveBarangKeluarWorker(
            MainFrame frame,
            BarangKeluarApiClient apiClient,
            BarangKeluar barangKeluar,
            Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.barangKeluar = barangKeluar;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menyimpan transaksi barang keluar...");
    }

    @Override
    protected BarangKeluar doInBackground() throws Exception {
        return apiClient.create(barangKeluar);
    }

    @Override
    protected void done() {
        try {
            BarangKeluar created = get();
            frame.setIdleStatus("Transaksi " + created.getNoTransaksi() + " berhasil disimpan");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Transaksi " + created.getNoTransaksi() + " berhasil disimpan dan stok produk telah diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menyimpan barang keluar");
            JOptionPane.showMessageDialog(frame,
                    "Gagal menyimpan transaksi barang keluar:\n" + msg,
                    "Validasi Stok / Server Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
