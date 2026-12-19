# Notein – ملاحظاتي (v1.1.0)

تطبيق ملاحظات أصلي لنظام Android مبني بالكامل باستخدام **Kotlin + Jetpack Compose (Material 3)**، بدون أي HTML/CSS/JS أو WebView في واجهة التطبيق.

A fully native Android notes app built with **Kotlin, Jetpack Compose (Material 3), Room, DataStore, Android Keystore, BiometricPrompt, WorkManager and Storage Access Framework**.

- **اسم الحزمة (Application ID):** `com.notein.notes`
- **الإصدار:** `1.1.0` (versionCode 3)
- **minSdk 26 (Android 8.0)** — **targetSdk / compileSdk 35**

---

## التحميل | Download

- **أحدث نسخة Release (APK):**  
  https://github.com/hhskmak551-ai/mayapk/releases/latest/download/app-release.apk
- **أحدث نسخة Debug (APK):**  
  https://github.com/hhskmak551-ai/mayapk/releases/latest/download/app-debug.apk
- **صفحة الإصدارات:**  
  https://github.com/hhskmak551-ai/mayapk/releases

> نسخة Release الحالية موقّعة بمفتاح debug للتجربة والتوزيع المباشر. للنشر على Google Play أنشئ keystore خاصاً بك وعدّل `signingConfig` في `app/build.gradle.kts`.

---

## المزايا | Features

- **واجهة فاخرة داكنة/فاتحة** مع لون حدود وتوهج قابل للتخصيص فوراً (ذهبي، أزرق، بنفسجي، سماوي، أخضر، أحمر، وردي، برتقالي، أبيض، أو لون مخصص) وتُحفظ في DataStore.
- **شاشة بداية متحركة** ثم شاشة الملاحظات مع تبويبات (الكل / المفضلة / المهمة / المؤرشفة)، بطاقات ملاحظات نصية فقط بدون صور، زر إضافة عائم، وحالة فارغة.
- **ترتيب سريع من الشاشة الرئيسية** (آخر تعديل / تاريخ الإنشاء / أبجدي) ويُحفظ كترتيب افتراضي.
- **محرر ملاحظات بسيط بملء الشاشة**: رجوع، عنوان، زر حفظ، فاصل متوهج سميك، ومساحة كتابة كبيرة — بدون كاميرا/صور/صوت/تسجيل/تنسيق/مرفقات.
- **عرض الملاحظة** مع قائمة إجراءات: تعديل، مشاركة، قفل، مفضلة، مهمة، أرشفة، **إنشاء نسخة من الملاحظة**، حذف، نسخ، تصدير.
- **إحصائيات القراءة** داخل عرض الملاحظة: عدد الكلمات، عدد الأحرف، ووقت القراءة التقديري.
- **سلة محذوفات** مع استعادة/حذف نهائي/تأكيد/تنظيف تلقائي (أبداً، 7 أيام، 30 يوماً) عبر WorkManager.
- **الأرشيف والمفضلة والمهام** (أولويات، تواريخ استحقاق، تذكيرات عبر WorkManager وإشعارات، إحصائيات إنجاز).
- **بحث شامل** لا يكشف محتوى الملاحظات المقفلة إطلاقاً.
- **أمان**: إنشاء/تأكيد/تغيير رمز PIN مع التحقق من الرمز القديم، قفل لكل ملاحظة، فتح بالبصمة، قفل تلقائي للجلسة، قفل التطبيق بالكامل، وتشفير محتوى الملاحظات المقفلة بـ AES-GCM عبر Android Keystore، وتخزين الرمز كبصمة PBKDF2 مع Salt عشوائي.
- **نسخ احتياطي واستعادة** بصيغتي JSON و ZIP عبر منتقي الملفات الرسمي (SAF) مع التحقق من صحة الملف، وضعي الدمج أو الاستبدال، ونسخة أمان تلقائية قبل الاستبدال.
- **استيراد وتصدير** JSON / TXT / PDF / HTML مع معالجة التكرارات، وتصدير ملاحظات مختارة.
- **شاشة الألوان المخصصة** مع معاينة حية وزر تطبيق التغيير.
- **الإعدادات** الكاملة (المظهر، الحدود والتوهج، شدة التوهج، نمط البطاقة، استدارة الحواف، حجم الخط، الحفظ التلقائي، الترتيب، معاينة النص، سلوك فتح الملاحظة، الأمان، النسخ الاحتياطي، الاستيراد/التصدير، السلة، اللغة عربي/إنجليزي).
- **شريط تنقل سفلي** بخمسة تبويبات متحركة.
- **شاشة حول التطبيق** تقرأ معلومات المطور من ملف مركزي واحد: `app/src/main/java/com/notein/notes/config/DeveloperConfig.kt`.

## Developer configuration | إعدادات المطور

كل روابط ومعلومات المطور مركزية في:

```
app/src/main/java/com/notein/notes/config/DeveloperConfig.kt
```

الروابط فارغة افتراضياً عن قصد (لا توجد روابط وهمية). عيّن:
`DEVELOPER_WEBSITE_URL`, `DEVELOPER_PAGE_URL`, `SUPPORT_CONTACT`, `PRIVACY_POLICY_URL`, `PLAY_STORE_URL`
قبل النشر، وسيتم فتحها من شاشة "حول التطبيق".

## البناء على GitHub | Build APK on GitHub (بدون جهاز)

المستودع يحتوي سير عمل جاهز: `.github/workflows/build.yml`

1. افتح المستودع: https://github.com/hhskmak551-ai/mayapk
2. اذهب إلى تبويب **Actions**.
3. اختر **Build Notein APK** من القائمة اليسرى.
4. اضغط **Run workflow** ثم **Run workflow** (يعمل أيضاً تلقائياً عند كل Push إلى `main`).
5. بعد انتهاء المهمة (حوالي 10 دقائق) سينتج:
   - **GitHub Release** جديد يحتوي `app-release.apk` و `app-debug.apk`.
   - **Artifacts** باسم `notein-release-apk` و `notein-debug-apk`.

لتغيير الإصدار: عدّل `versionName` و `versionCode` في `app/build.gradle.kts`، وسير العمل يقرأ الإصدار تلقائياً ويسمّي الـ Release والتاغ بناءً عليه.

## البناء المحلي | Local build

المتطلبات: JDK 17، Android SDK Platform 35، Build Tools 35.0.0.

```bash
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # app/build/outputs/apk/release/app-release.apk
```

أو افتح المشروع مباشرة في Android Studio (Ladybug أو أحدث) واضغط Run.

## Project structure | هيكل المشروع

```
app/src/main/java/com/notein/notes/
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

## Changelog | سجل التغييرات

### v1.1.0
- تغيير اسم الحزمة إلى `com.notein.notes`.
- إضافة ميزة **إنشاء نسخة من الملاحظة** (تحافظ على القفل والتشفير إن كانت مقفلة).
- إضافة **إحصائيات القراءة** في شاشة عرض الملاحظة (الكلمات، الأحرف، وقت القراءة).
- إضافة **قائمة ترتيب سريعة** في الشاشة الرئيسية تُحدّث الترتيب الافتراضي.
- تحسين سير عمل GitHub Actions: قراءة رقم الإصدار تلقائياً وتسمية الـ Release والتاغ بناءً عليه.
