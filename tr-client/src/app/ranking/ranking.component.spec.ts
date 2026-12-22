import { CommonModule } from '@angular/common';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { By } from '@angular/platform-browser';
import { Table, TableModule } from 'primeng/table';
import { TableColumnFilterComponent } from '../shared/table-column-filter.component';
import { of, throwError } from 'rxjs';

import { RankingComponent } from './ranking.component';
import { RankingService } from './ranking.service';

describe('RankingComponent', () => {
    let component: RankingComponent;
    let fixture: ComponentFixture<RankingComponent>;
    let element: HTMLElement;
    const getPlayerRanking = jasmine.createSpy('getPlayerRanking');
    const page = {
        content: [{ playerId: 'player-1', tag: 'Player One', points: 10 }],
        totalElements: 25
    };

    beforeEach(() => {
        getPlayerRanking.calls.reset();
        getPlayerRanking.and.returnValue(of(page));
        TestBed.configureTestingModule({
            imports: [CommonModule, FormsModule, NoopAnimationsModule, TableModule, TableColumnFilterComponent],
            declarations: [RankingComponent],
            providers: [{ provide: RankingService, useValue: { getPlayerRanking } }],
            schemas: [NO_ERRORS_SCHEMA]
        });
        fixture = TestBed.createComponent(RankingComponent);
        component = fixture.componentInstance;
        element = fixture.nativeElement;
        fixture.detectChanges();
    });

    function applyDates(): void {
        element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
        fixture.detectChanges();
    }

    it('uses the applied dates when paging and resets the table when new dates are applied', () => {
        expect(getPlayerRanking).toHaveBeenCalledTimes(1);
        const initialStart = component.startDate;
        component.startDate = '2004-01-01';
        element.querySelector<HTMLButtonElement>('.p-paginator-next')!.click();
        fixture.detectChanges();

        expect(getPlayerRanking.calls.mostRecent().args.slice(0, 4))
            .toEqual([initialStart, component.endDate, 1, 10]);

        applyDates();

        expect(getPlayerRanking.calls.mostRecent().args.slice(0, 4))
            .toEqual(['2004-01-01', component.endDate, 0, 10]);
        expect(element.querySelector<HTMLButtonElement>('.p-paginator-prev')!.disabled).toBeTrue();
    });

    it('passes column filters to the service and resets pagination', fakeAsync(() => {
        element.querySelector<HTMLButtonElement>('.p-paginator-next')!.click();
        fixture.detectChanges();

        const table = fixture.debugElement.query(By.directive(Table)).componentInstance as Table;
        table.filter(1000, 'points', 'gte');
        tick(table.filterDelay);
        fixture.detectChanges();

        const args = getPlayerRanking.calls.mostRecent().args;
        expect(args[2]).toBe(0);
        expect(args[5].points).toEqual({ value: 1000, matchMode: 'gte' });
    }));

    it('rejects reversed, missing, and invalid dates before fetching', () => {
        component.startDate = '2004-01-02';
        component.endDate = '2004-01-01';
        applyDates();
        expect(element.querySelector('[role="alert"]')?.textContent).toContain('on or before');

        component.endDate = '';
        applyDates();
        expect(element.querySelector('[role="alert"]')?.textContent).toContain('Enter both');
        component.endDate = '2004-02-30';
        applyDates();
        expect(element.querySelector('[role="alert"]')?.textContent).toContain('Enter valid dates');
        expect(getPlayerRanking).toHaveBeenCalledTimes(1);
    });

    it('clears stale results and shows a retry message when the refresh fails', () => {
        getPlayerRanking.and.returnValue(throwError(() => new Error('Request failed')));
        component.startDate = '2004-01-01';

        applyDates();

        expect(element.querySelector('[role="alert"]')?.textContent).toContain('Could not load');
        expect(element.textContent).not.toContain('Player One');

        getPlayerRanking.and.returnValue(of(page));
        applyDates();
        expect(element.querySelector('[role="alert"]')).toBeNull();
        expect(element.textContent).toContain('Player One');
    });
});
