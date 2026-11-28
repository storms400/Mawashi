package dz.mawashi.app

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
internal fun CareManualAnnualPlanScreen(modifier: Modifier, back: () -> Unit) {
    val context = LocalContext.current
    val animals = remember { loadHerd(context).filter { it.lifecycleStatus != "مؤرشف" }.sortedBy { it.tag } }
    var selectedTag by rememberSaveable { mutableStateOf("") }
    var vaccine by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var dose by rememberSaveable { mutableStateOf("") }
    var route by rememberSaveable { mutableStateOf("حسب تعليمات المنتج") }
    var repeat by rememberSaveable { mutableStateOf("مرة واحدة") }
    var interval by rememberSaveable { mutableStateOf("") }
    var nextDate by rememberSaveable { mutableStateOf("") }
    var product by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var completed by rememberSaveable { mutableStateOf(false) }
    var expandedAnimal by remember { mutableStateOf(false) }
    var expandedVaccine by remember { mutableStateOf(false) }
    val animal = animals.firstOrNull { it.tag == selectedTag }
    val options = listOf(
        "التسمم المعوي","الباستريلا / التسمم الدموي","جدري الأغنام","الحمى القلاعية",
        "طاعون المجترات الصغيرة","الحمى المالطية","الديدان الداخلية (المعدية والمعوية والرئوية)",
        "ديدان الكبد (Fasciola)","الطفيليات الخارجية (القراد، الجرب، القمل)"
    )
    val cream = Color(0xFFF7F3EA); val ink = Color(0xFF27332A); val green = Color(0xFF526B55); val muted = Color(0xFF778078); val line = Color(0xFFE8E4DA)
    Column(modifier.fillMaxSize().background(cream).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.Outlined.ArrowBack, contentDescription = "رجوع", tint = green) }
            Column(Modifier.weight(1f)) {
                Text("🧤 النظام السنوي اليدوي", color = ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("اختر حيواناً واحداً وأنشئ خطة خاصة به", color = muted, fontSize = 11.sp)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Text("1 • اختر الحيوان من القطيع", color = ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                ExposedDropdownMenuBox(expanded = expandedAnimal, onExpandedChange = { expandedAnimal = it }) {
                    OutlinedTextField(selectedTag, { }, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(), label = { Text("رقم الحيوان") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedAnimal) })
                    ExposedDropdownMenu(expanded = expandedAnimal, onDismissRequest = { expandedAnimal = false }) {
                        animals.forEach { a -> DropdownMenuItem(text = { Text("${a.tag} • ${a.kind} • ${a.productionState}") }, onClick = { selectedTag = a.tag; expandedAnimal = false }) }
                    }
                }
            }
            if (animal != null) item {
                Surface(color = Color.White, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp,line)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("بطاقة الحيوان • ${animal.tag}", color = ink, fontWeight = FontWeight.ExtraBold)
                        Text("النوع: ${animal.kind}   •   الحالة: ${animal.productionState}", color = muted, fontSize = 12.sp)
                        Text("العمر: ${animal.ageMonths} شهر   •   الوزن: ${animal.weightKg?.let { "${it} كغ" } ?: "غير مسجل"}", color = muted, fontSize = 12.sp)
                        Text("السلالة: ${animal.breed}   •   الحالة الصحية: ${animal.health}", color = muted, fontSize = 12.sp)
                        if (animal.kind == "نعجة") Text("الحمل: ${animal.pregnancyStage}   •   عدد الأجنة: ${animal.fetusCount}", color = muted, fontSize = 12.sp)
                        Text("نظام التطعيمات السنوي", color = green, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
            item {
                Text("2 • سجل التطعيم أو العلاج الوقائي", color = ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                ExposedDropdownMenuBox(expanded = expandedVaccine, onExpandedChange = { expandedVaccine = it }) {
                    OutlinedTextField(vaccine, { }, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(), label = { Text("نوع التطعيم أو العلاج") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedVaccine) })
                    ExposedDropdownMenu(expanded = expandedVaccine, onDismissRequest = { expandedVaccine = false }) {
                        options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { vaccine = option; expandedVaccine = false }) }
                    }
                }
            }
            item { MawashiDatePickerField(date, { date = it }, "تاريخ التنفيذ أو التخطيط", Modifier.fillMaxWidth()) }
            item { OutlinedTextField(dose, { dose = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الجرعة والكمية (حسب المنتج)") }) }
            item {
                Text("طريقة الإعطاء", color = ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("تحت الجلد","عضلي","فموي","حسب تعليمات المنتج").forEach { v ->
                        FilterChip(selected = route == v, onClick = { route = v }, label = { Text(v, fontSize = 10.sp) })
                    }
                }
            }
            item {
                Text("التكرار", color = ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("مرة واحدة","جرعة معززة","دوري","حسب البرنامج البيطري").forEach { v ->
                        FilterChip(selected = repeat == v, onClick = { repeat = v }, label = { Text(v, fontSize = 10.sp) })
                    }
                }
            }
            item { OutlinedTextField(interval, { interval = it }, modifier = Modifier.fillMaxWidth(), label = { Text("فاصل التكرار بالأيام (اختياري)") }) }
            item { OutlinedTextField(nextDate, { nextDate = it }, modifier = Modifier.fillMaxWidth(), label = { Text("موعد الجرعة القادمة YYYY-MM-DD") }) }
            item { OutlinedTextField(product, { product = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم المنتج / الشركة") }) }
            item { OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ملاحظات") }, minLines = 2) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(completed, { completed = it })
                    Text(if (completed) "تم تنفيذ الجرعة" else "الجرعة مخطط لها", color = ink, fontSize = 12.sp)
                }
                Text("تنبيه: الجرعة والفاصل والتوقيت تعتمد على المنتج والحالة الصحية وتعليمات الطبيب البيطري؛ لا تستخدم جرعات موحدة.", color = muted, fontSize = 11.sp)
            }
            item {
                Button(onClick = {
                    val parsed = runCatching { LocalDate.parse(date) }.getOrNull()
                    val parsedNext = if (nextDate.isBlank()) null else runCatching { LocalDate.parse(nextDate) }.getOrNull()
                    if (animal == null) Toast.makeText(context,"اختر الحيوان أولاً",Toast.LENGTH_SHORT).show()
                    else if (vaccine.isBlank()) Toast.makeText(context,"اختر نوع التطعيم أو العلاج",Toast.LENGTH_SHORT).show()
                    else if (parsed == null || (nextDate.isNotBlank() && parsedNext == null)) Toast.makeText(context,"تحقق من صيغة التاريخ YYYY-MM-DD",Toast.LENGTH_SHORT).show()
                    else {
                        val detail = listOf("الجرعة: $dose","طريقة الإعطاء: $route","التكرار: $repeat","الفاصل: $interval","الموعد التالي: $nextDate","المنتج: $product","ملاحظات: $notes").filter { it.substringAfter(": ").isNotBlank() }.joinToString(" • ")
                        val existing = readHerdCare(context)
                        val entry = HerdCareReminder(UUID.randomUUID().toString(),animal.tag,"تطعيمات يدوية",vaccine,parsed.toString(),detail,completed)
                        val all = existing + entry + (if (parsedNext != null && !completed) listOf(HerdCareReminder(UUID.randomUUID().toString(),animal.tag,"تطعيمات يدوية", "$vaccine • موعد الجرعة القادمة",parsedNext.toString(),"تذكير بالجرعة التالية. $detail",false)) else emptyList())
                        runCatching { saveHerdCare(context,all); HerdCareNotifications.rescheduleFromStorage(context) }.onSuccess {
                            Toast.makeText(context,"حُفظت الخطة للحيوان ${animal.tag}",Toast.LENGTH_LONG).show()
                            vaccine=""; dose=""; interval=""; nextDate=""; product=""; notes=""; completed=false
                        }.onFailure { Toast.makeText(context,"تعذر حفظ الخطة",Toast.LENGTH_LONG).show() }
                    }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) { Text("حفظ الخطة لهذا الحيوان") }
            }
        }
    }
}
