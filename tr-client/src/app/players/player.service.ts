import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Page } from '../shared/page.model';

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
    private base = '/api/players';

    constructor(private http: HttpClient) {}

    getPlayers(page: number, size: number, sort?: string): Observable<Page<PlayerSummary>> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) {
            params = params.set('sort', sort);
        }
        return this.http.get<Page<PlayerSummary>>(this.base, { params });
    }

    getPlayer(playerId: string): Observable<PlayerSummary> {
        return this.http.get<PlayerSummary>(`${this.base}/${playerId}`);
    }

    getPlayerResults(playerId: string, page: number, size: number, sort?: string): Observable<Page<PlayerResult>> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) {
            params = params.set('sort', sort);
        }
        return this.http.get<Page<PlayerResult>>(`${this.base}/${playerId}/results`, { params });
    }
}
