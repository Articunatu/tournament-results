import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { TableModule } from 'primeng/table';
import { TableColumnFilterComponent } from '../shared/table-column-filter.component';
import { of } from 'rxjs';
import { PlayerDetailComponent } from './player-detail.component';
import { PlayerResult, PlayerService } from './player.service';

describe('PlayerDetailComponent', () => {
    it('shows known placements, missing placements and recorded points including zero', () => {
        const results: PlayerResult[] = [
            { id: 'a', tournamentId: 'old', tournamentName: 'Historical', placement: 2, points: 600 },
            { id: 'b', tournamentId: 'new', tournamentName: 'Imported', placement: null, points: 0 }
        ];
        TestBed.configureTestingModule({
            imports: [CommonModule, NoopAnimationsModule, TableModule, TableColumnFilterComponent],
            declarations: [PlayerDetailComponent],
            providers: [
                { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id: 'player' }) } } },
                {
                    provide: PlayerService,
                    useValue: {
                        getPlayer: () => of({ id: 'player', tag: 'Player', totalPoints: 600 }),
                        getPlayerResults: () => of({ content: results, totalElements: 2 })
                    }
                }
            ],
            schemas: [NO_ERRORS_SCHEMA]
        });

        const fixture = TestBed.createComponent(PlayerDetailComponent);
        fixture.detectChanges();

        const element = fixture.nativeElement as HTMLElement;
        const rows = Array.from(element.querySelectorAll('tbody tr'), row =>
            Array.from(row.querySelectorAll('td'), cell => cell.textContent?.trim()));
        expect(rows).toEqual([
            ['Historical', '', '2', '600'],
            ['Imported', '', '—', '0']
        ]);
    });
});
