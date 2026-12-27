# BoxMetric (`box-metric`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #19 of 150 (Wave 1 · Position #19/30)
- **Package ID:** `com.northfield.boxmetric`
- **Google Play Title (`<= 30` chars):** `BoxMetric: Parcel Dim Ruler`
- **Cluster & Pillar:** `B5` — CameraX Optical Rulers, Spatial Layout, Diagram OCR & Assistive Vision (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `box-metric-kwjsf`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `box-metric`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#box-metric`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Snap a parcel beside a standard card to lock exact LxWxH and beat carrier dim-weight surcharges.
- **Competitor Gap Verified:** Play Store AR ruler apps rely on lighting-sensitive ARCore planes that drift by inches on cardboard boxes, bury box-volume calculations behind surprise weekly subscriptions, and flash interstitial ads over the camera viewfinder.
- **Primary ASO Keyword:** `parcel dimension ruler`
- **Secondary ASO Keywords:** `shipping box size calculator`, `dim weight optimizer`, `camera box measurer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **CameraX Live HUD Workbench**
- **Design Archetype:** Industrial Logistics Precision
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F3EC` · Dark Surface: `#12161B`
  - Primary Accent: `#E85D04` · Secondary Accent: `#0D9488`
- **Typography Pairing:** Space Grotesk (display/metrics) + Inter (body) + JetBrains Mono (dimensions and carrier divisors) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** 4-Corner Planar Homography Card Calibrator and Live 3D Isometric Box Unfold Preview
- **Native Android Superpower:** Quick Settings Tile ('Measure Parcel') and Home Screen Glance Carrier Rate Widget
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Planar homography solver calibrated against an ISO/IEC 7810 ID-1 card (85.60 x 53.98 mm) computing L x W x H, girth (L + 2W + 2H), cubic volume, and carrier dimensional weight (USPS 166, UPS/FedEx 139, international 5000 cm3/kg) with box-cutdown height-trim savings.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline reference-card CameraX LxWxH measurement with zero ads and zero login wall
- Instant dimensional weight and girth check for USPS, UPS, and FedEx single parcels
- Interactive 3D wireframe box preview with box-cutdown height-trim savings estimator
- Plain-text and CSV shipping spec share for single parcel quotes

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`boxmetric_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`boxmetric_pro_yearly`): `$34.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`boxmetric_pro_lifetime`): `$59.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal multi-item packing and fragile void-fill box selector from tabletop photos
- Multi-device Firebase Auth and Cloud Firestore sync for e-commerce SKU box presets and shipment logs
- Branded client-ready PDF packing slip and carrier surcharge audit report export
- Multi-parcel batch comparison matrix and custom carrier negotiated divisor profiles
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash photo analysis of loose items on a table to recommend the optimal standard mailer or box size, void-fill margin, and lowest-dim-weight carrier tier in structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/parcel_measurements`, `users/{uid}/box_presets`, `users/{uid}/carrier_divisors`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-card-calibration-measure.yaml`
- `.maestro/02-carrier-dim-weight-cutdown.yaml`
- `.maestro/03-pro-preview-batch-export.yaml`
