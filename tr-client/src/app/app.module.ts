import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppComponent } from './app.component';
import { TournamentResultsComponent } from './tournaments/tournament-results/tournament-results.component';

@NgModule({
  declarations: [
    AppComponent,
    TournamentResultsComponent
  ],
  imports: [
    BrowserModule
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
