package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClassRoom
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.ExamStatus
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.PaymentStatus
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.model.Teacher
import com.example.data.repository.SchoolRepository
import com.example.localization.AppStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenBackBar
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.reports.FeeReceiptPreviewDialog
import com.example.ui.reports.StudentReportPreviewDialog
import com.example.ui.reports.StudentResultSummaryCard
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBackground
import com.example.ui.theme.RedDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletBackground

@Composable
fun AdminDashboardScreen(
    schoolConfig: SchoolConfig,
    teachers: List<Teacher>,
    classes: List<ClassRoom>,
    students: List<Student>,
    attendanceList: List<DailyAttendance>,
    examFolders: List<ExamFolder>,
    examinations: List<Examination>,
    examResults: List<ExamResult>,
    fees: List<Fee>,
    feePayments: List<FeePayment>,
    isOnline: Boolean,
    pendingCount: Int,
    strings: AppStrings,
    language: String,
    onToggleLanguage: () -> Unit,
    onSaveSettings: (String, String, String, String, String, String, String, String) -> Unit,
    onSaveTeacher: (Teacher) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onGenerateClassCode: () -> String,
    onSaveClassRoom: (ClassRoom) -> Unit,
    onDeleteClassRoom: (String) -> Unit,
    onSaveStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    onSaveExamFolder: (ExamFolder) -> Unit,
    onDeleteExamFolder: (String) -> Unit,
    onPublishExam: (Examination) -> Unit,
    onLockExam: (Examination) -> Unit,
    onRecordPayment: (Fee, Student, Double, (FeePayment) -> Unit) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showReportsView by remember { mutableStateOf(false) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var todayDetailFilter by remember { mutableStateOf<String?>(null) } // "PRESENT" or "ABSENT"

    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }
    var showTeacherForm by remember { mutableStateOf(false) }

    var editingClass by remember { mutableStateOf<ClassRoom?>(null) }
    var showClassForm by remember { mutableStateOf(false) }
    var previewClass by remember { mutableStateOf<ClassRoom?>(null) }

    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var showStudentForm by remember { mutableStateOf(false) }
    var studentSearchQuery by remember { mutableStateOf("") }
    var studentClassFilter by remember { mutableStateOf("ALL") }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var inspectFolder by remember { mutableStateOf<ExamFolder?>(null) }

    var feeClassFilter by remember { mutableStateOf("ALL") }
    var feeStatusFilter by remember { mutableStateOf("ALL") }
    var paymentTargetPair by remember { mutableStateOf<Pair<Fee, Student>?>(null) }
    var previewReceipt by remember { mutableStateOf<FeePayment?>(null) }

    var reportExamFilter by remember { mutableStateOf("ALL") }
    var previewResult by remember { mutableStateOf<ExamResult?>(null) }

    BackHandler {
        if (showReportsView) {
            showReportsView = false
        } else {
            onBack()
        }
    }

    val todayIso = remember { SchoolRepository.todayIsoDate() }
    val todayAttendances = remember(attendanceList, todayIso) {
        attendanceList.filter { it.date == todayIso }
    }
    val presentTodayStudents = remember(todayAttendances) {
        todayAttendances.flatMap { att ->
            att.records
                .filter { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name }
                .map { it.studentName to att.className }
        }
    }
    val absentTodayStudents = remember(todayAttendances) {
        todayAttendances.flatMap { att ->
            att.records
                .filter { it.status == AttendanceStatus.ABSENT.name }
                .map { it.studentName to att.className }
        }
    }
    val publishedExamCount = remember(examinations) {
        examinations.count { it.status == ExamStatus.PUBLISHED.name || it.status == ExamStatus.LOCKED.name }
    }
    val unpaidFeeCount = remember(feePayments) {
        feePayments.count { it.status != PaymentStatus.PAID.name }
    }

    Scaffold(
        containerColor = BackgroundLight,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SubScreenBackBar(
                title = if (showReportsView) strings.navReports else strings.adminPortalTitle,
                subtitle = "${schoolConfig.name} • ${schoolConfig.academicYear}",
                onBack = {
                    if (showReportsView) showReportsView = false else onBack()
                },
                language = language,
                onToggleLanguage = onToggleLanguage,
                isOnline = isOnline,
                pendingCount = pendingCount,
                trailingAction = {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!showReportsView) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val items = listOf(
                        Triple(0, strings.navDashboard, Icons.Rounded.Dashboard),
                        Triple(1, strings.navTeachers, Icons.Rounded.Person),
                        Triple(2, strings.navClasses, Icons.Rounded.Class),
                        Triple(3, strings.navStudents, Icons.Rounded.Groups),
                        Triple(4, strings.navExams, Icons.Rounded.FolderSpecial),
                        Triple(5, strings.navFees, Icons.Rounded.Payments)
                    )
                    items.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp)) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag("admin_nav_$idx")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (showReportsView) {
            val publishedResults = remember(examResults, reportExamFilter) {
                val pub = examResults.filter { it.isPublished }
                if (reportExamFilter == "ALL") pub else pub.filter { it.examId == reportExamFilter }
            }
            val publishedExamsList = remember(examinations) {
                examinations.filter { it.status == ExamStatus.PUBLISHED.name || it.status == ExamStatus.LOCKED.name }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (publishedExamsList.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = reportExamFilter == "ALL",
                                onClick = { reportExamFilter = "ALL" },
                                label = { Text(strings.all) }
                            )
                            publishedExamsList.forEach { ex ->
                                FilterChip(
                                    selected = reportExamFilter == ex.id,
                                    onClick = { reportExamFilter = ex.id },
                                    label = { Text("${ex.name} (${ex.className})") }
                                )
                            }
                        }
                    }
                }
                if (publishedResults.isEmpty()) {
                    item { EmptyStateCard(message = strings.noPublishedResultsYet) }
                } else {
                    items(publishedResults, key = { it.id }) { res ->
                        val stu = students.firstOrNull { it.studentId == res.studentId }
                        StudentResultSummaryCard(
                            result = res,
                            student = stu,
                            schoolConfig = schoolConfig,
                            strings = strings,
                            onPreview = { previewResult = res },
                            onFeedback = onFeedback
                        )
                    }
                }
            }
        } else {
            when (selectedTab) {
                0 -> AdminOverviewTab(
                    modifier = Modifier.padding(innerPadding),
                    schoolConfig = schoolConfig,
                    studentCount = students.size,
                    teacherCount = teachers.size,
                    classCount = classes.size,
                    publishedExamCount = publishedExamCount,
                    presentTodayCount = presentTodayStudents.size,
                    absentTodayCount = absentTodayStudents.size,
                    unpaidFeeCount = unpaidFeeCount,
                    strings = strings,
                    onInspectPresentToday = { todayDetailFilter = "PRESENT" },
                    onInspectAbsentToday = { todayDetailFilter = "ABSENT" },
                    onNavigateTab = { selectedTab = it },
                    onOpenReports = { showReportsView = true }
                )

                1 -> AdminTeachersTab(
                    modifier = Modifier.padding(innerPadding),
                    teachers = teachers,
                    classes = classes,
                    strings = strings,
                    onAddTeacher = {
                        editingTeacher = null
                        showTeacherForm = true
                    },
                    onEditTeacher = { t ->
                        editingTeacher = t
                        showTeacherForm = true
                    },
                    onDeleteTeacher = onDeleteTeacher
                )

                2 -> AdminClassesTab(
                    modifier = Modifier.padding(innerPadding),
                    classes = classes,
                    students = students,
                    strings = strings,
                    onAddClass = {
                        editingClass = null
                        showClassForm = true
                    },
                    onPreviewClass = { previewClass = it },
                    onEditClass = { cls ->
                        editingClass = cls
                        showClassForm = true
                    },
                    onDeleteClass = onDeleteClassRoom
                )

                3 -> AdminStudentsTab(
                    modifier = Modifier.padding(innerPadding),
                    students = students,
                    classes = classes,
                    searchQuery = studentSearchQuery,
                    onSearchChange = { studentSearchQuery = it },
                    selectedClassFilter = studentClassFilter,
                    onSelectClassFilter = { studentClassFilter = it },
                    strings = strings,
                    onAddStudent = {
                        editingStudent = null
                        showStudentForm = true
                    },
                    onEditStudent = { stu ->
                        editingStudent = stu
                        showStudentForm = true
                    },
                    onDeleteStudent = onDeleteStudent
                )

                4 -> AdminExamFoldersTab(
                    modifier = Modifier.padding(innerPadding),
                    folders = examFolders,
                    examinations = examinations,
                    strings = strings,
                    onCreateFolder = { showCreateFolderDialog = true },
                    onInspectFolder = { inspectFolder = it },
                    onDeleteFolder = onDeleteExamFolder
                )

                5 -> AdminFeesTab(
                    modifier = Modifier.padding(innerPadding),
                    classes = classes,
                    students = students,
                    fees = fees,
                    feePayments = feePayments,
                    selectedClassFilter = feeClassFilter,
                    onSelectClassFilter = { feeClassFilter = it },
                    selectedStatusFilter = feeStatusFilter,
                    onSelectStatusFilter = { feeStatusFilter = it },
                    strings = strings,
                    onOpenRecordPayment = { fee, student ->
                        paymentTargetPair = fee to student
                    },
                    onPreviewReceipt = { previewReceipt = it }
                )
            }
        }
    }

    // Dialogs & Previews
    if (showSettingsDialog) {
        AdminSettingsDialog(
            schoolConfig = schoolConfig,
            strings = strings,
            onDismiss = { showSettingsDialog = false },
            onSave = { name, motto, addr, phone, email, year, adminCode, teachCode ->
                onSaveSettings(name, motto, addr, phone, email, year, adminCode, teachCode)
                showSettingsDialog = false
            }
        )
    }

    if (todayDetailFilter != null) {
        val isPresent = todayDetailFilter == "PRESENT"
        TodayAttendanceDetailDialog(
            title = if (isPresent) strings.presentStudentsTodayTitle else strings.absentStudentsTodayTitle,
            studentNames = if (isPresent) presentTodayStudents else absentTodayStudents,
            strings = strings,
            onDismiss = { todayDetailFilter = null }
        )
    }

    if (showTeacherForm) {
        TeacherFormDialog(
            initial = editingTeacher,
            strings = strings,
            onDismiss = { showTeacherForm = false },
            onSave = { saved ->
                onSaveTeacher(saved)
                showTeacherForm = false
            }
        )
    }

    if (showClassForm) {
        ClassFormDialog(
            initial = editingClass,
            teachers = teachers,
            academicYear = schoolConfig.academicYear,
            defaultCode = editingClass?.accessCode ?: onGenerateClassCode(),
            onGenerateCode = onGenerateClassCode,
            strings = strings,
            onDismiss = { showClassForm = false },
            onSave = { saved ->
                onSaveClassRoom(saved)
                showClassForm = false
            }
        )
    }

    val clsPreview = previewClass
    if (clsPreview != null) {
        ClassPreviewDialog(
            classRoom = clsPreview,
            students = students,
            strings = strings,
            onDismiss = { previewClass = null }
        )
    }

    if (showStudentForm) {
        StudentFormDialog(
            initial = editingStudent,
            fixedClassRoom = null,
            classes = classes,
            strings = strings,
            onDismiss = { showStudentForm = false },
            onSave = { saved ->
                onSaveStudent(saved)
                showStudentForm = false
            }
        )
    }

    if (showCreateFolderDialog) {
        CreateExamFolderDialog(
            academicYear = schoolConfig.academicYear,
            strings = strings,
            onDismiss = { showCreateFolderDialog = false },
            onSave = { folder ->
                onSaveExamFolder(folder)
                showCreateFolderDialog = false
            }
        )
    }

    val folderTarget = inspectFolder
    if (folderTarget != null) {
        AdminInspectExamFolderDialog(
            folder = folderTarget,
            exams = examinations,
            results = examResults,
            strings = strings,
            onDismiss = { inspectFolder = null },
            onPublishExam = onPublishExam,
            onLockExam = onLockExam,
            onPreviewStudentResult = { previewResult = it }
        )
    }

    val payTarget = paymentTargetPair
    if (payTarget != null) {
        val (fee, stu) = payTarget
        val existingPay = feePayments.firstOrNull { it.feeId == fee.id && it.studentId == stu.studentId }
        RecordPaymentAmountDialog(
            student = stu,
            fee = fee,
            currentPaid = existingPay?.amountPaid ?: 0.0,
            strings = strings,
            onDismiss = { paymentTargetPair = null },
            onSave = { amount ->
                paymentTargetPair = null
                onRecordPayment(fee, stu, amount) { receipt ->
                    previewReceipt = receipt
                }
            }
        )
    }

    val receiptTarget = previewReceipt
    if (receiptTarget != null) {
        FeeReceiptPreviewDialog(
            payment = receiptTarget,
            schoolConfig = schoolConfig,
            strings = strings,
            onFeedback = onFeedback,
            onDismiss = { previewReceipt = null }
        )
    }

    val resultTarget = previewResult
    if (resultTarget != null) {
        val stu = students.firstOrNull { it.studentId == resultTarget.studentId }
        StudentReportPreviewDialog(
            result = resultTarget,
            student = stu,
            schoolConfig = schoolConfig,
            strings = strings,
            onFeedback = onFeedback,
            onDismiss = { previewResult = null }
        )
    }
}

@Composable
private fun AdminOverviewTab(
    modifier: Modifier = Modifier,
    schoolConfig: SchoolConfig,
    studentCount: Int,
    teacherCount: Int,
    classCount: Int,
    publishedExamCount: Int,
    presentTodayCount: Int,
    absentTodayCount: Int,
    unpaidFeeCount: Int,
    strings: AppStrings,
    onInspectPresentToday: () -> Unit,
    onInspectAbsentToday: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onOpenReports: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(NavyDark, NavyPrimary, NavyLight)))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = schoolConfig.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = schoolConfig.motto,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(
                                text = "${strings.academicYear}: ${schoolConfig.academicYear}",
                                color = Color.White,
                                backgroundColor = Color.White.copy(alpha = 0.16f)
                            )
                            Surface(
                                onClick = onOpenReports,
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                                modifier = Modifier.testTag("admin_open_reports_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Assessment,
                                        contentDescription = strings.navReports,
                                        tint = NavyPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = strings.navReports,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = strings.totalStudents,
                    value = studentCount.toString(),
                    icon = Icons.Rounded.Groups,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_total_students",
                    onClick = { onNavigateTab(3) }
                )
                StatCard(
                    label = strings.totalTeachers,
                    value = teacherCount.toString(),
                    icon = Icons.Rounded.Person,
                    accentColor = VioletAccent,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_total_teachers",
                    onClick = { onNavigateTab(1) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = strings.totalClasses,
                    value = classCount.toString(),
                    icon = Icons.Rounded.Class,
                    accentColor = BlueSecondary,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_total_classes",
                    onClick = { onNavigateTab(2) }
                )
                StatCard(
                    label = strings.publishedExams,
                    value = publishedExamCount.toString(),
                    icon = Icons.Rounded.FolderSpecial,
                    accentColor = AmberDark,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_published_exams",
                    onClick = { onNavigateTab(4) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = strings.presentToday,
                    value = presentTodayCount.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = GreenAccent,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_present_today",
                    onClick = onInspectPresentToday
                )
                StatCard(
                    label = strings.absentToday,
                    value = absentTodayCount.toString(),
                    icon = Icons.Rounded.EventBusy,
                    accentColor = RedDanger,
                    modifier = Modifier.weight(1f),
                    testTag = "stat_absent_today",
                    onClick = onInspectAbsentToday
                )
            }
        }

        item {
            StatCard(
                label = strings.unpaidFees,
                value = unpaidFeeCount.toString(),
                icon = Icons.Rounded.Payments,
                accentColor = AmberDark,
                testTag = "stat_unpaid_fees",
                onClick = { onNavigateTab(5) }
            )
        }

        item {
            Text(
                text = strings.quickActions,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VibrantGradientButton(
                    text = strings.addStudent,
                    icon = Icons.Rounded.Add,
                    onClick = { onNavigateTab(3) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_students"
                )
                VibrantTintedButton(
                    text = strings.navReports,
                    icon = Icons.Rounded.Assessment,
                    onClick = onOpenReports,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_reports"
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VibrantTintedButton(
                    text = strings.navExams,
                    icon = Icons.Rounded.FolderSpecial,
                    tintColor = VioletAccent,
                    containerColor = VioletBackground,
                    onClick = { onNavigateTab(4) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_exams"
                )
                VibrantTintedButton(
                    text = strings.navFees,
                    icon = Icons.Rounded.Payments,
                    tintColor = GreenAccent,
                    containerColor = GreenBackground,
                    onClick = { onNavigateTab(5) },
                    modifier = Modifier.weight(1f),
                    testTag = "quick_fees"
                )
            }
        }
    }
}

@Composable
private fun AdminTeachersTab(
    modifier: Modifier = Modifier,
    teachers: List<Teacher>,
    classes: List<ClassRoom>,
    strings: AppStrings,
    onAddTeacher: () -> Unit,
    onEditTeacher: (Teacher) -> Unit,
    onDeleteTeacher: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.addTeacher,
                icon = Icons.Rounded.Add,
                onClick = onAddTeacher,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_teacher_button"
            )
        }
        if (teachers.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(teachers, key = { it.id }) { t ->
                val assigned = classes.filter { it.classTeacherId == t.id }.map { it.name }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarImage(photoBase64 = t.photoUrl, fullName = t.fullName, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (t.phone.isNotBlank()) {
                                Text(t.phone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (t.email.isNotBlank()) {
                                Text(t.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (assigned.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                StatusBadge(
                                    text = assigned.joinToString(", "),
                                    color = NavyPrimary,
                                    backgroundColor = BlueSurface
                                )
                            }
                        }
                        IconButton(onClick = { onEditTeacher(t) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = NavyPrimary)
                        }
                        IconButton(onClick = { onDeleteTeacher(t.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = RedDanger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminClassesTab(
    modifier: Modifier = Modifier,
    classes: List<ClassRoom>,
    students: List<Student>,
    strings: AppStrings,
    onAddClass: () -> Unit,
    onPreviewClass: (ClassRoom) -> Unit,
    onEditClass: (ClassRoom) -> Unit,
    onDeleteClass: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.addClass,
                icon = Icons.Rounded.Add,
                onClick = onAddClass,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_class_button"
            )
        }
        if (classes.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(classes, key = { it.id }) { cls ->
                val count = students.count { it.classId == cls.id }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPreviewClass(cls) }
                        .testTag("admin_class_card_${cls.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(cls.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${strings.classTeacherLabel}: ${cls.classTeacherName.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    text = "$count ${strings.navStudents}",
                                    color = GreenAccent,
                                    backgroundColor = GreenBackground
                                )
                                StatusBadge(
                                    text = "Code: ${cls.accessCode}",
                                    color = NavyPrimary,
                                    backgroundColor = BlueSurface
                                )
                            }
                        }
                        IconButton(onClick = { onEditClass(cls) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = NavyPrimary)
                        }
                        IconButton(onClick = { onDeleteClass(cls.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = RedDanger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudentsTab(
    modifier: Modifier = Modifier,
    students: List<Student>,
    classes: List<ClassRoom>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedClassFilter: String,
    onSelectClassFilter: (String) -> Unit,
    strings: AppStrings,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit
) {
    val filtered = remember(students, searchQuery, selectedClassFilter) {
        students.filter { stu ->
            val classOk = selectedClassFilter == "ALL" || stu.classId == selectedClassFilter
            val q = searchQuery.trim()
            val queryOk = q.isBlank() ||
                stu.fullName.contains(q, ignoreCase = true) ||
                stu.studentId.contains(q, ignoreCase = true) ||
                stu.fatherName.contains(q, ignoreCase = true)
            classOk && queryOk
        }.sortedBy { it.studentId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.addStudent,
                icon = Icons.Rounded.Add,
                onClick = onAddStudent,
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_student_button"
            )
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text(strings.searchStudentsHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = strings.search) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_student_search_input")
            )
        }
        if (classes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedClassFilter == "ALL",
                        onClick = { onSelectClassFilter("ALL") },
                        label = { Text(strings.all) }
                    )
                    classes.forEach { cls ->
                        FilterChip(
                            selected = selectedClassFilter == cls.id,
                            onClick = { onSelectClassFilter(cls.id) },
                            label = { Text(cls.name) }
                        )
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(filtered, key = { it.studentId }) { stu ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarImage(photoBase64 = stu.photoUrl, fullName = stu.fullName, size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "ID: ${stu.studentId} • ${stu.className} • ${strings.linkingCodeLabel}: ${stu.linkingCode}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = NavyPrimary
                            )
                            if (stu.parentPhone.isNotBlank()) {
                                Text(stu.parentPhone, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        IconButton(onClick = { onEditStudent(stu) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = NavyPrimary)
                        }
                        IconButton(onClick = { onDeleteStudent(stu) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = RedDanger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExamFoldersTab(
    modifier: Modifier = Modifier,
    folders: List<ExamFolder>,
    examinations: List<Examination>,
    strings: AppStrings,
    onCreateFolder: () -> Unit,
    onInspectFolder: (ExamFolder) -> Unit,
    onDeleteFolder: (String) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.createExamFolder,
                icon = Icons.Rounded.Add,
                onClick = onCreateFolder,
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_create_exam_folder_btn"
            )
        }
        if (folders.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(folders, key = { it.id }) { folder ->
                val folderExams = examinations.filter { it.folderId == folder.id }
                val submittedCount = folderExams.count { it.status == ExamStatus.SUBMITTED.name }
                val publishedCount = folderExams.count { it.status == ExamStatus.PUBLISHED.name || it.status == ExamStatus.LOCKED.name }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInspectFolder(folder) }
                        .testTag("exam_folder_card_${folder.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(VioletBackground, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.FolderSpecial, contentDescription = folder.name, tint = VioletAccent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(folder.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${folder.examType} • ${folder.academicYear}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    text = "${folderExams.size} ${strings.navExams}",
                                    color = NavyPrimary,
                                    backgroundColor = BlueSurface
                                )
                                if (submittedCount > 0) {
                                    StatusBadge(
                                        text = "$submittedCount ${strings.submit}",
                                        color = AmberDark,
                                        backgroundColor = AmberBackground
                                    )
                                }
                                if (publishedCount > 0) {
                                    StatusBadge(
                                        text = "$publishedCount ${strings.publish}",
                                        color = GreenAccent,
                                        backgroundColor = GreenBackground
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteFolder(folder.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = RedDanger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFeesTab(
    modifier: Modifier = Modifier,
    classes: List<ClassRoom>,
    students: List<Student>,
    fees: List<Fee>,
    feePayments: List<FeePayment>,
    selectedClassFilter: String,
    onSelectClassFilter: (String) -> Unit,
    selectedStatusFilter: String,
    onSelectStatusFilter: (String) -> Unit,
    strings: AppStrings,
    onOpenRecordPayment: (Fee, Student) -> Unit,
    onPreviewReceipt: (FeePayment) -> Unit
) {
    val filteredPayments = remember(feePayments, selectedClassFilter, selectedStatusFilter) {
        feePayments.filter { p ->
            val clsOk = selectedClassFilter == "ALL" || p.classId == selectedClassFilter
            val stOk = selectedStatusFilter == "ALL" || p.status == selectedStatusFilter
            clsOk && stOk
        }.sortedByDescending { it.paymentDate }
    }

    val totalBilled = filteredPayments.sumOf { it.amount }
    val totalPaid = filteredPayments.sumOf { it.amountPaid }
    val totalBalance = filteredPayments.sumOf { it.balance }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSoft)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.totalBilled, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "$${String.format("%.2f", totalBilled)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.totalPaid, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "$${String.format("%.2f", totalPaid)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = GreenAccent
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.balanceRemaining, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "$${String.format("%.2f", totalBalance)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (totalBalance > 0.0) RedDanger else GreenAccent
                        )
                    }
                }
            }
        }

        if (classes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedClassFilter == "ALL",
                        onClick = { onSelectClassFilter("ALL") },
                        label = { Text(strings.all) }
                    )
                    classes.forEach { cls ->
                        FilterChip(
                            selected = selectedClassFilter == cls.id,
                            onClick = { onSelectClassFilter(cls.id) },
                            label = { Text(cls.name) }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedStatusFilter == "ALL",
                    onClick = { onSelectStatusFilter("ALL") },
                    label = { Text(strings.all) }
                )
                FilterChip(
                    selected = selectedStatusFilter == PaymentStatus.PAID.name,
                    onClick = { onSelectStatusFilter(PaymentStatus.PAID.name) },
                    label = { Text(strings.statusPaid) }
                )
                FilterChip(
                    selected = selectedStatusFilter == PaymentStatus.PARTIALLY_PAID.name,
                    onClick = { onSelectStatusFilter(PaymentStatus.PARTIALLY_PAID.name) },
                    label = { Text(strings.statusPartial) }
                )
                FilterChip(
                    selected = selectedStatusFilter == PaymentStatus.UNPAID.name,
                    onClick = { onSelectStatusFilter(PaymentStatus.UNPAID.name) },
                    label = { Text(strings.statusUnpaid) }
                )
            }
        }

        if (filteredPayments.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(filteredPayments, key = { it.id }) { pay ->
                val (stText, stCol, stBg) = when (pay.status) {
                    PaymentStatus.PAID.name -> Triple(strings.statusPaid, GreenAccent, GreenBackground)
                    PaymentStatus.PARTIALLY_PAID.name -> Triple(strings.statusPartial, AmberDark, AmberBackground)
                    else -> Triple(strings.statusUnpaid, RedDanger, RedBackground)
                }
                val matchingFee = fees.firstOrNull { it.id == pay.feeId } ?: Fee(
                    id = pay.feeId,
                    feeName = pay.feeName,
                    classId = pay.classId,
                    className = pay.className,
                    amount = pay.amount
                )
                val matchingStudent = students.firstOrNull { it.studentId == pay.studentId } ?: Student(
                    studentId = pay.studentId,
                    fullName = pay.studentName,
                    classId = pay.classId,
                    className = pay.className,
                    parentUids = pay.parentUids
                )

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pay.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${pay.feeName} • ${pay.className}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(text = stText, color = stCol, backgroundColor = stBg)
                        }
                        Text(
                            text = "${strings.totalBilled}: $${String.format("%.2f", pay.amount)} • ${strings.totalPaid}: $${String.format("%.2f", pay.amountPaid)} • ${strings.balanceRemaining}: $${String.format("%.2f", pay.balance)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = NavyPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VibrantTintedButton(
                                text = strings.markPaidBtn,
                                icon = Icons.Rounded.CheckCircle,
                                tintColor = GreenAccent,
                                containerColor = GreenBackground,
                                onClick = { onOpenRecordPayment(matchingFee, matchingStudent) },
                                modifier = Modifier.weight(1f),
                                testTag = "admin_mark_paid_${pay.id}"
                            )
                            if (pay.amountPaid > 0.0) {
                                VibrantTintedButton(
                                    text = strings.viewReceipt,
                                    icon = Icons.Rounded.ReceiptLong,
                                    onClick = { onPreviewReceipt(pay) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "admin_view_receipt_${pay.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
