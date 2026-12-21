-- PostgreSQL legt für Fremdschlüssel keinen Index an. Ohne Index muss die Datenbank z.B. beim
-- Löschen einer Rolle (Prüfung: hat sie noch Nutzer?) die ganze Tabelle users durchsuchen.
create index idx_users_role_id on users (role_id);
