import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PokerService, BackendCard } from '../services/poker.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './home.html',
  styleUrl: './home.scss'
})
export class Home implements OnInit {
  private pokerService = inject(PokerService);
  private cdr = inject(ChangeDetectorRef);

  blackCards: string[] = [];
  whiteCards: string[] = [];

  gameStarted = false;
  loading = false;

  result = '';
  message = '';

  ngOnInit() {
    this.newGame();
  }

  // Calls GET http://localhost:8080/api/poker/result to deal two newly shuffled hands
  newGame() {
    this.loading = true;
    this.result = '';
    this.message = '';

    this.pokerService.getNewShuffledGame().subscribe({
      next: (data) => {
        this.blackCards = data.hand1.map(card => this.toUiCardString(card));
        this.whiteCards = data.hand2.map(card => this.toUiCardString(card));
        this.gameStarted = true;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error fetching shuffled hands from backend:', error);
        this.loading = false;
        this.result = 'Connection Error';
        this.message = 'Make sure Spring Boot is running on port 8080 with @CrossOrigin enabled.';
        this.cdr.detectChanges();
      }
    });
  }

  // Calls POST http://localhost:8080/api/poker/result to evaluate the displayed hands
  compareHands() {
    if (!this.gameStarted) {
      return;
    }

    const hand1: BackendCard[] = this.blackCards.map(card => this.toBackendCard(card));
    const hand2: BackendCard[] = this.whiteCards.map(card => this.toBackendCard(card));

    this.loading = true;
    this.pokerService.compareHands(hand1, hand2).subscribe({
      next: (resultCode) => {
        this.loading = false;
        if (resultCode === 1) {
          this.result = 'Player 1 Wins!';
          this.message = 'Black has the better poker hand.';
        } else if (resultCode === 2) {
          this.result = 'Player 2 Wins!';
          this.message = 'White has the better poker hand.';
        } else {
          this.result = "It's a Tie!";
          this.message = 'Both players have equal poker hands.';
        }
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error comparing hands on backend:', error);
        this.loading = false;
        this.result = 'Evaluation Error';
        this.message = 'Could not evaluate hands on the backend.';
        this.cdr.detectChanges();
      }
    });
  }

  // Converts backend { suit: 'H', rank: 14 } -> UI string 'AH'
  private toUiCardString(card: BackendCard): string {
    const rankMap: { [key: number]: string } = {
      14: 'A',
      13: 'K',
      12: 'Q',
      11: 'J'
    };
    const rankStr = rankMap[card.rank] || String(card.rank);
    return `${rankStr}${card.suit}`;
  }

  // Converts UI string 'AH' -> backend { suit: 'H', rank: 14 }
  private toBackendCard(card: string): BackendCard {
    const suit = card.slice(-1).toUpperCase();
    const rankStr = card.slice(0, -1).toUpperCase();
    const rankMap: { [key: string]: number } = {
      A: 14,
      K: 13,
      Q: 12,
      J: 11
    };
    const rank = rankMap[rankStr] || Number(rankStr);
    return { suit, rank };
  }

  // Existing UI display helpers used by home.html
  getRank(card: string): string {
    return card.slice(0, -1);
  }

  getSuit(card: string): string {
    const suit = card.slice(-1).toUpperCase();
    const suits: { [key: string]: string } = {
      H: '♥',
      D: '♦',
      C: '♣',
      S: '♠'
    };
    return suits[suit] || suit;
  }

  isRed(card: string): boolean {
    const suit = card.slice(-1).toUpperCase();
    return suit === 'H' || suit === 'D';
  }
}
