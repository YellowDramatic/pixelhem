# PixelHem
YellowDramatic · Android draft · 16 December 2026

**Approved** — PixelHem and the intended GPL-3.0-or-later license. Verify rights and preserve applicable notices before changing the existing Apache 2.0 files.

## Approved first-release scope · B
Help someone submit a photo or signature when a form specifies exact pixels and a file-size range. Keep the existing native Android 9+ Kotlin and Compose implementation. One app module with separate UI and image-processing logic fits this single task. No database or backend.

**Identity** — YellowDramatic/pixelhem and org.yellowdramatic.pixelhem. The original ImageFit checkout retains its separate application ID.

## One screen
1. Select a local image with the system picker. Cancellation or denied access leaves the user free to retry.
2. Enter width, height, maximum KB and optional minimum KB. Show invalid limits beside the field.
3. Adjust the crop by zooming, repositioning and rotating. Preview the result, dimensions and measured size. Check the whole signature is visible before saving.
4. Save a new JPEG to a chosen local destination. Explain failures and allow retry.

## Acceptance checks
- In airplane mode, export a suitable sample at 200 × 230 pixels and 1–20 KB. Verify the decoded dimensions, inclusive 1,000–20,000 byte range and unchanged original.
- If no quality fits, explain why and disable export. Never stretch the picture or silently change dimensions.
- Verify transparency becomes white and source GPS metadata is absent.
- Keep working images in memory only. Clear previews on reset. Users manage exported files in their file manager. Verify no broad storage permission, network access, ads, analytics or photo history.
- Run the existing tests and check real device captures before release.

## Approved visual direction and proposed flow
Iris violet, lemon actions, DM Sans headings, soft controls and a stitched crop symbol. Selection, limits, cropping and JPEG preview are implemented in Compose.
Use a fixed output ratio, drag to reposition, zoom, quarter turns and a reset action. Verify that preview and export match after combined edits. Defer presets, batch processing, background removal and other platforms. Review dependencies and licensing before onboarding.

## Android implementation
Local Android 9+ project in android/ using org.yellowdramatic.pixelhem, version 0.1.0. Verify identifier availability before release. One Android target serves one offline task. Session owns in-memory state. Native image decoding, canvas drawing and JPEG compression avoid a separate processing SDK. AndroidX Activity 1.10.1 hosts Compose Material 3 (BOM 2025.04.01). See app/build.gradle.kts for pinned build and test tools. Audit resolved dependencies and notices before release.
No optional connectivity. The system file picker receives only explicit open or create requests. Cancelling returns to the current step.
