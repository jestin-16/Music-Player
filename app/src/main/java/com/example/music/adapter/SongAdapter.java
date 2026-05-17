package com.example.music.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.music.R;
import com.example.music.model.Song;

import java.util.ArrayList;
import java.util.List;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private List<Song> songs;
    private final OnSongClickListener listener;
    private final boolean isHorizontal;

    public interface OnSongClickListener {
        void onSongClick(List<Song> songList, int position);
        void onFavoriteClick(Song song);
        void onLongClick(Song song);
    }

    public SongAdapter(List<Song> songs, OnSongClickListener listener, boolean isHorizontal) {
        this.songs = songs;
        this.listener = listener;
        this.isHorizontal = isHorizontal;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isHorizontal ? R.layout.item_song_grid : R.layout.item_song;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        Song song = songs.get(position);
        holder.tvTitle.setText(song.getTitle());
        holder.tvArtist.setText(song.getArtist());
        
        Glide.with(holder.itemView.getContext())
                .load(song.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(holder.ivSongImage);

        if (holder.ivFavorite != null) {
            holder.ivFavorite.setImageResource(song.isFavorite() ? 
                    android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            holder.ivFavorite.setOnClickListener(v -> listener.onFavoriteClick(song));
        }

        holder.itemView.setOnClickListener(v -> listener.onSongClick(songs, position));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(song);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return songs != null ? songs.size() : 0;
    }

    public void setSongs(List<Song> songs) {
        this.songs = songs;
        notifyDataSetChanged();
    }

    static class SongViewHolder extends RecyclerView.ViewHolder {
        ImageView ivSongImage, ivFavorite;
        TextView tvTitle, tvArtist;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            ivSongImage = itemView.findViewById(R.id.iv_song_image);
            ivFavorite = itemView.findViewById(R.id.iv_favorite);
            tvTitle = itemView.findViewById(R.id.tv_song_title);
            tvArtist = itemView.findViewById(R.id.tv_song_artist);
        }
    }
}