package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainAppScaffold
import com.example.ui.theme.AlghadSchoolTheme
import com.example.util.createTempCameraUri
import com.example.util.openLocalDocument
import com.example.util.printHtmlAsPdf
import com.example.util.shareLocalDocument
import com.example.util.todayIsoDate
import com.example.viewmodel.SchoolViewModel
import kotlinx.coroutines.launch

private data class PendingDocRequest(
    val teacherId: String,
    val teacherName: String,
    val title: String,
    val noticeId: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AlghadSchoolTheme {
                val vm: SchoolViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                // Pending metadata for SAF / Camera launchers
                var pendingCsvContent by remember { mutableStateOf("") }
                var pendingJsonContent by remember { mutableStateOf("") }
                var pendingDocReq by remember { mutableStateOf<PendingDocRequest?>(null) }
                var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

                LaunchedEffect(Unit) {
                    vm.toastEvent.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                // Export CSV (Students / Scores)
                val exportCsvLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("text/csv")
                ) { uri ->
                    if (uri != null && pendingCsvContent.isNotEmpty()) {
                        runCatching {
                            contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(pendingCsvContent.toByteArray(Charsets.UTF_8))
                            }
                            scope.launch { snackbarHostState.showSnackbar("تم تصدير ملف Excel CSV بنجاح") }
                        }.onFailure {
                            scope.launch { snackbarHostState.showSnackbar("تعذر حفظ ملف CSV") }
                        }
                    }
                }

                // Import Students CSV
                val importCsvLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        runCatching {
                            val text = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                            vm.importStudentsCsv(text)
                        }.onFailure {
                            scope.launch { snackbarHostState.showSnackbar("تعذر قراءة ملف CSV") }
                        }
                    }
                }

                // Export JSON Backup
                val exportJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    if (uri != null && pendingJsonContent.isNotEmpty()) {
                        runCatching {
                            contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(pendingJsonContent.toByteArray(Charsets.UTF_8))
                            }
                            scope.launch { snackbarHostState.showSnackbar("تم حفظ النسخة الاحتياطية JSON بنجاح") }
                        }
                    }
                }

                // Import JSON Backup
                val importJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        runCatching {
                            val text = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.readText().orEmpty()
                            vm.importBackupJson(text)
                        }.onFailure {
                            scope.launch { snackbarHostState.showSnackbar("ملف النسخة الاحتياطية غير صالح") }
                        }
                    }
                }

                // Pick PDF or Image via zero-permission SAF OpenDocument
                val pickDocLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    val req = pendingDocReq
                    if (uri != null && req != null) {
                        val fileName = resolveFileName(uri)
                        val mimeType = contentResolver.getType(uri) ?: if (fileName.endsWith(".pdf", true)) "application/pdf" else "image/jpeg"
                        vm.attachTeacherDocFromUri(req.teacherId, req.teacherName, req.title, req.noticeId, uri, fileName, mimeType)
                    }
                }

                // Camera Capture
                val takePictureLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.TakePicture()
                ) { success ->
                    val req = pendingDocReq
                    val camUri = pendingCameraUri
                    if (success && req != null && camUri != null) {
                        vm.attachTeacherDocFromCameraFile(req.teacherId, req.teacherName, req.title, req.noticeId, camUri)
                    }
                }

                val cameraPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        val (uri, _) = createTempCameraUri(this)
                        pendingCameraUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        scope.launch { snackbarHostState.showSnackbar("تم رفض إذن الكاميرا — يمكنك اختيار صورة أو PDF بدلاً من ذلك") }
                    }
                }

                fun launchCameraCapture(req: PendingDocRequest) {
                    pendingDocReq = req
                    val hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        val (uri, _) = createTempCameraUri(this)
                        pendingCameraUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }

                if (uiState.session == null) {
                    LoginScreen(
                        schoolName = uiState.data.settings.schoolName,
                        directorate = uiState.data.settings.directorate,
                        liveClockText = uiState.liveClockText,
                        onLogin = { u, p -> vm.login(u, p) }
                    )
                } else {
                    MainAppScaffold(
                        state = uiState,
                        viewModel = vm,
                        snackbarHostState = snackbarHostState,
                        onExportStudentsCsv = {
                            pendingCsvContent = vm.buildStudentsCsv()
                            exportCsvLauncher.launch("students_${todayIsoDate()}.csv")
                        },
                        onImportStudentsCsv = {
                            importCsvLauncher.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel"))
                        },
                        onExportScoresCsv = { subjectId ->
                            pendingCsvContent = vm.buildScoresCsv(subjectId)
                            exportCsvLauncher.launch("scores_${todayIsoDate()}.csv")
                        },
                        onExportJsonBackup = {
                            pendingJsonContent = vm.buildBackupJson()
                            exportJsonLauncher.launch("school_backup_${todayIsoDate()}.json")
                        },
                        onImportJsonBackup = {
                            importJsonLauncher.launch(arrayOf("application/json", "text/*"))
                        },
                        onPrintStudentPdf = { studentId ->
                            val html = vm.buildStudentReportHtml(studentId)
                            if (html != null) {
                                printHtmlAsPdf(this, html, "Result_${studentId}_${todayIsoDate()}")
                            }
                        },
                        onPrintFullSystemPdf = {
                            val html = vm.buildFullReportHtml()
                            printHtmlAsPdf(this, html, "Alghad_Full_Report_${todayIsoDate()}")
                        },
                        onPickTeacherDocFile = { tid, tname, title, nid ->
                            pendingDocReq = PendingDocRequest(tid, tname, title, nid)
                            pickDocLauncher.launch(arrayOf("application/pdf", "image/*"))
                        },
                        onCaptureTeacherDocCamera = { tid, tname, title, nid ->
                            launchCameraCapture(PendingDocRequest(tid, tname, title, nid))
                        },
                        onOpenDoc = { doc ->
                            val ok = openLocalDocument(this, doc.localPath, doc.mimeType)
                            if (!ok) scope.launch { snackbarHostState.showSnackbar("تعذر فتح المستند — قد يكون محفوظاً على جهاز آخر") }
                        },
                        onShareDoc = { doc ->
                            val ok = shareLocalDocument(this, doc.localPath, doc.mimeType, doc.title)
                            if (!ok) scope.launch { snackbarHostState.showSnackbar("الملف غير متوفر على هذا الجهاز") }
                        }
                    )
                }
            }
        }
    }

    private fun resolveFileName(uri: Uri): String {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                val name = cursor.getString(idx)
                if (!name.isNullOrBlank()) return name
            }
        }
        return "document_${System.currentTimeMillis()}"
    }
}
