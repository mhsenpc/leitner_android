package sibpardazan.gharb.leitner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.databinding.ActivityMainBinding;
import sibpardazan.gharb.leitner.models.Card;
import sibpardazan.gharb.leitner.models.Deck;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseHelper dbHelper;
    private TextView tvBox1Count, tvBox2Count, tvBox3Count, tvBox4Count, tvBox5Count;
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
        tvStats = findViewById(R.id.tv_stats);
    }

    private void setupClickListeners() {
        FloatingActionButton fabAddCard = findViewById(R.id.fab_add_card);
        fabAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddCardActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btn_study_box1).setOnClickListener(v -> startStudySession(1));
        findViewById(R.id.btn_study_box2).setOnClickListener(v -> startStudySession(2));
        findViewById(R.id.btn_study_box3).setOnClickListener(v -> startStudySession(3));
        findViewById(R.id.btn_study_box4).setOnClickListener(v -> startStudySession(4));
        findViewById(R.id.btn_study_box5).setOnClickListener(v -> startStudySession(5));
    }

    private void startStudySession(int boxNumber) {
        Intent intent = new Intent(MainActivity.this, StudyActivity.class);
        intent.putExtra("BOX_NUMBER", boxNumber);
        startActivity(intent);
    }

    private void updateUI() {
        // Get all cards from default deck (ID 1)
        List<Card> cards = dbHelper.getCardsByDeck(1);

        // Count cards in each box
        int[] boxCounts = new int[6]; // indices 1-5 for boxes
        int totalCards = cards.size();
        int learnedCards = 0;
        int dueToday = 0;

        for (Card card : cards) {
            int box = card.getCurrentBox();
            if (box >= 1 && box <= 5) {
                boxCounts[box]++;
            }

            if (card.isLearned()) {
                learnedCards++;
            }

            if (card.isDueForReview()) {
                dueToday++;
            }
        }

        // Update box counts
        tvBox1Count.setText(boxCounts[1] + " cards");
        tvBox2Count.setText(boxCounts[2] + " cards");
        tvBox3Count.setText(boxCounts[3] + " cards");
        tvBox4Count.setText(boxCounts[4] + " cards");
        tvBox5Count.setText(boxCounts[5] + " cards");

        // Update statistics
        tvStats.setText("Total Cards: " + totalCards + " | Learned: " + learnedCards + " | Due Today: " + dueToday);

        // Enable/disable study buttons based on available cards
        findViewById(R.id.btn_study_box1).setEnabled(boxCounts[1] > 0);
        findViewById(R.id.btn_study_box2).setEnabled(boxCounts[2] > 0);
        findViewById(R.id.btn_study_box3).setEnabled(boxCounts[3] > 0);
        findViewById(R.id.btn_study_box4).setEnabled(boxCounts[4] > 0);
        findViewById(R.id.btn_study_box5).setEnabled(boxCounts[5] > 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}