# Weble modern Android shell

Fresh Android application track for Google Play internal testing.

## Identity

- Application id / package name: club.weble.app
- Display name: Weble
- Version: 0.1.0-internal
- Backend diagnostic endpoint: https://weble.club:7005/socket.io/

## Current scope

- Launchable Android app
- Diagnostic status screen
- Backend URL visible in the app
- Auth state placeholder
- Socket.IO polling reachability smoke check

## Build

From modern-android:

gradle :app:assembleDebug

## Next step

Add real Socket.IO client and users.login / users.auth flow.
