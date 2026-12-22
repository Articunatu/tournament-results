import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { TableModule } from 'primeng/table';
import { TableColumnFilterComponent } from '../shared/table-column-filter.component';
import { of } from 'rxjs';
import { atpPresentRange } from './ranking-date-range';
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
            imports: [CommonModule, FormsModule, NoopAnimationsModule, TableModule, TableColumnFilterComponent],
            declarations: [RankingMatrixComponent],
            providers: [{ provide: RankingService, useValue: { getRankingMatrix } }],
            schemas: [NO_ERRORS_SCHEMA]
        });
        const fixture = TestBed.createComponent(RankingMatrixComponent);
        const element: HTMLElement = fixture.nativeElement;
        fixture.detectChanges();

        expect(getRankingMatrix).toHaveBeenCalledTimes(1);
        const { start, end } = atpPresentRange(new Date());
        expect(getRankingMatrix.calls.mostRecent().args.slice(0, 2)).toEqual([start, end]);
        const headings = Array.from(element.querySelectorAll('thead th'), cell => cell.textContent?.trim());
        expect(headings).toEqual(['Tag', 'Points in date range', 'Tournament 0', 'Another tournament']);
        const cells = element.querySelectorAll('tbody td');
        expect(cells[1].textContent?.trim()).toBe('12');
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

        const apply = () => element.querySelector<HTMLButtonElement>('button[label="Load matrix"]')!.click();
        const period = element.querySelector<HTMLSelectElement>('#matrix-period')!;
        period.value = 'year';
        period.dispatchEvent(new Event('change'));
        fixture.detectChanges();
        const year = element.querySelector<HTMLSelectElement>('#matrix-year')!;
        year.selectedIndex = Array.from(year.options).findIndex(option => option.text === '2004');
        year.dispatchEvent(new Event('change'));
        apply();
        expect(getRankingMatrix.calls.mostRecent().args.slice(0, 6)).toEqual(
            ['2004-01-01', '2004-12-31', 0, 10, 0, 20]
        );

        period.value = 'custom';
        period.dispatchEvent(new Event('change'));
        fixture.detectChanges();
        fixture.componentInstance.startDate = '2004-01-01';
        fixture.componentInstance.endDate = '2004-04-30';
        apply();
        fixture.detectChanges();
        expect(getRankingMatrix.calls.mostRecent().args.slice(0, 2)).toEqual(['2004-01-01', '2004-04-30']);
        expect(getRankingMatrix.calls.mostRecent().args.slice(2, 6)).toEqual([0, 10, 0, 20]);
        expect(element.textContent).toContain('Points in date range');
    });
});

describe('atpPresentRange', () => {
    it('uses the corresponding local calendar day one year earlier', () => {
        expect(atpPresentRange(new Date(2026, 11, 4, 23, 30))).toEqual({
            start: '2025-12-04', end: '2026-12-04'
        });
    });

    it('uses February 28 when the previous year has no leap day', () => {
        expect(atpPresentRange(new Date(2024, 1, 29))).toEqual({
            start: '2023-02-28', end: '2024-02-29'
        });
    });
});
