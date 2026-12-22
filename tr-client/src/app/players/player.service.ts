import { filterRows, TableFilters } from '../shared/table-filters';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../shared/page.model';
import { paginate, sortRows, StaticResultsService } from '../shared/static-results.service';

export interface PlayerSummary {
    id: string;
    tag?: string;
    fullName?: string;
    totalPoints?: number;
}

export interface PlayerResult {
    id: string;
    tournamentId: string;
    tournamentName: string;
    tournamentDate?: string;
    placement: number | null;
    points: number;
}

@Injectable({ providedIn: 'root' })
export class PlayerService {
    constructor(private data: StaticResultsService) {}

    getPlayers(page: number, size: number, sort = 'totalPoints,desc', filters?: TableFilters): Observable<Page<PlayerSummary>> {
        return this.data.data$.pipe(map(data => {
            const totals = new Map<string, number>();
            for (const row of data.results) {
                totals.set(row.playerId, (totals.get(row.playerId) ?? 0) + row.points);
            }
            const rows = data.players.map(player => ({ ...player, totalPoints: totals.get(player.id) ?? 0 }));
            return paginate(sortRows(filterRows(rows, filters), sort, {
                totalPoints: player => player.totalPoints, tag: player => player.tag, fullName: player => player.fullName
            }), page, size);
        }));
    }

    getPlayer(playerId: string): Observable<PlayerSummary> {
        return this.data.data$.pipe(map(data => {
            const player = data.players.find(entry => entry.id === playerId);
            if (!player) throw new Error('Player not found');
            const totalPoints = data.results.filter(row => row.playerId === playerId)
                .reduce((total, row) => total + row.points, 0);
            return { ...player, totalPoints };
        }));
    }

    getPlayerResults(playerId: string, page: number, size: number, sort = 'tournament.date,desc', filters?: TableFilters): Observable<Page<PlayerResult>> {
        return this.data.data$.pipe(map(data => {
            const events = new Map(data.tournaments.map(event => [event.id, event]));
            const rows = data.results.filter(row => row.playerId === playerId).map(row => ({
                ...row,
                tournamentName: events.get(row.tournamentId)?.name ?? '',
                tournamentDate: events.get(row.tournamentId)?.date
            }));
            return paginate(sortRows(filterRows(rows, filters), sort, {
                'tournament.date': row => row.tournamentDate, 'tournament.name': row => row.tournamentName,
                placement: row => row.placement, points: row => row.points
            }), page, size);
        }));
    }
}
