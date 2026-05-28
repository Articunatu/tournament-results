package tr_server.tr_server.tr_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import tr_server.tr_server.tr_persistence.TournamentRepository;
import tr_server.tr_server.tr_api.dto.TournamentSummary;
import tr_server.tr_server.tr_domain.Tournament;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_api.dto.TournamentResultResponse;
import tr_server.tr_server.tr_domain.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

@RestController
@RequestMapping("/api/tournaments")
@CrossOrigin(origins = "http://localhost:4200")
public class TournamentController {

    private final TournamentRepository repository;

    @Autowired
    public TournamentController(TournamentRepository repository) {
        this.repository = repository;
    }

    @Autowired
    private ResultRepository resultRepository;

    @GetMapping
    public Page<TournamentSummary> list(Pageable pageable) {
        Page<Tournament> page = repository.findAll(pageable);
        return page.map(t -> new TournamentSummary(t.getId(), t.getName(), t.getDate(), t.getType() != null ? t.getType().name() : null));
    }

    @GetMapping("/{id}")
    public TournamentSummary get(@PathVariable UUID id) {
        Tournament t = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tournament not found"));
        return new TournamentSummary(t.getId(), t.getName(), t.getDate(), t.getType() != null ? t.getType().name() : null);
    }

    @GetMapping("/{id}/results")
    public Page<TournamentResultResponse> getTournamentResults(@PathVariable UUID id, Pageable pageable) {
        Page<Result> page = resultRepository.findByTournamentId(id, pageable);
        return page.map(r -> new TournamentResultResponse(
            r.getPlayer() != null ? r.getPlayer().getId() : null,
            r.getPlayer() != null ? r.getPlayer().getTag() : null,
            r.getPlacement(),
            r.getPoints()
        ));
    }
}
