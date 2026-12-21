import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from '../../services/auth/auth';
import { Nav } from './nav';

describe('Nav', () => {
  const isLoggedIn = signal(false);
  const isAdmin = signal(false);
  let fixture: ComponentFixture<Nav>;

  beforeEach(async () => {
    isLoggedIn.set(false);
    isAdmin.set(false);
    await TestBed.configureTestingModule({
      imports: [Nav],
      providers: [provideRouter([]), { provide: AuthService, useValue: { isLoggedIn, isAdmin } }],
    }).compileComponents();
    fixture = TestBed.createComponent(Nav);
    await fixture.whenStable();
  });

  function labels(): string[] {
    return Array.from<HTMLElement>(fixture.nativeElement.querySelectorAll('a')).map((a) =>
      a.textContent!.trim(),
    );
  }

  test('zeigt ohne Login nur Home', () => {
    expect(labels()).toEqual(['Home']);
  });

  test('zeigt USER zusätzlich die Studierenden', async () => {
    isLoggedIn.set(true);
    await fixture.whenStable();

    expect(labels()).toEqual(['Home', 'Studierende']);
  });

  test('zeigt ADMIN auch "Nutzer anlegen"', async () => {
    isLoggedIn.set(true);
    isAdmin.set(true);
    await fixture.whenStable();

    expect(labels()).toEqual(['Home', 'Studierende', 'Nutzer anlegen']);
  });
});
