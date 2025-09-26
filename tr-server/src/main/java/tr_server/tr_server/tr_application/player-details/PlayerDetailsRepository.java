import java.util.Optional;
import java.util.UUID;

public interface PlayerDetailsRepository {
    Optional<PlayerDetails> findById(UUID id);
}
