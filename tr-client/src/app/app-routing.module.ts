import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RankingComponent } from './ranking/ranking.component';
import { RankingMatrixComponent } from './ranking/ranking-matrix.component';
import { PlayerListComponent } from './players/player-list.component';
import { PlayerDetailComponent } from './players/player-detail.component';
import { TournamentListComponent } from './tournaments/tournament-list.component';
import { TournamentDetailComponent } from './tournaments/tournament-detail.component';

const routes: Routes = [
  { path: '', component: RankingComponent },
  { path: 'ranking/matrix', component: RankingMatrixComponent },
  { path: 'players', component: PlayerListComponent },
  { path: 'players/:id', component: PlayerDetailComponent },
  { path: 'tournaments', component: TournamentListComponent },
  { path: 'tournaments/:id', component: TournamentDetailComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule]
})
export class AppRoutingModule { }
