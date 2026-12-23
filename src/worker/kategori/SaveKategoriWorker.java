package worker.kategori;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.KategoriApiClient;
import model.Kategori;
import view.MainFrame;

public class SaveKategoriWorker extends SwingWorker<Kategori, Void> {
    private final MainFrame frame;
    private final KategoriApiClient apiClient;
    private final Kategori kategori;
    private final Runnable onSuccess;

    public SaveKategoriWorker(MainFrame frame, KategoriApiClient apiClient, Kategori kategori, Runnable onSuccess) {
        this.frame = frame;
        this.apiClient = apiClient;
        this.kategori = kategori;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Menyimpan kategori baru...");
    }

    @Override
    protected Kategori doInBackground() throws Exception {
        return apiClient.create(kategori);
    }

    @Override
    protected void done() {
        try {
            Kategori created = get();
            frame.setIdleStatus("Kategori disimpan");
            if (onSuccess != null) {
                onSuccess.run();
            }
            JOptionPane.showMessageDialog(frame,
                    "Kategori '" + created.getNamaKategori() + "' berhasil ditambahkan.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal menyimpan kategori");
            JOptionPane.showMessageDialog(frame, "Gagal menyimpan kategori:\n" + msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
