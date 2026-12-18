package com.poker.backend.controller;

import com.poker.backend.model.Card;
import com.poker.backend.model.Hand;
import com.poker.backend.service.PokerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/poker")
@CrossOrigin(origins = "http://localhost:4200")
public class PokerController {

    private static final Logger logger = LoggerFactory.getLogger(PokerController.class);
    private final PokerService pokerService;

    public PokerController(PokerService pokerService) {
        this.pokerService = pokerService;
    }

    @GetMapping("/welcome")
    public String getWelcome() {
        logger.info("Welcome endpoint called");
        return "Welcome to Poker Game";
    }

    @GetMapping("/result")
    public ResponseEntity<Map<String, Object>> getShuffledResult() {
        // 1. Build a 52-card deck
        List<Card> deck = new ArrayList<>();
        char[] suits = {'H', 'D', 'C', 'S'};
        for (char suit : suits) {
            for (int rank = 2; rank <= 14; rank++) {
                deck.add(new Card(suit, rank));
            }
        }


        // 2. Shuffle the deck on every request
        Collections.shuffle(deck);

        // 3. Deal 5 cards to each hand
        Hand hand1 = new Hand();
        hand1.setCards(new ArrayList<>(deck.subList(0, 5)));

        Hand hand2 = new Hand();
        hand2.setCards(new ArrayList<>(deck.subList(5, 10)));

        // 4. Evaluate using PokerService
        int result = pokerService.getResult(hand1, hand2);
        String winner = switch (result) {
            case 1 -> "Hand 1 wins";
            case 2 -> "Hand 2 wins";
            default -> "Tie";
        };

        // 5. Build JSON response showing both hands and the winner
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("hand1", hand1.getCards());
        response.put("hand2", hand2.getCards());
        response.put("resultCode", result);
        response.put("winner", winner);

        logger.info("Shuffled GET evaluation result (0=Tie, 1=Hand1, 2=Hand2): {}", result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/result")
    public ResponseEntity<Integer> getResult(@RequestBody List<Hand> hands) {
        logger.info("Received request to evaluate {} hands", hands != null ? hands.size() : 0);
        if (hands == null || hands.size() != 2) {
            throw new IllegalArgumentException("Exactly two hands must be provided.");
        }
        int result = pokerService.getResult(hands.get(0), hands.get(1));
        logger.info("Evaluation result (0=Tie, 1=Hand1, 2=Hand2): {}", result);
        return ResponseEntity.ok(result);
    }
}
