package sibpardazan.gharb.leitner.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import sibpardazan.gharb.leitner.models.Card;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "leitner.db";
    private static final int DATABASE_VERSION = 2;

    // Words table (renamed from cards)
    private static final String TABLE_WORDS = "words";
    private static final String COLUMN_WORD_ID = "id";
    private static final String COLUMN_WORD_TEXT = "word";
    private static final String COLUMN_TRANSLATION = "translation";
    private static final String COLUMN_EXAMPLE = "example";
    private static final String COLUMN_LEVEL = "level";
    private static final String COLUMN_NEXT_REVIEW_DATE = "next_review_date";
    private static final String COLUMN_ADDED_DATE = "added_date";
    private static final String COLUMN_LANGUAGE = "language";

    // Settings table
    private static final String TABLE_SETTINGS = "settings";
    private static final String COLUMN_SETTING_KEY = "key";
    private static final String COLUMN_SETTING_VALUE = "value";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_WORDS_TABLE = "CREATE TABLE " + TABLE_WORDS + "("
                + COLUMN_WORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_WORD_TEXT + " TEXT NOT NULL,"
                + COLUMN_TRANSLATION + " TEXT NOT NULL,"
                + COLUMN_EXAMPLE + " TEXT,"
                + COLUMN_LEVEL + " INTEGER DEFAULT 1,"
                + COLUMN_NEXT_REVIEW_DATE + " INTEGER,"
                + COLUMN_ADDED_DATE + " INTEGER,"
                + COLUMN_LANGUAGE + " TEXT DEFAULT 'english'" + ")";

        String CREATE_SETTINGS_TABLE = "CREATE TABLE " + TABLE_SETTINGS + "("
                + COLUMN_SETTING_KEY + " TEXT PRIMARY KEY,"
                + COLUMN_SETTING_VALUE + " TEXT" + ")";

        db.execSQL(CREATE_WORDS_TABLE);
        db.execSQL(CREATE_SETTINGS_TABLE);

        createDefaultSettings(db);
    }

    private void createDefaultSettings(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_SETTING_KEY, "ui_language");
        values.put(COLUMN_SETTING_VALUE, "persian");
        db.insert(TABLE_SETTINGS, null, values);

        values.put(COLUMN_SETTING_KEY, "daily_limit");
        values.put(COLUMN_SETTING_VALUE, "20");
        db.insert(TABLE_SETTINGS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORDS);
            db.execSQL("DROP TABLE IF EXISTS settings");
            onCreate(db);
        }
    }

    // Word operations
    public long insertWord(Card word) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WORD_TEXT, word.getWord());
        values.put(COLUMN_TRANSLATION, word.getTranslation());
        values.put(COLUMN_EXAMPLE, word.getExample());
        values.put(COLUMN_LEVEL, word.getLevel());
        values.put(COLUMN_NEXT_REVIEW_DATE, word.getNextReviewDate());
        values.put(COLUMN_ADDED_DATE, word.getAddedDate());
        values.put(COLUMN_LANGUAGE, word.getLanguage());

        long id = db.insert(TABLE_WORDS, null, values);
        word.setId(id);
        return id;
    }

    public List<Card> getAllWords() {
        List<Card> words = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_WORDS, null, null, null, null, null, COLUMN_WORD_TEXT);

        if (cursor.moveToFirst()) {
            do {
                Card word = new Card();
                word.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)));
                word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD_TEXT)));
                word.setTranslation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATION)));
                word.setExample(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)));
                word.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)));
                word.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NEXT_REVIEW_DATE)));
                word.setAddedDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ADDED_DATE)));
                word.setLanguage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LANGUAGE)));
                words.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return words;
    }

    public List<Card> getWordsByLevel(int level) {
        List<Card> words = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_WORDS, null, COLUMN_LEVEL + " = ?",
                new String[]{String.valueOf(level)}, null, null, COLUMN_WORD_TEXT);

        if (cursor.moveToFirst()) {
            do {
                Card word = new Card();
                word.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)));
                word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD_TEXT)));
                word.setTranslation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATION)));
                word.setExample(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)));
                word.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)));
                word.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NEXT_REVIEW_DATE)));
                word.setAddedDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ADDED_DATE)));
                word.setLanguage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LANGUAGE)));
                words.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return words;
    }

    public List<Card> getDueWords() {
        List<Card> dueWords = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTime = System.currentTimeMillis();

        Cursor cursor = db.query(TABLE_WORDS, null,
                COLUMN_NEXT_REVIEW_DATE + " <= ? AND " + COLUMN_LEVEL + " < 6",
                new String[]{String.valueOf(currentTime)},
                null, null, COLUMN_NEXT_REVIEW_DATE);

        if (cursor.moveToFirst()) {
            do {
                Card word = new Card();
                word.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)));
                word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD_TEXT)));
                word.setTranslation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATION)));
                word.setExample(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)));
                word.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)));
                word.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NEXT_REVIEW_DATE)));
                word.setAddedDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ADDED_DATE)));
                word.setLanguage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LANGUAGE)));
                dueWords.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return dueWords;
    }

    public List<Card> getDueWordsByLevel(int level) {
        List<Card> dueWords = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTime = System.currentTimeMillis();

        Cursor cursor = db.query(TABLE_WORDS, null,
                COLUMN_LEVEL + " = ? AND " + COLUMN_NEXT_REVIEW_DATE + " <= ?",
                new String[]{String.valueOf(level), String.valueOf(currentTime)},
                null, null, COLUMN_NEXT_REVIEW_DATE);

        if (cursor.moveToFirst()) {
            do {
                Card word = new Card();
                word.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_WORD_ID)));
                word.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD_TEXT)));
                word.setTranslation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSLATION)));
                word.setExample(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXAMPLE)));
                word.setLevel(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)));
                word.setNextReviewDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NEXT_REVIEW_DATE)));
                word.setAddedDate(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ADDED_DATE)));
                word.setLanguage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LANGUAGE)));
                dueWords.add(word);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return dueWords;
    }

    public void updateWord(Card word) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LEVEL, word.getLevel());
        values.put(COLUMN_NEXT_REVIEW_DATE, word.getNextReviewDate());

        db.update(TABLE_WORDS, values, COLUMN_WORD_ID + " = ?",
                new String[]{String.valueOf(word.getId())});
    }

    public void deleteWord(long wordId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_WORDS, COLUMN_WORD_ID + " = ?",
                new String[]{String.valueOf(wordId)});
    }

    public int getWordCountByLevel(int level) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORDS + " WHERE " + COLUMN_LEVEL + " = ?",
                new String[]{String.valueOf(level)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getMasteredWordCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORDS + " WHERE " + COLUMN_LEVEL + " >= 6",
                null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public int getTotalWordCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WORDS, null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Settings operations
    public String getSetting(String key) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SETTINGS, null, COLUMN_SETTING_KEY + " = ?",
                new String[]{key}, null, null, null);

        String value = null;
        if (cursor.moveToFirst()) {
            value = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SETTING_VALUE));
        }
        cursor.close();
        return value;
    }

    public void setSetting(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SETTING_VALUE, value);

        int rows = db.update(TABLE_SETTINGS, values, COLUMN_SETTING_KEY + " = ?",
                new String[]{key});

        if (rows == 0) {
            values.put(COLUMN_SETTING_KEY, key);
            db.insert(TABLE_SETTINGS, null, values);
        }
    }

    public int getDueTodayCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTime = System.currentTimeMillis();
        long tomorrow = currentTime + (24 * 60 * 60 * 1000L);

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_WORDS +
                " WHERE " + COLUMN_NEXT_REVIEW_DATE + " <= ? AND " + COLUMN_LEVEL + " < 6",
                new String[]{String.valueOf(tomorrow)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}