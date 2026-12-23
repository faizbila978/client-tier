package worker.satuan;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.SatuanApiClient;
import model.Satuan;
import view.MainFrame;

public class DeleteSatuanWorker extends SwingWorker<Void, Void> {
    private final MainFrame frame;
    private final SatuanApiClient apiClient;
    private final Satuan satuan;
    private final Runnable onSuccess;

    public DeleteSatuanWorker(MainFrame frame, SatuanApiClient apiClient, Satuan satuan, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.satuan = satuan;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menghapus satuan...");
    }

    @Override
    protected Void doInBackground() throws Exception {
        apiClient.delete(satuan.getId());
        return null;
    }

    @Override
    protected void done() {
        try {
            get();
            frame.setIdleStatus("Satuan dihapus");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Satuan '" + satuan.getNamaSatuan() + "' berhasil dihapus.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menghapus satuan");
            JOptionPane.showMessageDialog(frame, "Gagal menghapus satuan:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
