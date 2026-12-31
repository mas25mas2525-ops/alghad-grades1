package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminTeacherNotice
import com.example.data.model.AnnouncementItem
import com.example.data.model.AppNotification
import com.example.data.model.AppTab
import com.example.data.model.AttendanceRecord
import com.example.data.model.EvaluationItem
import com.example.data.model.ExamItem
import com.example.data.model.GlobalSearchResult
import com.example.data.model.GradeItem
import com.example.data.model.HomeworkItem
import com.example.data.model.MessageItem
import com.example.data.model.SchoolData
import com.example.data.model.SchoolSettings
import com.example.data.model.ScientificNotice
import com.example.data.model.StudentItem
import com.example.data.model.SubjectItem
import com.example.data.model.SubjectScore
import com.example.data.model.TeacherDocSubmission
import com.example.data.model.TeacherItem
import com.example.data.model.TeacherMessage
import com.example.data.model.TeacherProfile
import com.example.data.model.TeachingAssignment
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.computeDetailedScore
import com.example.data.model.defaultSchoolData
import com.example.data.model.generateUid
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.data.model.getSubject
import com.example.data.remote.SyncResult
import com.example.data.repository.SchoolRepository
import com.example.util.arabicDayName
import com.example.util.currentArabicDateTime
import com.example.util.currentShortTime
import com.example.util.playNotificationChime
import com.example.util.todayIsoDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

data class SchoolUiState(
    val data: SchoolData = defaultSchoolData(),
    val session: UserSession? = null,
    val currentTab: AppTab = AppTab.DASHBOARD,
    val activeGradeFilter: String = "",
    val activeSectionFilter: String = "",
    val activeSubjectFilter: String = "",
    val studentSearchQuery: String = "",
    val selectedGradeStudentId: String = "",
    val reportStudentId: String = "",
    val liveClockText: String = currentArabicDateTime(),
    val syncStatusText: String = "● متصل • حفظ تلقائي",
    val soundEnabled: Boolean = true,
    val unreadNotifCount: Int = 0,
    val isSyncing: Boolean = false,
    val isLoaded: Boolean = false
)

class SchoolViewModel(application: Application) : AndroidViewModel(application) {
    val repository = SchoolRepository(application)

    private val _uiState = MutableStateFlow(
        SchoolUiState(soundEnabled = repository.isSoundEnabled())
    )
    val uiState: StateFlow<SchoolUiState> = _uiState.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private var cloudPushJob: Job? = null

    init {
        viewModelScope.launch {
            val seeded = repository.ensureSeeded()
            _uiState.update { it.copy(data = seeded, isLoaded = true) }
            repository.schoolDataFlow.collect { latest ->
                _uiState.update { state ->
                    val nextUnread = computeUnreadCount(latest, state.session)
                    state.copy(data = latest, unreadNotifCount = nextUnread)
                }
            }
        }

        // Live Arabic clock ticking every second
        viewModelScope.launch {
            while (isActive) {
                _uiState.update { it.copy(liveClockText = currentArabicDateTime()) }
                delay(1000)
            }
        }
    }

    private fun emitToast(msg: String) {
        _toastEvent.tryEmit(msg)
    }

    private fun updateAndPersist(
        syncLabel: String = "تم الحفظ تلقائياً",
        transform: (SchoolData) -> SchoolData
    ) {
        val next = transform(_uiState.value.data)
        _uiState.update {
            it.copy(
                data = next,
                syncStatusText = "● $syncLabel (${currentShortTime()})",
                unreadNotifCount = computeUnreadCount(next, it.session)
            )
        }
        viewModelScope.launch {
            repository.save(next)
            if (next.settings.autoCloudSync && repository.isCloudConfigured(next.settings)) {
                cloudPushJob?.cancel()
                cloudPushJob = launch {
                    delay(1500)
                    when (repository.pushToCloud(next)) {
                        is SyncResult.Success -> _uiState.update {
                            it.copy(syncStatusText = "● تمت المزامنة السحابية (${currentShortTime()})")
                        }
                        is SyncResult.Failure -> Unit
                    }
                }
            }
        }
    }

    // === Auth ===
    fun login(username: String, password: String): Boolean {
        val u = username.trim()
        val p = password.trim()
        if (u.isEmpty() || p.isEmpty()) {
            emitToast("يرجى إدخال اسم المستخدم وكلمة المرور")
            return false
        }
        val d = _uiState.value.data
        val session: UserSession? = when {
            u == d.settings.adminUser && p == d.settings.adminPass ->
                UserSession(UserRole.ADMIN, "admin", "إدارة المدرسة (${d.settings.principalName})")
            else -> {
                val t = d.teachers.find { it.username == u && it.password == p }
                if (t != null) {
                    UserSession(UserRole.TEACHER, t.id, t.name)
                } else {
                    val s = d.students.find { it.parentUser == u && it.parentPass == p }
                    if (s != null) {
                        UserSession(UserRole.PARENT, s.id, "ولي أمر الطالب: ${s.name}")
                    } else null
                }
            }
        }
        if (session == null) {
            emitToast("اسم المستخدم أو كلمة المرور غير صحيحة")
            return false
        }
        val startTab = if (session.role == UserRole.PARENT) AppTab.PARENT_RESULT else AppTab.DASHBOARD
        val reportId = if (session.role == UserRole.PARENT) session.id else d.students.firstOrNull()?.id.orEmpty()
        val unread = computeUnreadCount(d, session)
        _uiState.update {
            it.copy(
                session = session,
                currentTab = startTab,
                reportStudentId = reportId,
                unreadNotifCount = unread
            )
        }
        if (d.settings.autoCloudSync && repository.isCloudConfigured(d.settings)) {
            pullFromCloud(silent = true)
        }
        if (unread > 0) {
            if (_uiState.value.soundEnabled) {
                playNotificationChime(getNotifications(d, session).any { it.urgent })
            }
            emitToast("لديك $unread تبليغ / إشعار جديد")
        }
        return true
    }

    fun logout() {
        _uiState.update {
            it.copy(
                session = null,
                currentTab = AppTab.DASHBOARD,
                activeGradeFilter = "",
                activeSectionFilter = "",
                activeSubjectFilter = "",
                studentSearchQuery = "",
                selectedGradeStudentId = ""
            )
        }
    }

    // === Navigation & Filters ===
    fun switchTab(tab: AppTab) {
        val state = _uiState.value
        var sub = state.activeSubjectFilter
        var gr = state.activeGradeFilter
        var sec = state.activeSectionFilter
        if (tab == AppTab.SCORES && state.session?.role == UserRole.TEACHER) {
            val teacher = state.data.teachers.find { it.id == state.session.id }
            val first = teacher?.assignments?.firstOrNull()
            if (first != null && teacher.assignments.none {
                    it.subjectId == sub && it.gradeId == gr && it.section == sec
                }
            ) {
                sub = first.subjectId
                gr = first.gradeId
                sec = first.section
            }
        } else if (tab == AppTab.SCORES && state.session?.role == UserRole.ADMIN) {
            if (sub.isBlank()) sub = state.data.subjects.firstOrNull()?.id.orEmpty()
            if (gr.isBlank()) gr = state.data.grades.firstOrNull()?.id.orEmpty()
            if (sec.isBlank()) sec = state.data.grades.find { it.id == gr }?.sections?.firstOrNull().orEmpty()
        }
        _uiState.update {
            it.copy(
                currentTab = tab,
                activeSubjectFilter = sub,
                activeGradeFilter = gr,
                activeSectionFilter = sec
            )
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        val home = if (state.session?.role == UserRole.PARENT) AppTab.PARENT_RESULT else AppTab.DASHBOARD
        if (state.currentTab != home) {
            switchTab(home)
            return true
        }
        return false
    }

    fun enterSection(gradeId: String, section: String) {
        _uiState.update {
            it.copy(
                activeGradeFilter = gradeId,
                activeSectionFilter = section,
                currentTab = AppTab.STUDENTS
            )
        }
    }

    fun setGradeFilter(gradeId: String) {
        val nextSec = if (gradeId.isBlank()) "" else _uiState.value.data.grades.find { it.id == gradeId }?.sections?.firstOrNull().orEmpty()
        _uiState.update { it.copy(activeGradeFilter = gradeId, activeSectionFilter = nextSec, selectedGradeStudentId = "") }
    }

    fun setSectionFilter(section: String) {
        _uiState.update { it.copy(activeSectionFilter = section, selectedGradeStudentId = "") }
    }

    fun setSubjectFilter(subjectId: String) {
        _uiState.update { it.copy(activeSubjectFilter = subjectId) }
    }

    fun setTeacherAssignmentFilter(subjectId: String, gradeId: String, section: String) {
        _uiState.update {
            it.copy(
                activeSubjectFilter = subjectId,
                activeGradeFilter = gradeId,
                activeSectionFilter = section,
                selectedGradeStudentId = ""
            )
        }
    }

    fun setStudentSearchQuery(query: String) {
        _uiState.update { it.copy(studentSearchQuery = query, selectedGradeStudentId = "") }
    }

    fun selectGradeStudent(studentId: String) {
        _uiState.update { it.copy(selectedGradeStudentId = studentId) }
    }

    fun openStudentReport(studentId: String) {
        _uiState.update { it.copy(reportStudentId = studentId, currentTab = AppTab.REPORTS) }
    }

    fun openSingleStudentGrades(studentId: String) {
        val st = _uiState.value.data.getStudent(studentId)
        _uiState.update {
            it.copy(
                selectedGradeStudentId = studentId,
                reportStudentId = studentId,
                activeGradeFilter = st?.gradeId ?: it.activeGradeFilter,
                activeSectionFilter = st?.section ?: it.activeSectionFilter,
                activeSubjectFilter = it.activeSubjectFilter.ifBlank { it.data.subjects.firstOrNull()?.id.orEmpty() },
                currentTab = AppTab.SCORES
            )
        }
    }

    // === Grades & Sections CRUD ===
    fun addGrade(name: String, sectionsCsv: String) {
        val clean = name.trim()
        if (clean.isEmpty()) {
            emitToast("أدخل اسم الصف")
            return
        }
        val secs = sectionsCsv.split(",", "،").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("أ") }
        updateAndPersist { d -> d.copy(grades = d.grades + GradeItem(generateUid("g"), clean, secs)) }
        emitToast("تم إضافة الصف بنجاح")
    }

    fun deleteGrade(gradeId: String) {
        updateAndPersist { d -> d.copy(grades = d.grades.filterNot { it.id == gradeId }) }
        if (_uiState.value.activeGradeFilter == gradeId) {
            _uiState.update { it.copy(activeGradeFilter = "", activeSectionFilter = "") }
        }
        emitToast("تم حذف الصف")
    }

    fun addSection(gradeId: String, sectionName: String) {
        val sec = sectionName.trim()
        if (sec.isEmpty()) {
            emitToast("أدخل اسم الشعبة")
            return
        }
        val grade = _uiState.value.data.grades.find { it.id == gradeId } ?: return
        if (grade.sections.contains(sec)) {
            emitToast("هذه الشعبة موجودة بالفعل")
            return
        }
        updateAndPersist { d ->
            d.copy(grades = d.grades.map { if (it.id == gradeId) it.copy(sections = it.sections + sec) else it })
        }
        emitToast("تم إضافة شعبة ($sec)")
    }

    fun deleteSection(gradeId: String, section: String) {
        updateAndPersist { d ->
            d.copy(grades = d.grades.map { if (it.id == gradeId) it.copy(sections = it.sections.filterNot { s -> s == section }) else it })
        }
        if (_uiState.value.activeGradeFilter == gradeId && _uiState.value.activeSectionFilter == section) {
            _uiState.update { it.copy(activeSectionFilter = "") }
        }
        emitToast("تم حذف الشعبة")
    }

    // === Students CRUD & CSV ===
    fun saveStudent(
        existingId: String?,
        name: String,
        gradeId: String,
        section: String,
        parentUser: String,
        parentPass: String,
        phone: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            emitToast("يرجى إدخال اسم الطالب")
            return
        }
        val item = StudentItem(
            id = existingId ?: generateUid("s"),
            name = cleanName,
            gradeId = gradeId,
            section = section,
            parentUser = parentUser.trim().ifBlank { "s${Random.nextInt(1000, 9999)}" },
            parentPass = parentPass.trim().ifBlank { "1234" },
            phone = phone.trim()
        )
        updateAndPersist { d ->
            val list = if (existingId != null) d.students.map { if (it.id == existingId) item else it }
            else d.students + item
            d.copy(students = list)
        }
        emitToast(if (existingId != null) "تم تعديل بيانات الطالب" else "تم إضافة الطالب")
    }

    fun bulkAddStudents(gradeId: String, section: String, namesMultiline: String) {
        val names = namesMultiline.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (names.isEmpty()) {
            emitToast("اكتب اسماً واحداً على الأقل")
            return
        }
        val newItems = names.map { name ->
            StudentItem(
                id = generateUid("s"),
                name = name,
                gradeId = gradeId,
                section = section,
                parentUser = "s${Random.nextInt(1000, 9999)}",
                parentPass = "1234",
                phone = ""
            )
        }
        updateAndPersist { d -> d.copy(students = d.students + newItems) }
        emitToast("تم إضافة ${newItems.size} طالب")
    }

    fun changeParentPassword(studentId: String, newPass: String) {
        val clean = newPass.trim()
        if (clean.isEmpty()) return
        updateAndPersist { d ->
            d.copy(students = d.students.map { if (it.id == studentId) it.copy(parentPass = clean) else it })
        }
        emitToast("تم تحديث كلمة المرور")
    }

    fun deleteStudent(studentId: String) {
        updateAndPersist { d ->
            d.copy(
                students = d.students.filterNot { it.id == studentId },
                scores = d.scores - studentId,
                attendance = d.attendance.filterNot { it.studentId == studentId },
                evaluations = d.evaluations.filterNot { it.studentId == studentId },
                messages = d.messages.filterNot { it.toStudentId == studentId },
                announcements = d.announcements.filterNot { it.targetStudentId == studentId }
            )
        }
        emitToast("تم حذف الطالب بالكامل")
    }

    fun importStudentsCsv(rawCsv: String) {
        val d = _uiState.value.data
        val defaultGrade = _uiState.value.activeGradeFilter.ifBlank { d.grades.firstOrNull()?.id.orEmpty() }
        val defaultSec = _uiState.value.activeSectionFilter.ifBlank {
            d.grades.find { it.id == defaultGrade }?.sections?.firstOrNull() ?: "أ"
        }
        val lines = rawCsv.removePrefix("\uFEFF").lines().map { it.trim() }.filter { it.isNotEmpty() }
        val added = mutableListOf<StudentItem>()
        lines.forEachIndexed { idx, line ->
            val cols = line.split(',', ';').map { it.trim().trim('"') }
            if (idx == 0 && (cols.firstOrNull() == "الاسم" || cols.firstOrNull()?.lowercase() == "name")) return@forEachIndexed
            val name = cols.getOrNull(0)?.trim().orEmpty()
            if (name.isEmpty()) return@forEachIndexed
            val sec = cols.getOrNull(2)?.ifBlank { defaultSec } ?: defaultSec
            val user = cols.getOrNull(3)?.ifBlank { "s${Random.nextInt(1000, 9999)}" } ?: "s${Random.nextInt(1000, 9999)}"
            val pass = cols.getOrNull(4)?.ifBlank { "1234" } ?: "1234"
            val phone = cols.getOrNull(5).orEmpty()
            added.add(StudentItem(generateUid("s"), name, defaultGrade, sec, user, pass, phone))
        }
        if (added.isEmpty()) {
            emitToast("لم يتم العثور على صفوف صالحة في ملف CSV")
            return
        }
        updateAndPersist { data -> data.copy(students = data.students + added) }
        emitToast("تم استيراد ${added.size} طالب بنجاح")
    }

    // === Teachers CRUD ===
    fun saveTeacher(
        existingId: String?,
        name: String,
        username: String,
        password: String,
        phone: String,
        profile: TeacherProfile? = null
    ) {
        val cleanName = name.trim()
        val cleanUser = username.trim()
        if (cleanName.isEmpty() || cleanUser.isEmpty()) {
            emitToast("يرجى إدخال الاسم واسم المستخدم")
            return
        }
        updateAndPersist { d ->
            if (existingId != null) {
                d.copy(teachers = d.teachers.map { t ->
                    if (t.id == existingId) t.copy(
                        name = cleanName,
                        username = cleanUser,
                        password = password.trim().ifBlank { "1234" },
                        phone = phone.trim(),
                        profile = profile ?: t.profile
                    ) else t
                })
            } else {
                d.copy(teachers = d.teachers + TeacherItem(
                    id = generateUid("t"),
                    name = cleanName,
                    username = cleanUser,
                    password = password.trim().ifBlank { "1234" },
                    phone = phone.trim(),
                    assignments = emptyList(),
                    profile = profile ?: TeacherProfile()
                ))
            }
        }
        if (existingId != null && _uiState.value.session?.id == existingId) {
            _uiState.update { it.copy(session = it.session?.copy(name = cleanName)) }
        }
        emitToast("تم حفظ بيانات المدرس")
    }

    fun deleteTeacher(teacherId: String) {
        updateAndPersist { d ->
            d.copy(
                teachers = d.teachers.filterNot { it.id == teacherId },
                teacherMessages = d.teacherMessages.filterNot { it.teacherId == teacherId }
            )
        }
        emitToast("تم حذف المدرس")
    }

    fun addAssignment(teacherId: String, subjectId: String, gradeId: String, section: String) {
        updateAndPersist { d ->
            d.copy(teachers = d.teachers.map { t ->
                if (t.id == teacherId) t.copy(assignments = t.assignments + TeachingAssignment(subjectId, gradeId, section))
                else t
            })
        }
        emitToast("تم إسناد المادة للمدرس")
    }

    fun removeAssignment(teacherId: String, index: Int) {
        updateAndPersist { d ->
            d.copy(teachers = d.teachers.map { t ->
                if (t.id == teacherId) t.copy(assignments = t.assignments.filterIndexed { i, _ -> i != index })
                else t
            })
        }
    }

    // === Subjects CRUD ===
    fun saveSubject(existingId: String?, name: String, max: Int, min: Int) {
        val clean = name.trim()
        if (clean.isEmpty()) {
            emitToast("أدخل اسم المادة")
            return
        }
        val item = SubjectItem(existingId ?: generateUid("sub"), clean, max.coerceAtLeast(1), min.coerceIn(0, max.coerceAtLeast(1)))
        updateAndPersist { d ->
            d.copy(subjects = if (existingId != null) d.subjects.map { if (it.id == existingId) item else it } else d.subjects + item)
        }
        emitToast("تم حفظ المادة")
    }

    fun deleteSubject(subjectId: String) {
        updateAndPersist { d -> d.copy(subjects = d.subjects.filterNot { it.id == subjectId }) }
        if (_uiState.value.activeSubjectFilter == subjectId) {
            _uiState.update { it.copy(activeSubjectFilter = "") }
        }
        emitToast("تم حذف المادة")
    }

    // === Scores ===
    fun saveStudentSubjectScore(studentId: String, subjectId: String, score: SubjectScore) {
        val sub = _uiState.value.data.getSubject(subjectId)
        val computed = computeDetailedScore(score, sub?.max ?: 100)
        val normalized = score.copy(f1 = computed.f1, f2 = computed.f2)
        updateAndPersist("تم حفظ الدرجة") { d ->
            val stScores = d.scores[studentId].orEmpty().toMutableMap()
            stScores[subjectId] = normalized
            val allScores = d.scores.toMutableMap()
            allScores[studentId] = stScores
            d.copy(scores = allScores)
        }
        emitToast("تم حفظ الدرجة وحساب المعدل تلقائياً")
    }

    fun setScoreDecision(studentId: String, subjectId: String, decision: Int) {
        val safe = if (decision == 5 || decision == 10) decision else 0
        val current = _uiState.value.data.scores[studentId]?.get(subjectId) ?: SubjectScore()
        saveStudentSubjectScore(studentId, subjectId, current.copy(decision = safe))
        emitToast(if (safe > 0) "تم تطبيق قرار +$safe درجات" else "تم إلغاء القرار")
    }

    // === Attendance ===
    fun addAttendance(studentId: String, date: String, status: String, note: String) {
        updateAndPersist { d ->
            d.copy(attendance = d.attendance + AttendanceRecord(generateUid("a"), studentId, date, status, note.trim()))
        }
        emitToast("تم حفظ سجل الحضور")
    }

    fun addBulkAttendance(date: String, statuses: Map<String, String>) {
        if (statuses.isEmpty()) return
        val records = statuses.map { (sid, st) ->
            AttendanceRecord(generateUid("a"), sid, date, st, "تسجيل جماعي")
        }
        updateAndPersist { d -> d.copy(attendance = d.attendance + records) }
        emitToast("تم تسجيل الحضور لـ ${records.size} طالب")
    }

    fun deleteAttendance(attendanceId: String) {
        updateAndPersist { d -> d.copy(attendance = d.attendance.filterNot { it.id == attendanceId }) }
        emitToast("تم حذف السجل")
    }

    // === Exams ===
    fun addExam(gradeId: String, section: String, subjectId: String, date: String, day: String, time: String, room: String, notes: String) {
        val resolvedDay = day.trim().ifBlank { arabicDayName(date) }
        updateAndPersist { d ->
            d.copy(exams = d.exams + ExamItem(generateUid("ex"), gradeId, section, subjectId, date, resolvedDay, time.trim().ifBlank { "08:30 ص" }, room.trim(), notes.trim()))
        }
        emitToast("تم إضافة موعد الامتحان")
    }

    fun deleteExam(examId: String) {
        updateAndPersist { d -> d.copy(exams = d.exams.filterNot { it.id == examId }) }
        emitToast("تم الحذف")
    }

    // === Homework ===
    fun addHomework(gradeId: String, section: String, subjectId: String, title: String, details: String, dueDate: String) {
        if (title.trim().isEmpty()) {
            emitToast("أدخل عنوان الواجب")
            return
        }
        val author = _uiState.value.session?.name ?: "الإدارة"
        updateAndPersist { d ->
            d.copy(homework = d.homework + HomeworkItem(generateUid("hw"), gradeId, section, subjectId, title.trim(), dueDate, author, details.trim()))
        }
        emitToast("تم نشر الواجب البيتي")
    }

    fun deleteHomework(id: String) {
        updateAndPersist { d -> d.copy(homework = d.homework.filterNot { it.id == id }) }
        emitToast("تم الحذف")
    }

    // === Announcements ===
    fun addAnnouncement(title: String, body: String, priority: String, targetGrade: String = "", targetSection: String = "", targetStudentId: String = "", targetStudentName: String = "") {
        if (title.trim().isEmpty() || body.trim().isEmpty()) {
            emitToast("أدخل العنوان والنص")
            return
        }
        updateAndPersist { d ->
            d.copy(announcements = d.announcements + AnnouncementItem(
                id = generateUid("ann"),
                title = title.trim(),
                body = body.trim(),
                priority = priority,
                targetGrade = targetGrade,
                targetSection = targetSection,
                targetStudentId = targetStudentId,
                targetStudentName = targetStudentName,
                date = todayIsoDate()
            ))
        }
        if (_uiState.value.soundEnabled) playNotificationChime(urgent = priority == "عاجل")
        emitToast(if (targetStudentId.isNotEmpty()) "تم إرسال التبليغ الخاص لولي الأمر" else "تم نشر التبليغ")
    }

    fun deleteAnnouncement(id: String) {
        updateAndPersist { d -> d.copy(announcements = d.announcements.filterNot { it.id == id }) }
        emitToast("تم الحذف")
    }

    // === Scientific Notices, Evaluations, Messages ===
    fun addScientificNotice(title: String, gradeId: String, body: String) {
        if (title.trim().isEmpty() || body.trim().isEmpty()) {
            emitToast("أكمل الحقول المطلوبة")
            return
        }
        val author = _uiState.value.session?.name ?: "المدرس"
        updateAndPersist { d ->
            d.copy(scientificNotices = d.scientificNotices + ScientificNotice(generateUid("sn"), title.trim(), gradeId, "أ", todayIsoDate(), author, body.trim()))
        }
        emitToast("تم إرسال التبليغ العلمي")
    }

    fun addEvaluation(studentId: String, behavior: String, participation: String, commitment: String, note: String) {
        updateAndPersist { d ->
            d.copy(evaluations = d.evaluations + EvaluationItem(generateUid("ev"), studentId, behavior, participation, commitment, note.trim(), todayIsoDate()))
        }
        emitToast("تم حفظ التقييم")
    }

    fun sendMessage(toStudentId: String, text: String) {
        if (text.trim().isEmpty()) {
            emitToast("اكتب نص الرسالة")
            return
        }
        val session = _uiState.value.session ?: return
        updateAndPersist { d ->
            d.copy(messages = d.messages + MessageItem(generateUid("m"), session.role.name.lowercase(), session.name, toStudentId, text.trim(), todayIsoDate()))
        }
        emitToast("تم إرسال الرسالة")
    }

    // === Teacher Notices & Docs ===
    fun broadcastTeacherNotice(title: String, body: String, deadline: String) {
        if (title.trim().isEmpty() || body.trim().isEmpty()) {
            emitToast("أكمل الحقول المطلوبة")
            return
        }
        val author = _uiState.value.session?.name ?: "إدارة المدرسة"
        updateAndPersist { d ->
            d.copy(adminTeacherNotices = d.adminTeacherNotices + AdminTeacherNotice(generateUid("atn"), title.trim(), body.trim(), deadline.trim(), todayIsoDate(), author))
        }
        if (_uiState.value.soundEnabled) playNotificationChime(urgent = true)
        emitToast("تم إرسال التبليغ لجميع المدرسين")
    }

    fun deleteTeacherNotice(id: String) {
        updateAndPersist { d -> d.copy(adminTeacherNotices = d.adminTeacherNotices.filterNot { it.id == id }) }
        emitToast("تم الحذف")
    }

    fun sendPrivateTeacherMessage(teacherId: String, title: String, body: String) {
        if (title.trim().isEmpty() || body.trim().isEmpty()) {
            emitToast("أكمل الحقول المطلوبة")
            return
        }
        val teacher = _uiState.value.data.teachers.find { it.id == teacherId } ?: return
        val fromName = _uiState.value.session?.name ?: "إدارة المدرسة"
        updateAndPersist { d ->
            d.copy(teacherMessages = d.teacherMessages + TeacherMessage(generateUid("tm"), teacher.id, teacher.name, fromName, title.trim(), body.trim(), todayIsoDate()))
        }
        if (_uiState.value.soundEnabled) playNotificationChime(urgent = true)
        emitToast("تم إرسال التبليغ الخاص")
    }

    fun attachTeacherDocFromUri(teacherId: String, teacherName: String, title: String, noticeId: String, uri: Uri, fileName: String, mimeType: String) {
        val docId = generateUid("tdoc")
        val ext = fileName.substringAfterLast('.', if (mimeType.contains("pdf")) "pdf" else "jpg")
        viewModelScope.launch {
            val savedPath = repository.saveDocFileFromUri(docId, uri, ext)
            val submission = TeacherDocSubmission(
                id = docId,
                teacherId = teacherId,
                teacherName = teacherName,
                noticeId = noticeId,
                title = title.trim().ifBlank { fileName },
                fileName = fileName,
                mimeType = mimeType,
                localPath = savedPath,
                date = todayIsoDate(),
                status = "pending",
                adminNote = ""
            )
            updateAndPersist("تم حفظ الوثيقة") { d ->
                d.copy(teacherDocSubmissions = d.teacherDocSubmissions + submission)
            }
            emitToast("تم حفظ الوثيقة وإرفاقها بنجاح")
        }
    }

    fun attachTeacherDocFromCameraFile(teacherId: String, teacherName: String, title: String, noticeId: String, uri: Uri) {
        attachTeacherDocFromUri(
            teacherId = teacherId,
            teacherName = teacherName,
            title = title.ifBlank { "صورة مستند" },
            noticeId = noticeId,
            uri = uri,
            fileName = "cam_${System.currentTimeMillis()}.jpg",
            mimeType = "image/jpeg"
        )
    }

    fun setTeacherDocStatus(docId: String, status: String, note: String = "") {
        updateAndPersist { d ->
            d.copy(teacherDocSubmissions = d.teacherDocSubmissions.map {
                if (it.id == docId) it.copy(status = status, adminNote = note) else it
            })
        }
        emitToast(if (status == "approved") "تم اعتماد الوثيقة" else "تم طلب إعادة الإرسال")
    }

    fun deleteTeacherDoc(docId: String) {
        val doc = _uiState.value.data.teacherDocSubmissions.find { it.id == docId }
        viewModelScope.launch {
            if (doc != null) repository.deleteDocFile(doc.localPath)
        }
        updateAndPersist { d ->
            d.copy(teacherDocSubmissions = d.teacherDocSubmissions.filterNot { it.id == docId })
        }
        emitToast("تم حذف المرفق")
    }

    // === Settings & Cloud Sync & Backup ===
    fun updateSchoolSettings(schoolName: String, directorate: String, principalName: String, academicYear: String) {
        updateAndPersist { d ->
            d.copy(settings = d.settings.copy(
                schoolName = schoolName.trim().ifBlank { d.settings.schoolName },
                directorate = directorate.trim().ifBlank { d.settings.directorate },
                principalName = principalName.trim().ifBlank { d.settings.principalName },
                academicYear = academicYear.trim().ifBlank { d.settings.academicYear }
            ))
        }
        emitToast("تم حفظ إعدادات المدرسة")
    }

    fun updateCloudSettings(url: String, key: String, code: String, autoSync: Boolean) {
        updateAndPersist { d ->
            d.copy(settings = d.settings.copy(
                supabaseUrl = url.trim(),
                supabaseKey = key.trim(),
                schoolCode = code.trim().ifBlank { "alghad_dhiqar_01" },
                autoCloudSync = autoSync
            ))
        }
        emitToast("تم حفظ إعدادات المزامنة السحابية")
    }

    fun updateAdminCreds(user: String, pass: String) {
        if (user.trim().isEmpty() || pass.trim().isEmpty()) {
            emitToast("أدخل اسم المستخدم وكلمة المرور")
            return
        }
        updateAndPersist { d ->
            d.copy(settings = d.settings.copy(adminUser = user.trim(), adminPass = pass.trim()))
        }
        emitToast("تم تحديث بيانات دخول الإدارة")
    }

    fun pushToCloud(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repository.pushToCloud(_uiState.value.data)
            _uiState.update { state ->
                state.copy(
                    isSyncing = false,
                    syncStatusText = if (result is SyncResult.Success) "● تمت المزامنة السحابية (${currentShortTime()})" else state.syncStatusText
                )
            }
            if (!silent) {
                emitToast(if (result is SyncResult.Success) result.message else (result as SyncResult.Failure).message)
            }
        }
    }

    fun pullFromCloud(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repository.pullFromCloud(_uiState.value.data.settings)
            _uiState.update { state ->
                state.copy(
                    isSyncing = false,
                    syncStatusText = if (result is SyncResult.Success) "● تم التحديث من السحابة (${currentShortTime()})" else state.syncStatusText
                )
            }
            if (!silent) {
                emitToast(if (result is SyncResult.Success) result.message else (result as SyncResult.Failure).message)
            }
        }
    }

    fun manualRefresh() {
        val settings = _uiState.value.data.settings
        if (repository.isCloudConfigured(settings)) {
            pullFromCloud(silent = false)
        } else {
            _uiState.update { it.copy(syncStatusText = "● محدث محلياً (${currentShortTime()})") }
            emitToast("تم تحديث البيانات محلياً بنجاح")
        }
    }

    fun importBackupJson(rawJson: String) {
        runCatching {
            val parsed = repository.parseJsonSafe(rawJson)
            updateAndPersist("تم استعادة النسخة") { parsed }
            emitToast("تم استعادة النسخة الاحتياطية بنجاح")
        }.onFailure {
            emitToast("ملف النسخة الاحتياطية غير صالح")
        }
    }

    // === Notifications & Sound ===
    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        repository.setSoundEnabled(next)
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) playNotificationChime(urgent = false)
        emitToast(if (next) "تم تشغيل النغمة" else "تم كتم النغمة")
    }

    fun getCurrentNotifications(): List<AppNotification> =
        getNotifications(_uiState.value.data, _uiState.value.session)

    private fun getNotifications(d: SchoolData, s: UserSession?): List<AppNotification> {
        if (s == null) return emptyList()
        val list = mutableListOf<AppNotification>()
        when (s.role) {
            UserRole.ADMIN -> {
                d.teacherDocSubmissions.filter { it.status == "pending" || it.status.isBlank() }.forEach { doc ->
                    list.add(AppNotification("doc_${doc.id}", "مرفق مدرس", "${doc.teacherName}: ${doc.title}", doc.fileName, doc.date, false, AppTab.TEACHER_DOCS))
                }
            }
            UserRole.TEACHER -> {
                d.adminTeacherNotices.forEach { n ->
                    list.add(AppNotification("atn_${n.id}", "تعميم إداري", n.title, n.body, n.date, true, AppTab.PARENT_ANNOUNCEMENTS))
                }
                d.teacherMessages.filter { it.teacherId == s.id }.forEach { m ->
                    list.add(AppNotification("tm_${m.id}", "تبليغ خاص", m.title, m.body, m.date, true, AppTab.PARENT_ANNOUNCEMENTS))
                }
            }
            UserRole.PARENT -> {
                val st = d.getStudent(s.id)
                d.announcements.filter { ann ->
                    if (ann.targetStudentId.isNotBlank()) ann.targetStudentId == s.id
                    else ann.targetGrade.isBlank() || (st != null && ann.targetGrade == st.gradeId)
                }.forEach { ann ->
                    list.add(AppNotification("ann_${ann.id}", ann.priority, ann.title, ann.body, ann.date, ann.priority == "عاجل", AppTab.PARENT_ANNOUNCEMENTS))
                }
            }
        }
        return list.reversed()
    }

    private fun computeUnreadCount(d: SchoolData, s: UserSession?): Int {
        if (s == null) return 0
        val seen = repository.getSeenNotificationIds("${s.role.name}_${s.id}")
        return getNotifications(d, s).count { !seen.contains(it.id) }
    }

    fun markAllNotificationsSeen() {
        val s = _uiState.value.session ?: return
        val ids = getCurrentNotifications().map { it.id }.toSet()
        repository.markNotificationsSeen("${s.role.name}_${s.id}", ids)
        _uiState.update { it.copy(unreadNotifCount = 0) }
    }

    fun searchGlobal(query: String): List<GlobalSearchResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val d = _uiState.value.data
        val results = mutableListOf<GlobalSearchResult>()
        d.students.forEach { s ->
            if ("${s.name} ${d.getGradeName(s.gradeId)} ${s.section} ${s.parentUser}".lowercase().contains(q)) {
                results.add(GlobalSearchResult("طالب", s.name, "${d.getGradeName(s.gradeId)} — شعبة ${s.section}", AppTab.REPORTS, studentId = s.id))
            }
        }
        d.teachers.forEach { t ->
            if ("${t.name} ${t.username}".lowercase().contains(q)) {
                results.add(GlobalSearchResult("مدرس", t.name, t.username, AppTab.TEACHERS))
            }
        }
        d.subjects.forEach { sub ->
            if (sub.name.lowercase().contains(q)) {
                results.add(GlobalSearchResult("مادة", sub.name, "من ${sub.min} إلى ${sub.max}", AppTab.SCORES, subjectId = sub.id))
            }
        }
        d.exams.forEach { ex ->
            val subName = d.getSubject(ex.subjectId)?.name ?: "مادة"
            if ("$subName ${ex.date} ${ex.notes}".lowercase().contains(q)) {
                results.add(GlobalSearchResult("امتحان", subName, "${ex.date} — ${ex.time}", AppTab.EXAMS))
            }
        }
        d.homework.forEach { hw ->
            if ("${hw.title} ${hw.details}".lowercase().contains(q)) {
                results.add(GlobalSearchResult("واجب", hw.title, hw.dueDate, AppTab.HOMEWORK))
            }
        }
        return results.take(50)
    }

    // Export builders exposed to Activity
    fun buildStudentsCsv(): String = repository.buildStudentsCsv(_uiState.value.data)
    fun buildScoresCsv(subjectId: String): String =
        repository.buildScoresCsv(_uiState.value.data, subjectId, _uiState.value.activeGradeFilter, _uiState.value.activeSectionFilter)
    fun buildBackupJson(): String = repository.toJson(_uiState.value.data)
    fun buildStudentReportHtml(studentId: String): String? {
        val st = _uiState.value.data.getStudent(studentId) ?: return null
        return repository.buildStudentResultHtml(_uiState.value.data, st)
    }
    fun buildFullReportHtml(): String = repository.buildFullSystemReportHtml(_uiState.value.data)
}
