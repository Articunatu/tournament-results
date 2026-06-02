package tr_server.tr_server.tr_application.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Tournament;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TournamentRepository {
    Page<Tournament> findAll(Pageable pageable);

    Optional<Tournament> findById(UUID id);

    Page<Tournament> findByDateBetween(LocalDate start, LocalDate end, Pageable pageable);
}
