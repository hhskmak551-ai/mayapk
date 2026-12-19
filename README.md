# Notein – ملاحظاتي

تطبيق ملاحظات أصلي لنظام Android مبني بالكامل باستخدام **Kotlin + Jetpack Compose (Material 3)**، بدون أي HTML/CSS/JS أو WebView في واجهة التطبيق.

A fully native Android notes app built with **Kotlin, Jetpack Compose (Material 3), Room, DataStore, Android Keystore, BiometricPrompt, WorkManager and Storage Access Framework**.

---

## المزايا | Features

- **واجهة فاخرة داكنة/فاتحة** مع لون حدود وتوهج قابل للتخصيص فوراً (ذهبي، أزرق، بنفسجي، سماوي، أخضر، أحمر، وردي، برتقالي، أبيض، أو لون مخصص) وتُحفظ في DataStore.
- **شاشة بداية متحركة** ثم شاشة الملاحظات مع تبويبات (الكل / المفضلة / المهمة / المؤرشفة)، بطاقات ملاحظات نصية فقط بدون صور، زر إضافة عائم، وحالة فارغة.
- **محرر ملاحظات بسيط بملء الشاشة**: رجوع، عنوان، زر حفظ، فاصل متوهج سميك، ومساحة كتابة كبيرة — بدون كاميرا/صور/صوت/تسجيل/تنسيق/مرفقات.
- **عرض الملاحظة** مع قائمة إجراءات: تعديل، مشاركة، قفل، مفضلة، مهمة، أرشفة، حذف، نسخ، تصدير.
- **سلة محذوفات** مع استعادة/حذف نهائي/تأكيد/تنظيف تلقائي (أبداً، 7 أيام، 30 يوماً) عبر WorkManager.
- **الأرشيف والمفضلة والمهام** (أولويات، تواريخ استحقاق، تذكيرات عبر WorkManager وإشعارات، إحصائيات إنجاز).
- **بحث شامل** لا يكشف محتوى الملاحظات المقفلة إطلاقاً.
- **أمان**: إنشاء/تأكيد/تغيير رمز PIN مع التحقق من الرمز القديم، قفل لكل ملاحظة، فتح بالبصمة، قفل تلقائي للجلسة، قفل التطبيق بالكامل، وتشفير محتوى الملاحظات المقفلة بـ AES-GCM عبر Android Keystore، وتخزين الرمز كبصمة PBKDF2 مع Salt عشوائي.
- **نسخ احتياطي واستعادة** بصيغتي JSON و ZIP عبر منتقي الملفات الرسمي (SAF) مع التحقق من صحة الملف، وضعي الدمج أو الاستبدال، ونسخة أمان تلقائية قبل الاستبدال.
- **استيراد وتصدير** JSON / TXT / PDF / HTML مع معالجة التكرارات، وتصدير ملاحظات مختارة.
- **شاشة الألوان المخصصة** مع معاينة حية وزر تطبيق التغيير.
- **الإعدادات** الكاملة (المظهر، الحدود والتوهج، شدة التوهج، نمط البطاقة، استدارة الحواف، حجم الخط، الحفظ التلقائي، الترتيب، معاينة النص، سلوك فتح الملاحظة، الأمان، النسخ الاحتياطي، الاستيراد/التصدير، السلة، اللغة عربي/إنجليزي).
- **شريط تنقل سفلي** بخمسة تبويبات متحركة.
- **شاشة حول التطبيق** تقرأ معلومات المطور من ملف مركزي واحد: `app/src/main/java/com/notein/app/config/DeveloperConfig.kt`.
- **minSdk 26 (Android 8.0)** و **targetSdk / compileSdk 35**.

## Developer configuration | إعدادات المطور

كل روابط ومعلومات المطور مركزية في:

```
app/src/main/java/com/notein/app/config/DeveloperConfig.kt
```

الروابط فارغة افتراضياً عن قصد (لا توجد روابط وهمية). عيّن:
`DEVELOPER_WEBSITE_URL`, `DEVELOPER_PAGE_URL`, `SUPPORT_CONTACT`, `PRIVACY_POLICY_URL`, `PLAY_STORE_URL`
قبل النشر، وسيتم فتحها من شاشة "حول التطبيق".

## Build | البناء

المتطلبات: JDK 17، Android SDK Platform 35، Build Tools 35.0.0.

```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # app/build/outputs/apk/release/app-release.apk (موقّع بمفتاح debug)
```

أو افتح المشروع مباشرة في Android Studio (Giraffe/Ladybug أو أحدث) واضغط Run.

> ملاحظة: نسخة release في هذا المستودع موقّعة بمفتاح debug للتجربة والتوزيع المباشر. للنشر على Google Play أنشئ keystore خاصاً بك وعدّل `signingConfig` في `app/build.gradle.kts`.

## CI & Downloads | التكامل المستمر والتنزيل

- المستودع: https://github.com/hhskmak551-ai/mayapk
- سير العمل `.github/workflows/build.yml` يبني نسختي Debug و Release تلقائياً عند كل دفعة إلى `main`، ويرفعهما كـ Artifacts وينشئ GitHub Release يتضمن ملفي APK.
- صفحة الإصدارات (روابط APK): https://github.com/hhskmak551-ai/mayapk/releases

> المستودع خاص (Private) حالياً؛ روابط الإصدارات تعمل لحساب المالك `hhskmak551-ai` (أو أي شخص يملك صلاحية الوصول). لجعل التطبيق متاحاً للجميع اجعل المستودع عاماً من Settings.

## Project structure | هيكل المشروع

```
app/src/main/java/com/notein/app/
├── MainActivity.kt / NoteinApplication.kt
├── config/DeveloperConfig.kt
├── data/
│   ├── local/        Room database, DAOs
│   ├── model/        Entities (Note, Task, Category)
│   ├── preferences/  DataStore settings
│   ├── repository/   NoteinRepository
│   └── backup/       BackupManager (JSON/ZIP), ImportExportManager (JSON/TXT/PDF/HTML)
├── security/         CryptoManager (Keystore AES-GCM), BiometricHelper
├── work/             TaskReminderWorker, TrashCleanupWorker
└── ui/
    ├── MainViewModel.kt, NoteinApp.kt
    ├── components/   Glowing UI components, NoteCard
    ├── screens/      Splash, Home, Editor, View, Search, Archive, Favorites,
    │                 Tasks, Trash, Settings, ColorSelection, Backup, About
    └── theme/        ThemeEngine, Strings (AR/EN)
```
