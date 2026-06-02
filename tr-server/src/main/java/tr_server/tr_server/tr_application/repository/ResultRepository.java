package tr_server.tr_server.tr_application.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Result;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ResultRepository {
    Page<Result> findByPlayerId(UUID playerId, Pageable pageable);

    Page<Result> findByTournamentId(UUID tournamentId, Pageable pageable);

    List<Result> findAllByTournamentId(UUID tournamentId);

    Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayer(LocalDate start, LocalDate end, Pageable pageable);

    Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(LocalDate start, LocalDate end, Pageable pageable);

    Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(LocalDate start, LocalDate end, Pageable pageable);

    Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTagAsc(LocalDate start, LocalDate end, Pageable pageable);

    Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTagDesc(LocalDate start, LocalDate end, Pageable pageable);

    List<Result> findByTournamentIds(List<UUID> tournamentIds);

    void saveAll(List<Result> results);
}
