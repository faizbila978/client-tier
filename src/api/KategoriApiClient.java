package api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import model.Kategori;

public class KategoriApiClient extends BaseApiClient {

    public List<Kategori> findAll() throws Exception {
        return sendGet(
                endpoint("/kategori"),
                new TypeToken<ApiResponse<List<Kategori>>>() {
                }.getType());
    }

    public Kategori create(Kategori kategori) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("nama_kategori", kategori.getNamaKategori());
        body.put("is_produk_tani", kategori.isProdukTani());
        return sendJson(
                "POST",
                endpoint("/kategori"),
                body,
                new TypeToken<ApiResponse<Kategori>>() {
                }.getType());
    }

    public Kategori update(Kategori kategori) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("nama_kategori", kategori.getNamaKategori());
        body.put("is_produk_tani", kategori.isProdukTani());
        return sendJson(
                "PUT",
                endpoint("/kategori/" + kategori.getId()),
                body,
                new TypeToken<ApiResponse<Kategori>>() {
                }.getType());
    }

    public void delete(int id) throws Exception {
        sendDelete(endpoint("/kategori/" + id));
    }
}
