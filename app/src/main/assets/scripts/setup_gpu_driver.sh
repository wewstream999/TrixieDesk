#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk v1.1.0 — Verified GPU Acceleration Setup (Turnip / PanVK / VirGL / LLVMpipe)
# Installs real Debian 13 (Trixie) ARM64 Mesa container builds from lfdevs/mesa-for-android-container.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"
DRIVER="${1:-auto}" # auto | turnip | panvk | virgl | llvmpipe
TU_SYSMEM="${TRIXIEDESK_TU_SYSMEM:-0}"
TU_NOCONFORM="${TRIXIEDESK_TU_NOCONFORM:-1}"
TU_WSI_SW="${TRIXIEDESK_TU_WSI_SW:-1}"
PAN_DEBUG_MODE="${TRIXIEDESK_PAN_DEBUG:-default}"

# Verified Debian 13 (Trixie) ARM64 release assets (checked against GitHub Releases API)
MESA_ADRENO_URL="https://github.com/lfdevs/mesa-for-android-container/releases/download/mesa-27.0.0-devel-20261025-r2/mesa-for-android-container_27.0.0-devel-20261025-r2_debian_trixie_arm64.tar.gz"
TURNIP_OVERLAY_URL="https://github.com/lfdevs/mesa-for-android-container/releases/download/turnip-27.0.0-devel-20261129-r1/turnip_27.0.0-devel-20261129-r1_debian_trixie_arm64.tar.gz"
PANVK_URL="https://github.com/lfdevs/mesa-for-android-container/releases/download/panvk-27.0.0-devel-20261025-r1/panvk_27.0.0-devel-20261025-r1_debian_trixie_arm64.tar.gz"

log()  { printf "\033[1;34m[GPU]\033[0m %s\n" "$*"; }
warn() { printf "\033[1;33m[GPU WARN]\033[0m %s\n" "$*"; }

detect_gpu() {
    if [[ -e /dev/kgsl-3d0 && -r /dev/kgsl-3d0 && -w /dev/kgsl-3d0 ]]; then
        echo "turnip"
        return
    fi

    if ls /dev/dri/renderD* >/dev/null 2>&1; then
        local node
        node="$(ls /dev/dri/renderD* | head -n1)"
        if [[ -r "$node" && -w "$node" ]]; then
            if grep -qi "mali\|panfrost\|panthor" /sys/class/drm/*/device/uevent 2>/dev/null; then
                echo "panvk"
                return
            fi
        fi
    fi

    echo "virgl"
}

if [[ "$DRIVER" == "auto" ]]; then
    DRIVER="$(detect_gpu)"
    log "Auto-selected GPU driver: $DRIVER"
fi

write_env_profile() {
    local profile_content="$1"
    proot-distro login "$DISTRO_NAME" -- bash -lc "
        mkdir -p /etc/trixiedesk
        cat > /etc/trixiedesk/gpu.env <<'ENVEOF'
${profile_content}
ENVEOF
        chmod 0644 /etc/trixiedesk/gpu.env
    "
}

install_base_vulkan_deps() {
    log "Installing Vulkan loader & diagnostic tools inside Debian 13 (Trixie)..."
    proot-distro login "$DISTRO_NAME" -- env DEBIAN_FRONTEND=noninteractive bash -lc "
        set -euo pipefail
        apt-get update
        apt-get install -y -t trixie-backports \
            curl ca-certificates tar gzip \
            mesa-vulkan-drivers libgl1-mesa-dri libegl-mesa0 libvulkan1 \
            vulkan-tools mesa-utils libdrm2 libwayland-client0 libxcb-dri3-0 \
        || apt-get install -y \
            curl ca-certificates tar gzip \
            mesa-vulkan-drivers libgl1-mesa-dri libegl-mesa0 libvulkan1 \
            vulkan-tools mesa-utils libdrm2 libwayland-client0 libxcb-dri3-0
    "
}

extract_mesa_tarball() {
    local url="$1"
    local label="$2"
    log "Downloading & installing ${label} for Debian 13 (Trixie) ARM64..."
    proot-distro login "$DISTRO_NAME" -- bash -lc "
        set -euo pipefail
        tmp=\"/tmp/trixiedesk-driver.tar.gz\"
        rm -f \"\$tmp\"
        curl -fL --retry 3 -o \"\$tmp\" '${url}'
        tar -zxf \"\$tmp\" -C /
        rm -f \"\$tmp\"
        ldconfig
    "
}

verify_icd_file() {
    local pattern="$1"
    proot-distro login "$DISTRO_NAME" -- bash -lc "
        ls -1 /usr/share/vulkan/icd.d/*${pattern}* 2>/dev/null || true
    " | head -n1
}

case "$DRIVER" in
    turnip)
        log "Configuring Turnip (Adreno 6xx/7xx/8xx KGSL Vulkan) + Freedreno/Zink..."
        install_base_vulkan_deps
        if [[ ! -r /dev/kgsl-3d0 ]]; then
            warn "/dev/kgsl-3d0 is missing or restricted. Turnip needs KGSL access (Snapdragon devices)."
        fi

        # Install patched Debian 13 Mesa container build (includes Turnip + Termux:X11 DRI3 patches)
        extract_mesa_tarball "$MESA_ADRENO_URL" "Mesa 27.0 Android Container (Freedreno + Turnip)" || \
            warn "Could not download Mesa container package; falling back to Debian trixie-backports Mesa."

        # Also refresh Turnip ICD when explicitly requested via TRIXIEDESK_TURNIP_OVERLAY=1
        if [[ "${TRIXIEDESK_TURNIP_OVERLAY:-0}" == "1" ]]; then
            extract_mesa_tarball "$TURNIP_OVERLAY_URL" "Turnip 27.0 latest overlay" || \
                warn "Optional Turnip overlay failed; keeping standard patched Turnip."
        fi

        icd_path="$(verify_icd_file "freedreno")"
        [[ -z "$icd_path" ]] && icd_path="/usr/share/vulkan/icd.d/freedreno_icd.aarch64.json"

        tu_debug=""
        [[ "$TU_NOCONFORM" == "1" ]] && tu_debug="noconform"
        [[ "$TU_SYSMEM" == "1" ]] && tu_debug="${tu_debug:+$tu_debug,}sysmem"

        wsi_line=""
        [[ "$TU_WSI_SW" == "1" ]] && wsi_line="export MESA_VK_WSI_DEBUG=sw"

        write_env_profile "# TrixieDesk v1.1.0 Turnip (Adreno KGSL) Profile
export TRIXIEDESK_GPU_DRIVER=turnip
export MESA_LOADER_DRIVER_OVERRIDE=zink
export GALLIUM_DRIVER=zink
export ZINK_DESCRIPTORS=lazy
export MESA_NO_ERROR=1
export MESA_GL_VERSION_OVERRIDE=4.6COMPAT
export VK_ICD_FILENAMES=${icd_path}
export TU_DEBUG=${tu_debug}
${wsi_line}"
        log "Turnip configured with ICD: ${icd_path}"
        ;;

    panvk)
        log "Configuring PanVK (ARM Mali Bifrost / Valhall / CSF Vulkan)..."
        install_base_vulkan_deps
        if ! ls /dev/dri/renderD* >/dev/null 2>&1; then
            warn "No accessible /dev/dri/renderD* node found without root."
            warn "On locked Android kernels, PanVK cannot talk to the Mali GPU in PRoot — VirGL is recommended as fallback."
        fi

        extract_mesa_tarball "$PANVK_URL" "PanVK 27.0 (ARM Mali Debian 13)" || \
            warn "Could not download PanVK container package; falling back to Debian trixie-backports Mesa."

        icd_path="$(verify_icd_file "panfrost")"
        [[ -z "$icd_path" ]] && icd_path="/usr/share/vulkan/icd.d/panfrost_icd.aarch64.json"

        pan_env=""
        if [[ "$PAN_DEBUG_MODE" == "sync" ]]; then
            pan_env="export PAN_MESA_DEBUG=sync"
        elif [[ "$PAN_DEBUG_MODE" == "deqp" ]]; then
            pan_env="export PAN_MESA_DEBUG=deqp"
        fi

        write_env_profile "# TrixieDesk v1.1.0 PanVK (ARM Mali) Profile
export TRIXIEDESK_GPU_DRIVER=panvk
export MESA_LOADER_DRIVER_OVERRIDE=zink
export GALLIUM_DRIVER=zink
export VK_ICD_FILENAMES=${icd_path}
export PAN_I_WANT_A_BROKEN_VULKAN_DRIVER=1
export MESA_VK_WSI_DEBUG=sw
${pan_env}"
        log "PanVK configured with ICD: ${icd_path}"
        ;;

    virgl)
        log "Configuring VirGL (universal rootless OpenGL acceleration via Termux)..."
        install_base_vulkan_deps
        write_env_profile "# TrixieDesk v1.1.0 VirGL (Universal Rootless) Profile
export TRIXIEDESK_GPU_DRIVER=virgl
export GALLIUM_DRIVER=virpipe
export MESA_GL_VERSION_OVERRIDE=4.0COMPAT
export MESA_GLES_VERSION_OVERRIDE=3.2
export MESA_NO_ERROR=1"
        log "VirGL profile written to /etc/trixiedesk/gpu.env"
        ;;

    llvmpipe)
        log "Configuring LLVMpipe (CPU software rendering — maximum compatibility)..."
        write_env_profile "# TrixieDesk v1.1.0 LLVMpipe Software Profile
export TRIXIEDESK_GPU_DRIVER=llvmpipe
export LIBGL_ALWAYS_SOFTWARE=1
export GALLIUM_DRIVER=llvmpipe"
        log "LLVMpipe profile written to /etc/trixiedesk/gpu.env"
        ;;

    *)
        echo "Usage: $0 [auto|turnip|panvk|virgl|llvmpipe]" >&2
        exit 1
        ;;
esac

log "Running quick GPU verification..."
proot-distro login "$DISTRO_NAME" -- bash -lc '
    if [[ -f /etc/trixiedesk/gpu.env ]]; then source /etc/trixiedesk/gpu.env; fi
    echo "Active ICD: ${VK_ICD_FILENAMES:-none}"
    if command -v vulkaninfo >/dev/null 2>&1; then
        vulkaninfo --summary 2>/dev/null | grep -iE "deviceName|driverName|driverInfo|apiVersion" | head -n 12 || echo "vulkaninfo: no Vulkan device exposed (use VirGL if rootless kernel blocks GPU node)."
    fi
'
log "GPU setup complete!"
