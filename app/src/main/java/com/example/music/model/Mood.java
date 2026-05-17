package com.example.music.model;

public class Mood {
    private int id;
    private String name;
    private int iconResId;
    private int color;

    public Mood(int id, String name, int iconResId, int color) {
        this.id = id;
        this.name = name;
        this.iconResId = iconResId;
        this.color = color;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getIconResId() { return iconResId; }
    public int getColor() { return color; }
}