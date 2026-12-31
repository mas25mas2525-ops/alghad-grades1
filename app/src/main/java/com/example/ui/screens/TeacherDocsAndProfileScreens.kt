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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.model.SchoolData
import com.example.data.model.TeacherDocSubmission
import com.example.data.model.TeacherProfile
import com.example.data.model.UserSession
import com.example.ui.components.BadgeStyle
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningOrange

private fun docStatusLabel(status: String): Pair<String, BadgeStyle> = when (status) {
    "approved" -> "مقبول" to BadgeStyle.PASS
    "resubmit" -> "إعادة إرسال" to BadgeStyle.FAIL
    else -> "قيد المراجعة" to BadgeStyle.WARN
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminTeacherDocsScreen(
    data: SchoolData,
    onBroadcastNotice: (String, String, String) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onApproveDoc: (String) -> Unit,
    onRequestResubmit: (String, String) -> Unit,
    onOpenDoc: (TeacherDocSubmission) -> Unit,
    onShareDoc: (TeacherDocSubmission) -> Unit,
    onDeleteDoc: (String) -> Unit
) {
    var showBroadcast by remember { mutableStateOf(false) }
    var resubmitTarget by remember { mutableStateOf<TeacherDocSubmission?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionContainerCard(borderTopColor = AccentSky) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("تبليغات الإدارة للمدرسين (${data.adminTeacherNotices.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                Button(onClick = { showBroadcast = true }) { Text("+ تبليغ") }
            }
            Spacer(Modifier.height(10.dp))
            data.adminTeacherNotices.reversed().forEach { n ->
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(n.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                            Text(n.body, style = MaterialTheme.typography.bodyMedium)
                            Text("${n.date}" + if (n.deadline.isNotBlank()) " • آخر موعد: ${n.deadline}" else "", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        IconButton(onClick = { onDeleteNotice(n.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                    }
                }
            }
        }

        SectionContainerCard(borderTopColor = PrimaryTeal) {
            Text("أوراق المدرسين المرفقة (${data.teacherDocSubmissions.size})", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))
            if (data.teacherDocSubmissions.isEmpty()) {
                EmptyStateBox("لا توجد مرفقات حتى الآن")
            } else {
                data.teacherDocSubmissions.reversed().forEach { doc ->
                    val (label, style) = docStatusLabel(doc.status)
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(doc.title, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                                StatusBadge(label, style)
                            }
                            Text("${doc.teacherName} • ${doc.fileName} • ${doc.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (doc.adminNote.isNotBlank()) Text("ملاحظة الإدارة: ${doc.adminNote}", style = MaterialTheme.typography.bodySmall, color = DangerRed)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { onApproveDoc(doc.id) }) { Icon(Icons.Rounded.CheckCircle, contentDescription = "اعتماد", tint = SuccessGreen) }
                                IconButton(onClick = { resubmitTarget = doc }) { Icon(Icons.Rounded.Replay, contentDescription = "طلب إعادة إرسال", tint = WarningOrange) }
                                IconButton(onClick = { onOpenDoc(doc) }) { Icon(Icons.Rounded.OpenInNew, contentDescription = "فتح", tint = PrimaryTeal) }
                                IconButton(onClick = { onShareDoc(doc) }) { Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = AccentSky) }
                                IconButton(onClick = { onDeleteDoc(doc.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                            }
                        }
                    }
                }
            }
        }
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
                    OutlinedTextField(value = deadline, onValueChange = { deadline = it }, label = { Text("آخر موعد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("النص") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { onBroadcastNotice(title, body, deadline); showBroadcast = false }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { showBroadcast = false }) { Text("إلغاء") } }
        )
    }

    resubmitTarget?.let { doc ->
        var note by remember { mutableStateOf(doc.adminNote) }
        AlertDialog(
            onDismissRequest = { resubmitTarget = null },
            title = { Text("طلب إعادة إرسال الوثيقة") },
            text = { OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("السبب") }, minLines = 3, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { Button(onClick = { onRequestResubmit(doc.id, note.ifBlank { "يرجى إعادة الإرسال" }); resubmitTarget = null }) { Text("إرسال") } },
            dismissButton = { OutlinedButton(onClick = { resubmitTarget = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
fun TeacherProfileDocsScreen(
    data: SchoolData,
    session: UserSession,
    onUpdateProfile: (String, String, TeacherProfile) -> Unit,
    onPickFile: (title: String, noticeId: String) -> Unit,
    onCaptureCamera: (title: String, noticeId: String) -> Unit,
    onOpenDoc: (TeacherDocSubmission) -> Unit,
    onShareDoc: (TeacherDocSubmission) -> Unit,
    onDeleteDoc: (String) -> Unit
) {
    val teacher = data.teachers.find { it.id == session.id }
    val profile = teacher?.profile ?: TeacherProfile()
    val myDocs = data.teacherDocSubmissions.filter { it.teacherId == session.id }.reversed()
    var showEdit by remember { mutableStateOf(false) }
    var docTitle by remember { mutableStateOf("") }
    var noticeId by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionContainerCard(borderTopColor = PrimaryTeal) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("معلومات الأستاذ", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
                OutlinedButton(onClick = { showEdit = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل")
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الاسم: ${teacher?.name ?: session.name}", style = MaterialTheme.typography.bodyLarge)
                Text("العنوان الوظيفي: ${profile.title}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text("التخصص: ${profile.specialization}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text("التحصيل الدراسي: ${profile.qualification}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text("الهاتف: ${teacher?.phone.orEmpty().ifBlank { "-" }}  |  السكن: ${profile.address}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        SectionContainerCard(borderTopColor = AccentSky) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("إرفاق أوراق رسمية (PDF / كاميرا)", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                StatusBadge("${myDocs.size} مرفق", BadgeStyle.PASS)
            }
            Spacer(Modifier.height(10.dp))
            SimpleDropdownField(
                label = "التبليغ المرتبط",
                selectedText = if (noticeId.isBlank()) "إرفاق عام" else (data.adminTeacherNotices.find { it.id == noticeId }?.title ?: "إرفاق عام"),
                options = listOf("" to "إرفاق عام") + data.adminTeacherNotices.map { it.id to it.title },
                onSelect = { noticeId = it }
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = docTitle,
                onValueChange = { docTitle = it },
                label = { Text("عنوان الوثيقة (مثال: أمر إداري، هوية)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPickFile(docTitle, noticeId) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إرفاق ملف")
                }
                Button(
                    onClick = { onCaptureCamera(docTitle, noticeId) },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("الكاميرا")
                }
            }
        }

        SectionContainerCard {
            Text("سجل مرفقاتي", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))
            if (myDocs.isEmpty()) EmptyStateBox("لا توجد مرفقات محفوظة")
            else myDocs.forEach { doc ->
                val (label, style) = docStatusLabel(doc.status)
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.4f)), border = BorderStroke(1.dp, BorderLight), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(doc.title, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal, modifier = Modifier.weight(1f))
                            StatusBadge(label, style)
                        }
                        Text("${doc.fileName} • ${doc.date}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (doc.adminNote.isNotBlank()) Text("ملاحظة الإدارة: ${doc.adminNote}", style = MaterialTheme.typography.bodySmall, color = DangerRed)
                        Row {
                            IconButton(onClick = { onOpenDoc(doc) }) { Icon(Icons.Rounded.OpenInNew, contentDescription = "فتح", tint = PrimaryTeal) }
                            IconButton(onClick = { onShareDoc(doc) }) { Icon(Icons.Rounded.Share, contentDescription = "مشاركة", tint = AccentSky) }
                            IconButton(onClick = { onDeleteDoc(doc.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = DangerRed) }
                        }
                    }
                }
            }
        }
    }

    if (showEdit && teacher != null) {
        var name by remember { mutableStateOf(teacher.name) }
        var title by remember { mutableStateOf(profile.title) }
        var spec by remember { mutableStateOf(profile.specialization) }
        var qual by remember { mutableStateOf(profile.qualification) }
        var phone by remember { mutableStateOf(teacher.phone) }
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("تعديل معلوماتي") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("العنوان الوظيفي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("التخصص") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("التحصيل") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("الهاتف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, phone, profile.copy(title = title, specialization = spec, qualification = qual))
                    showEdit = false
                }) { Text("حفظ") }
            },
            dismissButton = { OutlinedButton(onClick = { showEdit = false }) { Text("إلغاء") } }
        )
    }
}
