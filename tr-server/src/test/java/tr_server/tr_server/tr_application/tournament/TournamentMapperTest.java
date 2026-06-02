package tr_server.tr_server.tr_application.tournament;

import org.junit.jupiter.api.Test;

import tr_server.tr_server.tr_application.tournament.extensions.TournamentMapper;
import tr_server.tr_server.tr_application.tournament.models.TournamentResultResponse;
import tr_server.tr_server.tr_application.tournament.models.TournamentSummary;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TournamentMapperTest {

    @Test
    void toSummary_maps_fields() {
        Tournament t = new Tournament();
        UUID id = UUID.randomUUID();
        t.setId(id);
        t.setName("Cup");
        t.setDate(LocalDate.of(2025,1,1));

        TournamentMapper mapper = new TournamentMapper();
        TournamentSummary s = mapper.toSummary(t);
        assertEquals(id, s.getId());
        assertEquals("Cup", s.getName());
        assertEquals(LocalDate.of(2025,1,1), s.getDate());
    }

    @Test
    void toTournamentResultResponse_maps_result() {
        Player p = new Player();
        UUID pid = UUID.randomUUID();
        p.setId(pid);
        p.setTag("PRO");

        Result r = new Result();
        r.setPlayer(p);
        r.setPlacement(1);
        r.setPoints(12);

        TournamentMapper mapper = new TournamentMapper();
        TournamentResultResponse tr = mapper.toTournamentResultResponse(r);
        assertEquals(pid, tr.getPlayerId());
        assertEquals("PRO", tr.getPlayerTag());
        assertEquals(1, tr.getPlacement());
        assertEquals(12, tr.getPoints());
    }

    @Test
    void toTournamentResultResponse_handles_null_player() {
        Result r = new Result();
        r.setPlayer(null);
        r.setPlacement(4);
        r.setPoints(3);

        TournamentMapper mapper = new TournamentMapper();
        TournamentResultResponse tr = mapper.toTournamentResultResponse(r);
        assertNull(tr.getPlayerId());
        assertNull(tr.getPlayerTag());
        assertEquals(4, tr.getPlacement());
        assertEquals(3, tr.getPoints());
    }
}
