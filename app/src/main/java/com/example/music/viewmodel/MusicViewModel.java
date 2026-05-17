package com.example.music.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.music.MusicApp;
import com.example.music.model.Song;
import com.example.music.repository.MusicRepository;

import java.util.List;

public class MusicViewModel extends AndroidViewModel {
    private final MusicRepository repository;

    public MusicViewModel(@NonNull Application application) {
        super(application);
        // Use the singleton repository from the Application class
        this.repository = MusicApp.getRepository();
    }

    public LiveData<List<Song>> getSongsByMood(String mood) {
        return repository.getSongsByMood(mood);
    }

    public LiveData<List<Song>> getFavoriteSongs() {
        return repository.getFavoriteSongs();
    }

    public void updateSong(Song song) {
        repository.updateSong(song);
    }

    public void deleteSongById(long id) {
        repository.deleteSongById(id);
    }

    public void searchSongs(String query) {
        repository.fetchSongsFromApi(query);
    }
}