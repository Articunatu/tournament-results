package tr_server.tr_server.tr_application.player;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import tr_server.tr_server.tr_domain.Player;
import tr_server.tr_server.tr_persistence.PlayerRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PlayerApplicationServiceTest {

    @Test
    void list_maps_players_to_playerSummary() {
        PlayerRepository repo = Mockito.mock(PlayerRepository.class);
        Player p = new Player();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setTag("TAG");
        p.setFirstName("First");
        p.setLastName("Last");

        Page<Player> page = new PageImpl<>(List.of(p));
        when(repo.findAll(any(Pageable.class))).thenReturn(page);

        PlayerApplicationService svc = new PlayerApplicationService(repo);
        Page<PlayerSummary> result = svc.list(Pageable.unpaged());

        assertEquals(1, result.getTotalElements());
        PlayerSummary ps = result.getContent().get(0);
        assertEquals(id, ps.getId());
        assertEquals("TAG", ps.getTag());
        assertEquals("First Last", ps.getFullName());
    }

    @Test
    void get_returns_playerSummary() {
        PlayerRepository repo = Mockito.mock(PlayerRepository.class);
        Player p = new Player();
        UUID id = UUID.randomUUID();
        p.setId(id);
        p.setTag("TAG");
        p.setFirstName("First");
        p.setLastName("Last");

        when(repo.findById(id)).thenReturn(Optional.of(p));

        PlayerApplicationService svc = new PlayerApplicationService(repo);
        PlayerSummary ps = svc.get(id);

        assertEquals(id, ps.getId());
        assertEquals("TAG", ps.getTag());
        assertEquals("First Last", ps.getFullName());
    }
}
