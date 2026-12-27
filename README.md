# BoxMetric — Optical Parcel Calibrator & Dim-Weight Optimizer

[![Google Play](https://img.shields.io/badge/Google%20Play-BoxMetric-0D9488?logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.northfield.boxmetric)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-E85D04.svg)](LICENSE)

**Snap a parcel beside a standard card to lock exact L × W × H and beat carrier dim-weight surcharges.**

BoxMetric replaces drift-prone ARCore rulers with an offline **4-Corner Planar Homography Card Calibrator** calibrated against any ISO/IEC 7810 ID-1 card (`85.60 × 53.98 mm`), paired with an interactive **3D Isometric Box Unfold & Height-Trim Cutdown Simulator**.

## Key Features

| Capability | Free Tier | BoxMetric Pro |
| :--- | :---: | :---: |
| CameraX 4-Corner Planar Homography Card Calibrator | Included | Included |
| USPS (166), UPS/FedEx (139) & Intl (5000 cm³/kg) Matrix | Included | Included |
| 3D Isometric Unfold & Height-Trim Cutdown Simulator | Included | Included |
| Quick Settings Tile (`Measure Parcel`) & Glance Widget | Included | Included |
| Single-Parcel Text Spec & CSV Export | Included | Included |
| Gemini 2.5 Flash Multimodal Tabletop Packer | Preview | Included |
| Branded PDF Packing Slip & Surcharge Audit | — | Included |
| Custom Negotiated Carrier Divisor Profiles | — | Included |
| Multi-Device Google Sign-In + Cloud Firestore Sync | — | Included |

## Tech Stack
- **UI & Graphics:** Jetpack Compose, Material 3 (`Space Grotesk` + `Inter` + `JetBrains Mono`), custom Compose `Canvas` 2D Homography & 3D Isometric Projection
- **Camera & Native:** CameraX `1.4.2`, Jetpack Glance AppWidget, Android `TileService`, Static App Shortcuts
- **Persistence & Sync:** Room (`exportSchema = true`), Preferences DataStore, Google Credential Manager + Multi-Tenant Firebase Auth + Named Cloud Firestore
- **AI & Monetization:** Firebase AI Logic (`gemini-2.5-flash`), Google Play Billing Library v8 (`8.0.0`)

## Build & Verify
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

Published by **Northfield Software LTD** · `maanindersinghsidhu@gmail.com` · [Privacy Policy](PRIVACY_POLICY.md)
