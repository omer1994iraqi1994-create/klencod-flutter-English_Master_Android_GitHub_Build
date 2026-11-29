# English Master — بناء APK عبر GitHub من الهاتف

## ملاحظة مهمة
هذا مشروع Android أصلي (Kotlin + Jetpack Compose)، وليس ملف APK جاهزاً. لا تغيّر امتداد ZIP إلى APK.

## رفع المشروع إلى GitHub
1. أنشئ مستودعاً جديداً في GitHub باسم `English-Master` واجعله Private إذا رغبت.
2. استخرج محتويات هذا الملف المضغوط على الهاتف.
3. افتح المستودع في المتصفح واختر **Add file → Upload files**.
4. ارفع محتويات المشروع نفسها إلى جذر المستودع، بحيث يظهر `app/` و`gradle/` و`settings.gradle.kts` في الجذر. لا ترفع مجلد `main` كطبقة إضافية.
5. اضغط **Commit changes**.

## بدء البناء
- افتح تبويب **Actions** في المستودع.
- اختر **Build English Master APK**.
- اضغط **Run workflow**، أو انتظر تشغيله تلقائياً بعد رفع الملفات.
- بعد نجاح المهمة، افتح نتيجة التشغيل ثم قسم **Artifacts** ونزّل `English-Master-debug-APK`.
- استخرج ملف APK من ZIP الذي نزّلته، ثم افتحه على هاتفك واضغط تثبيت.

## إعداد Firebase
الأرشيف الأصلي لا يحتوي على `app/google-services.json`. لذلك قد ينجح بناء APK، لكن خدمات Firebase مثل تسجيل الدخول والمدرس الذكي/Firestore قد لا تعمل حتى تضيف ملف إعداد Firebase الصحيح.
إذا كان لديك الملف من مشروع Firebase المرتبط، خزّن محتواه بصيغة Base64 في GitHub Actions Secret باسم `GOOGLE_SERVICES_JSON_BASE64`. لا تضع مفاتيح أو ملفات أسرار في مستودع عام.

## مكونات غير موجودة في الأرشيف الأصلي
لا يحتوي الأرشيف على `gradlew` أو `gradle-wrapper.jar` أو `google-services.json`. سير العمل يستخدم Gradle مثبتاً على بيئة GitHub، لذلك لا يحتاج إلى ملفات Gradle Wrapper.

## التثبيت
ملف `app-debug.apk` مخصص للتجربة والتثبيت المباشر. اسمح لمتصفحك/مدير الملفات بتثبيت التطبيقات من هذا المصدر عند مطالبة Android بذلك. لا تحذف النسخة القديمة قبل التأكد من نجاح التثبيت.
