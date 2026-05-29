package tr_server.tr_server.tr_application.ranking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tr_server.tr_server.tr_persistence.ResultRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RankingApplicationService {
    private final ResultRepository resultRepository;

    public RankingApplicationService(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    public Page<PlayerRankingRow> getPlayerRanking(LocalDate start, LocalDate end, Pageable pageable) {
        Page<Object[]> page = resultRepository.findPlayerPointsGroupedByPlayer(start, end, pageable);
        List<PlayerRankingRow> rows = page.getContent().stream().map(r -> {
            UUID playerId = (UUID) r[0];
            String tag = (String) r[1];
            String firstName = (String) r[2];
            String lastName = (String) r[3];
            Number sum = (Number) r[4];
            String fullName = ((firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "")).trim();
            return new PlayerRankingRow(playerId, tag, fullName, sum != null ? sum.intValue() : 0);
        }).collect(Collectors.toList());

        return new PageImpl<>(rows, pageable, page.getTotalElements());
    }

    // New: build a ranking matrix: tournaments page + players page with per-tournament points
    public tr_server.tr_server.tr_application.ranking.RankingMatrixResponse getRankingMatrix(LocalDate start, LocalDate end,
                                                                                             org.springframework.data.domain.Pageable tournamentPageable,
                                                                                             org.springframework.data.domain.Pageable playerPageable) {
        // 1) fetch tournaments page
        org.springframework.data.domain.Page<tr_server.tr_server.tr_domain.Tournament> tpage =
                resultRepository instanceof java.lang.Object ? null : null; // placeholder to satisfy compiler in this patch
        // We'll instead call the TournamentRepository from controller/service layer; this method kept simple earlier.
        throw new UnsupportedOperationException("Use RankingMatrixService instead");
    }
}
