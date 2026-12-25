# حسابات الكانتين

تطبيق أندرويد بسيط لحسابات الكانتين: أصناف بأسعارها، تسجيل البيعة بضغطة، مصروفات، وشاشة يوم وتقارير بفترة.

## المميزات

- **أصناف بأسعارها:** تضيف الصنف وسعره، وتعدّل السعر في أي وقت. الصنف اللي بتشيله بيختفي من البيع بس مبيعاته القديمة بتفضل في التقارير.
- **بيعة بضغطة واحدة:** دوس على علامة + جنب الصنف فيتسجل واحد، أو دوس على الصنف نفسه تحدّد الكمية والبرنامج يحسب الإجمالي.
- **مصروفات:** المبلغ وملاحظة اختيارية.
- **شاشة النهارده:** دخل اليوم، مصروف اليوم، والصافي، وكل عمليات اليوم (اضغط مطوّل على أي عملية لحذفها).
- **تقرير بفترة:** من تاريخ لتاريخ، وفلترة بصنف واحد، مع تفصيل كل صنف (الكمية والإجمالي).
- **عربي بالكامل:** واجهة من اليمين للشمال وأرقام عربي-هندي.
- **تحديث داخلي تلقائي** من صفحة الإصدارات على GitHub، مع سجل التغييرات.

## التشغيل والبناء

التطبيق مكتوب بلغة Java على واجهات أندرويد الرسمية فقط (بدون مكتبات خارجية)، فمفيش أي اعتماديات.

البناء بدون Gradle باستخدام أدوات الـSDK مباشرة:

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_SDK_ROOT=/path/to/android-sdk      # build-tools 34.0.0 + platforms/android-34
export KEYSTORE=/path/to/canteen.p12 KEY_ALIAS=canteen KEYSTORE_PASS_FILE=/path/to/pass.txt
./build.sh
```

الناتج: `build/canteen-<version>-<versionCode>.apk` موقّع وجاهز للتثبيت.

الاختبارات (منطق الحساب والتواريخ والإصدارات، بدون جهاز):

```bash
JUNIT_JAR=/path/to/junit-platform-console-standalone.jar ./scripts/test.sh
```

النسخة في مكان واحد: `app/src/main/java/com/a2/canteen/BuildInfo.java` (`VERSION_NAME` و`VERSION_CODE`)، والـbuild بيقرأها من هناك.

## هيكل المشروع

```
app/src/main/java/com/a2/canteen/
  core/      منطق خالص قابل للاختبار: الفلوس، الأرقام العربي، التواريخ، التقرير، الإصدارات
  data/      قاعدة بيانات SQLite
  ui/        الشاشات
app/src/test/java/   اختبارات JUnit للمنطق
```

## الترخيص

MIT — شوف LICENSE.

---

# Canteen Accounts | حسابات الكانتين

A small Android app for canteen bookkeeping: priced items, one-tap sales, expenses, a daily screen and date-range reports. Arabic UI, RTL, Arabic-Indic digits, built with the plain Android framework (no third-party libraries).

Build with `./build.sh` (aapt2 -> javac -> d8 -> zipalign -> apksigner) and run the logic tests with `./scripts/test.sh`. Licensed under MIT.
