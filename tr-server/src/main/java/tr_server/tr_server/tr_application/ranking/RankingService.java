@Service
public class RankingService {
    private final RankingRepository rankingRepo;

    public List<Ranking> getTopRankings(RankingRequest request, PageFilter pageFilter) {
        return rankingRepo.findTopRankings(request, pageFilter);
    }
}