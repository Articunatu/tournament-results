package tr_server.tr_server.tr_application.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Player;

import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository {
    Page<Player> findAll(Pageable pageable);

    Optional<Player> findById(UUID id);
}
