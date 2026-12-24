package worker.kategori;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriApiClient;
import model.Kategori;
import view.MainFrame;

public class UpdateKategoriWorker extends SwingWorker<Kategori, Void> {
    private final MainFrame frame;
    private final KategoriApiClient apiClient;
    private final Kategori kategori;
    private final Runnable onSuccess;

    public UpdateKategoriWorker(MainFrame frame, KategoriApiClient apiClient, Kategori kategori, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.kategori = kategori;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memperbarui kategori...");
    }

    @Override
    protected Kategori doInBackground() throws Exception {
        return apiClient.update(kategori);
    }

    @Override
    protected void done() {
        try {
            Kategori updated = get();
            frame.setIdleStatus("Kategori diperbarui");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Kategori '" + updated.getNamaKategori() + "' berhasil diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memperbarui kategori");
            JOptionPane.showMessageDialog(frame, "Gagal memperbarui kategori:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
