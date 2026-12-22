import assert from 'node:assert/strict';
import { test } from 'node:test';
import { fillTournamentTypes, placementFromPoints } from './placement-from-points.mjs';

test('normal and reset points use the same placements within each tier', () => {
    for (const [tier, first, second] of [
        ['MAJOR', [1000, 900], [600, 700]],
        ['PREMIER', [2000, 1800], [1200, 1400]]
    ]) {
        for (const points of first) assert.equal(placementFromPoints(tier, points), 1);
        for (const points of second) assert.equal(placementFromPoints(tier, points), 2);
    }
    assert.equal(placementFromPoints('MAJOR', 430), 3);
    assert.equal(placementFromPoints('PREMIER', 430), 5);
    assert.equal(placementFromPoints('PREMIER', 5), null);
    assert.equal(placementFromPoints('MAJOR', 0), null);
    assert.equal(placementFromPoints(null, 1000), null);
});

test('fills a known edition and leaves a repeated undated name unresolved', () => {
    const tournaments = [
        { name: 'Apex', date: '2015-02-01', type: null },
        { name: 'Apex', date: '2022-11-20', type: null },
        { name: 'GOML', date: '2022-07-03', type: null },
        { name: 'GOML', date: '2023-07-23', type: null },
        { name: 'Genesis 9', date: '2023-01-22', type: null },
        { name: 'Already typed', date: '2023-01-01', type: 'MAJOR' }
    ];
    fillTournamentTypes(tournaments, [
        { name: 'Apex 15', date: '2015-01-31', type: 'PREMIER' },
        { name: 'GOML', date: null, type: 'MAJOR' },
        { name: 'Genesis 9', date: null, type: 'PREMIER' },
        { name: 'Already typed', date: null, type: 'PREMIER' }
    ]);
    assert.deepEqual(tournaments.map(event => event.type), ['PREMIER', null, null, null, 'PREMIER', 'MAJOR']);
});
