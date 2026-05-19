package com.example.music.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.music.model.Song;

import java.util.List;

@Dao
public interface SongDao {
    @Query("SELECT * FROM songs WHERE mood = :mood")
    LiveData<List<Song>> getSongsByMood(String mood);

    @Query("SELECT * FROM songs WHERE isFavorite = 1")
    LiveData<List<Song>> getFavoriteSongs();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSongs(List<Song> songs);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSong(Song song);

    @Update
    void updateSong(Song song);

    @Delete
    void deleteSong(Song song);

    @Query("DELETE FROM songs WHERE id = :songId")
    void deleteSongById(long songId);

    @Query("DELETE FROM songs")
    void deleteAllSongs();
}