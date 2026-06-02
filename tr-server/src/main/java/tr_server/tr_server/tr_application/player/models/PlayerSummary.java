package tr_server.tr_server.tr_application.player.models;

import java.util.UUID;

public class PlayerSummary {
    private UUID id;
    private String tag;
    private String fullName;
    private int totalPoints;

    public PlayerSummary() {}

    public PlayerSummary(UUID id, String tag, String fullName, int totalPoints) {
        this.id = id;
        this.tag = tag;
        this.fullName = fullName;
        this.totalPoints = totalPoints;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
}
