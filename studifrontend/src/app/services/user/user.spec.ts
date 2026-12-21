import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { LoginResponse } from '../../shared/login';
import { UserService } from './user';

describe('UserService', () => {
  const baseUrl = 'http://localhost:8080/user';
  let service: UserService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  test('login() schickt die Zugangsdaten per POST an /user/login', () => {
    const response: LoginResponse = {
      token: 'a.b.c',
      username: 'user1',
      email: 'user1@htw-berlin.de',
      message: 'Login erfolgreich',
    };
    let result: LoginResponse | undefined;

    service.login({ username: 'user1', password: 'pass1234' }).subscribe((r) => (result = r));

    const req = httpMock.expectOne(`${baseUrl}/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ username: 'user1', password: 'pass1234' });
    req.flush(response);
    expect(result).toEqual(response);
  });

  test('create() legt einen Nutzer per POST /user an', () => {
    const user = {
      username: 'anna',
      email: 'anna@htw-berlin.de',
      password: 'geheim123',
      roleId: 1,
    };

    service.create(user).subscribe();

    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(user);
    req.flush({
      id: 4,
      username: 'anna',
      email: 'anna@htw-berlin.de',
      role: { id: 1, name: 'USER' },
    });
  });
});
