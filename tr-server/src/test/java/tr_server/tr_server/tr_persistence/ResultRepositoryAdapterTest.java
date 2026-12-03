package tr_server.tr_server.tr_persistence;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import tr_server.tr_server.tr_application.shared.PlayerPointsSummary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class ResultRepositoryAdapterTest {

    @Test
    void findPlayerPointsGroupedByPlayer_maps_query_rows_to_summaries() {
        JpaResultRepository repository = Mockito.mock(JpaResultRepository.class);
        UUID playerId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 12, 31);
        Page<Object[]> rows = new PageImpl<>(List.<Object[]>of(
                new Object[]{playerId, "TAG", "First", "Last", Long.valueOf(15)}
        ));
        Sort order = Sort.by(Sort.Direction.DESC, "points").and(Sort.by("playerId"));
        when(repository.findPlayerPointsGroupedByPlayer(start, end, Pageable.unpaged(order))).thenReturn(rows);

        ResultRepositoryAdapter adapter = new ResultRepositoryAdapter(repository);
        Page<PlayerPointsSummary> summaries = adapter.findPlayerPointsGroupedByPlayer(start, end, Pageable.unpaged());

        assertEquals(1, summaries.getTotalElements());
        assertEquals(new PlayerPointsSummary(playerId, "TAG", "First", "Last", 15), summaries.getContent().get(0));
    }
}
