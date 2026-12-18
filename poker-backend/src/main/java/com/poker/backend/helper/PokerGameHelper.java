package com.poker.backend.helper;

import com.poker.backend.model.Card;
import com.poker.backend.model.Hand;

import java.util.*;

public class PokerGameHelper {
    private final Hand hand1;
    private final Hand hand2;

    public PokerGameHelper(Hand hand1, Hand hand2) {
        this.hand1 = hand1;
        this.hand2 = hand2;
    }

    // Returns: 0 = Tie, 1 = Hand 1 wins, 2 = Hand 2 wins
    public int evaluate() {
        List<Integer> score1 = getHandScore(hand1);
        List<Integer> score2 = getHandScore(hand2);

        for (int i = 0; i < score1.size(); i++) {
            if (score1.get(i) > score2.get(i)) {
                return 1;
            } else if (score2.get(i) > score1.get(i)) {
                return 2;
            }
        }
        return 0;
    }

    // Builds a score list: [HandRank (9 to 1), TieBreaker1, TieBreaker2, ...]
    private List<Integer> getHandScore(Hand hand) {
        List<Card> cards = new ArrayList<>(hand.getCards());
        // Sort cards from highest rank to lowest rank (e.g., 14 down to 2)
        cards.sort((a, b) -> Integer.compare(b.getRank(), a.getRank()));

        List<Integer> ranks = new ArrayList<>();
        for (Card card : cards) {
            ranks.add(card.getRank());
        }

        boolean flush = isFlush(cards);
        boolean straight = isStraight(ranks);

        // Handle Ace-low straight (A, 5, 4, 3, 2 -> treat Ace as 1 for tie-breaking)
        if (ranks.equals(Arrays.asList(14, 5, 4, 3, 2))) {
            straight = true;
            ranks = Arrays.asList(5, 4, 3, 2, 1);
        }

        // Count how many times each rank appears
        Map<Integer, Integer> rankCounts = new HashMap<>();
        for (int rank : ranks) {
            rankCounts.put(rank, rankCounts.getOrDefault(rank, 0) + 1);
        }

        // Sort unique ranks by frequency first (e.g., 3-of-a-kind before pair), then by card value
        List<Integer> uniqueRanks = new ArrayList<>(rankCounts.keySet());
        uniqueRanks.sort((r1, r2) -> {
            int countCompare = Integer.compare(rankCounts.get(r2), rankCounts.get(r1));
            if (countCompare != 0) {
                return countCompare;
            }
            return Integer.compare(r2, r1);
        });

        int topCount = rankCounts.get(uniqueRanks.get(0));
        int secondCount = uniqueRanks.size() > 1 ? rankCounts.get(uniqueRanks.get(1)) : 0;

        int handRank;
        if (straight && flush) {
            handRank = 9; // Straight Flush
        } else if (topCount == 4) {
            handRank = 8; // Four of a Kind
        } else if (topCount == 3 && secondCount == 2) {
            handRank = 7; // Full House
        } else if (flush) {
            handRank = 6; // Flush
        } else if (straight) {
            handRank = 5; // Straight
        } else if (topCount == 3) {
            handRank = 4; // Three of a Kind
        } else if (topCount == 2 && secondCount == 2) {
            handRank = 3; // Two Pair
        } else if (topCount == 2) {
            handRank = 2; // One Pair
        } else {
            handRank = 1; // High Card
        }

        // Combine the main hand rank with the ordered tie-breaker ranks
        List<Integer> score = new ArrayList<>();
        score.add(handRank);
        score.addAll(uniqueRanks);
        return score;
    }

    // Checks if all 5 cards have the exact same suit
    private boolean isFlush(List<Card> cards) {
        Object firstSuit = cards.get(0).getSuit();
        for (Card card : cards) {
            if (!Objects.equals(card.getSuit(), firstSuit)) {
                return false;
            }
        }
        return true;
    }

    // Checks if sorted descending ranks go down by 1 each step (e.g., 10, 9, 8, 7, 6)
    private boolean isStraight(List<Integer> descRanks) {
        for (int i = 0; i < descRanks.size() - 1; i++) {
            if (descRanks.get(i) - descRanks.get(i + 1) != 1) {
                return false;
            }
        }
        return true;
    }
}
