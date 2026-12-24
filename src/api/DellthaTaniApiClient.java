package api;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import model.DashboardSummary;
import model.KategoriProduk;
import model.Pemasok;
import model.ProdukTani;
import model.RekapStok;
import model.Satuan;

public class DellthaTaniApiClient {
    private static final String BASE_URL = "http://localhost/aplication-tier/public";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final Gson gson = new Gson();

    public DashboardSummary getDashboardSummary() throws Exception {
        return sendGet("/dashboard", new TypeToken<ApiResponse<DashboardSummary>>() {
        }.getType());
    }

    public List<KategoriProduk> getKategoriProduk() throws Exception {
        return sendGet("/kategori-produk", new TypeToken<ApiResponse<List<KategoriProduk>>>() {
        }.getType());
    }

    public List<Satuan> getSatuanList() throws Exception {
        return sendGet("/satuan", new TypeToken<ApiResponse<List<Satuan>>>() {
        }.getType());
    }

    public List<Pemasok> getPemasokList() throws Exception {
        return sendGet("/pemasok", new TypeToken<ApiResponse<List<Pemasok>>>() {
        }.getType());
    }

    public List<ProdukTani> getStokSaatIni() throws Exception {
        return sendGet("/stok-saat-ini", new TypeToken<ApiResponse<List<ProdukTani>>>() {
        }.getType());
    }

    public void createProduk(ProdukTani produk) throws Exception {
        String json = gson.toJson(buildProdukPayload(produk));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/stok-saat-ini"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        handleWriteResponse(response);
    }

    public void updateProduk(ProdukTani produk) throws Exception {
        String json = gson.toJson(buildProdukPayload(produk));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/stok-saat-ini/" + produk.getId()))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        handleWriteResponse(response);
    }

    public void deleteProduk(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/stok-saat-ini/" + id))
                .timeout(Duration.ofSeconds(5))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        handleWriteResponse(response);
    }

    public List<RekapStok> getLaporanStok(LocalDate dariTanggal, LocalDate sampaiTanggal) throws Exception {
        String query = String.format("?dari=%s&sampai=%s",
                dariTanggal != null ? dariTanggal.toString() : "",
                sampaiTanggal != null ? sampaiTanggal.toString() : "");
        return sendGet("/laporan-stok" + query, new TypeToken<ApiResponse<List<RekapStok>>>() {
        }.getType());
    }

    private Map<String, Object> buildProdukPayload(ProdukTani produk) {
        Map<String, Object> body = new HashMap<>();
        body.put("kode_barang", produk.getKodeBarang());
        body.put("nama_barang", produk.getNamaBarang());
        body.put("id_kategori_produk", produk.getIdKategoriProduk());
        body.put("id_satuan", produk.getIdSatuan());
        body.put("id_pemasok", produk.getIdPemasok());
        body.put("stok", produk.getStok());
        body.put("stok_minimum", produk.getStokMinimum());
        return body;
    }

    public void kirim(String method, String path, Object body) throws Exception {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + normalizedPath))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();
        handleWriteResponse(client.send(request, HttpResponse.BodyHandlers.ofString()));
    }

    private <T> T sendGet(String path, Type responseType) throws Exception {
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + normalizedPath))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new Exception("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }

        ApiResponse<T> apiResp = gson.fromJson(response.body(), responseType);
        if (apiResp == null) {
            throw new Exception("Respons server tidak valid: " + response.body());
        }
        if (!apiResp.success) {
            throw new Exception(apiResp.message != null ? apiResp.message : "Permintaan API gagal");
        }
        return apiResp.data;
    }

    private void handleWriteResponse(HttpResponse<String> response) throws Exception {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new Exception("HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
        }
        ApiResponse<?> apiResp = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResp == null || !apiResp.success) {
            throw new Exception(apiResp != null && apiResp.message != null ? apiResp.message : "Operasi gagal");
        }
    }

    private String extractErrorMessage(String body) {
        try {
            ApiResponse<?> resp = gson.fromJson(body, ApiResponse.class);
            if (resp != null && resp.message != null) {
                return resp.message;
            }
            if (resp != null && resp.error != null) {
                return resp.error;
            }
        } catch (Exception ignored) {
        }
        return body != null && !body.isBlank() ? body : "Unknown server error";
    }

    private static class ApiResponse<T> {
        boolean success;
        T data;
        String message;
        String error;
    }
}