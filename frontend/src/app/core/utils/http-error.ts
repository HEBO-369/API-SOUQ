import { HttpErrorResponse } from '@angular/common/http';

export function getErrorMessage(
  err: HttpErrorResponse,
  fallback = 'Something went wrong. Please try again.'
): string {
  if (err.status === 0) return 'Cannot reach the server. Please try again later.';
  return err.error?.message ?? fallback;
}
