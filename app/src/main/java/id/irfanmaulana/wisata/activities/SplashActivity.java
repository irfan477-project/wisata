package id.irfanmaulana.wisata.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.helpers.FirebaseHelper;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Apply beautiful fade-in animation
        LinearLayout container = findViewById(R.id.layout_logo_container);
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(1500);
        fadeIn.setFillAfter(true);
        container.startAnimation(fadeIn);

        // Transition logic with 3-second delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            FirebaseHelper firebaseHelper = FirebaseHelper.getInstance(SplashActivity.this);
            Intent intent;
            if (firebaseHelper.isUserLoggedIn()) {
                intent = new Intent(SplashActivity.this, DashboardActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 3000);
    }
}
