import { filterRows, TableFilters } from '../shared/table-filters';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../shared/page.model';
import { paginate, sortRows, StaticResultsService } from '../shared/static-results.service';

export interface TournamentSummary {
    id: string;
    name?: string;
    date?: string;
    type?: string;
}

export interface TournamentResult {
    id: string;
    playerId: string;
    playerTag?: string;
    playerName?: string;
    placement: number | null;
    points?: number;
}

@Injectable({ providedIn: 'root' })
export class TournamentService {
    constructor(private data: StaticResultsService) {}

    getTournaments(page: number, size: number, sort = 'date,desc', filters?: TableFilters): Observable<Page<TournamentSummary>> {
        return this.data.data$.pipe(map(data =>
            paginate(sortRows(filterRows(data.tournaments, filters), sort, { date: row => row.date, name: row => row.name, type: row => row.type }), page, size)
        ));
    }

    getTournament(id: string): Observable<TournamentSummary> {
        return this.data.data$.pipe(map(data => {
            const event = data.tournaments.find(row => row.id === id);
            if (!event) throw new Error('Tournament not found');
            return event;
        }));
    }

    getTournamentResults(tournamentId: string, page: number, size: number, sort = 'placement,asc', filters?: TableFilters): Observable<Page<TournamentResult>> {
        return this.data.data$.pipe(map(data => {
            const players = new Map(data.players.map(player => [player.id, player]));
            const rows = data.results.filter(row => row.tournamentId === tournamentId).map(row => ({
                ...row,
                playerTag: players.get(row.playerId)?.tag,
                playerName: players.get(row.playerId)?.fullName
            }));
            return paginate(sortRows(filterRows(rows, filters), sort, {
                'player.tag': row => row.playerTag, placement: row => row.placement, points: row => row.points
            }), page, size);
        }));
    }
}
