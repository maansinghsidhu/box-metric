# Privacy Policy — BoxMetric (`com.northfield.boxmetric`)

**Effective Date:** December 27, 2026  
**Publisher:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Support & Privacy Contact:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**Hosted Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric

## 1. Local-First Measurement & Zero Forced Accounts
BoxMetric's core parcel optical calibration, planar homography calculations, dimensional weight comparisons, 3D box-cutdown simulator, and CSV/JSON exports operate **100% locally on your device** without creating an account or uploading camera frames.

## 2. Camera & Photo Access
- **Camera Permission (`android.permission.CAMERA`):** Used exclusively to render the live CameraX parcel calibration viewfinder and optionally freeze a tabletop frame on-device.
- Camera frames are never recorded, stored remotely, or shared with third-party advertisers.

## 3. Optional Pro Features (AI Packing & Multi-Device Sync)
If you choose to upgrade to BoxMetric Pro and explicitly trigger cloud features:
- **Google Sign-In & Multi-Tenant Firebase Auth:** Optional authentication scoped to your account (`uid`) only when you tap **Sign In with Google** in Settings.
- **Named Cloud Firestore Sync:** Only your saved parcel dimensions, SKU box presets, and custom carrier divisor profiles are synced under your private `/users/{uid}/` path.
- **Gemini 2.5 Flash AI Packer:** When you tap **Analyze Items for Optimal Box**, your selected item description and optional tabletop photo are sent to Firebase AI Logic solely to return a structured box recommendation.

## 4. Zero Ads & Zero Third-Party Ad Trackers
BoxMetric contains no advertising SDKs, no behavioral analytics, and sells no personal data.

## 5. Data Deletion & Contact
You can delete local parcel measurements at any time in the Logbook, sign out of Cloud Sync in Settings, or request deletion of synced cloud records by emailing `maanindersinghsidhu@gmail.com`.
