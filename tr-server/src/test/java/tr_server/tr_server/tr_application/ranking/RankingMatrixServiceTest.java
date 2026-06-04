package tr_server.tr_server.tr_application.ranking;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import tr_server.tr_server.tr_application.ranking.models.PlayerMatrixRow;
import tr_server.tr_server.tr_application.ranking.models.RankingMatrixResponse;
import tr_server.tr_server.tr_application.shared.PlayerPointsSummary;
import tr_server.tr_server.tr_application.shared.ResultRepository;
import tr_server.tr_server.tr_application.tournament.TournamentRepository;
import tr_server.tr_server.tr_application.tournament.extensions.TournamentMapper;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class RankingMatrixServiceTest {

    @Test
    void builds_matrix_with_perTournament_points_and_totals() {
        TournamentRepository trepo = Mockito.mock(TournamentRepository.class);
        ResultRepository rrepo = Mockito.mock(ResultRepository.class);
        TournamentMapper tmapper = new TournamentMapper();

        UUID tid1 = UUID.randomUUID();
        UUID tid2 = UUID.randomUUID();
        Tournament t1 = new Tournament(); t1.setId(tid1); t1.setName("T1"); t1.setDate(LocalDate.of(2024,1,1));
        Tournament t2 = new Tournament(); t2.setId(tid2); t2.setName("T2"); t2.setDate(LocalDate.of(2024,2,1));

        Page<Tournament> tournamentsPage = new PageImpl<>(List.of(t1, t2), PageRequest.of(0,10), 2);
        when(trepo.findByDateBetween(any(LocalDate.class), any(LocalDate.class), any(PageRequest.class))).thenReturn(tournamentsPage);

        // players sums aggregation: [playerId, tag, firstName, lastName, sum]
        UUID pid1 = UUID.randomUUID();
        UUID pid2 = UUID.randomUUID();
        PlayerPointsSummary p1 = new PlayerPointsSummary(pid1, "TAG1", "First1", "Last1", 15);
        PlayerPointsSummary p2 = new PlayerPointsSummary(pid2, "TAG2", "First2", "Last2", 10);
        Page<PlayerPointsSummary> playerSumsPage = new PageImpl<>(List.of(p1, p2), PageRequest.of(0,20), 2);
        when(rrepo.findPlayerPointsGroupedByPlayerOrderByTotalPointsDesc(any(LocalDate.class), any(LocalDate.class), any(PageRequest.class))).thenReturn(playerSumsPage);

        // results for tournaments (single query)
        Result r11 = new Result(); r11.setTournament(t1); r11.setPlayer(new tr_server.tr_server.tr_domain.Player()); r11.getPlayer().setId(pid1); r11.setPoints(10);
        Result r12 = new Result(); r12.setTournament(t2); r12.setPlayer(new tr_server.tr_server.tr_domain.Player()); r12.getPlayer().setId(pid1); r12.setPoints(5);
        Result r21 = new Result(); r21.setTournament(t1); r21.setPlayer(new tr_server.tr_server.tr_domain.Player()); r21.getPlayer().setId(pid2); r21.setPoints(7);
        Result r22 = new Result(); r22.setTournament(t2); r22.setPlayer(new tr_server.tr_server.tr_domain.Player()); r22.getPlayer().setId(pid2); r22.setPoints(3);
        List<Result> allResults = List.of(r11, r12, r21, r22);
        when(rrepo.findByTournamentIds(List.of(tid1, tid2))).thenReturn(allResults);

        RankingMatrixService svc = new RankingMatrixService(trepo, rrepo, tmapper);

        RankingMatrixResponse res = svc.getMatrix(LocalDate.of(2024,1,1), LocalDate.of(2024,12,31), PageRequest.of(0,10), PageRequest.of(0,20));

        Page<tr_server.tr_server.tr_application.tournament.models.TournamentSummary> tpage = res.getTournaments();
        Page<PlayerMatrixRow> ppage = res.getPlayers();

        assertEquals(2, tpage.getTotalElements());
        assertEquals(2, ppage.getTotalElements());

        PlayerMatrixRow row1 = ppage.getContent().get(0);
        assertEquals(pid1, row1.getPlayerId());
        assertEquals(15, row1.getTotalPoints());
        assertEquals(List.of(10,5), row1.getPointsByTournament());

        PlayerMatrixRow row2 = ppage.getContent().get(1);
        assertEquals(pid2, row2.getPlayerId());
        assertEquals(10, row2.getTotalPoints());
        assertEquals(List.of(7,3), row2.getPointsByTournament());
    }
}
