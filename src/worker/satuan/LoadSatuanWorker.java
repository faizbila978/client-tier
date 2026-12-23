package worker.satuan;

import java.util.List;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.SatuanApiClient;
import model.Satuan;
import view.MainFrame;

public class LoadSatuanWorker extends SwingWorker<List<Satuan>, Void> {
    private final MainFrame frame;
    private final SatuanApiClient apiClient;
    private final boolean silentError;
    private final Consumer<List<Satuan>> onSuccess;

    public LoadSatuanWorker(
            MainFrame frame,
            SatuanApiClient apiClient,
            boolean silentError,
            Consumer<List<Satuan>> onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.silentError = silentError;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memuat daftar satuan...");
    }

    @Override
    protected List<Satuan> doInBackground() throws Exception {
        return apiClient.findAll();
    }

    @Override
    protected void done() {
        try {
            List<Satuan> list = get();
            frame.setIdleStatus("Ready");
            if (onSuccess != null) {
                onSuccess.accept(list);
            }
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memuat satuan");
            if (!silentError) {
                JOptionPane.showMessageDialog(frame, "Gagal memuat satuan:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
