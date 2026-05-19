package com.example.music.api.model;

import com.google.gson.annotations.SerializedName;

public class AudiusTrack {
    @SerializedName("id")
    private String id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("user")
    private AudiusUser user;
    
    @SerializedName("artwork")
    private AudiusArtwork artwork;

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public AudiusUser getUser() {
        return user;
    }

    public AudiusArtwork getArtwork() {
        return artwork;
    }

    public static class AudiusUser {
        @SerializedName("name")
        private String name;

        public String getName() {
            return name;
        }
    }

    public static class AudiusArtwork {
        @SerializedName("480x480")
        private String artworkUrl;

        public String getArtworkUrl() {
            return artworkUrl;
        }
    }
}
