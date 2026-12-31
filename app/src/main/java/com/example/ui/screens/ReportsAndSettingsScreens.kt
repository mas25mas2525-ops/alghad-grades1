package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.APP_VERSION
import com.example.data.model.SchoolData
import com.example.data.model.buildVerificationCode
import com.example.data.model.computeDetailedScore
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.data.model.getStudentOverallResult
import com.example.ui.components.BadgeStyle
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BorderLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryLightMint
import com.example.ui.theme.PrimaryMintBorder
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextSecondary

@Composable
fun OfficialReportScreen(
    data: SchoolData,
    selectedStudentId: String,
    isParentView: Boolean,
    liveClockText: String,
    onSelectStudent: (String) -> Unit,
    onPrintStudentPdf: (String) -> Unit
) {
    val activeId = if (isParentView) selectedStudentId else selectedStudentId.ifBlank { data.students.firstOrNull()?.id.orEmpty() }
    val student = data.getStudent(activeId)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionContainerCard {
            if (isParentView) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge("عرض فقط • بوابة ولي الأمر", BadgeStyle.WARN, Modifier.weight(1f))
                    if (student != null) {
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { onPrintStudentPdf(student.id) }) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("طباعة A4")
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SimpleDropdownField(
                        label = "اختر الطالب لطباعة النتيجة الرسمية",
                        selectedText = student?.let { "${it.name} (${data.getGradeName(it.gradeId)}-${it.section})" } ?: "-",
                        options = data.students.map { it.id to "${it.name} (${data.getGradeName(it.gradeId)}-${it.section})" },
                        onSelect = onSelectStudent
                    )
                    if (student != null) {
                        Button(onClick = { onPrintStudentPdf(student.id) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("طباعة / حفظ النتيجة PDF (A4)")
                        }
                    }
                }
            }
        }

        if (student == null) {
            SectionContainerCard { EmptyStateBox("يرجى اختيار طالب لعرض النتيجة الرسمية") }
        } else {
            val overall = data.getStudentOverallResult(student.id)
            val absCount = data.attendance.count { it.studentId == student.id && it.status == "غائب" }
            val verifyCode = buildVerificationCode(student, data.settings.academicYear, overall)

            // Formal Iraqi Ministry of Education styled A4 result sheet card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.5.dp, PrimaryDarkTeal),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Header
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("جمهورية العراق • وزارة التربية", style = MaterialTheme.typography.labelLarge, color = PrimaryDarkTeal)
                        Text(data.settings.directorate, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(data.settings.schoolName, style = MaterialTheme.typography.headlineSmall, color = PrimaryDarkTeal, textAlign = TextAlign.Center)
                        Text("وثيقة / بطاقة درجات الطالب • العام الدراسي ${data.settings.academicYear}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
                        Text("تاريخ الإصدار: $liveClockText", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    HorizontalDivider(thickness = 2.dp, color = PrimaryTeal)

                    // Student Meta
                    Surface(
                        color = PrimaryMintSoft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrimaryMintBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("اسم الطالب: ${student.name}", style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal)
                            Text("الصف: ${data.getGradeName(student.gradeId)}  •  الشعبة: (${student.section})  •  الغياب: $absCount", style = MaterialTheme.typography.bodySmall)
                            Text("النتيجة النهائية: ${overall.status}   |   المعدل العام: ${overall.avgText}", style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                        }
                    }

                    // Detailed Scores list
                    Column(modifier = Modifier.fillMaxWidth().border(1.dp, BorderLight, RoundedCornerShape(8.dp))) {
                        data.subjects.forEachIndexed { idx, sub ->
                            val d = computeDetailedScore(data.scores[student.id]?.get(sub.id), sub.max)
                            val passText = when {
                                d.finalScore == null -> "-"
                                d.finalScore >= sub.min -> "ناجح"
                                else -> "مكمل"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 0) Color.White else PrimaryMintSoft.copy(alpha = 0.4f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.4f)) {
                                    Text("${idx + 1}. ${sub.name}", style = MaterialTheme.typography.titleSmall)
                                    Text("ف1: ${d.f1 ?: "-"} (${d.m1_1 ?: "-"}/${d.m1_2 ?: "-"}) • نصف: ${d.mid ?: "-"} • ف2: ${d.f2 ?: "-"} (${d.m2_1 ?: "-"}/${d.m2_2 ?: "-"})", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Text(d.finalScore?.toString() ?: "-", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = PrimaryDarkTeal, modifier = Modifier.padding(horizontal = 8.dp))
                                StatusBadge(passText, if (passText == "ناجح") BadgeStyle.PASS else if (passText == "مكمل") BadgeStyle.FAIL else BadgeStyle.INFO)
                            }
                            if (idx < data.subjects.lastIndex) HorizontalDivider(color = BorderLight)
                        }
                    }

                    // Electronic verification stamp
                    Surface(
                        color = PrimaryMintSoft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PrimaryTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("رمز التحقق الإلكتروني: $verifyCode", style = MaterialTheme.typography.labelSmall, color = PrimaryDarkTeal)
                            }
                            Text("v$APP_VERSION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }

                    // Signatures
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SignatureBox("ولي الأمر", "الاسم والتوقيع", Modifier.weight(1f))
                        SignatureBox("المرشد التربوي", "التوقيع", Modifier.weight(1f))
                        SignatureBox("مدير المدرسة", data.settings.principalName, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SignatureBox(role: String, name: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(role, style = MaterialTheme.typography.labelSmall, color = PrimaryDarkTeal, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        HorizontalDivider(color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(name, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center)
    }
}

// ==================== SETTINGS & CLOUD SYNC ====================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: SchoolData,
    isSyncing: Boolean,
    onSaveSchoolSettings: (String, String, String, String) -> Unit,
    onSaveCloudSettings: (String, String, String, Boolean) -> Unit,
    onPushCloud: () -> Unit,
    onPullCloud: () -> Unit,
    onUpdateAdminCreds: (String, String) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onExportFullPdf: () -> Unit
) {
    val s = data.settings
    var schoolName by remember(s) { mutableStateOf(s.schoolName) }
    var directorate by remember(s) { mutableStateOf(s.directorate) }
    var principal by remember(s) { mutableStateOf(s.principalName) }
    var year by remember(s) { mutableStateOf(s.academicYear) }

    var sbUrl by remember(s) { mutableStateOf(s.supabaseUrl) }
    var sbKey by remember(s) { mutableStateOf(s.supabaseKey) }
    var sbCode by remember(s) { mutableStateOf(s.schoolCode) }
    var autoSync by remember(s) { mutableStateOf(s.autoCloudSync) }

    var adminUser by remember(s) { mutableStateOf(s.adminUser) }
    var adminPass by remember(s) { mutableStateOf(s.adminPass) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionContainerCard(borderTopColor = PrimaryTeal) {
            Text("إعدادات المدرسة الأساسية", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("اسم المدرسة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = directorate, onValueChange = { directorate = it }, label = { Text("المديرية") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = principal, onValueChange = { principal = it }, label = { Text("اسم مدير المدرسة (للتوقيع)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("العام الدراسي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Button(onClick = { onSaveSchoolSettings(schoolName, directorate, principal, year) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("حفظ إعدادات المدرسة")
            }
        }

        SectionContainerCard(borderTopColor = AccentSky) {
            Text("المزامنة السحابية (Supabase)", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = sbUrl, onValueChange = { sbUrl = it }, label = { Text("Supabase Project URL") }, placeholder = { Text("https://xxxx.supabase.co") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = sbKey, onValueChange = { sbKey = it }, label = { Text("Supabase Anon Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = sbCode, onValueChange = { sbCode = it }, label = { Text("رمز المدرسة الموحد (School Code)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مزامنة تلقائية عند الحفظ", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = autoSync, onCheckedChange = { autoSync = it })
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onSaveCloudSettings(sbUrl, sbKey, sbCode, autoSync) }) { Text("حفظ السحابة") }
                Button(onClick = onPushCloud, enabled = !isSyncing, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isSyncing) "جاري..." else "رفع للسحابة")
                }
                OutlinedButton(onClick = onPullCloud, enabled = !isSyncing) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("سحب من السحابة")
                }
            }
        }

        SectionContainerCard(borderTopColor = GoldAccent) {
            Text("أمان الإدارة والنسخ الاحتياطي", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = adminUser, onValueChange = { adminUser = it }, label = { Text("مستخدم الإدارة") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = adminPass, onValueChange = { adminPass = it }, label = { Text("كلمة المرور") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onUpdateAdminCreds(adminUser, adminPass) }, colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تحديث كلمة الإدارة")
                }
                Button(onClick = onExportJsonBackup, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تحميل JSON")
                }
                OutlinedButton(onClick = onImportJsonBackup) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استعادة JSON")
                }
                OutlinedButton(onClick = onExportFullPdf) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تقرير شامل PDF")
                }
            }
        }
    }
}
