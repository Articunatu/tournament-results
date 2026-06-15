package tr_server.tr_server.tr_webapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tournamentResultsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tournament Results API")
                        .description("API for tournament, player, result, and ranking data.")
                        .version("v1"));
    }
}
