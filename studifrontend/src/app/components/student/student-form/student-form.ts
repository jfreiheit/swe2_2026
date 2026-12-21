import { Component, effect, inject, input, output } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatError, MatFormField, MatInput, MatLabel } from '@angular/material/input';
import { Student } from '../../../shared/student';

/**
 * Formular für die Daten einer Studentin. Wird zum Anlegen (in der Liste) und zum Bearbeiten
 * (in der Detail-Karte) verwendet. Die Komponente speichert nichts selbst, sondern meldet die
 * eingegebenen Daten über das Output "saved" an die Eltern-Komponente.
 */
@Component({
  selector: 'app-student-form',
  imports: [ReactiveFormsModule, MatButton, MatError, MatFormField, MatInput, MatLabel],
  templateUrl: './student-form.html',
  styleUrl: './student-form.css',
})
export class StudentForm {
  /** Vorhandene Daten zum Bearbeiten; ohne Angabe ist das Formular leer. */
  readonly student = input<Student | null>(null);
  readonly submitLabel = input('Speichern');

  readonly saved = output<Student>();
  readonly cancelled = output<void>();

  readonly form = inject(NonNullableFormBuilder).group({
    vorname: ['', Validators.required],
    nachname: ['', Validators.required],
    matrikelnummer: ['', [Validators.required, Validators.pattern(/^s0\d{6}$/)]],
    semester: [1, [Validators.required, Validators.min(1), Validators.max(20)]],
  });

  constructor() {
    effect(() => {
      const student = this.student();
      if (student) {
        this.form.patchValue(student);
      }
    });
  }

  onSubmit(): void {
    if (this.form.valid) {
      const value = this.form.getRawValue();
      this.saved.emit({ ...value, semester: Number(value.semester) });
    }
  }

  reset(): void {
    this.form.reset();
  }
}
