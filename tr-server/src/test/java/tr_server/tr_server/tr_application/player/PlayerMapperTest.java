package tr_server.tr_server.tr_application.player;

import org.junit.jupiter.api.Test;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlayerMapperTest {

    @Test
    void toSummary_maps_fields() {
        Player p = new Player();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setTag("TAG");
        p.setFirstName("A");
        p.setLastName("B");

        PlayerSummary s = PlayerMapper.toSummary(p);
        assertEquals(id, s.getId());
        assertEquals("TAG", s.getTag());
        assertEquals("A B", s.getFullName());
    }

    @Test
    void toPlayerResultDto_maps_result() {
        Result r = new Result();
        UUID tid = UUID.randomUUID();
        tr_server.tr_server.tr_domain.Tournament t = new tr_server.tr_server.tr_domain.Tournament();
        t.setId(tid);
        t.setName("Tourn");
        r.setTournament(t);
        r.setPlacement(2);

        PlayerResultDto dto = PlayerMapper.toPlayerResultDto(r);
        assertEquals(tid, dto.getTournamentId());
        assertEquals("Tourn", dto.getTournamentName());
        assertEquals(2, dto.getPlacement());
    }
}
