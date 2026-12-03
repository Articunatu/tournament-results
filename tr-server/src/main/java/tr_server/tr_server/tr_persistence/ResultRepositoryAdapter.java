package tr_server.tr_server.tr_persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tr_server.tr_server.tr_application.shared.PlayerPointsSummary;
import tr_server.tr_server.tr_application.shared.ResultRepository;
import tr_server.tr_server.tr_domain.Result;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class ResultRepositoryAdapter implements ResultRepository {
    private final JpaResultRepository repository;

    public ResultRepositoryAdapter(JpaResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<Result> findByPlayerId(UUID playerId, Pageable pageable) {
        return repository.findByPlayerId(playerId, pageable);
    }

    @Override
    public Page<Result> findByTournamentId(UUID tournamentId, Pageable pageable) {
        return repository.findByTournamentId(tournamentId, pageable);
    }

    @Override
    public List<Result> findAllByTournamentId(UUID tournamentId) {
        return repository.findAllByTournamentId(tournamentId);
    }

    @Override
    public Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayer(LocalDate start, LocalDate end, Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            sort = Sort.by(Sort.Direction.DESC, "points");
        }
        sort = sort.and(Sort.by("playerId"));
        Pageable ordered = pageable.isPaged()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort)
                : Pageable.unpaged(sort);
        return map(repository.findPlayerPointsGroupedByPlayer(start, end, ordered));
    }

    @Override
    public Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(LocalDate start, LocalDate end, Pageable pageable) {
        return map(repository.findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(start, end, pageable));
    }

    @Override
    public Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(LocalDate start, LocalDate end, Pageable pageable) {
        return map(repository.findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(start, end, pageable));
    }

    @Override
    public Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTagAsc(LocalDate start, LocalDate end, Pageable pageable) {
        return map(repository.findPlayerPointsGroupedByPlayerOrderByTagAsc(start, end, pageable));
    }

    @Override
    public Page<PlayerPointsSummary> findPlayerPointsGroupedByPlayerOrderByTagDesc(LocalDate start, LocalDate end, Pageable pageable) {
        return map(repository.findPlayerPointsGroupedByPlayerOrderByTagDesc(start, end, pageable));
    }

    @Override
    public List<Result> findByTournamentIds(List<UUID> tournamentIds) {
        return repository.findByTournamentIdIn(tournamentIds);
    }

    @Override
    public void saveAll(List<Result> results) {
        repository.saveAll(results);
    }

    private Page<PlayerPointsSummary> map(Page<Object[]> rows) {
        return rows.map(row -> new PlayerPointsSummary(
                (UUID) row[0],
                (String) row[1],
                (String) row[2],
                (String) row[3],
                row[4] != null ? ((Number) row[4]).intValue() : 0
        ));
    }
}

interface JpaResultRepository extends JpaRepository<Result, UUID> {
    Page<Result> findByPlayerId(UUID playerId, Pageable pageable);

    Page<Result> findByTournamentId(UUID tournamentId, Pageable pageable);

    List<Result> findAllByTournamentId(UUID tournamentId);

    @Query(value = """
            SELECT p.id AS playerId, p.tag AS tag, p.firstName, p.lastName, SUM(r.points) AS points,
                   TRIM(CONCAT(COALESCE(p.firstName, ''), ' ', COALESCE(p.lastName, ''))) AS fullName
            FROM Result r JOIN r.player p
            WHERE r.tournament.date BETWEEN :start AND :end
            GROUP BY p.id, p.tag, p.firstName, p.lastName
            """, countQuery = """
            SELECT COUNT(DISTINCT p.id)
            FROM Result r JOIN r.player p
            WHERE r.tournament.date BETWEEN :start AND :end
            """)
    Page<Object[]> findPlayerPointsGroupedByPlayer(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY SUM(r.points) DESC")
    Page<Object[]> findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY SUM(r.points) ASC")
    Page<Object[]> findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY r.player.tag ASC")
    Page<Object[]> findPlayerPointsGroupedByPlayerOrderByTagAsc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY r.player.tag DESC")
    Page<Object[]> findPlayerPointsGroupedByPlayerOrderByTagDesc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

    List<Result> findByTournamentIdIn(List<UUID> tournamentIds);
}
