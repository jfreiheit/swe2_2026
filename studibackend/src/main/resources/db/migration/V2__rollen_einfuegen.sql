-- Die beiden Rollen gehören zum Schema: Ohne sie kann kein Nutzer angelegt werden.
-- Deshalb legt sie eine Migration an und nicht mehr Java-Code beim Start (früher: RoleSeeder).
insert into roles (name) values ('USER');
insert into roles (name) values ('ADMIN');
