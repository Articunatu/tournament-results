import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PlayerService } from './player.service';

interface PlayerResult {
    tournamentId: string;
    tournamentName: string;
    tournamentDate?: string;
    placement: number | null;
}

interface PlayerSummary {
    id: string;
    tag?: string;
    fullName?: string;
    totalPoints?: number;
}

@Component({
    selector: 'app-player-detail',
    templateUrl: './player-detail.component.html'
})
export class PlayerDetailComponent implements OnInit {
    playerId!: string;
    player?: PlayerSummary;
    results: PlayerResult[] = [];
    totalRecords = 0;
    loading = false;

    constructor(private route: ActivatedRoute, private service: PlayerService) {}

    ngOnInit(): void {
        this.playerId = this.route.snapshot.paramMap.get('id') || '';
        if (this.playerId) {
            this.service.getPlayer(this.playerId).subscribe({
                next: p => this.player = p,
                error: () => this.player = undefined
            });
        }
        this.loadResults({ first: 0, rows: 10 });
    }

    loadResults(event: any) {
        if (!this.playerId) return;
        this.loading = true;
        const page = Math.floor((event.first || 0) / (event.rows || 10));
        const size = event.rows || 10;
        // map client sort field to server property paths
        let sortParam: string | undefined;
        if (event.sortField) {
            const dir = event.sortOrder === 1 ? 'asc' : 'desc';
            const fieldMap: Record<string, string> = { tournamentDate: 'tournament.date', placement: 'placement', tournamentName: 'tournament.name' };
            const serverField = fieldMap[event.sortField] || event.sortField;
            sortParam = `${serverField},${dir}`;
        }

        this.service.getPlayerResults(this.playerId, page, size, sortParam).subscribe({
            next: res => {
                this.results = res.content || [];
                this.totalRecords = res.totalElements || 0;
                this.loading = false;
            },
            error: () => this.loading = false
        });
    }
}
