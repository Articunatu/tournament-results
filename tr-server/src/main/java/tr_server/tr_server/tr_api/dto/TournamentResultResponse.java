package tr_server.tr_server.tr_api.dto;

import java.util.UUID;

public class TournamentResultResponse {
    private UUID playerId;
    private String playerTag;
    private int placement;
    private int points;

    public TournamentResultResponse() {}

    public TournamentResultResponse(UUID playerId, String playerTag, int placement, int points) {
        this.playerId = playerId;
        this.playerTag = playerTag;
        this.placement = placement;
        this.points = points;
    }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getPlayerTag() { return playerTag; }
    public void setPlayerTag(String playerTag) { this.playerTag = playerTag; }

    public int getPlacement() { return placement; }
    public void setPlacement(int placement) { this.placement = placement; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
