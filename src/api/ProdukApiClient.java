package api;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import model.Produk;

public class ProdukApiClient extends BaseApiClient {

    public List<Produk> findAll() throws Exception {
        return findAll(null, null);
    }

    public List<Produk> findAll(String search, Integer limit) throws Exception {
        StringBuilder sb = new StringBuilder(endpoint("/produk"));
        boolean hasQuery = false;
        if (search != null && !search.isBlank()) {
            sb.append("?search=").append(URLEncoder.encode(search.trim(), StandardCharsets.UTF_8));
            hasQuery = true;
        }
        if (limit != null && limit > 0) {
            sb.append(hasQuery ? "&" : "?").append("limit=").append(limit);
        }
        return sendGet(
                sb.toString(),
                new TypeToken<ApiResponse<List<Produk>>>() {
                }.getType());
    }

    public Produk create(Produk produk) throws Exception {
        return sendJson(
                "POST",
                endpoint("/produk"),
                toRequestMap(produk),
                new TypeToken<ApiResponse<Produk>>() {
                }.getType());
    }

    public Produk update(Produk produk) throws Exception {
        return sendJson(
                "PUT",
                endpoint("/produk/" + produk.getId()),
                toRequestMap(produk),
                new TypeToken<ApiResponse<Produk>>() {
                }.getType());
    }

    public void delete(int id) throws Exception {
        sendDelete(endpoint("/produk/" + id));
    }

    private Map<String, Object> toRequestMap(Produk p) {
        Map<String, Object> map = new HashMap<>();
        map.put("kode_barang", p.getKodeBarang());
        map.put("nama_barang", p.getNamaBarang());
        map.put("id_kategori_produk", p.getIdKategoriProduk());
        map.put("id_satuan", p.getIdSatuan());
        map.put("id_pemasok", p.getIdPemasok());
        map.put("stok", p.getStok());
        map.put("stok_minimum", p.getStokMinimum());
        return map;
    }
}
