package worker.dashboard;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.DellthaTaniApiClient;
import model.DashboardSummary;
import view.MainFrame;

public class LoadDashboardWorker extends SwingWorker<DashboardSummary, Void> {
    private final MainFrame frame;
    private final DellthaTaniApiClient apiClient;

    public LoadDashboardWorker(MainFrame frame, DellthaTaniApiClient apiClient) {
        this.frame = frame;
        this.apiClient = apiClient;
        frame.setLoadingState(true, "Memuat data dashboard...");
    }

    @Override
    protected DashboardSummary doInBackground() throws Exception {
        return apiClient.getDashboardSummary();
    }

    @Override
    protected void done() {
        frame.setLoadingState(false, "");
        try {
            get();
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            cause.printStackTrace();
            String detail = cause.getMessage() != null && !cause.getMessage().isBlank()
                    ? cause.getMessage()
                    : cause.toString();
            JOptionPane.showMessageDialog(frame,
                    "Gagal memuat data dashboard dari server:\n" + detail,
                    "Error Koneksi API", JOptionPane.ERROR_MESSAGE);
        }
    }
}