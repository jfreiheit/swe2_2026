import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  provideRouter,
  Router,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';
import { AuthService } from '../services/auth/auth';
import { adminGuard, authGuard } from './guards';

describe('Guards', () => {
  const isLoggedIn = signal(false);
  const isAdmin = signal(false);

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: { isLoggedIn, isAdmin } }],
    });
  });

  function run(guard: typeof authGuard): boolean | UrlTree {
    return TestBed.runInInjectionContext(
      () => guard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot) as boolean | UrlTree,
    );
  }

  function url(result: boolean | UrlTree): string {
    return TestBed.inject(Router).serializeUrl(result as UrlTree);
  }

  test('authGuard leitet ohne Login zu /login', () => {
    isLoggedIn.set(false);

    expect(url(run(authGuard))).toBe('/login');
  });

  test('authGuard lässt eingeloggte Nutzer durch', () => {
    isLoggedIn.set(true);

    expect(run(authGuard)).toBe(true);
  });

  test('adminGuard leitet USER auf die Startseite', () => {
    isAdmin.set(false);

    expect(url(run(adminGuard))).toBe('/');
  });

  test('adminGuard lässt ADMIN durch', () => {
    isAdmin.set(true);

    expect(run(adminGuard)).toBe(true);
  });
});
