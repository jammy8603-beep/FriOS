# FriOS 1.0 Repository & Build Notes

This repository contains the source code, build scripts, device configuration files, and backend API for **FriOS**.

## Repository Layout
- `device/frios/common/` — Base product config (`frios_base.mk`) and device compatibility check script.
- `bootanimation/` — Python script for generating `bootanimation.zip`.
- `build/` — ROM build script (`build_frios.sh`).
- `packages/apps/FriSystemUI` & `FriLauncher` — Lock screen, status bar, Control Center, and Prism launcher.
- `packages/apps/FriStore` — App store and APK ABI/SDK compatibility bridge.
- `packages/apps/FriBrowser` — Multi-tab HTTPS browser.
- `packages/apps/FriSettings` — System settings, OTA updater state, and C++ hardware bridge.
- `server/ota_and_store_api/` — FastAPI backend for OTA manifests and app packages.
