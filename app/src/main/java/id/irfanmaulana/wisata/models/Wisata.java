package id.irfanmaulana.wisata.models;

import java.io.Serializable;
import java.util.List;

public class Wisata implements Serializable {
    private String id;
    private String nama;
    private String lokasi;
    private String kategori; // Pantai, Gunung, Museum, Taman
    private String deskripsi;
    private double rating;
    private int hargaTiket;
    private String jamBuka;
    private String fasilitas;
    private String website;
    private String telepon;
    private String imageUrl;
    private double latitude;
    private double longitude;

    // Empty constructor for Firebase
    public Wisata() {}

    public Wisata(String id, String nama, String lokasi, String kategori, String deskripsi, 
                  double rating, int hargaTiket, String jamBuka, String fasilitas, 
                  String website, String telepon, String imageUrl, double latitude, double longitude) {
        this.id = id;
        this.nama = nama;
        this.lokasi = lokasi;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.rating = rating;
        this.hargaTiket = hargaTiket;
        this.jamBuka = jamBuka;
        this.fasilitas = fasilitas;
        this.website = website;
        this.telepon = telepon;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(int hargaTiket) { this.hargaTiket = hargaTiket; }

    public String getJamBuka() { return jamBuka; }
    public void setJamBuka(String jamBuka) { this.jamBuka = jamBuka; }

    public String getFasilitas() { return fasilitas; }
    public void setFasilitas(String fasilitas) { this.fasilitas = fasilitas; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getTelepon() { return telepon; }
    public void setTelepon(String telepon) { this.telepon = telepon; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
