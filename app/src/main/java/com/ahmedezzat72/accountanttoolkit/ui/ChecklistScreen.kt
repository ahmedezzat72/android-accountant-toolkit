package com.ahmedezzat.accountanttoolkit.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.ahmedezzat.accountanttoolkit.calc.MonthEndChecklist

private const val PREFS = "month_end_checklist"
private const val KEY_CHECKED = "checked_ids"

/**
 * Month-end follow-up checklist. Checked items persist on-device only
 * (SharedPreferences) — nothing leaves the phone. This supports
 * preparing/reviewing monthly work; it is not a claim of owning a
 * full month-end close.
 */
@Composable
fun ChecklistScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var checked by remember {
        mutableStateOf(prefs.getStringSet(KEY_CHECKED, emptySet())?.toSet() ?: emptySet())
    }

    fun persist(next: Set<String>) {
        checked = next
        prefs.edit().putStringSet(KEY_CHECKED, next).apply()
    }

    val total = MonthEndChecklist.totalItems
    val done = checked.size
    val percent = MonthEndChecklist.progressPercent(done)

    ToolPage {
        ToolHeader(
            "قائمة متابعة نهاية الشهر",
            "٢٤ بند متابعة: مبيعات، مصروفات، خزينة، مخزون، رواتب، تقارير",
            "✓"
        )
        ResultCard(
            "التقدّم",
            listOf(
                "بنود منجزة" to "$done من $total",
                "نسبة الإنجاز" to "$percent٪"
            )
        )
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )
        Spacer(Modifier.height(18.dp))

        MonthEndChecklist.sections.forEachIndexed { sectionIndex, section ->
            Text(
                section.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            section.items.forEachIndexed { itemIndex, item ->
                val id = MonthEndChecklist.itemId(sectionIndex, itemIndex)
                val isChecked = id in checked
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(role = Role.Checkbox) {
                            persist(if (isChecked) checked - id else checked + id)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { now ->
                                persist(if (now) checked + id else checked - id)
                            }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        OutlinedButton(
            onClick = { persist(emptySet()) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
        ) {
            Text("تصفير القائمة لشهر جديد")
        }
        FormulaNote(
            "الحالة محفوظة على الجهاز فقط وتعمل بدون إنترنت. " +
                "القائمة أداة متابعة لتحضير ومراجعة شغل الشهر، ولا تغني عن إجراءات شركتك أو مراجعة المسؤول."
        )
    }
}
