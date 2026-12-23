package worker.laporan;

import java.time.LocalDate;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.DellthaTaniApiClient;
import model.RekapStok;
import view.MainFrame;

public class LoadLaporanStokWorker extends SwingWorker<List<RekapStok>, Void> {
    private final MainFrame frame;
    private final DellthaTaniApiClient apiClient;
    private final LocalDate dariTanggal;
    private final LocalDate sampaiTanggal;

    public LoadLaporanStokWorker(MainFrame frame, DellthaTaniApiClient apiClient,
            LocalDate dariTanggal, LocalDate sampaiTanggal) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.dariTanggal = dariTanggal;
        this.sampaiTanggal = sampaiTanggal;
        frame.setLoadingState(true, "Memuat rekap laporan stok...");
    }

    @Override
    protected List<RekapStok> doInBackground() throws Exception {
        return apiClient.getLaporanStok(dariTanggal, sampaiTanggal);
    }

    @Override
    protected void done() {
        frame.setLoadingState(false, "");
        try {
            get();
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            JOptionPane.showMessageDialog(frame,
                    "Gagal memuat laporan stok dari server:\n" + cause.getMessage(),
                    "Error Koneksi API", JOptionPane.ERROR_MESSAGE);
        }
    }
}
