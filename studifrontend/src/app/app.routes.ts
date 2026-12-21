import { Routes } from '@angular/router';
import { Home } from './components/home/home';
import { adminGuard, authGuard } from './shared/guards';

/**
 * Die Startseite ist direkt eingebunden, alle anderen Seiten werden erst beim ersten Aufruf
 * geladen (Lazy Loading). Das hält das initiale Bundle klein.
 */
export const routes: Routes = [
  { path: '', component: Home, title: 'Home' },
  {
    path: 'login',
    loadComponent: () => import('./components/user/login/login').then((m) => m.Login),
    title: 'Login',
  },
  {
    path: 'student',
    loadComponent: () => import('./components/student/list/list').then((m) => m.List),
    canActivate: [authGuard],
    title: 'Studierende',
  },
  {
    path: 'register',
    loadComponent: () => import('./components/user/register/register').then((m) => m.Register),
    canActivate: [adminGuard],
    title: 'Nutzer anlegen',
  },
  { path: '**', redirectTo: '' },
];
