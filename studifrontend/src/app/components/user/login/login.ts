import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, isDevMode, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatError, MatFormField, MatInput, MatLabel, MatSuffix } from '@angular/material/input';
import { MatIcon } from '@angular/material/icon';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth/auth';
import { UserService } from '../../../services/user/user';
import { errorMessage } from '../../../shared/error-message';

@Component({
  selector: 'app-login',
  imports: [
    ReactiveFormsModule,
    MatButton,
    MatIconButton,
    MatError,
    MatFormField,
    MatInput,
    MatLabel,
    MatSuffix,
    MatIcon,
  ],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  /** Im Entwicklungsmodus ist das Formular mit user1/pass1234 vorbefüllt. */
  readonly DEBUG = isDevMode();

  readonly loginForm = inject(NonNullableFormBuilder).group({
    username: [this.DEBUG ? 'user1' : '', Validators.required],
    password: [this.DEBUG ? 'pass1234' : '', Validators.required],
  });

  readonly hidePassword = signal(true);
  readonly error = signal<string | null>(null);
  readonly loading = signal(false);

  onSubmit(): void {
    if (this.loginForm.invalid) {
      return;
    }
    this.error.set(null);
    this.loading.set(true);
    this.userService.login(this.loginForm.getRawValue()).subscribe({
      next: (response) => {
        this.authService.setLoggedIn(response.token);
        this.loading.set(false);
        this.router.navigate(['/student']);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }
}
