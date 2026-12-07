package tr_server.tr_server.tr_domain;

import java.util.UUID;
import lombok.*;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "results")
public class Result {
    @Id @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    private Tournament tournament;

    private Integer placement;

    private Integer sourcePoints;

    @Column(nullable = false)
    private int points;

    public int calculatePoints() {
        if (sourcePoints != null) return sourcePoints;
        if (placement == null || tournament == null || tournament.getType() == null) return 0;
        return tournament.getType().getPointsForPlacement(placement);
    }

    @PrePersist
    @PreUpdate
    public void updatePoints() {
        this.points = calculatePoints();
    }
}
