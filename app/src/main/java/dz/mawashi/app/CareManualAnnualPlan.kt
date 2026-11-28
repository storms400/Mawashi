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

@Composable
internal fun CareManualAnnualPlanScreen(modifier: Modifier, back: () -> Unit) {
    val context = LocalContext.current
    var animals by remember { mutableStateOf(loadHerd(context).filter { it.lifecycleStatus != "مؤرشف" }) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    var vaccine by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(7).toString()) }
    var dose by rememberSaveable { mutableStateOf("الجرعة الأولى") }
    var notes by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("الكل") }
    val visible = animals.filter { animal ->
        when (filter) {
            "الحملان" -> animal.kind.contains("حمل") || animal.kind.contains("رخلة")
            "النعاج الجافة" -> animal.kind == "نعجة" && animal.productionState == "نعجة جافة"
            "النعاج الحوامل" -> animal.kind == "نعجة" && animal.productionState == "نعجة حامل"
            "النعاج المرضعة" -> animal.kind == "نعجة" && animal.productionState == "نعجة مرضعة"
            "الكباش" -> animal.kind == "كبش" || animal.kind.contains("فحل")
            else -> true
        }
    }
    Column(modifier.fillMaxSize().background(Color(0xFFF7F3EA)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.Outlined.ArrowBack, contentDescription = "رجوع", tint = Color(0xFF526B55)) }
            Column(Modifier.weight(1f)) {
                Text("🧤 النظام السنوي اليدوي", color = Color(0xFF27332A), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("أنشئ خطة التطعيمات والمواعيد التي تختارها بنفسك", color = Color(0xFF778078), fontSize = 11.sp)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 22.dp)) {
            item {
                OutlinedTextField(vaccine, { vaccine = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اسم التطعيم أو الإجراء الصحي") }, singleLine = true)
            }
            item {
                MawashiDatePickerField(date, { date = it }, "تاريخ التنفيذ", Modifier.fillMaxWidth())
            }
            item {
                Text("نوع الجرعة", color = Color(0xFF27332A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("الجرعة الأولى", "جرعة معززة", "جرعة سنوية").forEach { value ->
                        FilterChip(selected = dose == value, onClick = { dose = value }, label = { Text(value, fontSize = 10.sp) })
                    }
                }
            }
            item {
                OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الجرعة / الفاصل / ملاحظات (اختياري)") }, minLines = 2)
            }
            item {
                Text("اختر الفئة المستهدفة", color = Color(0xFF27332A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("الكل", "الحملان", "النعاج الجافة", "النعاج الحوامل", "النعاج المرضعة", "الكباش").take(3).forEach { value ->
                        FilterChip(selected = filter == value, onClick = { filter = value; selected = emptySet() }, label = { Text(value, fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("النعاج الحوامل", "النعاج المرضعة", "الكباش").forEach { value ->
                        FilterChip(selected = filter == value, onClick = { filter = value; selected = emptySet() }, label = { Text(value, fontSize = 10.sp) })
                    }
                }
                Text("يمكنك تحديد حيوانات بعينها أو اختيار الفئة كاملة.", color = Color(0xFF778078), fontSize = 10.sp)
                TextButton(onClick = { selected = if (selected.size == visible.size) emptySet() else visible.map { it.tag }.toSet() }) {
                    Text(if (visible.isNotEmpty() && selected.size == visible.size) "إلغاء تحديد الفئة" else "تحديد جميع أفراد الفئة")
                }
            }
            items(visible, key = { it.tag }) { animal ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFE8E4DA))) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = animal.tag in selected, onCheckedChange = { checked -> selected = if (checked) selected + animal.tag else selected - animal.tag })
                        Column(Modifier.weight(1f)) {
                            Text("🐑 ${animal.tag} • ${animal.kind}", color = Color(0xFF27332A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(animal.productionState, color = Color(0xFF778078), fontSize = 10.sp)
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        val validDate = runCatching { LocalDate.parse(date) }.getOrNull()
                        val targets = animals.filter { it.tag in selected }
                        if (vaccine.isBlank()) Toast.makeText(context, "أدخل اسم التطعيم أولاً", Toast.LENGTH_SHORT).show()
                        else if (validDate == null) Toast.makeText(context, "تحقق من التاريخ", Toast.LENGTH_SHORT).show()
                        else if (targets.isEmpty()) Toast.makeText(context, "حدد حيواناً واحداً على الأقل", Toast.LENGTH_SHORT).show()
                        else {
                            val additions = targets.map { animal ->
                                HerdCareReminder(
                                    id = UUID.randomUUID().toString(),
                                    tag = animal.tag,
                                    kind = "تطعيمات يدوية",
                                    title = vaccine.trim() + " • " + dose,
                                    date = validDate.toString(),
                                    notes = notes.trim(),
                                    completed = false
                                )
                            }
                            runCatching {
                                saveHerdCare(context, readHerdCare(context) + additions)
                                HerdCareNotifications.rescheduleFromStorage(context)
                            }.onSuccess {
                                Toast.makeText(context, "تم حفظ الخطة لـ ${targets.size} حيواناً", Toast.LENGTH_LONG).show()
                                vaccine = ""; notes = ""; selected = emptySet()
                            }.onFailure {
                                Toast.makeText(context, "تعذر حفظ الخطة", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF526B55))
                ) { Text("حفظ الخطة والتذكيرات") }
            }
        }
    }
}
