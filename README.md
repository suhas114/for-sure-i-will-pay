# For Sure I Will Pay

A native Android UPI companion app built with Kotlin and Jetpack Compose.

## Project status

The current milestone provides the Android app foundation, a payment dashboard, safe handoff to an installed UPI app, paste-based UPI QR payload import, and Google Play services Code Scanner integration. The scanner compile issue has been fixed, and the QR parameter hardening change passed GitHub Actions run #36 on 25 December 2026. A validated transaction-attempt domain model now distinguishes pending, unknown, cancelled, failed, and verified states; Room persistence and the transaction history UI are still planned. A UPI handoff creates only an unverified pending attempt, and `VERIFIED` is reserved for trusted server-side provider confirmation. The current scanner uses Google's managed scanner UI; a custom CameraX preview is not implemented.

## Safety-first payment flow

- The app prepares a UPI request and opens Android's UPI app chooser using an intent; displaying the chooser does not mean a UPI app was selected or launched.
- A pasted QR payment link is treated as untrusted input, validated, and copied into editable fields for user review.
- The user reviews details and authorizes payment inside their chosen UPI app.
- Opening the chooser, selecting a UPI app, returning from that app, or receiving a client-side response does **not** prove that money was transferred.
- Early versions show an unverified/pending state only. Confirmation requires an authorized provider and server-side verification.
- Never request, collect, log, or store a UPI PIN, OTP, or banking password.

## Razorpay integration decision

Razorpay is the planned provider for **collecting payments** through the app. It is separate from the existing direct UPI Intent handoff, which asks a trusted UPI app to handle a transfer.

The repository does not yet contain a backend, Razorpay SDK integration, API keys, or a verified payment flow. Until those pieces exist, the app must not display a Razorpay checkout as a working payment feature or mark a client callback as paid.

### Required integration flow

1. The Android app asks our backend to create a payment order for the amount and currency.
2. The backend creates the order with Razorpay and returns the order ID and public Key ID.
3. Android launches Razorpay Standard Checkout with that server-created order.
4. The app sends the checkout response to the backend. The backend verifies the signature using the original order ID stored on the server and the server-only Key Secret.
5. The backend also processes authenticated Razorpay webhooks and checks the payment/order status before recording a payment as captured.
6. Android displays a confirmed state only after it receives the backend's verified status. Until then, the state remains pending/unverified.

### Security requirements

- Never put the Razorpay Key Secret in the APK, source control, logs, or client configuration.
- Never create Razorpay orders directly from Android.
- Verify checkout signatures on the backend and validate webhook signatures against the raw request body.
- Make webhook processing idempotent so retries cannot create duplicate payment records.
- Keep test and live credentials separate; use test mode before any live rollout.
- Never collect UPI PINs, OTPs, or banking passwords.

### Next integration dependency

Build and deploy a small authenticated backend with order-creation, checkout-verification, and webhook endpoints before adding the Android Razorpay SDK. Provider setup and access to Razorpay test keys are also required. The current UPI Intent flow remains separate and unverified.

Official references: [Razorpay Android Standard integration](https://d6xcmfyh68wv8.cloudfront.net/docs/payments/payment-gateway/android-integration/standard/build-integration/) · [Android Standard SDK prerequisites](https://d6xcmfyh68wv8.cloudfront.net/docs/payment-gateway/android-integration/standard/).

## Planned milestones

1. Android/Kotlin/Compose foundation, dashboard, safe UPI handoff, and tests.
2. QR scanning with validation. Paste-based import and Google Play services Code Scanner integration are implemented and compile/test successfully in CI run #36. QR generation and a custom CameraX preview remain planned.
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

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs the same build and unit-test tasks on pushes and pull requests targeting `main`, then uploads the debug APK as a seven-day artifact when the build and tests pass.

## Tech stack

Kotlin · Android · Jetpack Compose · Material 3 · Gradle

## Disclaimer

This educational project is not a bank or payment processor. It does not move money or guarantee payment completion. Use a trusted UPI app for authorization and provider/server verification for real payment confirmation.
