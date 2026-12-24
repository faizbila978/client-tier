package worker.barangkeluar;

import java.util.List;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.BarangKeluarApiClient;
import api.ProdukApiClient;
import model.BarangKeluar;
import model.JenisBarangKeluar;
import model.Produk;
import view.MainFrame;

public class LoadBarangKeluarWorker extends SwingWorker<LoadBarangKeluarWorker.BarangKeluarBundle, Void> {
    public record BarangKeluarBundle(
            List<BarangKeluar> riwayatList,
            List<JenisBarangKeluar> jenisList,
            List<Produk> produkList) {
    }

    private final MainFrame frame;
    private final BarangKeluarApiClient bkApi;
    private final ProdukApiClient produkApi;
    private final boolean silentError;
    private final Consumer<BarangKeluarBundle> onSuccess;

    public LoadBarangKeluarWorker(
            MainFrame frame,
            BarangKeluarApiClient bkApi,
            ProdukApiClient produkApi,
            boolean silentError,
            Consumer<BarangKeluarBundle> onSuccess) {
        this.frame = frame;
        this.bkApi = bkApi;
        this.produkApi = produkApi;
        this.silentError = silentError;
        this.onSuccess = onSuccess;
        frame.setBusyStatus("Memuat riwayat barang keluar...");
    }

    @Override
    protected BarangKeluarBundle doInBackground() throws Exception {
        List<BarangKeluar> riwayat = bkApi.findAll();
        List<JenisBarangKeluar> jenis = bkApi.findAllJenisKeluar();
        List<Produk> produk = produkApi.findAll();
        return new BarangKeluarBundle(riwayat, jenis, produk);
    }

    @Override
    protected void done() {
        try {
            BarangKeluarBundle bundle = get();
            frame.setIdleStatus("Ready");
            if (onSuccess != null) {
                onSuccess.accept(bundle);
            }
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            frame.setIdleStatus("Gagal memuat barang keluar");
            if (!silentError) {
                JOptionPane.showMessageDialog(frame,
                        "Gagal memuat data barang keluar:\n" + msg,
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
