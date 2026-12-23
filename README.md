# MAHDI-AGENT

وكيل مهدي.

## المكونات

- `mahdi/` — تطبيق Android الرئيسي.
- `mahdi-pc/` — امتداد سطح المكتب.
- `mahdi-plugins/` — الإضافات.
- `mahdi-mini-apps/` — التطبيقات المصغرة.
- `mahdi-languages/` — packs اللغات.
- `mahdi-browser-extension/` — امتداد المتصفح.
- `mahdi-termux-api/` و`mahdi-termux-x11/` — المكونات المساعدة.

## بناء تطبيق Android

من جذر هذا المستودع:

```bash
git submodule update --init --depth 1 mahdi/termux-am mahdi/termux-terminal-emulator
cd mahdi
./gradlew assembleDebug -PappId=ai.mahdi12 -PappName=MAHDI
```

يُنشئ Gradle ملف APK في `app/build/outputs/apk/debug/`.

`ai.mahdi12` مستخدم لأن إعادة توطين مسارات Termux تشترط معرّف حزمة من 10 أحرف بالضبط.

## ملاحظات

- نصوص الترخيص والروابط الخارجية وملفات Community المملوكة للغير محفوظة كما هي.
- لأجل التوافق، بقيت معرّفات `owner/repo` وتنسيقات اللغات والإضافات وأصول إصدارات Termux الخارجية كما هي.
- حزم Mini Apps الموقّعة و`dist/` والفهرس المولّد الخاص بها لم تُعد توقيعها؛ يلزم مفتاح مطور MAHDI لإعادة النشر.
