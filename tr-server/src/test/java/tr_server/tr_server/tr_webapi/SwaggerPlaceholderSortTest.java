package tr_server.tr_server.tr_webapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class SwaggerPlaceholderSortTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ignoresSwaggerPlaceholderPageableSorts() throws Exception {
        mockMvc.perform(get("/api/tournaments").param("sort", "string"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/players").param("sort", "string"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/rankings/players").param("sort", "string"))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    @Sql(statements = {
            """
            INSERT INTO players (id, tag, first_name, last_name) VALUES
                ('00000000-0000-0000-0000-000000000001', 'Zulu', 'Ada', 'Smith'),
                ('00000000-0000-0000-0000-000000000002', 'Alpha', 'Zoe', 'Brown'),
                ('00000000-0000-0000-0000-000000000003', 'Beta', 'Bea', 'Jones');
            """,
            """
            INSERT INTO tournaments (id, name, date, type) VALUES
                ('00000000-0000-0000-0000-000000000010', 'Ranking test', '2099-01-01', 'MAJOR'),
                ('00000000-0000-0000-0000-000000000020', 'Second ranking test', '2099-01-01', 'MAJOR');
            """,
            """
            INSERT INTO results (id, player_id, tournament_id, placement, points) VALUES
                ('00000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000001',
                 '00000000-0000-0000-0000-000000000010', 1, 6),
                ('00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000001',
                 '00000000-0000-0000-0000-000000000020', 1, 4),
                ('00000000-0000-0000-0000-000000000012', '00000000-0000-0000-0000-000000000002',
                 '00000000-0000-0000-0000-000000000010', 2, 10),
                ('00000000-0000-0000-0000-000000000013', '00000000-0000-0000-0000-000000000003',
                 '00000000-0000-0000-0000-000000000010', 3, 5);
            """
    })
    void ranksPlayersAcrossPagesAndSupportsAllLeaderboardSortFields() throws Exception {
        mockMvc.perform(rankingPage(0))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[0].tag").value("Zulu"))
                .andExpect(jsonPath("$.content[0].points").value(10));

        mockMvc.perform(rankingPage(1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tag").value("Alpha"));

        mockMvc.perform(rankingPage(0).param("sort", "points,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tag").value("Beta"));

        mockMvc.perform(rankingPage(0).param("sort", "tag,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tag").value("Alpha"));

        mockMvc.perform(rankingPage(0).param("sort", "fullName,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName").value("Ada Smith"));
    }

    private MockHttpServletRequestBuilder rankingPage(int page) {
        return get("/api/rankings/players")
                .param("start", "2099-01-01")
                .param("end", "2099-01-01")
                .param("size", "1")
                .param("page", String.valueOf(page));
    }

    @Test
    void ignoresSwaggerPlaceholderMatrixSorts() throws Exception {
        mockMvc.perform(get("/api/rankings/matrix")
                        .param("tournamentSort", "string")
                        .param("playerSort", "string"))
                .andExpect(status().isOk());
    }

    @Test
    void matrixAcceptsExplicitPointsSortAndReturnsBothRequestedPages() throws Exception {
        mockMvc.perform(get("/api/rankings/matrix")
                        .param("tournamentPage", "1")
                        .param("tournamentSize", "1")
                        .param("tournamentSort", "date")
                        .param("playerPage", "1")
                        .param("playerSize", "1")
                        .param("playerSort", "totalPoints")
                        .param("playerDir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tournaments.number").value(1))
                .andExpect(jsonPath("$.tournaments.content.length()").value(1))
                .andExpect(jsonPath("$.players.number").value(1))
                .andExpect(jsonPath("$.players.content[0].pointsByTournament.length()").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/rankings/players", "/api/rankings/matrix"})
    void rejectsInvalidDatesAndReversedRanges(String endpoint) throws Exception {
        mockMvc.perform(get(endpoint).param("start", "2004-02-30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("start must be a valid date in YYYY-MM-DD format."));

        mockMvc.perform(get(endpoint).param("end", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("end must be a valid date in YYYY-MM-DD format."));

        mockMvc.perform(get(endpoint).param("start", "2005-01-02").param("end", "2005-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Start date must be on or before end date."));
    }

    @ParameterizedTest
    @CsvSource({
            "tournamentPage, -1, tournamentPage must be zero or greater.",
            "playerPage, -1, playerPage must be zero or greater.",
            "tournamentSize, 0, tournamentSize must be greater than zero.",
            "playerSize, -1, playerSize must be greater than zero.",
            "playerSize, abc, playerSize must be an integer.",
            "playerPage, 2147483647, player page offset is too large."
    })
    void rejectsInvalidMatrixPagination(String parameter, String value, String detail) throws Exception {
        mockMvc.perform(get("/api/rankings/matrix").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(detail));
    }

    @Test
    void listPagesReturnSeededDataWithPagingParameters() throws Exception {
        mockMvc.perform(get("/api/tournaments")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10));

        mockMvc.perform(get("/api/players")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10));
    }
}
