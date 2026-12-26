# عدّة المحاسب · Android Accountant Toolkit

![Preview illustration](preview.svg)

> **رسم توضيحي (Illustration) — ليست لقطة شاشة.** لقطات الشاشة الحقيقية تُضاف بعد بناء التطبيق وتشغيله على جهاز/محاكي.
> *The image above is an illustration, not a screenshot. Real screenshots will be added after building and running the app.*

تطبيق أندرويد عربي (RTL) يعمل **بدون إنترنت تماماً**: ست حاسبات محاسبية عملية + قائمة متابعة لنهاية الشهر، ببيانات تجريبية **SAMPLE** فقط. مصمَّم من منظور محاسب يشتغل فعلياً في التقارير المالية والمطابقات، ومبني بمساعدة الذكاء الاصطناعي — مشروع تعليمي وعرض أعمال، وليس منتجاً تجارياً.

*An Arabic-first (RTL), fully offline Android toolkit: six practical accounting calculators plus a month-end follow-up checklist, with fictional SAMPLE data only. Accountant-designed and AI-assisted — a learning/portfolio project, not a commercial product.*

**Ahmed Ezzat Ahmed** · Accountant · Cairo & Remote · [GitHub](https://github.com/ahmedezzat72) · [Portfolio](https://ahmedezzat72.github.io/)

---

## الأدوات · Tools

| الأداة | ماذا تفعل |
|---|---|
| **التكلفة الأولية Prime Cost** | تكلفة الخامات + العمالة المباشرة ونسبتهما من المبيعات والمتبقي بعدها |
| **نقطة التعادل Break-even** | هامش المساهمة للوحدة ووحدات/إيراد التعادل، مع تنبيه عند استحالة التعادل |
| **الإهلاك بالقسط الثابت** | القسط السنوي/الشهري وجدول الإهلاك وصافي القيمة الدفترية سنة بسنة |
| **القسط الشهري والتمويل** | قسط ثابت (Annuity) وإجمالي الفائدة وجدول سداد كامل ينتهي برصيد صفر |
| **جرد النقدية بالفئات** | عدّ فئات الجنيه المصري (200 → 0.25) بأزرار +/− ومطابقة المعدود بالدفتري وإظهار الفرق |
| **فحص توازن القيد** | سطور مدين/دائن قابلة للإضافة والحذف، فحص فرق صفر، وتنبيه للسطور ذات الجانبين أو الفارغة |
| **قائمة متابعة نهاية الشهر** | 24 بنداً في 6 أقسام (مبيعات/مصروفات/خزينة/مخزون/رواتب/تقارير) مع نسبة إنجاز وحفظ على الجهاز |

كل أداة فيها: قيم تجريبية جاهزة، شرح للمعادلة بالعربي، وزر إرجاع القيم التجريبية. الإدخال يقبل الأرقام العربية (٠١٢٣) والفاصلة العشرية.

## التصميم · Design

- **الهوية:** «Ledger Emerald» — أخضر زمردي غامق على ورق عاجي دافئ، ثانوي رملي، ولمسة مرجانية للتنبيهات. Material 3 مع وضع ليلي.
- **متجاوب:** هاتف = شبكة أدوات ثم شاشة كاملة لكل أداة مع رجوع؛ تابلت/عرضي (≥840dp) = قائمة أدوات ثابتة بجانب التفاصيل (list/detail). أهداف لمس ≥52dp، بدون قصّ أو تداخل نصوص.
- **خصوصية:** لا صلاحية إنترنت أصلاً في الـManifest، لا حسابات ولا تتبّع؛ حالة القائمة محفوظة على الجهاز فقط (SharedPreferences).

## البنية · Project structure

```
android-accountant-toolkit/
├── settings.gradle.kts · build.gradle.kts · gradle.properties
├── preview.svg                  # رسم توضيحي — ليست لقطة شاشة
└── app/
    ├── build.gradle.kts         # Compose BOM 2024.09, minSdk 24, target/compile 34
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml        # RTL, بدون INTERNET
        │   ├── java/com/ahmedezzat/accountanttoolkit/
        │   │   ├── MainActivity.kt        # فرض RTL + الثيم
        │   │   ├── calc/Calc.kt           # منطق حسابي نقي (بدون Android)
        │   │   ├── calc/Checklist.kt      # بيانات قائمة نهاية الشهر
        │   │   └── ui/                    # Theme · Components · ToolkitApp
        │   │                              # CalculatorScreens · ChecklistScreen
        │   └── res/                       # strings · themes · أيقونة Adaptive
        └── test/java/.../CalcTest.kt      # اختبارات وحدة JUnit للمنطق
```

منطق الحسابات منفصل تماماً عن الواجهة (`calc/Calc.kt` بدون أي import من Android/Compose) عشان يبقى قابلاً للاختبار على الـJVM وإعادة الاستخدام.

## التشغيل والبناء · How to build

1. افتح المجلد في **Android Studio** (Ladybug أو أحدث) وانتظر مزامنة Gradle — سيُولّد الـGradle Wrapper عند أول فتح.
2. شغّل على محاكي أو جهاز أندرويد (API 24+) بزر **Run ▶**.
3. اختبارات الوحدة: من Android Studio شغّل `CalcTest`، أو من الطرفية بعد توليد الـWrapper:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug   # ينتج APK تجريبي في app/build/outputs/apk/debug/
```

## الحالة بصراحة · Honest status

- هذا **كود مصدري فقط** حتى الآن: لم يُبنَ APK ولم تُشغَّل الاختبارات في بيئة الإعداد (لا يوجد JDK/Gradle/Android SDK فيها)، ولم تُؤخذ لقطات شاشة حقيقية بعد. أول خطوة تالية: فتحه في Android Studio، تشغيل `CalcTest`، ثم لقطات هاتف + تابلت.
- *Source code only so far: no APK has been built and unit tests have not been run in the authoring environment (no JDK/Gradle/Android SDK there); no real screenshots yet. Next step: open in Android Studio, run `CalcTest`, capture phone + tablet screenshots.*
- كل الأرقام والأسماء داخل التطبيق **SAMPLE** تجريبية — لا بيانات شركات أو عملاء حقيقية.
- الحاسبات أدوات مساعدة توضيحية؛ قائمة نهاية الشهر أداة متابعة لتحضير ومراجعة شغل الشهر، وبند الضريبة فيها عن **تجهيز البيانات للمراجعة** — ليست إقراراً ولا بديلاً عن إجراءات شركتك أو مراجعة المسؤول.

## الترخيص · License

MIT — انظر [LICENSE](LICENSE).
