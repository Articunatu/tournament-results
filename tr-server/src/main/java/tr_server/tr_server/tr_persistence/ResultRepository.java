package tr_server.tr_server.tr_persistence;

import tr_server.tr_server.tr_domain.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.UUID;

public interface ResultRepository extends JpaRepository<Result, UUID> {
    Page<Result> findByPlayerId(UUID playerId, Pageable pageable);
    Page<Result> findByTournamentId(UUID tournamentId, Pageable pageable);
    java.util.List<Result> findAllByTournamentId(UUID tournamentId);

    @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
           "FROM Result r " +
           "WHERE r.tournament.date BETWEEN :start AND :end " +
           "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName")
    Page<Object[]> findPlayerPointsGroupedByPlayer(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

        @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY SUM(r.points) DESC")
        Page<Object[]> findPlayerPointsGroupedByPlayerOrderBySumDesc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

        @Query("SELECT r.player.id, r.player.tag, r.player.firstName, r.player.lastName, SUM(r.points) " +
            "FROM Result r " +
            "WHERE r.tournament.date BETWEEN :start AND :end " +
            "GROUP BY r.player.id, r.player.tag, r.player.firstName, r.player.lastName " +
            "ORDER BY SUM(r.points) ASC")
        Page<Object[]> findPlayerPointsGroupedByPlayerOrderBySumAsc(@Param("start") LocalDate start, @Param("end") LocalDate end, Pageable pageable);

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

    java.util.List<Result> findByTournamentIdIn(java.util.List<UUID> tournamentIds);
}
