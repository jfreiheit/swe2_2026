import { HttpErrorResponse } from '@angular/common/http';

/**
 * Macht aus einer Fehlerantwort einen lesbaren Text. Das Backend antwortet im Format
 * RFC 9457 (application/problem+json) und liefert die Ursache im Feld "detail".
 * Bei ungültigen Eingaben (400) stehen die Meldungen je Feld zusätzlich im Feld "errors".
 */
export function errorMessage(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Das Backend ist nicht erreichbar. Läuft studibackend auf Port 8080?';
  }
  if (error.status === 403) {
    return 'Dafür fehlt Ihnen die Berechtigung.';
  }
  const detail: string = error.error?.detail ?? `Fehler ${error.status}`;
  const fieldErrors = error.error?.errors as Record<string, string[]> | undefined;
  if (!fieldErrors) {
    return detail;
  }
  return [detail, ...Object.values(fieldErrors).flat()].join(' ');
}
