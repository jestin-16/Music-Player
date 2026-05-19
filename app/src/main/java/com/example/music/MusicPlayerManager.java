package com.example.music;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import com.example.music.model.Song;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MusicPlayerManager {
    private static MusicPlayerManager instance;
    
    private MediaPlayer mediaPlayer;
    private Song currentSong;
    private List<Song> songList;
    private int currentPosition = -1;
    private boolean isPrepared = false;
    private boolean isShuffle = false;
    private boolean isRepeat = false;
    
    private List<PlayerStateListener> listeners = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public interface PlayerStateListener {
        void onStateChanged();
        void onProgressChanged(int progress, int duration);
    }

    private MusicPlayerManager() {
        songList = new ArrayList<>();
    }

    public static synchronized MusicPlayerManager getInstance() {
        if (instance == null) {
            instance = new MusicPlayerManager();
        }
        return instance;
    }

    public void addListener(PlayerStateListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(PlayerStateListener listener) {
        listeners.remove(listener);
    }

    private void notifyStateChanged() {
        for (PlayerStateListener listener : listeners) {
            listener.onStateChanged();
        }
    }

    public void playSong(List<Song> songs, int position) {
        this.songList = songs;
        this.currentPosition = position;
        this.currentSong = songs.get(position);
        
        setupPlayer();
    }

    private void setupPlayer() {
        if (currentSong == null || currentSong.getAudioUrl() == null) {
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
                mediaPlayer.setLooping(isRepeat);
                resume();
                notifyStateChanged();
            });
            mediaPlayer.setOnCompletionListener(mp -> {
                if (!isRepeat) {
                    playNext();
                }
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                isPrepared = false;
                notifyStateChanged();
                return false;
            });
            
            notifyStateChanged();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void playNext() {
        if (songList == null || songList.isEmpty()) return;
        if (isShuffle) {
            currentPosition = (int) (Math.random() * songList.size());
        } else {
            currentPosition = (currentPosition + 1) % songList.size();
        }
        currentSong = songList.get(currentPosition);
        setupPlayer();
    }

    public void playPrevious() {
        if (songList == null || songList.isEmpty()) return;
        currentPosition = (currentPosition - 1 + songList.size()) % songList.size();
        currentSong = songList.get(currentPosition);
        setupPlayer();
    }

    public void pause() {
        if (mediaPlayer != null && isPrepared && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            notifyStateChanged();
        }
    }

    public void resume() {
        if (mediaPlayer != null && isPrepared && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            handler.post(updateProgressTask);
            notifyStateChanged();
        }
    }

    public void seekTo(int progress) {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.seekTo(progress);
        }
    }

    private final Runnable updateProgressTask = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPrepared && mediaPlayer.isPlaying()) {
                int currentPos = mediaPlayer.getCurrentPosition();
                int duration = mediaPlayer.getDuration();
                for (PlayerStateListener listener : listeners) {
                    listener.onProgressChanged(currentPos, duration);
                }
                handler.postDelayed(this, 1000);
            }
        }
    };

    public boolean isPlaying() {
        return mediaPlayer != null && isPrepared && mediaPlayer.isPlaying();
    }

    public boolean isPrepared() {
        return isPrepared;
    }

    public Song getCurrentSong() {
        return currentSong;
    }

    public List<Song> getSongList() {
        return songList;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public boolean isShuffle() { return isShuffle; }
    public void toggleShuffle() { this.isShuffle = !this.isShuffle; notifyStateChanged(); }

    public boolean isRepeat() { return isRepeat; }
    public void toggleRepeat() { 
        this.isRepeat = !this.isRepeat; 
        if (mediaPlayer != null) mediaPlayer.setLooping(isRepeat);
        notifyStateChanged(); 
    }
}
