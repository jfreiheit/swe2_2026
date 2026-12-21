import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../services/auth/auth';

interface MenuItem {
  path: string;
  label: string;
}

@Component({
  selector: 'app-nav',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './nav.html',
  styleUrl: './nav.css',
})
export class Nav {
  private readonly authService = inject(AuthService);

  /** Es werden nur die Menüpunkte angezeigt, die der aktuelle Nutzer auch aufrufen darf. */
  readonly items = computed<MenuItem[]>(() => {
    const items: MenuItem[] = [{ path: '/', label: 'Home' }];
    if (this.authService.isLoggedIn()) {
      items.push({ path: '/student', label: 'Studierende' });
    }
    if (this.authService.isAdmin()) {
      items.push({ path: '/register', label: 'Nutzer anlegen' });
    }
    return items;
  });
}
