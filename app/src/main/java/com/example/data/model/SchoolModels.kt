package com.example.data.model

import com.squareup.moshi.JsonClass
import java.util.UUID
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

const val APP_VERSION = "2.0.0"

@JsonClass(generateAdapter = true)
data class SchoolSettings(
    val schoolName: String = "متوسطة الغد المبارك للبنين",
    val directorate: String = "المديرية العامة لتربية ذي قار",
    val principalName: String = "حسين طعيمة ياسين",
    val academicYear: String = "2026 - 2027",
    val adminUser: String = "admin",
    val adminPass: String = "1234",
    val supabaseUrl: String = "",
    val supabaseKey: String = "",
    val schoolCode: String = "alghad_dhiqar_01",
    val autoCloudSync: Boolean = true
)

@JsonClass(generateAdapter = true)
data class GradeItem(
    val id: String,
    val name: String,
    val sections: List<String> = listOf("أ")
)

@JsonClass(generateAdapter = true)
data class SubjectItem(
    val id: String,
    val name: String,
    val max: Int = 100,
    val min: Int = 50
)

@JsonClass(generateAdapter = true)
data class TeachingAssignment(
    val subjectId: String,
    val gradeId: String,
    val section: String
)

@JsonClass(generateAdapter = true)
data class TeacherProfile(
    val title: String = "مدرس",
    val specialization: String = "التربية والعلوم الاجتماعية",
    val qualification: String = "بكالوريوس",
    val appointmentDate: String = "2023-01-01",
    val jobNumber: String = "",
    val email: String = "",
    val address: String = "ذي قار",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class TeacherItem(
    val id: String,
    val name: String,
    val username: String,
    val password: String = "1234",
    val phone: String = "",
    val assignments: List<TeachingAssignment> = emptyList(),
    val profile: TeacherProfile = TeacherProfile()
)

@JsonClass(generateAdapter = true)
data class StudentItem(
    val id: String,
    val name: String,
    val gradeId: String,
    val section: String,
    val parentUser: String,
    val parentPass: String = "1234",
    val phone: String = ""
)

@JsonClass(generateAdapter = true)
data class SubjectScore(
    val m1_1: Int? = null,
    val m1_2: Int? = null,
    val f1: Int? = null,
    val mid: Int? = null,
    val m2_1: Int? = null,
    val m2_2: Int? = null,
    val f2: Int? = null,
    val decision: Int = 0
)

@JsonClass(generateAdapter = true)
data class AttendanceRecord(
    val id: String,
    val studentId: String,
    val date: String,
    val status: String, // حاضر، غائب، إجازة
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class ExamItem(
    val id: String,
    val gradeId: String,
    val section: String = "",
    val subjectId: String,
    val date: String,
    val day: String,
    val time: String = "08:30 ص",
    val room: String = "",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class HomeworkItem(
    val id: String,
    val gradeId: String,
    val section: String = "",
    val subjectId: String,
    val title: String,
    val dueDate: String,
    val teacherName: String,
    val details: String = ""
)

@JsonClass(generateAdapter = true)
data class AnnouncementItem(
    val id: String,
    val title: String,
    val targetGrade: String = "",
    val targetSection: String = "",
    val targetStudentId: String = "",
    val targetStudentName: String = "",
    val date: String,
    val priority: String = "مهم", // عام، مهم، عاجل
    val body: String
)

@JsonClass(generateAdapter = true)
data class ScientificNotice(
    val id: String,
    val title: String,
    val gradeId: String,
    val section: String = "",
    val date: String,
    val author: String,
    val body: String
)

@JsonClass(generateAdapter = true)
data class EvaluationItem(
    val id: String,
    val studentId: String,
    val behavior: String = "ممتاز",
    val participation: String = "فعال",
    val commitment: String = "منتظم",
    val note: String = "",
    val date: String
)

@JsonClass(generateAdapter = true)
data class MessageItem(
    val id: String,
    val fromRole: String,
    val fromName: String,
    val toStudentId: String,
    val text: String,
    val date: String
)

@JsonClass(generateAdapter = true)
data class NewsItem(
    val id: String,
    val title: String,
    val date: String,
    val body: String
)

@JsonClass(generateAdapter = true)
data class LibraryItem(
    val id: String,
    val title: String,
    val category: String,
    val note: String
)

@JsonClass(generateAdapter = true)
data class TeacherMessage(
    val id: String,
    val teacherId: String,
    val teacherName: String,
    val fromName: String,
    val title: String,
    val body: String,
    val date: String
)

@JsonClass(generateAdapter = true)
data class AdminTeacherNotice(
    val id: String,
    val title: String,
    val body: String,
    val deadline: String = "",
    val date: String,
    val author: String = "إدارة المدرسة"
)

@JsonClass(generateAdapter = true)
data class TeacherDocSubmission(
    val id: String,
    val teacherId: String,
    val teacherName: String,
    val noticeId: String = "",
    val title: String,
    val fileName: String,
    val mimeType: String,
    val localPath: String = "",
    val date: String,
    val status: String = "pending", // pending, approved, resubmit
    val adminNote: String = ""
)

@JsonClass(generateAdapter = true)
data class SchoolData(
    val settings: SchoolSettings = SchoolSettings(),
    val grades: List<GradeItem> = emptyList(),
    val subjects: List<SubjectItem> = emptyList(),
    val teachers: List<TeacherItem> = emptyList(),
    val students: List<StudentItem> = emptyList(),
    val scores: Map<String, Map<String, SubjectScore>> = emptyMap(),
    val attendance: List<AttendanceRecord> = emptyList(),
    val exams: List<ExamItem> = emptyList(),
    val homework: List<HomeworkItem> = emptyList(),
    val announcements: List<AnnouncementItem> = emptyList(),
    val scientificNotices: List<ScientificNotice> = emptyList(),
    val evaluations: List<EvaluationItem> = emptyList(),
    val messages: List<MessageItem> = emptyList(),
    val news: List<NewsItem> = emptyList(),
    val library: List<LibraryItem> = emptyList(),
    val teacherMessages: List<TeacherMessage> = emptyList(),
    val adminTeacherNotices: List<AdminTeacherNotice> = emptyList(),
    val teacherDocSubmissions: List<TeacherDocSubmission> = emptyList()
)

enum class UserRole(val labelAr: String) {
    ADMIN("إدارة المدرسة"),
    TEACHER("حساب مدرس"),
    PARENT("بوابة ولي الأمر")
}

data class UserSession(
    val role: UserRole,
    val id: String,
    val name: String
)

enum class AppTab(val labelAr: String) {
    DASHBOARD("الرئيسية"),
    CLASSES("الصفوف والشعب"),
    STUDENTS("الطلاب"),
    TEACHERS("المدرسون"),
    SUBJECTS("المواد"),
    SCORES("الدرجات"),
    ATTENDANCE("الحضور والغياب"),
    EXAMS("جدول الامتحانات"),
    HOMEWORK("الواجبات البيتية"),
    ANNOUNCEMENTS("تبليغات الإدارة"),
    TEACHER_DOCS("أوراق المدرسين"),
    REPORTS("النتيجة الرسمية A4"),
    SETTINGS("الإعدادات والسحابة"),
    PROFILE_INFO("معلومات الأستاذ"),
    SCI_NOTICES("التبليغات العلمية"),
    EVALUATIONS("سجل التقييمات"),
    MESSAGES("المراسلة"),
    NEWS("الأخبار والمقالات"),
    LIBRARY("المكتبة"),
    PARENT_RESULT("درجات ونتيجة الطالب"),
    PARENT_ATTENDANCE("سجل الحضور والغياب"),
    PARENT_EXAMS("جدول الامتحانات"),
    PARENT_HOMEWORK("الواجبات البيتية"),
    PARENT_ANNOUNCEMENTS("التبليغات المستلمة")
}

data class ComputedScore(
    val m1_1: Int?,
    val m1_2: Int?,
    val f1: Int?,
    val mid: Int?,
    val m2_1: Int?,
    val m2_2: Int?,
    val f2: Int?,
    val decision: Int,
    val baseFinal: Int?,
    val finalScore: Int?
)

data class StudentOverallResult(
    val avgText: String,
    val avgValue: Double?,
    val status: String, // ناجح، إكمال، راسب، لم تُدخل
    val failSubjects: Int,
    val scoredCount: Int
)

data class AppNotification(
    val id: String,
    val kind: String,
    val title: String,
    val body: String,
    val date: String,
    val urgent: Boolean,
    val targetTab: AppTab
)

data class GlobalSearchResult(
    val category: String,
    val title: String,
    val meta: String,
    val targetTab: AppTab,
    val studentId: String? = null,
    val subjectId: String? = null
)

fun generateUid(prefix: String): String =
    "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"

fun computeDetailedScore(score: SubjectScore?, maxScore: Int = 100): ComputedScore {
    val s = score ?: SubjectScore()
    val f1List = listOfNotNull(s.m1_1, s.m1_2)
    val f1 = if (f1List.isNotEmpty()) f1List.average().roundToInt() else s.f1

    val f2List = listOfNotNull(s.m2_1, s.m2_2)
    val f2 = if (f2List.isNotEmpty()) f2List.average().roundToInt() else s.f2

    val decision = if (s.decision == 5 || s.decision == 10) s.decision else 0
    val finList = listOfNotNull(f1, s.mid, f2)
    val baseFinal = if (finList.isNotEmpty()) finList.average().roundToInt() else null
    val finalScore = baseFinal?.let { min(maxScore, it + decision) }

    return ComputedScore(
        m1_1 = s.m1_1,
        m1_2 = s.m1_2,
        f1 = f1,
        mid = s.mid,
        m2_1 = s.m2_1,
        m2_2 = s.m2_2,
        f2 = f2,
        decision = decision,
        baseFinal = baseFinal,
        finalScore = finalScore
    )
}

fun SchoolData.getGradeName(gradeId: String): String =
    grades.find { it.id == gradeId }?.name ?: "-"

fun SchoolData.getSubject(subjectId: String): SubjectItem? =
    subjects.find { it.id == subjectId }

fun SchoolData.getStudent(studentId: String): StudentItem? =
    students.find { it.id == studentId }

fun SchoolData.getStudentOverallResult(studentId: String): StudentOverallResult {
    var sum = 0
    var count = 0
    var failSubjects = 0
    val studentScores = scores[studentId].orEmpty()
    subjects.forEach { sub ->
        val d = computeDetailedScore(studentScores[sub.id], sub.max)
        if (d.finalScore != null) {
            sum += d.finalScore
            count++
            if (d.finalScore < sub.min) failSubjects++
        }
    }
    val avgVal = if (count > 0) sum.toDouble() / count else null
    val avgText = avgVal?.let { String.format(java.util.Locale.US, "%.1f", it) } ?: "-"
    val status = when {
        count == 0 -> "لم تُدخل"
        failSubjects == 0 -> "ناجح"
        failSubjects <= 2 -> "إكمال"
        else -> "راسب"
    }
    return StudentOverallResult(avgText, avgVal, status, failSubjects, count)
}

fun buildVerificationCode(
    student: StudentItem,
    academicYear: String,
    overall: StudentOverallResult
): String {
    val raw = "${student.id}|$academicYear|${overall.avgText}|${overall.status}"
    var hash = 0
    for (ch in raw) {
        hash = ((hash shl 5) - hash + ch.code)
    }
    return "ALG-${abs(hash).toString(36).uppercase()}-${student.id.uppercase()}"
}

fun defaultSchoolData(): SchoolData = SchoolData(
    settings = SchoolSettings(),
    grades = listOf(
        GradeItem("g1", "الأول متوسط", listOf("أ", "ب", "ج", "د")),
        GradeItem("g2", "الثاني متوسط", listOf("أ", "ب", "ج")),
        GradeItem("g3", "الثالث متوسط", listOf("أ", "ب", "ج"))
    ),
    subjects = listOf(
        SubjectItem("sub1", "التربية الإسلامية", 100, 50),
        SubjectItem("sub2", "اللغة العربية", 100, 50),
        SubjectItem("sub3", "اللغة الإنكليزية", 100, 50),
        SubjectItem("sub4", "الرياضيات", 100, 50),
        SubjectItem("sub5", "الاجتماعيات", 100, 50),
        SubjectItem("sub6", "العلوم / الأحياء", 100, 50),
        SubjectItem("sub7", "الحاسوب", 100, 50)
    ),
    teachers = listOf(
        TeacherItem(
            id = "t1",
            name = "الأستاذ علي عبد الكريم جازع",
            username = "ali",
            password = "1234",
            phone = "07800000001",
            assignments = listOf(
                TeachingAssignment("sub5", "g1", "أ"),
                TeachingAssignment("sub5", "g1", "ب")
            ),
            profile = TeacherProfile(
                title = "مدرس",
                specialization = "الاجتماعيات والجغرافيا",
                qualification = "بكالوريوس تربية",
                address = "ذي قار"
            )
        ),
        TeacherItem(
            id = "t2",
            name = "الأستاذ سلطان نعيم مدلول",
            username = "sultan",
            password = "1234",
            phone = "07800000002",
            assignments = listOf(
                TeachingAssignment("sub1", "g1", "أ"),
                TeachingAssignment("sub1", "g2", "أ")
            ),
            profile = TeacherProfile(
                title = "مدرس",
                specialization = "التربية الإسلامية",
                qualification = "بكالوريوس تربية إسلامية",
                address = "ذي قار"
            )
        )
    ),
    students = listOf(
        StudentItem("s101", "أحمد محمد علي حسين", "g1", "أ", "s101", "1234", "07811111111"),
        StudentItem("s102", "حسين كاظم جاسم", "g1", "أ", "s102", "1234", "07822222222"),
        StudentItem("s103", "مصطفى حسن كريم", "g1", "ب", "s103", "1234", "07833333333"),
        StudentItem("s104", "علي رضا جبار", "g2", "أ", "s104", "1234", "07844444444"),
        StudentItem("s105", "سجاد حيدر عبد الله", "g3", "أ", "s105", "1234", "07855555555")
    ),
    scores = mapOf(
        "s101" to mapOf(
            "sub1" to SubjectScore(86, 90, 88, 90, 91, 93, 92, 0),
            "sub5" to SubjectScore(84, 86, 85, 87, 90, 92, 91, 0)
        ),
        "s102" to mapOf(
            "sub1" to SubjectScore(70, 74, 72, 68, 74, 76, 75, 0),
            "sub5" to SubjectScore(58, 62, 60, 55, 65, 67, 66, 0)
        )
    ),
    attendance = listOf(
        AttendanceRecord("a1", "s101", "2026-12-28", "حاضر", ""),
        AttendanceRecord("a2", "s101", "2026-12-29", "إجازة", "إجازة مرضية"),
        AttendanceRecord("a3", "s102", "2026-12-29", "غائب", "بدون عذر")
    ),
    exams = listOf(
        ExamItem("ex1", "g1", "أ", "sub5", "2027-01-10", "الأحد", "08:30 ص", "قاعة 1", "امتحان نصف السنة"),
        ExamItem("ex2", "g1", "أ", "sub4", "2027-01-12", "الثلاثاء", "08:30 ص", "قاعة 1", "إحضار أدوات هندسية"),
        ExamItem("ex3", "g1", "ب", "sub5", "2027-01-10", "الأحد", "08:30 ص", "قاعة 2", "امتحان نصف السنة")
    ),
    homework = listOf(
        HomeworkItem(
            "hw1", "g1", "أ", "sub5",
            "تلخيص الفصل الثاني (الجغرافيا)", "2027-01-05",
            "الأستاذ علي عبد الكريم جازع", "حل أسئلة نهاية الفصل في الدفتر"
        ),
        HomeworkItem(
            "hw2", "g1", "أ", "sub1",
            "حفظ سورة الرحمن", "2027-01-06",
            "الأستاذ سلطان نعيم مدلول", "تسميع شفهي في الصف"
        )
    ),
    announcements = listOf(
        AnnouncementItem(
            id = "ann1",
            title = "موعد اجتماع أولياء الأمور",
            date = "2026-12-31",
            priority = "مهم",
            body = "تدعو إدارة متوسطة الغد المبارك للبنين أولياء الأمور الكرام لمراجعة المدرسة لمتابعة مستوى الطلبة."
        ),
        AnnouncementItem(
            id = "ann2",
            title = "تعليمات امتحانات نصف السنة",
            targetGrade = "g1",
            date = "2026-12-31",
            priority = "عاجل",
            body = "يرجى الالتزام بالحضور قبل الموعد بربع ساعة وإحضار الهوية المدرسية."
        )
    ),
    scientificNotices = listOf(
        ScientificNotice(
            id = "sn1",
            title = "ملخص وزاري لمادة الاجتماعيات - الأول متوسط",
            gradeId = "g1",
            section = "أ",
            date = "2026-12-30",
            author = "الأستاذ علي عبد الكريم جازع",
            body = "تم رفع ملخص الجغرافيا والتاريخ مع خارطة العراق."
        )
    ),
    evaluations = listOf(
        EvaluationItem(
            id = "ev1",
            studentId = "s101",
            behavior = "ممتاز",
            participation = "فعال",
            commitment = "منتظم",
            note = "متفوق ومواظب على الواجبات",
            date = "2026-12-30"
        )
    ),
    messages = listOf(
        MessageItem(
            id = "m1",
            fromRole = "admin",
            fromName = "إدارة المدرسة",
            toStudentId = "s101",
            text = "مرحباً بكم، نرجو متابعة مستوى الطالب في نصف السنة.",
            date = "2026-12-30"
        )
    ),
    news = listOf(
        NewsItem(
            id = "nw1",
            title = "انطلاق الاستعدادات لامتحانات نصف السنة",
            date = "2026-12-29",
            body = "تعلن إدارة المدرسة عن جاهزية القاعات الامتحانية وجداول المراقبة."
        )
    ),
    library = listOf(
        LibraryItem("lb1", "كتاب الاجتماعيات - الأول متوسط", "منهج دراسي", "النسخة المعتمدة للعام الدراسي"),
        LibraryItem("lb2", "بنك أسئلة نصف السنة - الرياضيات", "ملخصات", "نماذج محلولة للمراجعة")
    ),
    adminTeacherNotices = listOf(
        AdminTeacherNotice(
            id = "atn1",
            title = "مطلوب تحديث الأوراق الرسمية والهوية التربوية",
            body = "يرجى من جميع المدرسين إرفاق نسخة واضحة من الأمر الإداري أو الهوية التربوية (PDF أو صورة) قبل نهاية الأسبوع.",
            deadline = "2027-01-07",
            date = "2026-12-31",
            author = "إدارة المدرسة"
        )
    )
)
