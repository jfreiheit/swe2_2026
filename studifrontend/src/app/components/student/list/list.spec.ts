import { HttpErrorResponse } from '@angular/common/http';
import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../services/auth/auth';
import { StudentService } from '../../../services/student/student';
import { Student } from '../../../shared/student';
import { List } from './list';

describe('List', () => {
  const students: Student[] = [
    { id: 1, vorname: 'Maria', nachname: 'Schmidt', matrikelnummer: 's0590001', semester: 3 },
    { id: 2, vorname: 'Jonas', nachname: 'Müller', matrikelnummer: 's0590002', semester: 1 },
  ];
  const isAdmin = signal(false);
  const studentService = { getAll: vi.fn(), create: vi.fn() };
  let fixture: ComponentFixture<List>;
  let component: List;

  async function render(): Promise<void> {
    await TestBed.configureTestingModule({
      imports: [List],
      providers: [
        { provide: AuthService, useValue: { isAdmin } },
        { provide: StudentService, useValue: studentService },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(List);
    component = fixture.componentInstance;
    await fixture.whenStable();
  }

  beforeEach(() => {
    vi.clearAllMocks();
    isAdmin.set(false);
    studentService.getAll.mockReturnValue(of(students));
  });

  test('zeigt für jede Studentin eine Karte', async () => {
    await render();

    expect(fixture.nativeElement.querySelectorAll('app-detail-card')).toHaveLength(2);
    expect(fixture.nativeElement.querySelector('.count').textContent).toBe('2');
  });

  test('weist USER darauf hin, dass sie nichts ändern können', async () => {
    await render();

    expect(fixture.nativeElement.textContent).toContain('nicht in der Rolle ADMIN');
    expect(fixture.nativeElement.textContent).not.toContain('Neue Studentin');
  });

  test('zeigt ADMIN den Button zum Anlegen', async () => {
    isAdmin.set(true);
    await render();

    expect(fixture.nativeElement.textContent).toContain('Neue Studentin');
  });

  test('entfernt eine gelöschte Studentin aus der Liste', async () => {
    await render();

    component.onStudentDeleted(1);
    await fixture.whenStable();

    expect(component.students().map((student) => student.id)).toEqual([2]);
    expect(fixture.nativeElement.querySelectorAll('app-detail-card')).toHaveLength(1);
  });

  test('ersetzt eine geänderte Studentin', async () => {
    await render();

    component.onStudentUpdated({ ...students[1], semester: 2 });

    expect(component.students()[1].semester).toBe(2);
  });

  test('hängt eine neu angelegte Studentin an', async () => {
    const neu: Student = {
      vorname: 'Lea',
      nachname: 'Klein',
      matrikelnummer: 's0590003',
      semester: 1,
    };
    studentService.create.mockReturnValue(of({ ...neu, id: 3 }));
    isAdmin.set(true);
    await render();

    component.onCreate(neu);

    expect(component.students()).toHaveLength(3);
    expect(component.showCreateForm()).toBe(false);
  });

  test('zeigt eine Fehlermeldung, wenn das Laden scheitert', async () => {
    studentService.getAll.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    await render();

    expect(fixture.nativeElement.querySelector('[role=alert]').textContent).toContain(
      'nicht erreichbar',
    );
  });
});
