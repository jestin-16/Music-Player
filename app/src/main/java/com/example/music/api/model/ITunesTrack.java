package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;

public class ITunesTrack {
    @SerializedName("trackId")
    private long trackId;

    @SerializedName("trackName")
    private String trackName;

    @SerializedName("artistName")
    private String artistName;

    @SerializedName("previewUrl")
    private String previewUrl;

    @SerializedName("artworkUrl100")
    private String artworkUrl100;

    public long getTrackId() { return trackId; }
    public String getTrackName() { return trackName; }
    public String getArtistName() { return artistName; }
    public String getPreviewUrl() { return previewUrl; }
    public String getArtworkUrl100() { return artworkUrl100; }
}