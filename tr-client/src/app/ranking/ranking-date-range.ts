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

export function atpPresentRange(today: Date): { start: string; end: string } {
    const year = today.getFullYear();
    const month = today.getMonth();
    const day = today.getDate();
    const lastDayInStartMonth = new Date(year - 1, month + 1, 0).getDate();

    return {
        start: formatDate(year - 1, month, Math.min(day, lastDayInStartMonth)),
        end: formatDate(year, month, day)
    };
}

function formatDate(year: number, month: number, day: number): string {
    return [String(year), String(month + 1).padStart(2, '0'), String(day).padStart(2, '0')].join('-');
}
