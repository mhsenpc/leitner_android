package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.models.Card;

public class AddCardActivity extends AppCompatActivity {

    private TextInputEditText etWord;
    private TextInputEditText etTranslation;
    private TextInputEditText etExample;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initViews() {
        etWord = findViewById(R.id.et_word);
        etTranslation = findViewById(R.id.et_translation);
        etExample = findViewById(R.id.et_example);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    
    private void setupClickListeners() {
        findViewById(R.id.btn_save_word).setOnClickListener(v -> saveWord(false));
        findViewById(R.id.btn_add_another).setOnClickListener(v -> saveWord(true));
    }

    private void saveWord(boolean shouldAddAnother) {
        String word = etWord.getText().toString().trim();
        String translation = etTranslation.getText().toString().trim();
        String example = etExample.getText().toString().trim();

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

        // Default to "english" as the language since language selection was removed
        String languageCode = "english";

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
        finish();
        return true;
    }
}