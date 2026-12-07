package tr_server.tr_server.tr_application.player.models;

import java.time.LocalDate;
import java.util.UUID;

public class PlayerResultDto {
    private UUID id;
    private UUID tournamentId;
    private String tournamentName;
    private LocalDate tournamentDate;
    private Integer placement;
    private int points;

    public PlayerResultDto() {}

    public PlayerResultDto(UUID tournamentId, String tournamentName, Integer placement) {
        this.tournamentId = tournamentId;
        this.tournamentName = tournamentName;
        this.placement = placement;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTournamentId() { return tournamentId; }
    public void setTournamentId(UUID tournamentId) { this.tournamentId = tournamentId; }

    public String getTournamentName() { return tournamentName; }
    public void setTournamentName(String tournamentName) { this.tournamentName = tournamentName; }

    public LocalDate getTournamentDate() { return tournamentDate; }
    public void setTournamentDate(LocalDate tournamentDate) { this.tournamentDate = tournamentDate; }

    public Integer getPlacement() { return placement; }
    public void setPlacement(Integer placement) { this.placement = placement; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
