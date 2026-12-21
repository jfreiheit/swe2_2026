import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  FormGroupDirective,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatError, MatFormField, MatInput, MatLabel } from '@angular/material/input';
import { MatOption, MatSelect } from '@angular/material/select';
import { RoleService } from '../../../services/role/role';
import { UserService } from '../../../services/user/user';
import { errorMessage } from '../../../shared/error-message';

/** Legt einen neuen Nutzer an (POST /user). Nur für ADMIN erreichbar, siehe adminGuard. */
@Component({
  selector: 'app-register',
  imports: [
    ReactiveFormsModule,
    MatButton,
    MatError,
    MatFormField,
    MatInput,
    MatLabel,
    MatSelect,
    MatOption,
  ],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  private readonly userService = inject(UserService);

  /** Die Rollen kommen aus dem Backend (GET /role). */
  readonly roles = toSignal(inject(RoleService).getAll(), { initialValue: [] });

  readonly registerForm = inject(NonNullableFormBuilder).group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    roleId: [0, Validators.min(1)],
  });

  readonly message = signal<string | null>(null);
  readonly error = signal<string | null>(null);

  onSubmit(formDirective: FormGroupDirective): void {
    if (this.registerForm.invalid) {
      return;
    }
    this.message.set(null);
    this.error.set(null);
    this.userService.create(this.registerForm.getRawValue()).subscribe({
      next: (user) => {
        this.message.set(`Nutzer ${user.username} mit Rolle ${user.role.name} angelegt.`);
        formDirective.resetForm();
        this.registerForm.reset();
      },
      error: (error: HttpErrorResponse) => this.error.set(errorMessage(error)),
    });
  }
}
