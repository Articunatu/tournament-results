package tr_server.tr_server.tr_webapi;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tr_server.tr_server.tr_application.tournament.TournamentPointsService;
import tr_server.tr_server.tr_domain.Result;

import static java.util.Collections.singletonList;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@Sql("/ranking-fixture.sql")
class RankingDatabaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TournamentPointsService tournamentPoints;

    @Autowired
    private EntityManager entityManager;

    @Test
    void preservesImportedPointsWhenRecalculatingWithoutAPlacement() throws Exception {
        UUID tournamentId = UUID.fromString("00000000-0000-0000-0000-000000000020");
        UUID resultId = UUID.fromString("00000000-0000-0000-0000-000000000022");

        entityManager.createNativeQuery("UPDATE results SET points = 0 WHERE id = :id")
                .setParameter("id", resultId)
                .executeUpdate();
        tournamentPoints.recomputePointsForTournament(tournamentId);
        entityManager.flush();
        entityManager.clear();

        Result result = entityManager.find(Result.class, resultId);
        assertNull(result.getPlacement());
        assertEquals(10, result.getPoints());
        mockMvc.perform(rankingRequest("/matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.players.content[1].totalPoints").value(10))
                .andExpect(jsonPath("$.players.content[1].pointsByTournament[1]").value(10));
    }

    @ParameterizedTest
    @CsvSource({"0, Zulu, 10", "1, Alpha, 10", "2, Beta, 5"})
    void ranksDistinctPlayersByPointsWithStableTies(int page, String tag, int points) throws Exception {
        mockMvc.perform(rankingRequest("/players").param("page", String.valueOf(page)).param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(page))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[*].tag").value(contains(tag)))
                .andExpect(jsonPath("$.content[0].points").value(points));
    }

    @Test
    void keepsDistinctPlayerCountWhenTheRequestedPageIsEmpty() throws Exception {
        mockMvc.perform(rankingRequest("/players").param("page", "3").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "points, asc, Beta, Zulu, Alpha",
            "points, desc, Zulu, Alpha, Beta",
            "tag, asc, Alpha, Beta, Zulu",
            "tag, desc, Zulu, Beta, Alpha",
            "fullName, asc, Zulu, Beta, Alpha",
            "fullName, desc, Alpha, Beta, Zulu"
    })
    void sortsAllLeaderboardColumns(String field, String direction, String first, String second, String third)
            throws Exception {
        mockMvc.perform(rankingRequest("/players").param("sort", field + "," + direction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].tag").value(contains(first, second, third)));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "0, 0, Opening, Zulu, 6",
            "1, 0, Same day, Zulu, null",
            "0, 1, Opening, Alpha, 0",
            "2, 0, Final, Zulu, 4",
            "1, 1, Same day, Alpha, 10"
    })
    void matrixKeepsDateRangeTotalsAndAlignsPointsWithPagedTournaments(
            int tournamentPage, int playerPage, String tournament, String player, Integer visiblePoints) throws Exception {
        mockMvc.perform(rankingRequest("/matrix")
                        .param("tournamentSort", "date")
                        .param("tournamentPage", String.valueOf(tournamentPage))
                        .param("tournamentSize", "1")
                        .param("playerSort", "totalPoints")
                        .param("playerPage", String.valueOf(playerPage))
                        .param("playerSize", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tournaments.totalElements").value(3))
                .andExpect(jsonPath("$.tournaments.content[*].name").value(contains(tournament)))
                .andExpect(jsonPath("$.players.totalElements").value(3))
                .andExpect(jsonPath("$.players.content[*].tag").value(contains(player)))
                .andExpect(jsonPath("$.players.content[0].totalPoints").value(10))
                .andExpect(jsonPath("$.players.content[0].pointsByTournament", equalTo(singletonList(visiblePoints))));
    }

    private MockHttpServletRequestBuilder rankingRequest(String endpoint) {
        return get("/api/rankings" + endpoint)
                .param("start", "2099-01-01")
                .param("end", "2099-01-03");
    }
}
