package id.irfanmaulana.wisata.activities;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import id.irfanmaulana.wisata.R;
import id.irfanmaulana.wisata.helpers.CompassSensor;

import java.util.Locale;

public class CompassActivity extends AppCompatActivity implements CompassSensor.CompassListener {

    private ImageView imgCompassDial;
    private TextView tvDegrees, tvDirection;
    private CompassSensor compassSensor;
    private float currentAzimuth = 0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compass);

        Toolbar toolbar = findViewById(R.id.toolbar_compass);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        imgCompassDial = findViewById(R.id.img_compass_dial);
        tvDegrees = findViewById(R.id.tv_compass_degrees);
        tvDirection = findViewById(R.id.tv_compass_direction);

        // Instantiate compass sensor helper
        compassSensor = new CompassSensor(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register sensor listeners on resume to prevent power drain
        compassSensor.start(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister listeners when not in focus to save user battery
        compassSensor.stop();
    }

    @Override
    public void onNewAzimuth(float azimuth, String directionName) {
        // Smoothly rotate the dial image to face North correctly
        Animation anim = new RotateAnimation(
                -currentAzimuth, 
                -azimuth, 
                Animation.RELATIVE_TO_SELF, 0.5f, 
                Animation.RELATIVE_TO_SELF, 0.5f
        );
        currentAzimuth = azimuth;
        
        anim.setDuration(300);
        anim.setFillAfter(true);
        imgCompassDial.startAnimation(anim);

        // Bind degree and direction readings
        tvDegrees.setText(String.format(Locale.getDefault(), "%d°", Math.round(azimuth)));
        tvDirection.setText(directionName);
    }
}
