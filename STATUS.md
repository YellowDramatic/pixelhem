# PixelHem · Phase 7.5 · 16 December 2026

Native Android 0.1.0 debug build in a separate local draft. Linked to private YellowDramatic/pixelhem via the organization bot. No release signing or publication. Original ImageFit untouched. No public website change.

## Evidence
Offline Gradle debug build and 9 unit tests passed. Lint passed with five warnings (two dependency updates and three KTX suggestions). Three instrumentation tests passed on the API 36 Pixel 8a emulator with airplane mode enabled. Verified JPEG dimensions, byte bounds, no-match handling and absence of internet permission. Synthetic image injected into session. Flow test checks screen headings using accessibility nodes, with edits via session state. Light and dark captures reviewed. APK permissions showed only the app-specific dynamic receiver permission. No network feature, analytics or broad storage access identified in source.

## Before first push and publication
Check notices, rights, package availability, dependencies, public documentation, security contact, files and secrets. Use only the verified organization bot. Verify standalone instructions in a fresh session.

## Before release
Exercise picker, gestures, save and cancellation end to end, provider errors, metadata, rotation and process recreation, large text, assistive input, older devices, memory pressure and startup/idle network behavior. Verify release manifest and resolved dependencies, then rehearse without publication.
