package sibpardazan.gharb.leitner.models;

import java.util.ArrayList;
import java.util.List;

public class Deck {
    private long id;
    private String name;
    private String description;
    private long createdDate;
    private int totalCards;
    private int learnedCards;

    public Deck() {
        this.createdDate = System.currentTimeMillis();
        this.totalCards = 0;
        this.learnedCards = 0;
    }

    public Deck(String name, String description) {
        this();
        this.name = name;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(long createdDate) {
        this.createdDate = createdDate;
    }

    public int getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(int totalCards) {
        this.totalCards = totalCards;
    }

    public int getLearnedCards() {
        return learnedCards;
    }

    public void setLearnedCards(int learnedCards) {
        this.learnedCards = learnedCards;
    }

    public void incrementTotalCards() {
        this.totalCards++;
    }

    public void decrementTotalCards() {
        if (this.totalCards > 0) {
            this.totalCards--;
        }
    }

    public void incrementLearnedCards() {
        if (this.learnedCards < this.totalCards) {
            this.learnedCards++;
        }
    }

    public void decrementLearnedCards() {
        if (this.learnedCards > 0) {
            this.learnedCards--;
        }
    }

    public double getProgressPercentage() {
        if (totalCards == 0) return 0.0;
        return (double) learnedCards / totalCards * 100;
    }

    public int getDueCardsCount(List<Card> cards) {
        int dueCount = 0;
        for (Card card : cards) {
            if (card.isDueForReview()) {
                dueCount++;
            }
        }
        return dueCount;
    }
}