package tr_server.tr_server.tr_persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tr_server.tr_server.tr_application.repository.PlayerRepository;
import tr_server.tr_server.tr_domain.Player;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PlayerRepositoryAdapter implements PlayerRepository {
    private final JpaPlayerRepository repository;

    public PlayerRepositoryAdapter(JpaPlayerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<Player> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Optional<Player> findById(UUID id) {
        return repository.findById(id);
    }
}

interface JpaPlayerRepository extends JpaRepository<Player, UUID> {
}
