package api;

public final class ApiConfig {
    private ApiConfig() {
    }

    public static String getBaseUrl() {
        String prop = System.getProperty("api.url");
        if (prop != null && !prop.isBlank()) {
            return stripTrailingSlash(prop.trim());
        }
        String env = System.getenv("MYGUDANG_API_URL");
        if (env != null && !env.isBlank()) {
            return stripTrailingSlash(env.trim());
        }
        return "http://localhost/aplication-tier/public";
    }

    public static String getWebSocketUrl() {
        String prop = System.getProperty("ws.url");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv("MYGUDANG_WS_URL");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return "ws://localhost:3000";
    }

    private static String stripTrailingSlash(String url) {
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }
}
