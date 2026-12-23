package worker.satuan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.SatuanApiClient;
import model.Satuan;
import view.MainFrame;

public class SaveSatuanWorker extends SwingWorker<Satuan, Void> {
    private final MainFrame frame;
    private final SatuanApiClient apiClient;
    private final Satuan satuan;
    private final Runnable onSuccess;

    public SaveSatuanWorker(MainFrame frame, SatuanApiClient apiClient, Satuan satuan, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.satuan = satuan;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menyimpan satuan baru...");
    }

    @Override
    protected Satuan doInBackground() throws Exception {
        return apiClient.create(satuan);
    }

    @Override
    protected void done() {
        try {
            Satuan created = get();
            frame.setIdleStatus("Satuan disimpan");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Satuan '" + created.getNamaSatuan() + "' berhasil ditambahkan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menyimpan satuan");
            JOptionPane.showMessageDialog(frame, "Gagal menyimpan satuan:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
