package com.example.music;

import android.app.Application;
import com.example.music.repository.MusicRepository;

public class MusicApp extends Application {
    private static MusicRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize the repository as a singleton
        repository = new MusicRepository(this);
    }

    public static MusicRepository getRepository() {
        return repository;
    }
}