package com.ahmedezzat.accountanttoolkit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ahmedezzat.accountanttoolkit.calc.Calc

/** Shared scrollable page scaffold for every tool screen. */
@Composable
fun ToolPage(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        content()
        Spacer(Modifier.height(28.dp))
    }
}

// ----------------------------------------------------------------------
// 1) Prime cost
// ----------------------------------------------------------------------
@Composable
fun PrimeCostScreen() {
    var sales by remember { mutableStateOf("450000") }
    var food by remember { mutableStateOf("180000") }
    var labour by remember { mutableStateOf("95000") }
    val r = Calc.primeCost(parseAmount(food), parseAmount(labour), parseAmount(sales))

    ToolPage {
        ToolHeader(
            "التكلفة الأولية Prime Cost",
            "تكلفة الخامات + العمالة المباشرة كنسبة من المبيعات",
            "ت"
        )
        AmountField("المبيعات خلال الفترة", sales, { sales = it })
        Spacer(Modifier.height(12.dp))
        AmountField("تكلفة الخامات / الأغذية", food, { food = it })
        Spacer(Modifier.height(12.dp))
        AmountField("العمالة المباشرة", labour, { labour = it })
        Spacer(Modifier.height(18.dp))
        ResultCard(
            "النتيجة",
            listOf(
                "إجمالي التكلفة الأولية" to fmtMoney(r.total),
                "نسبة الخامات من المبيعات" to fmtPercent(r.foodPercent),
                "نسبة العمالة من المبيعات" to fmtPercent(r.labourPercent),
                "المتبقي بعد التكلفة الأولية" to fmtMoney(r.remainingAfterPrime),
                "نسبة التكلفة الأولية" to fmtPercent(r.percentOfSales)
            )
        )
        FormulaNote(
            "المعادلة: التكلفة الأولية = تكلفة الخامات + العمالة المباشرة، " +
                "ونسبتها = التكلفة الأولية ÷ المبيعات × 100. " +
                "مؤشر متابعة أسبوعي/شهري للمطاعم، وليس بديلاً عن قائمة الأرباح والخسائر."
        )
        ResetSampleButton { sales = "450000"; food = "180000"; labour = "95000" }
    }
}

// ----------------------------------------------------------------------
// 2) Break-even
// ----------------------------------------------------------------------
@Composable
fun BreakEvenScreen() {
    var fixed by remember { mutableStateOf("60000") }
    var price by remember { mutableStateOf("250") }
    var variable by remember { mutableStateOf("150") }
    val r = Calc.breakEven(parseAmount(fixed), parseAmount(price), parseAmount(variable))

    ToolPage {
        ToolHeader(
            "نقطة التعادل Break-even",
            "كم وحدة لازم تتباع عشان نغطي التكاليف الثابتة؟",
            "ن"
        )
        AmountField("التكاليف الثابتة شهرياً", fixed, { fixed = it })
        Spacer(Modifier.height(12.dp))
        AmountField("سعر بيع الوحدة", price, { price = it })
        Spacer(Modifier.height(12.dp))
        AmountField("التكلفة المتغيرة للوحدة", variable, { variable = it })
        Spacer(Modifier.height(18.dp))
        if (r == null) {
            WarningText(
                "سعر البيع أقل من أو يساوي التكلفة المتغيرة للوحدة، " +
                    "فلا توجد نقطة تعادل — كل وحدة إضافية تزيد الخسارة."
            )
        } else {
            ResultCard(
                "النتيجة",
                listOf(
                    "هامش المساهمة للوحدة" to fmtMoney(r.contributionPerUnit),
                    "نسبة هامش المساهمة" to fmtPercent(r.contributionRatioPercent),
                    "وحدات التعادل (دقيقة)" to fmt(r.unitsExact),
                    "إيراد التعادل" to fmtMoney(r.revenueAtBreakEven),
                    "وحدات التعادل (مقرّبة لأعلى)" to fmt(r.unitsRoundedUp.toDouble(), 0)
                )
            )
        }
        FormulaNote(
            "المعادلة: هامش المساهمة = السعر − التكلفة المتغيرة للوحدة، " +
                "ووحدات التعادل = التكاليف الثابتة ÷ هامش المساهمة."
        )
        ResetSampleButton { fixed = "60000"; price = "250"; variable = "150" }
    }
}

// ----------------------------------------------------------------------
// 3) Straight-line depreciation
// ----------------------------------------------------------------------
@Composable
fun DepreciationScreen() {
    var cost by remember { mutableStateOf("120000") }
    var salvage by remember { mutableStateOf("20000") }
    var years by remember { mutableStateOf("5") }
    val r = Calc.straightLineDepreciation(
        parseAmount(cost), parseAmount(salvage), parseAmount(years).toInt()
    )

    ToolPage {
        ToolHeader(
            "الإهلاك بالقسط الثابت",
            "توزيع تكلفة الأصل بالتساوي على عمره الإنتاجي",
            "إ"
        )
        AmountField("تكلفة الأصل", cost, { cost = it })
        Spacer(Modifier.height(12.dp))
        AmountField("القيمة التخريدية (المتبقية)", salvage, { salvage = it })
        Spacer(Modifier.height(12.dp))
        AmountField("العمر الإنتاجي", years, { years = it }, suffix = "سنة", allowDecimal = false)
        Spacer(Modifier.height(18.dp))
        if (r == null) {
            WarningText("راجع المدخلات: العمر أكبر من صفر، والقيمة التخريدية لا تتجاوز التكلفة.")
        } else {
            ResultCard(
                "النتيجة",
                listOf(
                    "المبلغ القابل للإهلاك" to fmtMoney(r.depreciableAmount),
                    "قسط الإهلاك الشهري" to fmtMoney(r.monthlyCharge),
                    "قسط الإهلاك السنوي" to fmtMoney(r.annualCharge)
                )
            )
            Spacer(Modifier.height(16.dp))
            Text("جدول الإهلاك", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            r.schedule.forEach { row ->
                ScheduleRow(
                    right = "السنة ${row.year}",
                    middle = "قسط ${fmt(row.charge)}",
                    left = "صافي القيمة ${fmt(row.netBookValue)}"
                )
            }
        }
        FormulaNote(
            "المعادلة: القسط السنوي = (التكلفة − القيمة التخريدية) ÷ العمر الإنتاجي. " +
                "آخر سنة تمتص فروق التقريب حتى ينتهي مجمع الإهلاك بالمبلغ القابل للإهلاك تماماً."
        )
        ResetSampleButton { cost = "120000"; salvage = "20000"; years = "5" }
    }
}

@Composable
fun ScheduleRow(right: String, middle: String, left: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(right, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(middle, style = MaterialTheme.typography.bodyMedium)
            Text(left, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
        }
    }
}

// ----------------------------------------------------------------------
// 4) Loan / instalment
// ----------------------------------------------------------------------
@Composable
fun LoanScreen() {
    var principal by remember { mutableStateOf("100000") }
    var rate by remember { mutableStateOf("18") }
    var months by remember { mutableStateOf("24") }
    var showSchedule by remember { mutableStateOf(false) }
    val r = Calc.loan(parseAmount(principal), parseAmount(rate), parseAmount(months).toInt())

    ToolPage {
        ToolHeader(
            "القسط الشهري والتمويل",
            "قسط ثابت وجدول سداد (أصل + فائدة) — حساب توضيحي",
            "ق"
        )
        AmountField("أصل المبلغ", principal, { principal = it })
        Spacer(Modifier.height(12.dp))
        AmountField("الفائدة السنوية الاسمية", rate, { rate = it }, suffix = "٪")
        Spacer(Modifier.height(12.dp))
        AmountField("عدد الشهور", months, { months = it }, suffix = "شهر", allowDecimal = false)
        Spacer(Modifier.height(18.dp))
        if (r == null) {
            WarningText("راجع المدخلات: الأصل وعدد الشهور أكبر من صفر، والفائدة لا تقل عن صفر.")
        } else {
            ResultCard(
                "النتيجة",
                listOf(
                    "إجمالي الفائدة" to fmtMoney(r.totalInterest),
                    "إجمالي المدفوع" to fmtMoney(r.totalPaid),
                    "القسط الشهري" to fmtMoney(r.monthlyPayment)
                )
            )
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { showSchedule = !showSchedule },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text(if (showSchedule) "إخفاء جدول السداد" else "عرض جدول السداد (${r.schedule.size} شهر)")
            }
            if (showSchedule) {
                Spacer(Modifier.height(10.dp))
                r.schedule.forEach { row ->
                    ScheduleRow(
                        right = "شهر ${row.month}",
                        middle = "فائدة ${fmt(row.interest)} · أصل ${fmt(row.principalPart)}",
                        left = "الرصيد ${fmt(row.balanceAfter)}"
                    )
                }
            }
        }
        FormulaNote(
            "حساب توضيحي بقسط ثابت (Annuity) على الرصيد المتناقص، بدون رسوم أو تأمين. " +
                "الشروط الفعلية لأي تمويل تختلف حسب الجهة الممولة."
        )
        ResetSampleButton { principal = "100000"; rate = "18"; months = "24" }
    }
}

// ----------------------------------------------------------------------
// 5) Cash count
// ----------------------------------------------------------------------
@Composable
fun CashCountScreen() {
    val counts = remember {
        mutableStateMapOf(
            200.0 to "12", 100.0 to "18", 50.0 to "10", 20.0 to "15",
            10.0 to "20", 5.0 to "14", 1.0 to "30", 0.5 to "10", 0.25 to "8"
        )
    }
    var expected by remember { mutableStateOf("5307") }
    val result = Calc.cashCount(
        counts.mapValues { (_, text) -> parseAmount(text).toInt().coerceAtLeast(0) }
    )
    val difference = Calc.cashDifference(result.total, parseAmount(expected))

    ToolPage {
        ToolHeader(
            "جرد النقدية بالفئات",
            "عدّ الخزينة فئة فئة ومطابقتها بالرصيد الدفتري",
            "ج"
        )
        Calc.egpDenominations.forEach { denom ->
            val text = counts[denom] ?: "0"
            val subtotal = Calc.money2(denom * parseAmount(text).toInt().coerceAtLeast(0))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "فئة ${fmt(denom, if (denom % 1.0 == 0.0) 0 else 2)} ج.م",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${fmt(subtotal)} ج.م",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepperButton("−") {
                            val n = (parseAmount(text).toInt() - 1).coerceAtLeast(0)
                            counts[denom] = n.toString()
                        }
                        OutlinedTextField(
                            value = text,
                            onValueChange = { counts[denom] = it.filter { c -> c.isDigit() } },
                            label = { Text("العدد") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center)
                        )
                        StepperButton("+") {
                            counts[denom] = (parseAmount(text).toInt() + 1).toString()
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        AmountField("الرصيد الدفتري المتوقع", expected, { expected = it })
        Spacer(Modifier.height(18.dp))
        ResultCard(
            "نتيجة الجرد",
            listOf(
                "عدد القطع" to fmt(result.pieces.toDouble(), 0),
                "الفرق عن الدفتري" to fmtMoney(difference),
                "إجمالي النقدية المعدودة" to fmtMoney(result.total)
            )
        )
        if (difference != 0.0) {
            WarningText(
                if (difference > 0) "زيادة نقدية عن الدفتري — راجع سببها ووثّقه قبل الاعتماد."
                else "عجز نقدي عن الدفتري — راجع سببها ووثّقه قبل الاعتماد."
            )
        }
        FormulaNote(
            "الإجمالي = مجموع (الفئة × العدد). الفرق = المعدود − الدفتري؛ " +
                "الفرق الصفري هو المطلوب، وأي فرق يُفسَّر ويُوثَّق ولا يُخفى."
        )
        ResetSampleButton {
            counts.clear()
            counts.putAll(
                mapOf(
                    200.0 to "12", 100.0 to "18", 50.0 to "10", 20.0 to "15",
                    10.0 to "20", 5.0 to "14", 1.0 to "30", 0.5 to "10", 0.25 to "8"
                )
            )
            expected = "5307"
        }
    }
}

@Composable
private fun StepperButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .width(52.dp)
            .heightIn(min = 52.dp)
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

// ----------------------------------------------------------------------
// 6) Journal balance checker
// ----------------------------------------------------------------------
private data class JournalRowState(var account: String, var debit: String, var credit: String)

@Composable
fun JournalScreen() {
    val rows = remember {
        mutableStateListOf(
            JournalRowState("مصروف إيجار", "15000", ""),
            JournalRowState("مصروفات مرافق", "2500", ""),
            JournalRowState("الخزينة", "", "17500")
        )
    }
    // Recomposition trigger when a row field changes.
    var tick by remember { mutableStateOf(0) }
    val result = Calc.journalBalance(
        rows.map { Calc.JournalLine(it.account, parseAmount(it.debit), parseAmount(it.credit)) }
    )
    @Suppress("UNUSED_EXPRESSION") tick // read so edits recompose

    ToolPage {
        ToolHeader(
            "فحص توازن القيد",
            "مدين = دائن؟ افحص أي قيد قبل ترحيله",
            "ف"
        )
        rows.forEachIndexed { index, row ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = row.account,
                            onValueChange = { row.account = it; tick++ },
                            label = { Text("الحساب ${index + 1}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (rows.size > 2) {
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { rows.removeAt(index); tick++ },
                                modifier = Modifier.heightIn(min = 52.dp)
                            ) { Text("حذف") }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AmountField(
                            "مدين", row.debit, { row.debit = it; tick++ },
                            modifier = Modifier.weight(1f)
                        )
                        AmountField(
                            "دائن", row.credit, { row.credit = it; tick++ },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { rows.add(JournalRowState("", "", "")); tick++ },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) { Text("إضافة سطر") }
        Spacer(Modifier.height(18.dp))
        ResultCard(
            if (result.isBalanced) "القيد متوازن ✓" else "القيد غير متوازن",
            listOf(
                "إجمالي المدين" to fmtMoney(result.totalDebit),
                "إجمالي الدائن" to fmtMoney(result.totalCredit),
                "الفرق (مدين − دائن)" to fmtMoney(result.difference)
            )
        )
        if (result.linesWithBothSides > 0) {
            WarningText("تنبيه: ${result.linesWithBothSides} سطر فيه مدين ودائن معاً — غالباً خطأ إدخال.")
        }
        if (result.emptyLines > 0) {
            WarningText("تنبيه: ${result.emptyLines} سطر فارغ (بدون مبلغ).")
        }
        FormulaNote(
            "القيد السليم: إجمالي المدين = إجمالي الدائن تماماً (فرق صفر). " +
                "هذا فحص حسابي للتوازن فقط، ولا يغني عن مراجعة طبيعة الحسابات وتوجيهها."
        )
        ResetSampleButton {
            rows.clear()
            rows.addAll(
                listOf(
                    JournalRowState("مصروف إيجار", "15000", ""),
                    JournalRowState("مصروفات مرافق", "2500", ""),
                    JournalRowState("الخزينة", "", "17500")
                )
            )
            tick++
        }
    }
}
