import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { fakeToken } from '../../../testing/fake-token';
import { AuthService } from './auth';

describe('AuthService', () => {
  const router = { navigate: vi.fn() };

  function createService(): AuthService {
    TestBed.configureTestingModule({ providers: [{ provide: Router, useValue: router }] });
    return TestBed.inject(AuthService);
  }

  beforeEach(() => {
    localStorage.clear();
    router.navigate.mockClear();
  });

  test('ist ohne Token nicht eingeloggt', () => {
    const service = createService();

    expect(service.isLoggedIn()).toBe(false);
    expect(service.username()).toBeNull();
    expect(service.role()).toBeNull();
  });

  test('setLoggedIn() liest Nutzername und Rolle aus dem Token', () => {
    const service = createService();
    const token = fakeToken('admin', 'ADMIN');

    service.setLoggedIn(token);

    expect(service.isLoggedIn()).toBe(true);
    expect(service.username()).toBe('admin');
    expect(service.role()).toBe('ADMIN');
    expect(service.isAdmin()).toBe(true);
    expect(localStorage.getItem('jwt_token')).toBe(token);
  });

  test('setLoggedIn() lehnt einen kaputten Token ab', () => {
    const service = createService();

    expect(() => service.setLoggedIn('kein.jwt')).toThrow('Ungültiger Token');
    expect(service.isLoggedIn()).toBe(false);
  });

  test('logout() löscht den Token und leitet zum Login', () => {
    const service = createService();
    service.setLoggedIn(fakeToken('user1', 'USER'));

    service.logout();

    expect(service.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('jwt_token')).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  test('übernimmt einen gültigen Token aus dem Local Storage', () => {
    localStorage.setItem('jwt_token', fakeToken('user1', 'USER'));

    const service = createService();

    expect(service.username()).toBe('user1');
    expect(service.isAdmin()).toBe(false);
  });

  test('verwirft einen abgelaufenen Token aus dem Local Storage', () => {
    localStorage.setItem('jwt_token', fakeToken('user1', 'USER', -60));

    const service = createService();

    expect(service.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('jwt_token')).toBeNull();
  });

  test('decodeToken() kommt mit Umlauten zurecht', () => {
    expect(AuthService.decodeToken(fakeToken('jörg', 'USER'))?.sub).toBe('jörg');
  });
});
