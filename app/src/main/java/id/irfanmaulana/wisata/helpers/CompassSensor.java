package id.irfanmaulana.wisata.helpers;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class CompassSensor implements SensorEventListener {
    
    public interface CompassListener {
        void onNewAzimuth(float azimuth, String directionName);
    }

    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    private final Sensor magnetometer;

    private float[] gravity = new float[3];
    private float[] geomagnetic = new float[3];
    private float[] R = new float[9];
    private float[] I = new float[9];
    private float azimuth = 0f;

    private CompassListener listener;

    public CompassSensor(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
    }

    public void start(CompassListener listener) {
        this.listener = listener;
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
        if (magnetometer != null) {
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    public void stop() {
        sensorManager.unregisterListener(this);
        this.listener = null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        final float alpha = 0.97f; // Low-pass filter coefficient for smooth compass rotation

        synchronized (this) {
            if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                gravity[0] = alpha * gravity[0] + (1 - alpha) * event.values[0];
                gravity[1] = alpha * gravity[1] + (1 - alpha) * event.values[1];
                gravity[2] = alpha * gravity[2] + (1 - alpha) * event.values[2];
            }

            if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
                geomagnetic[0] = alpha * geomagnetic[0] + (1 - alpha) * event.values[0];
                geomagnetic[1] = alpha * geomagnetic[1] + (1 - alpha) * event.values[1];
                geomagnetic[2] = alpha * geomagnetic[2] + (1 - alpha) * event.values[2];
            }

            boolean success = SensorManager.getRotationMatrix(R, I, gravity, geomagnetic);
            if (success) {
                float[] orientation = new float[3];
                SensorManager.getOrientation(R, orientation);
                
                // azimuth in radians -> convert to degrees
                float azimuthInRadians = orientation[0];
                float newAzimuth = (float) Math.toDegrees(azimuthInRadians);
                newAzimuth = (newAzimuth + 360) % 360;

                this.azimuth = newAzimuth;

                if (listener != null) {
                    listener.onNewAzimuth(newAzimuth, getDirectionName(newAzimuth));
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private String getDirectionName(float degrees) {
        if (degrees >= 337.5 || degrees < 22.5) return "UTARA";
        if (degrees >= 22.5 && degrees < 67.5) return "TIMUR LAUT";
        if (degrees >= 67.5 && degrees < 112.5) return "TIMUR";
        if (degrees >= 112.5 && degrees < 157.5) return "TENGGARA";
        if (degrees >= 157.5 && degrees < 202.5) return "SELATAN";
        if (degrees >= 202.5 && degrees < 247.5) return "BARAT DAYA";
        if (degrees >= 247.5 && degrees < 292.5) return "BARAT";
        return "BARAT LAUT";
    }
}
