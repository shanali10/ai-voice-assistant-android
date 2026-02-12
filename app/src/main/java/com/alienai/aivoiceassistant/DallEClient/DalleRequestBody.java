package com.alienai.aivoiceassistant.DallEClient;

import com.google.gson.annotations.SerializedName;

public class DalleRequestBody {

    @SerializedName("model")
    public final String model;

    @SerializedName("prompt")
    public final String prompt;
    @SerializedName("size")
    public final String size;

    @SerializedName("quality")
    public final String quality;


    public DalleRequestBody(String model, String prompt, String size, String quality) {
        this.model = model;
        this.prompt = prompt;
        this.size = size;
        this.quality = quality;
    }
}
