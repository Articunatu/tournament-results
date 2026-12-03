export function dateRangeError(start: string, end: string): string {
    if (!start || !end) {
        return 'Enter both a start date and an end date.';
    }
    if (!isIsoDate(start) || !isIsoDate(end)) {
        return 'Enter valid dates in YYYY-MM-DD format.';
    }
    return start > end ? 'Start date must be on or before end date.' : '';
}

function isIsoDate(value: string): boolean {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return false;

    const date = new Date(value + 'T00:00:00Z');
    return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value;
}
