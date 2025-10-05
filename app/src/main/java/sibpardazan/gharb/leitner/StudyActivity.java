package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import java.util.List;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.models.Card;
import sibpardazan.gharb.leitner.utils.TextToSpeechHelper;

public class StudyActivity extends AppCompatActivity {

    private TextView tvProgress;
    private ProgressBar progressBar;
    private TextView tvBoxLabel;
    private CardView cardFlashcard;
    private TextView tvCardSideLabel;
    private TextView tvCardContent;
    private TextView tvTapToFlip;
    private View layoutAnswerButtons;
    private TextView tvEmptyMessage;
    private ImageButton btnPronounce;

    private DatabaseHelper dbHelper;
    private List<Card> cardsToStudy;
    private int currentCardIndex = 0;
    private boolean isShowingFront = true;
    private int studyBoxNumber;
    private TextToSpeechHelper ttsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study);

        dbHelper = new DatabaseHelper(this);
        studyBoxNumber = getIntent().getIntExtra("BOX_NUMBER", 1);
        ttsHelper = new TextToSpeechHelper(this);

        initViews();
        setupToolbar();
        setupClickListeners();
        loadCards();
    }

    private void initViews() {
        tvProgress = findViewById(R.id.tv_progress);
        progressBar = findViewById(R.id.progress_bar);
        tvBoxLabel = findViewById(R.id.tv_box_label);
        cardFlashcard = findViewById(R.id.card_flashcard);
        tvCardSideLabel = findViewById(R.id.tv_card_side_label);
        tvCardContent = findViewById(R.id.tv_card_content);
        tvTapToFlip = findViewById(R.id.tv_tap_to_flip);
        layoutAnswerButtons = findViewById(R.id.layout_answer_buttons);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);

            String boxName = getBoxName(studyBoxNumber);
            getSupportActionBar().setTitle("Study " + boxName);
        }
    }

    private void setupClickListeners() {
        cardFlashcard.setOnClickListener(v -> flipCard());
        findViewById(R.id.btn_correct).setOnClickListener(v -> markCardCorrect());
        findViewById(R.id.btn_incorrect).setOnClickListener(v -> markCardIncorrect());
        btnPronounce.setOnClickListener(v -> pronounceCurrentCard());
    }

    private String getBoxName(int boxNumber) {
        switch (boxNumber) {
            case 1: return "Box 1 (Daily)";
            case 2: return "Box 2 (Every 3 days)";
            case 3: return "Box 3 (Weekly)";
            case 4: return "Box 4 (Bi-weekly)";
            case 5: return "Box 5 (Monthly)";
            default: return "Box 1 (Daily)";
        }
    }

    private void loadCards() {
        // Get all due words for review
        cardsToStudy = dbHelper.getDueWords();

        if (cardsToStudy.isEmpty()) {
            showEmptyState();
        } else {
            showCard();
        }
    }

    private void showEmptyState() {
        cardFlashcard.setVisibility(View.GONE);
        layoutAnswerButtons.setVisibility(View.GONE);
        tvEmptyMessage.setVisibility(View.VISIBLE);
        tvProgress.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
        tvBoxLabel.setVisibility(View.GONE);
    }

    private void showCard() {
        if (currentCardIndex >= cardsToStudy.size()) {
            showStudyComplete();
            return;
        }

        Card currentCard = cardsToStudy.get(currentCardIndex);

        // Update progress
        tvProgress.setText("Card " + (currentCardIndex + 1) + " of " + cardsToStudy.size());
        progressBar.setMax(cardsToStudy.size());
        progressBar.setProgress(currentCardIndex + 1);

        // Update box label
        tvBoxLabel.setText(getBoxName(currentCard.getLevel()));

        // Show front of card
        isShowingFront = true;
        tvCardSideLabel.setText("Front");
        tvCardContent.setText(currentCard.getWord());
        tvTapToFlip.setText("Tap to flip");

        // Show pronunciation button for front side
        boolean pronunciationEnabled = Boolean.parseBoolean(dbHelper.getSetting("pronunciation"));
        btnPronounce.setVisibility(pronunciationEnabled && ttsHelper.isInitialized() ? View.VISIBLE : View.GONE);

        // Hide answer buttons
        layoutAnswerButtons.setVisibility(View.GONE);

        // Make sure card and other elements are visible
        cardFlashcard.setVisibility(View.VISIBLE);
        tvEmptyMessage.setVisibility(View.GONE);
        tvProgress.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);
        tvBoxLabel.setVisibility(View.VISIBLE);
    }

    private void flipCard() {
        if (currentCardIndex >= cardsToStudy.size()) return;

        Card currentCard = cardsToStudy.get(currentCardIndex);

        if (isShowingFront) {
            // Show back
            tvCardSideLabel.setText("Back");
            tvCardContent.setText(currentCard.getTranslation() + "\n\n" + currentCard.getExample());
            tvTapToFlip.setText("Tap to see front");
            layoutAnswerButtons.setVisibility(View.VISIBLE);
            btnPronounce.setVisibility(View.GONE); // Hide pronunciation on back
        } else {
            // Show front
            tvCardSideLabel.setText("Front");
            tvCardContent.setText(currentCard.getWord());
            tvTapToFlip.setText("Tap to flip");
            layoutAnswerButtons.setVisibility(View.GONE);

            // Show pronunciation button for front side
            boolean pronunciationEnabled = Boolean.parseBoolean(dbHelper.getSetting("pronunciation"));
            btnPronounce.setVisibility(pronunciationEnabled && ttsHelper.isInitialized() ? View.VISIBLE : View.GONE);
        }

        isShowingFront = !isShowingFront;
    }

    private void markCardCorrect() {
        if (currentCardIndex >= cardsToStudy.size()) return;

        Card currentCard = cardsToStudy.get(currentCardIndex);
        currentCard.promoteCard();
        dbHelper.updateWord(currentCard);

        moveToNextCard();
    }

    private void markCardIncorrect() {
        if (currentCardIndex >= cardsToStudy.size()) return;

        Card currentCard = cardsToStudy.get(currentCardIndex);
        currentCard.demoteCard();
        dbHelper.updateWord(currentCard);

        moveToNextCard();
    }

    private void moveToNextCard() {
        currentCardIndex++;

        if (currentCardIndex >= cardsToStudy.size()) {
            showStudyComplete();
        } else {
            showCard();
        }
    }

    private void showStudyComplete() {
        cardFlashcard.setVisibility(View.GONE);
        layoutAnswerButtons.setVisibility(View.GONE);
        tvEmptyMessage.setVisibility(View.VISIBLE);
        tvEmptyMessage.setText("Study session complete! You've reviewed " + cardsToStudy.size() + " cards.");
        tvProgress.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
        tvBoxLabel.setVisibility(View.GONE);

        Toast.makeText(this, "Study session completed!", Toast.LENGTH_LONG).show();
    }

    private void pronounceCurrentCard() {
        if (currentCardIndex >= cardsToStudy.size() || ttsHelper == null) return;

        Card currentCard = cardsToStudy.get(currentCardIndex);
        if (isShowingFront) {
            ttsHelper.speak(currentCard.getWord(), currentCard.getLanguage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}