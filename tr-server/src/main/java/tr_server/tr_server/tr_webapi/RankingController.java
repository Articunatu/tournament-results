package tr_server.tr_server.tr_webapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import tr_server.tr_server.tr_application.ranking.RankingApplicationService;
import tr_server.tr_server.tr_application.ranking.RankingMatrixService;
import tr_server.tr_server.tr_application.ranking.models.PlayerRankingRow;
import tr_server.tr_server.tr_application.ranking.models.RankingMatrixResponse;

import java.time.LocalDate;
import java.util.Set;

@RestController
@RequestMapping("/api/rankings")
@CrossOrigin(origins = "http://localhost:4200")
public class RankingController {
    private static final String DEFAULT_START_DATE = "2003-01-01";
    private static final String DEFAULT_END_DATE = "2005-12-31";
    private static final Set<String> ALLOWED_TOURNAMENT_SORTS = Set.of("date", "name", "type");
    private static final Set<String> ALLOWED_PLAYER_SORTS = Set.of("totalPoints", "tag");

    private final RankingApplicationService service;
    private final RankingMatrixService rankingMatrixService;

    public RankingController(RankingApplicationService service, RankingMatrixService rankingMatrixService) {
        this.service = service;
        this.rankingMatrixService = rankingMatrixService;
    }

    @GetMapping("/players")
    public Page<PlayerRankingRow> playerRanking(
            @RequestParam(value = "start", defaultValue = DEFAULT_START_DATE) String start,
            @RequestParam(value = "end", defaultValue = DEFAULT_END_DATE) String end,
            Pageable pageable
    ) {
        return service.getPlayerRanking(LocalDate.parse(start), LocalDate.parse(end), Pageables.withAllowedSorts(pageable, "tag", "fullName", "points"));
    }

    @GetMapping("/matrix")
    public RankingMatrixResponse playerRankingMatrix(
            @RequestParam(value = "start", defaultValue = DEFAULT_START_DATE) String start,
            @RequestParam(value = "end", defaultValue = DEFAULT_END_DATE) String end,
            @RequestParam(value = "tournamentPage", defaultValue = "0") int tournamentPage,
            @RequestParam(value = "tournamentSize", defaultValue = "10") int tournamentSize,
            @RequestParam(value = "playerPage", defaultValue = "0") int playerPage,
            @RequestParam(value = "playerSize", defaultValue = "20") int playerSize,
            @RequestParam(value = "tournamentSort", required = false) String tournamentSort,
            @RequestParam(value = "tournamentDir", defaultValue = "asc") String tournamentDir,
            @RequestParam(value = "playerSort", required = false) String playerSort,
            @RequestParam(value = "playerDir", defaultValue = "desc") String playerDir
    ) {
        LocalDate s = LocalDate.parse(start);
        LocalDate e = LocalDate.parse(end);

        Sort tSort = buildSort(tournamentSort, tournamentDir, ALLOWED_TOURNAMENT_SORTS);
        Sort pSort = buildSort(playerSort, playerDir, ALLOWED_PLAYER_SORTS);

        Pageable tPageable = PageRequest.of(tournamentPage, tournamentSize, tSort.and(Sort.by("id")));
        Pageable pPageable = PageRequest.of(playerPage, playerSize, pSort);
        return rankingMatrixService.getMatrix(s, e, tPageable, pPageable);
    }

    private static Sort buildSort(String property, String direction, Set<String> allowedProperties) {
        if (property == null || !allowedProperties.contains(property)) {
            return Sort.unsorted();
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, property);
    }
}
