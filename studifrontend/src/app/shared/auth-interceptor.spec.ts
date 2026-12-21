import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { AuthService } from '../services/auth/auth';
import { authInterceptor } from './auth-interceptor';

describe('authInterceptor', () => {
  const token = signal<string | null>(null);
  const authService = { token, logout: vi.fn() };
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    token.set(null);
    authService.logout.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authService },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  test('schickt ohne Login keinen Authorization-Header', () => {
    http.get('/student').subscribe();

    const req = httpMock.expectOne('/student');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush([]);
  });

  test('hängt den Token als Bearer-Token an', () => {
    token.set('a.b.c');

    http.get('/student').subscribe();

    const req = httpMock.expectOne('/student');
    expect(req.request.headers.get('Authorization')).toBe('Bearer a.b.c');
    req.flush([]);
  });

  test('loggt bei 401 trotz Token aus und reicht den Fehler weiter', () => {
    token.set('abgelaufen');
    let status = 0;

    http.get('/student').subscribe({ error: (error) => (status = error.status) });
    httpMock.expectOne('/student').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(authService.logout).toHaveBeenCalled();
    expect(status).toBe(401);
  });

  test('loggt bei 403 nicht aus', () => {
    token.set('a.b.c');

    http.delete('/student/1').subscribe({ error: () => undefined });
    httpMock.expectOne('/student/1').flush(null, { status: 403, statusText: 'Forbidden' });

    expect(authService.logout).not.toHaveBeenCalled();
  });
});
