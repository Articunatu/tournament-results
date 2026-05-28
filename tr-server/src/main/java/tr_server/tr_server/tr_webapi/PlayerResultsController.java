package tr_server.tr_server.tr_webapi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_application.player.PlayerResultDto;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "http://localhost:4200")
public class PlayerResultsController {

    private final tr_server.tr_server.tr_application.player.PlayerResultsApplicationService service;

    public PlayerResultsController(tr_server.tr_server.tr_application.player.PlayerResultsApplicationService service) {
        this.service = service;
    }

    @GetMapping("/{playerId}/results")
    public Page<PlayerResultDto> getPlayerResults(@PathVariable UUID playerId, Pageable pageable) {
        return service.getPlayerResults(playerId, pageable);
    }
}
