package tr_server.tr_server.tr_application.tournament;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr_server.tr_server.tr_application.repository.ResultRepository;
import tr_server.tr_server.tr_domain.Result;

import java.util.List;
import java.util.UUID;

@Service
public class TournamentPointsService {
    private final ResultRepository resultRepository;

    public TournamentPointsService(ResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    @Transactional
    public void recomputePointsForTournament(UUID tournamentId) {
        List<Result> results = resultRepository.findAllByTournamentId(tournamentId);
        for (Result r : results) {
            r.updatePoints();
        }
        resultRepository.saveAll(results);
    }
}
