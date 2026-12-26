# TrixieDesk — تريكسي ديسك

تطبيق أندرويد بواجهة **Material 3 / Material You** لتشغيل نظام **Debian 13 (Trixie)** مع سطح مكتب **XFCE 4.20** بمظهر **Windows 11** بشكل **بدون روت (Rootless PRoot + Termux:X11)**، مع دعم إعداد تعريفات كرت الشاشة **Turnip (Adreno)** و **PanVK (ARM Mali)** و **VirGL** و **LLVMpipe**.

---

## المميزات الأساسية
- **واجهة Material 3 عصرية**: ألوان ديناميكية على Android 12+ (Material You) مع لوحة Fluent Blue احتياطية ووضع داكن/فاتح.
- **دعم العربية (RTL) والإنجليزية (LTR)**: زر تبديل فوري في الشريط العلوي يقلب اتجاه التطبيق بالكامل.
- **نظام Debian 13 (Trixie) بدون روت**: عبر Termux و `proot-distro` مع مستودعات `trixie-backports` لأحدث حزم Mesa وخطوط عربية (`Noto Sans Arabic`).
- **سطح مكتب XFCE 4.20 بمظهر ويندوز 11**:
  - ثيم `Fluent-round` (داكن وفاتح) + أيقونات `Win11`
  - شريط مهام سفلي بالوسط (أو كلاسيكي لليسار) مع قائمة ابدأ عبر Whisker Menu
  - مولّد خلفيات Fluent Bloom بدقة Full HD
  - معاينة حيّة داخل التطبيق قبل التطبيق الفعلي
- **إدارة تعريفات كرت الشاشة مع فحص صريح للجهاز**:
  - **Turnip (Adreno KGSL + Zink)**: يفحص صلاحية `/dev/kgsl-3d0` مع مفاتيح `TU_DEBUG=noconform` و `sysmem`.
  - **PanVK (ARM Mali)**: يثبّت أحدث `mesa-vulkan-drivers` من `trixie-backports` وينبّه بصراحة إذا كان `/dev/dri/renderD*` محجوباً بدون روت.
  - **VirGL (شامل)**: بديل مستقر يعمل على أغلب الأجهزة بدون روت.
  - **LLVMpipe (CPU)**: للتصحيح والتوافق الأقصى.
- **تكامل ذكي مع Termux**: يشغّل السكربتات عبر `RUN_COMMAND`، وإذا لم تُفعّل صلاحية الأوامر الخارجية ينسخ الأمر الدقيق تلقائياً للحافظة.

## المتطلبات على الهاتف (بدون روت)
1. جهاز أندرويد 8.0+ بمعمارية `arm64-v8a`.
2. تثبيت **Termux** و **Termux:X11** (من GitHub أو F-Droid).
3. لتمكين التشغيل المباشر من داخل التطبيق، نفّذ مرة واحدة في Termux:
   ```bash
   echo "allow-external-apps=true" >> ~/.termux/termux.properties && termux-reload-settings
   ```

## هيكل المشروع
```text
TrixieDesk/
├── app/src/main/java/io/trixiedesk/app/
│   ├── core/          # HardwareProbe, PreferencesStore, ScriptAssets, ShellRunner
│   ├── model/         # Domain models & defaults
│   ├── vm/            # MainViewModel (StateFlow)
│   └── ui/
│       ├── theme/     # Material 3 Dynamic Color + RTL/LTR Theme
│       ├── components/# Win11 live preview, metric pills, log console
│       └── screens/   # Home, Drivers, Desktop, Setup, Settings
├── app/src/main/assets/
│   ├── scripts/       # bootstrap_debian13.sh, setup_gpu_driver.sh, install_xfce_win11.sh, launch_desktop.sh, win11_wallpaper_gen.py
│   └── xfce-win11/    # xfce4-panel.xml, xfwm4.xml, xsettings.xml, xfce4-desktop.xml, whisker-win11.rc
└── README.md
```

## البناء عبر Gradle
```bash
cd TrixieDesk
gradle assembleDebug
```
ستجد ملف APK الناتج في:
`app/build/outputs/apk/debug/app-debug.apk`

## ملاحظة تقنية صريحة حول Turnip و PanVK بدون روت
- على أغلب هواتف **Snapdragon (Adreno)**، ملف `/dev/kgsl-3d0` يكون قابلاً للقراءة والكتابة للمستخدم العادي، لذلك يعمل **Turnip** بسلاسة ممتازة بدون روت.
- على هواتف **ARM Mali**، كثير من أنوية أندرويد المغلقة لا تفتح `/dev/dri/renderD*` بدون روت؛ لذلك يتحقق التطبيق من المنفذ فعلياً ويعرض تنبيهاً واضحاً مع خيار **VirGL** الجاهز للعمل فوراً.
