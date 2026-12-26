#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk — Debian 13 (Trixie) rootless PRoot bootstrapper
# Works on unrooted ARM64 Android devices via Termux + proot-distro.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"
LOCALE_CHOICE="${TRIXIEDESK_LOCALE:-ar_IQ.UTF-8}"
DESKTOP_USER="${TRIXIEDESK_USER:-trixie}"
TERMUX_PREFIX="${PREFIX:-/data/data/com.termux/files/usr}"

log()  { printf "\033[1;34m[TrixieDesk]\033[0m %s\n" "$*"; }
warn() { printf "\033[1;33m[تحذير/WARN]\033[0m %s\n" "$*"; }
err()  { printf "\033[1;31m[خطأ/ERR]\033[0m %s\n" "$*" >&2; }

check_arch() {
    local arch
    arch="$(uname -m)"
    if [[ "$arch" != "aarch64" && "$arch" != "arm64" ]]; then
        warn "Detected architecture: $arch. Debian 13 desktop acceleration is tuned for ARM64 (aarch64)."
    else
        log "Architecture verified: $arch"
    fi
}

install_termux_deps() {
    log "Updating Termux repositories & installing core packages..."
    pkg update -y
    pkg install -y x11-repo tur-repo || true
    pkg install -y \
        proot \
        proot-distro \
        pulseaudio \
        termux-x11-nightly \
        virglrenderer-android \
        mesa-zink \
        vulkan-loader-android \
        wget \
        curl \
        tar \
        xz-utils \
        python || warn "Some optional graphics packages were unavailable; continuing."
}

install_debian13_rootfs() {
    local rootfs_dir="${TERMUX_PREFIX}/var/lib/proot-distro/installed-rootfs/${DISTRO_NAME}"
    if [[ -d "$rootfs_dir/etc" ]]; then
        log "Debian 13 rootfs already exists at $rootfs_dir"
        return 0
    fi

    log "Installing Debian 13 (Trixie) via proot-distro..."
    if proot-distro list 2>/dev/null | grep -q "debian"; then
        proot-distro install --override-alias "$DISTRO_NAME" debian
    else
        err "proot-distro does not list debian. Make sure proot-distro is up to date."
        exit 1
    fi

    # Pin APT sources cleanly to Debian 13 (Trixie) + backports for latest Mesa/PanVK
    cat > "$rootfs_dir/etc/apt/sources.list" <<'EOF'
deb http://deb.debian.org/debian trixie main contrib non-free non-free-firmware
deb http://deb.debian.org/debian trixie-updates main contrib non-free non-free-firmware
deb http://security.debian.org/debian-security trixie-security main contrib non-free non-free-firmware
deb http://deb.debian.org/debian trixie-backports main contrib non-free non-free-firmware
EOF

    # Fix DNS resolution inside PRoot
    rm -f "$rootfs_dir/etc/resolv.conf"
    cat > "$rootfs_dir/etc/resolv.conf" <<'EOF'
nameserver 1.1.1.1
nameserver 8.8.8.8
EOF
}

configure_base_system() {
    log "Upgrading system to Debian 13 (Trixie) and installing base tools..."
    proot-distro login "$DISTRO_NAME" -- env DEBIAN_FRONTEND=noninteractive bash -lc "
        set -euo pipefail
        apt-get update
        apt-get full-upgrade -y
        apt-get install -y --no-install-recommends \
            sudo \
            dbus-x11 \
            locales \
            tzdata \
            curl \
            wget \
            git \
            ca-certificates \
            nano \
            unzip \
            xz-utils \
            python3 \
            fonts-noto-core \
            fonts-noto-color-emoji \
            fonts-dejavu \
            fonts-liberation \
            vulkan-tools \
            mesa-utils \
            pciutils

        # Enable both English and Arabic UTF-8 locales
        sed -i 's/^# *\(en_US.UTF-8 UTF-8\)/\1/' /etc/locale.gen
        sed -i 's/^# *\(ar_IQ.UTF-8 UTF-8\)/\1/' /etc/locale.gen
        sed -i 's/^# *\(ar_SA.UTF-8 UTF-8\)/\1/' /etc/locale.gen
        locale-gen
        update-locale LANG=${LOCALE_CHOICE}

        # Create non-root desktop user with passwordless sudo for smooth UX
        if ! id -u ${DESKTOP_USER} >/dev/null 2>&1; then
            useradd -m -s /bin/bash -G sudo,video,render,audio ${DESKTOP_USER}
            echo '${DESKTOP_USER} ALL=(ALL) NOPASSWD:ALL' > /etc/sudoers.d/90-trixiedesk
            chmod 0440 /etc/sudoers.d/90-trixiedesk
        fi
    "
}

main() {
    log "Starting TrixieDesk Debian 13 (Trixie) bootstrap (rootless PRoot)"
    check_arch
    install_termux_deps
    install_debian13_rootfs
    configure_base_system
    log "Done! Debian 13 (Trixie) is ready. Next step: run install_xfce_win11.sh"
}

main "$@"
