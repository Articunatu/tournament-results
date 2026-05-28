package tr_server.tr_server.tr_domain;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tournaments")
@jakarta.persistence.EntityListeners(TournamentEntityListener.class)
public class Tournament {
    @Id @GeneratedValue
    private UUID id;

    private String name;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private TournamentType type;
}
