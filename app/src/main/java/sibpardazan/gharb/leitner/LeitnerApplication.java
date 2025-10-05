package sibpardazan.gharb.leitner;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import java.util.Locale;

public class LeitnerApplication extends Application {

    private static LeitnerApplication instance;
    private String currentLanguageCode = "fa"; // Default to Persian

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        setAppLanguage("fa"); // Set Persian as default language
    }

    public static LeitnerApplication getInstance() {
        return instance;
    }

    public void setAppLanguage(String languageCode) {
        this.currentLanguageCode = languageCode;

        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLayoutDirection(locale);
        }

        Context context = getApplicationContext();
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
    }

    public String getCurrentLanguageCode() {
        return currentLanguageCode;
    }

    public boolean isCurrentLanguageRTL() {
        return "fa".equals(currentLanguageCode);
    }

    public static void updateLanguage(Context context, String languageCode) {
        getInstance().setAppLanguage(languageCode);

        // Restart the activity to apply language changes
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).recreate();
        }
    }
}