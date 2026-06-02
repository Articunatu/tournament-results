package tr_server.tr_server.tr_application.player;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_application.player.extensions.PlayerMapper;
import tr_server.tr_server.tr_application.player.models.PlayerResultDto;
import tr_server.tr_server.tr_application.shared.ResultRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PlayerResultsApplicationServiceTest {

    @Test
    void getPlayerResults_maps_results_to_dto() {
        ResultRepository repo = Mockito.mock(ResultRepository.class);

        Tournament t = new Tournament();
        UUID tid = UUID.randomUUID();
        t.setId(tid);
        t.setName("Spring Open");
        t.setDate(LocalDate.of(2024,5,1));

        Result r = new Result();
        r.setTournament(t);
        r.setPlacement(3);
        r.setPoints(7);

        Page<Result> page = new PageImpl<>(List.of(r));
        when(repo.findByPlayerId(any(UUID.class), any(Pageable.class))).thenReturn(page);

        PlayerResultsApplicationService svc = new PlayerResultsApplicationService(repo, new PlayerMapper());
        Page<PlayerResultDto> res = svc.getPlayerResults(UUID.randomUUID(), Pageable.unpaged());

        assertEquals(1, res.getTotalElements());
        PlayerResultDto dto = res.getContent().get(0);
        assertEquals(tid, dto.getTournamentId());
        assertEquals("Spring Open", dto.getTournamentName());
        assertEquals(3, dto.getPlacement());
    }

    @Test
    void getPlayerResults_empty_page_returns_no_elements() {
        ResultRepository repo = Mockito.mock(ResultRepository.class);
        when(repo.findByPlayerId(any(UUID.class), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        PlayerResultsApplicationService svc = new PlayerResultsApplicationService(repo, new PlayerMapper());
        Page<PlayerResultDto> res = svc.getPlayerResults(UUID.randomUUID(), Pageable.unpaged());
        assertEquals(0, res.getTotalElements());
    }
}
