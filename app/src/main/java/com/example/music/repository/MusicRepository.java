package com.example.music.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.music.api.MusicApiService;
import com.example.music.api.RetrofitClient;
import com.example.music.api.model.ITunesResponse;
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
        // 0. CLEAR: Wipe old iTunes cache to ensure new premium songs load
        executorService.execute(() -> {
            songDao.deleteAllSongs();
            
            // 1. SEED: Instantly add premium mainstream pop songs
            seedFullVersionSongs();

            // 2. SYNC: Fetch fresh hits from iTunes API in the background
            refreshAllMoods();
        });
    }

    private void seedFullVersionSongs() {
        List<Song> seed = new ArrayList<>();
        
        // Happy
        seed.add(new Song(1488408568L, "Blinding Lights", "The Weeknd", "Happy", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview211/v4/17/b4/8f/17b48f9a-0b93-6bb8-fe1d-3a16623c2cfb/mzaf_9560252727299052414.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/a6/6e/bf/a66ebf79-5008-8948-b352-a790fc87446b/19UM1IM04638.rgb.jpg/400x400bb.jpg"));
        seed.add(new Song(1040171627L, "History", "One Direction", "Happy", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview115/v4/72/27/a3/7227a3f2-642b-914e-e115-60d84c7c1ef5/mzaf_6902161657359767853.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/45/ac/db/45acdb3d-1a85-52e3-43d5-195f8f58067d/mzm.qyfviqnb.jpg/400x400bb.jpg"));
        
        // Sad
        seed.add(new Song(1122782283L, "Yellow", "Coldplay", "Sad", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview221/v4/66/f3/1a/66f31a76-a6ed-cb4c-f353-23310a7ae9a8/mzaf_10593596652344378873.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music221/v4/f5/93/8c/f5938c49-964c-31d1-4b33-78b634f71fb7/190295978075.jpg/400x400bb.jpg"));
        seed.add(new Song(1544494392L, "Hello", "Adele", "Sad", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview116/v4/93/22/22/93222271-8d55-d923-e0ff-b2964a5abefe/mzaf_3513742103157153222.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music116/v4/08/8c/24/088c2405-2e33-801b-5c38-e967f2c01e69/191404113974.png/400x400bb.jpg"));
            
        // Relaxed
        seed.add(new Song(1440829613L, "Love Yourself", "Justin Bieber", "Relaxed", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview221/v4/b6/fc/58/b6fc5860-ee45-7966-3e22-d6445acc933e/mzaf_1716189482689106429.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music116/v4/75/11/84/751184b0-77df-1eff-bb20-dac03247425d/15UMGIM59808.rgb.jpg/400x400bb.jpg"));
        seed.add(new Song(1524680849L, "Night Changes", "One Direction", "Relaxed", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview115/v4/8c/b8/8a/8cb88ab0-1ff4-e1a4-20dd-99cd38769996/mzaf_4064811256027788885.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music115/v4/62/2d/19/622d19da-eb88-022c-2bc5-d843657defe8/886444549851.jpg/400x400bb.jpg"));

        // Energetic
        seed.add(new Song(1440873339L, "Demons", "Imagine Dragons", "Energetic", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview221/v4/fc/d4/e8/fcd4e814-39f4-19e8-f421-c2d269698025/mzaf_1039703479531920971.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music112/v4/1f/fa/09/1ffa092f-f52f-4a66-7d10-4cc5982dc747/12UMGIM46901.rgb.jpg/400x400bb.jpg"));
        seed.add(new Song(1544494394L, "Send My Love", "Adele", "Energetic", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview126/v4/a9/09/7d/a9097de1-f60b-2e69-bd1c-9f0bca6c0061/mzaf_3701092305308944409.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music116/v4/08/8c/24/088c2405-2e33-801b-5c38-e967f2c01e69/191404113974.png/400x400bb.jpg"));

        // Romantic
        seed.add(new Song(1440920614L, "Enchanted", "Taylor Swift", "Romantic", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview211/v4/74/3c/e9/743ce91a-fa0d-1b7a-8558-85c4004022d2/mzaf_16021923754792372642.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music221/v4/d4/23/57/d423579f-24f7-5c82-ed10-fbfd21ceef25/10UMDIM00487.rgb.jpg/400x400bb.jpg"));
        seed.add(new Song(1440935346L, "Red", "Taylor Swift", "Romantic", 
            "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview211/v4/75/ef/46/75ef46c9-343a-bc96-eb3a-8b1e3f3a6c6a/mzaf_16182092304388650096.plus.aac.p.m4a", 
            "https://is1-ssl.mzstatic.com/image/thumb/Music221/v4/25/0d/7e/250d7e42-3a2f-19ac-f865-f1e04a4a1f97/12UMDIM01007.rgb.jpg/400x400bb.jpg"));

        songDao.insertSongs(seed);
        Log.d("MusicRepository", "Premium songs seeded.");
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
        String[] keywords = {"Happy Pop", "Sad Songs", "Chill Pop", "Workout", "Love Songs"};
        String[] labels = {"Happy", "Sad", "Relaxed", "Energetic", "Romantic"};
        for (int i = 0; i < keywords.length; i++) {
            fetchSongsFromApi(keywords[i], labels[i]);
        }
    }

    public void fetchSongsFromApi(String query) {
        String term = query;
        String label = query;
        if ("Happy".equalsIgnoreCase(query)) {
            term = "Happy Pop";
            label = "Happy";
        } else if ("Sad".equalsIgnoreCase(query)) {
            term = "Sad Songs";
            label = "Sad";
        } else if ("Relaxed".equalsIgnoreCase(query)) {
            term = "Chill Pop";
            label = "Relaxed";
        } else if ("Energetic".equalsIgnoreCase(query)) {
            term = "Workout";
            label = "Energetic";
        } else if ("Romantic".equalsIgnoreCase(query)) {
            term = "Love Songs";
            label = "Romantic";
        }
        fetchSongsFromApi(term, label);
    }

    private void fetchSongsFromApi(String term, String label) {
        Log.d("MusicRepository", "Searching iTunes for term: " + term + ", label: " + label);
        apiService.searchSongs(term, "music", 25).enqueue(new Callback<ITunesResponse>() {
            @Override
            public void onResponse(Call<ITunesResponse> call, Response<ITunesResponse> response) {
                Log.d("MusicRepository", "Response code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    List<ITunesTrack> tracks = response.body().getResults();
                    Log.d("MusicRepository", "Tracks found: " + (tracks != null ? tracks.size() : "null"));
                    processApiResponse(tracks, label);
                } else {
                    try {
                        Log.e("MusicRepository", "Response not successful: " + (response.errorBody() != null ? response.errorBody().string() : "null"));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            @Override 
            public void onFailure(Call<ITunesResponse> call, Throwable t) {
                Log.e("MusicRepository", "iTunes API Failure: " + t.getMessage(), t);
            }
        });
    }

    private void processApiResponse(List<ITunesTrack> results, String label) {
        if (results == null || results.isEmpty()) return;
        executorService.execute(() -> {
            List<Song> songsToInsert = new ArrayList<>();
            for (ITunesTrack track : results) {
                if (track != null && track.getTrackId() != null) {
                    String streamUrl = track.getPreviewUrl();
                    if (streamUrl == null || streamUrl.isEmpty()) {
                        Log.w("MusicRepository", "Skip track " + track.getTrackName() + " - no preview URL");
                        continue;
                    }

                    String artUrl = track.getArtworkUrl100();
                    if (artUrl != null && artUrl.contains("100x100bb.jpg")) {
                        // Upgrade resolution to 400x400 for modern premium design
                        artUrl = artUrl.replace("100x100bb.jpg", "400x400bb.jpg");
                    } else if (artUrl == null) {
                        artUrl = "https://images.unsplash.com/photo-1514525253361-bee8d488f17a?w=400";
                    }

                    String artistName = track.getArtistName() != null ? track.getArtistName() : "Unknown Artist";
                    String trackTitle = track.getTrackName() != null ? track.getTrackName() : "Untitled";

                    Song s = new Song(
                            track.getTrackId(),
                            trackTitle,
                            artistName,
                            label,
                            streamUrl,
                            artUrl
                    );
                    songsToInsert.add(s);
                } else {
                    Log.w("MusicRepository", "Track or trackId is null");
                }
            }
            Log.d("MusicRepository", "Inserting " + songsToInsert.size() + " songs for label: " + label);
            songDao.insertSongs(songsToInsert);
            Log.d("MusicRepository", "Insertion complete for label: " + label);
        });
    }
}