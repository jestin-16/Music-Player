package com.example.music.api;

import com.example.music.api.model.ITunesResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MusicApiService {
    @GET("search")
    Call<ITunesResponse> searchSongs(
            @Query("term") String term,
            @Query("media") String media,
            @Query("limit") int limit
    );
}