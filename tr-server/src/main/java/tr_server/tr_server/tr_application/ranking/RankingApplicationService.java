package tr_server.tr_server.tr_application.ranking;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import tr_server.tr_server.tr_application.ranking.models.PlayerRankingRow;
import tr_server.tr_server.tr_application.shared.PlayerPointsSummary;
import tr_server.tr_server.tr_application.shared.ResultRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RankingApplicationService {
    private final ResultRepository resultRepository;

    public RankingApplicationService(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    public Page<PlayerRankingRow> getPlayerRanking(LocalDate start, LocalDate end, Pageable pageable) {
        Page<PlayerPointsSummary> page = resultRepository.findPlayerPointsGroupedByPlayer(start, end, pageable);
        List<PlayerRankingRow> rows = page.getContent().stream().map(summary -> {
            String fullName = ((summary.firstName() != null ? summary.firstName() : "") + " "
                    + (summary.lastName() != null ? summary.lastName() : "")).trim();
            return new PlayerRankingRow(summary.playerId(), summary.tag(), fullName, summary.totalPoints());
        }).collect(Collectors.toList());

        return new PageImpl<>(rows, pageable, page.getTotalElements());
    }

}
