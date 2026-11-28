package dz.mawashi.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CareHomeGreen = Color(0xFF526B55)
private val CareHomeCream = Color(0xFFF7F3EA)
private val CareHomeInk = Color(0xFF27332A)
private val CareHomeMuted = Color(0xFF778078)
private val CareHomeLine = Color(0xFFE8E4DA)

@Composable
internal fun CareHomeScreenV2(
    modifier: Modifier,
    smart: () -> Unit,
    manual: () -> Unit,
    health: () -> Unit,
    lambs: () -> Unit,
    dryEwes: () -> Unit,
    pregnantEwes: () -> Unit,
    lactatingEwes: () -> Unit,
    rams: () -> Unit
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var animals by remember { mutableStateOf(loadHerd(context).filter { it.lifecycleStatus != "مؤرشف" }) }
    var records by remember { mutableStateOf(readHerdCare(context)) }
    LaunchedEffect(refresh) {
        animals = loadHerd(context).filter { it.lifecycleStatus != "مؤرشف" }
        records = readHerdCare(context)
    }
    val vaccineRecords = records
        .filter { record ->
            val searchable = "${record.kind} ${record.title} ${record.notes}".lowercase()
            searchable.contains("تطعيم") || searchable.contains("تحصين") ||
                searchable.contains("لقاح") || searchable.contains("vaccin")
        }
        .sortedWith(compareByDescending { it.date })
    val completed = vaccineRecords.count { it.completed }
    val pending = vaccineRecords.size - completed

    Column(modifier.fillMaxSize().background(CareHomeCream)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مركز الرعاية والمتابعة", color = CareHomeInk, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("الوقاية والتحصين والسجل الصحي للقطيع", color = CareHomeMuted, fontSize = 12.sp)
                    }
                    EweLogo(38)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CarePlanButton(
                        modifier = Modifier.weight(1f),
                        symbol = "🔬",
                        title = "النظام السنوي الذكي",
                        subtitle = "المرجع العلمي وخطة التحصين",
                        onClick = smart
                    )
                    CarePlanButton(
                        modifier = Modifier.weight(1f),
                        symbol = "🧤",
                        title = "النظام السنوي اليدوي",
                        subtitle = "خطة يحددها المربي",
                        onClick = manual
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CareLogMetric("حيوانات نشطة", animals.size.toString(), Modifier.weight(1f))
                    CareLogMetric("تطعيمات منفذة", completed.toString(), Modifier.weight(1f))
                    CareLogMetric("قيد المتابعة", pending.toString(), Modifier.weight(1f))
                }
            }
            item {
                Text("برامج الرعاية حسب فئة القطيع", color = CareHomeInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            item { CareCategoryRow("🐑", "برنامج الحملان", "الوقاية والتحصينات منذ الولادة وحتى الفطام", lambs) }
            item { CareCategoryRow("🐑", "برنامج النعاج الجافة", "الرعاية والتهيئة قبل موسم التلقيح", dryEwes) }
            item { CareCategoryRow("🐑", "برنامج النعاج الحوامل", "متابعة مراحل الحمل والاستعداد للولادة", pregnantEwes) }
            item { CareCategoryRow("🐑", "برنامج النعاج المرضعة", "رعاية الأم ومتابعة المواليد والرضاعة", lactatingEwes) }
            item { CareCategoryRow("🐏", "برنامج الكباش", "التحصينات والفحوصات والتهيئة للتلقيح", rams) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("السجل الصحي للقطيع", color = CareHomeInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text("ملخص موحد لجميع التطعيمات المسجلة وتفاصيلها", color = CareHomeMuted, fontSize = 11.sp)
                    }
                    TextButton(onClick = health) { Text("عرض السجل الكامل", color = CareHomeGreen, fontWeight = FontWeight.Bold) }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    CareLogMetric("إجمالي السجلات", vaccineRecords.size.toString(), Modifier.weight(1f))
                    CareLogMetric("منفذ", completed.toString(), Modifier.weight(1f))
                    CareLogMetric("غير مكتمل", pending.toString(), Modifier.weight(1f))
                }
            }
            if (vaccineRecords.isEmpty()) {
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, CareHomeLine)) {
                        Text(
                            "لا توجد تطعيمات مسجلة في السجل بعد. ستظهر هنا تلقائياً عند تسجيل تنفيذ التطعيم من النظام الذكي أو اليدوي.",
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            color = CareHomeMuted, fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(vaccineRecords.take(12), key = { it.id }) { record ->
                    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, CareHomeLine)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(record.title, color = CareHomeInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(if (record.completed) "منفذ" else "قيد المتابعة", color = if (record.completed) CareHomeGreen else Color(0xFF9A7136), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("رقم الحيوان: ${record.tag}   •   التاريخ: ${record.date}", color = CareHomeMuted, fontSize = 11.sp)
                            Text("النوع: ${record.kind}", color = CareHomeMuted, fontSize = 10.sp)
                            if (record.notes.isNotBlank()) Text("التفاصيل: ${record.notes}", color = CareHomeMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("تحديث بيانات السجل")
                }
            }
        }
    }
}

@Composable
private fun CarePlanButton(
    modifier: Modifier,
    symbol: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.heightIn(min = 126.dp).clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(17.dp),
        border = BorderStroke(1.dp, CareHomeLine),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(symbol, fontSize = 27.sp)
            Text(title, color = CareHomeInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 20.sp)
            Text(subtitle, color = CareHomeMuted, fontSize = 10.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun CareCategoryRow(symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CareHomeLine)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(symbol, fontSize = 25.sp)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = CareHomeInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = CareHomeMuted, fontSize = 10.sp, lineHeight = 14.sp)
            }
            Icon(Icons.Outlined.ChevronLeft, contentDescription = null, tint = CareHomeMuted)
        }
    }
}

@Composable
private fun CareLogMetric(label: String, value: String, modifier: Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, CareHomeLine)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, color = CareHomeGreen, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = CareHomeMuted, fontSize = 10.sp)
        }
    }
}
