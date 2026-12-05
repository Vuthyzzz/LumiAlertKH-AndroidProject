# LumiAlert KH — Functions & Workflows Explained
*Remark notes for review: what each function is used for, and how each process/workflow runs.*
*Android app: `LumiAlertKH/` (Kotlin + Jetpack Compose) · Backend: `LumiBackendAPI/` (Spring Boot 4 + PostgreSQL 16)*

---

## 1. System overview

```
Android App (Khmer UI)                Spring Boot API (:8080)              PostgreSQL 16
┌────────────────────────┐   HTTPS    ┌──────────────────────────┐         ┌─────────────────┐
│ Compose screens        │ ─────────► │ FirebaseAuthFilter       │         │ users           │
│ Retrofit + OkHttp      │  Bearer    │ Controllers (3)          │ ──────► │ hazard_reports  │
│ Firebase Auth (token)  │  JWT       │ Services (3)             │  JPA    │ hazard_report_  │
│ SharedPreferences      │            │ FirebaseTokenVerifier    │         │   images        │
└────────────────────────┘            └──────────────────────────┘         └─────────────────┘
```

- **Android** = presentation + API client. It never decides a user's role and never computes report status — the **server is the source of truth**.
- **Backend** = security gate + business rules + database persistence.
- **Firebase** = identity provider only (sign-in + ID tokens); no Firebase database is used.

---

## 2. Android app — what each part is used for

| Component (file) | Used for |
|---|---|
| `MainActivity` | Entry point. Forces the Khmer locale, logs a Firebase `APP_OPEN` analytics event, builds the Scaffold with bottom navigation and the nav graph. |
| `core/network/NetworkStatus` | Detects real internet vs. "server unreachable" so the Home screen can show the correct offline banner. |
| `core/network/UiError` | Converts network/auth failures into user-friendly Khmer dialog/snackbar messages. |
| `data/model/Models.kt` | Domain objects shared by UI: `User`, `HazardReport`, `ReportStatus` (SUBMITTED→UNDER_REVIEW→VERIFIED→RESOLVED / REJECTED), `Severity`, `HazardCategory`, `NotificationItem`, `SavedLocation`. |
| `data/remote/ApiClient` | OkHttp + Retrofit factory. Its **auth interceptor** fetches the current Firebase ID token (`getIdToken`, auto-refresh) and attaches `Authorization: Bearer …` to every request. 10s/15s timeouts, Gson. |
| `HazardApiService` | The 5 hazard REST calls (list, by-id, create, verify, staff status change). |
| `AuthApiService` / `UserApiService` | `/api/auth/*` calls and the 2 admin user-management calls. |
| `BackendHazardRepository` | Single data holder for hazards: fetches via Retrofit, caches in a `StateFlow`, sets an `offline` flag on failure, maps DTOs → UI models with safe enum fallbacks. |
| `data/auth/FirebaseAuthRepository` | Email/password + Google sign-in, session restore from SharedPreferences, and **profile exchange** (sends ID token to backend, receives the server-assigned role). |
| `presentation/navigation/NavGraph` | All 15 routes; role gates: Moderator Dashboard needs MODERATOR/ADMIN, Admin Dashboard needs ADMIN, others show `NoAccessScreen`. |
| `presentation/screens/*` (12) | One composable per feature: Splash (session check + role refresh), Login/Register/Forgot, Home (list + search + offline banner), Map (simulated canvas map), Report (create form), Activity (my reports), Profile, HazardDetails, CommunityVerification, Notifications, SavedLocations (real SharedPreferences storage), Moderator + Admin dashboards. |
| `data/mock/MockData` | Demo users/reports/notifications used **only** by the Notifications screen and Compose previews — the production screens all talk to the backend. |

### Function → purpose quick map (Android)
- `rememberIsOnline()` → distinguishes no-internet vs server-down.
- `exchangeForProfile()` → "who am I on the server?" (returns server-assigned role).
- `refreshProfile()` (Splash) → picks up role changes made by an admin since last login.
- `hasValidSession()` → decides Splash → Home vs Login.
- `BackendHazardRepository.refresh()` → pull fresh hazard list; Retry button calls it.
- `createHazard(...)` → submits the report form; currently with **hardcoded coordinates (11.5732, 104.8984)** — no GPS yet.
- `submitVerification(...)` → community "still present?" vote.
- `updateReportStatus(id, VERIFIED/REJECTED)` → moderator Approve/Reject buttons.

---

## 3. Spring Boot backend — what each part is used for

| Component | Used for |
|---|---|
| `AndroidBackendApiApplication` | Boot entry point (`main`). |
| `security/FirebaseTokenVerifier` | Cryptographic proof that a token is genuine: RS256 + `kid` required, downloads Google's rotating public certs (1-hour cache), verifies the RSA signature, then checks issuer `https://securetoken.google.com/<project-id>`, audience = project id, `exp`, `iat`, `sub`. |
| `security/FirebaseAuthFilter` | Runs before every `/api/**` request (skips OPTIONS and `/api/auth/login`): verifies the token, then loads the DB user by `firebaseUid` (fallback email). **Unknown user → 401 "Account is not registered"** — users are created only by `/api/auth/login`. On success stores `AuthUser(id, uid, role)` in the request. |
| `security/Authorization` | `requireStaff()` / `requireAdmin()` checks read the request attribute → 401/403 via `GlobalExceptionHandler`. |
| `controller/AuthController` | `POST /api/auth/login` (token → profile), `GET /api/auth/me` (re-read role so admin changes apply). |
| `controller/HazardController` | The 5 hazard endpoints; the PATCH status endpoint is staff-only. |
| `controller/UserController` | All 6 user endpoints are **admin-only** (list, get, create, update, change role, delete). |
| `service/AuthService` | Login: verify → require email → find by uid/email → **create if new**; if the DB has **zero admins, the first user becomes ADMIN** (bootstrap rule). |
| `service/HazardService` | Create (status forced `SUBMITTED`, anonymous name fallback), verification counting, staff status updates. |
| `service/UserService` | Admin CRUD with duplicate-email protection. |
| `entity/HazardReport` | Table `hazard_reports` + image URLs table `hazard_report_images` (`@ElementCollection`); counts for confirmations/rejections. |
| `config/DataSeeder` | Runs once at startup, **only if the table is empty**: 3 demo Khmer reports (FLOOD/HIGH/VERIFIED 12✔1✘, POTHOLE/HIGH/UNDER_REVIEW 5✔, OBSTACLE/MEDIUM/SUBMITTED 2✔). |
| `exception/GlobalExceptionHandler` | Maps domain exceptions → clean 400/401/403/404 JSON. |

### Endpoints (13)
| # | Endpoint | Role | Purpose |
|---|---|---|---|
| 1 | `POST /api/auth/login` | public | Exchange a Firebase ID token for the app profile (creates the user on first login) |
| 2 | `GET /api/auth/me` | any | Re-read profile/role |
| 3 | `GET /api/hazards` | any | All reports, newest first |
| 4 | `GET /api/hazards/{id}` | any | One report, or 404 |
| 5 | `POST /api/hazards` | any | Create a report (status = SUBMITTED) |
| 6 | `POST /api/hazards/{id}/verifications` | any | Community vote (+1 confirm / +1 reject) |
| 7 | `PATCH /api/hazards/{id}/status` | staff | Moderator/admin sets status |
| 8–13 | `/api/users` (POST/GET/GET{id}/PUT{id}/PATCH{id}/role/DELETE{id}) | **admin** | User management |

---

## 4. Workflows (process → step by step)

### A. Login / registration workflow
1. User signs in on Android (Firebase email/password or Google via Credential Manager).
2. App gets a **Firebase ID token** and POSTs it to `/api/auth/login`.
3. Backend verifies the token cryptographically → finds the user in PostgreSQL (by `firebaseUid`, then email) → creates the row if new (first user ever becomes ADMIN).
4. Response profile (with **server-assigned role**) is cached in SharedPreferences on the phone.
5. Every later REST call automatically carries `Authorization: Bearer <token>` (OkHttp interceptor).

### B. Report-creation workflow
1. User fills the Report form (category, severity, title, description, address, optional photo).
2. App POSTs to `/api/hazards` (coordinates currently hardcoded).
3. Backend validates, forces status `SUBMITTED`, zeroes the vote counters, saves to PostgreSQL.
4. Response DTO is cached in the repository → appears in Home list immediately.

### C. Community verification workflow
1. On a report's details screen a citizen answers "still present?" (yes/no + optional comment).
2. POST `/api/hazards/{id}/verifications` → `confirmation_count+1` or `rejection_count+1`.
3. **Server rules:** ≥3 confirmations on a SUBMITTED report → auto-**VERIFIED**; ≥3 rejections on any non-RESOLVED report → auto-**RESOLVED**.

### D. Moderation workflow (staff)
1. Moderator opens the Moderator Dashboard (route guarded: MODERATOR or ADMIN).
2. Lists reports in SUBMITTED / UNDER_REVIEW.
3. Approve → `PATCH /status` with `VERIFIED`; Reject → `REJECTED`. Server-side role check returns 403 for ordinary users.

### E. Admin workflow
1. Admin Dashboard (ADMIN only): lists all users via `GET /api/users`.
2. Changing a role PATCHes `/api/users/{id}/role` — stored in PostgreSQL, not in the phone.
3. The affected user's app picks up the new role on next Splash via `refreshProfile()` / `/api/auth/me`.

### F. Startup workflow (backend)
1. Spring Boot starts → DataSeeder checks `count() > 0` → seeds 3 demo reports if the DB is empty → API ready on port 8080.

---

## 5. Remarks / noted limitations (good to mention in defense)

1. **Notifications & saved-place samples are mock** — notifications come from `MockData.kt`; saved locations do persist locally but are not synced to the backend. (Planned Phase 6.)
2. **No real GPS and no real map yet** — report coordinates are hardcoded; the Map screen is a simulated canvas (no Google Maps SDK dependency).
3. **Images are URL strings only** — the backend stores `hazard_report_images` rows of URLs; there is no upload endpoint yet.
4. **No duplicate detection, no pagination, no per-user vote dedup** — the same user can vote repeatedly; lists return in full.
5. **Status PATCH accepts any enum value** — no transition validation (e.g. RESOLVED→SUBMITTED is technically possible).
6. **`reporterId` / verification `userId` are client-supplied strings**, not derived from the verified token — a known trust gap; deriving them from `AuthUser` would be the hardening step.
7. **Staff role naming:** DB enum is `USER/MODERATOR/ADMIN`; "staff" = MODERATOR or ADMIN.
8. **Security posture is real otherwise:** RS256 signature verification, issuer/audience/expiry checks, server-assigned roles, admin-only user API, 401/403 handling.
