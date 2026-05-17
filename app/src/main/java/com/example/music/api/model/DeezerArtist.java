package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;

public class DeezerArtist {
    @SerializedName("name")
    private String name;

    public String getName() { return name; }
}