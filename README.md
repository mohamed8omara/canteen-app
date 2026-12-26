# حسابات الكانتين

تطبيق أندرويد لحسابات الكانتين: أصناف بتكلفة وربح وسعر بيع، بيع كاش وعلى الزبون،
دفعات، مصروفات، بونات، وفواتير شراء بصورها، وتقارير بدورة.

## المميزات

- **الأصناف:** الصنف بسعر الشراء + الربح لكل قطعة، وسعر البيع بيتحسب لوحده.
  تغيير السعر بيتحدّث في كل حتة، والصنف اللي بتشيله بيختفي من البيع بس مبيعاته
  القديمة بتفضل في التقارير.
- **مفيش أصناف مكررة:** وانت بتكتب اسم الصنف بتظهر قايمة منسدلة بالأصناف
  الموجودة اللي اسمها قريب من اللي كتبته؛ لو دوست على واحد منهم بيتعدّل هو
  نفسه مش بيتعمل صنف جديد. وكمان البرنامج بيرفض يحفظ صنفين بنفس الاسم مهما
  كتبته بأي طريقة («شاى» و«شاي» و«الشاي» اسم واحد).
- **البيعة:** تختار الزبون (أو كاش)، تدوس على الصنف يزيد في السلة، الإجمالي
  بيتحسب لوحده، والسعر والعدد بيتسجلوا على حساب الزبون بتاريخهم ووقتهم.
- **الدفعات:** أي دفعة بتتخصم أوتوماتيك من اللي على الزبون، والزيادة تفضل رصيد له.
- **الموردين وفواتير الشراء:** فاتورة بمورد وبنود (عدد + شراء + ربح = بيع)،
  وصورة لكل فاتورة من الكاميرا أو المعرض، و«فاتورة شراء» بتحدّث سعر الصنف ومخزونه.
- **البونات:** سحب نقدي من الدرج بغرض وشخص وصورة.
- **المصروفات:** المبلغ وملاحظة اختيارية.
- **شاشة النهارده:** الدرج (داخل − خارج)، اللي على الزباين، مبيعات وأرباح الدورة،
  وآخر الحركات، وقسم «قربت تخلص».
- **التقارير:** بفترة تختارها، وفلترة بصنف، مع تفصيل كل صنف (الكمية والإجمالي).
- **عربي بالكامل:** واجهة من اليمين للشمال وأرقام عربي-هندي.
- **تحديث داخلي تلقائي** من صفحة الإصدارات على GitHub، مع سجل التغييرات.

## التشغيل والبناء

التطبيق مكتوب بلغة Java على واجهات أندرويد الرسمية فقط (بدون مكتبات خارجية).

البناء بدون Gradle باستخدام أدوات الـSDK مباشرة:

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_SDK_ROOT=/path/to/android-sdk      # build-tools 34.0.0 + platforms/android-34
export KEYSTORE=/path/to/canteen.p12 KEY_ALIAS=canteen KEYSTORE_PASS_FILE=/path/to/pass.txt
./build.sh
```

الناتج: `build/canteen-<version>-<versionCode>.apk` موقّع وجاهز للتثبيت.
وفيه كمان `scripts/compile.sh` (من غير توقيع) و`scripts/sign.sh` (توقيع + التأكد من
الشهادة) و`scripts/test.sh` (اختبارات المنطق).

الاختبارات (منطق الحساب والتواريخ والإصدارات، بدون جهاز):

```bash
JUNIT_JAR=/path/to/junit-platform-console-standalone.jar ./scripts/test.sh
```

النسخة في مكان واحد: `app/src/main/java/com/a2/canteen/BuildInfo.java`
(`VERSION_NAME` و`VERSION_CODE`)، والـbuild بيقرأها من هناك.

## هيكل المشروع

```
app/src/main/java/com/a2/canteen/
  core/      منطق خالص قابل للاختبار: الفلوس، الأرقام العربي، التواريخ، الدورة، الحسابات، الإصدارات
  data/      قاعدة بيانات SQLite والصور
  ui/        الشاشات والحوارات
  updater/   التحديث الداخلي
app/src/test/java/   اختبارات JUnit للمنطق
```

## الترخيص

MIT — شوف LICENSE.

---

# Canteen Accounts | حسابات الكانتين

An Android app for canteen bookkeeping: items with cost, margin and sale price;
cash and on-account sales; payments; expenses; cash vouchers; purchase invoices
with photos; and cycle reports. Arabic UI, RTL, Arabic-Indic digits, built with
the plain Android framework (no third-party libraries).

Build with `./build.sh` (aapt2 -> javac -> d8 -> zipalign -> apksigner) and run
the logic tests with `./scripts/test.sh`. Licensed under MIT.
