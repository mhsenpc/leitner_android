package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import sibpardazan.gharb.leitner.database.DatabaseHelper;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalWords;
    private TextView tvMasteredWords;
    private TextView tvDueToday;
    private ProgressBar progressOverall;
    private TextView tvProgressPercentage;
    private TextView tvLevel1Count;
    private TextView tvLevel2Count;
    private TextView tvLevel3Count;
    private TextView tvLevel4Count;
    private TextView tvLevel5Count;
    private TextView tvLevel6Count;
    private TextView tvStreakDays;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupToolbar();
        loadStatistics();
    }

    private void initViews() {
        tvTotalWords = findViewById(R.id.tv_total_words);
        tvMasteredWords = findViewById(R.id.tv_mastered_words);
        tvDueToday = findViewById(R.id.tv_due_today);
        progressOverall = findViewById(R.id.progress_overall);
        tvProgressPercentage = findViewById(R.id.tv_progress_percentage);
        tvLevel1Count = findViewById(R.id.tv_level1_count);
        tvLevel2Count = findViewById(R.id.tv_level2_count);
        tvLevel3Count = findViewById(R.id.tv_level3_count);
        tvLevel4Count = findViewById(R.id.tv_level4_count);
        tvLevel5Count = findViewById(R.id.tv_level5_count);
        tvLevel6Count = findViewById(R.id.tv_level6_count);
        tvStreakDays = findViewById(R.id.tv_streak_days);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void loadStatistics() {
        // Overall statistics
        int totalWords = dbHelper.getTotalWordCount();
        int masteredWords = dbHelper.getMasteredWordCount();
        int dueToday = dbHelper.getDueTodayCount();

        tvTotalWords.setText(String.valueOf(totalWords));
        tvMasteredWords.setText(String.valueOf(masteredWords));
        tvDueToday.setText(String.valueOf(dueToday));

        // Progress calculation
        int progress = totalWords > 0 ? (masteredWords * 100) / totalWords : 0;
        progressOverall.setProgress(progress);
        tvProgressPercentage.setText(progress + "% Complete");

        // Level distribution
        int level1Count = dbHelper.getWordCountByLevel(1);
        int level2Count = dbHelper.getWordCountByLevel(2);
        int level3Count = dbHelper.getWordCountByLevel(3);
        int level4Count = dbHelper.getWordCountByLevel(4);
        int level5Count = dbHelper.getWordCountByLevel(5);
        int level6Count = dbHelper.getMasteredWordCount(); // Level 6+

        tvLevel1Count.setText(level1Count + " words");
        tvLevel2Count.setText(level2Count + " words");
        tvLevel3Count.setText(level3Count + " words");
        tvLevel4Count.setText(level4Count + " words");
        tvLevel5Count.setText(level5Count + " words");
        tvLevel6Count.setText(level6Count + " words");

    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}