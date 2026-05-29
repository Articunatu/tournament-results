import { Component, OnInit } from '@angular/core';
import { LazyLoadEvent } from 'primeng/api';
import { RankingService, PlayerRankingRow } from './ranking.service';

@Component({
    selector: 'app-ranking',
    templateUrl: './ranking.component.html'
})
export class RankingComponent implements OnInit {
    startDate = '';
    endDate = '';
    players: PlayerRankingRow[] = [];
    totalRecords = 0;
    loading = false;

    constructor(private service: RankingService) {}

    ngOnInit(): void {
        const now = new Date();
        this.endDate = now.toISOString().slice(0,10);
        const prior = new Date(); prior.setMonth(prior.getMonth() - 3);
        this.startDate = prior.toISOString().slice(0,10);
        this.loadPlayers({ first: 0, rows: 10 });
    }

    loadPlayers(event: any) {
        if (!this.startDate || !this.endDate) return;
        this.loading = true;
        const page = Math.floor((event.first || 0) / (event.rows || 10));
        const size = event.rows || 10;
        let sortParam: string | undefined;
        if (event.sortField) {
            const dir = event.sortOrder === -1 ? 'desc' : 'asc';
            sortParam = `${event.sortField},${dir}`;
        }

        this.service.getPlayerRanking(this.startDate, this.endDate, page, size, sortParam).subscribe(res => {
            this.players = res.content || [];
            this.totalRecords = res.totalElements || 0;
            this.loading = false;
        }, () => this.loading = false);
    }

    trackBy(_: number, p: PlayerRankingRow) { return p.playerId; }
}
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
