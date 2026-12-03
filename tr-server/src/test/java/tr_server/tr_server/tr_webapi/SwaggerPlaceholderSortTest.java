package tr_server.tr_server.tr_webapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
