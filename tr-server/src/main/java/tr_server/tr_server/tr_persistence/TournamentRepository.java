package tr_server.tr_server.tr_persistence;

import tr_server.tr_server.tr_domain.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TournamentRepository extends JpaRepository<Tournament, UUID> {

}
