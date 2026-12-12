#!/usr/bin/env bash
# Usado pelo workflow "Testar telas": abre cada tela em 720p, salva uma captura e
# falha se o app fechar sozinho em algum momento.
set -euo pipefail

PKG=io.github.natansiqueiraa.tvboxmxq
OUT=capturas
mkdir -p "$OUT"
# O registro vai junto com as capturas, para dar para ver onde parou.
exec > >(tee "$OUT/execucao.txt") 2>&1
set -x

adb root
adb wait-for-device
# Mesma tela da MXQ com Allwinner H3: 1280x720 com 134 dpi.
adb shell settings put global hide_error_dialogs 1
adb shell wm size
adb shell wm density 134
sleep 8
adb install -r -g app/build/outputs/apk/release/app-release.apk
adb logcat -c || true

capture() {
  sleep 4
  adb exec-out screencap -p > "$OUT/$1.png"
}

open_screen() {
  # Sem "-W": ele pode esperar para sempre quando a tela já estava aberta.
  adb shell am start -n "$PKG/$PKG.$1"
  capture "$2"
}

open_screen home.HomeActivity 1-home
adb shell input keyevent KEYCODE_DPAD_RIGHT
capture 1-home-foco
open_screen apps.AllAppsActivity 2-todos-os-apps
adb shell input keyevent KEYCODE_DPAD_RIGHT
adb shell input keyevent KEYCODE_MENU
capture 2-menu-do-app
adb shell input keyevent KEYCODE_BACK
open_screen settings.SettingsActivity 3-ajustes
open_screen settings.OptimizeActivity 4-melhorar-a-box
open_screen settings.DeviceInfoActivity 5-sobre-esta-box

# A captura da home serve de foto para testar o wallpaper próprio.
adb push "$OUT/1-home.png" /sdcard/Pictures/minha-foto.png
open_screen wallpaper.WallpaperActivity 6-wallpaper
# A foto é o sexto item: segunda linha, segunda coluna.
adb shell input keyevent KEYCODE_DPAD_DOWN
adb shell input keyevent KEYCODE_DPAD_RIGHT
adb shell input keyevent KEYCODE_ENTER
sleep 5
open_screen home.HomeActivity 6-wallpaper-aplicado

# Modo forte: com ele ligado, abrir o launcher de fábrica deve trazer a MXQ Home de volta.
FACTORY=$(adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tr -d '\r' | tail -n 1 || true)
echo "Tela inicial atual: $FACTORY"
adb shell settings put secure enabled_accessibility_services "$PKG/$PKG.guard.HomeGuardService"
adb shell settings put secure accessibility_enabled 1
sleep 4
adb shell monkey -p com.google.android.apps.nexuslauncher -c android.intent.category.HOME 1 || true
sleep 1
adb shell monkey -p com.android.launcher3 -c android.intent.category.HOME 1 || true
capture 7-modo-forte
adb shell dumpsys activity activities | grep -m1 -E 'mFocusedActivity|mResumedActivity' | tee "$OUT/modo-forte.txt"

# Limite de processos zerado, como a MXQ faz ao ligar. O código 51 vale para o Android 7.0.
adb shell service call activity 51 i32 0
adb shell am force-stop "$PKG"
open_screen home.HomeActivity 8-home-limite-zerado
open_screen settings.OptimizeActivity 8-melhorar-limite-zerado

# Relógio em 1970, como a MXQ liga. Depois ele volta sozinho, sem reabrir a tela.
adb shell settings put global auto_time 0
adb shell date -u 010100021970
open_screen home.HomeActivity 9-home-sem-hora
adb shell date -u "$(date -u +%m%d%H%M%Y.%S)"
capture 9-home-hora-certa

adb shell dumpsys meminfo "$PKG" > "$OUT/memoria.txt"
adb logcat -d > "$OUT/logcat.txt"
if grep -A 12 'FATAL EXCEPTION' "$OUT/logcat.txt" | grep "$PKG"; then
  echo "O app fechou sozinho. Veja logcat.txt no branch capturas."
  exit 1
fi
grep -q "$PKG" "$OUT/modo-forte.txt" || { echo "O modo forte não trouxe a home de volta."; exit 1; }
