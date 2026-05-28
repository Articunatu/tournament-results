import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TournamentSummary {
    id: string;
    name?: string;
    date?: string;
    type?: string;
}

@Injectable({ providedIn: 'root' })
export class TournamentService {
    private base = '/api/tournaments';

    constructor(private http: HttpClient) {}

    getTournaments(page: number, size: number, sort?: string): Observable<any> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) { params = params.set('sort', sort); }
        return this.http.get<any>(this.base, { params });
    }

    getTournament(id: string): Observable<TournamentSummary> {
        return this.http.get<TournamentSummary>(`${this.base}/${id}`);
    }

    getTournamentResults(tournamentId: string, page: number, size: number, sort?: string): Observable<any> {
        let params = new HttpParams().set('page', String(page)).set('size', String(size));
        if (sort) { params = params.set('sort', sort); }
        return this.http.get<any>(`${this.base}/${tournamentId}/results`, { params });
    }
}
