package tr_server.tr_server.tr_application.tournament;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tr_server.tr_server.tr_persistence.TournamentRepository;
import tr_server.tr_server.tr_persistence.ResultRepository;
import tr_server.tr_server.tr_domain.Tournament;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_application.tournament.TournamentSummary;
import tr_server.tr_server.tr_application.tournament.TournamentResultResponse;

import java.util.UUID;

@Service
public class TournamentApplicationService {
    private final TournamentRepository tournamentRepository;
    private final ResultRepository resultRepository;

    public TournamentApplicationService(TournamentRepository tournamentRepository, ResultRepository resultRepository) {
        this.tournamentRepository = tournamentRepository;
        this.resultRepository = resultRepository;
    }

    public Page<TournamentSummary> list(Pageable pageable) {
        Page<Tournament> page = tournamentRepository.findAll(pageable);
        return page.map(TournamentMapper::toSummary);
    }

    public TournamentSummary get(UUID id) {
        Tournament t = tournamentRepository.findById(id).orElseThrow();
        return TournamentMapper.toSummary(t);
    }

    public Page<TournamentResultResponse> getTournamentResults(UUID tournamentId, Pageable pageable) {
        Page<Result> page = resultRepository.findByTournamentId(tournamentId, pageable);
        return page.map(TournamentMapper::toTournamentResultResponse);
    }
}
