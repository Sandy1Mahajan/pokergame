package com.poker.backend.model;
/* study lombok */
public class Card {
    private char suit; // 'H', 'D', 'C', 'S'
    private int rank;  // 2 to 14 (14 = Ace)

    public Card() {}

    public Card(char suit, int rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public char getSuit() { return suit; }
    public void setSuit(char suit) { this.suit = suit; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
}
