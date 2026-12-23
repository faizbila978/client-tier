package worker.stok;

import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

import api.DellthaTaniApiClient;
import model.KategoriProduk;
import model.Pemasok;
import model.ProdukTani;
import model.Satuan;
import view.MainFrame;

public class LoadStokSaatIniWorker extends SwingWorker<LoadStokSaatIniWorker.Result, Void> {

    public static class Result {
        public final List<KategoriProduk> kategoriList;
        public final List<Satuan> satuanList;
        public final List<Pemasok> pemasokList;
        public final List<ProdukTani> stokSaatIniList;

        public Result(List<KategoriProduk> kategoriList, List<Satuan> satuanList,
                List<Pemasok> pemasokList, List<ProdukTani> stokSaatIniList) {
            this.kategoriList = kategoriList;
            this.satuanList = satuanList;
            this.pemasokList = pemasokList;
            this.stokSaatIniList = stokSaatIniList;
        }
    }

    private final MainFrame frame;
    private final DellthaTaniApiClient apiClient;

    public LoadStokSaatIniWorker(MainFrame frame, DellthaTaniApiClient apiClient) {
        this.frame = frame;
        this.apiClient = apiClient;
        frame.setLoadingState(true, "Memuat daftar stok saat ini...");
    }

    @Override
    protected Result doInBackground() throws Exception {
        List<KategoriProduk> kategoriList = apiClient.getKategoriProduk();
        List<Satuan> satuanList = apiClient.getSatuanList();
        List<Pemasok> pemasokList = apiClient.getPemasokList();
        List<ProdukTani> stokList = apiClient.getStokSaatIni();
        return new Result(kategoriList, satuanList, pemasokList, stokList);
    }

    @Override
    protected void done() {
        frame.setLoadingState(false, "");
        try {
            get();
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            JOptionPane.showMessageDialog(frame,
                    "Gagal memuat data stok saat ini dari server:\n" + cause.getMessage(),
                    "Error Koneksi API", JOptionPane.ERROR_MESSAGE);
        }
    }
}
