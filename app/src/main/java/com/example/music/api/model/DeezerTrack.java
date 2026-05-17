package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;

public class DeezerTrack {
    @SerializedName("id")
    private long id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("preview")
    private String preview;
    
    @SerializedName("artist")
    private DeezerArtist artist;
    
    @SerializedName("album")
    private DeezerAlbum album;

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getPreview() { return preview; }
    public DeezerArtist getArtist() { return artist; }
    public DeezerAlbum getAlbum() { return album; }
}