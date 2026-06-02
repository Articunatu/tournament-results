package tr_server.tr_server.tr_application.ranking.models;

import org.springframework.data.domain.Page;

import tr_server.tr_server.tr_application.tournament.models.TournamentSummary;

public class RankingMatrixResponse {
    private Page<TournamentSummary> tournaments;
    private Page<PlayerMatrixRow> players;

    public RankingMatrixResponse() {}

    public RankingMatrixResponse(Page<TournamentSummary> tournaments, Page<PlayerMatrixRow> players) {
        this.tournaments = tournaments;
        this.players = players;
    }

    public Page<TournamentSummary> getTournaments() { return tournaments; }
    public void setTournaments(Page<TournamentSummary> tournaments) { this.tournaments = tournaments; }

    public Page<PlayerMatrixRow> getPlayers() { return players; }
    public void setPlayers(Page<PlayerMatrixRow> players) { this.players = players; }
}
