package tr_server.tr_server.tr_application.player;

import org.junit.jupiter.api.Test;

import tr_server.tr_server.tr_application.player.extensions.PlayerMapper;
import tr_server.tr_server.tr_application.player.models.PlayerResultDto;
import tr_server.tr_server.tr_application.player.models.PlayerSummary;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_domain.Result;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PlayerMapperTest {

    @Test
    void toSummary_maps_fields() {
        Player p = new Player();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setTag("TAG");
        p.setFirstName("A");
        p.setLastName("B");

        PlayerMapper mapper = new PlayerMapper();
        PlayerSummary s = mapper.toSummary(p);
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

        PlayerMapper mapper = new PlayerMapper();
        PlayerResultDto dto = mapper.toPlayerResultDto(r);
        assertEquals(tid, dto.getTournamentId());
        assertEquals("Tourn", dto.getTournamentName());
        assertEquals(2, dto.getPlacement());
    }

    @Test
    void toPlayerResultDto_handles_null_tournament() {
        Result r = new Result();
        r.setTournament(null);
        r.setPlacement(5);

        PlayerMapper mapper = new PlayerMapper();
        PlayerResultDto dto = mapper.toPlayerResultDto(r);
        assertNull(dto.getTournamentId());
        assertNull(dto.getTournamentName());
        assertEquals(5, dto.getPlacement());
    }
}
