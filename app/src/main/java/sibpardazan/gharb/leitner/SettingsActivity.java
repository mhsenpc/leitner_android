package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import sibpardazan.gharb.leitner.database.DatabaseHelper;

public class SettingsActivity extends BaseActivity {

    private TextInputLayout tilUiLanguage;
    private AutoCompleteTextView etUiLanguage;
    private TextInputLayout tilDailyLimit;
    private TextInputEditText etDailyLimit;
    private SwitchMaterial switchSoundEffects;
    private SwitchMaterial switchPronunciation;

    private DatabaseHelper dbHelper;

    private static final String[] UI_LANGUAGES = {"English", "Persian", "German", "Spanish", "French", "Turkish"};
    private static final String[] LANGUAGE_CODES = {"en", "fa", "de", "es", "fr", "tr"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        setupLanguageDropdown();
        loadSettings();
        setupClickListeners();
    }

    private void initViews() {
        tilUiLanguage = findViewById(R.id.til_ui_language);
        etUiLanguage = findViewById(R.id.et_ui_language);
        tilDailyLimit = findViewById(R.id.til_daily_limit);
        etDailyLimit = findViewById(R.id.et_daily_limit);
        switchSoundEffects = findViewById(R.id.switch_sound_effects);
        switchPronunciation = findViewById(R.id.switch_pronunciation);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupLanguageDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, UI_LANGUAGES);
        etUiLanguage.setAdapter(adapter);
    }

    private void loadSettings() {
        // Load UI language
        String uiLanguage = dbHelper.getSetting("ui_language");
        if (uiLanguage != null) {
            for (int i = 0; i < LANGUAGE_CODES.length; i++) {
                if (LANGUAGE_CODES[i].equals(uiLanguage)) {
                    etUiLanguage.setText(UI_LANGUAGES[i], false);
                    break;
                }
            }
        } else {
            etUiLanguage.setText("Persian", false); // Default to Persian
        }

        // Load daily limit
        String dailyLimit = dbHelper.getSetting("daily_limit");
        if (dailyLimit != null) {
            etDailyLimit.setText(dailyLimit);
        } else {
            etDailyLimit.setText("20"); // Default
        }

        // Load sound settings
        String soundEffects = dbHelper.getSetting("sound_effects");
        switchSoundEffects.setChecked(soundEffects == null || Boolean.parseBoolean(soundEffects));

        String pronunciation = dbHelper.getSetting("pronunciation");
        switchPronunciation.setChecked(pronunciation == null || Boolean.parseBoolean(pronunciation));
    }

    private void setupClickListeners() {
        // Save settings when they change
        etUiLanguage.setOnItemClickListener((parent, view, position, id) -> {
            String selectedLanguageCode = LANGUAGE_CODES[position];
            dbHelper.setSetting("ui_language", selectedLanguageCode);

            // Apply language change immediately
            LeitnerApplication.updateLanguage(this, selectedLanguageCode);
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        });

        etDailyLimit.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                saveDailyLimit();
            }
        });
    }

    private void saveDailyLimit() {
        String dailyLimitText = etDailyLimit.getText().toString().trim();
        if (!TextUtils.isEmpty(dailyLimitText)) {
            try {
                int dailyLimit = Integer.parseInt(dailyLimitText);
                if (dailyLimit > 0 && dailyLimit <= 100) {
                    dbHelper.setSetting("daily_limit", String.valueOf(dailyLimit));
                } else {
                    etDailyLimit.setText("20");
                    Toast.makeText(this, "Daily limit must be between 1 and 100", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                etDailyLimit.setText("20");
                Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveAllSettings();
    }

    private void saveAllSettings() {
        // Save sound settings
        dbHelper.setSetting("sound_effects", String.valueOf(switchSoundEffects.isChecked()));
        dbHelper.setSetting("pronunciation", String.valueOf(switchPronunciation.isChecked()));

        // Save daily limit
        saveDailyLimit();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}