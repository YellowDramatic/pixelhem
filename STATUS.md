# PixelHem · Phase 7.6 · 16 December 2026

Android 0.1.0 debug QA on Pixel 8a API 36. Private development only. No public website changes.

## Evidence

- Baseline 6aaa101 passed hosted Android checks. During offline QA the 320 dp layout split the name and size labels at 200% text. Stack controls in constrained layouts. The default layout retains two columns.
- From android/ run ./gradlew --offline --rerun-tasks testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest. Ten unit tests passed, no lint errors, two plugin update suggestions and three KTX suggestions. No coverage measurement yet.
- With the debug and test APKs installed run adb shell am instrument -w org.yellowdramatic.pixelhem.test/androidx.test.runner.AndroidJUnitRunner on a dedicated emulator. Six tests passed four consecutive times at default size and three times at 840 × 1700, 200% text. The flow test uses session actions and checks accessibility nodes. Refreshing cached nodes on API 34+ resolved intermittent missing headings on this device.
- Airplane mode with Wi-Fi disabled. Used Android picker with a synthetic transparent 6400 × 4000 PNG. Cancelled and retried open and save. Rotated, zoomed and dragged. Independent decode verified 200 × 230 px and 4,788 bytes on the original layout. Memory snapshots showed 86,196 KB PSS editing and 69,101 KB after saving. These are samples, not peaks.
- Repeated picker through save with enlarged text after the fix. Default crop produced a separate 5,160-byte JPEG at 200 × 230. Both file sizes matched preview and the source SHA-256 stayed unchanged. Orientation retained the editor. Relaunch after process death returned home.
- Tests cover corrupt input, no-fit, inclusive size bounds, GPS stripping, white transparency and quarter-turn geometry. Debug APK requests neither internet nor broad storage. Release runtime dependency list contains AndroidX, Kotlin, annotations and Guava ListenableFuture support. No advertising or analytics SDK identified. Backups disabled.

## Remaining evidence

Check Android 9 compatibility, TalkBack and non-gesture positioning, provider denial and failed writes, memory pressure, network activity with connectivity available, license notices, reporting channel and the actual release package before publishing. No release signing or publication authorized.
