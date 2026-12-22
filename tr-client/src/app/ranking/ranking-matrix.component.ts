import { Component, OnDestroy, OnInit } from '@angular/core';
import { TableLazyLoadEvent } from 'primeng/table';
import { Subscription } from 'rxjs';
import { atpPresentRange, dateRangeError } from './ranking-date-range';
import { RankingMatrixPlayer, RankingMatrixTournament, RankingService } from './ranking.service';

@Component({
    selector: 'app-ranking-matrix',
    templateUrl: './ranking-matrix.component.html'
})
export class RankingMatrixComponent implements OnInit, OnDestroy {
    period: 'atp' | 'year' | 'custom' = 'atp';
    year = new Date().getFullYear();
    readonly years = Array.from({ length: this.year - 2003 + 1 }, (_, index) => this.year - index);
    startDate = '';
    endDate = '';
    tournaments: RankingMatrixTournament[] = [];
    players: RankingMatrixPlayer[] = [];
    totalPlayers = 0;
    tournamentTotalPages = 0;
    loading = false;
    loadFailed = false;
    filterError = '';

    tournamentPage = 0;
    readonly tournamentSize = 10;
    playerPage = 0;
    playerSize = 20;
    tournamentSort = 'date';
    tournamentDir = 'asc';
    playerSort = 'totalPoints';
    playerDir = 'desc';

    filters?: {
        start: string;
        end: string;
        tournamentSort: string;
        tournamentDir: string;
        playerSort: string;
        playerDir: string;
    };
    private tableFilters: TableLazyLoadEvent['filters'];
    private request?: Subscription;

    constructor(private service: RankingService) {}

    ngOnInit(): void {
        this.loadMatrix();
    }

    ngOnDestroy(): void {
        this.request?.unsubscribe();
    }

    loadMatrix(): void {
        const { start, end } = this.selectedRange();
        this.filterError = dateRangeError(start, end);
        if (this.filterError) return;

        this.filters = {
            start,
            end,
            tournamentSort: this.tournamentSort,
            tournamentDir: this.tournamentDir,
            playerSort: this.playerSort,
            playerDir: this.playerDir
        };
        this.tournamentPage = 0;
        this.playerPage = 0;
        this.fetchPage();
    }

    onTournamentPage(page: number): void {
        if (page < 0 || page >= this.tournamentTotalPages) return;

        this.tournamentPage = page;
        this.fetchPage();
    }

    onPlayerPage(event: TableLazyLoadEvent): void {
        const rows = event.rows ?? this.playerSize;
        this.playerPage = rows === this.playerSize ? Math.floor((event.first ?? 0) / rows) : 0;
        this.playerSize = rows;
        this.tableFilters = event.filters;
        this.fetchPage();
    }

    private selectedRange(): { start: string; end: string } {
        switch (this.period) {
            case 'atp':
                return atpPresentRange(new Date());
            case 'year':
                return { start: `${this.year}-01-01`, end: `${this.year}-12-31` };
            case 'custom':
                return { start: this.startDate, end: this.endDate };
        }
    }

    private fetchPage(): void {
        if (!this.filters) return;

        this.request?.unsubscribe();
        this.loading = true;
        this.loadFailed = false;
        const { start, end, tournamentSort, tournamentDir, playerSort, playerDir } = this.filters;

        this.request = this.service.getRankingMatrix(
            start, end, this.tournamentPage, this.tournamentSize, this.playerPage, this.playerSize,
            tournamentSort, tournamentDir, playerSort, playerDir, this.tableFilters
        ).subscribe({
            next: response => {
                this.tournaments = response.tournaments.content;
                this.tournamentTotalPages = response.tournaments.totalPages;
                this.players = response.players.content;
                this.totalPlayers = response.players.totalElements;
                this.loading = false;
            },
            error: () => {
                this.tournaments = [];
                this.players = [];
                this.tournamentTotalPages = 0;
                this.totalPlayers = 0;
                this.loading = false;
                this.loadFailed = true;
            }
        });
    }
}
