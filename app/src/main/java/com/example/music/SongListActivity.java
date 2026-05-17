package com.example.music;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.music.adapter.SongAdapter;
import com.example.music.model.Song;
import com.example.music.viewmodel.MusicViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SongListActivity extends AppCompatActivity implements SongAdapter.OnSongClickListener {

    private SongAdapter songAdapter;
    private MusicViewModel viewModel;
    private ProgressBar pbLoading;
    private String selectedMood;
    private boolean isSearch;
    private List<Song> currentSongs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_song_list);

        selectedMood = getIntent().getStringExtra("MOOD_NAME");
        isSearch = getIntent().getBooleanExtra("IS_SEARCH", false);

        Toolbar toolbar = findViewById(R.id.toolbar_song_list);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(isSearch ? "Search: " + selectedMood : selectedMood);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        pbLoading = findViewById(R.id.pb_loading);
        RecyclerView rvSongs = findViewById(R.id.rv_songs);
        rvSongs.setLayoutManager(new LinearLayoutManager(this));
        
        songAdapter = new SongAdapter(currentSongs, this, false);
        rvSongs.setAdapter(songAdapter);

        viewModel = new ViewModelProvider(this).get(MusicViewModel.class);
        
        FloatingActionButton fabAdd = findViewById(R.id.fab_add_song);
        fabAdd.setOnClickListener(v -> {
            Song customSong = new Song(System.currentTimeMillis(), "Custom Track", "My Artist", selectedMood, "", "");
            viewModel.updateSong(customSong);
            Toast.makeText(this, "Custom song added to " + selectedMood, Toast.LENGTH_SHORT).show();
        });

        if (!"Favorites".equals(selectedMood)) {
            pbLoading.setVisibility(View.VISIBLE);
            viewModel.searchSongs(selectedMood);
        }

        observeSongs();
    }

    private void observeSongs() {
        if ("Favorites".equals(selectedMood)) {
            viewModel.getFavoriteSongs().observe(this, songs -> {
                pbLoading.setVisibility(View.GONE);
                if (songs != null) {
                    currentSongs = songs;
                    songAdapter.setSongs(songs);
                }
            });
        } else {
            viewModel.getSongsByMood(selectedMood).observe(this, songs -> {
                if (songs != null && !songs.isEmpty()) {
                    pbLoading.setVisibility(View.GONE);
                    currentSongs = songs;
                    songAdapter.setSongs(songs);
                }
            });
        }
    }

    @Override
    public void onSongClick(List<Song> songList, int position) {
        Song song = songList.get(position);
        if (song.getAudioUrl() == null || song.getAudioUrl().isEmpty()) {
            Toast.makeText(this, "Audio preview not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, MusicPlayerActivity.class);
        intent.putExtra("SONG", song);
        intent.putExtra("SONG_LIST", (Serializable) songList);
        intent.putExtra("POSITION", position);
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
                .setTitle("Delete Song")
                .setMessage("Are you sure you want to delete this song from the list?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteSongById(song.getId());
                    Toast.makeText(this, "Song deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}