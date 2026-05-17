package com.example.music.repository;

import android.app.Application;
import android.util.Log;
import android.widget.Toast;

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
    private final Application application;

    public MusicRepository(Application application) {
        this.application = application;
        AppDatabase db = AppDatabase.getDatabase(application);
        songDao = db.songDao();
        userDao = db.userDao();
        executorService = Executors.newFixedThreadPool(4);
        apiService = RetrofitClient.getApiService();
        
        // 1. SEED: Instantly add local songs so the app is NEVER empty (CRUD: Create)
        seedLocalSongs();
        
        // 2. SYNC: Fetch fresh hits from the real iTunes API
        refreshAllMoods();
    }

    private void seedLocalSongs() {
        executorService.execute(() -> {
            List<Song> seed = new ArrayList<>();
            // Guaranteed real high-quality tracks using iTunes SSL audio URLs
            seed.add(new Song(1696053047L, "Espresso", "Sabrina Carpenter", "Happy", 
                "https://audio-ssl.itunes.apple.com/itunes-assets/AudioVideo126/v4/0e/e5/22/0ee5220c-e160-5f2c-5690-3949f2b87232/mzaf_1002237838531124233.plus.aac.p.m4a", 
                "https://is1-ssl.mzstatic.com/image/thumb/Music211/v4/30/69/84/306984e0-6395-6f90-1c05-728b7e28328c/24UMGIM26723.jpg/600x600bb.jpg"));
            
            seed.add(new Song(1744158498L, "Birds of a Feather", "Billie Eilish", "Romantic", 
                "https://audio-ssl.itunes.apple.com/itunes-assets/AudioVideo122/v4/3d/8e/3c/3d8e3c3b-5f50-5883-9b8c-5f80b1b9e28f/mzaf_1578335012356501170.plus.aac.p.m4a", 
                "https://is1-ssl.mzstatic.com/image/thumb/Music211/v4/a7/9d/21/a79d21ca-430b-3652-3e28-111053744654/24UMGIM22361.jpg/600x600bb.jpg"));
            
            seed.add(new Song(1682355447L, "Cruel Summer", "Taylor Swift", "Happy", 
                "https://audio-ssl.itunes.apple.com/itunes-assets/AudioVideo116/v4/e5/79/f1/e579f187-73d8-506d-559d-f5e6d60c3886/mzaf_12411516223253805911.plus.aac.p.m4a", 
                "https://is1-ssl.mzstatic.com/image/thumb/Music126/v4/7e/63/05/7e6305a4-5693-3d75-4089-0ca8c253802e/19UMGIM53909.jpg/600x600bb.jpg"));
            
            songDao.insertSongs(seed);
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
                callback.onError("Invalid email or password");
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
        String[] keywords = {"Top Pop 2024", "Sad songs", "Lo-fi Chill", "Workout", "Love songs"};
        String[] labels = {"Happy", "Sad", "Relaxed", "Energetic", "Romantic"};
        for (int i = 0; i < keywords.length; i++) {
            fetchSongsFromApi(keywords[i], labels[i]);
        }
    }

    public void fetchSongsFromApi(String query) {
        fetchSongsFromApi(query, query);
    }

    private void fetchSongsFromApi(String term, String moodLabel) {
        Log.d(TAG, "Requesting iTunes API for: " + term);
        apiService.searchSongs(term, "music", 40).enqueue(new Callback<ITunesSearchResponse>() {
            @Override
            public void onResponse(Call<ITunesSearchResponse> call, Response<ITunesSearchResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ITunesTrack> results = response.body().getResults();
                    if (results != null && !results.isEmpty()) {
                        processApiResponse(results, moodLabel);
                    } else {
                        Log.e(TAG, "No results from API for: " + term);
                    }
                } else {
                    Log.e(TAG, "API call not successful for: " + term + " code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ITunesSearchResponse> call, Throwable t) {
                Log.e(TAG, "iTunes failure for: " + term, t);
            }
        });
    }

    private void processApiResponse(List<ITunesTrack> results, String label) {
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
            if (!songsToInsert.isEmpty()) {
                songDao.insertSongs(songsToInsert);
                Log.d(TAG, "Inserted " + songsToInsert.size() + " tracks for " + label);
            }
        });
    }
}