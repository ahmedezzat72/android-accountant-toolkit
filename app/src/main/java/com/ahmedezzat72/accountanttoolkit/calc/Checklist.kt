package com.ahmedezzat.accountanttoolkit.calc

/**
 * Month-end follow-up checklist content (pure data, no Android imports).
 *
 * This is a personal follow-up aid for preparing and reviewing monthly
 * work — it does not claim ownership of a full month-end close, and the
 * tax item is about preparing data for review, not filing.
 */
data class ChecklistSection(val title: String, val items: List<String>)

object MonthEndChecklist {

    val sections: List<ChecklistSection> = listOf(
        ChecklistSection(
            "المبيعات والتحصيل",
            listOf(
                "مطابقة مبيعات كل فرع يوم بيوم مع التحصيل (نقدي / بطاقات / بوابات دفع)",
                "متابعة فروق النقدية اليومية وتسويتها في اليوم التالي",
                "مراجعة عمولات بوابات الدفع والبنوك ومطابقتها بالكشوف",
                "تسجيل مبيعات منصات التوصيل وعمولاتها ومتابعة التسويات المستحقة"
            )
        ),
        ChecklistSection(
            "المصروفات والموردون",
            listOf(
                "تجميع فواتير المشتريات والمصروفات واعتمادها قبل التسجيل",
                "مراجعة أرصدة الموردين: مستحق / مدفوع جزئياً / دفعات مقدمة",
                "تسجيل مصروفات الإدارة والمكتب الرئيسي خارج كشف الرواتب",
                "مراجعة وجبات/مصروفات المديرين مقابل الحد الشهري لكل شخص"
            )
        ),
        ChecklistSection(
            "الخزينة والبنك",
            listOf(
                "جرد النقدية بالفئات ومطابقتها برصيد الخزينة الدفتري",
                "مطابقة كشف البنك وتحديد الفروق المعلّقة",
                "مراجعة السلف والدفعات المقدمة للموظفين وترحيل المستحق منها للرواتب",
                "توثيق أي فروق نقدية وسببها قبل اعتماد الشهر"
            )
        ),
        ChecklistSection(
            "المخزون والأصول",
            listOf(
                "جرد المخزون مع أمين المخزن (صنف / كمية / قيمة) أول وآخر المدة",
                "مراجعة فروق الجرد وتفسيرها قبل الترحيل",
                "احتساب إهلاك الأصول الثابتة بالقسط الثابت وتحديث سجل الأصول",
                "مراجعة الاستبعادات أو الإضافات على الأصول خلال الشهر"
            )
        ),
        ChecklistSection(
            "الرواتب والاستحقاقات",
            listOf(
                "مراجعة أيام العمل والسلف المرحّلة والمخصومات لكل فرع",
                "مطابقة إجمالي السلف بين كشف التحليلات وكشف الرواتب (فرق صفر)",
                "مراجعة الاستحقاقات والمقدمات مع المحاسب المسؤول عنها",
                "اعتماد صافي الرواتب قبل الصرف وحفظ نسخة من الكشف"
            )
        ),
        ChecklistSection(
            "التقارير والمراجعة",
            listOf(
                "إعداد تقرير الأرباح والخسائر لكل فرع ومراجعة بنوده غير المعتادة",
                "مقارنة الشهر بالشهر السابق وتفسير الفروق الكبيرة",
                "تجهيز بيانات ضريبة القيمة المضافة من المبيعات للمراجعة والمكتب الخارجي",
                "أرشفة ملفات الشهر ونسخة احتياطية قبل بدء شهر جديد"
            )
        )
    )

    val totalItems: Int get() = sections.sumOf { it.items.size }

    /** Stable id for persisting a checked item, e.g. "2-1". */
    fun itemId(sectionIndex: Int, itemIndex: Int): String = "$sectionIndex-$itemIndex"

    fun progressPercent(checkedCount: Int): Int =
        if (totalItems == 0) 0 else (checkedCount * 100) / totalItems
}
