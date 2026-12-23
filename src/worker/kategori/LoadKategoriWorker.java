package worker.kategori;

import java.util.List;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriApiClient;
import model.Kategori;
import view.MainFrame;

public class LoadKategoriWorker extends SwingWorker<List<Kategori>, Void> {
    private final MainFrame frame;
    private final KategoriApiClient apiClient;
    private final boolean silentError;
    private final Consumer<List<Kategori>> onSuccess;

    public LoadKategoriWorker(
            MainFrame frame,
            KategoriApiClient apiClient,
            boolean silentError,
            Consumer<List<Kategori>> onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.silentError = silentError;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memuat daftar kategori...");
    }

    @Override
    protected List<Kategori> doInBackground() throws Exception {
        return apiClient.findAll();
    }

    @Override
    protected void done() {
        try {
            List<Kategori> list = get();
            frame.setIdleStatus("Ready");
            if (onSuccess != null) {
                onSuccess.accept(list);
            }
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memuat kategori");
            if (!silentError) {
                JOptionPane.showMessageDialog(frame, "Gagal memuat kategori:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
