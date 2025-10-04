package sibpardazan.gharb.leitner.utils;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import java.util.Locale;

public class TextToSpeechHelper implements TextToSpeech.OnInitListener {
    private static final String TAG = "TextToSpeechHelper";

    private TextToSpeech textToSpeech;
    private boolean isInitialized = false;
    private Context context;

    public TextToSpeechHelper(Context context) {
        this.context = context;
        textToSpeech = new TextToSpeech(context, this);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = textToSpeech.setLanguage(Locale.US); // Default to English

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "Language not supported");
                isInitialized = false;
            } else {
                isInitialized = true;
                Log.d(TAG, "TextToSpeech initialized successfully");
            }
        } else {
            Log.e(TAG, "TextToSpeech initialization failed");
            isInitialized = false;
        }
    }

    public void speak(String text, String language) {
        if (!isInitialized || text == null || text.trim().isEmpty()) {
            return;
        }

        Locale locale = getLocaleForLanguage(language);
        if (locale != null) {
            textToSpeech.setLanguage(locale);
        }

        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    public void speak(String text) {
        speak(text, "english");
    }

    private Locale getLocaleForLanguage(String language) {
        switch (language.toLowerCase()) {
            case "english":
                return Locale.US;
            case "german":
                return Locale.GERMAN;
            case "spanish":
                return new Locale("es", "ES");
            case "french":
                return Locale.FRENCH;
            case "turkish":
                return new Locale("tr", "TR");
            case "persian":
                return new Locale("fa", "IR");
            default:
                return Locale.US;
        }
    }

    public void stop() {
        if (textToSpeech != null) {
            textToSpeech.stop();
        }
    }

    public void shutdown() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public void setSpeechRate(float rate) {
        if (textToSpeech != null && isInitialized) {
            textToSpeech.setSpeechRate(rate);
        }
    }

    public void setPitch(float pitch) {
        if (textToSpeech != null && isInitialized) {
            textToSpeech.setPitch(pitch);
        }
    }
}