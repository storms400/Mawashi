package dz.mawashi.app

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CareManualAnnualPlanScreen(
    modifier: Modifier,
    back: () -> Unit,
    category: String,
    animalTag: String,
    embedded: Boolean = false
) {
    val context = LocalContext.current
    val labels = mapOf("lamb" to "الحملان", "dry" to "النعاج الجافة", "pregnant" to "النعاج الحوامل", "lactating" to "النعاج المرضعة", "ram" to "الفحول")
    val categoryLabel = labels[category] ?: "القطيع"
    var animal by remember(category, animalTag) {
        mutableStateOf(herdAnimalsForCareCategory(context, category).firstOrNull { it.tag.equals(animalTag, true) && it.lifecycleStatus != "مؤرشف" })
    }
    var records by remember(animalTag) {
        mutableStateOf(readHerdCare(context).filter { it.tag.equals(animalTag, true) && it.kind == "تطعيمات يدوية" }.sortedByDescending { it.date })
    }
    var vaccine by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var custom by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var date by rememberSaveable(category, animalTag) { mutableStateOf(LocalDate.now().toString()) }
    var dose by rememberSaveable(category, animalTag) { mutableStateOf("الجرعة الأولى") }
    var qty by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var unit by rememberSaveable(category, animalTag) { mutableStateOf("مل") }
    var route by rememberSaveable(category, animalTag) { mutableStateOf("حسب تعليمات المنتج") }
    var product by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var notes by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf(false) }
    var nextOn by rememberSaveable(category, animalTag) { mutableStateOf(false) }
    var nextDate by rememberSaveable(category, animalTag) { mutableStateOf("") }
    var alarm by rememberSaveable(category, animalTag) { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    val vaccines = listOf("التسمم المعوي", "التسمم الدموي / الباستريلا", "جدري الأغنام", "الحمى القلاعية", "طاعون المجترات الصغيرة PPR", "الحمى المالطية Rev.1", "الديدان الداخلية", "الفاشيولا", "الطفيليات الخارجية", "لقاح أو علاج آخر")
    val cream = Color(0xFFF7F3EA); val ink = Color(0xFF27332A); val green = Color(0xFF526B55); val muted = Color(0xFF778078); val line = Color(0xFFE8E4DA)

    LaunchedEffect(category, animalTag) {
        animal = herdAnimalsForCareCategory(context, category).firstOrNull { it.tag.equals(animalTag, true) && it.lifecycleStatus != "مؤرشف" }
        records = readHerdCare(context).filter { it.tag.equals(animalTag, true) && it.kind == "تطعيمات يدوية" }.sortedByDescending { it.date }
    }

    Column(modifier.fillMaxSize().background(cream).padding(12.dp)) {
        if (!embedded) Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.Outlined.ArrowBack, null, tint = green) }
            Column(Modifier.weight(1f)) {
                Text("التطعيمات اليدوية • " + categoryLabel, color = ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Text("تسجيل فردي مرتبط بملف الحيوان", color = muted, fontSize = 11.sp)
            }
        }
        val selected = animal
        if (selected == null) {
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, line)) {
                Text("لا يوجد حيوان نشط محدد في قسم " + categoryLabel + ".", color = muted, modifier = Modifier.padding(14.dp))
            }
        } else {
            val weightText = selected.weightKg?.let { "%.1f كغ".format(java.util.Locale.US, it) } ?: "غير مسجل"
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, line)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("الحيوان المحدد", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(selected.tag + " • " + selected.kind + " • " + categoryLabel, color = green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("السلالة: " + selected.breed.ifBlank { "غير محددة" } + " • العمر: " + herdAnimalAgeLabel(selected), color = muted, fontSize = 11.sp)
                            Text("الوزن: " + weightText + " • الحالة: " + selected.productionState.ifBlank { "غير محددة" }, color = muted, fontSize = 11.sp)
                            if (selected.motherTag.isNotBlank()) Text("الأم: " + selected.motherTag, color = muted, fontSize = 11.sp)
                        }
                    }
                }
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, line)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("تسجيل تطعيم أو معالجة يدوية", color = ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                OutlinedTextField(vaccine, {}, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(), label = { Text("نوع التطعيم أو المعالجة *") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    vaccines.forEach { v -> DropdownMenuItem(text = { Text(v) }, onClick = { vaccine = v; expanded = false }) }
                                }
                            }
                            if (vaccine == "لقاح أو علاج آخر") OutlinedTextField(custom, { custom = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الاسم") })
                            MawashiDatePickerField(date, { date = it }, "تاريخ إعطاء الجرعة *", Modifier.fillMaxWidth())
                            OutlinedTextField(dose, { dose = it }, modifier = Modifier.fillMaxWidth(), label = { Text("رقم / نوع الجرعة") })
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                OutlinedTextField(qty, { qty = it }, modifier = Modifier.weight(1f), label = { Text("الكمية") })
                                OutlinedTextField(unit, { unit = it }, modifier = Modifier.weight(1f), label = { Text("الوحدة") })
                            }
                            OutlinedTextField(route, { route = it }, modifier = Modifier.fillMaxWidth(), label = { Text("طريقة الإعطاء") })
                            TextButton(onClick = { details = !details }) { Text(if (details) "إخفاء التفاصيل" else "▸ تفاصيل إضافية", color = green) }
                            if (details) {
                                OutlinedTextField(product, { product = it }, modifier = Modifier.fillMaxWidth(), label = { Text("المنتج / الشركة / التشغيلة") })
                                OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات") }, minLines = 2)
                            }
                        }
                    }
                }
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, line)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("موعد الجرعة أو المتابعة القادمة", fontWeight = FontWeight.Bold, color = ink)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(nextOn, { nextOn = it; if (!it) nextDate = "" }); Text("تحديد موعد قادم")
                            }
                            if (nextOn) {
                                MawashiDatePickerField(nextDate, { nextDate = it }, "التاريخ القادم", Modifier.fillMaxWidth())
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(alarm, { alarm = it }); Text("تفعيل التنبيه قبل الموعد بثلاثة أيام")
                                }
                            }
                        }
                    }
                }
                item {
                    Button(onClick = {
                        val actualDate = runCatching { LocalDate.parse(date) }.getOrNull()
                        val reminderDate = if (nextOn && alarm) runCatching { LocalDate.parse(nextDate) }.getOrNull() else null
                        val name = if (vaccine == "لقاح أو علاج آخر") custom.trim() else vaccine.trim()
                        when {
                            name.isBlank() -> Toast.makeText(context, "حدد نوع التطعيم أو المعالجة", Toast.LENGTH_SHORT).show()
                            actualDate == null || actualDate.isAfter(LocalDate.now()) -> Toast.makeText(context, "تاريخ الجرعة غير صحيح", Toast.LENGTH_SHORT).show()
                            nextOn && alarm && reminderDate == null -> Toast.makeText(context, "حدد موعد المتابعة القادمة", Toast.LENGTH_SHORT).show()
                            reminderDate != null && reminderDate.isBefore(actualDate) -> Toast.makeText(context, "الموعد القادم يسبق الجرعة الحالية", Toast.LENGTH_SHORT).show()
                            else -> {
                                val old = readHerdCare(context)
                                val duplicate = old.any { it.tag.equals(selected.tag, true) && it.kind == "تطعيمات يدوية" && it.title == name && it.date == actualDate.toString() && it.completed }
                                if (duplicate) Toast.makeText(context, "هذا السجل موجود للحيوان في التاريخ نفسه", Toast.LENGTH_LONG).show()
                                else {
                                    val detail = listOf("الجرعة: " + dose, "الكمية: " + qty + " " + unit, "طريقة الإعطاء: " + route, "المنتج: " + product, "ملاحظات: " + notes).filter { it.substringAfter(": ").isNotBlank() }.joinToString(" • ")
                                    val additions = mutableListOf(HerdCareReminder(UUID.randomUUID().toString(), selected.tag, "تطعيمات يدوية", name, actualDate.toString(), detail, true))
                                    if (reminderDate != null) additions += HerdCareReminder(UUID.randomUUID().toString(), selected.tag, "تطعيمات يدوية", name + " • الجرعة القادمة", reminderDate.toString(), "تذكير بالجرعة أو المتابعة القادمة. " + detail, false)
                                    runCatching {
                                        saveHerdCare(context, old + additions)
                                        HerdCareNotifications.rescheduleFromStorage(context)
                                    }.onSuccess {
                                        records = readHerdCare(context).filter { it.tag.equals(selected.tag, true) && it.kind == "تطعيمات يدوية" }.sortedByDescending { it.date }
                                        Toast.makeText(context, "تم حفظ سجل " + name + " للحيوان " + selected.tag, Toast.LENGTH_LONG).show()
                                        vaccine = ""; custom = ""; date = LocalDate.now().toString(); dose = "الجرعة الأولى"
                                        qty = ""; product = ""; notes = ""; nextDate = ""; nextOn = false; details = false
                                    }.onFailure { Toast.makeText(context, "تعذر حفظ السجل الصحي", Toast.LENGTH_LONG).show() }
                                }
                            }
                        }
                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) {
                        Text("حفظ في السجل الصحي للحيوان")
                    }
                }
                item {
                    Text("السجل اليدوي السابق", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (records.isEmpty()) Text("لا توجد سجلات يدوية لهذا الحيوان بعد.", color = muted, fontSize = 11.sp)
                }
                items(records, key = { it.id }) { record ->
                    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, line)) {
                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(record.title, color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("التاريخ: " + record.date + " • " + if (record.completed) "تم إعطاؤه" else "موعد قادم", color = green, fontSize = 11.sp)
                            if (record.notes.isNotBlank()) Text(record.notes, color = muted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
