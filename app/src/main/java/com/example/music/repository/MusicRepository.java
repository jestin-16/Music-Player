package com.example.music.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.music.api.MusicApiService;
import com.example.music.api.RetrofitClient;
import com.example.music.api.model.ITunesSearchResponse;
import com.example.music.api.model.ITunesTrack;
import com.example.music.data.AppDatabase;
import com.example.music.data.SongDao;
import com.example.music.data.UserDao;
import com.example.music.model.Song;
import com.example.music.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MusicRepository {
    private static final String TAG = "MusicRepository";
    private final SongDao songDao;
    private final UserDao userDao;
    private final ExecutorService executorService;
    private final MusicApiService apiService;

    public MusicRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        songDao = db.songDao();
        userDao = db.userDao();
        executorService = Executors.newFixedThreadPool(4);
        apiService = RetrofitClient.getApiService();
        
        // 1. SEED: Instantly add FULL VERSION tracks so the app is NEVER empty
        seedFullVersionSongs();
        
        // 2. SYNC: Fetch fresh hits from iTunes API in the background
        refreshAllMoods();
    }

    private void seedFullVersionSongs() {
        executorService.execute(() -> {
            List<Song> seed = new ArrayList<>();
            // These tracks are full-length (5-10 minutes) for testing the timebar
            seed.add(new Song(2001L, "Energy Stream (Full)", "Royalty Free", "Happy", 
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", 
                "https://images.unsplash.com/photo-1493225255756-d9584f8606e9?w=400"));
            
            seed.add(new Song(2002L, "Ocean Chill (Full)", "Nature Sounds", "Relaxed", 
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3", 
                "https://images.unsplash.com/photo-1514525253361-bee8d488f17a?w=400"));
                
            seed.add(new Song(2003L, "Deep Night (Full)", "Bass Master", "Energetic", 
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3", 
                "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=400"));

            songDao.insertSongs(seed);
            Log.d(TAG, "Full version songs seeded.");
        });
    }

    // --- USER CRUD ---
    public interface UserCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    public void registerUser(User user, UserCallback<Void> callback) {
        executorService.execute(() -> {
            try {
                if (userDao.getUserByEmail(user.getEmail()) != null) {
                    callback.onError("Email already exists!");
                } else {
                    userDao.register(user);
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                callback.onError("Registration failed");
            }
        });
    }

    public void loginUser(String email, String password, UserCallback<User> callback) {
        executorService.execute(() -> {
            User user = userDao.login(email, password);
            if (user != null) {
                callback.onSuccess(user);
            } else {
                callback.onError("Invalid credentials");
            }
        });
    }

    // --- SONG CRUD ---
    public LiveData<List<Song>> getSongsByMood(String mood) {
        return songDao.getSongsByMood(mood);
    }

    public LiveData<List<Song>> getFavoriteSongs() {
        return songDao.getFavoriteSongs();
    }

    public void updateSong(Song song) {
        executorService.execute(() -> songDao.updateSong(song));
    }

    public void deleteSongById(long id) {
        executorService.execute(() -> songDao.deleteSongById(id));
    }

    // --- iTunes API SYNC ---
    private void refreshAllMoods() {
        String[] keywords = {"Top Hits 2024", "Pop Mix", "Lo-fi Chill", "Rock Motivation", "Love songs"};
        String[] labels = {"Happy", "Sad", "Relaxed", "Energetic", "Romantic"};
        for (int i = 0; i < keywords.length; i++) {
            fetchSongsFromApi(keywords[i], labels[i]);
        }
    }

    public void fetchSongsFromApi(String query) {
        fetchSongsFromApi(query, query);
    }

    private void fetchSongsFromApi(String term, String label) {
        apiService.searchSongs(term, "music", 30).enqueue(new Callback<ITunesSearchResponse>() {
            @Override
            public void onResponse(Call<ITunesSearchResponse> call, Response<ITunesSearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    processApiResponse(response.body().getResults(), label);
                }
            }
            @Override public void onFailure(Call<ITunesSearchResponse> call, Throwable t) {}
        });
    }

    private void processApiResponse(List<ITunesTrack> results, String label) {
        if (results == null || results.isEmpty()) return;
        executorService.execute(() -> {
            List<Song> songsToInsert = new ArrayList<>();
            for (ITunesTrack track : results) {
                if (track != null && track.getPreviewUrl() != null) {
                    songsToInsert.add(new Song(
                            track.getTrackId(),
                            track.getTrackName(),
                            track.getArtistName(),
                            label,
                            track.getPreviewUrl(),
                            track.getArtworkUrl100().replace("100x100", "600x600")
                    ));
                }
            }
            songDao.insertSongs(songsToInsert);
        });
    }
}