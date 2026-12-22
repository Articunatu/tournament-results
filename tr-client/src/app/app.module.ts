import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { MenubarModule } from 'primeng/menubar';
import { TagModule } from 'primeng/tag';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { RankingComponent } from './ranking/ranking.component';
import { RankingMatrixComponent } from './ranking/ranking-matrix.component';
import { PlayerListComponent } from './players/player-list.component';
import { PlayerDetailComponent } from './players/player-detail.component';
import { TournamentListComponent } from './tournaments/tournament-list.component';
import { TournamentDetailComponent } from './tournaments/tournament-detail.component';

import { TableColumnFilterComponent } from './shared/table-column-filter.component';

@NgModule({
  declarations: [
    AppComponent,
    RankingComponent,
    RankingMatrixComponent,
    PlayerListComponent,
    PlayerDetailComponent,
    TournamentListComponent,
    TournamentDetailComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    FormsModule,
    TableModule,
    TableColumnFilterComponent,
    ButtonModule,
    CardModule,
    InputTextModule,
    TagModule,
    MenubarModule,
    HttpClientModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
