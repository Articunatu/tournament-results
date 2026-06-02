package tr_server.tr_server.tr_application.ranking.models;

import java.util.UUID;

public class PlayerRankingRow {
    private UUID playerId;
    private String tag;
    private String fullName;
    private int points;

    public PlayerRankingRow() {}

    public PlayerRankingRow(UUID playerId, String tag, String fullName, int points) {
        this.playerId = playerId;
        this.tag = tag;
        this.fullName = fullName;
        this.points = points;
    }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
