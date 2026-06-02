package tr_server.tr_server.tr_application.player;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import tr_server.tr_server.tr_application.player.extensions.PlayerMapper;
import tr_server.tr_server.tr_application.player.models.PlayerResultDto;
import tr_server.tr_server.tr_application.shared.ResultRepository;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

@Service
public class PlayerResultsApplicationService {
    private final ResultRepository resultRepository;
    private final PlayerMapper playerMapper;

    public PlayerResultsApplicationService(ResultRepository resultRepository, PlayerMapper playerMapper) {
        this.resultRepository = resultRepository;
        this.playerMapper = playerMapper;
    }

    public Page<PlayerResultDto> getPlayerResults(UUID playerId, Pageable pageable) {
        Page<Result> page = resultRepository.findByPlayerId(playerId, pageable);
        return page.map(playerMapper::toPlayerResultDto);
    }
}
