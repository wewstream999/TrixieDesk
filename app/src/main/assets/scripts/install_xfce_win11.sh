#!/data/data/com.termux/files/usr/bin/bash
# TrixieDesk — Installs XFCE 4.20 on Debian 13 (Trixie) and applies the Windows 11 Fluent look.

set -euo pipefail

DISTRO_NAME="${TRIXIEDESK_DISTRO:-debian-trixie}"
DESKTOP_USER="${TRIXIEDESK_USER:-trixie}"
THEME_MODE="${TRIXIEDESK_THEME_MODE:-dark}"      # dark | light
TASKBAR_ALIGN="${TRIXIEDESK_TASKBAR_ALIGN:-center}" # center | left
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
WIN11_ASSETS_DIR="${SCRIPT_DIR}/../xfce-win11"

log() { printf "\033[1;34m[Win11-XFCE]\033[0m %s\n" "$*"; }

log "Installing XFCE 4.20 desktop & Windows 11 panel utilities..."
proot-distro login "$DISTRO_NAME" -- env DEBIAN_FRONTEND=noninteractive bash -lc "
    set -euo pipefail
    apt-get update
    apt-get install -y --no-install-recommends \
        xfce4 \
        xfce4-goodies \
        xfce4-whiskermenu-plugin \
        xfce4-pulseaudio-plugin \
        xfce4-notifyd \
        xfce4-screenshooter \
        thunar-archive-plugin \
        file-roller \
        gvfs \
        pulseaudio \
        pavucontrol \
        mousepad \
        ristretto \
        chromium \
        gtk2-engines-murrine \
        gtk2-engines-pixbuf \
        sassc \
        libglib2.0-dev-bin \
        imagemagick \
        python3-pil \
        xdg-utils \
        xdg-user-dirs
"

log "Installing Fluent GTK theme (Windows 11 style) & Win11 icon theme..."
proot-distro login "$DISTRO_NAME" -- bash -lc "
    set -euo pipefail
    mkdir -p /tmp/trixiedesk-themes /usr/share/themes /usr/share/icons

    # Fluent GTK theme by vinceliuice (rounded Windows 11-inspired aesthetics)
    if [[ ! -d /usr/share/themes/Fluent-round-Dark ]]; then
        rm -rf /tmp/trixiedesk-themes/Fluent-gtk-theme
        git clone --depth=1 https://github.com/vinceliuice/Fluent-gtk-theme.git /tmp/trixiedesk-themes/Fluent-gtk-theme
        /tmp/trixiedesk-themes/Fluent-gtk-theme/install.sh -d /usr/share/themes -t default -c dark --tweaks round noborder
        /tmp/trixiedesk-themes/Fluent-gtk-theme/install.sh -d /usr/share/themes -t default -c light --tweaks round noborder
    fi

    # Win11 icon theme by yeyushengfan258
    if [[ ! -d /usr/share/icons/Win11 ]]; then
        rm -rf /tmp/trixiedesk-themes/Win11-icon-theme
        git clone --depth=1 https://github.com/yeyushengfan258/Win11-icon-theme.git /tmp/trixiedesk-themes/Win11-icon-theme
        /tmp/trixiedesk-themes/Win11-icon-theme/install.sh -d /usr/share/icons
    fi

    rm -rf /tmp/trixiedesk-themes
"

log "Generating Windows 11-inspired Fluent Bloom wallpapers (dark & light)..."
if [[ -f "${SCRIPT_DIR}/win11_wallpaper_gen.py" ]]; then
    proot-distro login "$DISTRO_NAME" -- bash -lc "mkdir -p /usr/share/backgrounds/trixiedesk"
    cat "${SCRIPT_DIR}/win11_wallpaper_gen.py" | proot-distro login "$DISTRO_NAME" -- python3 -
fi

log "Applying XFCE Windows 11 layout (theme=$THEME_MODE, taskbar=$TASKBAR_ALIGN)..."
GTK_THEME="Fluent-round-Dark"
ICON_THEME="Win11-dark"
WALLPAPER="/usr/share/backgrounds/trixiedesk/win11-bloom-dark.png"
if [[ "$THEME_MODE" == "light" ]]; then
    GTK_THEME="Fluent-round-Light"
    ICON_THEME="Win11"
    WALLPAPER="/usr/share/backgrounds/trixiedesk/win11-bloom-light.png"
fi

proot-distro login "$DISTRO_NAME" -- bash -lc "
    set -euo pipefail
    USER_HOME=/home/${DESKTOP_USER}
    mkdir -p \$USER_HOME/.config/xfce4/xfconf/xfce-perchannel-xml \$USER_HOME/.config/xfce4/panel
    chown -R ${DESKTOP_USER}:${DESKTOP_USER} \$USER_HOME/.config
"

if [[ -d "$WIN11_ASSETS_DIR" ]]; then
    for xml in xfce4-panel.xml xfwm4.xml xsettings.xml xfce4-desktop.xml; do
        if [[ -f "${WIN11_ASSETS_DIR}/${xml}" ]]; then
            sed -e "s|__GTK_THEME__|${GTK_THEME}|g" \
                -e "s|__ICON_THEME__|${ICON_THEME}|g" \
                -e "s|__WALLPAPER__|${WALLPAPER}|g" \
                "${WIN11_ASSETS_DIR}/${xml}" | \
            proot-distro login "$DISTRO_NAME" -- bash -lc \
                "cat > /home/${DESKTOP_USER}/.config/xfce4/xfconf/xfce-perchannel-xml/${xml}"
        fi
    done
    if [[ -f "${WIN11_ASSETS_DIR}/whisker-win11.rc" ]]; then
        cat "${WIN11_ASSETS_DIR}/whisker-win11.rc" | \
        proot-distro login "$DISTRO_NAME" -- bash -lc \
            "cat > /home/${DESKTOP_USER}/.config/xfce4/panel/whiskermenu-1.rc"
    fi
fi

# Adjust taskbar spacer expansion when user prefers classic left alignment
if [[ "$TASKBAR_ALIGN" == "left" ]]; then
    proot-distro login "$DISTRO_NAME" -- bash -lc "
        sed -i 's/name=\"expand\" type=\"bool\" value=\"true\"/name=\"expand\" type=\"bool\" value=\"false\"/' \
            /home/${DESKTOP_USER}/.config/xfce4/xfconf/xfce-perchannel-xml/xfce4-panel.xml || true
    "
fi

proot-distro login "$DISTRO_NAME" -- bash -lc "
    chown -R ${DESKTOP_USER}:${DESKTOP_USER} /home/${DESKTOP_USER}/.config
    # Arabic fontconfig hint for crisp Noto Sans Arabic rendering
    mkdir -p /home/${DESKTOP_USER}/.config/fontconfig
    cat > /home/${DESKTOP_USER}/.config/fontconfig/fonts.conf <<'FEOF'
<?xml version=\"1.0\"?>
<!DOCTYPE fontconfig SYSTEM \"urn:fontconfig:fonts.dtd\">
<fontconfig>
  <alias>
    <family>sans-serif</family>
    <prefer>
      <family>Noto Sans</family>
      <family>Noto Sans Arabic</family>
      <family>DejaVu Sans</family>
    </prefer>
  </alias>
</fontconfig>
FEOF
    chown -R ${DESKTOP_USER}:${DESKTOP_USER} /home/${DESKTOP_USER}/.config/fontconfig
"

log "Windows 11-styled XFCE 4.20 setup finished!"
