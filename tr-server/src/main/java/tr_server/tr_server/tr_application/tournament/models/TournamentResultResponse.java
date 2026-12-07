package tr_server.tr_server.tr_application.tournament.models;

import java.time.LocalDate;
import java.util.UUID;

public class TournamentResultResponse {
    private UUID id;
    private UUID playerId;
    private String playerTag;
    private String playerName;
    private Integer placement;
    private int points;
    private LocalDate tournamentDate;

    public TournamentResultResponse() {}

    public TournamentResultResponse(UUID playerId, String playerTag, Integer placement, int points) {
        this.playerId = playerId;
        this.playerTag = playerTag;
        this.placement = placement;
        this.points = points;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getPlayerTag() { return playerTag; }
    public void setPlayerTag(String playerTag) { this.playerTag = playerTag; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public Integer getPlacement() { return placement; }
    public void setPlacement(Integer placement) { this.placement = placement; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public LocalDate getTournamentDate() { return tournamentDate; }
    public void setTournamentDate(LocalDate tournamentDate) { this.tournamentDate = tournamentDate; }
}
