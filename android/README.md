# Android starter

Open this folder in Android Studio. Use JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Set ANDROID_HOME to the SDK location. Run from this folder using gradlew.bat on Windows or the following commands on macOS and Linux.

    ./gradlew testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
    ./gradlew connectedDebugAndroidTest

The second command needs a dedicated test device or emulator. Dependencies need network access on first build. Use --offline after caching. Requires Android 9 or later. Use synthetic local images in airplane mode. Verify 200 × 230 px, 1–20 KB, rotation and pan, and try 0.001 KB for the no-fit path. Confirm the original remains intact and the saved JPG matches the preview.
