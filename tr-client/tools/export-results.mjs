import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { fillTournamentTypes, placementFromPoints } from './placement-from-points.mjs';

const read = path => readFileSync(new URL(path, import.meta.url), 'utf8');
const dump = read('../../tr-db.sql');
const seed = read('../../tr-server/seeds.sql');

function dumpRows(table) {
    const section = dump.match(new RegExp(`^COPY public\\.${table} \\([^\\n]+\\) FROM stdin;\\r?\\n([\\s\\S]*?)^\\\\\\.\\r?$`, 'm'));
    if (!section) throw new Error(`Missing COPY section for ${table}`);
    return section[1].trimEnd().split(/\r?\n/).map(line => line.split('\t').map(value => {
        if (value === '\\N') return null;
        if (value.includes('\\')) throw new Error(`Unsupported COPY escape in ${table}`);
        return value;
    }));
}

function seedRows(table) {
    const statement = new RegExp(`^INSERT INTO ${table}\\([^)]*\\) VALUES \\((.*)\\);$`);
    const valuePattern = "(?:'(?:(?:'')|[^'])*'|NULL|-?\\d+)";
    const rowPattern = new RegExp(`^${valuePattern}(?:, ${valuePattern})*$`);
    return seed.split(/\r?\n/).filter(line => line.startsWith(`INSERT INTO ${table}(`)).map(line => {
        const match = line.match(statement);
        if (!match || !rowPattern.test(match[1])) throw new Error(`Unsupported INSERT in ${table}`);
        return [...match[1].matchAll(new RegExp(valuePattern, 'g'))].map(([value]) => {
            if (value === 'NULL') return null;
            return value.startsWith("'") ? value.slice(1, -1).replaceAll("''", "'") : value;
        });
    });
}

const player = ([id, tag, first, last]) => ({
    id, tag: tag.trim(), fullName: [first?.trim(), last?.trim()].filter(Boolean).join(' ')
});
const tournament = ([id, name, date, type]) => ({ id, name: name.trim(), date, type });
const result = ([id, playerId, tournamentId, placement, points]) => ({
    id, playerId, tournamentId, placement: placement === null ? null : Number(placement), points: Number(points)
});

const players = dumpRows('players').map(player);
const tournaments = dumpRows('tournaments').map(tournament);
const results = dumpRows('results').map(result);
const seedTournaments = seedRows('tournaments').map(tournament);
fillTournamentTypes(tournaments, seedTournaments);
const historicalTournaments = seedTournaments
    .filter(event => event.date >= '2003-01-01' && event.date <= '2007-12-31');
const historicalIds = new Set(historicalTournaments.map(event => event.id));
const historicalResults = seedRows('results').map(result).filter(row => historicalIds.has(row.tournamentId));
const historicalPlayerIds = new Set(historicalResults.map(row => row.playerId));
const tagKey = tag => {
    const key = tag.toLowerCase();
    return key === 'ibdw' ? 'cody schwab' : key;
};
const byTag = new Map(players.map(entry => [tagKey(entry.tag), entry]));
const historicalPlayerMap = new Map();
for (const entry of seedRows('players').map(player)) {
    if (!historicalPlayerIds.has(entry.id)) continue;
    const existing = byTag.get(tagKey(entry.tag));
    if (existing) {
        existing.fullName ||= entry.fullName;
    } else {
        byTag.set(tagKey(entry.tag), entry);
        players.push(entry);
    }
    historicalPlayerMap.set(entry.id, existing?.id ?? entry.id);
}
tournaments.push(...historicalTournaments);
results.push(...historicalResults.map(row => ({ ...row, playerId: historicalPlayerMap.get(row.playerId) })));

const playerIds = new Set(players.map(entry => entry.id));
const tournamentIds = new Set(tournaments.map(entry => entry.id));
const pairs = new Set(results.map(row => `${row.playerId}/${row.tournamentId}`));
if (!results.length || playerIds.size !== players.length || tournamentIds.size !== tournaments.length ||
    pairs.size !== results.length || results.some(row =>
        !playerIds.has(row.playerId) || !tournamentIds.has(row.tournamentId) ||
        !Number.isInteger(row.points) || (row.placement !== null && !Number.isInteger(row.placement)))) {
    throw new Error('Invalid or duplicate records in the SQL data');
}

const tournamentTypes = new Map(tournaments.map(event => [event.id, event.type]));
let inferredPlacements = 0;
for (const row of results) {
    if (row.placement !== null) continue;
    row.placement = placementFromPoints(tournamentTypes.get(row.tournamentId), row.points);
    if (row.placement !== null) inferredPlacements++;
}

mkdirSync(new URL('../src/assets/', import.meta.url), { recursive: true });
writeFileSync(new URL('../src/assets/results.json', import.meta.url), JSON.stringify({ players, tournaments, results }));
console.log(`Exported ${results.length} results across ${tournaments.length} tournaments for ${players.length} players.`);
console.log(`Inferred ${inferredPlacements} placements from tournament type and points.`);
