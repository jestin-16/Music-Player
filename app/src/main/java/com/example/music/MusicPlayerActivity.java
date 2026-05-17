package com.example.music;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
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
    private ImageButton btnPrev, btnNext, btnFavorite, btnBack;
    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler();
    private Song currentSong;
    private List<Song> songList;
    private int currentPosition;
    private MusicViewModel viewModel;
    private boolean isPlaying = false;
    private boolean isPrepared = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_player);

        currentSong = (Song) getIntent().getSerializableExtra("SONG");
        songList = (List<Song>) getIntent().getSerializableExtra("SONG_LIST");
        currentPosition = getIntent().getIntExtra("POSITION", 0);

        if (songList == null) {
            songList = new ArrayList<>();
            if (currentSong != null) songList.add(currentSong);
        }

        viewModel = new ViewModelProvider(this).get(MusicViewModel.class);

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

        updateUI();
        setupPlayer();

        btnBack.setOnClickListener(v -> finish());

        btnPlayPause.setOnClickListener(v -> {
            if (!isPrepared) return;
            if (isPlaying) {
                pauseMusic();
            } else {
                playMusic();
            }
        });

        btnNext.setOnClickListener(v -> playNext());
        btnPrev.setOnClickListener(v -> playPrevious());

        btnFavorite.setOnClickListener(v -> {
            if (currentSong != null) {
                currentSong.setFavorite(!currentSong.isFavorite());
                viewModel.updateSong(currentSong);
                updateFavoriteIcon();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null && isPrepared) {
                    mediaPlayer.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(updateSeekBarTask);
            }
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (isPrepared) {
                    handler.post(updateSeekBarTask);
                }
            }
        });
    }

    private void updateUI() {
        if (currentSong == null) return;
        tvTitle.setText(currentSong.getTitle());
        tvArtist.setText(currentSong.getArtist());
        updateFavoriteIcon();
        Glide.with(this)
                .load(currentSong.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(ivPlayerImage);
        
        tvCurrentTime.setText("0:00");
        tvTotalTime.setText("0:30"); // Default for previews
    }

    private void updateFavoriteIcon() {
        if (currentSong == null) return;
        btnFavorite.setImageResource(currentSong.isFavorite() ? 
                android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        if (currentSong.isFavorite()) {
            btnFavorite.setColorFilter(getResources().getColor(R.color.yt_red));
        } else {
            btnFavorite.setColorFilter(getResources().getColor(R.color.white));
        }
    }

    private void setupPlayer() {
        if (currentSong == null || currentSong.getAudioUrl() == null || currentSong.getAudioUrl().isEmpty()) {
            Toast.makeText(this, "Audio URL is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(
                new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
        );

        try {
            isPrepared = false;
            mediaPlayer.setDataSource(currentSong.getAudioUrl());
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                seekBar.setMax(mediaPlayer.getDuration());
                tvTotalTime.setText(formatTime(mediaPlayer.getDuration()));
                playMusic();
            });
            mediaPlayer.setOnCompletionListener(mp -> playNext());
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                isPrepared = false;
                Toast.makeText(this, "Playback Error: " + what, Toast.LENGTH_SHORT).show();
                return false;
            });
        } catch (IOException e) {
            Toast.makeText(this, "Error loading audio", Toast.LENGTH_SHORT).show();
        }
    }

    private void playNext() {
        if (songList == null || songList.isEmpty()) return;
        currentPosition = (currentPosition + 1) % songList.size();
        currentSong = songList.get(currentPosition);
        updateUI();
        setupPlayer();
    }

    private void playPrevious() {
        if (songList == null || songList.isEmpty()) return;
        currentPosition = (currentPosition - 1 + songList.size()) % songList.size();
        currentSong = songList.get(currentPosition);
        updateUI();
        setupPlayer();
    }

    private void playMusic() {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.start();
            isPlaying = true;
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            handler.post(updateSeekBarTask);
        }
    }

    private void pauseMusic() {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.pause();
            isPlaying = false;
            btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            handler.removeCallbacks(updateSeekBarTask);
        }
    }

    private final Runnable updateSeekBarTask = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPrepared && isPlaying) {
                int currentPos = mediaPlayer.getCurrentPosition();
                seekBar.setProgress(currentPos);
                tvCurrentTime.setText(formatTime(currentPos));
                handler.postDelayed(this, 1000);
            }
        }
    };

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Keep playing in background or pause?
        // For standard micro-projects, we often keep it playing until destroy
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isPrepared = false;
        handler.removeCallbacks(updateSeekBarTask);
    }
}