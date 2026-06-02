package tr_server.tr_server.tr_application.player;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import tr_server.tr_server.tr_application.player.extensions.PlayerMapper;
import tr_server.tr_server.tr_application.player.models.PlayerSummary;
import tr_server.tr_server.tr_domain.Player;

import java.util.UUID;

@Service
public class PlayerApplicationService {
    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public PlayerApplicationService(PlayerRepository playerRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.playerMapper = playerMapper;
    }

    public Page<PlayerSummary> list(Pageable pageable) {
        Page<Player> page = playerRepository.findAll(pageable);
        return page.map(playerMapper::toSummary);
    }

    public PlayerSummary get(UUID id) {
        Player p = playerRepository.findById(id).orElseThrow();
        return playerMapper.toSummary(p);
    }
}
