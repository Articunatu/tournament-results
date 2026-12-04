import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Page } from '../shared/page.model';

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
    private base = '/api/rankings/players';

    constructor(private http: HttpClient) {}

    getPlayerRanking(start: string, end: string, page: number, size: number, sort?: string): Observable<Page<PlayerRankingRow>> {
        let params = new HttpParams()
            .set('start', start)
            .set('end', end)
            .set('page', String(page))
            .set('size', String(size));
        if (sort) { params = params.set('sort', sort); }
        return this.http.get<Page<PlayerRankingRow>>(this.base, { params });
    }

    getRankingMatrix(start: string, end: string, tournamentPage: number, tournamentSize: number, playerPage: number, playerSize: number, tournamentSort?: string, tournamentDir?: string, playerSort?: string, playerDir?: string): Observable<RankingMatrixResponse> {
        let params = new HttpParams()
            .set('start', start)
            .set('end', end)
            .set('tournamentPage', String(tournamentPage))
            .set('tournamentSize', String(tournamentSize))
            .set('playerPage', String(playerPage))
            .set('playerSize', String(playerSize));
        if (tournamentSort) params = params.set('tournamentSort', tournamentSort);
        if (tournamentDir) params = params.set('tournamentDir', tournamentDir);
        if (playerSort) params = params.set('playerSort', playerSort);
        if (playerDir) params = params.set('playerDir', playerDir);
        return this.http.get<RankingMatrixResponse>('/api/rankings/matrix', { params });
    }
}
