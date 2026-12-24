package worker.kategori;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriApiClient;
import model.Kategori;
import view.MainFrame;

public class DeleteKategoriWorker extends SwingWorker<Void, Void> {
    private final MainFrame frame;
    private final KategoriApiClient apiClient;
    private final Kategori kategori;
    private final Runnable onSuccess;

    public DeleteKategoriWorker(MainFrame frame, KategoriApiClient apiClient, Kategori kategori, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.kategori = kategori;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menghapus kategori...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.delete(kategori.getId());
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            frame.setIdleStatus("Kategori dihapus");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Kategori '" + kategori.getNamaKategori() + "' berhasil dihapus.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menghapus kategori");
            JOptionPane.showMessageDialog(frame, "Gagal menghapus kategori:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
