package tr_server.tr_server.tr_application.player;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tr_server.tr_server.tr_persistence.PlayerRepository;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_application.player.PlayerSummary;

import java.util.UUID;

@Service
public class PlayerApplicationService {
    private final PlayerRepository playerRepository;

    public PlayerApplicationService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Page<PlayerSummary> list(Pageable pageable) {
        Page<Player> page = playerRepository.findAll(pageable);
        return page.map(PlayerMapper::toSummary);
    }

    public PlayerSummary get(UUID id) {
        Player p = playerRepository.findById(id).orElseThrow();
        return PlayerMapper.toSummary(p);
    }
}
