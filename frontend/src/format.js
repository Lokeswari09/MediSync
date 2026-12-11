const CURRENCY_FIELDS = new Set(['amount', 'unitPrice']);

/** Formats a money value for display, returning an empty string when invalid. */
export function formatCurrency(value) {
 const amount = Number(value);
 if (!Number.isFinite(amount)) return '';
 return new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'}).format(amount);
}

/** Formats an ISO timestamp for display, falling back to the raw value. */
export function formatDateTime(value) {
 if (!value) return '';
 const date = new Date(value);
 if (Number.isNaN(date.getTime())) return String(value);
 return date.toLocaleString('en-US', {dateStyle: 'medium', timeStyle: 'short'});
}

/** Chooses the right display format for a table field. */
export function formatCell(field, value) {
 if (CURRENCY_FIELDS.has(field.name)) return formatCurrency(value);
 if (field.type === 'datetime-local' || field.name.endsWith('At')) return formatDateTime(value);
 return String(value ?? '');
}
