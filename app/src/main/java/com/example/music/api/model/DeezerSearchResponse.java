package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DeezerSearchResponse {
    @SerializedName("data")
    private List<DeezerTrack> data;

    public List<DeezerTrack> getData() { return data; }
}