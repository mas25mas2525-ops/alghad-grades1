package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AlghadRoomDatabase
import com.example.data.local.DocBlobStorage
import com.example.data.local.SchoolStateEntity
import com.example.data.model.APP_VERSION
import com.example.data.model.SchoolData
import com.example.data.model.SchoolSettings
import com.example.data.model.StudentItem
import com.example.data.model.buildVerificationCode
import com.example.data.model.computeDetailedScore
import com.example.data.model.defaultSchoolData
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.data.model.getStudentOverallResult
import com.example.data.model.getSubject
import com.example.data.remote.SupabaseSyncClient
import com.example.data.remote.SyncResult
import com.example.util.currentArabicDateTime
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SchoolRepository(context: Context) {
    private val db = AlghadRoomDatabase.getInstance(context)
    private val dao = db.schoolDao()
    private val blobStorage = DocBlobStorage(context)
    private val syncClient = SupabaseSyncClient()
    private val prefs = context.getSharedPreferences("alghad_prefs", Context.MODE_PRIVATE)

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val adapter = moshi.adapter(SchoolData::class.java)

    val schoolDataFlow: Flow<SchoolData> = dao.observeState().map { entity ->
        if (entity == null) {
            defaultSchoolData()
        } else {
            parseJsonSafe(entity.jsonPayload)
        }
    }

    suspend fun ensureSeeded(): SchoolData = withContext(Dispatchers.IO) {
        val existing = dao.getStateOnce()
        if (existing == null) {
            val seed = defaultSchoolData()
            dao.saveState(SchoolStateEntity(jsonPayload = adapter.toJson(seed)))
            seed
        } else {
            parseJsonSafe(existing.jsonPayload)
        }
    }

    suspend fun save(data: SchoolData) = withContext(Dispatchers.IO) {
        dao.saveState(
            SchoolStateEntity(
                jsonPayload = adapter.toJson(data),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun toJson(data: SchoolData): String = adapter.toJson(data)

    fun parseJsonSafe(raw: String): SchoolData =
        runCatching { adapter.fromJson(raw) ?: defaultSchoolData() }.getOrElse { defaultSchoolData() }

    fun isCloudConfigured(settings: SchoolSettings): Boolean = syncClient.isConfigured(settings)

    suspend fun pushToCloud(data: SchoolData): SyncResult =
        syncClient.push(data.settings, adapter.toJson(data))

    suspend fun pullFromCloud(currentSettings: SchoolSettings): SyncResult {
        val result = syncClient.pull(currentSettings)
        if (result is SyncResult.Success && result.payloadJson != null) {
            val pulled = parseJsonSafe(result.payloadJson)
            val merged = pulled.copy(
                settings = pulled.settings.copy(
                    supabaseUrl = currentSettings.supabaseUrl.ifBlank { pulled.settings.supabaseUrl },
                    supabaseKey = currentSettings.supabaseKey.ifBlank { pulled.settings.supabaseKey },
                    schoolCode = currentSettings.schoolCode.ifBlank { pulled.settings.schoolCode },
                    autoCloudSync = currentSettings.autoCloudSync
                )
            )
            save(merged)
        }
        return result
    }

    suspend fun saveDocFileFromUri(docId: String, uri: Uri, extension: String): String =
        blobStorage.saveFromUri(docId, uri, extension)

    suspend fun deleteDocFile(localPath: String) = blobStorage.deleteFile(localPath)

    // Preferences for notification sound & seen notifications
    fun isSoundEnabled(): Boolean = prefs.getBoolean("notif_sound_enabled", true)
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notif_sound_enabled", enabled).apply()
    }

    fun getSeenNotificationIds(roleKey: String): Set<String> =
        prefs.getStringSet("seen_notifs_$roleKey", emptySet()) ?: emptySet()

    fun markNotificationsSeen(roleKey: String, ids: Set<String>) {
        prefs.edit().putStringSet("seen_notifs_$roleKey", ids).apply()
    }

    // CSV builders (UTF-8 BOM so Microsoft Excel renders Arabic cleanly)
    fun buildStudentsCsv(data: SchoolData): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("\"الاسم\",\"الصف\",\"الشعبة\",\"مستخدم ولي الامر\",\"كلمة المرور\",\"الهاتف\"")
        data.students.forEach { s ->
            val cols = listOf(s.name, data.getGradeName(s.gradeId), s.section, s.parentUser, s.parentPass, s.phone)
            sb.appendLine(cols.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" })
        }
        return sb.toString()
    }

    fun buildScoresCsv(data: SchoolData, subjectId: String, gradeId: String, section: String): String {
        val sub = data.getSubject(subjectId)
        val students = data.students.filter {
            (gradeId.isBlank() || it.gradeId == gradeId) && (section.isBlank() || it.section == section)
        }
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("\"الرقم\",\"اسم الطالب\",\"الصف\",\"الشعبة\",\"ش1 ف1\",\"ش2 ف1\",\"فصل 1\",\"نصف السنة\",\"ش1 ف2\",\"ش2 ف2\",\"فصل 2\",\"القرار\",\"النهائية\"")
        students.forEachIndexed { idx, s ->
            val d = computeDetailedScore(data.scores[s.id]?.get(subjectId), sub?.max ?: 100)
            val cols = listOf(
                (idx + 1).toString(),
                s.name,
                data.getGradeName(s.gradeId),
                s.section,
                d.m1_1?.toString() ?: "-",
                d.m1_2?.toString() ?: "-",
                d.f1?.toString() ?: "-",
                d.mid?.toString() ?: "-",
                d.m2_1?.toString() ?: "-",
                d.m2_2?.toString() ?: "-",
                d.f2?.toString() ?: "-",
                d.decision.toString(),
                d.finalScore?.toString() ?: "-"
            )
            sb.appendLine(cols.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" })
        }
        return sb.toString()
    }

    // Printable A4 HTML for individual student report
    fun buildStudentResultHtml(data: SchoolData, student: StudentItem): String {
        val overall = data.getStudentOverallResult(student.id)
        val absCount = data.attendance.count { it.studentId == student.id && it.status == "غائب" }
        val leaveCount = data.attendance.count { it.studentId == student.id && it.status == "إجازة" }
        val verifyCode = buildVerificationCode(student, data.settings.academicYear, overall)
        val rows = data.subjects.mapIndexed { idx, sub ->
            val d = computeDetailedScore(data.scores[student.id]?.get(sub.id), sub.max)
            val statusTxt = when {
                d.finalScore == null -> "-"
                d.finalScore >= sub.min -> "ناجح"
                else -> "مكمل"
            }
            """
            <tr>
              <td>${idx + 1}</td>
              <td style="text-align:right;font-weight:bold;">${escapeHtml(sub.name)}</td>
              <td>${d.m1_1 ?: "-"}</td>
              <td>${d.m1_2 ?: "-"}</td>
              <td><b>${d.f1 ?: "-"}</b></td>
              <td>${d.mid ?: "-"}</td>
              <td>${d.m2_1 ?: "-"}</td>
              <td>${d.m2_2 ?: "-"}</td>
              <td><b>${d.f2 ?: "-"}</b></td>
              <td><b>${d.decision}</b></td>
              <td style="color:#115E59;font-weight:bold;">${d.finalScore ?: "-"}</td>
              <td>$statusTxt</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            body { font-family: Tahoma, sans-serif; color:#0F172A; margin:0; padding:18px; background:#fff; }
            .sheet { border:3px double #115E59; border-radius:8px; padding:22px; }
            .hdr { display:flex; justify-content:space-between; align-items:center; border-bottom:2px solid #0F766E; padding-bottom:12px; margin-bottom:14px; text-align:center; }
            .hdr .col { flex:1; font-size:12px; font-weight:bold; line-height:1.7; }
            .hdr .mid { flex:1.4; }
            .hdr .mid h2 { margin:0; color:#115E59; font-size:18px; }
            .meta { display:flex; justify-content:space-between; flex-wrap:wrap; background:#F0FDFA; border:1px solid #99F6E4; border-radius:8px; padding:10px 14px; margin-bottom:14px; font-size:12.5px; }
            table { width:100%; border-collapse:collapse; font-size:11.5px; }
            th, td { border:1px solid #CBD5E1; padding:7px 5px; text-align:center; }
            th { background:#E6FFFA; color:#115E59; }
            .stamp { margin-top:14px; padding:8px 12px; border:1px dashed #0F766E; border-radius:6px; background:#F0FDFA; font-size:11.5px; color:#115E59; display:flex; justify-content:space-between; }
            .sigs { display:flex; justify-content:space-between; margin-top:26px; text-align:center; font-size:12px; font-weight:bold; }
            .sig-box { flex:1; margin:0 8px; }
            .sig-line { margin-top:34px; border-top:1.5px dotted #64748B; padding-top:5px; color:#475569; font-size:11px; }
            @media print { @page { size: A4 portrait; margin: 10mm; } }
          </style>
        </head>
        <body>
          <div class="sheet">
            <div class="hdr">
              <div class="col">جمهورية العراق<br>وزارة التربية<br>${escapeHtml(data.settings.directorate)}</div>
              <div class="mid"><h2>${escapeHtml(data.settings.schoolName)}</h2><div>وثيقة / بطاقة درجات الطالب</div></div>
              <div class="col">العام الدراسي<br>${escapeHtml(data.settings.academicYear)}<br>النتيجة: ${escapeHtml(overall.status)} (${overall.avgText})</div>
            </div>
            <div style="text-align:left;font-size:11px;color:#475569;margin-bottom:8px;font-weight:bold;">تاريخ الإصدار: ${escapeHtml(currentArabicDateTime())}</div>
            <div class="meta">
              <div><b>اسم الطالب:</b> ${escapeHtml(student.name)}</div>
              <div><b>الصف:</b> ${escapeHtml(data.getGradeName(student.gradeId))}</div>
              <div><b>الشعبة:</b> (${escapeHtml(student.section)}) — الغياب: $absCount | الإجازة: $leaveCount</div>
            </div>
            <table>
              <thead>
                <tr>
                  <th>ت</th><th>المادة</th><th>ش1</th><th>ش2</th><th>ف1</th>
                  <th>نصف السنة</th><th>ش1</th><th>ش2</th><th>ف2</th><th>قرار</th><th>النهائية</th><th>الحالة</th>
                </tr>
              </thead>
              <tbody>$rows</tbody>
            </table>
            <div class="stamp">
              <span>رمز التحقق الإلكتروني للوثيقة: <b>$verifyCode</b></span>
              <span>الإصدار الموحّد v$APP_VERSION</span>
            </div>
            <div class="sigs">
              <div class="sig-box">توقيع ولي الأمر<div class="sig-line">الاسم والتوقيع</div></div>
              <div class="sig-box">المرشد التربوي / مسؤول الدرجات<div class="sig-line">التوقيع</div></div>
              <div class="sig-box">مدير المدرسة<div class="sig-line">${escapeHtml(data.settings.principalName)}<br>(الختم الرسمي)</div></div>
            </div>
          </div>
        </body>
        </html>
        """.trimIndent()
    }

    fun buildFullSystemReportHtml(data: SchoolData): String {
        val gradeRows = data.grades.joinToString("\n") { g ->
            "<tr><td><b>${escapeHtml(g.name)}</b></td><td>${escapeHtml(g.sections.joinToString(" ، "))}</td><td>${data.students.count { it.gradeId == g.id }}</td></tr>"
        }
        val teacherRows = data.teachers.mapIndexed { i, t ->
            val assign = t.assignments.joinToString(" | ") { a ->
                "${data.getSubject(a.subjectId)?.name ?: "مادة"} (${data.getGradeName(a.gradeId)}-${a.section})"
            }.ifBlank { "-" }
            "<tr><td>${i + 1}</td><td><b>${escapeHtml(t.name)}</b></td><td>${escapeHtml(t.username)}</td><td>${escapeHtml(assign)}</td></tr>"
        }.joinToString("\n")
        val studentRows = data.students.mapIndexed { i, s ->
            val abs = data.attendance.count { it.studentId == s.id && it.status == "غائب" }
            val overall = data.getStudentOverallResult(s.id)
            "<tr><td>${i + 1}</td><td><b>${escapeHtml(s.name)}</b></td><td>${escapeHtml(data.getGradeName(s.gradeId))} (${escapeHtml(s.section)})</td><td>${escapeHtml(s.parentUser)}</td><td>${overall.avgText} (${escapeHtml(overall.status)})</td><td>غياب: $abs</td></tr>"
        }.joinToString("\n")

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            body { font-family: Tahoma, sans-serif; padding:20px; color:#0F172A; }
            h2 { text-align:center; color:#115E59; margin-bottom:4px; }
            h3 { color:#0F766E; border-bottom:1.5px solid #99F6E4; padding-bottom:4px; margin-top:18px; }
            table { width:100%; border-collapse:collapse; margin-bottom:12px; font-size:12px; }
            th, td { border:1px solid #CBD5E1; padding:7px; text-align:right; }
            th { background:#E6FFFA; color:#115E59; }
            @media print { @page { size: A4 portrait; margin: 12mm; } }
          </style>
        </head>
        <body>
          <h2>${escapeHtml(data.settings.schoolName)} — التقرير الشامل</h2>
          <p style="text-align:center;font-size:12px;color:#475569;">${escapeHtml(data.settings.directorate)} • العام الدراسي ${escapeHtml(data.settings.academicYear)}<br>تاريخ التصدير: ${escapeHtml(currentArabicDateTime())}</p>
          <h3>الصفوف والشعب (${data.grades.size})</h3>
          <table><thead><tr><th>الصف</th><th>الشعب</th><th>عدد الطلاب</th></tr></thead><tbody>$gradeRows</tbody></table>
          <h3>الكادر التدريسي (${data.teachers.size})</h3>
          <table><thead><tr><th>ت</th><th>الاسم</th><th>المستخدم</th><th>الإسناد</th></tr></thead><tbody>$teacherRows</tbody></table>
          <h3>الطلاب (${data.students.size})</h3>
          <table><thead><tr><th>ت</th><th>الاسم</th><th>الصف والشعبة</th><th>ولي الأمر</th><th>المعدل</th><th>الحضور</th></tr></thead><tbody>$studentRows</tbody></table>
          <p style="text-align:center;font-size:11px;color:#64748B;margin-top:20px;">إعداد وتصميم: الأستاذ علي عبد الكريم جازع — الإصدار v$APP_VERSION</p>
        </body>
        </html>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
