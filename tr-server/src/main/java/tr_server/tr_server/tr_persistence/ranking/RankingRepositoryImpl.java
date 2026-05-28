@Repository
public class RankingRepositoryImpl implements RankingRepository {
    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Ranking> getTopRankings(RankingRequest request, PageFilter pageFilter) {
        var player = em.find(Player.class, id);
        if (player == null) return Optional.empty();

        var dto = new PlayerDetails();
        dto.setId(player.getId());
        dto.setTag(player.getTag());
        dto.setFullName(player.getFullName());

        var results = player.getResults().stream().map(r -> {
            var rDto = new PlayerResultDto();
            rDto.setTournamentId(r.getTournament().getId());
            rDto.setTournamentName(r.getTournament().getName());
            rDto.setPlacement(r.getPlacement());
            rDto.setPoints(r.calculatePoints());
            return rDto;
        }).toList();

        dto.setResults(results);
        return Optional.of(dto);

    }
}
