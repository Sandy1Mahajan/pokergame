package com.poker.backend.service;

import com.poker.backend.helper.PokerGameHelper;
import com.poker.backend.model.Hand;
import org.springframework.stereotype.Service;

@Service
public class PokerService {

    public int getResult(Hand hand1, Hand hand2) {
        if (hand1 == null || hand2 == null ||
                hand1.getCards() == null || hand2.getCards() == null ||
                hand1.getCards().size() != 5 || hand2.getCards().size() != 5) {
            throw new IllegalArgumentException("Each hand must contain exactly 5 cards.");
        }
        PokerGameHelper game = new PokerGameHelper(hand1, hand2);
        return game.evaluate();
    }
}
