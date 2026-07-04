package id.irfanmaulana.wisata.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class AccessibilityHelper {
    private static final String PREF_NAME = "ExploreID_Accessibility";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_HIGH_CONTRAST = "high_contrast";
    private static final String KEY_FONT_SIZE = "font_size_scale"; // 0: Normal, 1: Besar, 2: Sangat Besar

    private static AccessibilityHelper instance;
    private final Context context;
    private final SharedPreferences prefs;
    private TextToSpeech textToSpeech;
    private boolean isTtsReady = false;

    private AccessibilityHelper(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        initializeTts();
    }

    public static synchronized AccessibilityHelper getInstance(Context context) {
        if (instance == null) {
            instance = new AccessibilityHelper(context);
        }
        return instance;
    }

    private void initializeTts() {
        textToSpeech = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(new Locale("id", "ID"));
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech.setLanguage(Locale.US);
                }
                isTtsReady = true;
            }
        });
    }

    public void speak(String text) {
        if (isTtsReady && textToSpeech != null) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ExploreID_TTS");
        } else {
            Toast.makeText(context, "Text-to-Speech belum siap", Toast.LENGTH_SHORT).show();
        }
    }

    public void stopSpeaking() {
        if (textToSpeech != null && textToSpeech.isSpeaking()) {
            textToSpeech.stop();
        }
    }

    public void shutdownTts() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }

    // ACCESSIBILITY SETTINGS STORE
    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isHighContrast() {
        return prefs.getBoolean(KEY_HIGH_CONTRAST, false);
    }

    public void setHighContrast(boolean enabled) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply();
    }

    public int getFontSizeScale() {
        return prefs.getInt(KEY_FONT_SIZE, 0); // 0 = Normal, 1 = Besar, 2 = Sangat Besar
    }

    public void setFontSizeScale(int scale) {
        prefs.edit().putInt(KEY_FONT_SIZE, scale).apply();
    }

    // APPLY ACCESSIBILITY FONT SIZE SCALE TO ANY TEXTVIEW
    public void applyTextSize(TextView textView, float baseSpSize) {
        int scale = getFontSizeScale();
        float multiplier = 1.0f;
        if (scale == 1) {
            multiplier = 1.25f; // 25% larger
        } else if (scale == 2) {
            multiplier = 1.50f; // 50% larger
        }
        textView.setTextSize(baseSpSize * multiplier);
    }

    // SPEECH RECOGNIZER HELPER FOR VOICE SEARCH
    public interface VoiceSearchListener {
        void onResults(String query);
        void onError(String errorMsg);
    }

    public void startVoiceSearch(Activity activity, VoiceSearchListener listener) {
        if (!SpeechRecognizer.isRecognitionAvailable(activity)) {
            listener.onError("Speech recognition tidak tersedia di perangkat ini");
            return;
        }

        SpeechRecognizer recognizer = SpeechRecognizer.createSpeechRecognizer(activity);
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Sebutkan destinasi wisata...");

        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                Toast.makeText(activity, "Silakan bicara sekarang...", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                String message;
                switch (error) {
                    case SpeechRecognizer.ERROR_AUDIO: message = "Galat rekaman audio"; break;
                    case SpeechRecognizer.ERROR_CLIENT: message = "Galat klien"; break;
                    case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: message = "Izin mikrofon ditolak"; break;
                    case SpeechRecognizer.ERROR_NETWORK: message = "Galat koneksi internet"; break;
                    case SpeechRecognizer.ERROR_NO_MATCH: message = "Suara tidak terdengar jelas, coba lagi"; break;
                    case SpeechRecognizer.ERROR_RECOGNIZER_BUSY: message = "Layanan sibuk, silakan coba sesaat lagi"; break;
                    case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: message = "Waktu habis, tidak terdengar suara"; break;
                    default: message = "Galat tidak dikenal"; break;
                }
                listener.onError(message);
                recognizer.destroy();
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    listener.onResults(matches.get(0));
                } else {
                    listener.onError("Tidak ada hasil kecocokan suara");
                }
                recognizer.destroy();
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        recognizer.startListening(intent);
    }
}
