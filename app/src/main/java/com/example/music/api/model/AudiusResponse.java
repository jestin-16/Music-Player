package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AudiusResponse {
    @SerializedName("data")
    private List<AudiusTrack> data;

    public List<AudiusTrack> getData() {
        return data;
    }

    public void setData(List<AudiusTrack> data) {
        this.data = data;
    }
}
