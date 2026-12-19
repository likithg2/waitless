# Codex evidence pack

Understand and Plan are recorded in AGENTS.md in the first commit. Build is recorded in the subsequent individual commits. Run git log --reverse --oneline to trace them.

Codex (GPT-6) used the shell, patch tools and Git. One model was used throughout. Reasoning effort settings were not recorded. No independent human review or field trial is claimed.

## Android 0.2.1 and web release

[Android 14 test](https://github.com/likithg2/waitless/actions/runs/50516219166) launched the app, granted access on a disposable emulator, rejected a negative notification, observed a matching notification and exercised the expiry handler. The first test failed when access was granted before instrumentation started. The test now grants access after launch and the app requests a rebind if needed. Thirteen JVM cases and a separate browser matcher suite cover rules. Physical handset testing and battery-specific delivery timing remain open.

## Test at first release
Eight matcher checks passed locally on JDK 25. Device test pending. On a test handset, send an acknowledgement followed by a synthetic Meet link from a second device. Verify that only the link triggers a candidate. Dismiss it, let the deadline pass, then repeat with monitoring disabled and verify the warning.

## Review
A keyword can be misleading. Require manual confirmation and retain fallback. Scope matching by package before accessing the preview. The Android permission itself is broader. Avoid persisting incoming text.

## Document and Ship
README.md covers use and limits. GitHub Actions packages a debug build for manual evaluation. No production signing keys are used.

## Automate
Each push runs Java checks and assembles an APK with JDK 17 and Gradle 8.11.1.
