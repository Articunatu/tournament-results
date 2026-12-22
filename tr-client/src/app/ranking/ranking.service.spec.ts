import { firstValueFrom, of } from 'rxjs';
import { StaticResultsService, StaticResults } from '../shared/static-results.service';
import { RankingService } from './ranking.service';

describe('Static ranking', () => {
    const data: StaticResults = {
        players: [
            { id: 'a', tag: 'A', fullName: '' },
            { id: 'b', tag: 'B', fullName: '' }
        ],
        tournaments: [
            { id: 'first', name: 'First', date: '2023-01-01' },
            { id: 'last', name: 'Last', date: '2023-12-31' },
            { id: 'outside', name: 'Outside', date: '2024-01-01' }
        ],
        results: [
            { id: '1', playerId: 'a', tournamentId: 'first', placement: null, points: 3 },
            { id: '2', playerId: 'a', tournamentId: 'last', placement: null, points: 2 },
            { id: '3', playerId: 'b', tournamentId: 'first', placement: null, points: 0 },
            { id: '4', playerId: 'b', tournamentId: 'last', placement: null, points: 4 },
            { id: '5', playerId: 'b', tournamentId: 'outside', placement: null, points: 100 }
        ]
    };
    const service = new RankingService({ data$: of(data) } as StaticResultsService);

    it('sums the entire inclusive range before sorting and paging', async () => {
        const page = await firstValueFrom(service.getPlayerRanking('2023-01-01', '2023-12-31', 0, 1));
        expect(page.content.map(row => [row.tag, row.points])).toEqual([['A', 5]]);
        expect(page.totalElements).toBe(2);
    });

    it('preserves zero, missing results, and totals across tournament pages', async () => {
        const year = await firstValueFrom(service.getRankingMatrix('2023-01-01', '2023-12-31', 0, 1, 0, 2));
        expect(year.players.content.map(row => [row.totalPoints, row.pointsByTournament[0]])).toEqual([[5, 3], [4, 0]]);
        const partial = { ...data, results: data.results.filter(row => row.id !== '4') };
        const partialService = new RankingService({ data$: of(partial) } as StaticResultsService);
        const last = await firstValueFrom(partialService.getRankingMatrix('2023-01-01', '2023-12-31', 1, 1, 0, 2));
        expect(last.players.content.map(row => [row.totalPoints, row.pointsByTournament[0]])).toEqual([[5, 2], [0, null]]);
    });
});
