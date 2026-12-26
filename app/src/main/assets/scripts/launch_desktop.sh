#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk — Launches rootless Debian 13 XFCE 4.20 into Termux:X11 with audio & GPU driver profile.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"
DESKTOP_USER="${TRIXIEDESK_USER:-trixie}"
DISPLAY_NUM="${TRIXIEDESK_DISPLAY:-:0}"
RESOLUTION_DPI="${TRIXIEDESK_DPI:-120}"
ENABLE_AUDIO="${TRIXIEDESK_AUDIO:-1}"
GPU_OVERRIDE="${TRIXIEDESK_GPU_DRIVER:-}"
LOCALE_CHOICE="${TRIXIEDESK_LOCALE:-ar_IQ.UTF-8}"

log()  { printf "\033[1;32m[Launch]\033[0m %s\n" "$*"; }
warn() { printf "\033[1;33m[Warn]\033[0m %s\n" "$*"; }

# Clean stale display servers from an earlier session
pkill -f "termux.x11" 2>/dev/null || true
pkill -f "virgl_test_server_android" 2>/dev/null || true

export XDG_RUNTIME_DIR="${TMPDIR:-/data/data/com.termux/files/usr/tmp}"

if [[ "$ENABLE_AUDIO" == "1" ]]; then
    log "Starting PulseAudio TCP bridge on 127.0.0.1..."
    pulseaudio --kill 2>/dev/null || true
    pulseaudio --start \
        --exit-idle-time=-1 \
        --load="module-native-protocol-tcp auth-ip-acl=127.0.0.1 auth-anonymous=1" \
        || warn "PulseAudio could not start; continuing without sound."
fi

# Start VirGL host server when VirGL is selected
ACTIVE_GPU="$GPU_OVERRIDE"
if [[ -z "$ACTIVE_GPU" ]]; then
    ACTIVE_GPU="$(proot-distro login "$DISTRO_NAME" -- bash -lc 'grep -oP "(?<=TRIXIEDESK_GPU_DRIVER=).*" /etc/trixiedesk/gpu.env 2>/dev/null || echo virgl')"
fi

if [[ "$ACTIVE_GPU" == "virgl" ]]; then
    log "Starting virgl_test_server_android..."
    virgl_test_server_android &
    sleep 1
fi

log "Starting Termux:X11 display ${DISPLAY_NUM}..."
termux-x11 "$DISPLAY_NUM" -ac -extension MIT-SHM &
sleep 2

# Bring Termux:X11 activity to front if available
am start --user 0 -n com.termux.x11/com.termux.x11.MainActivity >/dev/null 2>&1 || true

log "Launching Debian 13 (XFCE Win11) with GPU profile: ${ACTIVE_GPU}..."
proot-distro login "$DISTRO_NAME" --shared-tmp --user "$DESKTOP_USER" -- env \
    DISPLAY="$DISPLAY_NUM" \
    PULSE_SERVER="127.0.0.1" \
    LANG="$LOCALE_CHOICE" \
    LC_ALL="$LOCALE_CHOICE" \
    GDK_DPI_SCALE="1.0" \
    QT_AUTO_SCREEN_SCALE_FACTOR="1" \
    XDG_SESSION_TYPE="x11" \
    bash -lc "
        if [[ -f /etc/trixiedesk/gpu.env ]]; then
            source /etc/trixiedesk/gpu.env
        fi
        # Disable xfwm4 sync glitches inside PRoot
        xfconf-query -c xfwm4 -p /general/vblank_mode -s off >/dev/null 2>&1 || true
        xfconf-query -c xsettings -p /Xft/DPI -s ${RESOLUTION_DPI} >/dev/null 2>&1 || true
        exec dbus-launch --exit-with-session startxfce4
    "
