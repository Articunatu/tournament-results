import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { shareReplay } from 'rxjs';
import { Page } from './page.model';

interface Player {
    id: string;
    tag: string;
    fullName: string;
}

interface Tournament {
    id: string;
    name: string;
    date: string;
    type?: string;
}

interface Result {
    id: string;
    playerId: string;
    tournamentId: string;
    placement: number | null;
    points: number;
}

export interface StaticResults {
    players: Player[];
    tournaments: Tournament[];
    results: Result[];
}

@Injectable({ providedIn: 'root' })
export class StaticResultsService {
    readonly data$ = this.http.get<StaticResults>('assets/results.json').pipe(shareReplay(1));

    constructor(private http: HttpClient) {}
}

export function paginate<T>(rows: T[], number: number, size: number): Page<T> {
    return {
        content: rows.slice(number * size, (number + 1) * size),
        number, size,
        totalElements: rows.length,
        totalPages: Math.ceil(rows.length / size)
    };
}

type SortValue = string | number | null | undefined;

export function sortRows<T>(rows: T[], sort: string, fields: Record<string, (row: T) => SortValue>): T[] {
    const [field, direction] = sort.split(',');
    const read = Object.prototype.hasOwnProperty.call(fields, field) ? fields[field] : undefined;
    if (!read) return rows;
    return [...rows].sort((a, b) => {
        const left = read(a);
        const right = read(b);
        if (left == null) return right == null ? 0 : 1;
        if (right == null) return -1;
        const order = left < right ? -1 : left > right ? 1 : 0;
        return direction === 'desc' ? -order : order;
    });
}
