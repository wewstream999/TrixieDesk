#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk v1.1.0 — Diagnostic check for Turnip, PanVK, VirGL, KGSL, and DRI nodes.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"

echo "========================================="
echo "  TrixieDesk GPU & Driver Diagnostics"
echo "========================================="

echo "[Host] Arch: $(uname -m)"
if [[ -e /dev/kgsl-3d0 ]]; then
    ls -l /dev/kgsl-3d0
else
    echo "[Host] /dev/kgsl-3d0: NOT PRESENT (not Snapdragon or blocked)"
fi

if ls /dev/dri/renderD* >/dev/null 2>&1; then
    ls -l /dev/dri/renderD*
else
    echo "[Host] /dev/dri/renderD*: NOT PRESENT (normal on locked rootless kernels)"
fi

echo ""
echo "[Container] Checking /etc/trixiedesk/gpu.env & Vulkan ICDs..."
proot-distro login "$DISTRO_NAME" -- bash -lc '
    echo "--- gpu.env ---"
    if [[ -f /etc/trixiedesk/gpu.env ]]; then
        cat /etc/trixiedesk/gpu.env
        source /etc/trixiedesk/gpu.env
    else
        echo "(not created yet — run setup_gpu_driver.sh)"
    fi

    echo ""
    echo "--- Installed Vulkan ICD files ---"
    ls -1 /usr/share/vulkan/icd.d/ 2>/dev/null || echo "(none found)"

    echo ""
    echo "--- vulkaninfo --summary ---"
    if command -v vulkaninfo >/dev/null 2>&1; then
        vulkaninfo --summary 2>&1 | grep -iE "deviceName|driverName|driverInfo|apiVersion|ERROR|WARNING" | head -n 20 || true
    else
        echo "vulkan-tools not installed."
    fi

    echo ""
    echo "--- glxinfo -B (requires active DISPLAY=:0) ---"
    if command -v glxinfo >/dev/null 2>&1 && [[ -n "${DISPLAY:-}" ]]; then
        glxinfo -B 2>&1 | head -n 15 || true
    else
        echo "Skipped (start Termux:X11 desktop first to test OpenGL/Zink)."
    fi
'
echo ""
echo "Diagnostics complete."
