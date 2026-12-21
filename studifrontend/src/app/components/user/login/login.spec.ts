import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../services/auth/auth';
import { UserService } from '../../../services/user/user';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let component: Login;
  const userService = { login: vi.fn() };
  const authService = { setLoggedIn: vi.fn() };
  const router = { navigate: vi.fn() };

  beforeEach(async () => {
    vi.clearAllMocks();
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        { provide: UserService, useValue: userService },
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  test('ist im Entwicklungsmodus mit user1 vorbefüllt', () => {
    expect(component.loginForm.getRawValue()).toEqual({ username: 'user1', password: 'pass1234' });
  });

  test('ist ohne Passwort ungültig und der Button deaktiviert', async () => {
    component.loginForm.controls.password.setValue('');
    await fixture.whenStable();

    const button: HTMLButtonElement = fixture.nativeElement.querySelector('button[type=submit]');
    expect(component.loginForm.invalid).toBe(true);
    expect(button.disabled).toBe(true);
  });

  test('ruft bei ungültigem Formular login() nicht auf', () => {
    component.loginForm.setValue({ username: '', password: '' });

    component.onSubmit();

    expect(userService.login).not.toHaveBeenCalled();
  });

  test('zeigt das Passwort nach Klick auf das Auge im Klartext', async () => {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(
      'input[formcontrolname=password]',
    );
    const toggle: HTMLButtonElement = fixture.nativeElement.querySelector('button[matsuffix]');
    expect(input.type).toBe('password');

    toggle.click();
    await fixture.whenStable();

    expect(input.type).toBe('text');
  });

  test('speichert nach erfolgreichem Login den Token und navigiert zu /student', () => {
    userService.login.mockReturnValue(
      of({
        token: 'a.b.c',
        username: 'user1',
        email: 'user1@htw-berlin.de',
        message: 'Login erfolgreich',
      }),
    );

    component.onSubmit();

    expect(userService.login).toHaveBeenCalledWith({ username: 'user1', password: 'pass1234' });
    expect(authService.setLoggedIn).toHaveBeenCalledWith('a.b.c');
    expect(router.navigate).toHaveBeenCalledWith(['/student']);
  });

  test('zeigt bei falschen Zugangsdaten die Meldung des Backends an', async () => {
    userService.login.mockReturnValue(
      throwError(
        () => new HttpErrorResponse({ status: 401, error: { detail: 'Ungültige Zugangsdaten' } }),
      ),
    );

    component.onSubmit();
    await fixture.whenStable();

    const alert: HTMLElement = fixture.nativeElement.querySelector('[role=alert]');
    expect(alert.textContent).toContain('Ungültige Zugangsdaten');
    expect(authService.setLoggedIn).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  test('meldet, wenn das Backend nicht erreichbar ist', async () => {
    userService.login.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));

    component.onSubmit();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Das Backend ist nicht erreichbar');
  });
});
