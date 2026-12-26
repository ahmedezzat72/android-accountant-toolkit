package com.ahmedezzat.accountanttoolkit.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class Tool(
    val title: String,
    val subtitle: String,
    val monogram: String
) {
    PRIME_COST("التكلفة الأولية", "Prime Cost · خامات + عمالة ÷ مبيعات", "ت"),
    BREAK_EVEN("نقطة التعادل", "Break-even · وحدات تغطية التكاليف الثابتة", "ن"),
    DEPRECIATION("الإهلاك بالقسط الثابت", "جدول إهلاك وصافي قيمة دفترية", "إ"),
    LOAN("القسط الشهري والتمويل", "قسط ثابت وجدول سداد", "ق"),
    CASH_COUNT("جرد النقدية بالفئات", "عدّ الخزينة ومطابقتها بالدفتري", "ج"),
    JOURNAL("فحص توازن القيد", "مدين = دائن قبل الترحيل", "ف"),
    CHECKLIST("قائمة متابعة نهاية الشهر", "٢٤ بنداً محفوظة على الجهاز", "✓")
}

@Composable
private fun ToolContent(tool: Tool) {
    when (tool) {
        Tool.PRIME_COST -> PrimeCostScreen()
        Tool.BREAK_EVEN -> BreakEvenScreen()
        Tool.DEPRECIATION -> DepreciationScreen()
        Tool.LOAN -> LoanScreen()
        Tool.CASH_COUNT -> CashCountScreen()
        Tool.JOURNAL -> JournalScreen()
        Tool.CHECKLIST -> ChecklistScreen()
    }
}

/**
 * Adaptive layout:
 *  - Phone (< 840dp): home grid (1 column narrow, 2 columns wider),
 *    tapping a tool opens it full-screen with a back action.
 *  - Tablet / landscape (>= 840dp): persistent tool list on the side
 *    (list/detail), detail updates in place — no overflow at any width.
 */
@Composable
fun ToolkitApp() {
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = Tool.entries.firstOrNull { it.name == selectedName }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp
        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    AppTitle()
                    Spacer(Modifier.height(18.dp))
                    Tool.entries.forEach { tool ->
                        ToolListRow(
                            tool = tool,
                            isSelected = tool == (selected ?: Tool.PRIME_COST),
                            onClick = { selectedName = tool.name }
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    FooterNote()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    ToolContent(selected ?: Tool.PRIME_COST)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (selected == null) {
                    HomeGrid(onOpen = { selectedName = it.name })
                } else {
                    BackHandler { selectedName = null }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { selectedName = null },
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            Text(
                                "› كل الأدوات",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            selected.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ToolContent(selected)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppTitle() {
    Text(
        "عدّة المحاسب",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        "Accountant Toolkit · حاسبات وقوائم محاسبية تعمل بدون إنترنت",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
    SampleBadge()
}

@Composable
private fun FooterNote() {
    Text(
        "مشروع تعليمي/عرض أعمال ببيانات تجريبية SAMPLE فقط — " +
            "صمّمه محاسب وبمساعدة الذكاء الاصطناعي. " +
            "أحمد عزت أحمد · القاهرة وعن بُعد",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun HomeGrid(onOpen: (Tool) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            AppTitle()
        }
        // Adaptive columns: 1 on narrow phones, 2+ as width allows.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 240.dp),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Tool.entries) { tool ->
                ToolCard(tool = tool, onClick = { onOpen(tool) })
            }
        }
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            FooterNote()
        }
    }
}

@Composable
private fun ToolCard(tool: Tool, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 118.dp)
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Monogram(tool.monogram)
            Spacer(Modifier.height(12.dp))
            Text(tool.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                tool.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ToolListRow(tool: Tool, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Monogram(tool.monogram)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tool.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    tool.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun Monogram(text: String) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}
