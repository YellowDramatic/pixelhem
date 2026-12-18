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

## Phase 7.6 follow-up · base 3bd1e84

On a connected API 36 emulator, UID counters were empty at install, startup, idle and after isolated permission, JPEG, import and recovery tests. The first UI flow coincided with 3,042,348 received and 35,695 sent bytes. The next run added none. Disabling only automatic EmojiCompat initialization in a disposable build yielded no UID counters. Reinstalling the original build on that emulator reproduced 3,041,283 received and 22,566 sent bytes. This comparison implicates the initializer. No payload or destination was identified.

Keep platform emoji rendering. Remove the EmojiCompat startup metadata, preserving lifecycle and profile initialization. Declare already resolved startup-runtime 1.1.1 directly for the manifest reference. Verified the merged release manifest and absence of UID traffic during the patched connected emulator tests. No new permissions. Check again on the signed candidate before release.

- Offline debug and unsigned release builds passed with 10 unit tests and no lint errors. Both API 28 and 36 emulators passed nine device tests including an accessibility move action. A system UI stall interrupted the initial API 36 run. The rerun passed after clearing the dialog.
- On Android 9 the solid green test image produced no JPEG inside the requested range. A gradient passed with the same 1,000–10,000 byte limits. Production encoding is unchanged.
- API 36 TalkBack focus moved from theme to image selection with Tab. No spoken-output validation or complete screen-reader walkthrough. Added arrow-key and screen-reader alignment controls.
- Supplemental API 36 tests in a disposable harness exercised simulated SecurityException on read and write. Thirty synthetic 12 MP to 8 MP encodes finished. PSS returned below 100 MiB after earlier growth. These tests do not cover every provider or low-memory device.
- No public website impact for this private build. Still verify release packaging, dependency notices, reporting channel, signed candidate behavior and accessibility on physical hardware.

## Adaptive launcher review · 16 December 2026

The launcher now uses a violet background and separate crop artwork for standard and themed icons. The in-app header is unchanged. Android 9 and 16 debug builds displayed the rounded-square and circular masks without the legacy white inset. The Android 16 test confirmed the monochrome layer loads. Light and dark tint previews used sample colors. Physical launcher and system palette review remain pending.

Offline debug and release builds, both unit suites and lint passed with five existing warnings per variant. All ten Android 16 device tests passed. The Android 9 launcher regression test passed. Existing signed artifacts predate this change. Rebuild and verify before distribution. No public website changes while the app is private.

## RC3 preparation · 16 December 2026

The Android preview adds an offline policy, installed version and license reader. The limits screen focuses the offending input and exposes its specific error. Save status and errors have accessibility announcements. Both unit suites and 12 offline API 36 device tests passed. Lint reported zero errors and five existing warnings per variant. Verified the minimum-size correction at 180% text and all three license readers. Audible feedback still needs review.

No public website change. Before distribution confirm email retention and deletion practices, review recipients, set an effective date and align the in-app notice, public policy page and store disclosures. Public support and privacy aliases are included. The security reporting channel still needs verification. Production signing, physical acceptance and publication are outside this draft.

## Android engineering review · 17 December 2026

Post-RC3 source only. Kotlin formatting passed. A clean offline build with strict locks produced debug and unsigned release artifacts. All 58 release runtime artifact coordinates matched RC3. Both variants passed 11 unit tests each and lint found zero errors and five existing warnings each. JaCoCo 0.8.13 measured 40/40 executable lines in Fit.kt and Crop.kt. All 12 device tests passed offline on an API 36 emulator.

No user-facing or website changes. The installed RC3 remains unchanged. Spoken TalkBack validation, email retention, public security reporting and store review remain open.

## Play listing prepared · 17 December 2026

[Store materials](marketing/README.md) include the English listing, launcher icon export, feature graphic and four RC3 screenshots. No public website changes while the product is private. Recheck the product page, policy, store and source links before announcing availability.

## Android 0.1.0 publication preparation

The source and [privacy policy](https://yellowdramatic.org/apps/pixelhem/privacy/) are public. Closed testing is underway. The README, changelog and installation guide are prepared for launch. The support inbox accepts private reports. This documentation change does not publish an app or change its behavior.

Before announcing availability, verify the final tagged source, signed APK, release checksums and public Play installation. Recheck the homepage, catalog, product page, privacy policy and download links against the release. Keep publication and announcements separate.
