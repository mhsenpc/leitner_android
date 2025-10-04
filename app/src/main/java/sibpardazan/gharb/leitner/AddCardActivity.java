package sibpardazan.gharb.leitner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import sibpardazan.gharb.leitner.database.DatabaseHelper;
import sibpardazan.gharb.leitner.models.Card;

public class AddCardActivity extends AppCompatActivity {

    private TextInputEditText etFront;
    private TextInputEditText etBack;
    private DatabaseHelper dbHelper;
    private boolean addAnother = false;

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
        etFront = findViewById(R.id.et_front);
        etBack = findViewById(R.id.et_back);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupClickListeners() {
        findViewById(R.id.btn_save_card).setOnClickListener(v -> saveCard(false));
        findViewById(R.id.btn_add_another).setOnClickListener(v -> saveCard(true));
    }

    private void saveCard(boolean shouldAddAnother) {
        String front = etFront.getText().toString().trim();
        String back = etBack.getText().toString().trim();

        if (TextUtils.isEmpty(front)) {
            etFront.setError("Please enter the front of the card");
            etFront.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(back)) {
            etBack.setError("Please enter the back of the card");
            etBack.requestFocus();
            return;
        }

        Card card = new Card(front, back);

        // Insert card into database (using default deck with ID 1)
        long cardId = dbHelper.insertCard(card, 1);

        if (cardId != -1) {
            Toast.makeText(this, "Card added successfully!", Toast.LENGTH_SHORT).show();

            if (shouldAddAnother) {
                // Clear the input fields for another card
                etFront.setText("");
                etBack.setText("");
                etFront.requestFocus();
            } else {
                // Close the activity
                finish();
            }
        } else {
            Toast.makeText(this, "Error adding card", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}