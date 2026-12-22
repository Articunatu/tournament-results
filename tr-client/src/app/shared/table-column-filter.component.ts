import { Component, Input } from '@angular/core';
import { TableModule } from 'primeng/table';

@Component({
    selector: 'app-table-column-filter',
    standalone: true,
    imports: [TableModule],
    template: `
        <p-columnFilter [field]="field" [type]="type" display="menu"
            (click)="$event.stopPropagation()" (keydown)="$event.stopPropagation()"></p-columnFilter>
    `
})
export class TableColumnFilterComponent {
    @Input({ required: true }) field!: string;
    @Input() type: 'text' | 'numeric' | 'date' = 'text';
}
