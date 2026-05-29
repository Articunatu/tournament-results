package tr_server.tr_server.tr_webapi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import tr_server.tr_server.tr_persistence.TournamentRepository;
import tr_server.tr_server.tr_application.tournament.TournamentSummary;
import tr_server.tr_server.tr_domain.Tournament;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_application.tournament.TournamentResultResponse;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "http://localhost:4200")
public class TournamentController {

    private final tr_server.tr_server.tr_application.tournament.TournamentApplicationService service;

    public TournamentController(tr_server.tr_server.tr_application.tournament.TournamentApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public Page<TournamentSummary> list(@org.springframework.web.bind.annotation.RequestParam(value = "start", required = false) String start,
                                        @org.springframework.web.bind.annotation.RequestParam(value = "end", required = false) String end,
                                        Pageable pageable) {
        if (start != null && end != null) {
            java.time.LocalDate s = java.time.LocalDate.parse(start);
            java.time.LocalDate e = java.time.LocalDate.parse(end);
            return service.listByPeriod(s, e, pageable);
        }
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public TournamentSummary get(@PathVariable UUID id) {
        return service.get(id);
    }

    @GetMapping("/{id}/results")
    public Page<TournamentResultResponse> getTournamentResults(@PathVariable UUID id, Pageable pageable) {
        return service.getTournamentResults(id, pageable);
    }
}
