package tr_server.tr_server.tr_domain;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "players")
public class Player {
    @Id @GeneratedValue
    private UUID id;

    private String tag;
    private String firstName;
    private String lastName;

    @OneToMany(mappedBy = "player")
    private List<Result> results = new ArrayList<>();

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getTotalPoints() {
        return results.stream()
            .mapToInt(Result::calculatePoints)
            .sum();
    }
}
