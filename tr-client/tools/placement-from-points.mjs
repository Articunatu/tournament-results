// Canonical point schedules mirror TournamentType.java. The extra values for
// first and second are the two scores used after a grand finals reset.
const placements = new Map([
    ['MAJOR', new Map([
        [1000, 1], [900, 1], [700, 2], [600, 2], [430, 3], [290, 4], [215, 5],
        [145, 7], [90, 9], [60, 13], [45, 17], [30, 24], [20, 33], [10, 49]
    ])],
    ['PREMIER', new Map([
        [2000, 1], [1800, 1], [1400, 2], [1200, 2], [860, 3], [580, 4], [430, 5],
        [290, 7], [215, 9], [145, 13], [90, 17], [60, 24], [45, 33], [30, 49], [20, 65], [10, 98]
    ])]
]);

export function placementFromPoints(type, points) {
    return placements.get(type)?.get(points) ?? null;
}

const seedNameByEdition = new Map([
    ['apex/2015', 'apex 15']
]);

export function fillTournamentTypes(tournaments, seedTournaments) {
    const key = event => event.name.toLowerCase();
    for (const event of tournaments) {
        if (event.type || !event.date) continue;
        const year = event.date.slice(0, 4);
        const seedName = seedNameByEdition.get(`${key(event)}/${year}`) ?? key(event);
        const matchingName = tournaments.filter(candidate => key(candidate) === key(event));
        const seedMatches = seedTournaments.filter(candidate => key(candidate) === seedName && placements.has(candidate.type));
        // A dated seed entry can identify the edition by name and season even
        // when one file records the start date and the other the finals date.
        const sameSeason = seedMatches.filter(candidate => candidate.date?.slice(0, 4) === year);
        if (sameSeason.length === 1 && matchingName.filter(candidate => candidate.date?.slice(0, 4) === year).length === 1) {
            event.type = sameSeason[0].type;
        } else if (matchingName.length === 1 && seedMatches.length === 1 && !seedMatches[0].date) {
            event.type = seedMatches[0].type;
        }
    }
}
