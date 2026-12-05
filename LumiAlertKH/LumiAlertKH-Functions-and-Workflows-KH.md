# LumiAlert KH — ការពន្យល់មុខងារ និងដំណើរការការងារ (ជំនាន់ខ្មែរ)
*សំគាល់សម្រាប់ការត្រឡប់មើលវិញ៖ មុខងារនីមួយៗប្រើសម្រាប់អ្វី និងដំណើរការ (workflow) នីមួយៗធ្វើការដូចម្តេច។*
*កម្មវិធី Android៖ `LumiAlertKH/` (Kotlin + Jetpack Compose) · Backend៖ `LumiBackendAPI/` (Spring Boot 4 + PostgreSQL 16)*

---

## 1. ទិដ្ឋភាពទូទៅនៃប្រព័ន្ធ (System Overview)

```
កម្មវិធី Android (UI ខ្មែរ)          Spring Boot API (:8080)             PostgreSQL 16
┌────────────────────────┐   HTTPS   ┌──────────────────────────┐        ┌─────────────────┐
│ អេក្រង់ Compose         │ ────────► │ FirebaseAuthFilter       │        │ users           │
│ Retrofit + OkHttp      │  Bearer   │ Controllers (3)          │ ─────► │ hazard_reports  │
│ Firebase Auth (token)  │  JWT      │ Services (3)             │  JPA   │ hazard_report_  │
│ SharedPreferences      │           │ FirebaseTokenVerifier    │        │   images        │
└────────────────────────┘           └──────────────────────────┘        └─────────────────┘
```

- **Android** = ផ្នែកបង្ហាញ (UI) + ការហៅ API។ វា**មិនដែល**កំណត់ role របស់អ្នកប្រើ ហើយមិនគណនាស្ថានភាពរបាយការណ៍ដែរ — **Server គឺជាដុំកំរាមត្រួតពិត (source of truth)**។
- **Backend** = ទ្វារសុវត្ថិភាព + ក្បួនអាជីវកម្ម (business rules) + ការរក្សាទុកទិន្នន័យក្នុង Database។
- **Firebase** = ផ្តល់អត្តសញ្ញាណប៉ុណ្ណោះ (sign-in + ID token); គ្មានការប្រើ Firebase database ឡើយ។

---

## 2. កម្មវិធី Android — ផ្នែកនីមួយៗប្រើសម្រាប់អ្វី

| សមាសភាគ (file) | ប្រើសម្រាប់ |
|---|---|
| `MainActivity` | ចំណុចចាប់ផ្តើម។ បង្ខំភាសាខ្មែរ, កត់ត្រា event `APP_OPEN` ទៅ Firebase Analytics, បង្កើត Scaffold ជាមួយ navigation ក្រោម និង nav graph។ |
| `core/network/NetworkStatus` | ចាត់ថ្នាក់ដាច់ដោយឡែករវាង "គ្មានអ៊ីនធឺណិតពិតប្រាកដ" និង "server មិនឆ្លើយតប" ដើម្បីឱ្យអេក្រង់ Home បង្ហាញ banner ខុសគ្នា។ |
| `core/network/UiError` | បំលែង error បណ្តាញ/auth ទៅជាសារភាសាខ្មែរងាយស្រួលយល់ (dialog/snackbar)។ |
| `data/model/Models.kt` | object សម្រាប់ UI៖ `User`, `HazardReport`, `ReportStatus` (SUBMITTED→UNDER_REVIEW→VERIFIED→RESOLVED / REJECTED), `Severity`, `HazardCategory`, `NotificationItem`, `SavedLocation`។ |
| `data/remote/ApiClient` | OkHttp + Retrofit។ **auth interceptor** របស់វាទាញ Firebase ID token បច្ចុប្បន្ន (`getIdToken`, refresh ស្វ័យប្រវត្តិ) រួចភ្ជាប់ `Authorization: Bearer …` ទៅរាល់ request។ Timeout 10s/15s, Gson។ |
| `HazardApiService` | ការហៅ REST ទាំង ៥ សម្រាប់ hazard (បញ្ជី, តាម id, បង្កើត, ផ្ទៀងផ្ទាត់, ប្តូរស្ថានភាព staff)។ |
| `AuthApiService` / `UserApiService` | ការហៅ `/api/auth/*` និងការហៅ ២ សម្រាប់គ្រប់គ្រងអ្នកប្រើរបស់ admin។ |
| `BackendHazardRepository` | កន្លែងរក្សាទុកទិន្នន័យ hazard តែមួយ៖ ទាញពី Retrofit, cache ក្នុង `StateFlow`, ដាក់ flag `offline` ពេលបរាជ័យ, បំលែង DTO → model សម្រាប់ UI។ |
| `data/auth/FirebaseAuthRepository` | Sign-in ដោយ email/password + Google, Restore session ពី SharedPreferences, និង **ផ្លាស់ប្តូរ profile** (ផ្ញើ ID token ទៅ backend, ទទួល role ដែល server កំណត់)។ |
| `presentation/navigation/NavGraph` | Routes ទាំង ១៥; ទ្វារ role៖ Moderator Dashboard ត្រូវការ MODERATOR/ADMIN, Admin Dashboard ត្រូវការ ADMIN, បើមិនបង្ហាញ `NoAccessScreen`។ |
| `presentation/screens/*` (12) | អេក្រង់មួយក្នុងមួយមុខងារ៖ Splash (ពិនិត្យ session + refresh role), Login/Register/Forgot, Home (បញ្ជី + ស្វែងរក + offline banner), Map (ផែនទី simulate លើ canvas), Report (បែបផែនបង្កើត), Activity (របាយការណ៍របស់ខ្ញុំ), Profile, HazardDetails, CommunityVerification, Notifications, SavedLocations (រក្សាទុកពិតប្រាកដក្នុង SharedPreferences), Moderator + Admin dashboards។ |
| `data/mock/MockData` | ទិន្នន័យ Demo ប្រើ**តែ**ក្នុងអេក្រង់ Notifications និង Compose previews — អេក្រង់ផលិតកម្មទាំងអស់និយាយទៅ backend ផ្ទាល់។ |

### Function → គោលបំណង (Android)
- `rememberIsOnline()` → បែងចែកគ្មានអ៊ីនធឺណិត ជាមួយ server គ្មាន។
- `exchangeForProfile()` → "ខ្ញុំជានរណាលើ server?" (ត្រឡប់ role ដែល server កំណត់)។
- `refreshProfile()` (Splash) → ទទួលយកការផ្លាស់ប្តូរ role ដែល admin ធ្វើចាប់តាំងពី login មុន។
- `hasValidSession()` → សម្រេច Splash → Home ឬ Login។
- `BackendHazardRepository.refresh()` → ទាញបញ្ជី hazard ថ្មី; ប៊ូតុង Retry ហៅវា។
- `createHazard(...)` → ដាក់ស្នើបែបផែនរបាយការណ៍; បច្ចុប្បន្នប្រើ **toạដៅ hardcoded (11.5732, 104.8984)** — មិនទាន់មាន GPS ពិត។
- `submitVerification(...)` → ការ vote "នៅតែមាន?" របស់សហគមន៍។
- `updateReportStatus(id, VERIFIED/REJECTED)` → ប៊ូតុង Approve/Reject របស់ moderator។

---

## 3. Spring Boot Backend — ផ្នែកនីមួយៗប្រើសម្រាប់អ្វី

| សមាសភាគ | ប្រើសម្រាប់ |
|---|---|
| `AndroidBackendApiApplication` | ចំណុចចាប់ផ្តើម Boot (`main`)។ |
| `security/FirebaseTokenVerifier` | សម្រាយការបញ្ជាក់គណិតវិទ្យាថា token ពិតប្រាកដ៖ ត្រូវការ RS256 + `kid`, ទាញ public certificate របស់ Google (cache ១ ម៉ោង), ផ្ទៀងផ្ទាត់ហត្ថលេខា RSA, បន្ទាប់មកពិនិត្យ issuer `https://securetoken.google.com/<project-id>`, audience = project id, `exp`, `iat`, `sub`។ |
| `security/FirebaseAuthFilter` | រត់មុនរាល់ request `/api/**` (ខ្ទាស់ OPTIONS និង `/api/auth/login`)៖ ផ្ទៀងផ្ទាត់ token, បន្ទាប់មកស្វែងរក user ក្នុង DB តាម `firebaseUid` (ធ្វើតាម email បើមិនឃើញ)។ **អ្នកប្រើថ្មី → 401 "Account is not registered"** — user ត្រូវបង្កើតតែដោយ `/api/auth/login` ប៉ុណ្ណោះ។ បើជោគជ័យ វាដាក់ `AuthUser(id, uid, role)` ក្នុង request។ |
| `security/Authorization` | `requireStaff()` / `requireAdmin()` អាន request attribute → 401/403 ឆ្លងកាត់ `GlobalExceptionHandler`។ |
| `controller/AuthController` | `POST /api/auth/login` (token → profile), `GET /api/auth/me` (អាន role ឡើងវិញដូច្នេះការផ្លាស់ប្តូររបស់ admin អនុវត្ត)។ |
| `controller/HazardController` | Endpoint hazard ទាំង ៥; endpoint PATCH status សម្រាប់ staff តែប៉ុណ្ណោះ។ |
| `controller/UserController` | Endpoint user ទាំង ៦ ជា**admin តែប៉ុណ្ណោះ** (បញ្ជី, ម្នាក់, បង្កើត, កែ, ប្តូរ role, លុប)។ |
| `service/AuthService` | Login៖ verify → ត្រូវការ email → ស្វែងរកតាម uid/email → **បង្កើតបើថ្មី**; បើ DB **គ្មាន admin ណាមួយ, user ទីមួយក្លាយជា ADMIN** (ក្បួន bootstrap)។ |
| `service/HazardService` | បង្កើត (status បង្ខំ `SUBMITTED`, ឈ្មោះ anonymous ជាបណ្តាលខ្វះ), រាប់ vote ផ្ទៀងផ្ទាត់, ប្តូរស្ថានភាពដោយ staff។ |
| `service/UserService` | CRUD របស់ admin ជាមួយការការពារ email ស្ទួន។ |
| `entity/HazardReport` | តារាង `hazard_reports` + តារាង URL រូបភាព `hazard_report_images` (`@ElementCollection`); តម្លៃរាប់ confirmations/rejections។ |
| `config/DataSeeder` | រត់ម្តងនៅពេលចាប់ផ្តើម, **តែបើតារាងទំនេរប៉ុណ្ណោះ**៖ របាយការណ៍ demo ខ្មែរ ៣ (FLOOD/HIGH/VERIFIED 12✔1✘, POTHOLE/HIGH/UNDER_REVIEW 5✔, OBSTACLE/MEDIUM/SUBMITTED 2✔)។ |
| `exception/GlobalExceptionHandler` | បំលែង exception → JSON ស្អាត 400/401/403/404។ |

### Endpoint ទាំង ១៣
| # | Endpoint | Role | គោលបំណង |
|---|---|---|---|
| 1 | `POST /api/auth/login` | សាធារណៈ | ផ្លាស់ប្តូរ Firebase ID token ទៅ profile (បង្កើត user ពេល login ដំបូង) |
| 2 | `GET /api/auth/me` | ណាមួយ | អាន profile/role ឡើងវិញ |
| 3 | `GET /api/hazards` | ណាមួយ | របាយការណ៍ទាំងអស់, ថ្មីជាងគេនៅខាងលើ |
| 4 | `GET /api/hazards/{id}` | ណាមួយ | របាយការណ៍មួយ, ឬ 404 |
| 5 | `POST /api/hazards` | ណាមួយ | បង្កើតរបាយការណ៍ (status = SUBMITTED) |
| 6 | `POST /api/hazards/{id}/verifications` | ណាមួយ | Vote សហគមន៍ (+1 confirm / +1 reject) |
| 7 | `PATCH /api/hazards/{id}/status` | staff | Moderator/admin កំណត់ស្ថានភាព |
| 8–13 | `/api/users` (POST/GET/GET{id}/PUT{id}/PATCH{id}/role/DELETE{id}) | **admin** | គ្រប់គ្រងអ្នកប្រើ |

---

## 4. ដំណើរការការងារ (Workflows ជាជំហាន)

### A. ដំណើរការ Login / ចុះឈ្មោះ
1. អ្នកប្រើ sign-in ក្នុងកម្មវិធី (Firebase email/password ឬ Google តាម Credential Manager)។
2. App ទាញ **Firebase ID token** រួច POST ទៅ `/api/auth/login`។
3. Backend ផ្ទៀងផ្ទាត់ token តាមគណិតវិទ្យា → ស្វែងរក user ក្នុង PostgreSQL (តាម `firebaseUid`, បន្ទាប់ email) → បង្កើត row ថ្មីបើថ្មី (user ទីមួយក្នុងប្រវត្តិក្លាយជា ADMIN)។
4. Profile ឆ្លើយតប (មាន **role ដែល server កំណត់**) ត្រូវ cache ក្នុង SharedPreferences លើទូរស័ព្ទ។
5. រាល់ REST call ក្រោយមកដឹក `Authorization: Bearer <token>` ស្វ័យប្រវត្តិ (OkHttp interceptor)។

### B. ដំណើរការបង្កើតរបាយការណ៍
1. អ្នកប្រើបំពេញបែបផែន Report (category, severity, ចំណងជើង, ការពិពណ៌នា, អាសយដ្ឋាន, រូបភាពស្រេចចិត្ត)។
2. App POST ទៅ `/api/hazards` (toạដៅបច្ចុប្បន្ន hardcoded)។
3. Backend ផ្ទៀងផ្ទាត់, បង្ខំ status `SUBMITTED`, ដាក់តម្លៃ vote = 0, រក្សាទុកក្នុង PostgreSQL។
4. DTO ឆ្លើយតបត្រូវ cache ក្នុង repository → បង្ហាញក្នុងបញ្ជី Home ភ្លាមៗ។

### C. ដំណើរការផ្ទៀងផ្ទាត់សហគមន៍
1. លើអេក្រង់លម្អិតរបាយការណ៍, ពលរដ្ឋឆ្លើយ "នៅតែមាន?" (yes/no + មតិស្រេចចិត្ត)។
2. POST `/api/hazards/{id}/verifications` → `confirmation_count+1` ឬ `rejection_count+1`។
3. **ក្បួនរបស់ server៖** ≥3 confirmations លើរបាយការណ៍ SUBMITTED → auto-**VERIFIED**; ≥3 rejections លើរបាយការណ៍ណាមួយមិនទាន់ RESOLVED → auto-**RESOLVED**។

### D. ដំណើរការ Moderator (staff)
1. Moderator បើក Moderator Dashboard (route ការពារ៖ MODERATOR ឬ ADMIN)។
2. បង្ហាញរបាយការណ៍ក្នុងស្ថានភាព SUBMITTED / UNDER_REVIEW។
3. Approve → `PATCH /status` ជាមួយ `VERIFIED`; Reject → `REJECTED`។ ការពិនិត្យ role នៅ server ត្រឡប់ 403 សម្រាប់ user ធម្មតា។

### E. ដំណើរការ Admin
1. Admin Dashboard (ADMIN តែប៉ុណ្ណោះ)៖ បង្ហាញ user ទាំងអស់តាម `GET /api/users`។
2. ការប្តូរ role PATCH `/api/users/{id}/role` — រក្សាទុកក្នុង PostgreSQL, មិនមែនក្នុងទូរស័ព្ទ។
3. App របស់ user ដែលរងផល ទទួល role ថ្មីពេល Splash បន្ទាប់តាម `refreshProfile()` / `/api/auth/me`។

### F. ដំណើរការចាប់ផ្តើម Backend
1. Spring Boot ចាប់ផ្តើម → DataSeeder ពិនិត្យ `count() > 0` → ដាក់ចូលរបាយការណ៍ demo ៣ បើ DB ទំនេរ → API រួចរាល់លើ port 8080។

---

## 5. សំគាល់ / ចំណុចកំណត់ដែលគួរនិយាយពេលបង្ហាញ

1. **Notifications និង saved-place នៅជា mock** — notifications មកពី `MockData.kt`; saved locations រក្សាទុកក្នុងទូរស័ព្ទពិតប្រាកដ ប៉ុន្តែមិនទាន់ sync ទៅ backend។ (ស្ថិតក្នុង Phase 6។)
2. **មិនទាន់មាន GPS ពិត និងផែនទីពិត** — toạដៅរបាយការណ៍ hardcoded; អេក្រង់ Map គឺផែនទី simulate លើ canvas (គ្មាន dependency Google Maps SDK)។
3. **រូបភាពជា URL strings តែប៉ុណ្ណោះ** — backend រក្សាទុក row URL ក្នុង `hazard_report_images`; គ្មាន endpoint upload នៅឡើយទេ។
4. **គ្មានការរកឃើញស្ទួន, គ្មាន pagination, គ្មានការការពារ vote ដដែលៗ** — user ដូចគ្នាអាច vote ម្តងទៀតបាន; បញ្ជីត្រឡប់ពេញលេញ។
5. **PATCH status ទទួលតម្លៃ enum ណាមួយ** — គ្មានការផ្ទៀងផ្ទាត់លំដាប់ (ឧ. RESOLVED→SUBMITTED អាចទៅបានតាមបច្ចេកទេស)។
6. **`reporterId` / verification `userId` ជា string ផ្ញើមកពី client** មិនមែនដកហូតពី token ដែលផ្ទៀងផ្ទាត់ — ចំណុចខ្វះចន្លោះសុវត្ថិភាព; ការដកហូតពី `AuthUser` នឹងជាជំហានធ្វើឱ្យរឹងមាំ។
7. **ឈ្មោះ role៖** enum ក្នុង DB គឺ `USER/MODERATOR/ADMIN`; "staff" = MODERATOR ឬ ADMIN។
8. **សុវត្ថិភាពផ្នែកដទៃពិតប្រាកដ៖** ផ្ទៀងផ្ទាត់ហត្ថលេខា RS256, ពិនិត្យ issuer/audience/ការផុតកំណត់, role កំណត់ដោយ server, user API សម្រាប់ admin តែប៉ុណ្ណោះ, ដោះស្រាយ 401/403។
