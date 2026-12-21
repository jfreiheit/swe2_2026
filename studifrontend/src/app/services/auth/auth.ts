import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { ADMIN_ROLE } from '../../shared/role';

const TOKEN_KEY = 'jwt_token';

/** Inhalt (Payload) des Tokens, den das Backend beim Login erzeugt. */
interface TokenPayload {
  sub: string;
  role: string;
  exp: number;
}

/**
 * Speichert den Token des eingeloggten Nutzers und stellt Nutzername und Rolle als Signals bereit.
 * Der Token liegt im Local Storage, damit ein Neuladen der Seite kein erneutes Login erfordert.
 */
@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly router = inject(Router);

  private readonly tokenSignal = signal<string | null>(AuthService.loadValidToken());
  private readonly payload = computed(() => {
    const token = this.tokenSignal();
    return token ? AuthService.decodeToken(token) : null;
  });

  readonly token = this.tokenSignal.asReadonly();
  readonly isLoggedIn = computed(() => this.payload() !== null);
  readonly username = computed(() => this.payload()?.sub ?? null);
  readonly role = computed(() => this.payload()?.role ?? null);
  readonly isAdmin = computed(() => this.role() === ADMIN_ROLE);

  setLoggedIn(token: string): void {
    if (!AuthService.decodeToken(token)) {
      throw new Error('Ungültiger Token');
    }
    localStorage.setItem(TOKEN_KEY, token);
    this.tokenSignal.set(token);
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    this.tokenSignal.set(null);
    this.router.navigate(['/login']);
  }

  /**
   * Liest den Payload (zweiter Teil von Header.Payload.Signature) aus. Er ist Base64url-kodiert;
   * TextDecoder sorgt dafür, dass auch Umlaute richtig ankommen. Die Signatur prüft nur das Backend.
   */
  static decodeToken(token: string): TokenPayload | null {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const bytes = Uint8Array.from(atob(base64), (char) => char.charCodeAt(0));
      const payload = JSON.parse(new TextDecoder().decode(bytes)) as TokenPayload;
      return payload.sub && payload.role ? payload : null;
    } catch {
      return null;
    }
  }

  /** Ein abgelaufener Token aus einer früheren Sitzung wird gar nicht erst verwendet. */
  private static loadValidToken(): string | null {
    const token = localStorage.getItem(TOKEN_KEY);
    const payload = token ? AuthService.decodeToken(token) : null;
    if (!payload || payload.exp * 1000 <= Date.now()) {
      localStorage.removeItem(TOKEN_KEY);
      return null;
    }
    return token;
  }
}
