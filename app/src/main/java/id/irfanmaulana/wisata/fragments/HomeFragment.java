package id.irfanmaulana.wisata.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.activities.DashboardActivity;
import id.irfanmaulana.wisata.activities.DetailWisataActivity;
import id.irfanmaulana.wisata.adapters.WisataAdapter;
import id.irfanmaulana.wisata.helpers.AccessibilityHelper;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.Wisata;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment implements WisataAdapter.OnItemClickListener {

    private static final int PERMISSION_RECORD_AUDIO = 101;

    private TextInputEditText etSearch;
    private MaterialCardView btnVoiceSearch;
    private LinearLayout catPantai, catGunung, catMuseum, catTaman, catAirTerjun, catCamping;
    private RecyclerView rvPopuler;
    private WisataAdapter wisataAdapter;
    private FirebaseHelper firebaseHelper;
    private AccessibilityHelper accessibilityHelper;
    private final List<Wisata> wisataList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        firebaseHelper = FirebaseHelper.getInstance(requireContext());
        accessibilityHelper = AccessibilityHelper.getInstance(requireContext());

        // Bind views
        etSearch = view.findViewById(R.id.et_search_home);
        btnVoiceSearch = view.findViewById(R.id.btn_voice_search);
        catPantai = view.findViewById(R.id.cat_pantai);
        catGunung = view.findViewById(R.id.cat_gunung);
        catMuseum = view.findViewById(R.id.cat_museum);
        catTaman = view.findViewById(R.id.cat_taman);
        catAirTerjun = view.findViewById(R.id.cat_air_terjun);
        catCamping = view.findViewById(R.id.cat_camping);
        rvPopuler = view.findViewById(R.id.rv_populer_home);

        // Setup Recycler Popular
        rvPopuler.setLayoutManager(new LinearLayoutManager(getContext()));
        wisataAdapter = new WisataAdapter(wisataList, this);
        rvPopuler.setAdapter(wisataAdapter);

        // Fetch data
        loadData();

        // Setup Dynamic User Greeting
        TextView tvGreeting = view.findViewById(R.id.tv_greeting_home);
        TextView tvUsername = view.findViewById(R.id.tv_username_home);
        id.irfanmaulana.wisata.models.User currentUser = firebaseHelper.getCurrentLocalUser();
        if (currentUser != null && currentUser.getNama() != null && !currentUser.getNama().isEmpty()) {
            tvUsername.setText(currentUser.getNama());
        }
        int hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String greetingText;
        if (hour >= 4 && hour < 11) {
            greetingText = "Selamat Pagi, ";
        } else if (hour >= 11 && hour < 15) {
            greetingText = "Selamat Siang, ";
        } else if (hour >= 15 && hour < 18) {
            greetingText = "Selamat Sore, ";
        } else {
            greetingText = "Selamat Malam, ";
        }
        tvGreeting.setText(greetingText);

        // Search text watcher
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                wisataAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Voice Search Action Click
        btnVoiceSearch.setOnClickListener(v -> checkVoiceSearchPermission());

        // Category Filter Redirect Clicks
        setupCategoryClicks();

        // Setup See All & Notification Button Clicks
        View btnSeeAllKategori = view.findViewById(R.id.btn_see_all_kategori);
        if (btnSeeAllKategori != null) {
            btnSeeAllKategori.setOnClickListener(v -> redirectToKatalogWithFilter("Semua"));
        }

        View btnSeeAllPopuler = view.findViewById(R.id.btn_see_all_populer);
        if (btnSeeAllPopuler != null) {
            btnSeeAllPopuler.setOnClickListener(v -> redirectToKatalogWithFilter("Semua"));
        }

        View btnNotification = view.findViewById(R.id.btn_notification);
        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Belum ada notifikasi baru untuk Anda.", Toast.LENGTH_SHORT).show();
            });
        }

        return view;
    }

    private void loadData() {
        firebaseHelper.getWisataList(list -> {
            wisataList.clear();
            wisataList.addAll(list);
            wisataAdapter.updateList(list);
        });
    }

    private void setupCategoryClicks() {
        catPantai.setOnClickListener(v -> redirectToKatalogWithFilter("Pantai"));
        catGunung.setOnClickListener(v -> redirectToKatalogWithFilter("Gunung"));
        catMuseum.setOnClickListener(v -> redirectToKatalogWithFilter("Museum"));
        catTaman.setOnClickListener(v -> redirectToKatalogWithFilter("Taman"));
        catAirTerjun.setOnClickListener(v -> redirectToKatalogWithFilter("Air Terjun"));
        catCamping.setOnClickListener(v -> redirectToKatalogWithFilter("Camping"));
    }

    private void redirectToKatalogWithFilter(String category) {
        if (getActivity() instanceof DashboardActivity) {
            DashboardActivity mainActivity = (DashboardActivity) getActivity();
            // Switch navigation tab to Katalog (Katalog tab is index 1 or using menu id)
            mainActivity.selectTab(R.id.menu_katalog);
            
            // Send argument or filter trigger to the Katalog Fragment
            KatalogFragment katalogFragment = new KatalogFragment();
            Bundle bundle = new Bundle();
            bundle.putString(KatalogFragment.ARG_CATEGORY, category);
            katalogFragment.setArguments(bundle);
            
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, katalogFragment)
                    .commit();
        }
    }

    private void checkVoiceSearchPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_RECORD_AUDIO);
        } else {
            triggerVoiceSearch();
        }
    }

    private void triggerVoiceSearch() {
        accessibilityHelper.startVoiceSearch(getActivity(), new AccessibilityHelper.VoiceSearchListener() {
            @Override
            public void onResults(String query) {
                etSearch.setText(query);
                wisataAdapter.filter(query);
                Toast.makeText(getContext(), "Mencari: " + query, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String errorMsg) {
                Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                triggerVoiceSearch();
            } else {
                Toast.makeText(getContext(), "Izin rekaman audio diperlukan untuk fitur pencarian suara", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onItemClick(Wisata wisata) {
        Intent intent = new Intent(getContext(), DetailWisataActivity.class);
        intent.putExtra(DetailWisataActivity.EXTRA_WISATA, wisata);
        startActivity(intent);
    }
}
