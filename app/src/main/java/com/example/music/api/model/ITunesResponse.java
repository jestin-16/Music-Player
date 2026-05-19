package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ITunesResponse {
    @SerializedName("resultCount")
    private int resultCount;

    @SerializedName("results")
    private List<ITunesTrack> results;

    public int getResultCount() {
        return resultCount;
    }

    public List<ITunesTrack> getResults() {
        return results;
    }
}
