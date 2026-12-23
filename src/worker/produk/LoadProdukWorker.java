package worker.produk;

import java.util.List;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.ProdukApiClient;
import model.Produk;
import view.MainFrame;

public class LoadProdukWorker extends SwingWorker<List<Produk>, Void> {
    private final MainFrame frame;
    private final ProdukApiClient apiClient;
    private final String searchKeyword;
    private final boolean silentError;
    private final Consumer<List<Produk>> onSuccess;

    public LoadProdukWorker(
            MainFrame frame,
            ProdukApiClient apiClient,
            String searchKeyword,
            boolean silentError,
            Consumer<List<Produk>> onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.searchKeyword = searchKeyword;
        this.silentError = silentError;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memuat data produk...");
    }

    @Override
    protected List<Produk> doInBackground() throws Exception {
        return apiClient.findAll(searchKeyword, null);
    }

    @Override
    protected void done() {
        try {
            List<Produk> list = get();
            frame.setIdleStatus("Ready (" + list.size() + " produk dimuat)");
            if (onSuccess != null) {
                onSuccess.accept(list);
            }
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memuat data produk");
            if (!silentError) {
                JOptionPane.showMessageDialog(frame,
                        "Gagal memuat data produk:\n" + msg,
                        "Error Koneksi API",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
