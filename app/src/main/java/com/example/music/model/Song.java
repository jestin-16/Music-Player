package com.example.music.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;

import java.io.Serializable;

@Entity(tableName = "songs", primaryKeys = {"id", "mood"})
public class Song implements Serializable {
    private long id;
    private String title;
    private String artist;
    @NonNull
    private String mood;
    private String audioUrl;
    private String imageUrl;
    private boolean isFavorite;

    public Song(long id, String title, String artist, @NonNull String mood, String audioUrl, String imageUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.mood = mood;
        this.audioUrl = audioUrl;
        this.imageUrl = imageUrl;
        this.isFavorite = false;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    @NonNull
    public String getMood() { return mood; }
    public void setMood(@NonNull String mood) { this.mood = mood; }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}