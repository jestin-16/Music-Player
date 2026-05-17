package com.example.music.api;

import com.example.music.api.model.ITunesSearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MusicApiService {
    // iTunes Search API is public and very reliable for global music search
    @GET("search")
    Call<ITunesSearchResponse> searchSongs(
            @Query("term") String term,
            @Query("media") String media,
            @Query("limit") int limit
    );
}