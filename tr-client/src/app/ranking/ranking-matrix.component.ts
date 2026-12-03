import { Component, OnDestroy, OnInit } from '@angular/core';
import { TablePageEvent } from 'primeng/table';
import { Subscription } from 'rxjs';
import { dateRangeError } from './ranking-date-range';
import { RankingMatrixPlayer, RankingMatrixTournament, RankingService } from './ranking.service';

@Component({
    selector: 'app-ranking-matrix',
    templateUrl: './ranking-matrix.component.html'
})
export class RankingMatrixComponent implements OnInit, OnDestroy {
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

    private filters?: {
        start: string;
        end: string;
        tournamentSort: string;
        tournamentDir: string;
        playerSort: string;
        playerDir: string;
    };
    private request?: Subscription;

    constructor(private service: RankingService) {}

    ngOnInit(): void {
        this.endDate = new Date().toISOString().slice(0, 10);
        this.startDate = '2003-01-01';
        this.loadMatrix();
    }

    ngOnDestroy(): void {
        this.request?.unsubscribe();
    }

    loadMatrix(): void {
        this.filterError = dateRangeError(this.startDate, this.endDate);
        if (this.filterError) return;

        this.filters = {
            start: this.startDate,
            end: this.endDate,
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

    onPlayerPage(event: TablePageEvent): void {
        this.playerPage = event.rows === this.playerSize ? Math.floor(event.first / event.rows) : 0;
        this.playerSize = event.rows;
        this.fetchPage();
    }

    private fetchPage(): void {
        if (!this.filters) return;

        this.request?.unsubscribe();
        this.loading = true;
        this.loadFailed = false;
        const { start, end, tournamentSort, tournamentDir, playerSort, playerDir } = this.filters;

        this.request = this.service.getRankingMatrix(
            start, end, this.tournamentPage, this.tournamentSize, this.playerPage, this.playerSize,
            tournamentSort, tournamentDir, playerSort, playerDir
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
