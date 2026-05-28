package tr_server.tr_server.tr_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_api.dto.PlayerResultDto;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "http://localhost:4200")
public class PlayerResultsController {

    private final ResultRepository resultRepository;

    @Autowired
    public PlayerResultsController(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    @GetMapping("/{playerId}/results")
    public Page<PlayerResultDto> getPlayerResults(@PathVariable UUID playerId, Pageable pageable) {
        Page<Result> page = resultRepository.findByPlayerId(playerId, pageable);
        return page.map(r -> new PlayerResultDto(
            r.getTournament() != null ? r.getTournament().getId() : null,
            r.getTournament() != null ? r.getTournament().getName() : null,
            r.getTournament() != null ? r.getTournament().getDate() : null,
            r.getPlacement()
        ));
    }
}
