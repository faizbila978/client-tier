package api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import model.BarangKeluar;
import model.BarangKeluarDetail;
import model.JenisBarangKeluar;

public class BarangKeluarApiClient extends BaseApiClient {

    public List<BarangKeluar> findAll() throws Exception {
        return sendGet(
                endpoint("/barang-keluar"),
                new TypeToken<ApiResponse<List<BarangKeluar>>>() {
                }.getType());
    }

    public List<JenisBarangKeluar> findAllJenisKeluar() throws Exception {
        return sendGet(
                endpoint("/jenis-keluar"),
                new TypeToken<ApiResponse<List<JenisBarangKeluar>>>() {
                }.getType());
    }

    public BarangKeluar create(BarangKeluar bk) throws Exception {
        return sendJson(
                "POST",
                endpoint("/barang-keluar"),
                toRequestMap(bk),
                new TypeToken<ApiResponse<BarangKeluar>>() {
                }.getType());
    }

    public BarangKeluar update(BarangKeluar bk) throws Exception {
        return sendJson(
                "PUT",
                endpoint("/barang-keluar/" + bk.getId()),
                toRequestMap(bk),
                new TypeToken<ApiResponse<BarangKeluar>>() {
                }.getType());
    }

    public void delete(int id) throws Exception {
        sendDelete(endpoint("/barang-keluar/" + id));
    }

    private Map<String, Object> toRequestMap(BarangKeluar bk) {
        Map<String, Object> map = new HashMap<>();
        map.put("tanggal", bk.getTanggal());
        map.put("id_jenis_barang_keluar", bk.getIdJenisBarangKeluar());
        map.put("keterangan", bk.getKeterangan() != null ? bk.getKeterangan() : "");

        List<Map<String, Object>> itemsPayload = new ArrayList<>();
        for (BarangKeluarDetail d : bk.getItems()) {
            Map<String, Object> row = new HashMap<>();
            row.put("id_produk_tani", d.getIdProdukTani());
            row.put("jumlah_barang_keluar", d.getJumlahBarangKeluar());
            itemsPayload.add(row);
        }
        map.put("items", itemsPayload);
        return map;
    }
}
