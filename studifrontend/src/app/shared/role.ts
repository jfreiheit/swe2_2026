/** Eine Rolle, wie sie GET /role liefert. Rollen sind im Backend eine Tabelle, kein Enum. */
export interface Role {
  id: number;
  name: string;
}

/** Name der Rolle, die Studierende anlegen, ändern und löschen darf. */
export const ADMIN_ROLE = 'ADMIN';
