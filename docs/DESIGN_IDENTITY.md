# BoxMetric — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype: Industrial Logistics Precision
BoxMetric is engineered as a rugged, calibration-grade parcel measurement instrument for e-commerce shippers, warehouse packers, and everyday sellers. Rather than a generic rounded card dashboard or cluttered AR gimmick, the UI mirrors a physical shipping dock workbench:
- **CameraX Live HUD Workbench**: Precision corner reticles, coordinate readouts in `JetBrains Mono` with tabular numerals (`tnum`), crisp `1.dp` hairline borders (`outlineVariant`), and an unmistakable safety-orange optical reticle.
- **Zero Slop & Zero Ad Clutter**: Instant launch straight into the live optical measurement workbench — no forced onboarding carousel, no login wall, no interstitials.

## 2. Color System & Verified WCAG AA (`>= 4.5:1`) Contrast
- **Light Theme (Corrugated Kraft & Carbon Ink)**
  - `background` / `surface`: `#F6F3EC` (Warm Kraft Paper)
  - `surfaceContainerLow`: `#EFEAE0`, `surfaceContainer`: `#E7E0D3`, `surfaceContainerHigh`: `#DDD4C4`
  - `onSurface` / `onBackground`: `#181C20` (`> 14:1` on `#F6F3EC`)
  - `onSurfaceVariant`: `#4A525A` (`> 6.5:1` on `#F6F3EC`)
  - `primary`: `#B84400` (`5.4:1` on `#FFFFFF`, `4.9:1` on `#F6F3EC`) · `onPrimary`: `#FFFFFF`
  - `primaryContainer`: `#FDE2D2` · `onPrimaryContainer`: `#3B1200`
  - `secondary`: `#0A756B` (`5.6:1` on `#FFFFFF`, `5.1:1` on `#F6F3EC`) · `onSecondary`: `#FFFFFF`
  - `secondaryContainer`: `#CCFBF1` · `onSecondaryContainer`: `#042F2B`
  - `error`: `#B91C1C` · `onError`: `#FFFFFF`
- **Dark Theme (Carbon Dock & Safety Reticle)**
  - `background` / `surface`: `#12161B` (Anodized Dock Slate)
  - `surfaceContainerLow`: `#171C23`, `surfaceContainer`: `#1E242D`, `surfaceContainerHigh`: `#272F3A`
  - `onSurface` / `onBackground`: `#ECE7DF` (`> 13:1` on `#12161B`)
  - `onSurfaceVariant`: `#A7B0BA` (`> 7.0:1` on `#12161B`)
  - `primary`: `#FF8C4C` (`> 7.2:1` on `#12161B` and `#1A0E06`) · `onPrimary`: `#1A0E06`
  - `primaryContainer`: `#5C2400` · `onPrimaryContainer`: `#FFDCC9`
  - `secondary`: `#2DD4BF` (`> 9.5:1` on `#12161B` and `#04201C`) · `onSecondary`: `#04201C`
  - `secondaryContainer`: `#0F4C46` · `onSecondaryContainer`: `#99F6E4`
- **Signature Brand Canvas Strokes**: `#E85D04` (Safety Freight Orange) and `#0D9488` (Optical Caliper Teal) for Canvas vector reticles, 3D wireframe fold edges, and badge accents (always paired with `#14171A` or `#FFFFFF` high-contrast foregrounds).
- **Material You Dynamic Color**: Optional toggle in Settings (defaults `false` so the Industrial Logistics Precision palette leads on first launch).

## 3. Expressive Typography Pairing
- **Display & Headings (`Space Grotesk`)**: Geometric industrial proportions for parcel headlines, carrier tier callouts, and hero L × W × H readouts.
- **Body & Labels (`Inter`)**: High x-height clarity across `360dp` narrow phones and `150%` system `fontScale`.
- **Dimensions, Ratios & Carrier Divisors (`JetBrains Mono` + `fontFeatureSettings = "tnum"`)**: Strict tabular-numeral alignment across all millimeter/inch coordinates, dimensional weights, girth limits, and surcharge savings.

## 4. Signature Interactive Compose `Canvas` Controls
1. **4-Corner Planar Homography Card Calibrator**: Interactive 4-point perspective polygon calibrated to an ISO/IEC 7810 ID-1 reference card (`85.60 × 53.98 mm`) plus adjustable parcel caliper handles, aspect-ratio lock badge, and `TextHandleMove` haptic feedback.
2. **Live 3D Isometric Box Unfold Preview & Cutdown Simulator**: Real-time isometric 3D corrugated parcel projection with drag-to-orbit rotation, animated unfold factor (`0.0` closed box → `1.0` flat dieline), and interactive height-trim score line showing live cubic volume & carrier dim-weight tier savings.

## 5. Native Android Superpowers
- **Quick Settings Tile (`BoxMetricTileService`)**: One-tap `"Measure Parcel"` tile from Android Quick Settings launching directly into the CameraX Live HUD.
- **Jetpack Glance Home Screen Widget (`CarrierRateWidget`)**: Resizable Material 3 Glance widget displaying the latest locked parcel `L × W × H` and best carrier dim-weight rate with one-tap relaunch.
- **Static App Shortcuts (`shortcuts.xml`)**: Direct shortcuts for *Measure Parcel*, *3D Box Cutdown*, and *AI Table Packer*.

## 6. Accessibility & Edge-to-Edge Contract
- `enableEdgeToEdge()` with safe `WindowInsets` (`statusBars`, `navigationBars`, `ime`) across all HUD overlays and sheets.
- Minimum `48.dp` interactive touch targets, explicit `contentDescription` on all Canvas/icon controls, `150%` fontScale scroll/flow resilience, and root `testTagsAsResourceId = true` for deterministic UI & Maestro testing.
