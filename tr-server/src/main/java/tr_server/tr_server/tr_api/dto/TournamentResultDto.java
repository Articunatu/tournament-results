package tr_server.tr_server.tr_api.dto;

import java.util.UUID;

public class TournamentResultDto {
    private UUID playerId;
    private String playerTag;
    private int placement;

    public TournamentResultDto() {}

    public TournamentResultDto(UUID playerId, String playerTag, int placement) {
        this.playerId = playerId;
        this.playerTag = playerTag;
        this.placement = placement;
    }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getPlayerTag() { return playerTag; }
    public void setPlayerTag(String playerTag) { this.playerTag = playerTag; }

    public int getPlacement() { return placement; }
    public void setPlacement(int placement) { this.placement = placement; }
}
