package com.example.music.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.music.R;
import com.example.music.model.Mood;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

    private List<Mood> moods;
    private OnMoodClickListener listener;

    public interface OnMoodClickListener {
        void onMoodClick(Mood mood);
    }

    public MoodAdapter(List<Mood> moods, OnMoodClickListener listener) {
        this.moods = moods;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        Mood mood = moods.get(position);
        holder.name.setText(mood.getName());
        holder.icon.setImageResource(mood.getIconResId());
        holder.card.setCardBackgroundColor(mood.getColor());
        holder.itemView.setOnClickListener(v -> listener.onMoodClick(mood));
    }

    @Override
    public int getItemCount() {
        return moods.size();
    }

    static class MoodViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        ImageView icon;
        MaterialCardView card;

        public MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.mood_name);
            icon = itemView.findViewById(R.id.mood_icon);
            card = itemView.findViewById(R.id.card_mood);
        }
    }
}