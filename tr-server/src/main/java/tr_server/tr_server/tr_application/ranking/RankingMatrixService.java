package tr_server.tr_server.tr_application.ranking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_persistence.TournamentRepository;
import tr_server.tr_server.tr_application.tournament.TournamentMapper;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RankingMatrixService {
    private final TournamentRepository tournamentRepository;
    private final ResultRepository resultRepository;
    private final TournamentMapper tournamentMapper;

    public RankingMatrixService(TournamentRepository tournamentRepository, ResultRepository resultRepository, TournamentMapper tournamentMapper) {
        this.tournamentRepository = tournamentRepository;
        this.resultRepository = resultRepository;
        this.tournamentMapper = tournamentMapper;
    }

    public RankingMatrixResponse getMatrix(LocalDate start, LocalDate end, Pageable tournamentPageable, Pageable playerPageable) {
        Page<Tournament> tournamentsPage = tournamentRepository.findByDateBetween(start, end, tournamentPageable);

        // get paged players with total points across full period (support sorting)
        Page<Object[]> playersSums;
        // default sort: total points desc
        String sortKey = playerPageable.getSort().isSorted() ? playerPageable.getSort().toString() : "";
        // We can't rely on Sort param mapping for the aggregation; instead controller will pass playerSort via playerPageable sort property as 'totalPoints' or 'tag'
        Optional<String> opt = playerPageable.getSort().iterator().hasNext() ? Optional.of(playerPageable.getSort().iterator().next().toString()) : Optional.empty();
        // But simpler: caller will pass a marker via pageable.sort's property name; we'll inspect first order property
        String firstSortProperty = null;
        org.springframework.data.domain.Sort sort = playerPageable.getSort();
        if (sort.isSorted()) {
            firstSortProperty = sort.stream().findFirst().map(org.springframework.data.domain.Sort.Order::getProperty).orElse(null);
            org.springframework.data.domain.Sort.Direction dir = sort.stream().findFirst().map(org.springframework.data.domain.Sort.Order::getDirection).orElse(org.springframework.data.domain.Sort.Direction.DESC);
            if ("totalPoints".equals(firstSortProperty)) {
                if (dir == org.springframework.data.domain.Sort.Direction.DESC) {
                    playersSums = resultRepository.findPlayerPointsGroupedByPlayerOrderBySumDesc(start, end, playerPageable);
                } else {
                    playersSums = resultRepository.findPlayerPointsGroupedByPlayerOrderBySumAsc(start, end, playerPageable);
                }
            } else if ("tag".equals(firstSortProperty)) {
                if (dir == org.springframework.data.domain.Sort.Direction.DESC) {
                    playersSums = resultRepository.findPlayerPointsGroupedByPlayerOrderByTagDesc(start, end, playerPageable);
                } else {
                    playersSums = resultRepository.findPlayerPointsGroupedByPlayerOrderByTagAsc(start, end, playerPageable);
                }
            } else {
                playersSums = resultRepository.findPlayerPointsGroupedByPlayer(start, end, playerPageable);
            }
        } else {
            playersSums = resultRepository.findPlayerPointsGroupedByPlayerOrderBySumDesc(start, end, playerPageable);
        }

        // build per-tournament map using a single query for all tournaments on the page
        List<Tournament> tournaments = tournamentsPage.getContent();
        List<UUID> tournamentIds = tournaments.stream().map(Tournament::getId).collect(Collectors.toList());
        List<Result> allResultsForTournaments = tournamentIds.isEmpty() ? Collections.emptyList() : resultRepository.findByTournamentIdIn(tournamentIds);

        Map<UUID, Map<UUID, Integer>> tournamentToPlayerPoints = new HashMap<>();
        for (UUID tid : tournamentIds) {
            tournamentToPlayerPoints.put(tid, new HashMap<>());
        }

        for (Result r : allResultsForTournaments) {
            UUID tid = r.getTournament() != null ? r.getTournament().getId() : null;
            UUID pid = r.getPlayer() != null ? r.getPlayer().getId() : null;
            if (tid == null || pid == null) continue;
            tournamentToPlayerPoints.computeIfAbsent(tid, k -> new HashMap<>()).put(pid, r.getPoints());
        }

        List<Map<UUID, Integer>> perTournamentMaps = tournamentIds.stream()
                .map(id -> tournamentToPlayerPoints.getOrDefault(id, Collections.emptyMap()))
                .collect(Collectors.toList());

        // build player rows aligned with tournaments list
        List<PlayerMatrixRow> playerRows = playersSums.getContent().stream().map(row -> {
            UUID playerId = (UUID) row[0];
            String tag = (String) row[1];
            String firstName = (String) row[2];
            String lastName = (String) row[3];
            Number sum = (Number) row[4];
            String fullName = ((firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "")).trim();
            List<Integer> pts = perTournamentMaps.stream().map(m -> m.getOrDefault(playerId, 0)).collect(Collectors.toList());
            return new PlayerMatrixRow(playerId, tag, fullName, sum != null ? sum.intValue() : 0, pts);
        }).collect(Collectors.toList());

        Page<PlayerMatrixRow> playersPage = new PageImpl<>(playerRows, playerPageable, playersSums.getTotalElements());

        Page<tr_server.tr_server.tr_application.tournament.TournamentSummary> tSummaries = tournamentsPage.map(tournamentMapper::toSummary);

        return new RankingMatrixResponse(tSummaries, playersPage);
    }
}
