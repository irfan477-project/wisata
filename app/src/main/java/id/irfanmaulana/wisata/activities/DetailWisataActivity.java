package id.irfanmaulana.wisata.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.helpers.AccessibilityHelper;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.Wisata;

import java.text.NumberFormat;
import java.util.Locale;

public class DetailWisataActivity extends AppCompatActivity {

    public static final String EXTRA_WISATA = "extra_wisata";

    private ImageView imgDetail;
    private TextView tvNama, tvKategori, tvLokasi, tvRating, tvDeskripsi, tvJam, tvHarga, tvFasilitas;
    private FloatingActionButton fabFav, fabShare;
    private MaterialButton btnTtsRead, btnMaps, btnTelepon, btnWebsite;

    private Wisata wisata;
    private FirebaseHelper firebaseHelper;
    private AccessibilityHelper accessibilityHelper;
    private boolean isFavorite = false;
    private boolean isSpeaking = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Parse Extra
        wisata = (Wisata) getIntent().getSerializableExtra(EXTRA_WISATA);
        if (wisata == null) {
            Toast.makeText(this, "Data destinasi wisata tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        firebaseHelper = FirebaseHelper.getInstance(this);
        accessibilityHelper = AccessibilityHelper.getInstance(this);

        // Bind views
        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(wisata.getNama());
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        imgDetail = findViewById(R.id.img_detail);
        tvNama = findViewById(R.id.tv_detail_nama);
        tvKategori = findViewById(R.id.tv_detail_kategori);
        tvLokasi = findViewById(R.id.tv_detail_lokasi);
        tvRating = findViewById(R.id.tv_detail_rating);
        tvDeskripsi = findViewById(R.id.tv_detail_deskripsi);
        tvJam = findViewById(R.id.tv_detail_jam);
        tvHarga = findViewById(R.id.tv_detail_harga);
        tvFasilitas = findViewById(R.id.tv_detail_fasilitas);

        fabFav = findViewById(R.id.fab_favorite);
        fabShare = findViewById(R.id.fab_share);

        btnTtsRead = findViewById(R.id.btn_tts_read);
        btnMaps = findViewById(R.id.btn_action_maps);
        btnTelepon = findViewById(R.id.btn_action_telepon);
        btnWebsite = findViewById(R.id.btn_action_website);

        // Bind data values
        bindData();

        // Setup accessibility scaling
        applyAccessibilitySettings();
    }

    private void bindData() {
        tvNama.setText(wisata.getNama());
        tvKategori.setText(wisata.getKategori().toUpperCase());
        tvLokasi.setText("📍 " + wisata.getLokasi());
        tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", wisata.getRating()));
        tvDeskripsi.setText(wisata.getDeskripsi());
        tvJam.setText(wisata.getJamBuka());

        // Format ticket price
        if (wisata.getHargaTiket() == 0) {
            tvHarga.setText("Gratis");
        } else {
            NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
            tvHarga.setText("Rp " + formatter.format(wisata.getHargaTiket()) + " / orang");
        }

        tvFasilitas.setText(wisata.getFasilitas());

        // Load Header Image
        Glide.with(this)
                .load(wisata.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(imgDetail);

        // Load Favorite Status
        checkFavoriteStatus();

        // Button Click Listeners
        fabFav.setOnClickListener(v -> toggleFavorite());
        fabShare.setOnClickListener(v -> shareWisata());
        btnTtsRead.setOnClickListener(v -> toggleTtsReading());
        btnMaps.setOnClickListener(v -> openInGoogleMaps());
        btnTelepon.setOnClickListener(v -> callOfficialNumber());
        btnWebsite.setOnClickListener(v -> openOfficialWebsite());
    }

    private void applyAccessibilitySettings() {
        // Dynamic Typography Scaling
        accessibilityHelper.applyTextSize(tvNama, 26f);
        accessibilityHelper.applyTextSize(tvDeskripsi, 15f);
        accessibilityHelper.applyTextSize(tvLokasi, 15f);
        accessibilityHelper.applyTextSize(tvJam, 14f);
        accessibilityHelper.applyTextSize(tvHarga, 14f);
        accessibilityHelper.applyTextSize(tvFasilitas, 14f);

        // Accessibility Content Descriptions for TalkBack support
        imgDetail.setContentDescription("Foto Keindahan dari " + wisata.getNama());
        fabFav.setContentDescription("Sukai dan simpan destinasi " + wisata.getNama() + " ke daftar favorit Anda");
        fabShare.setContentDescription("Bagikan informasi pariwisata " + wisata.getNama() + " ke teman-teman");
        btnTtsRead.setContentDescription("Membacakan seluruh cerita dan deskripsi " + wisata.getNama() + " menggunakan suara");
        btnMaps.setContentDescription("Buka navigasi Google Maps untuk melihat lokasi rute perjalanan " + wisata.getNama());
    }

    private void checkFavoriteStatus() {
        firebaseHelper.getFavoriteWisataIds(list -> {
            isFavorite = list.contains(wisata.getId());
            updateFavoriteFabIcon();
        });
    }

    private void updateFavoriteFabIcon() {
        if (isFavorite) {
            fabFav.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            fabFav.setImageResource(android.R.drawable.btn_star_big_off);
        }
    }

    private void toggleFavorite() {
        firebaseHelper.toggleFavorite(wisata.getId(), (success, message) -> {
            if (success) {
                isFavorite = !isFavorite;
                updateFavoriteFabIcon();
                Toast.makeText(DetailWisataActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void shareWisata() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        String shareBody = "Ayo kunjungi " + wisata.getNama() + " di " + wisata.getLokasi() + 
                           "!\n\nInformasi Lengkap:\nRating: ★ " + wisata.getRating() + 
                           "\nHarga Tiket: " + tvHarga.getText().toString() + 
                           "\nJam Buka: " + wisata.getJamBuka() + 
                           "\nWebsite Resmi: " + wisata.getWebsite() + 
                           "\n\nBagikan keseruan Anda menggunakan ExploreID!";
        intent.putExtra(Intent.EXTRA_SUBJECT, "Rekomendasi Wisata: " + wisata.getNama());
        intent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(intent, "Bagikan Destinasi"));
    }

    private void toggleTtsReading() {
        if (isSpeaking) {
            accessibilityHelper.stopSpeaking();
            btnTtsRead.setText(R.string.tts_read);
            btnTtsRead.setIconResource(android.R.drawable.ic_btn_speak_now);
            Toast.makeText(this, R.string.tts_stopped, Toast.LENGTH_SHORT).show();
            isSpeaking = false;
        } else {
            String fullTextToSpeak = wisata.getNama() + " kearifan lokal kategori " + wisata.getKategori() + 
                                     ". Terletak di " + wisata.getLokasi() + ". " + wisata.getDeskripsi() + 
                                     ". Fasilitas penunjang: " + wisata.getFasilitas() + 
                                     ". Jam Buka: " + wisata.getJamBuka() + ".";
            accessibilityHelper.speak(fullTextToSpeak);
            btnTtsRead.setText("Hentikan Pembacaan (TTS)");
            btnTtsRead.setIconResource(android.R.drawable.ic_media_pause);
            Toast.makeText(this, R.string.tts_speaking, Toast.LENGTH_SHORT).show();
            isSpeaking = true;
        }
    }

    private void openInGoogleMaps() {
        // Google Maps intent query
        Uri gmmIntentUri = Uri.parse("geo:" + wisata.getLatitude() + "," + wisata.getLongitude() + 
                                     "?q=" + Uri.encode(wisata.getNama()));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Fallback: Web browser maps
            Uri mapWebUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + 
                                      wisata.getLatitude() + "," + wisata.getLongitude());
            Intent webMapIntent = new Intent(Intent.ACTION_VIEW, mapWebUri);
            startActivity(webMapIntent);
        }
    }

    private void callOfficialNumber() {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + wisata.getTelepon()));
        startActivity(intent);
    }

    private void openOfficialWebsite() {
        Intent intent = new Intent(this, WebViewActivity.class);
        intent.putExtra(WebViewActivity.EXTRA_URL, wisata.getWebsite());
        startActivity(intent);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isSpeaking) {
            accessibilityHelper.stopSpeaking();
            isSpeaking = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Do not shut down TTS globally as it is a shared singleton in AccessibilityHelper
    }
}
