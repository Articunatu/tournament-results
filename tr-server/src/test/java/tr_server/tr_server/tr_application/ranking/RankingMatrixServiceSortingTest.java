package tr_server.tr_server.tr_application.ranking;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import tr_server.tr_server.tr_application.repository.PlayerPointsSummary;
import tr_server.tr_server.tr_application.repository.ResultRepository;
import tr_server.tr_server.tr_application.repository.TournamentRepository;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_application.tournament.TournamentMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RankingMatrixServiceSortingTest {

    private TournamentRepository trepo = Mockito.mock(TournamentRepository.class);
    private ResultRepository rrepo = Mockito.mock(ResultRepository.class);
    private TournamentMapper tmapper = new TournamentMapper();

    private void stubCommon() {
        // stub tournaments page
        Tournament t1 = new Tournament(); t1.setId(UUID.randomUUID()); t1.setDate(LocalDate.of(2024,1,1));
        Page<Tournament> tpage = new PageImpl<>(List.of(t1), PageRequest.of(0,10), 1);
        when(trepo.findByDateBetween(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(tpage);

        // stub all aggregation variants to return empty page (so method doesn't NPE)
        Page<PlayerPointsSummary> emptyAgg = new PageImpl<>(List.of(), PageRequest.of(0,20), 0);
        when(rrepo.findPlayerPointsGroupedByPlayer(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(emptyAgg);
        when(rrepo.findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(emptyAgg);
        when(rrepo.findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(emptyAgg);
        when(rrepo.findPlayerPointsGroupedByPlayerOrderByTagAsc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(emptyAgg);
        when(rrepo.findPlayerPointsGroupedByPlayerOrderByTagDesc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class))).thenReturn(emptyAgg);

        // stub results fetch
        when(rrepo.findByTournamentIds(any())).thenReturn(List.of());
    }

    @Test
    void uses_sum_desc_for_totalPoints_desc() {
        stubCommon();
        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        Pageable tPage = PageRequest.of(0,10);
        Pageable pPage = PageRequest.of(0,20, Sort.by(Sort.Direction.DESC, "totalPoints"));

        svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), tPage, pPage);

        verify(rrepo, times(1)).findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @Test
    void uses_sum_asc_for_totalPoints_asc() {
        stubCommon();
        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        Pageable tPage = PageRequest.of(0,10);
        Pageable pPage = PageRequest.of(0,20, Sort.by(Sort.Direction.ASC, "totalPoints"));

        svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), tPage, pPage);

        verify(rrepo, times(1)).findPlayerPointsGroupedByPlayerOrderByTotalPointsAsc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @Test
    void uses_tag_sort_for_tag_property() {
        stubCommon();
        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        Pageable tPage = PageRequest.of(0,10);
        Pageable pPage = PageRequest.of(0,20, Sort.by(Sort.Direction.ASC, "tag"));

        svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), tPage, pPage);

        verify(rrepo, times(1)).findPlayerPointsGroupedByPlayerOrderByTagAsc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @Test
    void uses_tag_desc_for_tag_desc() {
        stubCommon();
        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        Pageable tPage = PageRequest.of(0,10);
        Pageable pPage = PageRequest.of(0,20, Sort.by(Sort.Direction.DESC, "tag"));

        svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), tPage, pPage);

        verify(rrepo, times(1)).findPlayerPointsGroupedByPlayerOrderByTagDesc(any(LocalDate.class), any(LocalDate.class), any(Pageable.class));
    }

    @Test
    void passes_sort_to_tournament_repository() {
        stubCommon();
        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        Pageable tPage = PageRequest.of(0,10, Sort.by(Sort.Direction.ASC, "date"));
        Pageable pPage = PageRequest.of(0,20);

        svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), tPage, pPage);

        ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
        verify(trepo).findByDateBetween(any(LocalDate.class), any(LocalDate.class), cap.capture());
        Pageable captured = cap.getValue();
        assertEquals(Sort.Direction.ASC, captured.getSort().getOrderFor("date").getDirection());
    }
}
