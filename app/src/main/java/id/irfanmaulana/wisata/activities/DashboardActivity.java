package id.irfanmaulana.wisata.activities;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.fragments.CatatanFragment;
import id.irfanmaulana.wisata.fragments.HomeFragment;
import id.irfanmaulana.wisata.fragments.KatalogFragment;
import id.irfanmaulana.wisata.fragments.ProfilFragment;

public class DashboardActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private BottomNavigationView bottomNav;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        toolbar = findViewById(R.id.toolbar_dashboard);
        setSupportActionBar(toolbar);

        bottomNav = findViewById(R.id.bottom_navigation);
        fragmentManager = getSupportFragmentManager();

        // Load the Home Fragment by default on launch
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), getString(R.string.title_home));
        }

        // Setup bottom navigation selection listener
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            String title = "";
            int itemId = item.getItemId();

            if (itemId == R.id.menu_home) {
                fragment = new HomeFragment();
                title = getString(R.string.title_home);
            } else if (itemId == R.id.menu_katalog) {
                fragment = new KatalogFragment();
                title = getString(R.string.title_katalog);
            } else if (itemId == R.id.menu_catatan) {
                fragment = new CatatanFragment();
                title = getString(R.string.title_catatan);
            } else if (itemId == R.id.menu_profil) {
                fragment = new ProfilFragment();
                title = getString(R.string.title_profil);
            }

            if (fragment != null) {
                loadFragment(fragment, title);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, String title) {
        // Toggle action bar/toolbar visibility for Home screen
        View appBar = findViewById(R.id.app_bar);
        if (appBar != null) {
            if (fragment instanceof HomeFragment) {
                appBar.setVisibility(View.GONE);
            } else {
                appBar.setVisibility(View.VISIBLE);
            }
        }

        // Set Action Bar / Toolbar title dynamically
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
        
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
    
    public void selectTab(int menuId) {
        bottomNav.setSelectedItemId(menuId);
    }
}
