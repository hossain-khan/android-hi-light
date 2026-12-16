# Play Store Asset Generator Runbook

## Prerequisites
- Python 3.9+
- Pillow (`pip3 install pillow`)
- Local Google Chrome / Chromium (`CHROME_BIN` env override supported)

## Generate Assets
```bash
python3 scripts/play-store/generate_listing_assets.py \
  --config scripts/play-store/config.v0.28.0-dark.json
```

## Safe-Zone QA Overlay
```bash
python3 scripts/play-store/generate_listing_assets.py \
  --config scripts/play-store/config.v0.28.0-dark.json \
  --safezone-preview /tmp/play-store-safezone-qa.png
```

## Upload Notes
- Upload `phone/01_*.png` through `phone/06_*.png` in exact order so the 2-slide panoramic hero aligns.
- Upload your chosen `tablet-10inch/top-header_01_*.png`..`05_*.png` (or `side-by-side_01_*.png`..`05_*.png`) set to both 7-inch and 10-inch tablet slots in Google Play Console.
- Choose one of the 4 `feature-graphic-variants/feature-graphic-*.png` variants for the Play Console Feature Graphic slot.
- Do not upload `preview-grid.png` or `/tmp/play-store-safezone-qa.png`.
