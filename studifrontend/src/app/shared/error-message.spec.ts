import { HttpErrorResponse } from '@angular/common/http';
import { errorMessage } from './error-message';

describe('errorMessage', () => {
  it('liefert detail aus der ProblemDetail-Antwort', () => {
    const error = new HttpErrorResponse({
      status: 404,
      error: { detail: 'Student nicht gefunden: 999' },
    });
    expect(errorMessage(error)).toBe('Student nicht gefunden: 999');
  });

  it('hängt bei 400 die Meldungen der einzelnen Felder an', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        detail: 'Die Eingabedaten sind ungültig.',
        errors: { password: ['Dieses Passwort ist zu leicht zu erraten'] },
      },
    });
    expect(errorMessage(error)).toBe(
      'Die Eingabedaten sind ungültig. Dieses Passwort ist zu leicht zu erraten',
    );
  });

  it('meldet ein nicht erreichbares Backend', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('nicht erreichbar');
  });
});
