import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal, viewChild } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { AuthService } from '../../../services/auth/auth';
import { StudentService } from '../../../services/student/student';
import { errorMessage } from '../../../shared/error-message';
import { Student } from '../../../shared/student';
import { DetailCard } from '../detail-card/detail-card';
import { StudentForm } from '../student-form/student-form';

/** Listet alle Studierenden auf. Die Liste hält den Zustand; die Karten melden Änderungen zurück. */
@Component({
  selector: 'app-list',
  imports: [DetailCard, StudentForm, MatButton, MatIcon],
  templateUrl: './list.html',
  styleUrl: './list.css',
})
export class List implements OnInit {
  private readonly studentService = inject(StudentService);
  private readonly createForm = viewChild(StudentForm);

  readonly isAdmin = inject(AuthService).isAdmin;
  readonly students = signal<Student[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly showCreateForm = signal(false);

  ngOnInit(): void {
    this.studentService.getAll().subscribe({
      next: (students) => {
        this.students.set(students);
        this.loading.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.error.set(errorMessage(error));
        this.loading.set(false);
      },
    });
  }

  onCreate(student: Student): void {
    this.error.set(null);
    this.studentService.create(student).subscribe({
      next: (created) => {
        this.students.update((students) => [...students, created]);
        this.createForm()?.reset();
        this.showCreateForm.set(false);
      },
      error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
    });
  }

  onStudentDeleted(id: number): void {
    this.students.update((students) => students.filter((student) => student.id !== id));
  }

  onStudentUpdated(updated: Student): void {
    this.students.update((students) =>
      students.map((student) => (student.id === updated.id ? updated : student)),
    );
  }
}
