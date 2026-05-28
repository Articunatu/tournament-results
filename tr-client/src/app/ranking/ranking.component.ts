import { Component, OnInit } from '@angular/core';
import { PlayerService, PlayerSummary } from '../players/player.service';

@Component({
  selector: 'app-ranking',
  templateUrl: './ranking.component.html'
})
export class RankingComponent implements OnInit {
  tournaments: string[] = ['Tourney A', 'Tourney B', 'Tourney C', 'Tourney D'];

  players: PlayerSummary[] = [];
  totalRecords = 0;
  loading = false;
  rowsOptions = [5, 10, 20];

  constructor(private playerService: PlayerService) {}

  ngOnInit(): void {
    // initial load
    this.loadPlayers({ first: 0, rows: 5 });
  }

  loadPlayers(event: any) {
    this.loading = true;
    const page = Math.floor((event.first || 0) / (event.rows || 5));
    const size = event.rows || 5;
    let sortParam: string | undefined = undefined;
    if (event.sortField) {
      const dir = event.sortOrder === -1 ? 'desc' : 'asc';
      sortParam = `${event.sortField},${dir}`;
    }

    this.playerService.getPlayers(page, size, sortParam).subscribe(res => {
      this.players = res.content || [];
      this.totalRecords = res.totalElements || 0;
      this.loading = false;
    }, () => this.loading = false);
  }

  trackByPlayer(_: number, p: PlayerSummary) {
    return p.id;
  }

}
