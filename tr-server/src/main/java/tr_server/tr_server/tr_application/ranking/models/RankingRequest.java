import lombok.Data;

@Data
public class RankingRequest {
    private OffsetDateTime start;
    private OffsetDateTime end;
}
