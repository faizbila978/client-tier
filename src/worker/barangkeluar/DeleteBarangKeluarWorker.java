package worker.barangkeluar;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.BarangKeluarApiClient;
import model.BarangKeluar;
import view.MainFrame;

public class DeleteBarangKeluarWorker extends SwingWorker<Void, Void> {
    private final MainFrame frame;
    private final BarangKeluarApiClient apiClient;
    private final BarangKeluar barangKeluar;
    private final Runnable onSuccess;

    public DeleteBarangKeluarWorker(
            MainFrame frame,
            BarangKeluarApiClient apiClient,
            BarangKeluar barangKeluar,
            Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.barangKeluar = barangKeluar;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menghapus transaksi & mengembalikan stok...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.delete(barangKeluar.getId());
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            frame.setIdleStatus("Transaksi " + barangKeluar.getNoTransaksi() + " dihapus");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Transaksi " + barangKeluar.getNoTransaksi() + " berhasil dihapus dan stok telah dikembalikan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menghapus transaksi");
            JOptionPane.showMessageDialog(frame,
                    "Gagal menghapus transaksi:\n" + msg,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
