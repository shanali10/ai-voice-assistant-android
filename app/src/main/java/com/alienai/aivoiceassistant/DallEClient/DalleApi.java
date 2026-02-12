package com.alienai.aivoiceassistant.DallEClient;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface DalleApi {
    @POST("/v1/images/generations")
    Call<DalleResponse> getDlleImageUrl(@Body DalleRequestBody request);
}
