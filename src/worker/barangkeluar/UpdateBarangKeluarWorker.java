package worker.barangkeluar;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.BarangKeluarApiClient;
import model.BarangKeluar;
import view.MainFrame;

public class UpdateBarangKeluarWorker extends SwingWorker<BarangKeluar, Void> {
    private final MainFrame frame;
    private final BarangKeluarApiClient apiClient;
    private final BarangKeluar barangKeluar;
    private final Runnable onSuccess;

    public UpdateBarangKeluarWorker(
            MainFrame frame,
            BarangKeluarApiClient apiClient,
            BarangKeluar barangKeluar,
            Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.barangKeluar = barangKeluar;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memperbarui transaksi barang keluar...");
    }

    @Override
    protected BarangKeluar doInBackground() throws Exception {
        return apiClient.update(barangKeluar);
    }

    @Override
    protected void done() {
        try {
            BarangKeluar updated = get();
            frame.setIdleStatus("Transaksi " + updated.getNoTransaksi() + " berhasil diperbarui");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Transaksi " + updated.getNoTransaksi() + " berhasil diperbarui dan stok telah disesuaikan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memperbarui transaksi");
            JOptionPane.showMessageDialog(frame,
                    "Gagal memperbarui transaksi:\n" + msg,
                    "Validasi Stok / Server Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
