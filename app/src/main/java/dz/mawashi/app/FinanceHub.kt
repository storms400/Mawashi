package dz.mawashi.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import java.util.UUID

private const val FH_PREFS = "mawashi_finance_v24"
private const val FH_LEDGER = "finance_ledger_v1"
private val FH_OLIVE = Color(0xFF647B50)
private val FH_INCOME = Color(0xFF43835A)
private val FH_EXPENSE = Color(0xFFB45E58)
private val FH_PROFIT = Color(0xFF4389A4)
private val FH_CREAM = Color(0xFFF7F3EA)
private val FH_INK = Color(0xFF27332A)
private val FH_MUTED = Color(0xFF778078)
private val FH_LINE = Color(0xFFE8E4DA)

private data class FinanceEntry(
    val id: String, val type: String, val category: String, val amount: Double,
    val date: String, val animalTag: String, val note: String, val source: String
)

private fun readFinanceEntries(c: Context): List<FinanceEntry> {
    val a = JSONArray(c.getSharedPreferences(FH_PREFS, 0).getString(FH_LEDGER, "[]") ?: "[]")
    return (0 until a.length()).mapNotNull { i -> runCatching {
        val x = a.getJSONObject(i)
        FinanceEntry(x.getString("id"), x.getString("type"), x.optString("category"),
            x.getDouble("amount"), x.getString("date"), x.optString("animalTag"),
            x.optString("note"), x.optString("source"))
    }.getOrNull() }.sortedByDescending { it.date }
}

private fun saveFinanceEntry(c: Context, entry: FinanceEntry) {
    require(entry.amount.isFinite() && entry.amount > 0.0) { "أدخل مبلغاً صحيحاً أكبر من صفر" }
    require(runCatching { LocalDate.parse(entry.date) }.isSuccess) { "تحقق من التاريخ" }
    val prefs = c.getSharedPreferences(FH_PREFS, 0)
    val a = JSONArray(prefs.getString(FH_LEDGER, "[]") ?: "[]")
    require((0 until a.length()).none { a.optJSONObject(it)?.optString("id") == entry.id }) { "هذه العملية مسجلة مسبقاً" }
    a.put(JSONObject().put("id", entry.id).put("type", entry.type).put("category", entry.category)
        .put("amount", entry.amount).put("date", entry.date).put("animalTag", entry.animalTag)
        .put("note", entry.note).put("source", entry.source))
    val old = JSONArray(prefs.getString("other_entries", "[]") ?: "[]")
    old.put(JSONObject().put("type", if (entry.type == "income") "income" else "expense")
        .put("name", entry.category + if (entry.animalTag.isBlank()) "" else " • " + entry.animalTag)
        .put("amount", entry.amount))
    check(prefs.edit().putString(FH_LEDGER, a.toString()).putString("other_entries", old.toString()).commit())
}

private fun fhMoney(v: Double) = String.format(Locale.US, "%,.0f دج", v)
private enum class FinanceTab(val label: String) {
    OVERVIEW("نظرة عامة"), EXPENSES("مصروفات"), INCOME("إيرادات"), ANIMALS("الحيوانات"), REPORTS("التقارير")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceHubScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(FinanceTab.OVERVIEW) }
    var entries by remember { mutableStateOf(readFinanceEntries(context)) }
    var showQuick by rememberSaveable { mutableStateOf(false) }
    var legacy by rememberSaveable { mutableStateOf(false) }
    val herd = remember(entries) { activeHerdAnimals(loadHerd(context)) }
    val invoiceRows = remember(entries) {
        val a = JSONArray(context.getSharedPreferences(FH_PREFS, 0).getString("invoices", "[]") ?: "[]")
        (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    }
    val income = entries.filter { it.type == "income" }.sumOf { it.amount } +
        invoiceRows.filter { it.optString("type") == "sale" }.sumOf { it.optDouble("total") }
    val expense = entries.filter { it.type == "expense" }.sumOf { it.amount } +
        invoiceRows.filter { it.optString("type") == "purchase" }.sumOf { it.optDouble("total") }

    if (legacy) {
        Column(modifier.fillMaxSize().background(FH_CREAM)) {
            TextButton(onClick = { legacy = false }) { Icon(Icons.Outlined.ArrowBack, null); Text("العودة إلى المالية") }
            FinanceScreen(Modifier.weight(1f))
        }
        return
    }
    Scaffold(modifier = modifier, containerColor = FH_CREAM,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showQuick = true }, containerColor = FH_OLIVE,
                contentColor = Color.White, icon = { Icon(Icons.Outlined.Add, null) }, text = { Text("تسجيل سريع") })
        }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("المالية", color = FH_INK, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("متابعة أموال المزرعة وربحية القطيع", color = FH_MUTED, fontSize = 11.sp)
                }
                Icon(Icons.Outlined.AccountBalanceWallet, null, tint = FH_OLIVE, modifier = Modifier.size(29.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FHShortcut("المتجر", Icons.Outlined.Storefront, Color(0xFFD18A42), Modifier.weight(1f)) { legacy = true }
                FHShortcut("المبيعات", Icons.Outlined.PointOfSale, Color(0xFF4389A4), Modifier.weight(1f)) { legacy = true }
                FHShortcut("الفواتير", Icons.Outlined.ReceiptLong, Color(0xFF9671B5), Modifier.weight(1f)) { legacy = true }
                FHShortcut("التقارير", Icons.Outlined.BarChart, Color(0xFFC18A43), Modifier.weight(1f)) { tab = FinanceTab.REPORTS }
            }
            ScrollableTabRow(selectedTabIndex = FinanceTab.values().indexOf(tab), containerColor = FH_CREAM,
                contentColor = FH_OLIVE, edgePadding = 8.dp, divider = {}) {
                FinanceTab.values().forEach { t -> Tab(tab == t, { tab = t }, text = { Text(t.label, fontSize = 11.sp) }) }
            }
            when (tab) {
                FinanceTab.OVERVIEW -> FHOverview(income, expense, entries, onLegacy = { legacy = true })
                FinanceTab.EXPENSES -> FHEntryList(entries.filter { it.type == "expense" }, "المصروفات")
                FinanceTab.INCOME -> FHEntryList(entries.filter { it.type == "income" }, "الإيرادات")
                FinanceTab.ANIMALS -> FHAnimalList(herd, entries)
                FinanceTab.REPORTS -> FHReports(income, expense, entries, onLegacy = { legacy = true })
            }
        }
    }
    if (showQuick) FHQuickSheet(herd, onDismiss = { showQuick = false }) { entry ->
        runCatching { saveFinanceEntry(context, entry) }.onSuccess {
            entries = readFinanceEntries(context); showQuick = false
        }.onFailure {
            android.widget.Toast.makeText(context, it.message ?: "تعذر الحفظ", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
private fun FHShortcut(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier, click: () -> Unit) {
    Surface(modifier.heightIn(min = 64.dp).clickable(onClick = click), color = Color.White, shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(vertical = 8.dp, horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = FH_INK, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun FHMetric(title: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(9.dp)) {
            Text(title, color = tint, fontSize = 10.sp)
            Text(value, color = FH_INK, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
        }
    }
}

@Composable
private fun FHOverview(income: Double, expense: Double, entries: List<FinanceEntry>, onLegacy: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(11.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FHMetric("الإيراد", fhMoney(income), FH_INCOME, Modifier.weight(1f))
            FHMetric("المصروف", fhMoney(expense), FH_EXPENSE, Modifier.weight(1f))
            FHMetric("الصافي", fhMoney(income - expense), FH_PROFIT, Modifier.weight(1f))
        } }
        item {
            val months = (5 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
            val values = months.map { m ->
                val rows = entries.filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == m }.getOrDefault(false) }
                rows.filter { it.type == "income" }.sumOf { it.amount } to rows.filter { it.type == "expense" }.sumOf { it.amount }
            }
            val max = (values.maxOfOrNull { maxOf(it.first, it.second) } ?: 0.0).coerceAtLeast(1.0)
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("الأداء المالي – آخر 6 أشهر", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(Modifier.fillMaxWidth().height(105.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Bottom) {
                        values.forEach { pair ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Row(Modifier.fillMaxWidth().height(80.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                                    Box(Modifier.weight(1f).fillMaxHeight((pair.first / max).toFloat().coerceIn(0.02f, 1f)).background(FH_INCOME, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
                                    Spacer(Modifier.width(3.dp))
                                    Box(Modifier.weight(1f).fillMaxHeight((pair.second / max).toFloat().coerceIn(0.02f, 1f)).background(FH_EXPENSE, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("● الإيرادات", color = FH_INCOME, fontSize = 9.sp)
                        Text("● المصروفات", color = FH_EXPENSE, fontSize = 9.sp)
                    }
                    Text("الرسم يعتمد على العمليات السريعة المؤرخة؛ إجماليات الفواتير القديمة ظاهرة في البطاقات.", color = FH_MUTED, fontSize = 9.sp)
                }
            }
        }
        item {
            val costs = entries.filter { it.type == "expense" }.groupBy { it.category }.mapValues { it.value.sumOf { e -> e.amount } }.toList().sortedByDescending { it.second }
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("أين تذهب أموالك؟", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (costs.isEmpty()) Text("سيظهر توزيع المصروفات بعد تسجيلها.", color = FH_MUTED, fontSize = 10.sp)
                    costs.take(6).forEach { row ->
                        val total = costs.sumOf { it.second }.coerceAtLeast(1.0)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row { Text(row.first, Modifier.weight(1f), color = FH_INK, fontSize = 10.sp); Text(fhMoney(row.second), color = FH_MUTED, fontSize = 10.sp) }
                            Box(Modifier.fillMaxWidth().height(6.dp).background(FH_LINE, CircleShape)) {
                                Box(Modifier.fillMaxWidth((row.second / total).toFloat()).fillMaxHeight().background(FH_OLIVE, CircleShape))
                            }
                        }
                    }
                }
            }
        }
        item {
            val alerts = buildList {
                if (expense > income && expense > 0) add("المصروفات المسجلة أعلى من الإيرادات المسجلة.")
                if (entries.none { it.animalTag.isNotBlank() }) add("اربط العمليات بالحيوان لتحسين تحليل الربحية.")
                if (entries.isEmpty()) add("سجّل أول عملية لبدء التحليل.")
            }
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.NotificationsActive, null, tint = FH_OLIVE); Spacer(Modifier.width(6.dp)); Text("التنبيهات المالية", color = FH_INK, fontWeight = FontWeight.Bold) }
                    alerts.forEach { Text("• " + it, color = FH_MUTED, fontSize = 10.sp) }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onLegacy)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Storefront, null, tint = FH_OLIVE)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) { Text("إدارة المتجر والفواتير والمبيعات", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("النظام الحالي المتصل بالمخزون", color = FH_MUTED, fontSize = 10.sp) }
                    Icon(Icons.Outlined.ChevronLeft, null, tint = FH_MUTED)
                }
            }
        }
    }
}

@Composable
private fun FHEntryList(entries: List<FinanceEntry>, title: String) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(title, color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        items(entries, key = { it.id }) { e ->
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (e.type == "income") Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown, null, tint = if (e.type == "income") FH_INCOME else FH_EXPENSE)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.category, color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(e.date + if (e.animalTag.isBlank()) "" else " • " + e.animalTag, color = FH_MUTED, fontSize = 10.sp)
                        if (e.note.isNotBlank()) Text(e.note, color = FH_MUTED, fontSize = 9.sp)
                    }
                    Text(fhMoney(e.amount), color = if (e.type == "income") FH_INCOME else FH_EXPENSE, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
        if (entries.isEmpty()) item { Text("لا توجد عمليات مسجلة بعد.", color = FH_MUTED, fontSize = 11.sp) }
    }
}

@Composable
private fun FHAnimalList(herd: List<HerdAnimal>, entries: List<FinanceEntry>) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text("ربحية القطيع", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("العمليات المباشرة المسجلة لكل حيوان. لا تشمل بعد توزيع تكلفة العلف المشترك أو التكاليف غير المرتبطة برأس محدد.", color = FH_MUTED, fontSize = 10.sp)
            }
        } }
        items(herd, key = { it.tag }) { animal ->
            val rows = entries.filter { it.animalTag == animal.tag }
            val cost = rows.filter { it.type == "expense" }.sumOf { it.amount }
            val revenue = rows.filter { it.type == "income" }.sumOf { it.amount }
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (animal.kind == "كبش") "🐏" else "🐑", fontSize = 21.sp)
                        Spacer(Modifier.width(7.dp))
                        Column(Modifier.weight(1f)) {
                            Text("رقم " + animal.tag, color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(animal.kind + " • " + (animal.weightKg?.let { String.format(Locale.US, "%.1f كغ", it) } ?: "الوزن غير مسجل"), color = FH_MUTED, fontSize = 9.sp)
                        }
                        Text(fhMoney(revenue - cost), color = if (revenue >= cost) FH_PROFIT else FH_EXPENSE, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تكلفة: " + fhMoney(cost), color = FH_EXPENSE, fontSize = 9.sp)
                        Text("إيراد: " + fhMoney(revenue), color = FH_INCOME, fontSize = 9.sp)
                    }
                    Text(if (rows.isEmpty()) "لا توجد عمليات مرتبطة بهذا الحيوان." else "عمليات مرتبطة: " + rows.size, color = FH_MUTED, fontSize = 9.sp)
                }
            }
        }
        if (herd.isEmpty()) item { Text("لا توجد حيوانات نشطة في القطيع.", color = FH_MUTED, fontSize = 11.sp) }
    }
}

@Composable
private fun FHReports(income: Double, expense: Double, entries: List<FinanceEntry>, onLegacy: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("التقارير المالية", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item { FHMetric("الإيرادات المسجلة", fhMoney(income), FH_INCOME) }
        item { FHMetric("المصروفات المسجلة", fhMoney(expense), FH_EXPENSE) }
        item { FHMetric("الصافي النقدي المبدئي", fhMoney(income - expense), FH_PROFIT) }
        item { Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onLegacy)) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Assessment, null, tint = FH_OLIVE); Spacer(Modifier.width(8.dp))
                Column { Text("التقارير التفصيلية الحالية", color = FH_INK, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("المشتريات والمبيعات وتكلفة العلف", color = FH_MUTED, fontSize = 10.sp) }
            }
        } }
        item { Text("عدد العمليات السريعة: " + entries.size, color = FH_MUTED, fontSize = 10.sp) }
        item { Text("تقارير المواسم والبنك وتصدير Excel تُضاف بعد توحيد مصادر البيانات والتحقق من التكاليف.", color = FH_MUTED, fontSize = 10.sp) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FHQuickSheet(animals: List<HerdAnimal>, onDismiss: () -> Unit, onSave: (FinanceEntry) -> Unit) {
    val context = LocalContext.current
    var type by rememberSaveable { mutableStateOf("expense") }
    var category by rememberSaveable { mutableStateOf("علف") }
    var amount by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var animalTag by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    val categories = if (type == "income" || type == "sale_animal") listOf("بيع حيوان", "حليب", "صوف", "سماد", "دعم", "أخرى")
        else listOf("علف", "بيطري", "عمالة", "نقل", "معدات", "كهرباء وماء", "شراء حيوان", "أخرى")
    LaunchedEffect(type) { if (category !in categories) category = categories.first() }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = FH_CREAM) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("تسجيل عملية مالية", color = FH_INK, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(type == "expense", { type = "expense" }, label = { Text("مصروف") })
                FilterChip(type == "income", { type = "income" }, label = { Text("إيراد") })
                FilterChip(type == "sale_animal", { type = "sale_animal"; category = "بيع حيوان" }, label = { Text("بيع حيوان") })
            }
            Text("الفئة", color = FH_MUTED, fontSize = 10.sp)
            categories.chunked(4).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    group.forEach { value -> FilterChip(category == value, { category = value }, label = { Text(value, fontSize = 9.sp) }) }
                }
            }
            OutlinedTextField(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                modifier = Modifier.fillMaxWidth(), label = { Text("المبلغ بالدينار الجزائري") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(date, { date = it }, modifier = Modifier.fillMaxWidth(), label = { Text("التاريخ YYYY-MM-DD") }, singleLine = true)
            var animalOpen by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = animalOpen, onExpandedChange = { animalOpen = it }) {
                OutlinedTextField(animalTag, { animalTag = it }, modifier = Modifier.menuAnchor().fillMaxWidth(),
                    label = { Text("ربط بحيوان (اختياري)") }, singleLine = true, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(animalOpen) })
                ExposedDropdownMenu(expanded = animalOpen, onDismissRequest = { animalOpen = false }) {
                    DropdownMenuItem(text = { Text("القطيع كامل / دون ربط") }, onClick = { animalTag = ""; animalOpen = false })
                    animals.forEach { a -> DropdownMenuItem(text = { Text(a.tag + " • " + a.kind) }, onClick = { animalTag = a.tag; animalOpen = false }) }
                }
            }
            OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظة اختيارية") }, minLines = 1, maxLines = 2)
            Button(onClick = {
                val value = amount.replace(',', '.').toDoubleOrNull()
                if (value == null || !value.isFinite() || value <= 0) {
                    android.widget.Toast.makeText(context, "أدخل مبلغاً صحيحاً", android.widget.Toast.LENGTH_SHORT).show()
                } else onSave(FinanceEntry(UUID.randomUUID().toString(), if (type == "expense") "expense" else "income",
                    category, value, date.trim(), animalTag, note.trim(), if (type == "sale_animal") "animal_sale" else "manual"))
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), colors = ButtonDefaults.buttonColors(containerColor = FH_OLIVE)) {
                Icon(Icons.Outlined.Save, null); Spacer(Modifier.width(7.dp)); Text("حفظ العملية")
            }
            Text("تُحفظ محليًا على الهاتف وتعمل دون إنترنت.", color = FH_MUTED, fontSize = 9.sp)
        }
    }
}
