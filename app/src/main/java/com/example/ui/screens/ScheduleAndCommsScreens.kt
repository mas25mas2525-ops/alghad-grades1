package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppTab
import com.example.data.model.SchoolData
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.data.model.getSubject
import com.example.ui.components.BadgeStyle
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.TextSecondary

// ==================== EXAMS ====================
@Composable
fun ExamsScreen(
    data: SchoolData,
    session: UserSession,
    parentMode: Boolean,
    onAddExam: (String, String, String, String, String, String, String, String) -> Unit,
    onDeleteExam: (String) -> Unit
) {
    val isAdmin = session.role == UserRole.ADMIN && !parentMode
    var showAdd by remember { mutableStateOf(false) }

    val list = if (parentMode && session.role == UserRole.PARENT) {
        val st = data.getStudent(session.id)
        data.exams.filter {
            st != null && (it.gradeId.isBlank() || it.gradeId == st.gradeId) && (it.section.isBlank() || it.section == st.section)
        }
    } else data.exams
    val sorted = list.sortedBy { it.date }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("جدول الامتحانات (${sorted.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
            if (isAdmin) {
                Button(onClick = { showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة")
                }
            } else {
                StatusBadge("عرض فقط", BadgeStyle.WARN)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (sorted.isEmpty()) {
            EmptyStateBox("لا توجد مواعيد امتحانات مسجلة")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sorted.forEach { ex ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge("${data.getGradeName(ex.gradeId)} — ${ex.section.ifBlank { "الكل" }}", BadgeStyle.INFO)
                                Text(data.getSubject(ex.subjectId)?.name ?: "مادة", style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                                Text("${ex.day} • ${ex.date} • ${ex.time}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                if (ex.room.isNotBlank() || ex.notes.isNotBlank()) {
                                    Text("${ex.room} ${ex.notes}".trim(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteExam(ex.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var gradeId by remember { mutableStateOf(data.grades.firstOrNull()?.id.orEmpty()) }
        var sec by remember { mutableStateOf("") }
        var subId by remember { mutableStateOf(data.subjects.firstOrNull()?.id.orEmpty()) }
        var date by remember { mutableStateOf("2027-01-15") }
        var day by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("08:30 ص") }
        var room by remember { mutableStateOf("قاعة 1") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة موعد امتحان جديد") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField("الصف", data.getGradeName(gradeId), data.grades.map { it.id to it.name }, { gradeId = it; sec = "" })
                    SimpleDropdownField("الشعبة", if (sec.isBlank()) "كل الشعب" else sec, listOf("" to "كل الشعب") + (data.grades.find { it.id == gradeId }?.sections.orEmpty().map { it to it }), { sec = it })
                    SimpleDropdownField("المادة", data.getSubject(subId)?.name ?: "-", data.subjects.map { it.id to it.name }, { subId = it })
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("اليوم (اتركه فارغاً للحساب التلقائي)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("الوقت") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("القاعة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onAddExam(gradeId, sec, subId, date, day, time, room, notes); showAdd = false }) { Text("حفظ") } },
            dismissButton = { OutlinedButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== HOMEWORK ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeworkScreen(
    data: SchoolData,
    session: UserSession,
    parentMode: Boolean,
    onAddHomework: (String, String, String, String, String, String) -> Unit,
    onDeleteHomework: (String) -> Unit
) {
    val canEdit = !parentMode && (session.role == UserRole.ADMIN || session.role == UserRole.TEACHER)
    var showAdd by remember { mutableStateOf(false) }

    val list = if (parentMode && session.role == UserRole.PARENT) {
        val st = data.getStudent(session.id)
        data.homework.filter {
            st != null && (it.gradeId.isBlank() || it.gradeId == st.gradeId) && (it.section.isBlank() || it.section == st.section)
        }.reversed()
    } else data.homework.reversed()

    SectionContainerCard(borderTopColor = AccentSky) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("الواجبات البيتية (${list.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
            if (canEdit) {
                Button(onClick = { showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة")
                }
            } else StatusBadge("عرض فقط", BadgeStyle.WARN)
        }
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) {
            EmptyStateBox("لا توجد واجبات حالياً")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { hw ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    StatusBadge(data.getSubject(hw.subjectId)?.name ?: "مادة", BadgeStyle.INFO)
                                    StatusBadge("${data.getGradeName(hw.gradeId)} — ${hw.section.ifBlank { "الكل" }}", BadgeStyle.PASS)
                                }
                                if (canEdit) IconButton(onClick = { onDeleteHomework(hw.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                            }
                            Text(hw.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                            if (hw.details.isNotBlank()) Text(hw.details, style = MaterialTheme.typography.bodyMedium)
                            Text("آخر موعد: ${hw.dueDate} • ${hw.teacherName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var gradeId by remember { mutableStateOf(data.grades.firstOrNull()?.id.orEmpty()) }
        var sec by remember { mutableStateOf("") }
        var subId by remember { mutableStateOf(data.subjects.firstOrNull()?.id.orEmpty()) }
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        var due by remember { mutableStateOf("2027-01-08") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة واجب بيتي") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField("الصف", data.getGradeName(gradeId), data.grades.map { it.id to it.name }, { gradeId = it; sec = "" })
                    SimpleDropdownField("الشعبة", if (sec.isBlank()) "كل الشعب" else sec, listOf("" to "كل الشعب") + (data.grades.find { it.id == gradeId }?.sections.orEmpty().map { it to it }), { sec = it })
                    SimpleDropdownField("المادة", data.getSubject(subId)?.name ?: "-", data.subjects.map { it.id to it.name }, { subId = it })
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان الواجب") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("تفاصيل الواجب") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("آخر موعد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onAddHomework(gradeId, sec, subId, title, details, due); showAdd = false }) { Text("نشر") } },
            dismissButton = { OutlinedButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== ANNOUNCEMENTS ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnnouncementsScreen(
    data: SchoolData,
    session: UserSession,
    onAddAnnouncement: (String, String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    val canEdit = session.role == UserRole.ADMIN || session.role == UserRole.TEACHER
    var showAdd by remember { mutableStateOf(false) }

    SectionContainerCard(borderTopColor = GoldAccent) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("تبليغات الإدارة (${data.announcements.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
            if (canEdit) Button(onClick = { showAdd = true }) { Text("+ إرسال تبليغ") }
        }
        Spacer(Modifier.height(12.dp))
        if (data.announcements.isEmpty()) {
            EmptyStateBox("لا توجد تبليغات حالياً")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                data.announcements.reversed().forEach { ann ->
                    val style = when (ann.priority) {
                        "عاجل" -> BadgeStyle.FAIL
                        "مهم" -> BadgeStyle.WARN
                        else -> BadgeStyle.INFO
                    }
                    val target = when {
                        ann.targetStudentName.isNotBlank() -> "ولي أمر: ${ann.targetStudentName}"
                        ann.targetGrade.isNotBlank() -> data.getGradeName(ann.targetGrade)
                        else -> "لكل المدرسة"
                    }
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    StatusBadge(ann.priority, style)
                                    StatusBadge(target, BadgeStyle.INFO)
                                }
                                if (canEdit) IconButton(onClick = { onDeleteAnnouncement(ann.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                            }
                            Text(ann.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                            Text(ann.body, style = MaterialTheme.typography.bodyMedium)
                            Text(ann.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var prio by remember { mutableStateOf("مهم") }
        var targetGrade by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إرسال تبليغ لأولياء الأمور") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان التبليغ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("الأهمية", prio, listOf("مهم" to "مهم", "عاجل" to "عاجل", "عام" to "عام"), { prio = it })
                    SimpleDropdownField("الفئة", if (targetGrade.isBlank()) "لكل المدرسة" else data.getGradeName(targetGrade), listOf("" to "لكل المدرسة") + data.grades.map { it.id to it.name }, { targetGrade = it })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("نص التبليغ") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onAddAnnouncement(title, body, prio, targetGrade); showAdd = false }) { Text("نشر") } },
            dismissButton = { OutlinedButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== RECEIVED ANNOUNCEMENTS (TEACHER & PARENT) ====================
@Composable
fun ReceivedAnnouncementsScreen(
    data: SchoolData,
    session: UserSession,
    onGoToProfileDocs: () -> Unit
) {
    if (session.role == UserRole.TEACHER) {
        val priv = data.teacherMessages.filter { it.teacherId == session.id }.reversed()
        val notices = data.adminTeacherNotices.reversed()
        SectionContainerCard(borderTopColor = AccentSky) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("التبليغات الإدارية المستلمة", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                Button(onClick = onGoToProfileDocs) { Text("إرفاق أوراق") }
            }
            Spacer(Modifier.height(12.dp))
            if (priv.isNotEmpty()) {
                Text("تبليغات خاصة موجهة إليك", style = MaterialTheme.typography.titleMedium, color = GoldAccent)
                Spacer(Modifier.height(6.dp))
                priv.forEach { m ->
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = GoldLight.copy(alpha = 0.55f)), border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusBadge("تبليغ خاص", BadgeStyle.WARN)
                            Text(m.title, style = MaterialTheme.typography.titleMedium)
                            Text(m.body, style = MaterialTheme.typography.bodyMedium)
                            Text(m.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            notices.forEach { n ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusBadge("تعميم إداري", BadgeStyle.INFO)
                        Text(n.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                        Text(n.body, style = MaterialTheme.typography.bodyMedium)
                        Text("${n.date}" + if (n.deadline.isNotBlank()) " • آخر موعد: ${n.deadline}" else "", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        OutlinedButton(onClick = onGoToProfileDocs) { Text("إرفاق رد / مستند") }
                    }
                }
            }
        }
    } else {
        val st = data.getStudent(session.id)
        val list = data.announcements.filter { ann ->
            if (ann.targetStudentId.isNotBlank()) ann.targetStudentId == session.id
            else ann.targetGrade.isBlank() || (st != null && ann.targetGrade == st.gradeId)
        }.reversed()
        SectionContainerCard(borderTopColor = PrimaryTeal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تبليغات إدارة المدرسة", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
                StatusBadge("عرض فقط", BadgeStyle.WARN)
            }
            Spacer(Modifier.height(12.dp))
            if (list.isEmpty()) EmptyStateBox("لا توجد تبليغات")
            else list.forEach { ann ->
                val style = when (ann.priority) { "عاجل" -> BadgeStyle.FAIL; "مهم" -> BadgeStyle.WARN; else -> BadgeStyle.INFO }
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusBadge(ann.priority, style)
                        Text(ann.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                        Text(ann.body, style = MaterialTheme.typography.bodyMedium)
                        Text(ann.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

// ==================== SCIENTIFIC NOTICES ====================
@Composable
fun ScientificNoticesScreen(
    data: SchoolData,
    canEdit: Boolean,
    onAdd: (String, String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("التبليغات العلمية", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            if (canEdit) Button(onClick = { showAdd = true }) { Text("+ إرسال") }
        }
        Spacer(Modifier.height(12.dp))
        data.scientificNotices.reversed().forEach { n ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusBadge(data.getGradeName(n.gradeId), BadgeStyle.INFO)
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                    Text("${n.author} • ${n.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var gradeId by remember { mutableStateOf(data.grades.firstOrNull()?.id.orEmpty()) }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إرسال تبليغ علمي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("الصف", data.getGradeName(gradeId), data.grades.map { it.id to it.name }, { gradeId = it })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("المحتوى") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onAdd(title, gradeId, body); showAdd = false }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== EVALUATIONS ====================
@Composable
fun EvaluationsScreen(
    data: SchoolData,
    session: UserSession,
    onAdd: (String, String, String, String, String) -> Unit
) {
    val canEdit = session.role != UserRole.PARENT
    var showAdd by remember { mutableStateOf(false) }
    val list = if (session.role == UserRole.PARENT) data.evaluations.filter { it.studentId == session.id } else data.evaluations

    SectionContainerCard(borderTopColor = GoldAccent) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("سجل التقييمات", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            if (canEdit) Button(onClick = { showAdd = true }) { Text("+ إضافة") }
        }
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) EmptyStateBox("لا توجد تقييمات مسجلة")
        else list.reversed().forEach { ev ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(data.getStudent(ev.studentId)?.name ?: "-", style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                    Text("السلوك: ${ev.behavior} | المشاركة: ${ev.participation} | الالتزام: ${ev.commitment}", style = MaterialTheme.typography.bodySmall)
                    if (ev.note.isNotBlank()) Text(ev.note, style = MaterialTheme.typography.bodyMedium)
                    Text(ev.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
    if (showAdd) {
        var stId by remember { mutableStateOf(data.students.firstOrNull()?.id.orEmpty()) }
        var behavior by remember { mutableStateOf("ممتاز") }
        var participation by remember { mutableStateOf("فعال") }
        var commitment by remember { mutableStateOf("منتظم") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة تقييم") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField("الطالب", data.getStudent(stId)?.name ?: "-", data.students.map { it.id to it.name }, { stId = it })
                    OutlinedTextField(value = behavior, onValueChange = { behavior = it }, label = { Text("السلوك") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = participation, onValueChange = { participation = it }, label = { Text("المشاركة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = commitment, onValueChange = { commitment = it }, label = { Text("الالتزام") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onAdd(stId, behavior, participation, commitment, note); showAdd = false }) { Text("حفظ") } },
            dismissButton = { OutlinedButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== MESSAGES ====================
@Composable
fun MessagesScreen(
    data: SchoolData,
    session: UserSession,
    onSendMessage: (String, String) -> Unit
) {
    var showCompose by remember { mutableStateOf(false) }
    val list = if (session.role == UserRole.PARENT) data.messages.filter { it.toStudentId == session.id } else data.messages
    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("المراسلة", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Button(onClick = { showCompose = true }) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("رسالة")
            }
        }
        Spacer(Modifier.height(12.dp))
        if (list.isEmpty()) EmptyStateBox("لا توجد رسائل")
        else list.reversed().forEach { m ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${m.fromName} ← ${data.getStudent(m.toStudentId)?.name ?: "الكل"}", style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                    Text(m.text, style = MaterialTheme.typography.bodyMedium)
                    Text(m.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
    if (showCompose) {
        var toId by remember { mutableStateOf(if (session.role == UserRole.PARENT) session.id else data.students.firstOrNull()?.id.orEmpty()) }
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCompose = false },
            title = { Text("إرسال رسالة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (session.role != UserRole.PARENT) {
                        SimpleDropdownField("إلى ولي أمر الطالب", data.getStudent(toId)?.name ?: "-", data.students.map { it.id to it.name }, { toId = it })
                    }
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("نص الرسالة") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onSendMessage(toId, text); showCompose = false }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { showCompose = false }) { Text("إلغاء") } }
        )
    }
}

// ==================== NEWS & LIBRARY ====================
@Composable
fun NewsScreen(data: SchoolData) {
    SectionContainerCard(borderTopColor = AccentSky) {
        Text("الأخبار والمقالات", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
        Spacer(Modifier.height(12.dp))
        data.news.reversed().forEach { n ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(n.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                    Text(n.date, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(data: SchoolData) {
    SectionContainerCard(borderTopColor = AccentSky) {
        Text("المكتبة المدرسية", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
        Spacer(Modifier.height(12.dp))
        data.library.forEach { lib ->
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusBadge(lib.category, BadgeStyle.INFO)
                    Text(lib.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                    Text(lib.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}
