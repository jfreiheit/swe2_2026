import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StudentForm } from './student-form';

describe('StudentForm', () => {
  let fixture: ComponentFixture<StudentForm>;
  let component: StudentForm;

  beforeEach(async () => {
    fixture = TestBed.createComponent(StudentForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  test('übernimmt die Daten aus dem Input student', async () => {
    fixture.componentRef.setInput('student', {
      id: 1,
      vorname: 'Maria',
      nachname: 'Schmidt',
      matrikelnummer: 's0590001',
      semester: 3,
    });
    await fixture.whenStable();

    expect(component.form.getRawValue()).toEqual({
      vorname: 'Maria',
      nachname: 'Schmidt',
      matrikelnummer: 's0590001',
      semester: 3,
    });
  });

  test('lehnt eine Matrikelnummer im falschen Format ab', () => {
    component.form.controls.matrikelnummer.setValue('12345');

    expect(component.form.controls.matrikelnummer.hasError('pattern')).toBe(true);
  });

  test('meldet gültige Eingaben über saved', () => {
    const saved = vi.fn();
    component.saved.subscribe(saved);
    component.form.setValue({
      vorname: 'Jonas',
      nachname: 'Müller',
      matrikelnummer: 's0590002',
      semester: 2,
    });

    component.onSubmit();

    expect(saved).toHaveBeenCalledWith({
      vorname: 'Jonas',
      nachname: 'Müller',
      matrikelnummer: 's0590002',
      semester: 2,
    });
  });

  test('meldet ungültige Eingaben nicht', () => {
    const saved = vi.fn();
    component.saved.subscribe(saved);

    component.onSubmit();

    expect(saved).not.toHaveBeenCalled();
  });
});
