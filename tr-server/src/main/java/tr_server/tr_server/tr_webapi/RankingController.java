package tr_server.tr_server.tr_webapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import tr_server.tr_server.tr_application.ranking.RankingApplicationService;
import tr_server.tr_server.tr_application.ranking.models.PlayerRankingRow;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/rankings")
@CrossOrigin(origins = "http://localhost:4200")
public class RankingController {
    private static final String DEFAULT_START_DATE = "2003-01-01";
    private static final String DEFAULT_END_DATE = "2005-12-31";

    private final RankingApplicationService service;
    private final tr_server.tr_server.tr_application.ranking.RankingMatrixService rankingMatrixService;

    public RankingController(RankingApplicationService service, tr_server.tr_server.tr_application.ranking.RankingMatrixService rankingMatrixService) {
        this.service = service;
        this.rankingMatrixService = rankingMatrixService;
    }

    @GetMapping("/players")
    public Page<PlayerRankingRow> playerRanking(
            @RequestParam(value = "start", defaultValue = DEFAULT_START_DATE) String start,
            @RequestParam(value = "end", defaultValue = DEFAULT_END_DATE) String end,
            Pageable pageable
    ) {
        LocalDate s = LocalDate.parse(start);
        LocalDate e = LocalDate.parse(end);
        return service.getPlayerRanking(s, e, Pageables.withAllowedSorts(pageable));
    }

    @GetMapping("/matrix")
    public tr_server.tr_server.tr_application.ranking.models.RankingMatrixResponse playerRankingMatrix(
            @RequestParam(value = "start", defaultValue = DEFAULT_START_DATE) String start,
            @RequestParam(value = "end", defaultValue = DEFAULT_END_DATE) String end,
            @RequestParam(value = "tournamentPage", defaultValue = "0") int tournamentPage,
            @RequestParam(value = "tournamentSize", defaultValue = "10") int tournamentSize,
            @RequestParam(value = "playerPage", defaultValue = "0") int playerPage,
            @RequestParam(value = "playerSize", defaultValue = "20") int playerSize
            , @RequestParam(value = "tournamentSort", required = false) String tournamentSort
            , @RequestParam(value = "tournamentDir", defaultValue = "asc") String tournamentDir
            , @RequestParam(value = "playerSort", required = false) String playerSort
            , @RequestParam(value = "playerDir", defaultValue = "desc") String playerDir
    ) {
        java.time.LocalDate s = java.time.LocalDate.parse(start);
        java.time.LocalDate e = java.time.LocalDate.parse(end);
        org.springframework.data.domain.Sort tSort = org.springframework.data.domain.Sort.unsorted();
        if (tournamentSort != null) {
            org.springframework.data.domain.Sort.Direction d = "desc".equalsIgnoreCase(tournamentDir) ? org.springframework.data.domain.Sort.Direction.DESC : org.springframework.data.domain.Sort.Direction.ASC;
            // map friendly names to entity fields
            String field = "date".equalsIgnoreCase(tournamentSort) ? "date" : tournamentSort;
            if ("date".equals(field) || "name".equals(field) || "type".equals(field)) {
                tSort = org.springframework.data.domain.Sort.by(d, field);
            }
        }
        org.springframework.data.domain.Sort pSort = org.springframework.data.domain.Sort.unsorted();
        if (playerSort != null) {
            org.springframework.data.domain.Sort.Direction d = "desc".equalsIgnoreCase(playerDir) ? org.springframework.data.domain.Sort.Direction.DESC : org.springframework.data.domain.Sort.Direction.ASC;
            // use 'totalPoints' or 'tag' as logical properties consumed by service
            String prop = "totalPoints".equalsIgnoreCase(playerSort) ? "totalPoints" : "tag".equalsIgnoreCase(playerSort) ? "tag" : playerSort;
            if ("totalPoints".equals(prop) || "tag".equals(prop)) {
                pSort = org.springframework.data.domain.Sort.by(d, prop);
            }
        }

        org.springframework.data.domain.Pageable tPageable = org.springframework.data.domain.PageRequest.of(tournamentPage, tournamentSize, tSort);
        org.springframework.data.domain.Pageable pPageable = org.springframework.data.domain.PageRequest.of(playerPage, playerSize, pSort);
        return rankingMatrixService.getMatrix(s, e, tPageable, pPageable);
    }
}
