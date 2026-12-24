package worker.dashboard;

import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.DashboardApiClient;
import model.DashboardSummary;
import view.MainFrame;

public class LoadDashboardWorker extends SwingWorker<DashboardSummary, Void> {
    private final MainFrame frame;
    private final DashboardApiClient apiClient;
    private final Consumer<DashboardSummary> onSuccess;

    public LoadDashboardWorker(
            MainFrame frame,
            DashboardApiClient apiClient,
            Consumer<DashboardSummary> onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memuat ringkasan dashboard...");
    }

    @Override
    protected DashboardSummary doInBackground() throws Exception {
        return apiClient.getSummary();
    }

    @Override
    protected void done() {
        try {
            DashboardSummary summary = get();
            frame.setIdleStatus("Ready");
            if (onSuccess != null) {
                onSuccess.accept(summary);
            }
        } catch (Exception e) {
<<<<<<< HEAD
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
=======
            frame.setIdleStatus("Gagal memuat dashboard");
            System.err.println("Dashboard load error: " + unwrapMessage(e));
        }
    }

    private String unwrapMessage(Throwable e) {
        return e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
    }
}
>>>>>>> 965cb428fd6d7457c5dc5769abdc5fa2645e6626
