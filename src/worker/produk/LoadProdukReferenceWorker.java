package worker.produk;

import java.util.List;
import java.util.function.Consumer;

import javax.swing.SwingWorker;

import api.KategoriApiClient;
import api.PemasokApiClient;
import api.SatuanApiClient;
import model.Kategori;
import model.Pemasok;
import model.Satuan;

public class LoadProdukReferenceWorker extends SwingWorker<LoadProdukReferenceWorker.ReferenceBundle, Void> {
    public record ReferenceBundle(
            List<Kategori> kategoriList,
            List<Satuan> satuanList,
            List<Pemasok> pemasokList) {
    }

    private final KategoriApiClient kategoriApi;
    private final SatuanApiClient satuanApi;
    private final PemasokApiClient pemasokApi;
    private final Consumer<ReferenceBundle> onSuccess;

    public LoadProdukReferenceWorker(
            KategoriApiClient kategoriApi,
            SatuanApiClient satuanApi,
            PemasokApiClient pemasokApi,
            Consumer<ReferenceBundle> onSuccess) {
        this.kategoriApi = kategoriApi;
        this.satuanApi = satuanApi;
        this.pemasokApi = pemasokApi;
        this.onSuccess = onSuccess;
    }

    @Override
    protected ReferenceBundle doInBackground() throws Exception {
        List<Kategori> kategori = kategoriApi.findAll();
        List<Satuan> satuan = satuanApi.findAll();
        List<Pemasok> pemasok = pemasokApi.findAll();
        return new ReferenceBundle(kategori, satuan, pemasok);
    }

    @Override
    protected void done() {
        try {
            ReferenceBundle bundle = get();
            if (onSuccess != null) {
                onSuccess.accept(bundle);
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat referensi form produk: " + e.getMessage());
        }
    }
}
