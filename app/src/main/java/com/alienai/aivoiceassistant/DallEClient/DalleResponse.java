package com.alienai.aivoiceassistant.DallEClient;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DalleResponse {
    @SerializedName("created")
    public long created;
    @SerializedName("data")
    public List<Data> data;

    public void OpenAiResponse(long created, List<Data> data) {
        this.created = created;
        this.data = data;
    }

    public class Data {
        @SerializedName("url")
        public String url;

        public String getUrl() {
            return url;
        }

    }
}
