# studifrontend

Angular-Frontend zum Backend [`studibackend`](../studibackend) (Lehrbeispiel SWE2, HTW Berlin).

- Login mit JWT, Logout, Anzeige von Nutzername und Rolle im Header
- Liste aller Studierenden (nur eingeloggt)
- Studierende anlegen, bearbeiten und löschen (nur Rolle `ADMIN`)
- Neue Nutzer anlegen (nur Rolle `ADMIN`)

Verwendet werden Angular 22 (standalone Components, Signals, zoneless), Angular Material und
Vitest für die Unit-Tests.

## Voraussetzungen

- Node.js **24.15** oder neuer (`node -v`)
- ein laufendes `studibackend` auf `http://localhost:8080` im Profil `dev`

Im Profil `dev` legt das Backend beim Start Beispieldaten an:

| Nutzername | Passwort   | Rolle |
|------------|------------|-------|
| `user1`    | `pass1234` | USER  |
| `user2`    | `pass1234` | USER  |
| `admin`    | `admin123` | ADMIN |

dazu 16 Studierende.

## Starten

```bash
npm install
npm start
```

Die Anwendung läuft dann unter <http://localhost:4200>. Das Backend erlaubt per CORS nur
Anfragen von dieser Adresse. Läuft das Frontend auf einem anderen Port, muss das Backend mit
`CORS_ALLOWED_ORIGINS=http://localhost:<port>` gestartet werden.

Die Adresse des Backends steht in `src/environments/environment.ts`.

## Testen

```bash
npm test                    # Vitest im Watch-Modus
npm test -- --watch=false   # einmal durchlaufen lassen (z.B. in CI)
npm test -- --watch=false --coverage
```

## Aufbau

```
src/app
├── app.config.ts            Router, HttpClient mit authInterceptor
├── app.routes.ts            Routen mit authGuard / adminGuard, Lazy Loading
├── components
│   ├── header, nav, footer, home
│   ├── user/login           Login-Formular
│   ├── user/register        Nutzer anlegen (ADMIN)
│   └── student
│       ├── list             Liste, hält den Zustand (Signal students)
│       ├── detail-card      eine Studentin; Outputs updated / deleted
│       ├── student-form     Formular zum Anlegen und Bearbeiten
│       └── delete-dialog    Rückfrage vor dem Löschen (MatDialog)
├── services                 AuthService, UserService, StudentService, RoleService
└── shared
    ├── auth-interceptor.ts  hängt den Token an, loggt bei 401 aus
    ├── guards.ts            authGuard, adminGuard
    ├── error-message.ts     macht aus ProblemDetail-Antworten lesbaren Text
    └── *.ts                 Interfaces User, Role, Student, LoginRequest/-Response
```

## Endpunkte des Backends, die das Frontend nutzt

| Methode | Pfad             | Wer             |
|---------|------------------|-----------------|
| POST    | `/user/login`    | alle            |
| GET     | `/student`       | eingeloggt      |
| POST    | `/student`       | ADMIN           |
| PATCH   | `/student/{id}`  | ADMIN           |
| DELETE  | `/student/{id}`  | ADMIN           |
| GET     | `/role`          | ADMIN           |
| POST    | `/user`          | ADMIN           |

Ohne gültigen Token antwortet das Backend mit `401`, mit Token, aber ohne Berechtigung mit `403`.
