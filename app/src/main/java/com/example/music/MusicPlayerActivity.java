package com.example.music;

import android.animation.ObjectAnimator;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.music.model.Song;
import com.example.music.viewmodel.MusicViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MusicPlayerActivity extends AppCompatActivity {

    private ImageView ivPlayerImage;
    private TextView tvTitle, tvArtist, tvCurrentTime, tvTotalTime;
    private SeekBar seekBar;
    private FloatingActionButton btnPlayPause;
    private ImageButton btnPrev, btnNext, btnFavorite, btnBack, btnShuffle, btnRepeat;
    private ObjectAnimator rotationAnimator;
    private MusicViewModel viewModel;
    
    private MusicPlayerManager playerManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_player);

        playerManager = MusicPlayerManager.getInstance();
        viewModel = new ViewModelProvider(this).get(MusicViewModel.class);

        // Check if launched with a new song
        Song newSong = (Song) getIntent().getSerializableExtra("SONG");
        List<Song> newSongList = (List<Song>) getIntent().getSerializableExtra("SONG_LIST");
        int newPosition = getIntent().getIntExtra("POSITION", 0);

        if (newSong != null && newSongList != null) {
            // Only play if it's a new song or not currently playing this exact one
            if (playerManager.getCurrentSong() == null || playerManager.getCurrentSong().getId() != newSong.getId()) {
                playerManager.playSong(newSongList, newPosition);
            }
        }

        initViews();
        setupRotationAnimation();
        setupListeners();
        updateUI();
    }

    private void initViews() {
        ivPlayerImage = findViewById(R.id.iv_player_image);
        tvTitle = findViewById(R.id.tv_player_title);
        tvArtist = findViewById(R.id.tv_player_artist);
        tvCurrentTime = findViewById(R.id.tv_current_time);
        tvTotalTime = findViewById(R.id.tv_total_time);
        seekBar = findViewById(R.id.seek_bar);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnPrev = findViewById(R.id.btn_prev);
        btnNext = findViewById(R.id.btn_next);
        btnFavorite = findViewById(R.id.btn_favorite_player);
        btnBack = findViewById(R.id.btn_back);
        btnShuffle = findViewById(R.id.btn_shuffle);
        btnRepeat = findViewById(R.id.btn_repeat);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnPlayPause.setOnClickListener(v -> {
            if (playerManager.isPlaying()) {
                playerManager.pause();
            } else {
                playerManager.resume();
            }
        });
        btnNext.setOnClickListener(v -> playerManager.playNext());
        btnPrev.setOnClickListener(v -> playerManager.playPrevious());
        
        btnShuffle.setOnClickListener(v -> playerManager.toggleShuffle());
        btnRepeat.setOnClickListener(v -> playerManager.toggleRepeat());

        btnFavorite.setOnClickListener(v -> {
            Song currentSong = playerManager.getCurrentSong();
            if (currentSong != null) {
                currentSong.setFavorite(!currentSong.isFavorite());
                viewModel.updateSong(currentSong);
                updateFavoriteIcon();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    playerManager.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupRotationAnimation() {
        rotationAnimator = ObjectAnimator.ofFloat(ivPlayerImage, "rotation", 0f, 360f);
        rotationAnimator.setDuration(15000);
        rotationAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        rotationAnimator.setInterpolator(new LinearInterpolator());
    }

    private void updateUI() {
        Song currentSong = playerManager.getCurrentSong();
        if (currentSong == null) return;
        
        tvTitle.setText(currentSong.getTitle());
        tvArtist.setText(currentSong.getArtist());
        updateFavoriteIcon();
        Glide.with(this)
                .load(currentSong.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(ivPlayerImage);

        btnShuffle.setColorFilter(playerManager.isShuffle() ? 
                getResources().getColor(R.color.accent_primary) : getResources().getColor(R.color.text_secondary));
        btnRepeat.setColorFilter(playerManager.isRepeat() ? 
                getResources().getColor(R.color.accent_primary) : getResources().getColor(R.color.text_secondary));

        if (playerManager.isPlaying()) {
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            if (rotationAnimator.isPaused()) {
                rotationAnimator.resume();
            } else if (!rotationAnimator.isRunning()) {
                rotationAnimator.start();
            }
        } else {
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            if (rotationAnimator.isRunning()) {
                rotationAnimator.pause();
            }
        }
    }

    private void updateFavoriteIcon() {
        Song currentSong = playerManager.getCurrentSong();
        if (currentSong == null) return;
        btnFavorite.setImageResource(currentSong.isFavorite() ? 
                android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        if (currentSong.isFavorite()) {
            btnFavorite.setColorFilter(getResources().getColor(R.color.accent_primary));
        } else {
            btnFavorite.setColorFilter(getResources().getColor(R.color.white));
        }
    }

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    private final MusicPlayerManager.PlayerStateListener playerStateListener = new MusicPlayerManager.PlayerStateListener() {
        @Override
        public void onStateChanged() {
            updateUI();
        }

        @Override
        public void onProgressChanged(int progress, int duration) {
            seekBar.setMax(duration);
            seekBar.setProgress(progress);
            tvCurrentTime.setText(formatTime(progress));
            tvTotalTime.setText(formatTime(duration));
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        playerManager.addListener(playerStateListener);
        updateUI();
    }

    @Override
    protected void onPause() {
        super.onPause();
        playerManager.removeListener(playerStateListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (rotationAnimator != null) {
            rotationAnimator.cancel();
        }
    }
}