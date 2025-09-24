@Service
public class PlayerDetailsService {
    private final PlayerDetailsRepository detailsRepo;

    public PlayerDetails getPlayerDetails(UUID playerId) {
        return detailsRepo.findResultsByPlayerId(playerId);
    }
}
