import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, output, signal } from '@angular/core';
import { MatIconButton } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { MatTooltip } from '@angular/material/tooltip';
import { AuthService } from '../../../services/auth/auth';
import { StudentService } from '../../../services/student/student';
import { errorMessage } from '../../../shared/error-message';
import { Student } from '../../../shared/student';
import { DeleteDialog, DeleteDialogData } from '../delete-dialog/delete-dialog';
import { StudentForm } from '../student-form/student-form';

/**
 * Zeigt eine Studentin an. ADMIN kann sie bearbeiten und löschen; das Ergebnis meldet die Karte
 * über die Outputs "updated" und "deleted" an die Liste.
 */
@Component({
  selector: 'app-detail-card',
  imports: [MatIconButton, MatIcon, MatTooltip, StudentForm],
  templateUrl: './detail-card.html',
  styleUrl: './detail-card.css',
})
export class DetailCard {
  private readonly dialog = inject(MatDialog);
  private readonly studentService = inject(StudentService);

  readonly student = input.required<Student>();
  readonly deleted = output<number>();
  readonly updated = output<Student>();

  readonly isAdmin = inject(AuthService).isAdmin;
  readonly isEditMode = signal(false);
  readonly error = signal<string | null>(null);

  onSave(changes: Student): void {
    const id = this.student().id;
    if (id === undefined) {
      return;
    }
    this.error.set(null);
    this.studentService.update(id, changes).subscribe({
      next: (student) => {
        this.isEditMode.set(false);
        this.updated.emit(student);
      },
      error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
    });
  }

  onDelete(): void {
    const student = this.student();
    this.dialog
      .open<DeleteDialog, DeleteDialogData, boolean>(DeleteDialog, { data: { student } })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed && student.id !== undefined) {
          this.studentService.delete(student.id).subscribe({
            next: () => this.deleted.emit(student.id!),
            error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
          });
        }
      });
  }
}
