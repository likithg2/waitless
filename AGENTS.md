# Waitless contributor guide

Checking a busy chat repeatedly for a link wastes attention. An acknowledgement does not satisfy the request.

## Implementation plan

Build an Android app for one active wait with a source app, optional sender, precise signal and deadline. Keep matching local, handle missed coverage and give a fallback action. Exercise the matcher without an emulator and assemble an APK in CI.

Keep fixtures synthetic. Record behavior changes with a regression test. Keep data and credentials outside Git. Run the documented checks before release. Keep one concern per commit.
