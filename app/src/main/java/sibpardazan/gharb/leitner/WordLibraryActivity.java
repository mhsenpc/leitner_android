package sibpardazan.gharb.leitner;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.models.Card;

public class WordLibraryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewWords;
    private TextView tvWordCount;
    private Button btnAddSelected;
    private Button btnEnglish, btnGerman, btnSpanish, btnFrench, btnTurkish;

    private DatabaseHelper dbHelper;
    private WordLibraryAdapter adapter;
    private List<LibraryWord> libraryWords;
    private List<LibraryWord> selectedWords;

    private static final String[] LANGUAGES = {"English", "German", "Spanish", "French", "Turkish"};
    private static final String[] LANGUAGE_FILES = {"english_words.json", "german_words.json", "spanish_words.json", "french_words.json", "turkish_words.json"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_library);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        setupLanguageButtons();
        setupRecyclerView();
        setupClickListeners();
    }

    private void initViews() {
        recyclerViewWords = findViewById(R.id.recycler_view_words);
        tvWordCount = findViewById(R.id.tv_word_count);
        btnAddSelected = findViewById(R.id.btn_add_selected);
        btnEnglish = findViewById(R.id.btn_english);
        btnGerman = findViewById(R.id.btn_german);
        btnSpanish = findViewById(R.id.btn_spanish);
        btnFrench = findViewById(R.id.btn_french);
        btnTurkish = findViewById(R.id.btn_turkish);

        libraryWords = new ArrayList<>();
        selectedWords = new ArrayList<>();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupLanguageButtons() {
        btnEnglish.setOnClickListener(v -> {
            loadWordsForLanguage(0);
            updateButtonStates(0);
        });
        btnGerman.setOnClickListener(v -> {
            loadWordsForLanguage(1);
            updateButtonStates(1);
        });
        btnSpanish.setOnClickListener(v -> {
            loadWordsForLanguage(2);
            updateButtonStates(2);
        });
        btnFrench.setOnClickListener(v -> {
            loadWordsForLanguage(3);
            updateButtonStates(3);
        });
        btnTurkish.setOnClickListener(v -> {
            loadWordsForLanguage(4);
            updateButtonStates(4);
        });
    }

    private void setupRecyclerView() {
        adapter = new WordLibraryAdapter();
        recyclerViewWords.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewWords.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnAddSelected.setOnClickListener(v -> addSelectedWords());
    }

    private void loadWordsForLanguage(int languageIndex) {
        String fileName = LANGUAGE_FILES[languageIndex];
        libraryWords.clear();
        selectedWords.clear();

        try {
            InputStream inputStream = getAssets().open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder stringBuilder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }

            reader.close();
            inputStream.close();

            JSONArray jsonArray = new JSONArray(stringBuilder.toString());

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                LibraryWord word = new LibraryWord();
                word.setWord(jsonObject.getString("word"));
                word.setTranslation(jsonObject.getString("translation"));
                word.setExample(jsonObject.getString("example"));
                word.setType(jsonObject.getString("type"));
                word.setLanguage(getLanguageCode(languageIndex));
                libraryWords.add(word);
            }

        } catch (IOException | JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading words", Toast.LENGTH_SHORT).show();
        }

        updateUI();
    }

    private String getLanguageCode(int languageIndex) {
        switch (languageIndex) {
            case 0: return "english";
            case 1: return "german";
            case 2: return "spanish";
            case 3: return "french";
            case 4: return "turkish";
            default: return "english";
        }
    }

    private void updateUI() {
        tvWordCount.setText(libraryWords.size() + " words available");
        btnAddSelected.setText("Add Selected Words (" + selectedWords.size() + ")");
        btnAddSelected.setEnabled(selectedWords.size() > 0);
        adapter.notifyDataSetChanged();
    }

    private void updateButtonStates(int selectedLanguageIndex) {
        // Reset all buttons to default state
        resetButtonState(btnEnglish);
        resetButtonState(btnGerman);
        resetButtonState(btnSpanish);
        resetButtonState(btnFrench);
        resetButtonState(btnTurkish);

        // Highlight selected button
        Button selectedButton = null;
        switch (selectedLanguageIndex) {
            case 0:
                selectedButton = btnEnglish;
                break;
            case 1:
                selectedButton = btnGerman;
                break;
            case 2:
                selectedButton = btnSpanish;
                break;
            case 3:
                selectedButton = btnFrench;
                break;
            case 4:
                selectedButton = btnTurkish;
                break;
        }

        if (selectedButton != null) {
            selectedButton.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_dark));
            selectedButton.setTextColor(getResources().getColor(android.R.color.white));
        }
    }

    private void resetButtonState(Button button) {
        button.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        button.setTextColor(getResources().getColor(android.R.color.primary_text_light));
    }

    private void addSelectedWords() {
        int addedCount = 0;
        for (LibraryWord libraryWord : selectedWords) {
            Card word = new Card(
                    libraryWord.getWord(),
                    libraryWord.getTranslation(),
                    libraryWord.getExample(),
                    libraryWord.getLanguage()
            );

            long id = dbHelper.insertWord(word);
            if (id != -1) {
                addedCount++;
            }
        }

        Toast.makeText(this, addedCount + " words added successfully!", Toast.LENGTH_SHORT).show();

        // Return to MainActivity after successful addition
        if (addedCount > 0) {
            finish();
        }
    }

    private class WordLibraryAdapter extends RecyclerView.Adapter<WordLibraryAdapter.WordViewHolder> {

        @Override
        public WordViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_word_library, parent, false);
            return new WordViewHolder(view);
        }

        @Override
        public void onBindViewHolder(WordViewHolder holder, int position) {
            LibraryWord word = libraryWords.get(position);
            holder.bind(word);
        }

        @Override
        public int getItemCount() {
            return libraryWords.size();
        }

        class WordViewHolder extends RecyclerView.ViewHolder {
            private MaterialCardView cardView;
            private CheckBox checkboxSelect;
            private TextView tvWord;
            private TextView tvTranslation;
            private TextView tvExample;
            private TextView tvType;
            private LibraryWord currentWord;

            WordViewHolder(View itemView) {
                super(itemView);
                cardView = itemView.findViewById(R.id.cardView);
                checkboxSelect = itemView.findViewById(R.id.checkbox_select);
                tvWord = itemView.findViewById(R.id.tv_word);
                tvTranslation = itemView.findViewById(R.id.tv_translation);
                tvExample = itemView.findViewById(R.id.tv_example);
                tvType = itemView.findViewById(R.id.tv_type);

                // Set up the listener once in the constructor
                checkboxSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (currentWord != null) {
                        if (isChecked) {
                            if (!selectedWords.contains(currentWord)) {
                                selectedWords.add(currentWord);
                            }
                        } else {
                            selectedWords.remove(currentWord);
                        }
                        updateUI();
                    }
                });

                cardView.setOnClickListener(v -> {
                    if (currentWord != null) {
                        boolean newCheckedState = !checkboxSelect.isChecked();
                        checkboxSelect.setChecked(newCheckedState);
                    }
                });
            }

            void bind(LibraryWord word) {
                currentWord = word;
                tvWord.setText(word.getWord());
                tvTranslation.setText(word.getTranslation());
                tvExample.setText(word.getExample());
                tvType.setText(word.getType());

                // Remove listener temporarily to avoid triggering it during binding
                checkboxSelect.setOnCheckedChangeListener(null);
                checkboxSelect.setChecked(selectedWords.contains(word));

                // Re-attach the listener
                checkboxSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (currentWord != null) {
                        if (isChecked) {
                            if (!selectedWords.contains(currentWord)) {
                                selectedWords.add(currentWord);
                            }
                        } else {
                            selectedWords.remove(currentWord);
                        }
                        updateUI();
                    }
                });
            }
        }
    }

    private static class LibraryWord {
        private long id;
        private String word;
        private String translation;
        private String example;
        private String type;
        private String language;

        // Getters and setters
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        public String getWord() { return word; }
        public void setWord(String word) { this.word = word; }
        public String getTranslation() { return translation; }
        public void setTranslation(String translation) { this.translation = translation; }
        public String getExample() { return example; }
        public void setExample(String example) { this.example = example; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            LibraryWord that = (LibraryWord) obj;

            // Handle null checks
            boolean wordEqual = (word == null && that.word == null) ||
                               (word != null && word.equals(that.word));
            boolean translationEqual = (translation == null && that.translation == null) ||
                                      (translation != null && translation.equals(that.translation));
            boolean languageEqual = (language == null && that.language == null) ||
                                   (language != null && language.equals(that.language));

            return wordEqual && translationEqual && languageEqual;
        }

        @Override
        public int hashCode() {
            int result = word != null ? word.hashCode() : 0;
            result = 31 * result + (translation != null ? translation.hashCode() : 0);
            result = 31 * result + (language != null ? language.hashCode() : 0);
            return result;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}