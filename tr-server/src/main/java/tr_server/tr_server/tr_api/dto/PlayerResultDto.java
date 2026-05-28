package tr_server.tr_server.tr_api.dto;

import java.time.LocalDate;
import java.util.UUID;

public class PlayerResultDto {
    private UUID tournamentId;
    private String tournamentName;
    private LocalDate tournamentDate;
    private int placement;

    public PlayerResultDto() {}

    public PlayerResultDto(UUID tournamentId, String tournamentName, int placement) {
        this.tournamentId = tournamentId;
        this.tournamentName = tournamentName;
        this.placement = placement;
    }

    public PlayerResultDto(UUID tournamentId, String tournamentName, LocalDate tournamentDate, int placement) {
        this.tournamentId = tournamentId;
        this.tournamentName = tournamentName;
        this.tournamentDate = tournamentDate;
        this.placement = placement;
    }

    public UUID getTournamentId() { return tournamentId; }
    public void setTournamentId(UUID tournamentId) { this.tournamentId = tournamentId; }

    public String getTournamentName() { return tournamentName; }
    public void setTournamentName(String tournamentName) { this.tournamentName = tournamentName; }

    public LocalDate getTournamentDate() { return tournamentDate; }
    public void setTournamentDate(LocalDate tournamentDate) { this.tournamentDate = tournamentDate; }

    public int getPlacement() { return placement; }
    public void setPlacement(int placement) { this.placement = placement; }
}
