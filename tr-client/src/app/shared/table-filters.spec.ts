import { filterRows } from './table-filters';

describe('filterRows', () => {
    const rows = [
        { tag: 'PPMD', points: 1800, placement: 1, date: '2015-02-01' },
        { tag: 'Armada', points: 1400, placement: 2, date: '2015-02-01' },
        { tag: 'PPMD', points: 860, placement: null, date: '2015-07-19' }
    ];

    it('combines text and numeric column constraints', () => {
        expect(filterRows(rows, {
            tag: { value: 'pp', matchMode: 'contains' },
            points: [{ value: 1000, matchMode: 'gte', operator: 'and' }]
        })).toEqual([rows[0]]);
    });

    it('ignores inactive OR constraints and excludes missing placements from comparisons', () => {
        expect(filterRows(rows, {
            placement: [
                { value: null, matchMode: 'equals', operator: 'or' },
                { value: 2, matchMode: 'equals', operator: 'or' }
            ]
        })).toEqual([rows[1]]);
    });

    it('compares date-only values with calendar dates', () => {
        expect(filterRows(rows, {
            date: { value: new Date(2015, 1, 1), matchMode: 'dateIs' }
        })).toEqual(rows.slice(0, 2));
    });
});
