# Waitless

One temporary Android watch for a specific signal. Use a Google Meet link or a literal phrase. No network permission, account, message archive or automatic replies.

## Run

Download Waitless-debug from a green [Android run](https://github.com/likithg2/waitless/actions), unzip and install app-debug.apk on a test device (Android 8.1+). Each hosted debug build may have a different signing key. Alternatively install Android SDK platform 35, build tools 35.0.0, JDK 17 and Gradle 8.11.1, then run gradle :app:assembleDebug and install app/build/outputs/apk/debug/app-debug.apk.

1. Review notification access in Android settings. This permission can expose unrelated private notifications to the service. Grant it only if comfortable. Return to Waitless.
2. Use com.whatsapp or enter another package name. Enter the exact notification title to restrict the sender. Blank accepts any title. Leave phrase empty for Meet links. Set a fallback and duration.
3. Tap Start waiting. If prompted for alert permission, grant it and tap again. Keep source notifications enabled with visible previews.
4. Check possible matches in the original app. Finish to clear the watch or dismiss a false match to resume alerts. Unconfirmed matches retain the deadline. Revoke access in settings after testing.

## Limits

Android may group, hide or delay alerts. A disconnected listener can miss notifications. Battery restrictions and inexact alarms may delay fallback reminders. Force-stop can prevent delivery. Avoid time-critical use. Rules match notification text only. A phrase may occur in a refusal. The app keeps the active rule and status locally until cleared. No AI inference, website polling or screen-time tracking in this release.

## Test

Run from the root with a JDK.

    javac -d build/classes app/src/main/java/dev/waitless/Signal.java checks/SignalTest.java
    java -cp build/classes dev.waitless.SignalTest

[Download the emulator-tested preview](https://github.com/likithg2/waitless/releases/download/v0.2.1/Waitless-debug.apk). Use EVIDENCE.md for test coverage.

## Live deployment

[Open waitless](https://likithg2.github.io/waitless/) · The web companion has multiple timers and a manual matcher. Keep the page open. Android supports one active notification watch. Separate required phrases with | and prefix rejected terms with !. An empty rule looks for Meet links. After first load the app shell is cached. Close existing tabs and reopen online for updates. Use node publish.mjs to generate site/.
