import { filterRows, TableFilters } from '../shared/table-filters';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../shared/page.model';
import { paginate, sortRows, StaticResults, StaticResultsService } from '../shared/static-results.service';

export interface PlayerRankingRow {
    playerId: string;
    tag?: string;
    fullName?: string;
    points: number;
}

export interface RankingMatrixTournament {
    id: string;
    name?: string;
    date?: string;
    type?: string;
}

export interface RankingMatrixPlayer {
    playerId: string;
    tag?: string;
    fullName?: string;
    totalPoints: number;
    pointsByTournament: (number | null)[];
}

export interface RankingMatrixResponse {
    tournaments: Page<RankingMatrixTournament>;
    players: Page<RankingMatrixPlayer>;
}

@Injectable({ providedIn: 'root' })
export class RankingService {
    constructor(private data: StaticResultsService) {}

    getPlayerRanking(start: string, end: string, page: number, size: number, sort = 'points,desc', filters?: TableFilters): Observable<Page<PlayerRankingRow>> {
        return this.data.data$.pipe(map(data => {
            const { players } = this.rankPeriod(data, start, end);
            const rows = players.map(({ totalPoints, ...player }) => ({ ...player, points: totalPoints }));
            return paginate(sortRows(filterRows(rows, filters), sort, {
                points: player => player.points, tag: player => player.tag, fullName: player => player.fullName
            }), page, size);
        }));
    }

    getRankingMatrix(start: string, end: string, tournamentPage: number, tournamentSize: number, playerPage: number, playerSize: number,
        tournamentSort = 'date', tournamentDir = 'asc', playerSort = 'totalPoints', playerDir = 'desc', filters?: TableFilters): Observable<RankingMatrixResponse> {
        return this.data.data$.pipe(map(data => {
            const { players, tournaments, points } = this.rankPeriod(data, start, end);
            const sortedTournaments = sortRows(tournaments, `${tournamentSort},${tournamentDir}`, {
                date: event => event.date, name: event => event.name, type: event => event.type
            });
            const events = paginate(sortedTournaments, tournamentPage, tournamentSize);
            const ranked = sortRows(filterRows(players, filters), `${playerSort},${playerDir}`, {
                totalPoints: player => player.totalPoints, tag: player => player.tag
            });
            const page = paginate(ranked, playerPage, playerSize);
            return {
                tournaments: events,
                players: {
                    ...page,
                    content: page.content.map(player => ({
                        ...player,
                        pointsByTournament: events.content.map(event => points.get(player.playerId)?.get(event.id) ?? null)
                    }))
                }
            };
        }));
    }

    private rankPeriod(data: StaticResults, start: string, end: string) {
        const tournaments = data.tournaments.filter(event => event.date && event.date >= start && event.date <= end)
            .sort((a, b) => a.id.localeCompare(b.id));
        const ids = new Set(tournaments.map(event => event.id));
        const points = new Map<string, Map<string, number>>();
        for (const result of data.results) {
            if (!ids.has(result.tournamentId)) continue;
            const scores = points.get(result.playerId) ?? new Map<string, number>();
            scores.set(result.tournamentId, result.points);
            points.set(result.playerId, scores);
        }
        const players = data.players.filter(player => points.has(player.id)).map(player => ({
            playerId: player.id, tag: player.tag, fullName: player.fullName,
            totalPoints: [...points.get(player.id)!.values()].reduce((total, score) => total + score, 0)
        })).sort((a, b) => a.playerId.localeCompare(b.playerId));
        return { tournaments, players, points };
    }
}
