import { HttpErrorResponse } from '@angular/common/http';

/**
 * Macht aus einer Fehlerantwort einen lesbaren Text. Das Backend antwortet im Format
 * RFC 9457 (application/problem+json) und liefert die Ursache im Feld "detail".
 */
export function errorMessage(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Das Backend ist nicht erreichbar. Läuft studibackend auf Port 8080?';
  }
  if (error.status === 403) {
    return 'Dafür fehlt Ihnen die Berechtigung.';
  }
  return error.error?.detail ?? `Fehler ${error.status}`;
}
