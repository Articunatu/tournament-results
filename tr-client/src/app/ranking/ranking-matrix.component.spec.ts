import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { TableModule } from 'primeng/table';
import { of } from 'rxjs';
import { RankingMatrixComponent } from './ranking-matrix.component';
import { RankingMatrixResponse, RankingService } from './ranking.service';

describe('RankingMatrixComponent pagination', () => {
    it('pages players and tournaments independently and resets both when applying filters', () => {
        const getRankingMatrix = jasmine.createSpy('getRankingMatrix').and.callFake(
            (_start: string, _end: string, tournamentPage: number, tournamentSize: number,
                playerPage: number, playerSize: number) => of<RankingMatrixResponse>({
                tournaments: {
                    content: [
                        { id: 'first', name: 'Tournament ' + tournamentPage },
                        { id: 'second', name: 'Another tournament' }
                    ],
                    totalElements: 11,
                    totalPages: 2,
                    number: tournamentPage,
                    size: tournamentSize
                },
                players: {
                    content: [{ playerId: String(playerPage), tag: 'Player ' + playerPage,
                        totalPoints: 12, pointsByTournament: [null, 0] }],
                    totalElements: 25,
                    totalPages: 2,
                    number: playerPage,
                    size: playerSize
                }
            })
        );
        TestBed.configureTestingModule({
            imports: [CommonModule, FormsModule, NoopAnimationsModule, TableModule],
            declarations: [RankingMatrixComponent],
            providers: [{ provide: RankingService, useValue: { getRankingMatrix } }],
            schemas: [NO_ERRORS_SCHEMA]
        });
        const fixture = TestBed.createComponent(RankingMatrixComponent);
        const element: HTMLElement = fixture.nativeElement;
        fixture.detectChanges();

        expect(getRankingMatrix).toHaveBeenCalledTimes(1);
        const cells = element.querySelectorAll('tbody td');
        expect(cells[2].querySelector('[aria-label="No recorded result"]')?.textContent).toBe('—');
        expect(cells[3].textContent?.trim()).toBe('0');

        element.querySelector<HTMLButtonElement>('.p-paginator-next')!.click();
        fixture.detectChanges();
        expect(getRankingMatrix.calls.mostRecent().args.slice(2, 6)).toEqual([0, 10, 1, 20]);
        expect(element.textContent).toContain('Player 1');

        const nextTournaments = () => element.querySelectorAll<HTMLButtonElement>('nav button')[1];
        nextTournaments().click();
        fixture.detectChanges();
        expect(getRankingMatrix.calls.mostRecent().args.slice(2, 6)).toEqual([1, 10, 1, 20]);
        expect(element.textContent).toContain('Tournament 1');
        expect(nextTournaments().disabled).toBeTrue();

        fixture.componentInstance.startDate = '2004-01-01';
        element.querySelector<HTMLButtonElement>('button[label="Load matrix"]')!.click();
        fixture.detectChanges();
        expect(getRankingMatrix.calls.mostRecent().args[0]).toBe('2004-01-01');
        expect(getRankingMatrix.calls.mostRecent().args.slice(2, 6)).toEqual([0, 10, 0, 20]);
        expect(element.textContent).toContain('Points in date range');
    });
});
