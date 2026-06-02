package tr_server.tr_server.tr_application.tournament;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import tr_server.tr_server.tr_application.shared.ResultRepository;
import tr_server.tr_server.tr_application.tournament.extensions.TournamentMapper;
import tr_server.tr_server.tr_application.tournament.models.TournamentResultResponse;
import tr_server.tr_server.tr_application.tournament.models.TournamentSummary;
import tr_server.tr_server.tr_domain.Result;
import tr_server.tr_server.tr_domain.Tournament;

import java.util.UUID;

@Service
public class TournamentApplicationService {
    private final TournamentRepository tournamentRepository;
    private final ResultRepository resultRepository;
    private final TournamentMapper tournamentMapper;

    public TournamentApplicationService(TournamentRepository tournamentRepository, ResultRepository resultRepository, TournamentMapper tournamentMapper) {
        this.tournamentRepository = tournamentRepository;
        this.resultRepository = resultRepository;
        this.tournamentMapper = tournamentMapper;
    }

    public Page<TournamentSummary> list(Pageable pageable) {
        Page<Tournament> page = tournamentRepository.findAll(pageable);
        return page.map(tournamentMapper::toSummary);
    }

    public Page<TournamentSummary> listByPeriod(java.time.LocalDate start, java.time.LocalDate end, Pageable pageable) {
        Page<Tournament> page = tournamentRepository.findByDateBetween(start, end, pageable);
        return page.map(tournamentMapper::toSummary);
    }

    public TournamentSummary get(UUID id) {
        Tournament t = tournamentRepository.findById(id).orElseThrow();
        return tournamentMapper.toSummary(t);
    }

    public Page<TournamentResultResponse> getTournamentResults(UUID tournamentId, Pageable pageable) {
        Page<Result> page = resultRepository.findByTournamentId(tournamentId, pageable);
        return page.map(tournamentMapper::toTournamentResultResponse);
    }
}
