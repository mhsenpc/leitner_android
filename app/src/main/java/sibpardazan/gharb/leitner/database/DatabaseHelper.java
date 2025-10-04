package sibpardazan.gharb.leitner.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import sibpardazan.gharb.leitner.models.Card;
import sibpardazan.gharb.leitner.models.Deck;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "leitner.db";
    private static final int DATABASE_VERSION = 1;

    // Deck table
    private static final String TABLE_DECKS = "decks";
    private static final String COLUMN_DECK_ID = "id";
    private static final String COLUMN_DECK_NAME = "name";
    private static final String COLUMN_DECK_DESCRIPTION = "description";
    private static final String COLUMN_DECK_CREATED_DATE = "created_date";
    private static final String COLUMN_DECK_TOTAL_CARDS = "total_cards";
    private static final String COLUMN_DECK_LEARNED_CARDS = "learned_cards";

    // Card table
    private static final String TABLE_CARDS = "cards";
    private static final String COLUMN_CARD_ID = "id";
    private static final String COLUMN_CARD_FRONT = "front";
    private static final String COLUMN_CARD_BACK = "back";
    private static final String COLUMN_CARD_CURRENT_BOX = "current_box";
    private static final String COLUMN_CARD_LAST_REVIEW_DATE = "last_review_date";
    private static final String COLUMN_CARD_NEXT_REVIEW_DATE = "next_review_date";
    private static final String COLUMN_CARD_CORRECT_STREAK = "correct_streak";
    private static final String COLUMN_CARD_IS_LEARNED = "is_learned";
    private static final String COLUMN_CARD_DECK_ID = "deck_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_DECKS_TABLE = "CREATE TABLE " + TABLE_DECKS + "("
                + COLUMN_DECK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_DECK_NAME + " TEXT NOT NULL,"
                + COLUMN_DECK_DESCRIPTION + " TEXT,"
                + COLUMN_DECK_CREATED_DATE + " INTEGER,"
                + COLUMN_DECK_TOTAL_CARDS + " INTEGER DEFAULT 0,"
                + COLUMN_DECK_LEARNED_CARDS + " INTEGER DEFAULT 0" + ")";

        String CREATE_CARDS_TABLE = "CREATE TABLE " + TABLE_CARDS + "("
                + COLUMN_CARD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CARD_FRONT + " TEXT NOT NULL,"
                + COLUMN_CARD_BACK + " TEXT NOT NULL,"
                + COLUMN_CARD_CURRENT_BOX + " INTEGER DEFAULT 1,"
                + COLUMN_CARD_LAST_REVIEW_DATE + " INTEGER DEFAULT 0,"
                + COLUMN_CARD_NEXT_REVIEW_DATE + " INTEGER,"
                + COLUMN_CARD_CORRECT_STREAK + " INTEGER DEFAULT 0,"
                + COLUMN_CARD_IS_LEARNED + " INTEGER DEFAULT 0,"
                + COLUMN_CARD_DECK_ID + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_CARD_DECK_ID + ") REFERENCES " + TABLE_DECKS + "(" + COLUMN_DECK_ID + ")" + ")";

        db.execSQL(CREATE_DECKS_TABLE);
        db.execSQL(CREATE_CARDS_TABLE);

        createDefaultDeck(db);
    }

    private void createDefaultDeck(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_DECK_NAME, "Default Deck");
        values.put(COLUMN_DECK_DESCRIPTION, "Default deck for your flashcards");
        values.put(COLUMN_DECK_CREATED_DATE, System.currentTimeMillis());
        db.insert(TABLE_DECKS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DECKS);
        onCreate(db);
    }

    // Deck operations
    public long insertDeck(Deck deck) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DECK_NAME, deck.getName());
        values.put(COLUMN_DECK_DESCRIPTION, deck.getDescription());
        values.put(COLUMN_DECK_CREATED_DATE, deck.getCreatedDate());
        values.put(COLUMN_DECK_TOTAL_CARDS, deck.getTotalCards());
        values.put(COLUMN_DECK_LEARNED_CARDS, deck.getLearnedCards());

        long id = db.insert(TABLE_DECKS, null, values);
        deck.setId(id);
        return id;
    }

    public List<Deck> getAllDecks() {
        List<Deck> decks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DECKS, null, null, null, null, null, COLUMN_DECK_NAME);

        if (cursor.moveToFirst()) {
            do {
                Deck deck = new Deck();
                deck.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DECK_ID)));
                deck.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DECK_NAME)));
                deck.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DECK_DESCRIPTION)));
                deck.setCreatedDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DECK_CREATED_DATE)));
                deck.setTotalCards(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DECK_TOTAL_CARDS)));
                deck.setLearnedCards(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DECK_LEARNED_CARDS)));
                decks.add(deck);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return decks;
    }

    // Card operations
    public long insertCard(Card card, long deckId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CARD_FRONT, card.getFront());
        values.put(COLUMN_CARD_BACK, card.getBack());
        values.put(COLUMN_CARD_CURRENT_BOX, card.getCurrentBox());
        values.put(COLUMN_CARD_LAST_REVIEW_DATE, card.getLastReviewDate());
        values.put(COLUMN_CARD_NEXT_REVIEW_DATE, card.getNextReviewDate());
        values.put(COLUMN_CARD_CORRECT_STREAK, card.getCorrectStreak());
        values.put(COLUMN_CARD_IS_LEARNED, card.isLearned() ? 1 : 0);
        values.put(COLUMN_CARD_DECK_ID, deckId);

        long id = db.insert(TABLE_CARDS, null, values);
        card.setId(id);
        return id;
    }

    public List<Card> getCardsByDeck(long deckId) {
        List<Card> cards = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CARDS, null, COLUMN_CARD_DECK_ID + " = ?",
                new String[]{String.valueOf(deckId)}, null, null, COLUMN_CARD_NEXT_REVIEW_DATE);

        if (cursor.moveToFirst()) {
            do {
                Card card = new Card();
                card.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_ID)));
                card.setFront(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_FRONT)));
                card.setBack(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_BACK)));
                card.setCurrentBox(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_CURRENT_BOX)));
                card.setLastReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_LAST_REVIEW_DATE)));
                card.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_NEXT_REVIEW_DATE)));
                card.setCorrectStreak(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_CORRECT_STREAK)));
                card.setLearned(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_IS_LEARNED)) == 1);
                cards.add(card);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return cards;
    }

    public List<Card> getDueCards(long deckId) {
        List<Card> dueCards = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTime = System.currentTimeMillis();

        Cursor cursor = db.query(TABLE_CARDS, null,
                COLUMN_CARD_DECK_ID + " = ? AND " + COLUMN_CARD_NEXT_REVIEW_DATE + " <= ? AND " + COLUMN_CARD_IS_LEARNED + " = 0",
                new String[]{String.valueOf(deckId), String.valueOf(currentTime)},
                null, null, COLUMN_CARD_NEXT_REVIEW_DATE);

        if (cursor.moveToFirst()) {
            do {
                Card card = new Card();
                card.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_ID)));
                card.setFront(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_FRONT)));
                card.setBack(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_BACK)));
                card.setCurrentBox(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_CURRENT_BOX)));
                card.setLastReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_LAST_REVIEW_DATE)));
                card.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_NEXT_REVIEW_DATE)));
                card.setCorrectStreak(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_CORRECT_STREAK)));
                card.setLearned(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_IS_LEARNED)) == 1);
                dueCards.add(card);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return dueCards;
    }

    public void updateCard(Card card) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CARD_CURRENT_BOX, card.getCurrentBox());
        values.put(COLUMN_CARD_LAST_REVIEW_DATE, card.getLastReviewDate());
        values.put(COLUMN_CARD_NEXT_REVIEW_DATE, card.getNextReviewDate());
        values.put(COLUMN_CARD_CORRECT_STREAK, card.getCorrectStreak());
        values.put(COLUMN_CARD_IS_LEARNED, card.isLearned() ? 1 : 0);

        db.update(TABLE_CARDS, values, COLUMN_CARD_ID + " = ?",
                new String[]{String.valueOf(card.getId())});
    }

    public void deleteCard(long cardId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CARDS, COLUMN_CARD_ID + " = ?",
                new String[]{String.valueOf(cardId)});
    }

    public int getCardCount(long deckId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CARDS + " WHERE " + COLUMN_CARD_DECK_ID + " = ?",
                new String[]{String.valueOf(deckId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public void updateDeckStats(long deckId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) as total, SUM(CASE WHEN " + COLUMN_CARD_IS_LEARNED + " = 1 THEN 1 ELSE 0 END) as learned " +
                "FROM " + TABLE_CARDS + " WHERE " + COLUMN_CARD_DECK_ID + " = ?",
                new String[]{String.valueOf(deckId)});

        if (cursor.moveToFirst()) {
            int total = cursor.getInt(cursor.getColumnIndexOrThrow("total"));
            int learned = cursor.getInt(cursor.getColumnIndexOrThrow("learned"));

            ContentValues values = new ContentValues();
            values.put(COLUMN_DECK_TOTAL_CARDS, total);
            values.put(COLUMN_DECK_LEARNED_CARDS, learned);

            db.update(TABLE_DECKS, values, COLUMN_DECK_ID + " = ?",
                    new String[]{String.valueOf(deckId)});
        }
        cursor.close();
    }
}