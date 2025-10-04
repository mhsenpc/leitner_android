package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.models.Card;

public class AddCardActivity extends AppCompatActivity {

    private TextInputEditText etWord;
    private TextInputEditText etTranslation;
    private TextInputEditText etExample;
    private AutoCompleteTextView etLanguage;
    private DatabaseHelper dbHelper;

    private static final String[] LANGUAGES = {"English", "German", "Spanish", "French", "Turkish"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupToolbar();
        setupLanguageDropdown();
        setupClickListeners();
    }

    private void initViews() {
        etWord = findViewById(R.id.et_word);
        etTranslation = findViewById(R.id.et_translation);
        etExample = findViewById(R.id.et_example);
        etLanguage = findViewById(R.id.et_language);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupLanguageDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, LANGUAGES);
        etLanguage.setAdapter(adapter);
        etLanguage.setText("English", false); // Default to English
    }

    private void setupClickListeners() {
        findViewById(R.id.btn_save_word).setOnClickListener(v -> saveWord(false));
        findViewById(R.id.btn_add_another).setOnClickListener(v -> saveWord(true));
    }

    private void saveWord(boolean shouldAddAnother) {
        String word = etWord.getText().toString().trim();
        String translation = etTranslation.getText().toString().trim();
        String example = etExample.getText().toString().trim();
        String language = etLanguage.getText().toString().trim();

        if (TextUtils.isEmpty(word)) {
            etWord.setError("Please enter a word");
            etWord.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(translation)) {
            etTranslation.setError("Please enter a translation");
            etTranslation.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(language)) {
            Toast.makeText(this, "Please select a language", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convert language name to lowercase for storage
        String languageCode = language.toLowerCase();

        Card card = new Card(word, translation, example, languageCode);

        // Insert word into database
        long wordId = dbHelper.insertWord(card);

        if (wordId != -1) {
            Toast.makeText(this, "Word added successfully!", Toast.LENGTH_SHORT).show();

            if (shouldAddAnother) {
                // Clear the input fields for another word
                etWord.setText("");
                etTranslation.setText("");
                etExample.setText("");
                etWord.requestFocus();
            } else {
                // Close the activity
                finish();
            }
        } else {
            Toast.makeText(this, "Error adding word", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}