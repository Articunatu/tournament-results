import { FilterMetadata, FilterService } from 'primeng/api';
import { TableLazyLoadEvent } from 'primeng/table';

export type TableFilters = TableLazyLoadEvent['filters'];

const { filters: matchModes } = new FilterService();

export function filterRows<T extends object>(rows: T[], filters: TableFilters): T[] {
    const active = Object.entries(filters ?? {}).filter(([, metadata]) => metadata != null);
    if (!active.length) return rows;

    return rows.filter(row => active.every(([field, metadata]) => {
        const configured = Array.isArray(metadata) ? metadata : metadata ? [metadata] : [];
        const constraints = configured.filter(({ value }) => value != null && value !== '');
        if (!constraints.length) return true;
        const value = row[field as keyof T];
        const matches = (constraint: FilterMetadata) => {
            const matchMode = constraint.matchMode ?? 'contains';
            const match = matchModes[matchMode];
            if (!match || value == null) return false;

            // Calendar filters use local dates. Parse date-only values without a UTC offset.
            const candidate = matchMode.startsWith('date') && typeof value === 'string'
                ? new Date(value + 'T00:00:00')
                : value;
            return match(candidate, constraint.value);
        };
        return constraints[0]?.operator === 'or' ? constraints.some(matches) : constraints.every(matches);
    }));
}
