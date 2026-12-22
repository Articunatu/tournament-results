import { Component, OnDestroy, OnInit } from '@angular/core';
import { TableLazyLoadEvent } from 'primeng/table';
import { Subscription } from 'rxjs';
import { dateRangeError } from './ranking-date-range';
import { PlayerRankingRow, RankingService } from './ranking.service';

@Component({
    selector: 'app-ranking',
    templateUrl: './ranking.component.html'
})
export class RankingComponent implements OnInit, OnDestroy {
    startDate = '2003-01-01';
    endDate = new Date().toISOString().slice(0, 10);
    players: PlayerRankingRow[] = [];
    totalRecords = 0;
    first = 0;
    rows = 10;
    loading = false;
    loadFailed = false;
    filterError = '';

    private appliedStart = this.startDate;
    private appliedEnd = this.endDate;
    private sort?: string;
    private tableFilters: TableLazyLoadEvent['filters'];
    private request?: Subscription;

    constructor(private service: RankingService) {}

    get datesChanged(): boolean {
        return this.startDate !== this.appliedStart || this.endDate !== this.appliedEnd;
    }

    ngOnInit(): void {
        this.applyDates();
    }

    ngOnDestroy(): void {
        this.request?.unsubscribe();
    }

    applyDates(): void {
        this.filterError = dateRangeError(this.startDate, this.endDate);
        if (this.filterError) return;

        this.appliedStart = this.startDate;
        this.appliedEnd = this.endDate;
        this.first = 0;
        this.fetchPage();
    }

    loadPlayers(event: TableLazyLoadEvent): void {
        const rows = event.rows || this.rows;
        this.first = rows === this.rows ? event.first ?? 0 : 0;
        this.rows = rows;
        this.tableFilters = event.filters;
        this.sort = typeof event.sortField === 'string'
            ? `${event.sortField},${event.sortOrder === -1 ? 'desc' : 'asc'}`
            : undefined;
        this.fetchPage();
    }

    private fetchPage(): void {
        this.request?.unsubscribe();
        this.loading = true;
        this.loadFailed = false;
        this.request = this.service.getPlayerRanking(
            this.appliedStart, this.appliedEnd, Math.floor(this.first / this.rows), this.rows, this.sort, this.tableFilters
        ).subscribe({
            next: response => {
                this.players = response.content;
                this.totalRecords = response.totalElements;
                this.loading = false;
            },
            error: () => {
                this.players = [];
                this.totalRecords = 0;
                this.loading = false;
                this.loadFailed = true;
            }
        });
    }
}
