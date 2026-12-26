#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk — GPU Acceleration Setup (Turnip / PanVK / VirGL / LLVMpipe)
# Honest rootless PRoot detection: warns clearly when kernel DRM nodes are blocked.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"
DRIVER="${1:-auto}" # auto | turnip | panvk | virgl | llvmpipe
TU_SYSMEM="${TRIXIEDESK_TU_SYSMEM:-0}"
TU_NOCONFORM="${TRIXIEDESK_TU_NOCONFORM:-1}"
PAN_DEBUG_MODE="${TRIXIEDESK_PAN_DEBUG:-default}"

log()  { printf "\033[1;34m[GPU]\033[0m %s\n" "$*"; }
warn() { printf "\033[1;33m[GPU WARN]\033[0m %s\n" "$*"; }

detect_gpu() {
    if [[ -e /dev/kgsl-3d0 ]]; then
        if [[ -r /dev/kgsl-3d0 && -w /dev/kgsl-3d0 ]]; then
            echo "turnip"
            return
        fi
        warn "/dev/kgsl-3d0 exists but isn't read/write without root on this ROM."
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

install_vulkan_stack() {
    log "Installing Mesa Vulkan & OpenGL packages from Debian 13 (trixie-backports preferred)..."
    proot-distro login "$DISTRO_NAME" -- env DEBIAN_FRONTEND=noninteractive bash -lc "
        set -euo pipefail
        apt-get update
        apt-get install -y -t trixie-backports mesa-vulkan-drivers libgl1-mesa-dri libegl-mesa0 libvulkan1 vulkan-tools mesa-utils \
            || apt-get install -y mesa-vulkan-drivers libgl1-mesa-dri libegl-mesa0 libvulkan1 vulkan-tools mesa-utils
    "
}

case "$DRIVER" in
    turnip)
        log "Configuring Turnip (Adreno KGSL Vulkan) + Zink OpenGL..."
        install_vulkan_stack
        if [[ ! -r /dev/kgsl-3d0 ]]; then
            warn "/dev/kgsl-3d0 is missing or restricted. Turnip requires KGSL access (common on Snapdragon phones, unavailable on Mali/Exynos)."
        fi
        tu_debug=""
        [[ "$TU_NOCONFORM" == "1" ]] && tu_debug="noconform"
        [[ "$TU_SYSMEM" == "1" ]] && tu_debug="${tu_debug:+$tu_debug,}sysmem"

        write_env_profile "# TrixieDesk Turnip (Adreno KGSL) Profile
export TRIXIEDESK_GPU_DRIVER=turnip
export MESA_LOADER_DRIVER_OVERRIDE=zink
export GALLIUM_DRIVER=zink
export ZINK_DESCRIPTORS=lazy
export MESA_NO_ERROR=1
export MESA_GL_VERSION_OVERRIDE=4.6COMPAT
export VK_ICD_FILENAMES=/usr/share/vulkan/icd.d/freedreno_icd.aarch64.json:/usr/share/vulkan/icd.d/freedreno_icd.json
export TU_DEBUG=${tu_debug}"
        log "Turnip profile written to /etc/trixiedesk/gpu.env"
        log "Tip: For newer Adreno 7xx/8xx KGSL patches, drop a Turnip KGSL .deb or ICD tarball in ~/turnip and override VK_ICD_FILENAMES."
        ;;

    panvk)
        log "Configuring PanVK (ARM Mali Vulkan — Bifrost/Valhall/CSF)..."
        install_vulkan_stack
        if ! ls /dev/dri/renderD* >/dev/null 2>&1; then
            warn "No accessible /dev/dri/renderD* device found in rootless PRoot."
            warn "On locked Android kernels, PanVK may fail to enumerate the Mali GPU — VirGL is the safe fallback."
        fi
        pan_env=""
        if [[ "$PAN_DEBUG_MODE" == "sync" ]]; then
            pan_env="export PAN_MESA_DEBUG=sync"
        elif [[ "$PAN_DEBUG_MODE" == "deqp" ]]; then
            pan_env="export PAN_MESA_DEBUG=deqp"
        fi

        write_env_profile "# TrixieDesk PanVK (ARM Mali) Profile
export TRIXIEDESK_GPU_DRIVER=panvk
export MESA_LOADER_DRIVER_OVERRIDE=zink
export GALLIUM_DRIVER=zink
export VK_ICD_FILENAMES=/usr/share/vulkan/icd.d/panfrost_icd.aarch64.json:/usr/share/vulkan/icd.d/panfrost_icd.json
export PAN_I_WANT_A_BROKEN_VULKAN_DRIVER=1
${pan_env}"
        log "PanVK profile written to /etc/trixiedesk/gpu.env"
        ;;

    virgl)
        log "Configuring VirGL (universal rootless OpenGL acceleration via Termux)..."
        install_vulkan_stack
        write_env_profile "# TrixieDesk VirGL (Universal Rootless) Profile
export TRIXIEDESK_GPU_DRIVER=virgl
export GALLIUM_DRIVER=virpipe
export MESA_GL_VERSION_OVERRIDE=4.0COMPAT
export MESA_GLES_VERSION_OVERRIDE=3.2
export MESA_NO_ERROR=1"
        log "VirGL profile written to /etc/trixiedesk/gpu.env"
        ;;

    llvmpipe)
        log "Configuring LLVMpipe (CPU software rendering — maximum compatibility)..."
        write_env_profile "# TrixieDesk LLVMpipe Software Profile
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

log "GPU configuration complete."
