import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Player {
  id: number;
  name: string;
  cards: string[];
}

export interface BackendCard {
  suit: string; // 'H', 'D', 'C', 'S'
  rank: number; // 2 to 14
}

export interface ShuffledGameResponse {
  hand1: BackendCard[];
  hand2: BackendCard[];
  resultCode: number;
  winner: string;
}

@Injectable({
  providedIn: 'root'
})
export class PokerService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/poker/result';

  getNewShuffledGame(): Observable<ShuffledGameResponse> {
    return this.http.get<ShuffledGameResponse>(this.apiUrl);
  }

  compareHands(hand1: BackendCard[], hand2: BackendCard[]): Observable<number> {
    const payload = [
      { cards: hand1 },
      { cards: hand2 }
    ];
    return this.http.post<number>(this.apiUrl, payload);
  }
}
