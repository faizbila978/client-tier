package api;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public abstract class BaseApiClient {
    protected final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    protected final Gson gson = new Gson();

    protected String endpoint(String path) {
        if (path.startsWith("/")) {
            return ApiConfig.getBaseUrl() + path;
        }
        return ApiConfig.getBaseUrl() + "/" + path;
    }

    protected <T> T sendGet(String url, Type responseType) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        validateHttpAndSuccess(response);
        ApiResponse<T> parsed = gson.fromJson(response.body(), responseType);
        return parsed.data;
    }

    protected <T> T sendJson(String method, String url, Object payload, Type responseType) throws Exception {
        String json = gson.toJson(payload);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json; charset=UTF-8");

        if ("POST".equalsIgnoreCase(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofString(json));
        } else if ("PUT".equalsIgnoreCase(method)) {
            builder.PUT(HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(json));
        }

        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        validateHttpAndSuccess(response);
        if (responseType == null) {
            return null;
        }
        ApiResponse<T> parsed = gson.fromJson(response.body(), responseType);
        return parsed != null ? parsed.data : null;
    }

    protected void sendDelete(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        validateHttpAndSuccess(response);
    }

    protected void validateHttpAndSuccess(HttpResponse<String> response) throws Exception {
        String body = response.body();
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new Exception(extractErrorMessage(body, response.statusCode()));
        }
        JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
        if (obj.has("success") && !obj.get("success").getAsBoolean()) {
            String msg = obj.has("message") && !obj.get("message").isJsonNull()
                    ? obj.get("message").getAsString()
                    : "Operasi gagal pada server";
            throw new Exception(msg);
        }
    }

    private String extractErrorMessage(String body, int statusCode) {
        try {
            JsonObject obj = JsonParser.parseString(body).getAsJsonObject();
            if (obj.has("message") && !obj.get("message").isJsonNull()) {
                return obj.get("message").getAsString();
            }
            if (obj.has("error") && !obj.get("error").isJsonNull()) {
                return obj.get("error").getAsString();
            }
        } catch (Exception ignored) {
        }
        return "HTTP " + statusCode + ": " + (body != null && body.length() > 160 ? body.substring(0, 160) : body);
    }

    public static class ApiResponse<T> {
        public boolean success;
        public T data;
        public String message;
    }
}
