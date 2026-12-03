# For Sure I Will Pay

A native Android UPI companion app built with Kotlin and Jetpack Compose.

## Project status

This repository is being built in milestones. The first milestone establishes the Android app foundation, a simple payment dashboard, and a safe handoff to an installed UPI app.

## Safety-first payment flow

- The app may prepare a UPI payment request and hand it to a UPI app using Android's intent system.
- The user reviews the details and authorizes the payment inside their chosen UPI app.
- Returning from a UPI app, launching an intent, or receiving a client-side response does **not** prove that money was transferred.
- Early versions display an unverified/pending state only. Confirmed payment status requires an authorized payment provider and server-side verification.
- The app must never request, collect, log, or store a UPI PIN, OTP, or banking password.

## Planned milestones

1. Android/Kotlin/Compose foundation, dashboard, safe UPI intent handoff, and tests.
2. QR scanning and QR generation with input validation.
3. Local transaction activity and clear pending/unknown states.
4. Security review, accessibility, automated tests, and UI polish.
5. Release preparation and documentation.

## Build

The project uses Gradle and Android SDK. Once the Android project files are added, build a debug APK with:

```bash
gradle assembleDebug
```

Run unit tests with:

```bash
gradle testDebugUnitTest
```

## Tech stack

- Kotlin
- Android
- Jetpack Compose
- Material 3
- Gradle

## Disclaimer

This project is an educational software project, not a bank or payment processor. It does not itself move money or guarantee payment completion. Use a trusted UPI app for authorization and rely on provider/server verification for any real payment confirmation.
