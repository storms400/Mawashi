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
import androidx.compose.material.icons.outlined.Search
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
@Composable internal fun CareManualAnnualPlanScreen(modifier:Modifier,back:()->Unit){
 val c=LocalContext.current;var animals by remember{mutableStateOf(loadHerd(c).filter{it.lifecycleStatus!="مؤرشف"})}
 var program by rememberSaveable{mutableStateOf("الحملان")};var search by rememberSaveable{mutableStateOf("")};var chosen by remember{mutableStateOf(setOf<String>())}
 var vaccine by rememberSaveable{mutableStateOf("")};var custom by rememberSaveable{mutableStateOf("")};var date by rememberSaveable{mutableStateOf(LocalDate.now().toString())}
 var dose by rememberSaveable{mutableStateOf("الجرعة الأولى")};var qty by rememberSaveable{mutableStateOf("")};var unit by rememberSaveable{mutableStateOf("مل")};var route by rememberSaveable{mutableStateOf("حسب تعليمات المنتج")}
 var product by rememberSaveable{mutableStateOf("")};var notes by rememberSaveable{mutableStateOf("")};var details by rememberSaveable{mutableStateOf(false)}
 var nextOn by rememberSaveable{mutableStateOf(false)};var nextDate by rememberSaveable{mutableStateOf("")};var alarm by rememberSaveable{mutableStateOf(true)}
 var pe by remember{mutableStateOf(false)};var ve by remember{mutableStateOf(false)}
 val programs=listOf("الحملان","النعاج الجافة","النعاج الحوامل","النعاج المرضعة","الكباش");val vaccines=listOf("التسمم المعوي","الباستريلا / التسمم الدموي","جدري الأغنام","الحمى القلاعية","طاعون المجترات الصغيرة","الحمى المالطية","لقاح آخر")
 fun belongs(a:HerdAnimal)=when(program){ "الحملان"->a.kind.contains("حمل")||a.kind.contains("رخلة")||a.ageMonths<=6;"النعاج الجافة"->a.kind=="نعجة"&&a.productionState.contains("جافة");"النعاج الحوامل"->a.kind=="نعجة"&&a.productionState.contains("حامل");"النعاج المرضعة"->a.kind=="نعجة"&&a.productionState.contains("مرضعة");"الكباش"->a.kind=="كبش"||a.kind.contains("فحل");else->false}
 val active=animals.filter{it.lifecycleStatus!="مؤرشف"};val shown=active.filter{belongs(it)&&(search.isBlank()||it.tag.contains(search,true))};val picked=active.filter{it.tag in chosen}
 val cream=Color(0xFFF7F3EA);val ink=Color(0xFF27332A);val green=Color(0xFF526B55);val muted=Color(0xFF778078);val line=Color(0xFFE8E4DA)
 Column(modifier.fillMaxSize().background(cream).padding(14.dp)){Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=back){Icon(Icons.Outlined.ArrowBack,null,tint=green)};Column(Modifier.weight(1f)){Text("🧤 تسجيل تطعيم يدوي",color=ink,fontSize=19.sp,fontWeight=FontWeight.ExtraBold);Text("بطاقة موحدة لتسجيل الجرعات",color=muted,fontSize=11.sp)}}
 LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp),contentPadding=PaddingValues(bottom=24.dp)){
 item{Surface(color=Color.White,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,line)){Column(Modifier.padding(12.dp)){Text("1 • البرنامج",fontWeight=FontWeight.Bold,color=ink);ExposedDropdownMenuBox(pe,{pe=it}){OutlinedTextField(program,{},readOnly=true,modifier=Modifier.fillMaxWidth().menuAnchor(),label={Text("الفئة")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(pe)});ExposedDropdownMenu(pe,{pe=false}){programs.forEach{p->DropdownMenuItem(text={Text(p)},onClick={program=p;chosen=emptySet();pe=false})}}}}}}
 item{Surface(color=Color.White,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,line)){Column(Modifier.padding(12.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text("2 • الحيوانات",fontWeight=FontWeight.Bold,color=ink,modifier=Modifier.weight(1f));Text("${chosen.size} محدد",color=green)};OutlinedTextField(search,{search=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("بحث برقم الحيوان")},leadingIcon={Icon(Icons.Outlined.Search,null)});Row{TextButton(onClick={chosen=chosen+shown.map{it.tag}}){Text("تحديد الظاهر",color=green)};TextButton(onClick={chosen=emptySet()}){Text("إلغاء",color=green)}}}}}
 items(shown,key={it.tag}){a->Surface(color=Color.White,shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,line),modifier=Modifier.clickable{chosen=if(a.tag in chosen)chosen-a.tag else chosen+a.tag}){Row(Modifier.padding(9.dp),verticalAlignment=Alignment.CenterVertically){Checkbox(a.tag in chosen,{v->chosen=if(v)chosen+a.tag else chosen-a.tag});Column(Modifier.weight(1f)){Text("🐑 ${a.tag} • ${a.kind}",color=ink,fontWeight=FontWeight.Bold);Text("${a.productionState} • ${a.ageMonths} شهر",color=muted,fontSize=10.sp)}}}}
 item{Surface(color=Color.White,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,line)){Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Text("3 • بيانات التطعيم",fontWeight=FontWeight.Bold,color=ink);ExposedDropdownMenuBox(ve,{ve=it}){OutlinedTextField(vaccine,{},readOnly=true,modifier=Modifier.fillMaxWidth().menuAnchor(),label={Text("اسم اللقاح *")},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(ve)});ExposedDropdownMenu(ve,{ve=false}){vaccines.forEach{v->DropdownMenuItem(text={Text(v)},onClick={vaccine=v;ve=false})}}};if(vaccine=="لقاح آخر")OutlinedTextField(custom,{custom=it},modifier=Modifier.fillMaxWidth(),label={Text("اسم اللقاح")});MawashiDatePickerField(date,{date=it},"تاريخ التطعيم *",Modifier.fillMaxWidth());OutlinedTextField(dose,{dose=it},modifier=Modifier.fillMaxWidth(),label={Text("نوع الجرعة")});Row{OutlinedTextField(qty,{qty=it},modifier=Modifier.weight(1f),label={Text("الكمية")});OutlinedTextField(unit,{unit=it},modifier=Modifier.weight(1f),label={Text("الوحدة")})};OutlinedTextField(route,{route=it},modifier=Modifier.fillMaxWidth(),label={Text("طريقة الإعطاء")});TextButton(onClick={details=!details}){Text(if(details)"إخفاء التفاصيل"else"▸ تفاصيل إضافية",color=green)};if(details){OutlinedTextField(product,{product=it},modifier=Modifier.fillMaxWidth(),label={Text("المنتج / الشركة")});OutlinedTextField(notes,{notes=it},modifier=Modifier.fillMaxWidth(),label={Text("ملاحظات")},minLines=2)}}}}
 item{Surface(color=Color.White,shape=RoundedCornerShape(15.dp),border=BorderStroke(1.dp,line)){Column(Modifier.padding(12.dp)){Text("4 • الجرعة القادمة",fontWeight=FontWeight.Bold,color=ink);Row(verticalAlignment=Alignment.CenterVertically){Checkbox(nextOn,{nextOn=it;if(!it)nextDate=""});Text("تحديد موعد متابعة")};if(nextOn){MawashiDatePickerField(nextDate,{nextDate=it},"موعد الجرعة القادمة",Modifier.fillMaxWidth());Row(verticalAlignment=Alignment.CenterVertically){Checkbox(alarm,{alarm=it});Text("تفعيل التنبيه")}}}}}
 item{Button(onClick={val d=runCatching{LocalDate.parse(date)}.getOrNull();val nd=if(nextOn&&alarm)runCatching{LocalDate.parse(nextDate)}.getOrNull()else null;val name=if(vaccine=="لقاح آخر")custom.trim()else vaccine.trim()
 if(picked.isEmpty())Toast.makeText(c,"حدد حيواناً",Toast.LENGTH_SHORT).show()else if(name.isBlank())Toast.makeText(c,"حدد اسم اللقاح",Toast.LENGTH_SHORT).show()else if(d==null||d.isAfter(LocalDate.now()))Toast.makeText(c,"تاريخ غير صحيح",Toast.LENGTH_SHORT).show()else if(nextOn&&alarm&&nd==null)Toast.makeText(c,"حدد موعد الجرعة القادمة",Toast.LENGTH_SHORT).show()else if(nd!=null&&nd.isBefore(d))Toast.makeText(c,"الموعد القادم قبل الجرعة الحالية",Toast.LENGTH_SHORT).show()else{val old=readHerdCare(c);val dup=picked.any{a->old.any{r->r.tag==a.tag&&r.kind=="تطعيمات يدوية"&&r.title==name&&r.date==d.toString()&&r.completed}};if(dup)Toast.makeText(c,"تسجيل مشابه لبعض الحيوانات موجود",Toast.LENGTH_LONG).show()else{val detail=listOf("الجرعة: $dose","الكمية: $qty $unit","طريقة الإعطاء: $route","المنتج: $product","ملاحظات: $notes").filter{it.substringAfter(": ").isNotBlank()}.joinToString(" • ");val adds=picked.flatMap{a->listOf(HerdCareReminder(UUID.randomUUID().toString(),a.tag,"تطعيمات يدوية",name,d.toString(),detail,true))+if(nd!=null)listOf(HerdCareReminder(UUID.randomUUID().toString(),a.tag,"تطعيمات يدوية","$name • الجرعة القادمة",nd.toString(),"تذكير بالجرعة القادمة. $detail",false))else emptyList()};runCatching{saveHerdCare(c,old+adds);HerdCareNotifications.rescheduleFromStorage(c)}.onSuccess{Toast.makeText(c,"تم تسجيل التطعيم لـ ${picked.size} حيوان",Toast.LENGTH_LONG).show();chosen=emptySet();vaccine="";custom="";qty="";product="";notes="";nextDate="";nextOn=false;details=false;animals=loadHerd(c).filter{it.lifecycleStatus!="مؤرشف"}}.onFailure{Toast.makeText(c,"تعذر حفظ التطعيم",Toast.LENGTH_LONG).show()}}}},modifier=Modifier.fillMaxWidth(),enabled=chosen.isNotEmpty(),colors=ButtonDefaults.buttonColors(containerColor=green)){Text("حفظ التطعيم • ${chosen.size} حيوان")}}
 }
 }
}