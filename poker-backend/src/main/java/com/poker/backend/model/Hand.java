package com.poker.backend.model;

import java.util.List;

public class Hand {
    private List<Card> cards;

    public Hand() {}

    public Hand(List<Card> cards) {
        this.cards = cards;
    }

    public List<Card> getCards() { return cards; }
    public void setCards(List<Card> cards) { this.cards = cards; }
}

