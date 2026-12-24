package api;

import java.util.List;

import com.google.gson.reflect.TypeToken;

import model.Pemasok;

public class PemasokApiClient extends BaseApiClient {

    public List<Pemasok> findAll() throws Exception {
        return sendGet(
                endpoint("/pemasok"),
                new TypeToken<ApiResponse<List<Pemasok>>>() {
                }.getType());
    }
}
