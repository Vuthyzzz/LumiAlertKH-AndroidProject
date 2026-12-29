# LumiAlertKH — Android app

Kotlin + Jetpack Compose client for the LumiAlert KH road-hazard reporting system.
Khmer-only UI, Firebase Authentication, Retrofit against the Spring Boot API in `../LumiBackendAPI`.

Build: `./gradlew assembleDebug`
APK: `app/build/outputs/apk/debug/app-debug.apk`

See the repository root `README.md` for backend setup, API base URL and roles.

## Facebook sign-in

Set the Facebook app ID when building the app, for example:

```powershell
.\gradlew.bat assembleDebug -PFACEBOOK_APP_ID=your-facebook-app-id
```

Alternatively, set the `FACEBOOK_APP_ID` environment variable. In Firebase
Console, enable **Authentication → Sign-in method → Facebook** and configure
the Facebook app ID/secret. Add Firebase's OAuth redirect URI to the Facebook
app's valid OAuth redirect URIs. Facebook sign-in remains unavailable until an
app ID is configured.
