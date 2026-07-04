package id.irfanmaulana.wisata.models;

import java.io.Serializable;

public class User implements Serializable {
    private String id;
    private String nama;
    private String email;
    private String photoUrl;

    // Empty constructor for Firebase
    public User() {}

    public User(String id, String nama, String email, String photoUrl) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.photoUrl = photoUrl;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
