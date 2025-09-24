import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppComponent } from './app.component';
import { TournamentResultsComponent } from './tournaments/tournament-results/tournament-results.component';
import { TournamentListComponent } from './tournaments/tournament-list/tournament-list.component';
import { PlayerListComponent } from './players/player-list/player-list.component';
import { PlayerResultsComponent } from './players/player-results/player-results.component';
import { RankingsComponent } from './rankings/rankings.component';

@NgModule({
  declarations: [
    AppComponent,
    TournamentResultsComponent,
    TournamentListComponent,
    PlayerListComponent,
    PlayerResultsComponent,
    RankingsComponent
  ],
  imports: [
    BrowserModule
  ],
  providers: [],
  bootstrap: [RankingsComponent]
})
export class AppModule { }
