package id.irfanmaulana.wisata.models;

import java.io.Serializable;

public class Favorit implements Serializable {
    private String id;
    private String userId;
    private String wisataId;

    // Empty constructor for Firebase
    public Favorit() {}

    public Favorit(String id, String userId, String wisataId) {
        this.id = id;
        this.userId = userId;
        this.wisataId = wisataId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getWisataId() { return wisataId; }
    public void setWisataId(String wisataId) { this.wisataId = wisataId; }
}
