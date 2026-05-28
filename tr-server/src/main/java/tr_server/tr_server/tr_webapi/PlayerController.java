package tr_server.tr_server.tr_webapi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr_server.tr_server.tr_persistence.PlayerRepository;
import tr_server.tr_server.tr_application.player.PlayerSummary;
import tr_server.tr_server.tr_domain.Player;

@RestController
@RequestMapping("/api/players")
@CrossOrigin(origins = "http://localhost:4200")
public class PlayerController {

    private final tr_server.tr_server.tr_application.player.PlayerApplicationService service;

    public PlayerController(tr_server.tr_server.tr_application.player.PlayerApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public Page<PlayerSummary> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public PlayerSummary get(@PathVariable UUID id) {
        return service.get(id);
    }
}
