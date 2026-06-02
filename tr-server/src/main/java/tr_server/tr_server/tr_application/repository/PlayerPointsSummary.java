package tr_server.tr_server.tr_application.repository;

import java.util.UUID;

public record PlayerPointsSummary(
        UUID playerId,
        String tag,
        String firstName,
        String lastName,
        int totalPoints
) {
}
