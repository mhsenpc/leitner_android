package sibpardazan.gharb.leitner;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.databinding.ActivityMainBinding;
import sibpardazan.gharb.leitner.models.Card;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseHelper dbHelper;
    private TextView tvBox1Count, tvBox2Count, tvBox3Count, tvBox4Count, tvBox5Count, tvBox6Count;
    private TextView tvStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupClickListeners();
        updateUI();
    }

    private void initViews() {
        tvBox1Count = findViewById(R.id.tv_box1_count);
        tvBox2Count = findViewById(R.id.tv_box2_count);
        tvBox3Count = findViewById(R.id.tv_box3_count);
        tvBox4Count = findViewById(R.id.tv_box4_count);
        tvBox5Count = findViewById(R.id.tv_box5_count);
        tvBox6Count = findViewById(R.id.tv_box6_count);
        tvStats = findViewById(R.id.tv_stats);
    }

    private void setupClickListeners() {
        FloatingActionButton fabAddCard = findViewById(R.id.fab_add_card);
        fabAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddCardActivity.class);
            startActivity(intent);
        });

        // Quick action buttons
        findViewById(R.id.btn_review_due).setOnClickListener(v -> startStudySessionForDueWords());
        findViewById(R.id.btn_word_library).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WordLibraryActivity.class);
            startActivity(intent);
        });

        // Level study buttons
        findViewById(R.id.btn_study_box1).setOnClickListener(v -> startStudySession(1));
        findViewById(R.id.btn_study_box2).setOnClickListener(v -> startStudySession(2));
        findViewById(R.id.btn_study_box3).setOnClickListener(v -> startStudySession(3));
        findViewById(R.id.btn_study_box4).setOnClickListener(v -> startStudySession(4));
        findViewById(R.id.btn_study_box5).setOnClickListener(v -> startStudySession(5));
    }

    private void startStudySession(int level) {
        List<Card> levelWords = dbHelper.getDueWordsByLevel(level);
        if (levelWords.isEmpty()) {
            Toast.makeText(this, "No words due for review in Level " + level, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MainActivity.this, StudyActivity.class);
        intent.putExtra("LEVEL", level);
        startActivity(intent);
    }

    private void startStudySessionForDueWords() {
        List<Card> dueWords = dbHelper.getDueWords();
        if (dueWords.isEmpty()) {
            Toast.makeText(this, "No words due for review!", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(MainActivity.this, StudyActivity.class);
        intent.putExtra("LEVEL", 0); // 0 means all due words
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_settings) {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_statistics) {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void updateUI() {
        // Get all words
        List<Card> allWords = dbHelper.getAllWords();

        // Count words in each level
        int totalWords = allWords.size();
        int masteredWords = dbHelper.getMasteredWordCount();
        int dueToday = dbHelper.getDueTodayCount();

        // Get level counts
        int level1Count = dbHelper.getWordCountByLevel(1);
        int level2Count = dbHelper.getWordCountByLevel(2);
        int level3Count = dbHelper.getWordCountByLevel(3);
        int level4Count = dbHelper.getWordCountByLevel(4);
        int level5Count = dbHelper.getWordCountByLevel(5);
        int level6Count = dbHelper.getMasteredWordCount();

        // Update level counts
        tvBox1Count.setText(level1Count + " words");
        tvBox2Count.setText(level2Count + " words");
        tvBox3Count.setText(level3Count + " words");
        tvBox4Count.setText(level4Count + " words");
        tvBox5Count.setText(level5Count + " words");
        tvBox6Count.setText(level6Count + " words");

        // Update statistics
        tvStats.setText("Total Words: " + totalWords + " | Mastered: " + masteredWords + " | Due Today: " + dueToday);

        // Enable/disable study buttons based on available cards
        findViewById(R.id.btn_study_box1).setEnabled(level1Count > 0);
        findViewById(R.id.btn_study_box2).setEnabled(level2Count > 0);
        findViewById(R.id.btn_study_box3).setEnabled(level3Count > 0);
        findViewById(R.id.btn_study_box4).setEnabled(level4Count > 0);
        findViewById(R.id.btn_study_box5).setEnabled(level5Count > 0);
        findViewById(R.id.btn_review_due).setEnabled(dueToday > 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}