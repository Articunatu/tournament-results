package tr_server.tr_server.tr_application.tournament;

import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_domain.Result;

public class TournamentMapper {
    public static TournamentSummary toSummary(Tournament t) {
        return new TournamentSummary(t.getId(), t.getName(), t.getDate(), t.getType() != null ? t.getType().name() : null);
    }

    public static TournamentResultResponse toTournamentResultResponse(Result r) {
        return new TournamentResultResponse(
                r.getPlayer() != null ? r.getPlayer().getId() : null,
                r.getPlayer() != null ? r.getPlayer().getTag() : null,
                r.getPlacement(),
                r.getPoints()
        );
    }
}
