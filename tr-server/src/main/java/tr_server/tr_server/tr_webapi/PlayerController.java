package tr_server.tr_server.tr_webapi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr_server.tr_server.tr_application.player.models.PlayerSummary;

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
        return service.list(Pageables.withAllowedSorts(pageable, "tag", "firstName", "lastName"));
    }

    @GetMapping("/{id}")
    public PlayerSummary get(@PathVariable UUID id) {
        return service.get(id);
    }
}
