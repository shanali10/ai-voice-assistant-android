package com.alienai.aivoiceassistant.ApiKeys;

import retrofit2.Call;
import retrofit2.http.GET;

public interface GetChatGptApiKey {
    @GET("/api/gpt/keys")
    Call<ApiKey> getKey();
}
