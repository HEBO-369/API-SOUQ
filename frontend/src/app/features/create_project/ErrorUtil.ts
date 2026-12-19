import { HttpErrorResponse } from '@angular/common/http';

/** One readable line from one backend error item (string, or object with code/message/location). */
// eslint-disable-next-line @typescript-eslint/no-explicit-any
function formatItem(item: any): string {
  if (typeof item === 'string') return item;
  if (!item || typeof item !== 'object') return String(item);
  const where = item.path ?? item.location ?? item.field ?? item.pointer ?? '';
  const what = [item.code, item.message ?? item.defaultMessage].filter(Boolean).join(': ');
  return where ? `${where}: ${what || 'invalid value'}` : what || JSON.stringify(item);
}

/**
 * Reads the backend error and returns a list of lines.
 * The exact error shape is not final, so this looks for a list of errors first
 * (errors / violations / details ...) and falls back to a single message.
 */
export function extractErrors(e: HttpErrorResponse, fallback: string): string[] {
  if (e.status === 0) return ['Cannot reach the server. Check your connection.'];
  const body = e.error;
  if (Array.isArray(body) && body.length) return body.map(formatItem);
  if (body?.fieldErrors && !Array.isArray(body.fieldErrors)) {
    const fields = Object.entries(body.fieldErrors);
    if (fields.length) return fields.map(([field, message]) => field + " " + message);
  }
  if (typeof body === 'string' && body.trim()) return [body];
  if (body && typeof body === 'object') {
    const list = [body.errors, body.violations, body.details, body.fieldErrors, body.validationErrors].find(
      (x) => Array.isArray(x) && x.length > 0,
    );
    if (list) return list.map(formatItem);
    if (body.message) return [body.code ? `${body.code}: ${body.message}` : body.message];
    if (body.code) return [body.code];
  }
  if (e.status === 401 || e.status === 403) return ['You are not allowed to do this. Sign in again.'];
  return [fallback];
}

/** Single-line version, kept for the pages that show one message. */
export function extractError(e: HttpErrorResponse, fallback: string): string {
  return extractErrors(e, fallback).join(' | ');
}