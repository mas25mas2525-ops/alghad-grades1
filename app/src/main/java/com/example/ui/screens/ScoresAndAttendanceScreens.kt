package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.SchoolData
import com.example.data.model.StudentItem
import com.example.data.model.SubjectScore
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.computeDetailedScore
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.data.model.getStudentOverallResult
import com.example.data.model.getSubject
import com.example.ui.components.BadgeStyle
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryLightMint
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary
import com.example.util.todayIsoDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScoresScreen(
    data: SchoolData,
    session: UserSession,
    activeSubjectFilter: String,
    activeGradeFilter: String,
    activeSectionFilter: String,
    searchQuery: String,
    selectedStudentId: String,
    onSubjectChange: (String) -> Unit,
    onGradeChange: (String) -> Unit,
    onSectionChange: (String) -> Unit,
    onTeacherAssignmentChange: (String, String, String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectStudent: (String) -> Unit,
    onSaveScore: (String, String, SubjectScore) -> Unit,
    onSetDecision: (String, String, Int) -> Unit,
    onExportCsv: (String) -> Unit,
    onPrintResult: (String) -> Unit
) {
    val teacher = if (session.role == UserRole.TEACHER) data.teachers.find { it.id == session.id } else null
    val allowed = teacher?.assignments.orEmpty()

    if (session.role == UserRole.TEACHER && allowed.isEmpty()) {
        SectionContainerCard { EmptyStateBox("لا توجد مواد مسندة لك حالياً", "اطلب من إدارة المدرسة إسناد مادة وصف وشعبة لحسابك.") }
        return
    }

    val effSubject = activeSubjectFilter.ifBlank {
        if (session.role == UserRole.TEACHER) allowed.first().subjectId else data.subjects.firstOrNull()?.id.orEmpty()
    }
    val effGrade = activeGradeFilter.ifBlank {
        if (session.role == UserRole.TEACHER) allowed.first().gradeId else data.grades.firstOrNull()?.id.orEmpty()
    }
    val effSection = activeSectionFilter.ifBlank {
        if (session.role == UserRole.TEACHER) allowed.first().section else data.grades.find { it.id == effGrade }?.sections?.firstOrNull().orEmpty()
    }

    val q = searchQuery.trim().lowercase()
    val students = if (q.isNotEmpty()) {
        data.students.filter { "${it.name} ${data.getGradeName(it.gradeId)} ${it.section} ${it.parentUser}".lowercase().contains(q) }
    } else {
        data.students.filter { it.gradeId == effGrade && it.section == effSection }
    }
    val subject = data.getSubject(effSubject)
    val chosenStudentId = selectedStudentId.ifBlank { students.firstOrNull()?.id.orEmpty() }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionContainerCard(borderTopColor = SuccessGreen) {
            Text("إدخال وحساب الدرجات التفصيلية", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("ابحث عن طالب...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            if (session.role == UserRole.TEACHER) {
                val options = allowed.map { a ->
                    "${a.subjectId}|${a.gradeId}|${a.section}" to "${data.getSubject(a.subjectId)?.name ?: "مادة"} — ${data.getGradeName(a.gradeId)} (${a.section})"
                }
                val currentKey = "$effSubject|$effGrade|$effSection"
                SimpleDropdownField(
                    label = "المادة والصف والشعبة المسندة",
                    selectedText = options.find { it.first == currentKey }?.second ?: options.first().second,
                    options = options,
                    onSelect = { key ->
                        val parts = key.split("|")
                        if (parts.size == 3) onTeacherAssignmentChange(parts[0], parts[1], parts[2])
                    }
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField(
                        label = "المادة",
                        selectedText = subject?.name ?: "-",
                        options = data.subjects.map { it.id to it.name },
                        onSelect = onSubjectChange,
                        modifier = Modifier.weight(1.2f)
                    )
                    SimpleDropdownField(
                        label = "الصف",
                        selectedText = data.getGradeName(effGrade),
                        options = data.grades.map { it.id to it.name },
                        onSelect = onGradeChange,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                SimpleDropdownField(
                    label = "الشعبة",
                    selectedText = "شعبة $effSection",
                    options = (data.grades.find { it.id == effGrade }?.sections.orEmpty()).map { it to "شعبة $it" },
                    onSelect = onSectionChange
                )
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { onExportCsv(effSubject) }) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تصدير درجات المادة Excel CSV")
            }

            Spacer(Modifier.height(14.dp))

            if (students.isEmpty()) {
                EmptyStateBox("لا يوجد طلاب مطابقون", "اختر صفاً وشعبة أخرى أو امسح البحث.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    students.forEach { st ->
                        val raw = data.scores[st.id]?.get(effSubject) ?: SubjectScore()
                        StudentScoreEditorCard(
                            student = st,
                            gradeName = data.getGradeName(st.gradeId),
                            subjectMax = subject?.max ?: 100,
                            subjectMin = subject?.min ?: 50,
                            initialScore = raw,
                            isSelected = st.id == chosenStudentId,
                            onSelect = { onSelectStudent(st.id) },
                            onSave = { updated -> onSaveScore(st.id, effSubject, updated) },
                            onDecisionChange = { dec -> onSetDecision(st.id, effSubject, dec) }
                        )
                    }
                }
            }
        }

        // Single student full grade card preview
        val chosenStudent = data.getStudent(chosenStudentId)
        if (chosenStudent != null) {
            SingleStudentGradesCard(
                data = data,
                student = chosenStudent,
                onDecisionChange = { subId, dec -> onSetDecision(chosenStudent.id, subId, dec) },
                onPrint = { onPrintResult(chosenStudent.id) }
            )
        }
    }
}

@Composable
private fun StudentScoreEditorCard(
    student: StudentItem,
    gradeName: String,
    subjectMax: Int,
    subjectMin: Int,
    initialScore: SubjectScore,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onSave: (SubjectScore) -> Unit,
    onDecisionChange: (Int) -> Unit
) {
    var m11 by remember(student.id, initialScore) { mutableStateOf(initialScore.m1_1?.toString().orEmpty()) }
    var m12 by remember(student.id, initialScore) { mutableStateOf(initialScore.m1_2?.toString().orEmpty()) }
    var mid by remember(student.id, initialScore) { mutableStateOf(initialScore.mid?.toString().orEmpty()) }
    var m21 by remember(student.id, initialScore) { mutableStateOf(initialScore.m2_1?.toString().orEmpty()) }
    var m22 by remember(student.id, initialScore) { mutableStateOf(initialScore.m2_2?.toString().orEmpty()) }

    val draft = SubjectScore(
        m1_1 = m11.toIntOrNull()?.coerceIn(0, subjectMax),
        m1_2 = m12.toIntOrNull()?.coerceIn(0, subjectMax),
        mid = mid.toIntOrNull()?.coerceIn(0, subjectMax),
        m2_1 = m21.toIntOrNull()?.coerceIn(0, subjectMax),
        m2_2 = m22.toIntOrNull()?.coerceIn(0, subjectMax),
        decision = initialScore.decision
    )
    val computed = computeDetailedScore(draft, subjectMax)
    val statusBadge = when {
        computed.finalScore == null -> "لم تُدخل" to BadgeStyle.INFO
        computed.finalScore >= subjectMin -> "ناجح" to BadgeStyle.PASS
        else -> "إكمال" to BadgeStyle.FAIL
    }

    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) PrimaryMintSoft else Color.White),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) PrimaryTeal else BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(student.name, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                        Text("$gradeName — شعبة ${student.section}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                StatusBadge(statusBadge.first, statusBadge.second)
            }

            // Term 1 row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ScoreNumField("ف1 ش1", m11, { m11 = it }, Modifier.weight(1f))
                ScoreNumField("ف1 ش2", m12, { m12 = it }, Modifier.weight(1f))
                ScoreSummaryPill("فصل 1", computed.f1?.toString() ?: "-", Modifier.weight(0.9f))
            }
            // Mid + Term 2 row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ScoreNumField("نصف السنة", mid, { mid = it }, Modifier.weight(1f))
                ScoreNumField("ف2 ش1", m21, { m21 = it }, Modifier.weight(1f))
                ScoreNumField("ف2 ش2", m22, { m22 = it }, Modifier.weight(1f))
            }
            // Summary & Save row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreSummaryPill("فصل 2", computed.f2?.toString() ?: "-", Modifier.weight(0.9f))
                SimpleDropdownField(
                    label = "قرار",
                    selectedText = if (computed.decision == 0) "0" else "+${computed.decision}",
                    options = listOf("0" to "بدون (0)", "5" to "قرار +5", "10" to "قرار +10"),
                    onSelect = { onDecisionChange(it.toIntOrNull() ?: 0) },
                    modifier = Modifier.weight(1.1f)
                )
                ScoreSummaryPill("النهائية", computed.finalScore?.toString() ?: "-", Modifier.weight(0.95f), highlight = true)
            }
            Button(
                onClick = { onSave(draft) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("حفظ درجة الطالب")
            }
        }
    }
}

@Composable
private fun ScoreNumField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { txt -> if (txt.length <= 3 && txt.all { it.isDigit() }) onValueChange(txt) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}

@Composable
private fun ScoreSummaryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = if (highlight) PrimaryLightMint else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (highlight) PrimaryTeal else BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = PrimaryDarkTeal, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SingleStudentGradesCard(
    data: SchoolData,
    student: StudentItem,
    onDecisionChange: (String, Int) -> Unit,
    onPrint: () -> Unit
) {
    val overall = data.getStudentOverallResult(student.id)
    val absCount = data.attendance.count { it.studentId == student.id && it.status == "غائب" }
    val leaveCount = data.attendance.count { it.studentId == student.id && it.status == "إجازة" }
    val overallStyle = when (overall.status) {
        "ناجح" -> BadgeStyle.PASS
        "إكمال" -> BadgeStyle.WARN
        "راسب" -> BadgeStyle.FAIL
        else -> BadgeStyle.INFO
    }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("بطاقة درجات الطالب: ${student.name}", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge("${data.getGradeName(student.gradeId)} — ${student.section}", BadgeStyle.INFO)
                    StatusBadge("المعدل العام: ${overall.avgText}", BadgeStyle.PASS)
                    StatusBadge("الحالة: ${overall.status}", overallStyle)
                    StatusBadge("غياب: $absCount | إجازة: $leaveCount", BadgeStyle.WARN)
                }
            }
            IconButton(onClick = onPrint) {
                Icon(Icons.Rounded.Print, contentDescription = "طباعة A4", tint = PrimaryDarkTeal)
            }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = BorderLight)
        Spacer(Modifier.height(8.dp))

        data.subjects.forEachIndexed { idx, sub ->
            val d = computeDetailedScore(data.scores[student.id]?.get(sub.id), sub.max)
            val stStyle = when {
                d.finalScore == null -> "لم تُدخل" to BadgeStyle.INFO
                d.finalScore >= sub.min -> "ناجح" to BadgeStyle.PASS
                else -> "إكمال" to BadgeStyle.FAIL
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text("${idx + 1}. ${sub.name}", style = MaterialTheme.typography.titleSmall)
                    Text("ف1: ${d.f1 ?: "-"} | نصف: ${d.mid ?: "-"} | ف2: ${d.f2 ?: "-"} | قرار: +${d.decision}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text(
                    text = d.finalScore?.toString() ?: "-",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryDarkTeal,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                StatusBadge(stStyle.first, stStyle.second)
            }
            if (idx < data.subjects.lastIndex) HorizontalDivider(color = BorderLight.copy(alpha = 0.6f))
        }
    }
}

// ==================== ATTENDANCE ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendanceScreen(
    data: SchoolData,
    activeGradeFilter: String,
    activeSectionFilter: String,
    onAddAttendance: (String, String, String, String) -> Unit,
    onAddBulkAttendance: (String, Map<String, String>) -> Unit,
    onDeleteAttendance: (String) -> Unit
) {
    var showSingle by remember { mutableStateOf(false) }
    var showBulk by remember { mutableStateOf(false) }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Text("سجل الحضور والغياب والإجازات", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showBulk = true }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("حضور جماعي للشعبة")
            }
            Button(onClick = { showSingle = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("تسجيل فردي")
            }
        }
        Spacer(Modifier.height(12.dp))

        if (data.attendance.isEmpty()) {
            EmptyStateBox("لا توجد سجلات حضور بعد")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.attendance.reversed().forEach { rec ->
                    val st = data.getStudent(rec.studentId)
                    val style = when (rec.status) {
                        "حاضر" -> BadgeStyle.PASS
                        "غائب" -> BadgeStyle.FAIL
                        else -> BadgeStyle.WARN
                    }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(st?.name ?: "طالب محذوف", style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                                Text(
                                    "${rec.date} • ${st?.let { "${data.getGradeName(it.gradeId)}-${it.section}" } ?: "-"}" + if (rec.note.isNotBlank()) " • ${rec.note}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(rec.status, style)
                            IconButton(onClick = { onDeleteAttendance(rec.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "حذف السجل", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSingle) {
        var studentId by remember { mutableStateOf(data.students.firstOrNull()?.id.orEmpty()) }
        var date by remember { mutableStateOf(todayIsoDate()) }
        var status by remember { mutableStateOf("حاضر") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSingle = false },
            title = { Text("تسجيل حالة حضور لطالب") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField(
                        "الطالب",
                        data.getStudent(studentId)?.name ?: "-",
                        data.students.map { it.id to "${it.name} (${data.getGradeName(it.gradeId)}-${it.section})" },
                        { studentId = it }
                    )
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("الحالة", status, listOf("حاضر" to "حاضر", "غائب" to "غائب", "إجازة" to "إجازة"), { status = it })
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAddAttendance(studentId, date, status, note); showSingle = false }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showSingle = false }) { Text("إلغاء") } }
        )
    }

    if (showBulk) {
        var gradeId by remember { mutableStateOf(activeGradeFilter.ifBlank { data.grades.firstOrNull()?.id.orEmpty() }) }
        var section by remember { mutableStateOf(activeSectionFilter.ifBlank { data.grades.find { it.id == gradeId }?.sections?.firstOrNull() ?: "أ" }) }
        var date by remember { mutableStateOf(todayIsoDate()) }
        val statusMap = remember { mutableStateMapOf<String, String>() }
        val secStudents = data.students.filter { it.gradeId == gradeId && it.section == section }

        AlertDialog(
            onDismissRequest = { showBulk = false },
            title = { Text("الحضور الجماعي للشعبة") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField("الصف", data.getGradeName(gradeId), data.grades.map { it.id to it.name }, {
                        gradeId = it
                        section = data.grades.find { g -> g.id == it }?.sections?.firstOrNull() ?: "أ"
                    })
                    SimpleDropdownField("الشعبة", section, (data.grades.find { it.id == gradeId }?.sections ?: listOf("أ")).map { it to it }, { section = it })
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { secStudents.forEach { statusMap[it.id] = "حاضر" } }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen), modifier = Modifier.weight(1f)) { Text("الكل حاضر") }
                        Button(onClick = { secStudents.forEach { statusMap[it.id] = "غائب" } }, colors = ButtonDefaults.buttonColors(containerColor = DangerRed), modifier = Modifier.weight(1f)) { Text("الكل غائب") }
                    }
                    if (secStudents.isEmpty()) {
                        Text("لا يوجد طلاب في هذه الشعبة.", color = TextSecondary)
                    } else {
                        secStudents.forEach { s ->
                            val stVal = statusMap[s.id] ?: "حاضر"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(PrimaryMintSoft.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                SimpleDropdownField(
                                    label = "الحالة",
                                    selectedText = stVal,
                                    options = listOf("حاضر" to "حاضر", "غائب" to "غائب", "إجازة" to "إجازة"),
                                    onSelect = { statusMap[s.id] = it },
                                    modifier = Modifier.width(120.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val result = secStudents.associate { it.id to (statusMap[it.id] ?: "حاضر") }
                    onAddBulkAttendance(date, result)
                    showBulk = false
                }) { Text("حفظ حضور الشعبة") }
            },
            dismissButton = { OutlinedButton(onClick = { showBulk = false }) { Text("إلغاء") } }
        )
    }
}
