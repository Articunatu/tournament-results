import { Component, OnInit } from '@angular/core';
import { RankingService } from './ranking.service';

interface TournamentCol { id: string; name?: string; date?: string; }
interface PlayerRow { playerId: string; tag?: string; fullName?: string; totalPoints: number; pointsByTournament: number[] }

@Component({
    selector: 'app-ranking-matrix',
    templateUrl: './ranking-matrix.component.html'
})
export class RankingMatrixComponent implements OnInit {
    startDate = '';
    endDate = '';
    tournaments: TournamentCol[] = [];
    players: PlayerRow[] = [];
    totalPlayers = 0;
    loading = false;

    tournamentPage = 0; tournamentSize = 10;
    playerPage = 0; playerSize = 20;
    tournamentSort = 'date';
    tournamentDir = 'asc';
    playerSort = 'totalPoints';
    playerDir = 'desc';

    constructor(private svc: RankingService) {}

    ngOnInit(): void {
        const now = new Date();
        this.endDate = now.toISOString().slice(0,10);
        const prior = new Date(); prior.setMonth(prior.getMonth() - 3);
        this.startDate = prior.toISOString().slice(0,10);
        this.loadMatrix();
    }

    loadMatrix() {
        if (!this.startDate || !this.endDate) return;
        this.loading = true;
        this.svc.getRankingMatrix(this.startDate, this.endDate, this.tournamentPage, this.tournamentSize, this.playerPage, this.playerSize, this.tournamentSort, this.tournamentDir, this.playerSort, this.playerDir)
            .subscribe(res => {
                this.tournaments = (res.tournaments && res.tournaments.content) || [];
                this.players = (res.players && res.players.content) || [];
                this.totalPlayers = (res.players && res.players.totalElements) || 0;
                this.loading = false;
            }, () => this.loading = false);
    }

    onTournamentPage(p: number) { this.tournamentPage = p; this.loadMatrix(); }
    onPlayerPage(p: number) { this.playerPage = p; this.loadMatrix(); }
}
