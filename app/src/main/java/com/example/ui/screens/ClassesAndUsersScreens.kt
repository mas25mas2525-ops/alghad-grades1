package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GradeItem
import com.example.data.model.SchoolData
import com.example.data.model.StudentItem
import com.example.data.model.SubjectItem
import com.example.data.model.TeacherItem
import com.example.data.model.TeacherProfile
import com.example.data.model.getGradeName
import com.example.data.model.getSubject
import com.example.ui.components.BadgeStyle
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.SectionMiniCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerBg
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryLightMint
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange

// ==================== CLASSES & SECTIONS ====================
@Composable
fun ClassesScreen(
    data: SchoolData,
    isAdmin: Boolean,
    onEnterSection: (String, String) -> Unit,
    onAddGrade: (String, String) -> Unit,
    onDeleteGrade: (String) -> Unit,
    onAddSection: (String, String) -> Unit,
    onDeleteSection: (String, String) -> Unit
) {
    var showAddGrade by remember { mutableStateOf(false) }
    var addSecForGrade by remember { mutableStateOf<GradeItem?>(null) }
    var deleteGradeTarget by remember { mutableStateOf<GradeItem?>(null) }
    var deleteSectionTarget by remember { mutableStateOf<Pair<GradeItem, String>?>(null) }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("إدارة الصفوف والشعب الدراسية", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
            if (isAdmin) {
                Button(onClick = { showAddGrade = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة صف")
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        data.grades.forEach { grade ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(grade.name, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { addSecForGrade = grade }) {
                            Text("+ شعبة")
                        }
                        IconButton(onClick = { deleteGradeTarget = grade }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "حذف الصف", tint = DangerRed)
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            grade.sections.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { sec ->
                        val count = data.students.count { it.gradeId == grade.id && it.section == sec }
                        SectionMiniCard(
                            sectionName = sec,
                            studentCount = count,
                            onClick = { onEnterSection(grade.id, sec) },
                            onDelete = if (isAdmin) ({ deleteSectionTarget = grade to sec }) else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showAddGrade) {
        var name by remember { mutableStateOf("") }
        var secs by remember { mutableStateOf("أ, ب, ج") }
        AlertDialog(
            onDismissRequest = { showAddGrade = false },
            title = { Text("إضافة صف دراسي جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم الصف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = secs, onValueChange = { secs = it }, label = { Text("الشعب (مفصولة بفاصلة)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAddGrade(name, secs); showAddGrade = false }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showAddGrade = false }) { Text("إلغاء") } }
        )
    }

    addSecForGrade?.let { grade ->
        var secName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addSecForGrade = null },
            title = { Text("إضافة شعبة — ${grade.name}") },
            text = {
                OutlinedTextField(value = secName, onValueChange = { secName = it }, label = { Text("اسم الشعبة (مثال: هـ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = { onAddSection(grade.id, secName); addSecForGrade = null }) { Text("إضافة") }
            },
            dismissButton = { OutlinedButton(onClick = { addSecForGrade = null }) { Text("إلغاء") } }
        )
    }

    deleteGradeTarget?.let { g ->
        ConfirmDeleteDialog(
            title = "تأكيد حذف الصف",
            message = "هل تريد حذف صف ${g.name} نهائياً؟",
            onConfirm = { onDeleteGrade(g.id); deleteGradeTarget = null },
            onDismiss = { deleteGradeTarget = null }
        )
    }

    deleteSectionTarget?.let { (g, sec) ->
        ConfirmDeleteDialog(
            title = "تأكيد حذف الشعبة",
            message = "هل تريد حذف شعبة ($sec) من ${g.name}؟",
            onConfirm = { onDeleteSection(g.id, sec); deleteSectionTarget = null },
            onDismiss = { deleteSectionTarget = null }
        )
    }
}

// ==================== STUDENTS ====================
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentsScreen(
    data: SchoolData,
    activeGradeFilter: String,
    activeSectionFilter: String,
    onGradeFilterChange: (String) -> Unit,
    onSectionFilterChange: (String) -> Unit,
    onSaveStudent: (String?, String, String, String, String, String, String) -> Unit,
    onBulkAdd: (String, String, String) -> Unit,
    onChangePass: (String, String) -> Unit,
    onSendParentNotice: (StudentItem, String, String, String) -> Unit,
    onPrintResult: (String) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onExportCsv: () -> Unit,
    onImportCsv: () -> Unit
) {
    var editingStudent by remember { mutableStateOf<StudentItem?>(null) }
    var showAddStudent by remember { mutableStateOf(false) }
    var showBulkAdd by remember { mutableStateOf(false) }
    var passTarget by remember { mutableStateOf<StudentItem?>(null) }
    var noticeTarget by remember { mutableStateOf<StudentItem?>(null) }
    var deleteTarget by remember { mutableStateOf<StudentItem?>(null) }

    val selectedGrade = data.grades.find { it.id == activeGradeFilter }
    val filtered = data.students.filter {
        (activeGradeFilter.isBlank() || it.gradeId == activeGradeFilter) &&
            (activeSectionFilter.isBlank() || it.section == activeSectionFilter)
    }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Text("إدارة الطلاب (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
        Spacer(Modifier.height(10.dp))

        // Filter row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimpleDropdownField(
                label = "الصف",
                selectedText = selectedGrade?.name ?: "كل الصفوف",
                options = listOf("" to "كل الصفوف") + data.grades.map { it.id to it.name },
                onSelect = onGradeFilterChange,
                modifier = Modifier.weight(1f)
            )
            val secOptions = listOf("" to "كل الشعب") + (selectedGrade?.sections.orEmpty().map { it to "شعبة $it" })
            SimpleDropdownField(
                label = "الشعبة",
                selectedText = if (activeSectionFilter.isBlank()) "كل الشعب" else "شعبة $activeSectionFilter",
                options = secOptions,
                onSelect = onSectionFilterChange,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { editingStudent = null; showAddStudent = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة طالب")
            }
            Button(onClick = { showBulkAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة سريعة")
            }
            OutlinedButton(onClick = onExportCsv) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("تصدير Excel")
            }
            OutlinedButton(onClick = onImportCsv) {
                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("استيراد CSV")
            }
        }
        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            EmptyStateBox("لا يوجد طلاب في هذا القسم", "استخدم زر إضافة طالب أو إضافة سريعة لإدخال الأسماء.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEachIndexed { idx, st ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}. ${st.name}", style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                                StatusBadge("${data.getGradeName(st.gradeId)} — ${st.section}", BadgeStyle.INFO)
                            }
                            Text(
                                text = "مستخدم ولي الأمر: ${st.parentUser}  |  كلمة السر: ${st.parentPass}" + if (st.phone.isNotBlank()) "  |  ${st.phone}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                IconButton(onClick = { editingStudent = st; showAddStudent = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = PrimaryTeal)
                                }
                                IconButton(onClick = { passTarget = st }) {
                                    Icon(Icons.Rounded.Key, contentDescription = "تغيير كلمة المرور", tint = WarningOrange)
                                }
                                IconButton(onClick = { noticeTarget = st }) {
                                    Icon(Icons.Rounded.Campaign, contentDescription = "تبليغ خاص", tint = GoldAccent)
                                }
                                IconButton(onClick = { onPrintResult(st.id) }) {
                                    Icon(Icons.Rounded.Print, contentDescription = "طباعة النتيجة A4", tint = PrimaryDarkTeal)
                                }
                                IconButton(onClick = { deleteTarget = st }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف الطالب", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStudent) {
        val init = editingStudent
        var name by remember { mutableStateOf(init?.name.orEmpty()) }
        var gradeId by remember { mutableStateOf(init?.gradeId ?: activeGradeFilter.ifBlank { data.grades.firstOrNull()?.id.orEmpty() }) }
        var section by remember { mutableStateOf(init?.section ?: activeSectionFilter.ifBlank { data.grades.find { it.id == gradeId }?.sections?.firstOrNull() ?: "أ" }) }
        var user by remember { mutableStateOf(init?.parentUser ?: "s${(100..999).random()}") }
        var pass by remember { mutableStateOf(init?.parentPass ?: "1234") }
        var phone by remember { mutableStateOf(init?.phone.orEmpty()) }

        AlertDialog(
            onDismissRequest = { showAddStudent = false },
            title = { Text(if (init != null) "تعديل بيانات الطالب" else "إضافة طالب جديد") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم الرباعي للطالب") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField(
                        label = "الصف",
                        selectedText = data.getGradeName(gradeId),
                        options = data.grades.map { it.id to it.name },
                        onSelect = {
                            gradeId = it
                            section = data.grades.find { g -> g.id == it }?.sections?.firstOrNull() ?: "أ"
                        }
                    )
                    SimpleDropdownField(
                        label = "الشعبة",
                        selectedText = section,
                        options = (data.grades.find { it.id == gradeId }?.sections ?: listOf("أ")).map { it to it },
                        onSelect = { section = it }
                    )
                    OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("مستخدم ولي الأمر") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("كلمة مرور ولي الأمر") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onSaveStudent(init?.id, name, gradeId, section, user, pass, phone); showAddStudent = false }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showAddStudent = false }) { Text("إلغاء") } }
        )
    }

    if (showBulkAdd) {
        var gradeId by remember { mutableStateOf(activeGradeFilter.ifBlank { data.grades.firstOrNull()?.id.orEmpty() }) }
        var section by remember { mutableStateOf(activeSectionFilter.ifBlank { data.grades.find { it.id == gradeId }?.sections?.firstOrNull() ?: "أ" }) }
        var names by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBulkAdd = false },
            title = { Text("إضافة سريعة للطلاب") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField(
                        label = "الصف",
                        selectedText = data.getGradeName(gradeId),
                        options = data.grades.map { it.id to it.name },
                        onSelect = {
                            gradeId = it
                            section = data.grades.find { g -> g.id == it }?.sections?.firstOrNull() ?: "أ"
                        }
                    )
                    SimpleDropdownField(
                        label = "الشعبة",
                        selectedText = section,
                        options = (data.grades.find { it.id == gradeId }?.sections ?: listOf("أ")).map { it to it },
                        onSelect = { section = it }
                    )
                    OutlinedTextField(
                        value = names,
                        onValueChange = { names = it },
                        label = { Text("أسماء الطلاب (كل اسم في سطر)") },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onBulkAdd(gradeId, section, names); showBulkAdd = false }) { Text("إضافة الجميع") }
            },
            dismissButton = { OutlinedButton(onClick = { showBulkAdd = false }) { Text("إلغاء") } }
        )
    }

    passTarget?.let { st ->
        var np by remember { mutableStateOf(st.parentPass) }
        AlertDialog(
            onDismissRequest = { passTarget = null },
            title = { Text("تحديث كلمة المرور") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الطالب: ${st.name}")
                    OutlinedTextField(value = np, onValueChange = { np = it }, label = { Text("كلمة المرور الجديدة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onChangePass(st.id, np); passTarget = null }) { Text("تحديث") }
            },
            dismissButton = { OutlinedButton(onClick = { passTarget = null }) { Text("إلغاء") } }
        )
    }

    noticeTarget?.let { st ->
        var title by remember { mutableStateOf("") }
        var prio by remember { mutableStateOf("مهم") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noticeTarget = null },
            title = { Text("تبليغ خاص لولي أمر ${st.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان التبليغ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("الأهمية", prio, listOf("مهم" to "مهم", "عاجل" to "عاجل", "عام" to "عام"), onSelect = { prio = it })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("نص التبليغ") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onSendParentNotice(st, title, prio, body); noticeTarget = null }) { Text("إرسال") }
            },
            dismissButton = { OutlinedButton(onClick = { noticeTarget = null }) { Text("إلغاء") } }
        )
    }

    deleteTarget?.let { st ->
        ConfirmDeleteDialog(
            title = "تأكيد حذف الطالب",
            message = "هل أنت متأكد من حذف الطالب ${st.name} نهائياً مع كافة سجلاته؟",
            onConfirm = { onDeleteStudent(st.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

// ==================== TEACHERS ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeachersScreen(
    data: SchoolData,
    onSaveTeacher: (String?, String, String, String, String, TeacherProfile?) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onAddAssignment: (String, String, String, String) -> Unit,
    onRemoveAssignment: (String, Int) -> Unit,
    onSendPrivateMessage: (String, String, String) -> Unit,
    onBroadcastNotice: (String, String, String) -> Unit,
    onAttachDocForTeacher: (TeacherItem, String, Boolean) -> Unit // teacher, title, isCamera
) {
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }
    var editingTeacher by remember { mutableStateOf<TeacherItem?>(null) }
    var showTeacherForm by remember { mutableStateOf(false) }
    var assignTarget by remember { mutableStateOf<TeacherItem?>(null) }
    var msgTarget by remember { mutableStateOf<TeacherItem?>(null) }
    var infoTarget by remember { mutableStateOf<TeacherItem?>(null) }
    var docTarget by remember { mutableStateOf<Pair<TeacherItem, Boolean>?>(null) }
    var showBroadcast by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<TeacherItem?>(null) }

    SectionContainerCard(borderTopColor = PrimaryTeal) {
        Text("إدارة الكادر التدريسي (${data.teachers.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { editingTeacher = null; showTeacherForm = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة مدرس")
            }
            Button(onClick = { showBroadcast = true }, colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("تبليغ عام لكل الكادر")
            }
        }
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            data.teachers.forEach { t ->
                val showPw = revealedMap[t.id] == true
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.name, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "المستخدم: ${t.username}  |  كلمة السر: ${if (showPw) t.password else "••••••"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    IconButton(onClick = { revealedMap[t.id] = !showPw }) {
                                        Icon(
                                            if (showPw) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "إظهار/إخفاء كلمة السر",
                                            tint = PrimaryTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            StatusBadge("${t.assignments.size} إسناد", BadgeStyle.INFO)
                        }

                        if (t.assignments.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                t.assignments.forEachIndexed { idx, a ->
                                    Surface(
                                        color = PrimaryLightMint,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                                        ) {
                                            Text(
                                                "${data.getSubject(a.subjectId)?.name ?: "مادة"} (${data.getGradeName(a.gradeId)}-${a.section})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PrimaryDarkTeal
                                            )
                                            IconButton(
                                                onClick = { onRemoveAssignment(t.id, idx) }
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "إزالة الإسناد", tint = DangerRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("لا توجد مواد مسندة", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { assignTarget = t }) { Text("+ إسناد مادة") }
                            OutlinedButton(onClick = { msgTarget = t }) {
                                Icon(Icons.Rounded.Mail, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تبليغ خاص")
                            }
                            OutlinedButton(onClick = { docTarget = t to false }) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مستند")
                            }
                            OutlinedButton(onClick = { docTarget = t to true }) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("كاميرا")
                            }
                            IconButton(onClick = { infoTarget = t }) { Icon(Icons.Rounded.Badge, contentDescription = "معلومات المدرس", tint = PrimaryTeal) }
                            IconButton(onClick = { editingTeacher = t; showTeacherForm = true }) { Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = PrimaryDarkTeal) }
                            IconButton(onClick = { deleteTarget = t }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                        }
                    }
                }
            }
        }
    }

    if (showTeacherForm) {
        val init = editingTeacher
        var name by remember { mutableStateOf(init?.name.orEmpty()) }
        var user by remember { mutableStateOf(init?.username.orEmpty()) }
        var pass by remember { mutableStateOf(init?.password ?: "1234") }
        var phone by remember { mutableStateOf(init?.phone.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showTeacherForm = false },
            title = { Text(if (init != null) "تعديل بيانات المدرس" else "إضافة مدرس جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المدرس") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("اسم المستخدم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("كلمة المرور") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("رقم الهاتف") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onSaveTeacher(init?.id, name, user, pass, phone, null); showTeacherForm = false }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showTeacherForm = false }) { Text("إلغاء") } }
        )
    }

    infoTarget?.let { t ->
        var name by remember { mutableStateOf(t.name) }
        var title by remember { mutableStateOf(t.profile.title) }
        var spec by remember { mutableStateOf(t.profile.specialization) }
        var qual by remember { mutableStateOf(t.profile.qualification) }
        var addr by remember { mutableStateOf(t.profile.address) }
        var phone by remember { mutableStateOf(t.phone) }
        AlertDialog(
            onDismissRequest = { infoTarget = null },
            title = { Text("معلومات المدرس") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان الوظيفي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("التخصص") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("التحصيل الدراسي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("الهاتف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("السكن") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveTeacher(t.id, name, t.username, t.password, phone, t.profile.copy(title = title, specialization = spec, qualification = qual, address = addr))
                    infoTarget = null
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { infoTarget = null }) { Text("إلغاء") } }
        )
    }

    assignTarget?.let { t ->
        var subId by remember { mutableStateOf(data.subjects.firstOrNull()?.id.orEmpty()) }
        var gradeId by remember { mutableStateOf(data.grades.firstOrNull()?.id.orEmpty()) }
        var sec by remember { mutableStateOf(data.grades.firstOrNull()?.sections?.firstOrNull() ?: "أ") }
        AlertDialog(
            onDismissRequest = { assignTarget = null },
            title = { Text("إسناد مادة لـ ${t.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleDropdownField("المادة", data.getSubject(subId)?.name ?: "-", data.subjects.map { it.id to it.name }, { subId = it })
                    SimpleDropdownField("الصف", data.getGradeName(gradeId), data.grades.map { it.id to it.name }, {
                        gradeId = it
                        sec = data.grades.find { g -> g.id == it }?.sections?.firstOrNull() ?: "أ"
                    })
                    SimpleDropdownField("الشعبة", sec, (data.grades.find { it.id == gradeId }?.sections ?: listOf("أ")).map { it to it }, { sec = it })
                }
            },
            confirmButton = { Button(onClick = { onAddAssignment(t.id, subId, gradeId, sec); assignTarget = null }) { Text("إسناد") } },
            dismissButton = { OutlinedButton(onClick = { assignTarget = null }) { Text("إلغاء") } }
        )
    }

    msgTarget?.let { t ->
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { msgTarget = null },
            title = { Text("تبليغ خاص لـ ${t.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("النص") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onSendPrivateMessage(t.id, title, body); msgTarget = null }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { msgTarget = null }) { Text("إلغاء") } }
        )
    }

    docTarget?.let { (t, isCam) ->
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { docTarget = null },
            title = { Text(if (isCam) "تصوير مستند لـ ${t.name}" else "إرفاق مستند لـ ${t.name}") },
            text = {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المستند (مثال: أمر إداري، هوية)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    val chosen = docTarget
                    docTarget = null
                    if (chosen != null) onAttachDocForTeacher(chosen.first, title, chosen.second)
                }) { Text(if (isCam) "فتح الكاميرا" else "اختيار ملف") }
            },
            dismissButton = { OutlinedButton(onClick = { docTarget = null }) { Text("إلغاء") } }
        )
    }

    if (showBroadcast) {
        var title by remember { mutableStateOf("") }
        var deadline by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBroadcast = false },
            title = { Text("تبليغ لجميع المدرسين") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("آخر موعد (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("النص") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onBroadcastNotice(title, body, deadline); showBroadcast = false }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { showBroadcast = false }) { Text("إلغاء") } }
        )
    }

    deleteTarget?.let { t ->
        ConfirmDeleteDialog(
            title = "تأكيد حذف المدرس",
            message = "هل أنت متأكد من حذف المدرس ${t.name} نهائياً؟",
            onConfirm = { onDeleteTeacher(t.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

// ==================== SUBJECTS ====================
@Composable
fun SubjectsScreen(
    data: SchoolData,
    onSaveSubject: (String?, String, Int, Int) -> Unit,
    onDeleteSubject: (String) -> Unit
) {
    var editing by remember { mutableStateOf<SubjectItem?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<SubjectItem?>(null) }

    SectionContainerCard(borderTopColor = GoldAccent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("إدارة المواد الدراسية (${data.subjects.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
            Button(onClick = { editing = null; showForm = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة")
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            data.subjects.forEachIndexed { idx, sub ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${idx + 1}. ${sub.name}", style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                            Text("العظمى: ${sub.max}  |  الصغرى: ${sub.min}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Row {
                            IconButton(onClick = { editing = sub; showForm = true }) { Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = PrimaryTeal) }
                            IconButton(onClick = { deleteTarget = sub }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val init = editing
        var name by remember { mutableStateOf(init?.name.orEmpty()) }
        var maxStr by remember { mutableStateOf((init?.max ?: 100).toString()) }
        var minStr by remember { mutableStateOf((init?.min ?: 50).toString()) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (init != null) "تعديل المادة" else "إضافة مادة جديدة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المادة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = maxStr, onValueChange = { maxStr = it }, label = { Text("الدرجة العظمى") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = minStr, onValueChange = { minStr = it }, label = { Text("الدرجة الصغرى") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSubject(init?.id, name, maxStr.toIntOrNull() ?: 100, minStr.toIntOrNull() ?: 50)
                    showForm = false
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showForm = false }) { Text("إلغاء") } }
        )
    }

    deleteTarget?.let { sub ->
        ConfirmDeleteDialog(
            title = "تأكيد حذف المادة",
            message = "هل تريد حذف مادة ${sub.name} نهائياً؟",
            onConfirm = { onDeleteSubject(sub.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

// Reusable Material 3 ExposedDropdownMenu helper
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdownField(
    label: String,
    selectedText: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (key, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        onSelect(key)
                        expanded = false
                    }
                )
            }
        }
    }
}
