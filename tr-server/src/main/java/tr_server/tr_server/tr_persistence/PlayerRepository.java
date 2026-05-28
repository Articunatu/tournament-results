package tr_server.tr_server.tr_persistence;

import tr_server.tr_server.tr_domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {

}
