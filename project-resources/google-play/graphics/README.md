# Google Play Graphic Assets Specifications

This document outlines the asset requirements, dimensions, file formats, and design rules for all visual materials published to the Google Play Store Console for **Snippet** (`dev.hossain.codesnippet`).

---

## 1. Summary of Required Assets

| Asset Type | Required Dimensions | File Format | Max File Size | Status / Location |
| :--- | :--- | :--- | :--- | :--- |
| **App Icon** | 512 × 512 px | 32-bit PNG (with alpha) | 1 MB | `graphics/icon/app-icon-512.png` |
| **Feature Graphic** | 1024 × 500 px | 24-bit PNG or JPG (no alpha) | 15 MB | `graphics/feature-graphic/feature-graphic-1024x500.png` |
| **Phone Screenshots** | Min 1080 × 1920 px (up to 1344 × 2992 px) | 24-bit PNG or JPG | 8 MB per image | `graphics/screenshots/phone/` |
| **7-inch Tablet** | 1200 × 1920 px | 24-bit PNG or JPG | 8 MB per image | `graphics/screenshots/tablet-7/` |
| **10-inch Tablet** | 1600 × 2560 px (or 1920 × 1200 px) | 24-bit PNG or JPG | 8 MB per image | `graphics/screenshots/tablet-10/` |

---

## 2. Graphic Design Rules

### App Icon (512 × 512 px)
- Use a bold, recognizable silhouette that scales well down to small phone launchers.
- Keep the design centered within a 384 × 384 px safe zone to prevent edge clipping by rounded corner masks on different Android OEM launchers.
- No drop shadows that bleed outside the icon canvas (Google Play automatically applies the standard corner radius and drop shadow).

### Feature Graphic (1024 × 500 px)
- The feature graphic appears at the top of the store listing page and in Google Play recommendations.
- Keep critical branding, logo, and copy within the **central 800 × 380 px safe zone**.
- Avoid placing text or essential elements along the outer 100px borders, where device bezels and store badges can overlap.
- Do not repeat promotional copy like "Free" or "Best Code App" (violates Google Play metadata policy).

### Screenshots
- Provide between **6 and 8 screenshots** showing real, high-value app states.
- Frame screenshots with concise, legible header banners (32-40sp font) that convey the benefit of each screen in 2-4 words.
- Maintain consistent theme styling across the gallery (e.g., modern dark theme matching developer preferences).
- Include both phone and large-screen (tablet / adaptive navigation rail) representations.
