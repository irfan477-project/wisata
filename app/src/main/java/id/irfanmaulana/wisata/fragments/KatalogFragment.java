package id.irfanmaulana.wisata.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.activities.DetailWisataActivity;
import id.irfanmaulana.wisata.adapters.WisataAdapter;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.Wisata;

import java.util.ArrayList;
import java.util.List;

public class KatalogFragment extends Fragment implements WisataAdapter.OnItemClickListener {

    public static final String ARG_CATEGORY = "arg_category";

    private MaterialCardView chipAll, chipPantai, chipGunung, chipMuseum, chipTaman, chipAirTerjun, chipCamping;
    private TextView tvAll, tvPantai, tvGunung, tvMuseum, tvTaman, tvAirTerjun, tvCamping;
    private RecyclerView rvCatalog;
    
    private WisataAdapter wisataAdapter;
    private FirebaseHelper firebaseHelper;
    private final List<Wisata> catalogList = new ArrayList<>();
    private String selectedCategory = "Semua";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_katalog, container, false);

        firebaseHelper = FirebaseHelper.getInstance(requireContext());

        // Bind views
        chipAll = view.findViewById(R.id.chip_all);
        chipPantai = view.findViewById(R.id.chip_pantai);
        chipGunung = view.findViewById(R.id.chip_gunung);
        chipMuseum = view.findViewById(R.id.chip_museum);
        chipTaman = view.findViewById(R.id.chip_taman);
        chipAirTerjun = view.findViewById(R.id.chip_air_terjun);
        chipCamping = view.findViewById(R.id.chip_camping);

        tvAll = view.findViewById(R.id.tv_all);
        tvPantai = view.findViewById(R.id.tv_pantai);
        tvGunung = view.findViewById(R.id.tv_gunung);
        tvMuseum = view.findViewById(R.id.tv_museum);
        tvTaman = view.findViewById(R.id.tv_taman);
        tvAirTerjun = view.findViewById(R.id.tv_air_terjun);
        tvCamping = view.findViewById(R.id.tv_camping);

        rvCatalog = view.findViewById(R.id.rv_catalog);

        // Setup Recycler
        rvCatalog.setLayoutManager(new LinearLayoutManager(getContext()));
        wisataAdapter = new WisataAdapter(catalogList, this);
        rvCatalog.setAdapter(wisataAdapter);

        // Load Arguments for Category filter redirection from Home
        if (getArguments() != null) {
            selectedCategory = getArguments().getString(ARG_CATEGORY, "Semua");
        }

        // Fetch data
        loadCatalogData();

        // Register chip listeners
        setupChipListeners();

        return view;
    }

    private void loadCatalogData() {
        firebaseHelper.getWisataList(list -> {
            catalogList.clear();
            catalogList.addAll(list);
            wisataAdapter.updateList(list);
            
            // Filter by selected category (e.g. if redirected from home)
            selectChip(selectedCategory);
        });
    }

    private void setupChipListeners() {
        chipAll.setOnClickListener(v -> selectChip("Semua"));
        chipPantai.setOnClickListener(v -> selectChip("Pantai"));
        chipGunung.setOnClickListener(v -> selectChip("Gunung"));
        chipMuseum.setOnClickListener(v -> selectChip("Museum"));
        chipTaman.setOnClickListener(v -> selectChip("Taman"));
        chipAirTerjun.setOnClickListener(v -> selectChip("Air Terjun"));
        chipCamping.setOnClickListener(v -> selectChip("Camping"));
    }

    private void selectChip(String category) {
        selectedCategory = category;

        // Reset all chips backgrounds
        resetChipStyle(chipAll, tvAll);
        resetChipStyle(chipPantai, tvPantai);
        resetChipStyle(chipGunung, tvGunung);
        resetChipStyle(chipMuseum, tvMuseum);
        resetChipStyle(chipTaman, tvTaman);
        resetChipStyle(chipAirTerjun, tvAirTerjun);
        resetChipStyle(chipCamping, tvCamping);

        // Set selected styles
        if (category.equalsIgnoreCase("Semua")) {
            setSelectedStyle(chipAll, tvAll);
        } else if (category.equalsIgnoreCase("Pantai")) {
            setSelectedStyle(chipPantai, tvPantai);
        } else if (category.equalsIgnoreCase("Gunung")) {
            setSelectedStyle(chipGunung, tvGunung);
        } else if (category.equalsIgnoreCase("Museum")) {
            setSelectedStyle(chipMuseum, tvMuseum);
        } else if (category.equalsIgnoreCase("Taman")) {
            setSelectedStyle(chipTaman, tvTaman);
        } else if (category.equalsIgnoreCase("Air Terjun")) {
            setSelectedStyle(chipAirTerjun, tvAirTerjun);
        } else if (category.equalsIgnoreCase("Camping")) {
            setSelectedStyle(chipCamping, tvCamping);
        }

        // Filter Recycler List
        wisataAdapter.filterByCategory(category);
    }

    private void resetChipStyle(MaterialCardView card, TextView text) {
        card.setCardBackgroundColor(ContextCompat.getColorStateList(requireContext(), R.color.white));
        card.setStrokeWidth(1);
        text.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_background));
        text.setTypeface(android.graphics.Typeface.DEFAULT);
    }

    private void setSelectedStyle(MaterialCardView card, TextView text) {
        card.setCardBackgroundColor(ContextCompat.getColorStateList(requireContext(), R.color.primary));
        card.setStrokeWidth(0);
        text.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    }

    @Override
    public void onItemClick(Wisata wisata) {
        Intent intent = new Intent(getContext(), DetailWisataActivity.class);
        intent.putExtra(DetailWisataActivity.EXTRA_WISATA, wisata);
        startActivity(intent);
    }
}
