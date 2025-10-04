package sibpardazan.gharb.leitner.models;

public class Card {
    private long id;
    private String front;
    private String back;
    private int currentBox;
    private long lastReviewDate;
    private long nextReviewDate;
    private int correctStreak;
    private boolean isLearned;

    public Card() {
        this.currentBox = 1;
        this.lastReviewDate = 0;
        this.nextReviewDate = System.currentTimeMillis();
        this.correctStreak = 0;
        this.isLearned = false;
    }

    public Card(String front, String back) {
        this();
        this.front = front;
        this.back = back;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFront() {
        return front;
    }

    public void setFront(String front) {
        this.front = front;
    }

    public String getBack() {
        return back;
    }

    public void setBack(String back) {
        this.back = back;
    }

    public int getCurrentBox() {
        return currentBox;
    }

    public void setCurrentBox(int currentBox) {
        this.currentBox = Math.max(1, Math.min(5, currentBox));
    }

    public long getLastReviewDate() {
        return lastReviewDate;
    }

    public void setLastReviewDate(long lastReviewDate) {
        this.lastReviewDate = lastReviewDate;
    }

    public long getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(long nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

    public int getCorrectStreak() {
        return correctStreak;
    }

    public void setCorrectStreak(int correctStreak) {
        this.correctStreak = correctStreak;
    }

    public boolean isLearned() {
        return isLearned;
    }

    public void setLearned(boolean learned) {
        isLearned = learned;
    }

    public void promoteCard() {
        if (currentBox < 5) {
            currentBox++;
            correctStreak++;
            updateNextReviewDate();

            if (currentBox == 5 && correctStreak >= 3) {
                isLearned = true;
            }
        }
    }

    public void demoteCard() {
        if (currentBox > 1) {
            currentBox--;
        }
        correctStreak = 0;
        isLearned = false;
        updateNextReviewDate();
    }

    private void updateNextReviewDate() {
        long currentTime = System.currentTimeMillis();
        long reviewInterval;

        switch (currentBox) {
            case 1:
                reviewInterval = 1 * 24 * 60 * 60 * 1000L; // 1 day
                break;
            case 2:
                reviewInterval = 3 * 24 * 60 * 60 * 1000L; // 3 days
                break;
            case 3:
                reviewInterval = 7 * 24 * 60 * 60 * 1000L; // 1 week
                break;
            case 4:
                reviewInterval = 14 * 24 * 60 * 60 * 1000L; // 2 weeks
                break;
            case 5:
                reviewInterval = 30 * 24 * 60 * 60 * 1000L; // 1 month
                break;
            default:
                reviewInterval = 1 * 24 * 60 * 60 * 1000L;
                break;
        }

        this.nextReviewDate = currentTime + reviewInterval;
    }

    public boolean isDueForReview() {
        return System.currentTimeMillis() >= nextReviewDate && !isLearned;
    }
}