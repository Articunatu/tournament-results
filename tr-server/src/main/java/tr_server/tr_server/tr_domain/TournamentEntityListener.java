package tr_server.tr_server.tr_domain;

import jakarta.persistence.PostUpdate;
import tr_server.tr_server.tr_util.SpringContext;
import tr_server.tr_server.tr_application.tournament.TournamentPointsService;

public class TournamentEntityListener {

    @PostUpdate
    public void afterUpdate(Tournament tournament) {
        if (tournament == null || tournament.getId() == null) return;
        TournamentPointsService svc = SpringContext.getBean(TournamentPointsService.class);
        svc.recomputePointsForTournament(tournament.getId());
    }
}
