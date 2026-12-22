import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { TournamentService, TournamentSummary } from './tournament.service';

interface TournamentResult {
    playerId: string;
    playerTag?: string;
    placement: number | null;
    points?: number;
}

@Component({
    selector: 'app-tournament-detail',
    templateUrl: './tournament-detail.component.html'
})
export class TournamentDetailComponent implements OnInit {
    tournamentId!: string;
    tournament?: TournamentSummary;
    results: TournamentResult[] = [];
    totalRecords = 0;
    loading = false;

    constructor(private route: ActivatedRoute, private service: TournamentService) {}

    ngOnInit(): void {
        this.tournamentId = this.route.snapshot.paramMap.get('id') || '';
        if (this.tournamentId) {
            this.service.getTournament(this.tournamentId).subscribe({
                next: t => this.tournament = t,
                error: () => this.tournament = undefined
            });
        }
        this.loadResults({ first: 0, rows: 10 });
    }

    loadResults(event: any) {
        if (!this.tournamentId) return;
        this.loading = true;
        const page = Math.floor((event.first || 0) / (event.rows || 10));
        const size = event.rows || 10;
        let sortParam: string | undefined;
        if (event.sortField) {
            const dir = event.sortOrder === -1 ? 'desc' : 'asc';
            const fieldMap: Record<string, string> = { playerTag: 'player.tag', placement: 'placement' };
            const serverField = fieldMap[event.sortField] || event.sortField;
            sortParam = `${serverField},${dir}`;
        }

        this.service.getTournamentResults(this.tournamentId, page, size, sortParam, event.filters).subscribe({
            next: res => {
                this.results = res.content || [];
                this.totalRecords = res.totalElements || 0;
                this.loading = false;
            },
            error: () => this.loading = false
        });
    }

    trackBy(_: number, r: TournamentResult) { return r.playerId; }
}
