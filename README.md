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

For an in-memory local database (no PostgreSQL password required), activate the `local` profile.
In IntelliJ, set **Active profiles** to `local` in the run configuration. From the command line:

```bash
cd LumiBackendAPI
./gradlew bootRun --args='--spring.profiles.active=local'
```

The local H2 database is temporary and is cleared when the backend stops; use PostgreSQL for
persistent local data and production.

1. Start PostgreSQL and create the `lumialert_db` database.
2. Copy `LumiBackendAPI/src/main/resources/application-example.properties` to
   `application.properties` in the same folder. Set `POSTGRES_PASSWORD` and
   `APP_BOOTSTRAP_ADMIN_EMAIL` in the shell (the latter must be the intended admin's verified
   Firebase email), plus `POSTGRES_DB` / `POSTGRES_USER` if you changed the defaults.
   `application.properties` is git-ignored — never commit credentials.
3. Start it:

```bash
cd LumiBackendAPI
./gradlew bootRun
```

The API listens on `http://localhost:8080`. `GET /api/hazards` without a Firebase bearer token
returns 401; this confirms the server is reachable, but is not an authenticated workflow test.

## Run with Docker Compose

Install Docker Desktop, copy `.env.example` to `.env`, set a strong `POSTGRES_PASSWORD`, and set
`INITIAL_ADMIN_EMAIL` to the email of the Firebase account that should become the initial admin.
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

- Emulator: the default `API_BASE_URL` is `http://10.0.2.2:8080/`.
- Real phone, debug only: build with `-PAPI_BASE_URL=http://<PC-LAN-IP>:8080/` (for example
  `-PAPI_BASE_URL=http://192.168.1.10:8080/`), keep the phone on the same Wi-Fi, and allow
  port 8080 through Windows Firewall. The same value can be supplied through the `API_BASE_URL`
  environment variable. Debug builds allow cleartext for local development; release builds require
  HTTPS and should be built with `-PAPI_BASE_URL=https://<your-api-host>/`.

### End-to-end workflow

1. Start PostgreSQL and the backend (`docker compose up --build` is the simplest local setup).
2. Build/install Android with the emulator URL or your device's reachable backend URL.
3. Sign in or register with Firebase. The app exchanges its Firebase ID token at
   `POST /api/auth/login`; the backend verifies it and returns the database-backed role.
4. Search for another registered account by exact email or phone in Chat, or send a friend
   request from that account's Activity post. The recipient must accept before either user can
   open a persisted one-to-one chat.
   The backend serves `/api/friends` and `/api/chats`; the app refreshes the active message thread.
5. Submit a hazard, then refresh/list hazards. The app sends authenticated requests to
   `/api/hazards`; reporting, community verification, and staff status updates are persisted by
   the backend. Activity posts support persistent likes and comments, and Share opens Android's
   chooser for apps such as Facebook and Telegram. Activity shows a badge for new posts from other
   users and clears it when opened. Chat shows an overall unread badge plus a count beside each
   friend with unread messages; opening that conversation clears its count. Notification inbox and unread-count requests use `/api/notifications`; the app
   registers its FCM device token after sign-in and unregisters it at logout.
6. To clear only the signed-in user’s app data, use Profile → Clear my data and confirm. Friend
    links, chats, likes, comments, community votes, notifications, push tokens, and saved places are removed; the
   account is kept and shared hazard reports remain but are anonymized.
7. To test staff workflows, promote a test account from an initial admin account in the app.
   The backend enforces roles on user management and report status changes.

## Authentication and roles

Sign-in is done with Firebase (email/password or Google). The app sends the Firebase ID token to
`POST /api/auth/login`; Spring verifies it and returns the profile. **Roles live only in
PostgreSQL** (`USER`, `MODERATOR`, `ADMIN`). Only the email explicitly configured in
`INITIAL_ADMIN_EMAIL` (Docker) or `APP_BOOTSTRAP_ADMIN_EMAIL` (direct run) is bootstrapped as
`ADMIN`; unset it after initial setup. No first-registrant promotion occurs.
The server returns 401 for a missing/invalid token and 403 for an insufficient role.

## Documentation

- `LumiAlertKH/LumiAlertKH-Project-Docs-KH.md` — project documentation (Khmer) and its `.docx`
- `LumiAlertKH/LumiAlertKH-Project-Review-KH.pptx` — review presentation (Khmer)
- `LumiAlertKH/LumiAlertKH-Project-Review.pptx` — review presentation (English)

## Known gaps

- Saved locations are stored on the device and do not sync across devices.
- Google sign-in requires the SHA-1 of the signing key registered in the Firebase console.
