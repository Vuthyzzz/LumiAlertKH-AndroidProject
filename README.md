# LumiAlert KH

[![CI Build](https://github.com/Vuthyzzz/LumiAlertKH-AndroidProject/actions/workflows/ci.yml/badge.svg)](https://github.com/Vuthyzzz/LumiAlertKH-AndroidProject/actions/workflows/ci.yml)
[![Release](https://github.com/Vuthyzzz/LumiAlertKH-AndroidProject/actions/workflows/release.yml/badge.svg)](https://github.com/Vuthyzzz/LumiAlertKH-AndroidProject/actions/workflows/release.yml)

Road-hazard reporting app for Cambodia: citizens report floods, potholes and obstacles; the community confirms them; moderators and admins manage the reports. The UI is 100% Khmer.

- **Android app** — Kotlin, Jetpack Compose, Firebase Authentication, Retrofit (`LumiAlertKH/`)
- **Backend API** — Spring Boot 4, Java 21, PostgreSQL 16, Firebase ID-token verification (`LumiBackendAPI/`)
- **Database** — PostgreSQL database `lumialert_db`; Hibernate creates the users, hazard, notification and FCM device-token tables.

## Project layout

```
LumiAlertKH/                 Android project (build with ./gradlew)
  app/src/main/java/...      Kotlin source: data, domain, presentation, ui
LumiBackendAPI/              Spring Boot project (build with ./gradlew)
  src/main/java/...          config, controller, dto, entity, repository, security, service
  src/main/resources/        application-example.properties (copy to application.properties)
```

## Run the backend

1. Create the database: `CREATE DATABASE lumialert_db;`
2. Copy `LumiBackendAPI/src/main/resources/application-example.properties` to
   `application.properties` in the same folder and set your local PostgreSQL password.
   That file is git-ignored — never commit it.
3. Start it:

```bash
cd LumiBackendAPI
./gradlew bootRun
```

The API listens on `http://localhost:8080`. `GET /api/hazards` without a token returns 401 —
that is the expected health check.

## Run with Docker Compose

Install Docker Desktop, copy `.env.example` to `.env`, and set a strong `POSTGRES_PASSWORD`.
Then start PostgreSQL and the backend from the repository root:

```bash
docker compose up --build
```

The API is available at `http://localhost:8080`; PostgreSQL data is kept in the
`postgres_data` Docker volume. To change the published API port, set `API_PORT` in `.env`.
The Compose setup does not publish the database port to the host.

To enable FCM delivery, place the Firebase service-account JSON in
`LumiBackendAPI/secrets/firebase-admin.json` and set
`FIREBASE_SERVICE_ACCOUNT_PATH=/run/secrets/firebase-admin.json` in `.env`. The credential
is mounted read-only and excluded from Git and the Docker build context. Without it, the backend
still runs and stores in-app notifications, but does not send push notifications.

Stop the services with `docker compose down`. To also delete the database volume, run
`docker compose down --volumes` (this permanently removes local database data).

### Enable Android push notifications

The Android app registers its Firebase Cloud Messaging token with the authenticated backend.
To send push alerts, create a Firebase service-account key with Firebase Cloud Messaging access,
store it outside the repository, and set `FIREBASE_SERVICE_ACCOUNT_PATH` to its absolute path
before starting the backend. Without this credential, inbox notifications still work but push
delivery is disabled. Never commit the service-account JSON key.

## Run the Android app

```bash
cd LumiAlertKH
./gradlew assembleDebug
```

APK: `LumiAlertKH/app/build/outputs/apk/debug/app-debug.apk`

- Emulator: `API_BASE_URL` is `http://10.0.2.2:8080/` (already configured in `app/build.gradle.kts`).
- Real phone: change `API_BASE_URL` to your PC's LAN IP (e.g. `http://192.168.1.10:8080/`),
  keep the phone on the same Wi-Fi and allow port 8080 through Windows Firewall.

## Authentication and roles

Sign-in is done with Firebase (email/password or Google). The app sends the Firebase ID token to
`POST /api/auth/login`; Spring verifies it and returns the profile. **Roles live only in
PostgreSQL** (`USER`, `MODERATOR`, `ADMIN`); the first user to log in is bootstrapped as `ADMIN`.
The server returns 401 for a missing/invalid token and 403 for an insufficient role.

## Documentation

- `LumiAlertKH/LumiAlertKH-Project-Docs-KH.md` — project documentation (Khmer) and its `.docx`
- `LumiAlertKH/LumiAlertKH-Project-Review-KH.pptx` — review presentation (Khmer)
- `LumiAlertKH/LumiAlertKH-Project-Review.pptx` — review presentation (English)

## Known gaps

- Saved locations still use local sample data (no backend endpoints yet).
- Google sign-in requires the SHA-1 of the signing key registered in the Firebase console.
