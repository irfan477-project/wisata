package id.irfanmaulana.wisata.models;

import java.io.Serializable;

public class Catatan implements Serializable {
    private String id;
    private String userId;
    private String judul;
    private String isi;
    private String lokasi;
    private String tanggal;

    // Empty constructor for Firebase
    public Catatan() {}

    public Catatan(String id, String userId, String judul, String isi, String lokasi, String tanggal) {
        this.id = id;
        this.userId = userId;
        this.judul = judul;
        this.isi = isi;
        this.lokasi = lokasi;
        this.tanggal = tanggal;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getIsi() { return isi; }
    public void setIsi(String isi) { this.isi = isi; }

    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
}
