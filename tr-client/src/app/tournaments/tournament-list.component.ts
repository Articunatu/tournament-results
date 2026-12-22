import { Component, OnInit } from '@angular/core';
import { TournamentService, TournamentSummary } from './tournament.service';

@Component({
    selector: 'app-tournament-list',
    templateUrl: './tournament-list.component.html'
})
export class TournamentListComponent implements OnInit {
    tournaments: TournamentSummary[] = [];
    totalRecords = 0;
    loading = false;
    rowsOptions = [5,10,20];

    constructor(private service: TournamentService) {}

    ngOnInit(): void {
        this.loadTournaments({ first: 0, rows: 10 });
    }

    loadTournaments(event: any) {
        this.loading = true;
        const page = Math.floor((event.first || 0) / (event.rows || 10));
        const size = event.rows || 10;
        let sortParam: string | undefined;
        if (event.sortField) {
            const dir = event.sortOrder === -1 ? 'desc' : 'asc';
            sortParam = `${event.sortField},${dir}`;
        }

        this.service.getTournaments(page, size, sortParam, event.filters).subscribe({
            next: res => {
                this.tournaments = res.content || [];
                this.totalRecords = res.totalElements || 0;
                this.loading = false;
            },
            error: () => this.loading = false
        });
    }

    trackBy(_: number, t: TournamentSummary) { return t.id; }
}
