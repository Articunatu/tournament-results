package tr_server.tr_server.tr_persistence;

import tr_server.tr_server.tr_domain.Tournament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface TournamentRepository extends JpaRepository<Tournament, UUID> {
    Page<Tournament> findByDateBetween(LocalDate start, LocalDate end, Pageable pageable);
}
