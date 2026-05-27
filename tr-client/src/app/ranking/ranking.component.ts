import { Component, OnInit } from '@angular/core';

interface Player {
  id: number;
  name: string;
  results: { [tournament: string]: number };
  total?: number;
}

@Component({
  selector: 'app-ranking',
  templateUrl: './ranking.component.html'
})
export class RankingComponent {
  tournaments: string[] = ['Tourney A', 'Tourney B', 'Tourney C', 'Tourney D'];

  players: Player[] = [
    { id: 1, name: 'Alice',  results: { 'Tourney A': 10, 'Tourney B': 5,  'Tourney C': 7 } },
    { id: 2, name: 'Bob',    results: { 'Tourney A': 8,  'Tourney B': 12, 'Tourney D': 3 } },
    { id: 3, name: 'Charlie',results: { 'Tourney B': 6,  'Tourney C': 4,  'Tourney D': 9 } },
  ];

  ngOnInit(): void {
    this.updateTotals();
  }

  updateTotals(): void {
    this.players.forEach(p => (p as any).total = this.getSum(p));
  }

  rowsOptions = [5, 10, 20];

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
