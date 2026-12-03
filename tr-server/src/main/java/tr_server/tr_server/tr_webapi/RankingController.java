package tr_server.tr_server.tr_webapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import tr_server.tr_server.tr_application.ranking.RankingApplicationService;
import tr_server.tr_server.tr_application.ranking.RankingMatrixService;
import tr_server.tr_server.tr_application.ranking.models.PlayerRankingRow;
import tr_server.tr_server.tr_application.ranking.models.RankingMatrixResponse;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            Pageable pageable
    ) {
        DateRange range = parseDateRange(start, end);
        return service.getPlayerRanking(range.start(), range.end(),
                Pageables.withAllowedSorts(pageable, "tag", "fullName", "points"));
    }

    @GetMapping("/matrix")
    public RankingMatrixResponse playerRankingMatrix(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            @RequestParam(value = "tournamentPage", defaultValue = "0") int tournamentPage,
            @RequestParam(value = "tournamentSize", defaultValue = "10") int tournamentSize,
            @RequestParam(value = "playerPage", defaultValue = "0") int playerPage,
            @RequestParam(value = "playerSize", defaultValue = "20") int playerSize,
            @RequestParam(value = "tournamentSort", required = false) String tournamentSort,
            @RequestParam(value = "tournamentDir", defaultValue = "asc") String tournamentDir,
            @RequestParam(value = "playerSort", required = false) String playerSort,
            @RequestParam(value = "playerDir", defaultValue = "desc") String playerDir
    ) {
        DateRange range = parseDateRange(start, end);
        validatePagination("tournament", tournamentPage, tournamentSize);
        validatePagination("player", playerPage, playerSize);

        Sort tSort = buildSort(tournamentSort, tournamentDir, ALLOWED_TOURNAMENT_SORTS);
        Sort pSort = buildSort(playerSort, playerDir, ALLOWED_PLAYER_SORTS);

        Pageable tPageable = PageRequest.of(tournamentPage, tournamentSize, tSort.and(Sort.by("id")));
        Pageable pPageable = PageRequest.of(playerPage, playerSize, pSort);
        return rankingMatrixService.getMatrix(range.start(), range.end(), tPageable, pPageable);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail handleInvalidRequest(ResponseStatusException exception) {
        return exception.getBody();
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail handleInvalidParameter(MethodArgumentTypeMismatchException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getName() + " must be an integer.");
    }

    private static DateRange parseDateRange(String start, String end) {
        LocalDate startDate = parseDate("start", start == null ? DEFAULT_START_DATE : start);
        LocalDate endDate = parseDate("end", end == null ? DEFAULT_END_DATE : end);
        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be on or before end date.");
        }
        return new DateRange(startDate, endDate);
    }

    private static LocalDate parseDate(String parameter, String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    parameter + " must be a valid date in YYYY-MM-DD format.");
        }
    }

    private static void validatePagination(String prefix, int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, prefix + "Page must be zero or greater.");
        }
        if (size < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, prefix + "Size must be greater than zero.");
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, prefix + " page offset is too large.");
        }
    }

    private record DateRange(LocalDate start, LocalDate end) {}

    private static Sort buildSort(String property, String direction, Set<String> allowedProperties) {
        if (property == null || !allowedProperties.contains(property)) {
            return Sort.unsorted();
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, property);
    }
}
