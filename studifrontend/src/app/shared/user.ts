import { Role } from './role';

/** Ein Nutzer, wie ihn das Backend zurückgibt (ohne Passwort). */
export interface User {
  id: number;
  username: string;
  email: string;
  role: Role;
}

/** Daten zum Anlegen eines Nutzers (POST /user). */
export interface UserRequest {
  username: string;
  email: string;
  password: string;
  roleId: number;
}
