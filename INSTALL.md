# Install PixelHem for Android

PixelHem requires Android 9 or later. The application ID is `org.yellowdramatic.pixelhem`.

## Google Play

Open [PixelHem on Google Play](https://play.google.com/store/apps/details?id=org.yellowdramatic.pixelhem) and choose **Install** or **Update**. During closed testing use the enrolled Google account. The listing can be unavailable to other accounts.

## Standalone APK

1. Open [PixelHem releases](https://github.com/YellowDramatic/pixelhem/releases). Choose a stable Android release. If no signed APK and matching SHA-256 checksum are available, wait for a release.
2. Download the APK from the release assets. The source archive and Android App Bundle are not installers.
3. On a computer, check both the file digest and the signing certificate as shown below. Stop if verification fails or either value differs.
4. Transfer the verified APK to your Android device and open it. If prompted, allow installs only for the app opening the APK. Turn that permission off again afterwards.
5. For updates, repeat these checks before installing over the previous version. If Android reports a signature conflict, stop and contact support.

### Verify the file and signer

On macOS, replace the example filename with the file you downloaded. Use the Android SDK Build Tools version installed on your computer.

```sh
apk="PixelHem.apk"
shasum -a 256 "$apk"
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose --print-certs "$apk"
```

On Linux use `sha256sum` instead of `shasum -a 256`. Compare the first command’s digest with the checksum for that exact APK in the release. It changes with each build.

The second command must succeed. Compare **Signer #1 certificate SHA-256 digest** with the PixelHem signing certificate fingerprint below. This identifies the signer, not the individual download.

```text
d937842eb8507d10e310e1dffa2407e847988e06b9ce83a1e2132abd210787c3
```
