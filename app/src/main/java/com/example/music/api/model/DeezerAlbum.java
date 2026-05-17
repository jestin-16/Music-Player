package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;

public class DeezerAlbum {
    @SerializedName("cover_medium")
    private String coverMedium;

    public String getCoverMedium() { return coverMedium; }
}