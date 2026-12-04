package tr_server.tr_server.tr_application.ranking.models;

import java.util.List;
import java.util.UUID;

public class PlayerMatrixRow {
    private UUID playerId;
    private String tag;
    private String fullName;
    private int totalPoints;
    // A null entry indicates that the player has no recorded result for that tournament.
    private List<Integer> pointsByTournament;

    public PlayerMatrixRow() {}

    public PlayerMatrixRow(UUID playerId, String tag, String fullName, int totalPoints, List<Integer> pointsByTournament) {
        this.playerId = playerId;
        this.tag = tag;
        this.fullName = fullName;
        this.totalPoints = totalPoints;
        this.pointsByTournament = pointsByTournament;
    }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public List<Integer> getPointsByTournament() { return pointsByTournament; }
    public void setPointsByTournament(List<Integer> pointsByTournament) { this.pointsByTournament = pointsByTournament; }
}
