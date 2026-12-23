package worker.produk;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.ProdukApiClient;
import model.Produk;
import view.MainFrame;

public class UpdateProdukWorker extends SwingWorker<Produk, Void> {
    private final MainFrame frame;
    private final ProdukApiClient apiClient;
    private final Produk produk;
    private final Runnable onSuccess;

    public UpdateProdukWorker(MainFrame frame, ProdukApiClient apiClient, Produk produk, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.produk = produk;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memperbarui data produk...");
    }

    @Override
    protected Produk doInBackground() throws Exception {
        return apiClient.update(produk);
    }

    @Override
    protected void done() {
        try {
            Produk updated = get();
            frame.setIdleStatus("Produk " + updated.getKodeBarang() + " berhasil diperbarui");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Data produk '" + updated.getNamaBarang() + "' berhasil diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memperbarui produk");
            JOptionPane.showMessageDialog(frame,
                    "Gagal memperbarui data produk:\n" + msg,
                    "Validasi / Server Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
