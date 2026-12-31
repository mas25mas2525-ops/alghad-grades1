package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Announcement
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppTab
import com.example.data.model.SchoolData
import com.example.data.model.UserSession
import com.example.ui.components.SectionContainerCard
import com.example.ui.components.SectionMiniCard
import com.example.ui.components.StatCard
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentSkyLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.PrimaryDarkTeal
import com.example.ui.theme.PrimaryLightMint
import com.example.ui.theme.PrimaryMintBorder
import com.example.ui.theme.PrimaryMintSoft
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PrimaryTealMid
import com.example.ui.theme.SuccessBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TileAmberBg
import com.example.ui.theme.TileAmberEnd
import com.example.ui.theme.TileAmberFg
import com.example.ui.theme.TileAmberStart
import com.example.ui.theme.TileBlueBg
import com.example.ui.theme.TileBlueEnd
import com.example.ui.theme.TileBlueFg
import com.example.ui.theme.TileBlueStart
import com.example.ui.theme.TileGreenBg
import com.example.ui.theme.TileGreenEnd
import com.example.ui.theme.TileGreenFg
import com.example.ui.theme.TileGreenStart
import com.example.ui.theme.TileIndigoBg
import com.example.ui.theme.TileIndigoEnd
import com.example.ui.theme.TileIndigoFg
import com.example.ui.theme.TileIndigoStart
import com.example.ui.theme.TileOrangeBg
import com.example.ui.theme.TileOrangeEnd
import com.example.ui.theme.TileOrangeFg
import com.example.ui.theme.TileOrangeStart
import com.example.ui.theme.TilePinkBg
import com.example.ui.theme.TilePinkEnd
import com.example.ui.theme.TilePinkFg
import com.example.ui.theme.TilePinkStart
import com.example.ui.theme.TilePurpleBg
import com.example.ui.theme.TilePurpleEnd
import com.example.ui.theme.TilePurpleFg
import com.example.ui.theme.TilePurpleStart
import com.example.ui.theme.TileRedBg
import com.example.ui.theme.TileRedEnd
import com.example.ui.theme.TileRedFg
import com.example.ui.theme.TileRedStart

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    data: SchoolData,
    onEnterSection: (gradeId: String, section: String) -> Unit,
    onOpenAnnouncementModal: () -> Unit,
    onOpenStudentGradesSearch: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onManageClasses: () -> Unit
) {
    val totalSections = data.grades.sumOf { it.sections.size }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 2x2 Stat cards grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("إجمالي الطلاب", data.students.size.toString(), Icons.Rounded.School, PrimaryTeal, PrimaryLightMint, Modifier.weight(1f))
            StatCard("الكادر التدريسي", data.teachers.size.toString(), Icons.Rounded.Groups, AccentSky, AccentSkyLight, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("المواد الدراسية", data.subjects.size.toString(), Icons.Rounded.MenuBook, GoldAccent, GoldLight, Modifier.weight(1f))
            StatCard("إجمالي الشعب", totalSections.toString(), Icons.Rounded.Class, SuccessGreen, SuccessBg, Modifier.weight(1f))
        }

        // Quick actions + grades/sections grid
        SectionContainerCard(borderTopColor = PrimaryTeal) {
            Text(
                text = "الوصول السريع للصفوف والشعب",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryDarkTeal
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenAnnouncementModal,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier.testTag("quick_announce_btn")
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("تبليغ لأولياء الأمور")
                }
                Button(
                    onClick = onOpenStudentGradesSearch,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.testTag("quick_student_grades_btn")
                ) {
                    Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("درجات طالب لوحده")
                }
                OutlinedButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier.testTag("quick_global_search_btn")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("بحث شامل")
                }
                Button(
                    onClick = onManageClasses,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                ) {
                    Text("إدارة الصفوف والشعب")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            data.grades.forEach { grade ->
                Text(
                    text = grade.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryDarkTeal,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                )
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
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class TeacherTileSpec(
    val title: String,
    val badge: String,
    val icon: ImageVector,
    val barStart: Color,
    val barEnd: Color,
    val iconBg: Color,
    val badgeFg: Color,
    val onClick: () -> Unit
)

@Composable
fun TeacherDashboardScreen(
    data: SchoolData,
    session: UserSession,
    onSwitchTab: (AppTab) -> Unit,
    onOpenGlobalSearch: () -> Unit
) {
    val teacher = data.teachers.find { it.id == session.id }
    val tiles = listOf(
        TeacherTileSpec("الواجبات البيتية", "${data.homework.size} واجب", Icons.Rounded.AutoStories, TileBlueStart, TileBlueEnd, TileBlueBg, TileBlueFg) { onSwitchTab(AppTab.HOMEWORK) },
        TeacherTileSpec("إرسال تبليغ علمي", "${data.scientificNotices.size} تبليغ", Icons.Rounded.RocketLaunch, TilePinkStart, TilePinkEnd, TilePinkBg, TilePinkFg) { onSwitchTab(AppTab.SCI_NOTICES) },
        TeacherTileSpec("سجل التقييمات", "${data.evaluations.size} سجل", Icons.Rounded.Assignment, TileAmberStart, TileAmberEnd, TileAmberBg, TileAmberFg) { onSwitchTab(AppTab.EVALUATIONS) },
        TeacherTileSpec("إرسال تبليغ إداري", "${data.announcements.size} تبليغ", Icons.Rounded.Announcement, TileRedStart, TileRedEnd, TileRedBg, TileRedFg) { onSwitchTab(AppTab.ANNOUNCEMENTS) },
        TeacherTileSpec("المراسلة", "${data.messages.size} رسالة", Icons.Rounded.Forum, TileIndigoStart, TileIndigoEnd, TileIndigoBg, TileIndigoFg) { onSwitchTab(AppTab.MESSAGES) },
        TeacherTileSpec("التبليغات المستلمة", "${data.adminTeacherNotices.size} تبليغ", Icons.Rounded.NotificationsActive, TileOrangeStart, TileOrangeEnd, TileOrangeBg, TileOrangeFg) { onSwitchTab(AppTab.PARENT_ANNOUNCEMENTS) },
        TeacherTileSpec("سجل الدرجات", "إدخال", Icons.Rounded.Grade, TileGreenStart, TileGreenEnd, TileGreenBg, TileGreenFg) { onSwitchTab(AppTab.SCORES) },
        TeacherTileSpec("سجل الحضور", "${data.attendance.size} قيد", Icons.Rounded.Checklist, PrimaryTealMid, PrimaryTeal, PrimaryLightMint, PrimaryDarkTeal) { onSwitchTab(AppTab.ATTENDANCE) },
        TeacherTileSpec("جدول الامتحانات", "${data.exams.size} موعد", Icons.Rounded.CalendarMonth, TilePurpleStart, TilePurpleEnd, TilePurpleBg, TilePurpleFg) { onSwitchTab(AppTab.EXAMS) },
        TeacherTileSpec("المكتبة", "${data.library.size} ملف", Icons.Rounded.MenuBook, AccentSky, AccentSky, AccentSkyLight, AccentSky) { onSwitchTab(AppTab.LIBRARY) },
        TeacherTileSpec("معلوماتي ومرفقاتي", "PDF / كاميرا", Icons.Rounded.Badge, PrimaryTeal, AccentSky, PrimaryMintSoft, PrimaryDarkTeal) { onSwitchTab(AppTab.PROFILE_INFO) },
        TeacherTileSpec("بحث شامل", "كل السجلات", Icons.Rounded.Search, PrimaryDarkTeal, PrimaryTeal, PrimaryLightMint, PrimaryDarkTeal) { onOpenGlobalSearch() }
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Teacher Profile Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, PrimaryMintBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(PrimaryMintSoft, Color.White, AccentSkyLight.copy(alpha = 0.5f))))
                    .padding(vertical = 20.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(3.dp, PrimaryTeal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(38.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("الأستاذ", style = MaterialTheme.typography.labelMedium, color = PrimaryTeal)
                Text(
                    text = teacher?.name ?: session.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${data.settings.schoolName} • ${data.settings.directorate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Color-coded 2-column tile grid
        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tile ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = tile.onClick),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, tile.barStart.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Brush.horizontalGradient(listOf(tile.barStart, tile.barEnd)))
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(tile.iconBg)
                                        .border(1.dp, tile.barStart.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tile.icon, contentDescription = tile.title, tint = tile.badgeFg, modifier = Modifier.size(28.dp))
                                }
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = tile.iconBg,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = tile.badge,
                                        color = tile.badgeFg,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
