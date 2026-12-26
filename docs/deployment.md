# Deployment

ShopFlow ships three ways: containers, a Windows installer and the CI pipeline that produces both.

## Containers

```bash
docker compose up --build
```

| Service | Port | Notes |
| --- | --- | --- |
| frontend | 8080 | React build served by nginx |
| backend | 8090 | Spring Boot API, Flyway migrates on start |
| database | 5432 | PostgreSQL 16, data in the `shopflow-db` volume |

The backend waits for the database health check before it starts. Configuration is read from the environment:

| Variable | Default | Used by |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/shop_flow_db` | backend |
| `DB_USERNAME` | `postgres` | backend |
| `DB_PASSWORD` | `postgres` in compose | backend |
| `JWT_SECRET` | development value | backend |
| `VITE_API_BASE_URL` | `http://localhost:8090/api/v1` | frontend build |

Set `JWT_SECRET` and `DB_PASSWORD` before running anything outside a laptop.

## Windows installer

The installer is built from the Flutter Windows release with Inno Setup.

```powershell
cd flutter
flutter build windows --release
& "C:\Program Files (x86)\Inno Setup 6\ISCC.exe" ..\deploy\windows\shopflow.iss
```

Output: `build/installer/ShopFlow-Setup-1.0.0.exe`. It installs to `C:\Program Files\ShopFlow`, adds a Start menu entry and an optional desktop shortcut, and registers an uninstaller in Apps and features.

## Continuous integration

`.github/workflows/ci.yml` runs four jobs on every push to `main` and every pull request:

- `backend`: Maven verify against a PostgreSQL 16 service container.
- `frontend`: install, lint and production build.
- `flutter`: analyze, test and web build.
- `windows-installer`: Windows release build plus the Inno Setup installer, uploaded as the `ShopFlow-Setup` artifact.

## Local development

```bash
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
cd flutter && flutter run -d chrome
```

The API listens on 8090. The React dev server proxies through `VITE_API_BASE_URL`, and the Flutter app reads `API_BASE_URL` at build time.
