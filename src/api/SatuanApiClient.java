package api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.reflect.TypeToken;

import model.Satuan;

public class SatuanApiClient extends BaseApiClient {

    public List<Satuan> findAll() throws Exception {
        return sendGet(
                endpoint("/satuan"),
                new TypeToken<ApiResponse<List<Satuan>>>() {
                }.getType());
    }

    public Satuan create(Satuan satuan) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("nama_satuan", satuan.getNamaSatuan());
        return sendJson(
                "POST",
                endpoint("/satuan"),
                body,
                new TypeToken<ApiResponse<Satuan>>() {
                }.getType());
    }

    public Satuan update(Satuan satuan) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("nama_satuan", satuan.getNamaSatuan());
        return sendJson(
                "PUT",
                endpoint("/satuan/" + satuan.getId()),
                body,
                new TypeToken<ApiResponse<Satuan>>() {
                }.getType());
    }

    public void delete(int id) throws Exception {
        sendDelete(endpoint("/satuan/" + id));
    }
}
