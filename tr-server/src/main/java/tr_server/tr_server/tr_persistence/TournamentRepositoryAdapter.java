package tr_server.tr_server.tr_persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tr_server.tr_server.tr_application.tournament.TournamentRepository;
import tr_server.tr_server.tr_domain.Tournament;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TournamentRepositoryAdapter implements TournamentRepository {
    private final JpaTournamentRepository repository;

    public TournamentRepositoryAdapter(JpaTournamentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<Tournament> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    public Optional<Tournament> findById(UUID id) {
        return repository.findById(id);
    }

    @Override
    public Page<Tournament> findByDateBetween(LocalDate start, LocalDate end, Pageable pageable) {
        return repository.findByDateBetween(start, end, pageable);
    }
}

interface JpaTournamentRepository extends JpaRepository<Tournament, UUID> {
    Page<Tournament> findByDateBetween(LocalDate start, LocalDate end, Pageable pageable);
}
