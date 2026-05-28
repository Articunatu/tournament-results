package tr_server.tr_server.tr_application.player;

import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Result;

public class PlayerMapper {
    public static PlayerSummary toSummary(Player p) {
        return new PlayerSummary(p.getId(), p.getTag(), p.getFullName(), p.getTotalPoints());
    }

    public static PlayerResultDto toPlayerResultDto(Result r) {
        return new PlayerResultDto(
                r.getTournament() != null ? r.getTournament().getId() : null,
                r.getTournament() != null ? r.getTournament().getName() : null,
                r.getPlacement()
        );
    }
}
