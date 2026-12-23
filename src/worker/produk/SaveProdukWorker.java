package worker.produk;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.ProdukApiClient;
import model.Produk;
import view.MainFrame;

public class SaveProdukWorker extends SwingWorker<Produk, Void> {
    private final MainFrame frame;
    private final ProdukApiClient apiClient;
    private final Produk produk;
    private final Runnable onSuccess;

    public SaveProdukWorker(MainFrame frame, ProdukApiClient apiClient, Produk produk, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.produk = produk;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menyimpan produk baru...");
    }

    @Override
    protected Produk doInBackground() throws Exception {
        return apiClient.create(produk);
    }

    @Override
    protected void done() {
        try {
            Produk created = get();
            frame.setIdleStatus("Produk " + created.getKodeBarang() + " berhasil disimpan");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Data produk '" + created.getNamaBarang() + "' berhasil ditambahkan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menyimpan produk");
            JOptionPane.showMessageDialog(frame,
                    "Gagal menyimpan data produk:\n" + msg,
                    "Validasi / Server Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
