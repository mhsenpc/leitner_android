package sibpardazan.gharb.leitner.models;

public class Card {
    private long id;
    private String word;
    private String translation;
    private String example;
    private int level;
    private long nextReviewDate;
    private long addedDate;
    private String language;

    public Card() {
        this.level = 1;
        this.addedDate = System.currentTimeMillis();
        this.nextReviewDate = System.currentTimeMillis() + (1 * 24 * 60 * 60 * 1000L); // Tomorrow
        this.language = "english";
    }

    public Card(String word, String translation, String example, String language) {
        this();
        this.word = word;
        this.translation = translation;
        this.example = example;
        this.language = language;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, Math.min(6, level));
    }

    public long getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(long nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

    public long getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(long addedDate) {
        this.addedDate = addedDate;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public boolean isMastered() {
        return level >= 6;
    }

    public boolean isDueForReview() {
        return System.currentTimeMillis() >= nextReviewDate && !isMastered();
    }

    public void promoteCard() {
        if (level < 6) {
            level++;
            updateNextReviewDate();
        }
    }

    public void demoteCard() {
        level = 1;
        updateNextReviewDate();
    }

    public void keepAtCurrentLevel() {
        updateNextReviewDate();
    }

    private void updateNextReviewDate() {
        long currentTime = System.currentTimeMillis();
        long reviewInterval;

        switch (level) {
            case 1:
                reviewInterval = 1 * 24 * 60 * 60 * 1000L; // 1 day
                break;
            case 2:
                reviewInterval = 2 * 24 * 60 * 60 * 1000L; // 2 days
                break;
            case 3:
                reviewInterval = 4 * 24 * 60 * 60 * 1000L; // 4 days
                break;
            case 4:
                reviewInterval = 8 * 24 * 60 * 60 * 1000L; // 8 days
                break;
            case 5:
                reviewInterval = 16 * 24 * 60 * 60 * 1000L; // 16 days
                break;
            case 6:
                // Mastered words don't need review
                reviewInterval = Long.MAX_VALUE;
                break;
            default:
                reviewInterval = 1 * 24 * 60 * 60 * 1000L;
                break;
        }

        this.nextReviewDate = currentTime + reviewInterval;
    }

    public String getReviewIntervalDescription() {
        switch (level) {
            case 1: return "Review after 1 day";
            case 2: return "Review after 2 days";
            case 3: return "Review after 4 days";
            case 4: return "Review after 8 days";
            case 5: return "Review after 16 days";
            case 6: return "Mastered";
            default: return "Review after 1 day";
        }
    }
}