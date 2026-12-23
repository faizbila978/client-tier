package worker.produk;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.ProdukApiClient;
import model.Produk;
import view.MainFrame;

public class DeleteProdukWorker extends SwingWorker<Void, Void> {
    private final MainFrame frame;
    private final ProdukApiClient apiClient;
    private final Produk produk;
    private final Runnable onSuccess;

    public DeleteProdukWorker(MainFrame frame, ProdukApiClient apiClient, Produk produk, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.produk = produk;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menghapus produk...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.delete(produk.getId());
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            frame.setIdleStatus("Produk berhasil dihapus");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Produk '" + produk.getNamaBarang() + "' berhasil dihapus.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menghapus produk");
            JOptionPane.showMessageDialog(frame,
                    "Gagal menghapus produk:\n" + msg,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
