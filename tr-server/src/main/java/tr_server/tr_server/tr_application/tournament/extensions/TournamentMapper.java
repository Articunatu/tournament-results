package tr_server.tr_server.tr_application.tournament.extensions;

import org.springframework.stereotype.Component;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_application.tournament.models.TournamentResultResponse;
import tr_server.tr_server.tr_application.tournament.models.TournamentSummary;
import tr_server.tr_server.tr_domain.Result;

@Component
public class TournamentMapper {
    public TournamentSummary toSummary(Tournament t) {
        return new TournamentSummary(t.getId(), t.getName(), t.getDate(), t.getType() != null ? t.getType().name() : null);
    }

    public TournamentResultResponse toTournamentResultResponse(Result r) {
        return new TournamentResultResponse(
                r.getPlayer() != null ? r.getPlayer().getId() : null,
                r.getPlayer() != null ? r.getPlayer().getTag() : null,
                r.getPlacement(),
                r.getPoints()
        );
    }
}
