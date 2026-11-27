# ឯកសារគម្រោង LumiAlert KH

**គម្រោង៖** កម្មវិធីទូរស័ព្ទរាយការណ៍គ្រោះថ្នាក់ចរាចរណ៍ (Android + Spring Boot + PostgreSQL + Firebase)
**កាលបរិច្ឆេទឯកសារ៖** ២៧ វិច្ឆិកា ២០២៦
**ភាសា UI៖** ខ្មែរ ១០០%

---

## ១. ទិដ្ឋភាពទូទៅ

LumiAlert KH គឺជាកម្មវិធីទូរស័ព្ទដែលអនុញ្ញាតឱ្យប្រជាពលរដ្ឋរាយការណ៍គ្រោះថ្នាក់លើផ្លូវ និងលក្ខខណ្ឌផ្លូវដែលមានហានិភ័យ ដូចជា៖

- ផ្លូវលិចទឹក (ជំនន់)
- រណ្តៅ / ផ្លូវខូច
- ដើមឈើដួល / ឧបសគ្គ
- ការដ្ឋានសាងសង់ផ្លូវ
- ឧបទ្ទវហេតុចរាចរណ៍
- គ្រោះថ្នាក់ផ្សេងៗ

ប្រព័ន្ធមាន **តួអង្គ ៣ កម្រិត**៖

| តួអង្គ | សិទ្ធិ |
|---|---|
| អ្នកប្រើប្រាស់ (USER) | រាយការណ៍គ្រោះថ្នាក់, បញ្ជាក់ស្ថានភាព, មើលផែនទី, រក្សាទុកទីតាំង |
| អ្នកសម្របសម្រួល (MODERATOR) | អនុម័ត / បដិសេធរបាយការណ៍ដែលរង់ចាំ |
| អភិបាល (ADMIN) | គ្រប់គ្រងអ្នកប្រើប្រាស់, តួអង្គ, មើលស្ថិតិប្រព័ន្ធ |

---

## ២. ស្ថាបត្យកម្មប្រព័ន្ធ

```
┌────────────────────────────┐
│  Android (Kotlin + Compose) │
│  UI ខ្មែរ ១០០%                 │
└──────────┬─────────────────┘
           │ Retrofit + OkHttp (HTTP/JSON)
           │ http://10.0.2.2:8080  (emulator)
           │ http://<PC-IP>:8080   (ទូរស័ព្ទពិត)
           ▼
┌────────────────────────────┐        ┌──────────────────────┐
│  Spring Boot REST API       │───────►│  PostgreSQL 16        │
│  :8080  (IntelliJ)          │  JPA   │  lumialert_db :5432   │
└────────────────────────────┘        └──────────────────────┘
           │
           │ (ដោយឡែក)
           ▼
┌────────────────────────────┐
│  Firebase (Cloud)           │
│  Analytics + Google Sign-In │
└────────────────────────────┘
```

**ចំណុចសំខាន់៖** ទិន្នន័យរបាយការណ៍ទាំងអស់ស្ថិតក្នុង **PostgreSQL**។ Firebase មិនមែនជាមូលដ្ឋានទិន្នន័យរបាយការណ៍ទេ — វាប្រើសម្រាប់តែអត្តសញ្ញាណ (Google) និងការវិភាគ (Analytics)។

---

## ៣. បច្ចេកវិទ្យាដែលប្រើ

### កម្មវិធីទូរស័ព្ទ (LumiAlertKH)

| បច្ចេកវិទ្យា | ជំនាន់ | តួនាទី |
|---|---|---|
| Kotlin | 2.2.10 | ភាសាសរសេរកម្មវិធី |
| Android Gradle Plugin | 9.3.3 | ឧបករណ៍សាងសង់ |
| Jetpack Compose (BOM) | 2026.02.01 | UI ទំនើប |
| Material 3 | — | រចនាប័ទ្ម UI |
| Navigation Compose | 2.8.8 | ការផ្លាស់ទីអេក្រង់ |
| Lifecycle ViewModel Compose | 2.8.7 | គ្រប់គ្រងទិន្នន័យ UI |
| Retrofit | 2.11.0 | ហៅ REST API |
| OkHttp Logging Interceptor | 4.12.0 | មើល log នៃ HTTP |
| Firebase BOM | 33.9.0 | Analytics + Auth |
| Credential Manager + googleid | 1.5.0 / 1.1.1 | Google Sign-In |
| compileSdk / targetSdk / minSdk | 37 / 36 / 24 | កំណត់តម្រូវការ Android |

> **កំណត់សំខាន់៖** `applicationId = com.example.roadpulsekh` (ត្រូវរក្សាទុកដើម្បីឱ្យ `google-services.json` ត្រូវគ្នា) ប៉ុន្តែ `namespace = com.example.lumialertkh` (កញ្ចប់កូដ Kotlin និង `R` class)។

### ម៉ាស៊ីន (LumiBackendAPI)

| បច្ចេកវិទ្យា | ជំនាន់ | តួនាទី |
|---|---|---|
| Java | 21 | ភាសា |
| Spring Boot | 4.1.2 | Web + REST |
| Spring Data JPA / Hibernate | 7.4.13 | ភ្ជាប់ទៅមូលដ្ឋានទិន្នន័យ |
| PostgreSQL | 16 | មូលដ្ឋានទិន្នន័យ |
| Gradle | — | សាងសង់ និងដំណើរការ |

---

## ៤. រចនាសម្ព័ន្ធថតឯកសារ

### ៤.១ កម្មវិធីទូរស័ព្ទ

```
LumiAlertKH/
├── app/
│   ├── google-services.json          # Firebase config (ត្រូវតែគូរ applicationId)
│   ├── build.gradle.kts              # applicationId, API_BASE_URL, dependencies
│   └── src/main/
│       ├── AndroidManifest.xml       # INTERNET, usesCleartextTraffic
│       ├── res/values/strings.xml    # អត្ថបទជាភាសាអង់គ្លេស (fallback)
│       ├── res/values-km/strings.xml # អត្ថបទភាសាខ្មែរ (ប្រើពិត)
│       └── java/com/example/lumialertkh/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── auth/GoogleAuthConfig.kt     # WEB_CLIENT_ID
│           │   ├── mock/MockAuthRepository.kt   # login/register (ក្នុងទូរស័ព្ទ)
│           │   ├── mock/MockData.kt             # ទិន្នន័យគំរូ (មិនទាន់ភ្ជាប់ API)
│           │   ├── mock/MockHazardRepository.kt
│           │   ├── model/Models.kt              # User, HazardReport, enums
│           │   └── remote/
│           │       ├── ApiClient.kt             # Retrofit + OkHttp
│           │       ├── HazardApiService.kt      # GET/POST/PATCH hazards
│           │       ├── HazardDtos.kt            # JSON ⇄ model
│           │       └── BackendHazardRepository.kt
│           ├── domain/repository/               # ចំណុចកណ្តាល (interface)
│           │   ├── AuthRepository.kt
│           │   └── HazardRepository.kt
│           ├── presentation/
│           │   ├── components/BottomNavigationBar.kt
│           │   ├── navigation/{ScreenRoutes,NavGraph}.kt
│           │   └── screens/                     # ១៥ អេក្រង់ (មើលខាងក្រោម)
│           └── ui/theme/                        # Color, Theme, Type
└── gradle/libs.versions.toml         # គ្រប់គ្រង version ទាំងអស់
```

### ៤.២ ម៉ាស៊ីន

```
LumiBackendAPI/
├── src/main/resources/
│   ├── application.properties          # DB config (ត្រូវបាន gitignore)
│   └── application-example.properties  # គំរូសម្រាប់អ្នកដទៃ
└── src/main/java/com/example/lumiBackendApi/
    ├── AndroidBackendApiApplication.java
    ├── config/DataSeeder.java          # បង្កើតទិន្នន័យគំរូ ៣ របាយការណ៍
    ├── controller/
    │   ├── HazardController.java       # /api/hazards
    │   └── UserController.java         # /api/users
    ├── dto/                            # HazardRequest, HazardResponse,
    │                                   # VerificationRequest, StatusUpdateRequest,
    │                                   # UserRequest, UserResponse
    ├── entity/                         # HazardReport, HazardCategory, Severity,
    │                                   # ReportStatus, User
    ├── exception/                      # ResourceNotFoundException, GlobalExceptionHandler
    ├── repository/                     # HazardReportRepository, UserRepository
    └── service/                        # HazardService, UserService
```

---

## ៥. ម៉ាស៊ីន Spring Boot (API)

### ៥.១ ការកំណត់ (application.properties)

```properties
spring.application.name=LumiaBackendApi
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/lumialert_db
spring.datasource.username=postgres
spring.datasource.password=********        # មិនត្រូវដាក់ក្នុង git

spring.jpa.hibernate.ddl-auto=update       # បង្កើត/កែតារាដោយស្វ័យប្រវត្តិ
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

### ៥.២ តារាក្នុងមូលដ្ឋានទិន្នន័យ

**`hazard_reports`**

| ជួរ | ប្រភេទ | អត្ថន័យ |
|---|---|---|
| id | BIGINT (PK) | លេខសម្គាល់ |
| title | VARCHAR(200) | ចំណងជើង |
| description | VARCHAR(4000) | ការពិពណ៌នា |
| category | VARCHAR | FLOOD, POTHOLE, OBSTACLE, CONSTRUCTION, ACCIDENT_OBSTRUCTION, OTHER |
| severity | VARCHAR | LOW, MEDIUM, HIGH |
| latitude / longitude | DOUBLE | ទីតាំង GPS |
| address | VARCHAR(500) | អាសយដ្ឋាន |
| status | VARCHAR | SUBMITTED, UNDER_REVIEW, VERIFIED, RESOLVED, REJECTED |
| reporter_id / reporter_name | VARCHAR | អ្នករាយការណ៍ |
| created_at / updated_at | TIMESTAMP | កាលបរិច្ឆេទ |
| confirmation_count / rejection_count | INT | ចំនួនបញ្ជាក់ / បដិសេធ |

**`hazard_report_images`** (តារារណបសម្រាប់រូបភាព)
- `report_id` (FK → hazard_reports.id), `image_url`

**`users`**
- `id`, `name`, `email` (unique), `age`
- ⚠️ **មិនទាន់មានជួរ `role` ទេ** — តួអង្គបច្ចុប្បន្ននៅតែក្នុងកម្មវិធីទូរស័ព្ទ (មើលផ្នែក ១១)

### ៥.៣ Endpoints

| វិធី | ផ្លូវ | តួនាទី |
|---|---|---|
| GET | `/api/hazards` | បញ្ជីរបាយការណ៍ទាំងអស់ (ថ្មីបំផុតមុន) |
| GET | `/api/hazards/{id}` | របាយការណ៍មួយ |
| POST | `/api/hazards` | បង្កើតរបាយការណ៍ថ្មី (status = SUBMITTED) |
| POST | `/api/hazards/{id}/verifications` | បញ្ជាក់ស្ថានភាពពីសហគមន៍ |
| PATCH | `/api/hazards/{id}/status` | ប្តូរ status (moderator) |
| GET | `/api/users` | បញ្ជីអ្នកប្រើប្រាស់ |
| GET | `/api/users/{id}` | អ្នកប្រើប្រាស់មួយ |
| POST | `/api/users` | បង្កើតអ្នកប្រើប្រាស់ |
| PUT | `/api/users/{id}` | កែអ្នកប្រើប្រាស់ |
| DELETE | `/api/users/{id}` | លុបអ្នកប្រើប្រាស់ |

### ៥.៤ ច្បាប់អាជីវកម្ម (HazardService)

- បង្កើតរបាយការណ៍ថ្មី → `SUBMITTED`, `confirmationCount = 0`, `rejectionCount = 0`, `reporterName` ទទេ → `"Anonymous Reporter"`។
- បញ្ជាក់ថា "នៅមាន" → `confirmationCount + 1`; បើ status = `SUBMITTED` និងចំនួន ≥ **៣** → `VERIFIED`។
- បញ្ជាក់ថា "អស់ហើយ" → `rejectionCount + 1`; បើ status ≠ `RESOLVED` និងចំនួន ≥ **៣** → `RESOLVED`។
- កាលបរិច្ឆេទបញ្ជូនទៅ app ជាទម្រង់ `yyyy-MM-dd HH:mm`។

### ៥.៥ ការគ្រប់គ្រងកំហុស

| ករណី | HTTP |
|---|---|
| រកមិនឃើញ id | 404 `{"error": "..."}` |
| ទិន្នន័យមិនត្រឹមត្រូវ (validation) | 400 `{ "field": "message" }` |
| ច្បាប់អាជីវកម្មខុស (IllegalArgumentException) | 400 `{"error": "..."}` |

### ៥.៦ ទិន្នន័យគំរូ (DataSeeder)

បើតារា `hazard_reports` ទទេ → បង្កើត ៣ របាយការណ៍ជាភាសាខ្មែរ៖ ជំនន់ (VERIFIED, 12/1), រណ្តៅ (UNDER_REVIEW, 5/0), ដើមឈើ (SUBMITTED, 2/0)។ បើមានទិន្នន័យរួច វាមិនបន្ថែមទេ។

---

## ៦. កម្មវិធីទូរស័ព្ទ (Android)

### ៦.១ ស្ថាបត្យកម្មស្រទាប់

```
presentation/  (Compose screens)
      │  ហៅ interface
      ▼
domain/repository/  (AuthRepository, HazardRepository)
      │  អនុវត្តដោយ
      ▼
data/  (BackendHazardRepository → Retrofit → API)
       (MockAuthRepository → SharedPreferences + Firebase)
```

`MainActivity` បង្កើត repository ១ ដង ហើយផ្ញើទៅ `RoadPulseNavGraph`៖

```kotlin
val authRepository = remember { MockAuthRepository(applicationContext) }
val hazardRepository = remember { BackendHazardRepository() }
```

### ៦.២ អេក្រង់ទាំង ១៥ (Compose)

| ផ្លូវ (route) | ឯកសារ | តួនាទី |
|---|---|---|
| splash | SplashScreen.kt | ពិនិត្យ session → Home ឬ Login |
| login | LoginScreen.kt | ចូលដោយ email/ពាក្យសម្ងាត់ ឬ Google |
| register | RegisterScreen.kt | ចុះឈ្មោះ |
| forgot_password | ForgotPasswordScreen.kt | ភ្លេចពាក្យសម្ងាត់ |
| home | HomeScreen.kt | ស្ថិតិ, បញ្ជីថ្មីៗ, ស្វែងរក |
| map | MapScreen.kt | ផែនទីគ្រោះថ្នាក់ |
| report | ReportScreen.kt | បញ្ជូនរបាយការណ៍ថ្មី |
| activity | ActivityScreen.kt | សកម្មភាព / ប្រវត្តិ |
| profile | ProfileScreen.kt | គណនី, តួអង់, ម៉ឺនុយ |
| hazard_details/{reportId} | HazardDetailsScreen.kt | ព័ត៌មានលម្អិត + ប៊ូតុងបញ្ជាក់ |
| verification/{reportId} | CommunityVerificationScreen.kt | បញ្ជាក់ "នៅមាន / អស់ហើយ" |
| saved_locations | SavedLocationsScreen.kt | ទីតាំងរក្សាទុក (SharedPreferences) |
| notifications | NotificationsScreen.kt | ជូនដំណឹង |
| moderator_dashboard | ModeratorDashboardScreen.kt | អនុម័ត/បដិសេធ |
| admin_dashboard | AdminDashboardScreen.kt | ស្ថិតិ + បញ្ជីអ្នកប្រើប្រាស់ (គំរូ) |

របារក្រោមមាន ៥ ផ្ទាំង៖ ទំព័រដើម, ផែនទី, រាយការណ៍ (ប៊ូតុងកណ្តាល), សកម្មភាព, គណនី។

### ៦.៣ លំហូរទិន្នន័យរបាយការណ៍

1. `ReportScreen` → `hazardRepository.createHazard(...)`
2. `BackendHazardRepository` → `POST /api/hazards`
3. Spring Boot រក្សាទុកក្នុង PostgreSQL
4. DTO ត្រឡប់មក → `HazardDto.toModel()` → បន្ថែមទៅ `StateFlow` cache
5. `HomeScreen` (ចាប់ `collectAsState`) បង្ហាញភ្លាម

ស្រដៀងគ្នាសម្រាប់ ការបញ្ជាក់ (POST verifications) និង ការអនុម័ត (PATCH status)។

### ៦.៤ ការរក្សាទុកក្នុងទូរស័ព្ទ

| SharedPreferences | រក្សាទុក |
|---|---|
| `roadpulse_auth_prefs` | អ្នកប្រើប្រាស់បច្ចុប្បន្ន (session), តួអង់, Remember Me |
| `saved_locations_prefs` | បញ្ជីទីតាំងរក្សាទុក (JSON) |

### ៦.៥ ភាសាខ្មែរ ១០០%

`MainActivity.attachBaseContext` បង្ខំ locale `km-KH` មុនពេលបង្កើត UI ដូច្នេះកម្មវិធីប្រើខ្មែរទោះទូរស័ព្ទជាភាសាអង់គ្លេសក៏ដោយ។ អត្ថបទទាំងអស់នៅ `res/values-km/strings.xml`។

### ៦.៦ Firebase

- **Analytics**៖ កត់ត្រា `APP_OPEN` នៅ `MainActivity.onCreate`។
- **Google Sign-In**៖ `LoginScreen` ប្រើ Credential Manager → Google ID Token → `FirebaseAuth.signInWithCredential`។ `WEB_CLIENT_ID` នៅ `GoogleAuthConfig.kt`។
- **ស្ថានភាព**៖ កូដរួចរាល់ ប៉ុន្តែ **មិនទាន់ដំណើរការ** ដោយសារត្រូវធ្វើនៅ Firebase Console (មើលផ្នែក ១២)។

---

## ៧. របៀបដំណើរការគម្រោង

### ៧.១ ម៉ាស៊ីន (Spring Boot)

1. បើក PostgreSQL និងបង្កើត DB `lumialert_db` (បើមិនទាន់មាន)។
2. ចម្លង `application-example.properties` → `application.properties` កែពាក្យសម្ងាត់ PostgreSQL។
3. បើក `LumiBackendAPI` ក្នុង IntelliJ → Run។ Log ត្រូវបង្ហាញ `Tomcat started on port 8080`។

ពិនិត្យថាដំណើរការ៖

```bash
curl http://localhost:8080/api/hazards
```

### ៧.២ កម្មវិធីទូរស័ព្ទ (emulator)

```bash
cd LumiAlertKH
./gradlew :app:assembleDebug
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
```

> ត្រូវតែមាន `-t` បើមិនដូច្នេះនឹងទទួល `INSTALL_FAILED_TEST_ONLY`។

Emulator ភ្ជាប់ទៅ PC តាម `http://10.0.2.2:8080/` (កំណត់នៅ `app/build.gradle.kts` ជួរទី 22)។

### ៧.៣ ទូរស័ព្ទពិត

`10.0.2.2` មិនមាននៅលើទូរស័ព្ទពិតទេ។ ត្រូវប្តូរទៅ IP ក្នុង Wi-Fi របស់ PC៖

```kotlin
buildConfigField("String", "API_BASE_URL", "\"http://192.168.1.10:8080/\"")
```

រួចសាងសង់ឡើងវិញ។ ទូរស័ព្ទ និង PC ត្រូវនៅ Wi-Fi តែមួយ ហើយ Firewall ត្រូវអនុញ្ញាត port 8080។

---

## ៨. ការសាកល្បង (ដែលបានធ្វើរួច)

```bash
# បញ្ជី
curl http://localhost:8080/api/hazards

# បង្កើត
curl -X POST http://localhost:8080/api/hazards \
  -H "Content-Type: application/json" \
  -d '{"title":"សាកល្បង","description":"សាកល្បង","category":"FLOOD","severity":"LOW",
       "latitude":11.55,"longitude":104.92,"address":"ភ្នំពេញ","imageUrls":[],
       "reporterId":"user_01","reporterName":"Dara Chan"}'

# បញ្ជាក់ (៣ ដង → VERIFIED)
curl -X POST http://localhost:8080/api/hazards/1/verifications \
  -H "Content-Type: application/json" \
  -d '{"userId":"user_02","stillPresent":true,"comment":"នៅមាន"}'

# អនុម័ត (moderator)
curl -X PATCH http://localhost:8080/api/hazards/1/status \
  -H "Content-Type: application/json" -d '{"status":"VERIFIED"}'
```

**លទ្ធផលដែលបានផ្ទៀងផ្ទាត់លើ emulator៖** បញ្ជូនរបាយការណ៍ពី app → ជួរថ្មីក្នុង PostgreSQL; បញ្ជាក់ ១ ដង → `confirmation_count` +1; អនុម័តពី moderator → status `VERIFIED` និង Home ប្តូរភ្លាមដោយមិនចាំបាច់បិទកម្មវិធី។

ពិនិត្យក្នុង PostgreSQL៖

```bash
psql -h localhost -U postgres -d lumialert_db \
  -c "select id, title, status, confirmation_count from hazard_reports order by id;"
```

---

## ៩. ស្ថានភាពគម្រោង

| ផ្នែក | ស្ថានភាព |
|---|---|
| UI ខ្មែរ ១០០% | ✅ រួចរាល់ |
| បញ្ជូនរបាយការណ៍ → PostgreSQL | ✅ រួចរាល់ និងផ្ទៀងផ្ទាត់ |
| ការបញ្ជាក់សហគមន៍ (៣ ដង → VERIFIED) | ✅ រួចរាល់ |
| អនុម័ត/បដិសេធ (moderator) | ✅ រួចរាល់ |
| ទីតាំងរក្សាទុក (បន្ថែម/លុប/នៅដដែល) | ✅ រួចរាល់ |
| Remember Me / session restore | ✅ រួចរាល់ |
| Firebase Analytics | ✅ ដំណើរការ |
| Google Sign-In | ⛔ រង់ចាំ Firebase Console |
| Login ដោយ email | ⚠️ mock ក្នុងទូរស័ព្ទ (មិនទាន់ភ្ជាប់ API) |
| តួអង់ពីម៉ាស៊ីន + 403 | ❌ មិនទាន់ធ្វើ (តួអង់ជា demo switcher) |
| Admin dashboard ទិន្នន័យពិត | ❌ ប្រើ `MockData` + អានមិនបានកែ |

---

## ១០. បញ្ហាសុវត្ថិភាព និងកំណត់សំគាល់

1. **API គ្មានការផ្ទៀងផ្ទាត់អត្តសញ្ញាណ** — អ្នកណាក៏អាចហៅ `PATCH /api/hazards/{id}/status` បាន។ ត្រូវបន្ថែម login/token និង 403 មុននឹងដាក់ប្រើពិត។
2. **`application.properties` មានពាក្យសម្ងាត់ DB ជាអក្សរធម្មតា** — បាន gitignore រួចហើយ។ កុំផ្ញើឯកសារនេះទៅអ្នកដទៃ។
3. **`usesCleartextTraffic="true"`** — ចាំបាច់សម្រាប់ HTTP ក្នុងតំបន់អភិវឌ្ឍន៍។ ពេលដាក់ផ្សាយពិត ត្រូវប្រើ HTTPS។
4. **`google-services.json`** — មាន API key សាធារណៈ (មិនមែនជាកូដសម្ងាត់) តែត្រូវគូរ package `com.example.roadpulsekh`។
5. **គំរូទិន្នន័យសាកល្បង** — `MockData` នៅតែនៅក្នុងកូដ (admin dashboard)។ ត្រូវប្តូរទៅ API ពេលធ្វើផ្នែកតួអង់។

---

## ១១. បញ្ហាដែលជួបញឹកញាប់

| បញ្ហា | ដំណោះស្រាយ |
|---|---|
| App បង្ហាញ 0 របាយការណ៍ | Spring Boot មិនដំណើរការ ឬ package/port ខុស។ សាកល្បង `curl localhost:8080/api/hazards` |
| `No matching client found for package name` | `applicationId` មិនត្រូវនឹង `google-services.json` (ត្រូវជា `com.example.roadpulsekh`) |
| `INSTALL_FAILED_TEST_ONLY` | ប្រើ `adb install -r -t ...` |
| អេក្រង់ព័ត៌មានលម្អិតគាំងនៅ "កំពុងផ្ទុក" | ម៉ាស៊ីនបិទ → គ្មាន error state (ត្រូវកែនៅពេលក្រោយ) |
| អនុម័តពេលម៉ាស៊ីនបិទ គ្មានសារ | `ModeratorDashboardScreen` មិនពិនិត្យលទ្ធផល (ត្រូវកែ) |
| ដំណើរការតាមខ្យល់ខ្លាំង (Windows) `adb pull /sdcard/...` | ប្រើ `MSYS_NO_PATHCONV=1` ពេលប្រើ Git Bash |

---

## ១២. ផែនការបន្ត (តាមលំដាប់)

1. **Firebase Console** (គ្មានកូដ) — បើក provider Google, បន្ថែម SHA-1 / SHA-256, ទាញ `google-services.json` ថ្មី។
2. **ម៉ាស៊ីន** — បន្ថែម `role` នៅ `users`, `POST /api/auth/login`, ការផ្ទៀងផ្ទាត់ Firebase ID Token (Firebase Admin SDK), ការការពារ 403 លើ endpoint moderator/admin, `PATCH /api/users/{id}/role`, បញ្ចូលគណនីគំរូ ៣ (user/mod/admin)។
3. **Android** — `AuthApiService` + `UserApiService`, `AuthRepository` ភ្ជាប់ API, ដក demo switcher, Admin dashboard ប្រើទិន្នន័យពិត + ប៊ូតុងប្តូរតួអង់, ការការពារផ្លូវក្នុង `NavGraph`។
4. **កែកំហុសបង្ហាញ** — error state នៅ Hazard Details និង Moderator Dashboard។
5. **បន្ថែម** — ផែនទីពិត (Google Maps), ការជូនដំណឹងតាមតំបន់, ការផ្ទុករូបភាពទៅ server។

---

## ១៣. ឯកសារយោងក្នុងគម្រោង

- Android API config៖ `LumiAlertKH/app/build.gradle.kts` ជួរទី 22
- Retrofit៖ `data/remote/ApiClient.kt`
- Repository៖ `data/remote/BackendHazardRepository.kt`
- Backend endpoints៖ `LumiBackendAPI/.../controller/HazardController.java`
- ច្បាប់អាជីវកម្ម៖ `LumiBackendAPI/.../service/HazardService.java`
- ការកំណត់ DB៖ `LumiBackendAPI/src/main/resources/application.properties`
