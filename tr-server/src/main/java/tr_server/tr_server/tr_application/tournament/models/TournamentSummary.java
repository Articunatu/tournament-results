package tr_server.tr_server.tr_application.tournament.models;

import java.time.LocalDate;
import java.util.UUID;

public class TournamentSummary {
    private UUID id;
    private String name;
    private LocalDate date;
    private String type;

    public TournamentSummary() {}

    public TournamentSummary(UUID id, String name, LocalDate date, String type) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.type = type;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
