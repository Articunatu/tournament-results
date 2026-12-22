import { Component, OnInit } from '@angular/core';
import { PlayerService, PlayerSummary } from './player.service';

@Component({
    selector: 'app-player-list',
    templateUrl: './player-list.component.html'
})
export class PlayerListComponent implements OnInit {
    players: PlayerSummary[] = [];
    totalRecords = 0;
    loading = false;
    rowsOptions = [5, 10, 20];

    constructor(private playerService: PlayerService) {}

    ngOnInit(): void {
        this.loadPlayers({ first: 0, rows: 10 });
    }

    loadPlayers(event: any) {
        this.loading = true;
        const page = Math.floor((event.first || 0) / (event.rows || 10));
        const size = event.rows || 10;
        let sortParam: string | undefined;
        if (event.sortField) {
            const dir = event.sortOrder === -1 ? 'desc' : 'asc';
            sortParam = `${event.sortField},${dir}`;
        }

        this.playerService.getPlayers(page, size, sortParam, event.filters).subscribe({
            next: res => {
                this.players = res.content || [];
                this.totalRecords = res.totalElements || 0;
                this.loading = false;
            },
            error: () => this.loading = false
        });
    }

    trackBy(_: number, p: PlayerSummary) { return p.id; }
}
