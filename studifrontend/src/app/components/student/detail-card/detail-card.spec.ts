import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { of } from 'rxjs';
import { AuthService } from '../../../services/auth/auth';
import { StudentService } from '../../../services/student/student';
import { Student } from '../../../shared/student';
import { DetailCard } from './detail-card';

describe('DetailCard', () => {
  const maria: Student = {
    id: 1,
    vorname: 'Maria',
    nachname: 'Schmidt',
    matrikelnummer: 's0590001',
    semester: 3,
  };
  const isAdmin = signal(false);
  const studentService = { update: vi.fn(), delete: vi.fn() };
  const dialog = { open: vi.fn() };
  let fixture: ComponentFixture<DetailCard>;
  let component: DetailCard;

  beforeEach(async () => {
    vi.clearAllMocks();
    isAdmin.set(false);
    await TestBed.configureTestingModule({
      imports: [DetailCard],
      providers: [
        { provide: AuthService, useValue: { isAdmin } },
        { provide: StudentService, useValue: studentService },
        { provide: MatDialog, useValue: dialog },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(DetailCard);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('student', maria);
    await fixture.whenStable();
  });

  function buttons(): HTMLButtonElement[] {
    return Array.from(fixture.nativeElement.querySelectorAll('button'));
  }

  test('zeigt Name, Matrikelnummer und Semester', () => {
    const text = fixture.nativeElement.textContent;

    expect(text).toContain('Maria Schmidt');
    expect(text).toContain('s0590001');
    expect(text).toContain('Semester: 3');
  });

  test('zeigt für USER keine Buttons', () => {
    expect(buttons()).toHaveLength(0);
  });

  test('zeigt für ADMIN Bearbeiten und Löschen', async () => {
    isAdmin.set(true);
    await fixture.whenStable();

    expect(buttons().map((button) => button.getAttribute('aria-label'))).toEqual([
      'Bearbeiten',
      'Löschen',
    ]);
  });

  test('löscht nach Bestätigung im Dialog und meldet die id', () => {
    dialog.open.mockReturnValue({ afterClosed: () => of(true) });
    studentService.delete.mockReturnValue(of(undefined));
    const deleted = vi.fn();
    component.deleted.subscribe(deleted);

    component.onDelete();

    expect(studentService.delete).toHaveBeenCalledWith(1);
    expect(deleted).toHaveBeenCalledWith(1);
  });

  test('löscht nicht, wenn der Dialog abgebrochen wird', () => {
    dialog.open.mockReturnValue({ afterClosed: () => of(false) });

    component.onDelete();

    expect(studentService.delete).not.toHaveBeenCalled();
  });

  test('speichert Änderungen per update() und meldet das Ergebnis', () => {
    const changed = { ...maria, semester: 4 };
    studentService.update.mockReturnValue(of(changed));
    const updated = vi.fn();
    component.updated.subscribe(updated);
    component.isEditMode.set(true);

    component.onSave(changed);

    expect(studentService.update).toHaveBeenCalledWith(1, changed);
    expect(updated).toHaveBeenCalledWith(changed);
    expect(component.isEditMode()).toBe(false);
  });
});
