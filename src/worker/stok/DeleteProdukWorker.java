package worker.stok;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.DellthaTaniApiClient;
import model.ProdukTani;
import view.MainFrame;

public class DeleteProdukWorker extends SwingWorker<Void, Void> {
    private final MainFrame frame;
    private final DellthaTaniApiClient apiClient;
    private final ProdukTani produk;

    public DeleteProdukWorker(MainFrame frame, DellthaTaniApiClient apiClient, ProdukTani produk) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.produk = produk;
        frame.setLoadingState(true, "Menghapus produk...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.deleteProduk(produk.getId());
        return null;
    }

    @Override
    protected void done() {
        frame.setLoadingState(false, "");
        try {
            get();
            JOptionPane.showMessageDialog(frame,
                    "Produk berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            JOptionPane.showMessageDialog(frame,
                    "Gagal menghapus produk:\n" + cause.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
