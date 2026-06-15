package tr_server.tr_server.tr_webapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
