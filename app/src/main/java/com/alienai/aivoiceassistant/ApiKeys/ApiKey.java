package com.alienai.aivoiceassistant.ApiKeys;

import com.google.gson.annotations.SerializedName;

public class ApiKey {
    @SerializedName("key")
    String key;

    public String getKey() {
        return key;
    }
}
