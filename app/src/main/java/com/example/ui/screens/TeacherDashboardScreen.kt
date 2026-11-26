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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClassRoom
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.ExamStatus
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.model.StudentRemark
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
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedBackground
import com.example.ui.theme.RedDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletBackground

@Composable
fun TeacherDashboardScreen(
    schoolConfig: SchoolConfig,
    classes: List<ClassRoom>,
    students: List<Student>,
    attendanceList: List<DailyAttendance>,
    examFolders: List<ExamFolder>,
    examinations: List<Examination>,
    examResults: List<ExamResult>,
    fees: List<Fee>,
    feePayments: List<FeePayment>,
    portalUnlocked: Boolean,
    unlockedClassIds: Set<String>,
    activeClassId: String?,
    isOnline: Boolean,
    pendingCount: Int,
    strings: AppStrings,
    language: String,
    onToggleLanguage: () -> Unit,
    onVerifyPortalPassword: (String, (Boolean) -> Unit) -> Unit,
    onUnlockClass: (ClassRoom, String, (Boolean) -> Unit) -> Unit,
    onSelectUnlockedClass: (String) -> Unit,
    onSaveStudent: (Student) -> Unit,
    onSaveAttendance: (ClassRoom, String, List<AttendanceRecord>) -> Unit,
    onSaveClassExam: (Examination) -> Unit,
    onSaveExamMarks: (Examination, List<Student>, Map<String, Map<String, Double>>, Map<String, String>) -> Unit,
    onSubmitExamToAdmin: (Examination) -> Unit,
    onSaveRemark: (StudentRemark) -> Unit,
    onSaveFee: (Fee) -> Unit,
    onPublishFee: (Fee, List<Student>) -> Unit,
    onRecordPayment: (Fee, Student, Double, (FeePayment) -> Unit) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    var pendingUnlockTarget by remember { mutableStateOf<ClassRoom?>(null) }

    BackHandler {
        if (pendingUnlockTarget != null) {
            pendingUnlockTarget = null
        } else {
            onBack()
        }
    }

    val activeClass = remember(classes, activeClassId, unlockedClassIds) {
        classes.firstOrNull { it.id == activeClassId && it.id in unlockedClassIds }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var remarkTargetStudent by remember { mutableStateOf<Student?>(null) }
    var showCreateExamDialog by remember { mutableStateOf(false) }
    var marksTargetExam by remember { mutableStateOf<Examination?>(null) }
    var showCreateFeeDialog by remember { mutableStateOf(false) }
    var activeFeeFolder by remember { mutableStateOf<Fee?>(null) }
    var previewResult by remember { mutableStateOf<ExamResult?>(null) }
    var previewReceipt by remember { mutableStateOf<FeePayment?>(null) }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Column {
                SubScreenBackBar(
                    title = strings.teacherPortalTitle,
                    subtitle = activeClass?.name ?: schoolConfig.name,
                    onBack = onBack,
                    language = language,
                    onToggleLanguage = onToggleLanguage,
                    isOnline = isOnline,
                    pendingCount = pendingCount
                )
                // Horizontal unlocked/locked class chips ONLY after Step 1 is unlocked
                if (portalUnlocked && classes.isNotEmpty()) {
                    Surface(color = Color.White, shadowElevation = 2.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            classes.forEach { cls ->
                                val isUnlocked = cls.id in unlockedClassIds
                                val isSelected = cls.id == activeClass?.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isUnlocked) {
                                            pendingUnlockTarget = null
                                            onSelectUnlockedClass(cls.id)
                                        } else {
                                            pendingUnlockTarget = cls
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(cls.name) }
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (portalUnlocked && activeClass != null && pendingUnlockTarget == null) {
                NavigationBar(
                    containerColor = Color.White,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Rounded.Dashboard, contentDescription = strings.navDashboard) },
                        label = { Text(strings.navDashboard, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Rounded.Groups, contentDescription = strings.navStudents) },
                        label = { Text(strings.navStudents, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Rounded.EventAvailable, contentDescription = strings.navAttendance) },
                        label = { Text(strings.navAttendance, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Rounded.Grade, contentDescription = strings.navExams) },
                        label = { Text(strings.navExams, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Rounded.Payments, contentDescription = strings.navFees) },
                        label = { Text(strings.navFees, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when {
            !portalUnlocked -> {
                TeacherPortalPasswordGateScreen(
                    strings = strings,
                    onVerify = onVerifyPortalPassword,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            activeClass == null || pendingUnlockTarget != null -> {
                ClassPasswordGateScreen(
                    classes = classes,
                    preselectedClass = pendingUnlockTarget,
                    unlockedClassIds = unlockedClassIds,
                    strings = strings,
                    onUnlockClass = { cls, code, onErr ->
                        onUnlockClass(cls, code) { ok ->
                            if (ok) {
                                pendingUnlockTarget = null
                            } else {
                                onErr(strings.wrongPasscode)
                            }
                        }
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            else -> {
                val classStudents = remember(students, activeClass.id) {
                    students.filter { it.classId == activeClass.id }.sortedBy { it.studentId }
                }
                val classExams = remember(examinations, activeClass.id) {
                    examinations.filter { it.classId == activeClass.id }
                }
                val classResults = remember(examResults, activeClass.id) {
                    examResults.filter { it.classId == activeClass.id }
                }
                val classFees = remember(fees, activeClass.id) {
                    fees.filter { it.classId == activeClass.id }
                }
                val classAttendance = remember(attendanceList, activeClass.id) {
                    attendanceList.filter { it.classId == activeClass.id }
                }

                when (selectedTab) {
                    0 -> TeacherDashboardTab(
                        classRoom = activeClass,
                        students = classStudents,
                        exams = classExams,
                        fees = classFees,
                        attendance = classAttendance,
                        strings = strings,
                        onJumpToTab = { selectedTab = it },
                        modifier = Modifier.padding(innerPadding)
                    )
                    1 -> TeacherStudentsTab(
                        students = classStudents,
                        strings = strings,
                        onAddStudent = { showAddStudentDialog = true },
                        onEditStudent = { editingStudent = it },
                        onWriteRemark = { remarkTargetStudent = it },
                        modifier = Modifier.padding(innerPadding)
                    )
                    2 -> TeacherAttendanceTab(
                        classRoom = activeClass,
                        students = classStudents,
                        attendanceList = classAttendance,
                        strings = strings,
                        onSaveAttendance = { date, records -> onSaveAttendance(activeClass, date, records) },
                        modifier = Modifier.padding(innerPadding)
                    )
                    3 -> TeacherExamsTab(
                        classRoom = activeClass,
                        students = classStudents,
                        exams = classExams,
                        results = classResults,
                        schoolConfig = schoolConfig,
                        strings = strings,
                        onCreateExam = { showCreateExamDialog = true },
                        onEnterMarks = { marksTargetExam = it },
                        onSubmitToAdmin = onSubmitExamToAdmin,
                        onPreviewReport = { previewResult = it },
                        onFeedback = onFeedback,
                        modifier = Modifier.padding(innerPadding)
                    )
                    else -> TeacherFeesTab(
                        classFees = classFees,
                        payments = feePayments,
                        strings = strings,
                        onCreateFee = { showCreateFeeDialog = true },
                        onOpenFeeFolder = { activeFeeFolder = it },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    if ((showAddStudentDialog || editingStudent != null) && activeClass != null) {
        StudentFormDialog(
            initial = editingStudent,
            fixedClassRoom = activeClass,
            classes = classes,
            strings = strings,
            onDismiss = {
                showAddStudentDialog = false
                editingStudent = null
            },
            onSave = { stu ->
                onSaveStudent(stu)
                showAddStudentDialog = false
                editingStudent = null
            }
        )
    }

    val remTarget = remarkTargetStudent
    if (remTarget != null && activeClass != null) {
        WriteRemarkDialog(
            student = remTarget,
            teacherName = activeClass.classTeacherName.ifBlank { strings.teacherRoleTitle },
            strings = strings,
            onDismiss = { remarkTargetStudent = null },
            onSave = { remark ->
                onSaveRemark(remark)
                remarkTargetStudent = null
            }
        )
    }

    if (showCreateExamDialog && activeClass != null) {
        CreateClassExamDialog(
            classRoom = activeClass,
            folders = examFolders,
            academicYear = schoolConfig.academicYear,
            strings = strings,
            onDismiss = { showCreateExamDialog = false },
            onSave = { exam ->
                onSaveClassExam(exam)
                showCreateExamDialog = false
            }
        )
    }

    val examForMarks = marksTargetExam
    if (examForMarks != null && activeClass != null) {
        val classStudents = students.filter { it.classId == activeClass.id }.sortedBy { it.studentId }
        EnterMarksDialog(
            exam = examForMarks,
            students = classStudents,
            existingResults = examResults,
            strings = strings,
            onDismiss = { marksTargetExam = null },
            onSave = { marks, rem ->
                onSaveExamMarks(examForMarks, classStudents, marks, rem)
                marksTargetExam = null
            }
        )
    }

    if (showCreateFeeDialog && activeClass != null) {
        CreateFeeDialog(
            classRoom = activeClass,
            academicYear = schoolConfig.academicYear,
            strings = strings,
            onDismiss = { showCreateFeeDialog = false },
            onSave = { fee ->
                onSaveFee(fee)
                showCreateFeeDialog = false
            }
        )
    }

    val feeFolder = activeFeeFolder
    if (feeFolder != null && activeClass != null) {
        val classStudents = students.filter { it.classId == activeClass.id }.sortedBy { it.studentId }
        TeacherFeeFolderDialog(
            fee = feeFolder,
            students = classStudents,
            payments = feePayments,
            schoolConfig = schoolConfig,
            strings = strings,
            onDismiss = { activeFeeFolder = null },
            onPublishFee = { onPublishFee(feeFolder, classStudents) },
            onRecordPayment = { stu, paid, onReceipt ->
                onRecordPayment(feeFolder, stu, paid, onReceipt)
            },
            onPreviewReceipt = { previewReceipt = it }
        )
    }

    val activePreview = previewResult
    if (activePreview != null) {
        val stu = students.firstOrNull { it.studentId == activePreview.studentId }
        StudentReportPreviewDialog(
            result = activePreview,
            student = stu,
            schoolConfig = schoolConfig,
            strings = strings,
            onFeedback = onFeedback,
            onDismiss = { previewResult = null }
        )
    }

    val activeReceipt = previewReceipt
    if (activeReceipt != null) {
        FeeReceiptPreviewDialog(
            payment = activeReceipt,
            schoolConfig = schoolConfig,
            strings = strings,
            onFeedback = onFeedback,
            onDismiss = { previewReceipt = null }
        )
    }
}

@Composable
fun TeacherPortalPasswordGateScreen(
    strings: AppStrings,
    onVerify: (String, (Boolean) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(GreenBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = GreenAccent,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(strings.teacherGateTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(strings.teacherGateSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text(strings.enterTeacherPassword) },
                    singleLine = true,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                        }
                    },
                    isError = errorMsg != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_portal_password_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RedDanger)
                }
                VibrantGradientButton(
                    text = strings.unlockPortalBtn,
                    icon = Icons.Rounded.LockOpen,
                    onClick = {
                        onVerify(password) { ok ->
                            if (!ok) errorMsg = strings.wrongPasscode
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "teacher_portal_unlock_button"
                )
            }
        }
    }
}

@Composable
fun ClassPasswordGateScreen(
    classes: List<ClassRoom>,
    preselectedClass: ClassRoom?,
    unlockedClassIds: Set<String>,
    strings: AppStrings,
    onUnlockClass: (ClassRoom, String, (String) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedClass by remember(preselectedClass, classes) {
        mutableStateOf(preselectedClass ?: classes.firstOrNull())
    }
    var accessCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSoft)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.classGateTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(strings.classGateSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (classes.isEmpty()) {
                        EmptyStateCard(message = strings.noDataYet)
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            classes.forEach { cls ->
                                val isUnlocked = cls.id in unlockedClassIds
                                FilterChip(
                                    selected = selectedClass?.id == cls.id,
                                    onClick = { selectedClass = cls; errorMsg = null },
                                    leadingIcon = {
                                        Icon(
                                            if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                            null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(cls.name) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = accessCode,
                            onValueChange = { accessCode = it; errorMsg = null },
                            label = { Text(strings.enterClassCode) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            isError = errorMsg != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("class_access_code_input")
                        )
                        if (errorMsg != null) {
                            Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RedDanger)
                        }
                        val cls = selectedClass
                        VibrantGradientButton(
                            text = strings.unlockClassBtn,
                            icon = Icons.Rounded.LockOpen,
                            enabled = cls != null && accessCode.isNotBlank(),
                            onClick = {
                                if (cls != null) {
                                    onUnlockClass(cls, accessCode) { errorMsg = it }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "unlock_class_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherDashboardTab(
    classRoom: ClassRoom,
    students: List<Student>,
    exams: List<Examination>,
    fees: List<Fee>,
    attendance: List<DailyAttendance>,
    strings: AppStrings,
    onJumpToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { SchoolRepository.todayIsoDate() }
    val todayAtt = attendance.firstOrNull { it.date == today }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(classRoom.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "${strings.classTeacherLabel}: ${classRoom.classTeacherName.ifBlank { "-" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = strings.navStudents,
                    value = "${students.size}",
                    icon = Icons.Rounded.Groups,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onJumpToTab(1) }
                )
                StatCard(
                    label = strings.presentToday,
                    value = "${todayAtt?.presentCount ?: 0}",
                    icon = Icons.Rounded.EventAvailable,
                    accentColor = GreenAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onJumpToTab(2) }
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    label = strings.navExams,
                    value = "${exams.size}",
                    icon = Icons.Rounded.Grade,
                    accentColor = VioletAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onJumpToTab(3) }
                )
                StatCard(
                    label = strings.navFees,
                    value = "${fees.size}",
                    icon = Icons.Rounded.Payments,
                    accentColor = AmberDark,
                    modifier = Modifier.weight(1f),
                    onClick = { onJumpToTab(4) }
                )
            }
        }
    }
}

@Composable
private fun TeacherStudentsTab(
    students: List<Student>,
    strings: AppStrings,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onWriteRemark: (Student) -> Unit,
    modifier: Modifier = Modifier
) {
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
                testTag = "teacher_add_student_button"
            )
        }
        if (students.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet, icon = Icons.Rounded.Groups) }
        } else {
            items(students, key = { it.studentId }) { stu ->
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarImage(photoBase64 = stu.photoUrl, fullName = stu.fullName, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stu.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "ID: ${stu.studentId} • ${strings.linkingCodeLabel}: ${stu.linkingCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = NavyPrimary
                                )
                            }
                            IconButton(onClick = { onEditStudent(stu) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = BlueSecondary)
                            }
                        }
                        VibrantTintedButton(
                            text = strings.writeRemarkTitle,
                            icon = Icons.Rounded.Sms,
                            tintColor = AmberDark,
                            containerColor = AmberBackground,
                            onClick = { onWriteRemark(stu) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "write_remark_${stu.studentId}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherAttendanceTab(
    classRoom: ClassRoom,
    students: List<Student>,
    attendanceList: List<DailyAttendance>,
    strings: AppStrings,
    onSaveAttendance: (String, List<AttendanceRecord>) -> Unit,
    modifier: Modifier = Modifier
) {
    var dateStr by remember { mutableStateOf(SchoolRepository.todayIsoDate()) }
    val statusMap = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(classRoom.id, dateStr, students, attendanceList) {
        val existing = attendanceList.firstOrNull { it.date == dateStr }
        statusMap.clear()
        students.forEach { stu ->
            val prev = existing?.records?.firstOrNull { it.studentId == stu.studentId }?.status
            statusMap[stu.studentId] = prev ?: AttendanceStatus.PRESENT.name
        }
    }

    val total = students.size.coerceAtLeast(1)
    val presentCount = students.count { statusMap[it.studentId] == AttendanceStatus.PRESENT.name }
    val absentCount = students.count { statusMap[it.studentId] == AttendanceStatus.ABSENT.name }
    val presentPct = (presentCount * 100) / total

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderSoft)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("${strings.date} (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.presentLabel}: $presentCount ($presentPct%) • ${strings.absentLabel}: $absentCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VibrantTintedButton(
                            text = strings.markAllPresent,
                            icon = Icons.Rounded.CheckCircle,
                            tintColor = GreenAccent,
                            containerColor = GreenBackground,
                            onClick = {
                                students.forEach { statusMap[it.studentId] = AttendanceStatus.PRESENT.name }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "mark_all_present_button"
                        )
                        VibrantGradientButton(
                            text = strings.saveAttendance,
                            icon = Icons.Rounded.Save,
                            enabled = students.isNotEmpty(),
                            onClick = {
                                val records = students.map { stu ->
                                    AttendanceRecord(
                                        studentId = stu.studentId,
                                        studentName = stu.fullName,
                                        status = statusMap[stu.studentId] ?: AttendanceStatus.PRESENT.name
                                    )
                                }
                                onSaveAttendance(dateStr.trim(), records)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "save_attendance_button"
                        )
                    }
                }
            }
        }

        if (students.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet) }
        } else {
            items(students, key = { it.studentId }) { stu ->
                val cur = statusMap[stu.studentId] ?: AttendanceStatus.PRESENT.name
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(stu.studentId, style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily, color = TextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AttendancePill(strings.presentShort, cur == AttendanceStatus.PRESENT.name, GreenAccent, GreenBackground) {
                                statusMap[stu.studentId] = AttendanceStatus.PRESENT.name
                            }
                            AttendancePill(strings.absentShort, cur == AttendanceStatus.ABSENT.name, RedDanger, RedBackground) {
                                statusMap[stu.studentId] = AttendanceStatus.ABSENT.name
                            }
                            AttendancePill(strings.lateShort, cur == AttendanceStatus.LATE.name, AmberDark, AmberBackground) {
                                statusMap[stu.studentId] = AttendanceStatus.LATE.name
                            }
                            AttendancePill(strings.excusedShort, cur == AttendanceStatus.EXCUSED.name, BlueSecondary, BlueSurface) {
                                statusMap[stu.studentId] = AttendanceStatus.EXCUSED.name
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendancePill(
    label: String,
    selected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) activeColor else activeBg.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, activeColor.copy(alpha = if (selected) 1f else 0.3f)),
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else activeColor
            )
        }
    }
}

@Composable
private fun TeacherExamsTab(
    classRoom: ClassRoom,
    students: List<Student>,
    exams: List<Examination>,
    results: List<ExamResult>,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onCreateExam: () -> Unit,
    onEnterMarks: (Examination) -> Unit,
    onSubmitToAdmin: (Examination) -> Unit,
    onPreviewReport: (ExamResult) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.createClassExam,
                icon = Icons.Rounded.Add,
                onClick = onCreateExam,
                modifier = Modifier.fillMaxWidth(),
                testTag = "teacher_create_exam_button"
            )
        }

        if (exams.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet, icon = Icons.Rounded.Grade) }
        } else {
            items(exams, key = { it.id }) { exam ->
                val isLocked = exam.status == ExamStatus.LOCKED.name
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
                                Text(exam.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${exam.folderName} • ${exam.subjects.joinToString { it.name }}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatusBadge(
                                text = exam.status,
                                color = if (exam.status == ExamStatus.PUBLISHED.name) GreenAccent else NavyPrimary,
                                backgroundColor = if (exam.status == ExamStatus.PUBLISHED.name) GreenBackground else BlueSurface
                            )
                        }
                        if (!isLocked) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VibrantTintedButton(
                                    text = strings.enterMarksBtn,
                                    icon = Icons.Rounded.Edit,
                                    onClick = { onEnterMarks(exam) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "enter_marks_${exam.id}"
                                )
                                VibrantGradientButton(
                                    text = strings.submitToAdminBtn,
                                    icon = Icons.Rounded.Send,
                                    onClick = { onSubmitToAdmin(exam) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "submit_exam_${exam.id}"
                                )
                            }
                        }
                    }
                }
            }
        }

        if (results.isNotEmpty()) {
            item {
                Text(
                    text = "${strings.classReportCards} (${classRoom.name})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            items(results, key = { it.id }) { res ->
                val stu = students.firstOrNull { it.studentId == res.studentId }
                StudentResultSummaryCard(
                    result = res,
                    student = stu,
                    schoolConfig = schoolConfig,
                    strings = strings,
                    onPreview = { onPreviewReport(res) },
                    onFeedback = onFeedback
                )
            }
        }
    }
}

@Composable
private fun TeacherFeesTab(
    classFees: List<Fee>,
    payments: List<FeePayment>,
    strings: AppStrings,
    onCreateFee: () -> Unit,
    onOpenFeeFolder: (Fee) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            VibrantGradientButton(
                text = strings.createFeeFolder,
                icon = Icons.Rounded.Add,
                onClick = onCreateFee,
                modifier = Modifier.fillMaxWidth(),
                testTag = "teacher_create_fee_button"
            )
        }
        if (classFees.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet, icon = Icons.Rounded.Payments) }
        } else {
            items(classFees, key = { it.id }) { fee ->
                val paidCount = payments.count { it.feeId == fee.id && it.amountPaid >= fee.amount && fee.amount > 0.0 }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFeeFolder(fee) }
                        .testTag("teacher_fee_card_${fee.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fee.feeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$${String.format("%.2f", fee.amount)} • ${strings.dueDateLabel}: ${fee.dueDate} • ${strings.statusPaid}: $paidCount",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusBadge(
                            text = if (fee.isPublished) strings.publish else strings.statusUnpaid,
                            color = if (fee.isPublished) GreenAccent else AmberDark,
                            backgroundColor = if (fee.isPublished) GreenBackground else AmberBackground
                        )
                    }
                }
            }
        }
    }
}
