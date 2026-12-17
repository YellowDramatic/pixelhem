# PixelHem marketing assets

Android 0.1.0 (1) · RC3 · English · Draft for review

[Google Play listing and six PNG exports](google-play/en-US/) · [Social graphic](social/PixelHem-social.png) · [Original portrait](source/portrait.png)

The portrait is an AI-generated fictional adult, 1122 × 1402 pixels. Reuse the original for future demonstrations. The four [unmodified screenshots](source/phone/) show the same offline Android 16 session on RC3, built from 89a32aed6f22b9282681f07b6510dd63af6d8600. The home screen precedes photo selection. The final preview shows a 200 × 230 pixel JPEG at 19.656 KB.

## Rebuild the Play graphics

From this directory with JDK 17, run the following commands. Output goes to the ignored build directory. The generator uses the bundled DM Sans font and draws the launcher mark from the geometry in Android's drawable/ic_launcher.xml.

    mkdir -p build
    java -Djava.awt.headless=true Store.java

Review the results against the six PNGs in google-play/en-US before replacing them. Rendering may vary by JDK. Keep screenshots in numeric order. The social image is separate and contains pricing copy. Do not upload it as Play artwork.

Before distribution, check the candidate UI, package, manifest, public source and policy links, and current store requirements. The permission claim refers to user prompts. The system file picker grants access to the selected file. These assets are outside the Android application.
