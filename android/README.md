# PixelHem for Android

Open this folder in Android Studio. Use JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Set ANDROID_HOME to the SDK location. Run from this folder using gradlew.bat on Windows or the following commands on macOS and Linux.

    ./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
    ./gradlew connectedDebugAndroidTest

The second command needs a dedicated test device or emulator. Dependencies need network access on first build. Use --offline after caching. Requires Android 9 or later. Use synthetic local images in airplane mode. Verify 200 × 230 px, 1–20 KB, rotation and pan, and try 0.001 KB for the no-fit path. Confirm the original remains intact and the saved JPG matches the preview.

## Formatting

Run `bash format.sh --check` before submitting changes. Use `bash format.sh --write` to apply Kotlin style to app and test sources and Gradle Kotlin scripts. Use Git Bash on Windows with a JDK on PATH. The script uses curl and shasum, caches ktfmt 0.54 outside the checkout and checks its SHA-256 before execution. Set KTFMT_JAR to an existing absolute jar path for offline use. The formatter is development tooling only.

## Reproducing CI

    bash format.sh --check
    ./gradlew testDebugUnitTest testReleaseUnitTest lintDebug lintRelease assembleDebug assembleDebugAndroidTest assembleRelease bundleRelease

CI compiles the device tests. Run them separately on a dedicated emulator as described above. Release outputs here are unsigned. For line coverage, run the FitTest and CropTest suites with coverage in Android Studio and inspect Fit.kt and Crop.kt. JVM coverage excludes real device behavior such as Android JPEG encoding.

## Dependency updates

Strict Gradle locking covers debug and release app and test compile and runtime classpaths. Plugins and SDK tools are versioned separately. For an intentional dependency change, update the declaration and run the full Gradle command above with `--write-locks` appended. Review app/gradle.lockfile for transitive changes, check licenses and bundled notices, then rerun the command without the flag. Commit the lockfile alongside the dependency change.
