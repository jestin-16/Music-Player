package com.example.music;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.music.adapter.MoodAdapter;
import com.example.music.adapter.SongAdapter;
import com.example.music.model.Mood;
import com.example.music.model.Song;
import com.example.music.viewmodel.MusicViewModel;
import com.google.android.material.card.MaterialCardView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity
        implements MoodAdapter.OnMoodClickListener, SongAdapter.OnSongClickListener {

    private MusicViewModel viewModel;
    private SongAdapter listenAgainAdapter;
    private ProgressBar pbHomeLoading;
    private List<Song> trendingSongs = new ArrayList<>();
    private TextView tvHomeHeader;

    // Mini Player views
    private MaterialCardView cvMiniPlayer;
    private ImageView ivMiniImage;
    private TextView tvMiniTitle, tvMiniArtist;
    private ImageButton btnMiniPlayPause, btnMiniNext;
    private MusicPlayerManager playerManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(MusicViewModel.class);
        playerManager = MusicPlayerManager.getInstance();
        pbHomeLoading = findViewById(R.id.pb_home_loading);
        tvHomeHeader = findViewById(R.id.tv_home_header);

        initMiniPlayer();

        // --- Setup User Header & Welcome ---
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "User");
        if (tvHomeHeader != null) {
            tvHomeHeader.setText("Hi, " + userName);
            tvHomeHeader.setOnClickListener(v -> showLogoutDialog());
        }

        // --- Setup Search Bar with Overlap Fix ---
        SearchView searchView = findViewById(R.id.search_view);
        if (searchView != null) {
            searchView.setQueryHint("Search songs...");
            // Hide welcome text when search is expanded to prevent UI overlap
            searchView.setOnSearchClickListener(v -> {
                if (tvHomeHeader != null)
                    tvHomeHeader.setVisibility(View.GONE);
            });
            // Show welcome text back when search is closed
            searchView.setOnCloseListener(() -> {
                if (tvHomeHeader != null)
                    tvHomeHeader.setVisibility(View.VISIBLE);
                return false;
            });
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    if (query != null && !query.trim().isEmpty()) {
                        Intent intent = new Intent(MainActivity.this, SongListActivity.class);
                        intent.putExtra("MOOD_NAME", query);
                        intent.putExtra("IS_SEARCH", true);
                        startActivity(intent);
                    }
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    return false;
                }
            });
        }

        // --- Moods Grid (Quick Picks) ---
        RecyclerView rvMoods = findViewById(R.id.rv_moods);
        if (rvMoods != null) {
            rvMoods.setLayoutManager(new GridLayoutManager(this, 2));
            rvMoods.setNestedScrollingEnabled(false);

            List<Mood> moods = new ArrayList<>();
            moods.add(new Mood(1, "Happy", android.R.drawable.ic_menu_compass, Color.parseColor("#FFB703")));
            moods.add(new Mood(2, "Sad", android.R.drawable.ic_menu_close_clear_cancel, Color.parseColor("#219EBC")));
            moods.add(new Mood(3, "Relaxed", android.R.drawable.ic_menu_view, Color.parseColor("#48CAE4")));
            moods.add(new Mood(4, "Energetic", android.R.drawable.ic_menu_send, Color.parseColor("#FB8500")));
            moods.add(new Mood(5, "Romantic", android.R.drawable.ic_menu_share, Color.parseColor("#FF006E")));
            moods.add(new Mood(6, "Favorites", android.R.drawable.btn_star_big_on, Color.parseColor("#8338EC")));

            rvMoods.setAdapter(new MoodAdapter(moods, this));
        }

        // --- Listen Again Reel (Horizontal) ---
        RecyclerView rvListenAgain = findViewById(R.id.rv_listen_again);
        if (rvListenAgain != null) {
            rvListenAgain.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
            listenAgainAdapter = new SongAdapter(trendingSongs, this, true);
            rvListenAgain.setAdapter(listenAgainAdapter);
        }

        // Populate Listen Again with real tracks
        if (pbHomeLoading != null)
            pbHomeLoading.setVisibility(View.VISIBLE);
        viewModel.getSongsByMood("Happy").observe(this, songs -> {
            if (songs != null && !songs.isEmpty()) {
                if (pbHomeLoading != null)
                    pbHomeLoading.setVisibility(View.GONE);
                this.trendingSongs = songs;
                if (listenAgainAdapter != null)
                    listenAgainAdapter.setSongs(songs);
            }
        });
    }

    private void initMiniPlayer() {
        cvMiniPlayer = findViewById(R.id.cv_mini_player);
        ivMiniImage = findViewById(R.id.iv_mini_image);
        tvMiniTitle = findViewById(R.id.tv_mini_title);
        tvMiniArtist = findViewById(R.id.tv_mini_artist);
        btnMiniPlayPause = findViewById(R.id.btn_mini_play_pause);
        btnMiniNext = findViewById(R.id.btn_mini_next);

        cvMiniPlayer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MusicPlayerActivity.class);
            startActivity(intent);
        });

        btnMiniPlayPause.setOnClickListener(v -> {
            if (playerManager.isPlaying()) {
                playerManager.pause();
            } else {
                playerManager.resume();
            }
        });

        btnMiniNext.setOnClickListener(v -> playerManager.playNext());
    }

    private void updateMiniPlayer() {
        Song currentSong = playerManager.getCurrentSong();
        if (currentSong != null) {
            cvMiniPlayer.setVisibility(View.VISIBLE);
            tvMiniTitle.setText(currentSong.getTitle());
            tvMiniArtist.setText(currentSong.getArtist());
            Glide.with(this)
                    .load(currentSong.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .into(ivMiniImage);

            if (playerManager.isPlaying()) {
                btnMiniPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            } else {
                btnMiniPlayPause.setImageResource(android.R.drawable.ic_media_play);
            }
        } else {
            cvMiniPlayer.setVisibility(View.GONE);
        }
    }

    private final MusicPlayerManager.PlayerStateListener playerStateListener = new MusicPlayerManager.PlayerStateListener() {
        @Override
        public void onStateChanged() {
            updateMiniPlayer();
        }

        @Override
        public void onProgressChanged(int progress, int duration) {
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        playerManager.addListener(playerStateListener);
        updateMiniPlayer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        playerManager.removeListener(playerStateListener);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                    prefs.edit().clear().apply();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onMoodClick(Mood mood) {
        Intent intent = new Intent(this, SongListActivity.class);
        intent.putExtra("MOOD_NAME", mood.getName());
        intent.putExtra("IS_SEARCH", false);
        startActivity(intent);
    }

    @Override
    public void onSongClick(List<Song> songList, int position) {
        Song song = songList.get(position);
        if (song.getAudioUrl() == null || song.getAudioUrl().isEmpty()) {
            Toast.makeText(this, "Audio preview not available", Toast.LENGTH_SHORT).show();
            return;
        }
        playerManager.playSong(songList, position);
        Intent intent = new Intent(this, MusicPlayerActivity.class);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Song song) {
        song.setFavorite(!song.isFavorite());
        viewModel.updateSong(song);
    }

    @Override
    public void onLongClick(Song song) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Song")
                .setMessage("Remove this song from the list?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    viewModel.deleteSongById(song.getId());
                    Toast.makeText(this, "Song removed", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}