package tr_server.tr_server.tr_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr_server.tr_server.tr_persistence.PlayerRepository;
import tr_server.tr_server.tr_api.dto.PlayerSummary;
import tr_server.tr_server.tr_domain.Player;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerRepository repository;

    @Autowired
    public PlayerController(PlayerRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<PlayerSummary> list(Pageable pageable) {
        Page<Player> page = repository.findAll(pageable);
        return page.map(p -> new PlayerSummary(p.getId(), p.getTag(), p.getFullName(), p.getTotalPoints()));
    }
}
