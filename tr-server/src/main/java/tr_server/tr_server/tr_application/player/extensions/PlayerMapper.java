package tr_server.tr_server.tr_application.player.extensions;

import org.springframework.stereotype.Component;

import tr_server.tr_server.tr_application.player.models.PlayerResultDto;
import tr_server.tr_server.tr_application.player.models.PlayerSummary;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Result;

@Component
public class PlayerMapper {
    public PlayerSummary toSummary(Player p) {
        return new PlayerSummary(p.getId(), p.getTag(), p.getFullName(), p.getTotalPoints());
    }

    public PlayerResultDto toPlayerResultDto(Result r) {
        return new PlayerResultDto(
                r.getTournament() != null ? r.getTournament().getId() : null,
                r.getTournament() != null ? r.getTournament().getName() : null,
                r.getPlacement()
        );
    }
}
