package tr_server.tr_server.tr_application.tournament;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_application.shared.ResultRepository;
import tr_server.tr_server.tr_application.tournament.extensions.TournamentMapper;
import tr_server.tr_server.tr_application.tournament.models.TournamentResultResponse;
import tr_server.tr_server.tr_application.tournament.models.TournamentSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class TournamentApplicationServiceTest {

    @Test
    void list_maps_tournaments_to_summary() {
        TournamentRepository trepo = Mockito.mock(TournamentRepository.class);
        Tournament t = new Tournament();
        UUID id = UUID.randomUUID();
        t.setId(id);
        t.setName("Autumn Cup");
        t.setDate(LocalDate.of(2023,10,10));

        Page<Tournament> page = new PageImpl<>(List.of(t));
        when(trepo.findAll(any(Pageable.class))).thenReturn(page);

        TournamentApplicationService svc = new TournamentApplicationService(trepo, Mockito.mock(ResultRepository.class), new TournamentMapper());
        Page<TournamentSummary> res = svc.list(Pageable.unpaged());

        assertEquals(1, res.getTotalElements());
        TournamentSummary s = res.getContent().get(0);
        assertEquals(id, s.getId());
        assertEquals("Autumn Cup", s.getName());
        assertEquals(LocalDate.of(2023,10,10), s.getDate());
    }

    @Test
    void list_empty_page_returns_no_elements() {
        TournamentRepository trepo = Mockito.mock(TournamentRepository.class);
        when(trepo.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        TournamentApplicationService svc = new TournamentApplicationService(trepo, Mockito.mock(ResultRepository.class), new TournamentMapper());
        Page<TournamentSummary> res = svc.list(Pageable.unpaged());
        assertEquals(0, res.getTotalElements());
    }

    @Test
    void getTournamentResults_maps_results_to_response() {
        ResultRepository rrepo = Mockito.mock(ResultRepository.class);

        Player p = new Player();
        UUID pid = UUID.randomUUID();
        p.setId(pid);
        p.setTag("ACE");

        Result r = new Result();
        r.setPlayer(p);
        r.setPlacement(1);
        r.setPoints(10);

        Page<Result> page = new PageImpl<>(List.of(r));
        when(rrepo.findByTournamentId(any(UUID.class), any(Pageable.class))).thenReturn(page);

        TournamentApplicationService svc = new TournamentApplicationService(Mockito.mock(TournamentRepository.class), rrepo, new TournamentMapper());
        Page<TournamentResultResponse> res = svc.getTournamentResults(UUID.randomUUID(), Pageable.unpaged());

        assertEquals(1, res.getTotalElements());
        TournamentResultResponse tr = res.getContent().get(0);
        assertEquals(pid, tr.getPlayerId());
        assertEquals("ACE", tr.getPlayerTag());
        assertEquals(1, tr.getPlacement());
        assertEquals(10, tr.getPoints());
    }

    @Test
    void getTournamentResults_empty_page_returns_no_elements() {
        ResultRepository rrepo = Mockito.mock(ResultRepository.class);
        when(rrepo.findByTournamentId(any(UUID.class), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        TournamentApplicationService svc = new TournamentApplicationService(Mockito.mock(TournamentRepository.class), rrepo, new TournamentMapper());
        Page<TournamentResultResponse> res = svc.getTournamentResults(UUID.randomUUID(), Pageable.unpaged());
        assertEquals(0, res.getTotalElements());
    }
}
