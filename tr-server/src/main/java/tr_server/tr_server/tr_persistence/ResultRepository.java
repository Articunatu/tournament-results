package tr_server.tr_server.tr_persistence;

import tr_server.tr_server.tr_domain.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ResultRepository extends JpaRepository<Result, UUID> {
    Page<Result> findByPlayerId(UUID playerId, Pageable pageable);
    Page<Result> findByTournamentId(UUID tournamentId, Pageable pageable);
    java.util.List<Result> findAllByTournamentId(UUID tournamentId);
}
