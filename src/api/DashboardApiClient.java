package api;

import com.google.gson.reflect.TypeToken;

import model.DashboardSummary;

public class DashboardApiClient extends BaseApiClient {

    public DashboardSummary getSummary() throws Exception {
        return sendGet(
                endpoint("/dashboard"),
                new TypeToken<ApiResponse<DashboardSummary>>() {
                }.getType());
    }
}
