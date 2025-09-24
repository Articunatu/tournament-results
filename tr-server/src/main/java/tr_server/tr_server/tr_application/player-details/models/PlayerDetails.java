import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
public class PlayerDetails {
    private UUID id;
    private String tag;
    private String fullName;
    private List<PlayerResultDto> results;
}
