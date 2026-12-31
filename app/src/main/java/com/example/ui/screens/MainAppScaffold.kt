package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Announcement
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.APP_VERSION
import com.example.data.model.AppTab
import com.example.data.model.SchoolData
import com.example.data.model.TeacherDocSubmission
import com.example.data.model.TeacherItem
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.data.model.getGradeName
import com.example.data.model.getStudent
import com.example.ui.components.BadgeStyle
import com.example.ui.components.HeroBanner
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AppBg
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryLightMint
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SchoolUiState
import com.example.viewmodel.SchoolViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

private data class DrawerNavItem(
    val tab: AppTab?,
    val label: String,
    val icon: ImageVector,
    val isSearch: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    state: SchoolUiState,
    viewModel: SchoolViewModel,
    snackbarHostState: SnackbarHostState,
    onExportStudentsCsv: () -> Unit,
    onImportStudentsCsv: () -> Unit,
    onExportScoresCsv: (String) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onPrintStudentPdf: (String) -> Unit,
    onPrintFullSystemPdf: () -> Unit,
    onPickTeacherDocFile: (teacherId: String, teacherName: String, title: String, noticeId: String) -> Unit,
    onCaptureTeacherDocCamera: (teacherId: String, teacherName: String, title: String, noticeId: String) -> Unit,
    onOpenDoc: (TeacherDocSubmission) -> Unit,
    onShareDoc: (TeacherDocSubmission) -> Unit
) {
    val session = state.session ?: return
    val data = state.data
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showGlobalSearch by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showQuickAnnounce by remember { mutableStateOf(false) }
    var showStudentGradesSearch by remember { mutableStateOf(false) }

    BackHandler(enabled = drawerState.isOpen || state.currentTab != (if (session.role == UserRole.PARENT) AppTab.PARENT_RESULT else AppTab.DASHBOARD)) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    val drawerItems = remember(session.role) {
        when (session.role) {
            UserRole.ADMIN -> listOf(
                DrawerNavItem(null, "بحث شامل في النظام", Icons.Rounded.Search, isSearch = true),
                DrawerNavItem(AppTab.DASHBOARD, "الرئيسية", Icons.Rounded.Dashboard),
                DrawerNavItem(AppTab.CLASSES, "الصفوف والشعب", Icons.Rounded.Class),
                DrawerNavItem(AppTab.STUDENTS, "الطلاب", Icons.Rounded.School),
                DrawerNavItem(AppTab.TEACHERS, "المدرسون", Icons.Rounded.Groups),
                DrawerNavItem(AppTab.SUBJECTS, "المواد", Icons.Rounded.MenuBook),
                DrawerNavItem(AppTab.SCORES, "الدرجات", Icons.Rounded.Grade),
                DrawerNavItem(AppTab.ATTENDANCE, "الحضور والغياب", Icons.Rounded.Checklist),
                DrawerNavItem(AppTab.EXAMS, "جدول الامتحانات", Icons.Rounded.CalendarMonth),
                DrawerNavItem(AppTab.HOMEWORK, "الواجبات البيتية", Icons.Rounded.AutoStories),
                DrawerNavItem(AppTab.ANNOUNCEMENTS, "تبليغات الإدارة", Icons.Rounded.Announcement),
                DrawerNavItem(AppTab.TEACHER_DOCS, "تبليغات وأوراق المدرسين", Icons.Rounded.FolderShared),
                DrawerNavItem(AppTab.REPORTS, "النتيجة الرسمية A4", Icons.Rounded.Print),
                DrawerNavItem(AppTab.SETTINGS, "الإعدادات والسحابة", Icons.Rounded.Settings)
            )
            UserRole.TEACHER -> listOf(
                DrawerNavItem(AppTab.DASHBOARD, "لوحة الأستاذ", Icons.Rounded.Dashboard),
                DrawerNavItem(AppTab.PROFILE_INFO, "معلومات الأستاذ ومرفقاتي", Icons.Rounded.Badge),
                DrawerNavItem(AppTab.EXAMS, "جدول الامتحانات", Icons.Rounded.CalendarMonth),
                DrawerNavItem(AppTab.SCI_NOTICES, "إرسال تبليغ علمي", Icons.Rounded.RocketLaunch),
                DrawerNavItem(AppTab.HOMEWORK, "الواجبات البيتية", Icons.Rounded.AutoStories),
                DrawerNavItem(AppTab.ANNOUNCEMENTS, "إرسال تبليغ إداري", Icons.Rounded.Announcement),
                DrawerNavItem(AppTab.EVALUATIONS, "سجل التقييمات", Icons.Rounded.Assignment),
                DrawerNavItem(AppTab.PARENT_ANNOUNCEMENTS, "التبليغات الإدارية المستلمة", Icons.Rounded.NotificationsActive),
                DrawerNavItem(AppTab.MESSAGES, "المراسلة", Icons.Rounded.Forum),
                DrawerNavItem(AppTab.NEWS, "الأخبار والمقالات", Icons.Rounded.Newspaper),
                DrawerNavItem(AppTab.LIBRARY, "المكتبة", Icons.Rounded.MenuBook),
                DrawerNavItem(AppTab.SCORES, "سجل الدرجات", Icons.Rounded.Grade),
                DrawerNavItem(AppTab.ATTENDANCE, "سجل الحضور", Icons.Rounded.Checklist),
                DrawerNavItem(null, "بحث شامل في النظام", Icons.Rounded.Search, isSearch = true)
            )
            UserRole.PARENT -> listOf(
                DrawerNavItem(AppTab.PARENT_RESULT, "سجل الدرجات والنتيجة", Icons.Rounded.Print),
                DrawerNavItem(AppTab.PARENT_ATTENDANCE, "سجل الحضور والغياب", Icons.Rounded.Checklist),
                DrawerNavItem(AppTab.PARENT_EXAMS, "جدول الامتحانات", Icons.Rounded.CalendarMonth),
                DrawerNavItem(AppTab.PARENT_HOMEWORK, "الواجبات البيتية", Icons.Rounded.AutoStories),
                DrawerNavItem(AppTab.PARENT_ANNOUNCEMENTS, "التبليغات المستلمة", Icons.Rounded.NotificationsActive),
                DrawerNavItem(AppTab.EVALUATIONS, "سجل التقييمات", Icons.Rounded.Assignment),
                DrawerNavItem(AppTab.MESSAGES, "المراسلة", Icons.Rounded.Forum),
                DrawerNavItem(AppTab.NEWS, "الأخبار والمقالات", Icons.Rounded.Newspaper),
                DrawerNavItem(AppTab.LIBRARY, "المكتبة", Icons.Rounded.MenuBook),
                DrawerNavItem(null, "بحث شامل في النظام", Icons.Rounded.Search, isSearch = true)
            )
        }
    }

    val topTabs = remember(session.role) {
        when (session.role) {
            UserRole.ADMIN -> listOf(
                AppTab.DASHBOARD, AppTab.CLASSES, AppTab.STUDENTS, AppTab.TEACHERS,
                AppTab.SUBJECTS, AppTab.SCORES, AppTab.ATTENDANCE, AppTab.EXAMS,
                AppTab.HOMEWORK, AppTab.ANNOUNCEMENTS, AppTab.TEACHER_DOCS, AppTab.REPORTS, AppTab.SETTINGS
            )
            UserRole.TEACHER -> listOf(
                AppTab.DASHBOARD, AppTab.SCORES, AppTab.ATTENDANCE, AppTab.HOMEWORK,
                AppTab.EXAMS, AppTab.PROFILE_INFO, AppTab.PARENT_ANNOUNCEMENTS
            )
            UserRole.PARENT -> listOf(
                AppTab.PARENT_RESULT, AppTab.PARENT_ATTENDANCE, AppTab.PARENT_EXAMS,
                AppTab.PARENT_HOMEWORK, AppTab.PARENT_ANNOUNCEMENTS
            )
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(PrimaryLightMint, PrimaryMintSoft, Color.White)))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.5.dp, PrimaryTeal, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(48.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(session.name, style = MaterialTheme.typography.titleMedium, color = PrimaryDarkTeal, textAlign = TextAlign.Center)
                    Text(data.settings.schoolName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    StatusBadge(session.role.labelAr, BadgeStyle.INFO)
                }
                HorizontalDivider(color = BorderLight)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 8.dp)
                ) {
                    drawerItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                            selected = !item.isSearch && state.currentTab == item.tab,
                            icon = { Icon(item.icon, contentDescription = null) },
                            onClick = {
                                scope.launch { drawerState.close() }
                                if (item.isSearch) showGlobalSearch = true
                                else item.tab?.let { viewModel.switchTab(it) }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = PrimaryLightMint,
                                selectedIconColor = PrimaryDarkTeal,
                                selectedTextColor = PrimaryDarkTeal
                            ),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
                HorizontalDivider(color = BorderLight)
                NavigationDrawerItem(
                    label = { Text("تسجيل الخروج", color = DangerRed) },
                    selected = false,
                    icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = DangerRed) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.logout()
                    },
                    modifier = Modifier
                        .padding(8.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = AppBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = PrimaryDarkTeal
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("open_drawer_btn")
                        ) {
                            Icon(Icons.Rounded.Menu, contentDescription = "القائمة الجانبية", tint = PrimaryDarkTeal)
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = data.settings.schoolName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = session.role.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showNotifications = true },
                            modifier = Modifier.testTag("notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (state.unreadNotifCount > 0) {
                                        Badge { Text(state.unreadNotifCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = "الإشعارات", tint = PrimaryTeal)
                            }
                        }
                        IconButton(onClick = { viewModel.toggleSound() }) {
                            Icon(
                                if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (state.soundEnabled) "كتم النغمة" else "تشغيل النغمة",
                                tint = PrimaryTeal
                            )
                        }
                        IconButton(onClick = { showGlobalSearch = true }) {
                            Icon(Icons.Rounded.Search, contentDescription = "بحث شامل", tint = PrimaryTeal)
                        }
                        IconButton(onClick = { viewModel.manualRefresh() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "تحديث ومزامنة", tint = PrimaryTeal)
                        }
                        if (session.role == UserRole.ADMIN) {
                            IconButton(onClick = onPrintFullSystemPdf) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = "تصدير الكل PDF", tint = PrimaryDarkTeal)
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Horizontal quick-access pill tabs matching the web app
                Surface(color = Color.White, shadowElevation = 1.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        topTabs.forEach { tab ->
                            val active = state.currentTab == tab
                            Surface(
                                onClick = { viewModel.switchTab(tab) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) PrimaryTeal else PrimaryMintSoft,
                                border = BorderStroke(1.dp, if (active) PrimaryTeal else BorderLight),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = tab.labelAr,
                                        color = if (active) Color.White else PrimaryDarkTeal,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Main scrollable content area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HeroBanner(
                        title = "أهلاً بك، ${session.name}",
                        subtitle = "${data.settings.schoolName} — العام الدراسي ${data.settings.academicYear}",
                        clockText = state.liveClockText,
                        syncText = state.syncStatusText
                    )

                    when (state.currentTab) {
                        AppTab.DASHBOARD -> {
                            if (session.role == UserRole.ADMIN) {
                                AdminDashboardScreen(
                                    data = data,
                                    onEnterSection = { g, s -> viewModel.enterSection(g, s) },
                                    onOpenAnnouncementModal = { showQuickAnnounce = true },
                                    onOpenStudentGradesSearch = { showStudentGradesSearch = true },
                                    onOpenGlobalSearch = { showGlobalSearch = true },
                                    onManageClasses = { viewModel.switchTab(AppTab.CLASSES) }
                                )
                            } else {
                                TeacherDashboardScreen(
                                    data = data,
                                    session = session,
                                    onSwitchTab = { viewModel.switchTab(it) },
                                    onOpenGlobalSearch = { showGlobalSearch = true }
                                )
                            }
                        }
                        AppTab.CLASSES -> ClassesScreen(
                            data = data,
                            isAdmin = session.role == UserRole.ADMIN,
                            onEnterSection = { g, s -> viewModel.enterSection(g, s) },
                            onAddGrade = { n, secs -> viewModel.addGrade(n, secs) },
                            onDeleteGrade = { viewModel.deleteGrade(it) },
                            onAddSection = { g, s -> viewModel.addSection(g, s) },
                            onDeleteSection = { g, s -> viewModel.deleteSection(g, s) }
                        )
                        AppTab.STUDENTS -> StudentsScreen(
                            data = data,
                            activeGradeFilter = state.activeGradeFilter,
                            activeSectionFilter = state.activeSectionFilter,
                            onGradeFilterChange = { viewModel.setGradeFilter(it) },
                            onSectionFilterChange = { viewModel.setSectionFilter(it) },
                            onSaveStudent = { id, n, g, s, u, p, ph -> viewModel.saveStudent(id, n, g, s, u, p, ph) },
                            onBulkAdd = { g, s, names -> viewModel.bulkAddStudents(g, s, names) },
                            onChangePass = { id, p -> viewModel.changeParentPassword(id, p) },
                            onSendParentNotice = { st, t, pr, b -> viewModel.addAnnouncement(t, b, pr, st.gradeId, st.section, st.id, st.name) },
                            onPrintResult = { viewModel.openStudentReport(it) },
                            onDeleteStudent = { viewModel.deleteStudent(it) },
                            onExportCsv = onExportStudentsCsv,
                            onImportCsv = onImportStudentsCsv
                        )
                        AppTab.TEACHERS -> TeachersScreen(
                            data = data,
                            onSaveTeacher = { id, n, u, p, ph, pr -> viewModel.saveTeacher(id, n, u, p, ph, pr) },
                            onDeleteTeacher = { viewModel.deleteTeacher(it) },
                            onAddAssignment = { tid, sub, g, s -> viewModel.addAssignment(tid, sub, g, s) },
                            onRemoveAssignment = { tid, idx -> viewModel.removeAssignment(tid, idx) },
                            onSendPrivateMessage = { tid, t, b -> viewModel.sendPrivateTeacherMessage(tid, t, b) },
                            onBroadcastNotice = { t, b, dl -> viewModel.broadcastTeacherNotice(t, b, dl) },
                            onAttachDocForTeacher = { teacher: TeacherItem, title: String, isCamera: Boolean ->
                                if (isCamera) onCaptureTeacherDocCamera(teacher.id, teacher.name, title, "")
                                else onPickTeacherDocFile(teacher.id, teacher.name, title, "")
                            }
                        )
                        AppTab.SUBJECTS -> SubjectsScreen(
                            data = data,
                            onSaveSubject = { id, n, mx, mn -> viewModel.saveSubject(id, n, mx, mn) },
                            onDeleteSubject = { viewModel.deleteSubject(it) }
                        )
                        AppTab.SCORES -> ScoresScreen(
                            data = data,
                            session = session,
                            activeSubjectFilter = state.activeSubjectFilter,
                            activeGradeFilter = state.activeGradeFilter,
                            activeSectionFilter = state.activeSectionFilter,
                            searchQuery = state.studentSearchQuery,
                            selectedStudentId = state.selectedGradeStudentId,
                            onSubjectChange = { viewModel.setSubjectFilter(it) },
                            onGradeChange = { viewModel.setGradeFilter(it) },
                            onSectionChange = { viewModel.setSectionFilter(it) },
                            onTeacherAssignmentChange = { sub, g, s -> viewModel.setTeacherAssignmentFilter(sub, g, s) },
                            onSearchChange = { viewModel.setStudentSearchQuery(it) },
                            onSelectStudent = { viewModel.selectGradeStudent(it) },
                            onSaveScore = { sid, subId, sc -> viewModel.saveStudentSubjectScore(sid, subId, sc) },
                            onSetDecision = { sid, subId, dec -> viewModel.setScoreDecision(sid, subId, dec) },
                            onExportCsv = onExportScoresCsv,
                            onPrintResult = { viewModel.openStudentReport(it) }
                        )
                        AppTab.ATTENDANCE -> AttendanceScreen(
                            data = data,
                            activeGradeFilter = state.activeGradeFilter,
                            activeSectionFilter = state.activeSectionFilter,
                            onAddAttendance = { sid, d, st, n -> viewModel.addAttendance(sid, d, st, n) },
                            onAddBulkAttendance = { d, map -> viewModel.addBulkAttendance(d, map) },
                            onDeleteAttendance = { viewModel.deleteAttendance(it) }
                        )
                        AppTab.EXAMS -> ExamsScreen(
                            data = data,
                            session = session,
                            parentMode = false,
                            onAddExam = { g, s, sub, d, day, tm, rm, n -> viewModel.addExam(g, s, sub, d, day, tm, rm, n) },
                            onDeleteExam = { viewModel.deleteExam(it) }
                        )
                        AppTab.HOMEWORK -> HomeworkScreen(
                            data = data,
                            session = session,
                            parentMode = false,
                            onAddHomework = { g, s, sub, t, det, due -> viewModel.addHomework(g, s, sub, t, det, due) },
                            onDeleteHomework = { viewModel.deleteHomework(it) }
                        )
                        AppTab.ANNOUNCEMENTS -> AnnouncementsScreen(
                            data = data,
                            session = session,
                            onAddAnnouncement = { t, b, pr, g -> viewModel.addAnnouncement(t, b, pr, g) },
                            onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) }
                        )
                        AppTab.TEACHER_DOCS -> AdminTeacherDocsScreen(
                            data = data,
                            onBroadcastNotice = { t, b, dl -> viewModel.broadcastTeacherNotice(t, b, dl) },
                            onDeleteNotice = { viewModel.deleteTeacherNotice(it) },
                            onApproveDoc = { viewModel.setTeacherDocStatus(it, "approved") },
                            onRequestResubmit = { id, note -> viewModel.setTeacherDocStatus(id, "resubmit", note) },
                            onOpenDoc = onOpenDoc,
                            onShareDoc = onShareDoc,
                            onDeleteDoc = { viewModel.deleteTeacherDoc(it) }
                        )
                        AppTab.PROFILE_INFO -> TeacherProfileDocsScreen(
                            data = data,
                            session = session,
                            onUpdateProfile = { name, phone, prof ->
                                val t = data.teachers.find { it.id == session.id }
                                if (t != null) viewModel.saveTeacher(t.id, name, t.username, t.password, phone, prof)
                            },
                            onPickFile = { title, nid -> onPickTeacherDocFile(session.id, session.name, title, nid) },
                            onCaptureCamera = { title, nid -> onCaptureTeacherDocCamera(session.id, session.name, title, nid) },
                            onOpenDoc = onOpenDoc,
                            onShareDoc = onShareDoc,
                            onDeleteDoc = { viewModel.deleteTeacherDoc(it) }
                        )
                        AppTab.REPORTS -> OfficialReportScreen(
                            data = data,
                            selectedStudentId = state.reportStudentId,
                            isParentView = false,
                            liveClockText = state.liveClockText,
                            onSelectStudent = { viewModel.openStudentReport(it) },
                            onPrintStudentPdf = onPrintStudentPdf
                        )
                        AppTab.SETTINGS -> SettingsScreen(
                            data = data,
                            isSyncing = state.isSyncing,
                            onSaveSchoolSettings = { n, d, p, y -> viewModel.updateSchoolSettings(n, d, p, y) },
                            onSaveCloudSettings = { u, k, c, a -> viewModel.updateCloudSettings(u, k, c, a) },
                            onPushCloud = { viewModel.pushToCloud(false) },
                            onPullCloud = { viewModel.pullFromCloud(false) },
                            onUpdateAdminCreds = { u, p -> viewModel.updateAdminCreds(u, p) },
                            onExportJsonBackup = onExportJsonBackup,
                            onImportJsonBackup = onImportJsonBackup,
                            onExportFullPdf = onPrintFullSystemPdf
                        )
                        AppTab.SCI_NOTICES -> ScientificNoticesScreen(
                            data = data,
                            canEdit = session.role != UserRole.PARENT,
                            onAdd = { t, g, b -> viewModel.addScientificNotice(t, g, b) }
                        )
                        AppTab.EVALUATIONS -> EvaluationsScreen(
                            data = data,
                            session = session,
                            onAdd = { sid, b, p, c, n -> viewModel.addEvaluation(sid, b, p, c, n) }
                        )
                        AppTab.MESSAGES -> MessagesScreen(
                            data = data,
                            session = session,
                            onSendMessage = { toId, txt -> viewModel.sendMessage(toId, txt) }
                        )
                        AppTab.NEWS -> NewsScreen(data)
                        AppTab.LIBRARY -> LibraryScreen(data)
                        AppTab.PARENT_RESULT -> OfficialReportScreen(
                            data = data,
                            selectedStudentId = session.id,
                            isParentView = true,
                            liveClockText = state.liveClockText,
                            onSelectStudent = {},
                            onPrintStudentPdf = onPrintStudentPdf
                        )
                        AppTab.PARENT_ATTENDANCE -> ParentAttendanceReadOnly(data, session)
                        AppTab.PARENT_EXAMS -> ExamsScreen(data, session, parentMode = true, onAddExam = { _, _, _, _, _, _, _, _ -> }, onDeleteExam = {})
                        AppTab.PARENT_HOMEWORK -> HomeworkScreen(data, session, parentMode = true, onAddHomework = { _, _, _, _, _, _ -> }, onDeleteHomework = {})
                        AppTab.PARENT_ANNOUNCEMENTS -> ReceivedAnnouncementsScreen(
                            data = data,
                            session = session,
                            onGoToProfileDocs = { viewModel.switchTab(AppTab.PROFILE_INFO) }
                        )
                    }

                    // Footer
                    val year = Calendar.getInstance().get(Calendar.YEAR)
                    Text(
                        text = "جميع الحقوق محفوظة © $year — ${data.settings.schoolName}\nإعداد وتصميم: الأستاذ علي عبد الكريم جازع (v$APP_VERSION)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
            }
        }
    }

    // Global Search Modal
    if (showGlobalSearch) {
        var query by remember { mutableStateOf("") }
        val results = viewModel.searchGlobal(query)
        AlertDialog(
            onDismissRequest = { showGlobalSearch = false },
            title = { Text("بحث شامل في كل النظام") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("ابحث عن طالب، مدرس، مادة، امتحان، واجب...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (query.isBlank()) {
                            Text("ابدأ بالكتابة للبحث...", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        } else if (results.isEmpty()) {
                            Text("لا توجد نتائج مطابقة", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                        } else {
                            results.take(25).forEach { r ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showGlobalSearch = false
                                            when {
                                                r.studentId != null -> viewModel.openStudentReport(r.studentId)
                                                r.subjectId != null -> {
                                                    viewModel.setSubjectFilter(r.subjectId)
                                                    viewModel.switchTab(AppTab.SCORES)
                                                }
                                                else -> viewModel.switchTab(r.targetTab)
                                            }
                                        },
                                    colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.45f)),
                                    border = BorderStroke(1.dp, BorderLight)
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            StatusBadge(r.category, BadgeStyle.INFO)
                                            Text(r.title, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                                            Text(r.meta, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                        Text("فتح", style = MaterialTheme.typography.labelLarge, color = PrimaryTeal)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showGlobalSearch = false }) { Text("إغلاق") } }
        )
    }

    // Notifications Center Modal
    if (showNotifications) {
        val list = viewModel.getCurrentNotifications()
        viewModel.markAllNotificationsSeen()
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text("مركز الإشعارات") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (list.isEmpty()) Text("لا توجد إشعارات حالياً.", color = TextSecondary)
                    else list.forEach { n ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showNotifications = false
                                    viewModel.switchTab(n.targetTab)
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, if (n.urgent) DangerRed.copy(alpha = 0.4f) else BorderLight)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge(n.kind, if (n.urgent) BadgeStyle.FAIL else BadgeStyle.INFO)
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                                if (n.body.isNotBlank()) Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showNotifications = false }) { Text("إغلاق") } }
        )
    }

    // Quick Announcement Modal from Dashboard
    if (showQuickAnnounce) {
        var title by remember { mutableStateOf("") }
        var prio by remember { mutableStateOf("مهم") }
        var targetGrade by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showQuickAnnounce = false },
            title = { Text("إرسال تبليغ لأولياء الأمور") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان التبليغ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SimpleDropdownField("الأهمية", prio, listOf("مهم" to "مهم", "عاجل" to "عاجل", "عام" to "عام"), { prio = it })
                    SimpleDropdownField("الفئة", if (targetGrade.isBlank()) "لكل المدرسة" else data.getGradeName(targetGrade), listOf("" to "لكل المدرسة") + data.grades.map { it.id to it.name }, { targetGrade = it })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("نص التبليغ") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { viewModel.addAnnouncement(title, body, prio, targetGrade); showQuickAnnounce = false }) { Text("نشر") } },
            dismissButton = { OutlinedButton(onClick = { showQuickAnnounce = false }) { Text("إلغاء") } }
        )
    }

    // Single Student Grades Search Modal
    if (showStudentGradesSearch) {
        var q by remember { mutableStateOf("") }
        val matches = data.students.filter {
            q.isBlank() || "${it.name} ${data.getGradeName(it.gradeId)} ${it.section} ${it.parentUser}".lowercase().contains(q.trim().lowercase())
        }
        AlertDialog(
            onDismissRequest = { showStudentGradesSearch = false },
            title = { Text("البحث عن طالب وإظهار درجاته لوحده") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("اسم الطالب أو الصف أو الشعبة") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        matches.take(20).forEach { st ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showStudentGradesSearch = false
                                        viewModel.openSingleStudentGrades(st.id)
                                    },
                                colors = CardDefaults.cardColors(containerColor = PrimaryMintSoft.copy(alpha = 0.45f)),
                                border = BorderStroke(1.dp, BorderLight)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.name, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                                        Text("${data.getGradeName(st.gradeId)} — ${st.section}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Text("فتح", color = PrimaryTeal, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { showStudentGradesSearch = false }) { Text("إغلاق") } }
        )
    }
}

@Composable
private fun ParentAttendanceReadOnly(data: SchoolData, session: UserSession) {
    val list = data.attendance.filter { it.studentId == session.id }.reversed()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("سجل حضور وغياب الطالب", style = MaterialTheme.typography.titleLarge, color = PrimaryDarkTeal)
                    StatusBadge("عرض فقط", BadgeStyle.WARN)
                }
                if (list.isEmpty()) Text("لا توجد سجلات مسجلة.", color = TextSecondary)
                else list.forEach { a ->
                    val style = when (a.status) { "حاضر" -> BadgeStyle.PASS; "غائب" -> BadgeStyle.FAIL; else -> BadgeStyle.WARN }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PrimaryMintSoft.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.date, style = MaterialTheme.typography.titleSmall, color = PrimaryDarkTeal)
                            if (a.note.isNotBlank()) Text(a.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusBadge(a.status, style)
                    }
                }
            }
        }
    }
}
