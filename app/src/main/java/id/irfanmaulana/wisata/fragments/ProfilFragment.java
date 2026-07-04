package id.irfanmaulana.wisata.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.activities.CompassActivity;
import id.irfanmaulana.wisata.activities.LoginActivity;
import id.irfanmaulana.wisata.activities.WebViewActivity;
import id.irfanmaulana.wisata.helpers.AccessibilityHelper;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;
import id.irfanmaulana.wisata.models.User;

import java.text.NumberFormat;
import java.util.Locale;

public class ProfilFragment extends Fragment {

    private TextView tvName, tvEmail;
    private MaterialButton btnLogout;
    private MaterialSwitch switchDarkMode, switchHighContrast;
    private MaterialButtonToggleGroup toggleFontSize;
    private MaterialButton btnFontNormal, btnFontLarge, btnFontExtra;
    private MaterialCardView cardCompass, cardBudget, cardWebView;

    private FirebaseHelper firebaseHelper;
    private AccessibilityHelper accessibilityHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profil, container, false);

        firebaseHelper = FirebaseHelper.getInstance(requireContext());
        accessibilityHelper = AccessibilityHelper.getInstance(requireContext());

        // Bind views
        tvName = view.findViewById(R.id.tv_profile_name);
        tvEmail = view.findViewById(R.id.tv_profile_email);
        btnLogout = view.findViewById(R.id.btn_logout);

        switchDarkMode = view.findViewById(R.id.switch_dark_mode);
        switchHighContrast = view.findViewById(R.id.switch_high_contrast);
        toggleFontSize = view.findViewById(R.id.toggle_font_size);
        btnFontNormal = view.findViewById(R.id.btn_font_normal);
        btnFontLarge = view.findViewById(R.id.btn_font_large);
        btnFontExtra = view.findViewById(R.id.btn_font_extra);

        cardCompass = view.findViewById(R.id.card_tool_compass);
        cardBudget = view.findViewById(R.id.card_tool_budget);
        cardWebView = view.findViewById(R.id.card_tool_webview);

        // Bind profile details
        loadUserProfile();

        // Bind accessibility states
        loadAccessibilityStates();

        // Listeners for accessibility switches
        setupAccessibilityListeners();

        // Listeners for tools
        setupToolListeners();

        return view;
    }

    private void loadUserProfile() {
        User currentUser = firebaseHelper.getCurrentLocalUser();
        if (currentUser != null) {
            tvName.setText(currentUser.getNama());
            tvEmail.setText(currentUser.getEmail());
        } else {
            tvName.setText("Pengunjung ExploreID");
            tvEmail.setText("offline_user@exploreid.com");
        }

        btnLogout.setOnClickListener(v -> {
            firebaseHelper.logout();
            Toast.makeText(getContext(), "Berhasil keluar akun", Toast.LENGTH_SHORT).show();

            // Redirect back to Login and clear tasks
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadAccessibilityStates() {
        // Dark Mode switch
        switchDarkMode.setChecked(accessibilityHelper.isDarkMode());

        // High Contrast switch
        switchHighContrast.setChecked(accessibilityHelper.isHighContrast());

        // Font size scale checked button
        int sizeScale = accessibilityHelper.getFontSizeScale();
        if (sizeScale == 0) {
            toggleFontSize.check(R.id.btn_font_normal);
        } else if (sizeScale == 1) {
            toggleFontSize.check(R.id.btn_font_large);
        } else if (sizeScale == 2) {
            toggleFontSize.check(R.id.btn_font_extra);
        }
    }

    private void setupAccessibilityListeners() {
        // Dark Mode action toggle
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            accessibilityHelper.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            Toast.makeText(getContext(), "Mode Gelap " + (isChecked ? "Aktif" : "Non-aktif"), Toast.LENGTH_SHORT).show();
        });

        // High Contrast action toggle
        switchHighContrast.setOnCheckedChangeListener((buttonView, isChecked) -> {
            accessibilityHelper.setHighContrast(isChecked);
            Toast.makeText(getContext(), "Kontras Tinggi " + (isChecked ? "Aktif" : "Non-aktif"), Toast.LENGTH_SHORT).show();
        });

        // Font size changes toggle group
        toggleFontSize.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                int scaleValue = 0;
                if (checkedId == R.id.btn_font_normal) {
                    scaleValue = 0;
                } else if (checkedId == R.id.btn_font_large) {
                    scaleValue = 1;
                } else if (checkedId == R.id.btn_font_extra) {
                    scaleValue = 2;
                }
                accessibilityHelper.setFontSizeScale(scaleValue);
                Toast.makeText(getContext(), "Skala ukuran teks diperbarui", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupToolListeners() {
        // Digital Compass Card Click
        cardCompass.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), CompassActivity.class);
            startActivity(intent);
        });

        // Budget Calculator Card Click
        cardBudget.setOnClickListener(v -> showBudgetCalculatorDialog());

        // WebView Card Click
        cardWebView.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), WebViewActivity.class);
            // Link to the official Indonesia travel website
            intent.putExtra(WebViewActivity.EXTRA_URL, "https://www.indonesia.travel");
            startActivity(intent);
        });
    }

    private void showBudgetCalculatorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_calculator, null);
        builder.setView(dialogView);

        TextInputEditText etTransport = dialogView.findViewById(R.id.et_calc_transport);
        TextInputEditText etHotel = dialogView.findViewById(R.id.et_calc_hotel);
        TextInputEditText etMakan = dialogView.findViewById(R.id.et_calc_makan);
        TextInputEditText etTiket = dialogView.findViewById(R.id.et_calc_tiket);
        TextInputEditText etLain = dialogView.findViewById(R.id.et_calc_lain);
        TextView tvTotal = dialogView.findViewById(R.id.tv_calc_total);

        MaterialButton btnClose = dialogView.findViewById(R.id.btn_calc_close);
        MaterialButton btnCalculate = dialogView.findViewById(R.id.btn_calc_calculate);

        AlertDialog dialog = builder.create();

        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnCalculate.setOnClickListener(v -> {
            // Read values or default to 0 if empty
            long transport = parseLongOrDefault(etTransport.getText().toString());
            long hotel = parseLongOrDefault(etHotel.getText().toString());
            long makan = parseLongOrDefault(etMakan.getText().toString());
            long tiket = parseLongOrDefault(etTiket.getText().toString());
            long lain = parseLongOrDefault(etLain.getText().toString());

            // Compute total budget
            long totalBudget = transport + hotel + makan + tiket + lain;

            // Format output to IDR
            NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
            tvTotal.setText("Total Budget: Rp " + formatter.format(totalBudget));
        });

        dialog.show();
    }

    private long parseLongOrDefault(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
