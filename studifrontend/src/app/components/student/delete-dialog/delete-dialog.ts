import { Component, inject } from '@angular/core';
import { MatButton } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialogActions,
  MatDialogClose,
  MatDialogContent,
  MatDialogTitle,
} from '@angular/material/dialog';
import { Student } from '../../../shared/student';

export interface DeleteDialogData {
  student: Student;
}

/** Fragt nach, bevor eine Studentin gelöscht wird. Schließt mit true (Löschen) oder false. */
@Component({
  selector: 'app-delete-dialog',
  imports: [MatDialogTitle, MatDialogContent, MatDialogActions, MatDialogClose, MatButton],
  template: `
    <h2 mat-dialog-title>Studentin löschen?</h2>
    <mat-dialog-content>
      Soll <strong>{{ data.student.vorname }} {{ data.student.nachname }}</strong> ({{
        data.student.matrikelnummer
      }}) wirklich gelöscht werden?
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button [mat-dialog-close]="false">Abbrechen</button>
      <button mat-flat-button class="danger" [mat-dialog-close]="true">Löschen</button>
    </mat-dialog-actions>
  `,
  styles: `
    .danger {
      --mat-button-filled-container-color: var(--mat-sys-error);
      --mat-button-filled-label-text-color: var(--mat-sys-on-error);
    }
  `,
})
export class DeleteDialog {
  readonly data = inject<DeleteDialogData>(MAT_DIALOG_DATA);
}
