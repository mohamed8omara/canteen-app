# بناء الكانتين (AL KANTEN) في البيئة دي

مفيش Gradle ولا Android Studio هنا. البناء على طول: aapt2 -> javac -> d8 -> zipalign -> apksigner.

## المتطلبات (موجودة في /workspace)
- JDK 17: `/workspace/jdk` (مالوش javac في النظام، لازم الـJDK ده)
- Android build-tools 34: `/workspace/sdk/34` (aapt2, d8, apksigner, zipalign, lib64/libc++.so)
- Android platform 34: `/workspace/sdk/platforms/android-34/android.jar`
- مفتاح التوقيع: `/workspace/keys/canteen.p12` + `/workspace/keys/canteen.pass2` (alias: canteen)
- توكن جيت هاب: `/workspace/keys/gh.token`

## الأمر
```bash
cd /workspace/app
export JAVA_HOME=/workspace/jdk PATH=/workspace/jdk/bin:$PATH \
       LD_LIBRARY_PATH=/workspace/sdk/34/lib64 ANDROID_SDK_ROOT=/workspace/sdk
KEYSTORE=/workspace/keys/canteen.p12 KEYSTORE_PASS_FILE=/workspace/keys/canteen.pass2 \
KEY_ALIAS=canteen ./build.sh
# الناتج: build/alkanten-<version>-<code>.apk
```

## التطبيق القديم (com.a2.canteen)
```bash
cd /downloads/work/old120   # سورس 1.3.0 (اتجاب من main + تعديل النسخة الاحتياطية)
export JAVA_HOME=/workspace/jdk PATH=/workspace/jdk/bin:$PATH \
       LD_LIBRARY_PATH=/workspace/sdk/34/lib64 ANDROID_SDK_ROOT=/workspace/sdk
KEYSTORE=/workspace/keys/canteen.p12 KEYSTORE_PASS_FILE=/workspace/keys/canteen.pass2 \
KEY_ALIAS=canteen ./build.sh
```
لو المجلد اتمسح: نزّل main من جيت هاب (tarball) وطبّق تعديلات 1.3.0 من برانش `canteen-1.3.0`.

## الرفع
- git remotes متقفلة في البيئة دي، فالرفع عبر GitHub API (git data + releases).
- السكربتات: `scripts/release.py` (النسخة الجديدة) — بيعمل برانش/تاج/ريل ويرفع الـAPK.
- الباكدج مختلف عن القديم، والاتنين نفس مفتاح التوقيع، عشان كده المحدّث بيختار
  الريل اللي فيه ملف اسمه `alkanten-` بس.

## ملاحظات
- مفيش إيموليتور/جهاز هنا (مفيش /dev/kvm)، فالشاشات مش متجربة بصريًا.
- اختبار الحسابات: الملفات في core/ نقيّة (مفيش أندرويد) وتنفع تتحسب بـjavac عادي.
