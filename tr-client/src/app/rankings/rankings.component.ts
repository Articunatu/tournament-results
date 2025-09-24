import { Component } from '@angular/core';

interface Player {
  id: number;
  name: string;
  results: { [tournament: string]: number };
}

@Component({
  selector: 'app-scoreboard',
  templateUrl: './rankings.component.html',
  styleUrls: ['./rankings.component.scss']
})

export class RankingsComponent {
  tournaments: string[] = ['Tourney A', 'Tourney B', 'Tourney C', 'Tourney D'];

  players: Player[] = [
    { id: 1, name: 'Alice',  results: { 'Tourney A': 10, 'Tourney B': 5,  'Tourney C': 7 } },
    { id: 2, name: 'Bob',    results: { 'Tourney A': 8,  'Tourney B': 12, 'Tourney D': 3 } },
    { id: 3, name: 'Charlie',results: { 'Tourney B': 6,  'Tourney C': 4,  'Tourney D': 9 } },
  ];

  getSum(player: Player): number {
    let total = 0;
    for (const t of this.tournaments) {
      total += (player.results[t] || 0);
    }
    return total;
  }

  trackByPlayer(_: number, p: Player) {
    return p.id;
  }
}
