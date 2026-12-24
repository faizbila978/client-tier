package worker.satuan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.SatuanApiClient;
import model.Satuan;
import view.MainFrame;

public class UpdateSatuanWorker extends SwingWorker<Satuan, Void> {
    private final MainFrame frame;
    private final SatuanApiClient apiClient;
    private final Satuan satuan;
    private final Runnable onSuccess;

    public UpdateSatuanWorker(MainFrame frame, SatuanApiClient apiClient, Satuan satuan, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.satuan = satuan;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memperbarui satuan...");
    }

    @Override
    protected Satuan doInBackground() throws Exception {
        return apiClient.update(satuan);
    }

    @Override
    protected void done() {
        try {
            Satuan updated = get();
            frame.setIdleStatus("Satuan diperbarui");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Satuan '" + updated.getNamaSatuan() + "' berhasil diperbarui.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memperbarui satuan");
            JOptionPane.showMessageDialog(frame, "Gagal memperbarui satuan:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
