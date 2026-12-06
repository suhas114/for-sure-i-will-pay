# For Sure I Will Pay

A native Android UPI companion app built with Kotlin and Jetpack Compose.

## Project status

The first milestone establishes the Android app foundation, a payment dashboard, and a safe handoff to an installed UPI app.

## Safety-first payment flow

- The app prepares a UPI request and hands it to a UPI app using Android intents.
- The user reviews details and authorizes payment inside their chosen UPI app.
- Launching an intent or receiving a client-side response does **not** prove that money was transferred.
- Early versions show an unverified/pending state only. Confirmation requires an authorized provider and server-side verification.
- Never request, collect, log, or store a UPI PIN, OTP, or banking password.

## Planned milestones

1. Android/Kotlin/Compose foundation, dashboard, safe UPI handoff, and tests.
2. QR scanning and generation with validation.
3. Local transaction activity and clear pending/unknown states.
4. Security review, accessibility, automated tests, and UI polish.
5. Release preparation and documentation.

## Build and test

### Prerequisites

- Android Studio with Android SDK Platform 35 and Build Tools 35.0.0 installed.
- JDK 17.
- Gradle 8.9 available on your PATH (the repository currently uses CI-installed Gradle rather than a checked-in Gradle wrapper).

Open the repository in Android Studio and allow Gradle sync to finish. From the project root, run:

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. The same build and unit-test tasks run in GitHub Actions on pushes and pull requests targeting `main`.

## Tech stack

Kotlin · Android · Jetpack Compose · Material 3 · Gradle

## Disclaimer

This educational project is not a bank or payment processor. It does not move money or guarantee payment completion. Use a trusted UPI app for authorization and provider/server verification for real payment confirmation.
