# PixelHem

**Resize photos and signatures offline on Android 9 and later.**

Free forever. Open source. No ads. No tracking. PixelHem collects no data and requires no account.

![PixelHem for Android](marketing/social/PixelHem-social.png)

Need a 200 × 230 pixel photo under 20 KB for a form? Choose a photo, enter the limits and check the result before saving. Your original stays unchanged.

## Get PixelHem

[Google Play](https://play.google.com/store/apps/details?id=org.yellowdramatic.pixelhem) · [GitHub Releases](https://github.com/YellowDramatic/pixelhem/releases) · [Verify and install an APK](INSTALL.md)

During closed testing, Google Play access is limited to enrolled testers. For standalone installs, use only a signed Android release with published checksums. If there is no release yet, you can [build from source](android/README.md).

## Fit an image to a form

1. Choose a photo or signature with Android’s file picker. PixelHem needs access only to the selected file.
2. Enter the width and height in pixels and the maximum size in KB. Add a minimum if the form requires one.
3. Drag to position, pinch to zoom or rotate in quarter turns. The crop keeps the requested proportions.
4. Check the JPEG preview and its measured size. If no quality setting fits, adjust the limits or crop and try again.
5. Save a new copy in a folder you choose.

| Set limits | Adjust the crop | Check the JPEG |
| --- | --- | --- |
| ![Pixel dimensions and file size fields](marketing/source/phone/limits.png) | ![A portrait positioned inside the crop frame](marketing/source/phone/crop.png) | ![JPEG preview with dimensions and file size](marketing/source/phone/preview.png) |

PixelHem processes images on your device. Files saved to a synced folder may be backed up by your file provider. [Read the privacy policy](https://yellowdramatic.org/apps/pixelhem/privacy/).

## Build and contribute

From the repository root with JDK 17, Android SDK Platform 36 and Build Tools 36.0.0 installed, run

```sh
cd android
./gradlew testDebugUnitTest assembleDebug
```

See the [Android build and test guide](android/README.md), [contribution guide](CONTRIBUTING.md) and [changelog](CHANGELOG.md).

## Support and licensing

For help, email [support@yellowdramatic.org](mailto:support@yellowdramatic.org). Use sample images for bug reports. Keep private photos, signatures and credentials out of reports. See [security reporting](SECURITY.md) for sensitive issues.

[YellowDramatic](https://yellowdramatic.org/) distributes PixelHem under [GPL-3.0-or-later](LICENSE). [Third-party notices](android/app/src/main/assets/notices/README.md) cover bundled components.
