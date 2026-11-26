#!/usr/bin/env bash
set -euo pipefail

DEVICE_CODENAME="${1:-panther}"
BUILD_TYPE="${2:-userdebug}"
OUT_RELEASE="out/frios_releases"

echo "=== Building FriOS 1.0 (Prism) for target: $DEVICE_CODENAME ==="

python3 bootanimation/generate_bootanimation.py
mkdir -p vendor/frios/media
mv bootanimation.zip vendor/frios/media/bootanimation.zip

source build/envsetup.sh
lunch "frios_${DEVICE_CODENAME}-${BUILD_TYPE}"

mka bacon -j"$(nproc)"
mka otapackage -j"$(nproc)"

mkdir -p "$OUT_RELEASE"
TIMESTAMP=$(date +%Y%m%d)
ROM_ZIP="$OUT_RELEASE/FriOS-1.0-${DEVICE_CODENAME}-${TIMESTAMP}.zip"

cp "$OUT/obj/PACKAGING/target_files_intermediates/"*.zip "$OUT_RELEASE/target_files-${DEVICE_CODENAME}-${TIMESTAMP}.zip"
cp "$OUT/FriOS-"*.zip "$ROM_ZIP"

sha256sum "$ROM_ZIP" > "${ROM_ZIP}.sha256"
echo "=== Release ready: $ROM_ZIP ==="
