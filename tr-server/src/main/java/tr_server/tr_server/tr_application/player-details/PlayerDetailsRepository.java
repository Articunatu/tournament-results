import java.util.Optional;
import java.util.UUID;

public interface IPlayerDetailsRepository {
    Optional<PlayerDetails> findById(UUID id);
}
