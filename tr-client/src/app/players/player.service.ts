import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PlayerSummary {
    id: string;
    tag?: string;
    fullName?: string;
    totalPoints?: number;
    }

    @Injectable({ providedIn: 'root' })
    export class PlayerService {
    private base = '/api/players';

    constructor(private http: HttpClient) {}

    getPlayers(page: number, size: number, sort?: string): Observable<any> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) {
        params = params.set('sort', sort);
        }
        return this.http.get<any>(this.base, { params });
    }

    getPlayer(playerId: string): Observable<PlayerSummary> {
        return this.http.get<PlayerSummary>(`${this.base}/${playerId}`);
    }

    getPlayerResults(playerId: string, page: number, size: number, sort?: string): Observable<any> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) {
            params = params.set('sort', sort);
        }
        return this.http.get<any>(`${this.base}/${playerId}/results`, { params });
    }
}
