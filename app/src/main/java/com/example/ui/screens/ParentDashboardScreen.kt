package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamResult
import com.example.data.model.FeePayment
import com.example.data.model.ParentProfile
import com.example.data.model.PaymentStatus
import com.example.data.model.RemarkCategory
import com.example.data.model.SchoolConfig
import com.example.data.model.SchoolNotification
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
import com.example.ui.theme.AmberWarning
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

@Composable
fun ParentDashboardScreen(
    schoolConfig: SchoolConfig,
    parentProfile: ParentProfile?,
    students: List<Student>,
    selectedStudentId: String?,
    attendanceList: List<DailyAttendance>,
    examResults: List<ExamResult>,
    feePayments: List<FeePayment>,
    remarks: List<StudentRemark>,
    notifications: List<SchoolNotification>,
    isOnline: Boolean,
    pendingCount: Int,
    strings: AppStrings,
    language: String,
    onToggleLanguage: () -> Unit,
    onSelectChild: (String) -> Unit,
    onLinkChild: (String, String, (Boolean) -> Unit) -> Unit,
    onMarkNotificationRead: (SchoolNotification) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var previewResult by remember { mutableStateOf<ExamResult?>(null) }
    var previewReceipt by remember { mutableStateOf<FeePayment?>(null) }

    val linkedStudents = remember(parentProfile, students) {
        val ids = parentProfile?.linkedStudentIds.orEmpty().toSet()
        students.filter { it.studentId in ids }
    }

    val activeChild = remember(linkedStudents, selectedStudentId) {
        linkedStudents.firstOrNull { it.studentId == selectedStudentId } ?: linkedStudents.firstOrNull()
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Column {
                SubScreenBackBar(
                    title = strings.parentPortalTitle,
                    subtitle = parentProfile?.fullName ?: schoolConfig.name,
                    onBack = onBack,
                    language = language,
                    onToggleLanguage = onToggleLanguage,
                    isOnline = isOnline,
                    pendingCount = pendingCount
                )
                // Linked Children Selector + Add Child (+)
                Surface(color = Color.White, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        linkedStudents.forEach { child ->
                            FilterChip(
                                selected = activeChild?.studentId == child.studentId,
                                onClick = { onSelectChild(child.studentId) },
                                leadingIcon = {
                                    AvatarImage(
                                        photoBase64 = child.photoUrl,
                                        fullName = child.fullName,
                                        size = 24.dp
                                    )
                                },
                                label = { Text("${child.fullName} (${child.studentId})") }
                            )
                        }
                        VibrantTintedButton(
                            text = strings.addChildBtn,
                            icon = Icons.Rounded.Add,
                            onClick = { showLinkDialog = true },
                            testTag = "parent_add_child_button"
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Grade, contentDescription = strings.navResults) },
                    label = { Text(strings.navResults, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.EventAvailable, contentDescription = strings.navAttendance) },
                    label = { Text(strings.navAttendance, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Payments, contentDescription = strings.navFees) },
                    label = { Text(strings.navFees, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Sms, contentDescription = strings.navRemarks) },
                    label = { Text(strings.navRemarks, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) { innerPadding ->
        if (activeChild == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EmptyStateCard(message = strings.noLinkedChildren)
                    VibrantGradientButton(
                        text = strings.addChildBtn,
                        icon = Icons.Rounded.Add,
                        onClick = { showLinkDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            when (selectedTab) {
                0 -> ParentResultsTab(
                    child = activeChild,
                    schoolConfig = schoolConfig,
                    results = examResults.filter { it.studentId == activeChild.studentId && it.isPublished },
                    strings = strings,
                    onPreview = { previewResult = it },
                    onFeedback = onFeedback,
                    modifier = Modifier.padding(innerPadding)
                )
                1 -> ParentAttendanceTab(
                    child = activeChild,
                    attendanceList = attendanceList,
                    strings = strings,
                    modifier = Modifier.padding(innerPadding)
                )
                2 -> ParentFeesTab(
                    child = activeChild,
                    payments = feePayments.filter { it.studentId == activeChild.studentId && it.isPublished },
                    notifications = notifications.filter { it.targetStudentId == activeChild.studentId },
                    strings = strings,
                    onViewReceipt = { previewReceipt = it },
                    onMarkRead = onMarkNotificationRead,
                    modifier = Modifier.padding(innerPadding)
                )
                else -> ParentRemarksTab(
                    remarks = remarks.filter { it.studentId == activeChild.studentId },
                    strings = strings,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showLinkDialog) {
        LinkChildDialog(
            strings = strings,
            onDismiss = { showLinkDialog = false },
            onLink = { idInput, codeInput, onError ->
                onLinkChild(idInput, codeInput) { ok ->
                    if (ok) showLinkDialog = false else onError(strings.linkChildFailed)
                }
            }
        )
    }

    val activePreview = previewResult
    if (activePreview != null) {
        StudentReportPreviewDialog(
            result = activePreview,
            student = activeChild,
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
private fun ParentResultsTab(
    child: Student,
    schoolConfig: SchoolConfig,
    results: List<ExamResult>,
    strings: AppStrings,
    onPreview: (ExamResult) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (results.isEmpty()) {
            item { EmptyStateCard(message = strings.noPublishedResultsYet, icon = Icons.Rounded.Grade) }
        } else {
            items(results, key = { it.id }) { res ->
                StudentResultSummaryCard(
                    result = res,
                    student = child,
                    schoolConfig = schoolConfig,
                    strings = strings,
                    onPreview = { onPreview(res) },
                    onFeedback = onFeedback
                )
            }
        }
    }
}

@Composable
private fun ParentAttendanceTab(
    child: Student,
    attendanceList: List<DailyAttendance>,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val today = remember { SchoolRepository.todayIsoDate() }
    val recordsByDate = remember(attendanceList, child.studentId) {
        attendanceList
            .mapNotNull { day ->
                val rec = day.records.firstOrNull { it.studentId == child.studentId }
                if (rec != null) day.date to rec.status else null
            }
            .sortedByDescending { it.first }
    }

    val todayStatus = recordsByDate.firstOrNull { it.first == today }?.second
    val presentDates = recordsByDate.filter { it.second == AttendanceStatus.PRESENT.name }.map { it.first }
    val absentDates = recordsByDate.filter { it.second == AttendanceStatus.ABSENT.name }.map { it.first }
    val lateDates = recordsByDate.filter { it.second == AttendanceStatus.LATE.name }.map { it.first }
    val excusedDates = recordsByDate.filter { it.second == AttendanceStatus.EXCUSED.name }.map { it.first }

    var expandedCategory by remember { mutableStateOf<String?>(null) }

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.todayStatusLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(strings.formatWeekdayDate(today), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    val (label, col, bg) = when (todayStatus) {
                        AttendanceStatus.PRESENT.name -> Triple(strings.presentLabel, GreenAccent, GreenBackground)
                        AttendanceStatus.ABSENT.name -> Triple(strings.absentLabel, RedDanger, RedBackground)
                        AttendanceStatus.LATE.name -> Triple(strings.lateLabel, AmberDark, AmberBackground)
                        AttendanceStatus.EXCUSED.name -> Triple(strings.excusedLabel, BlueSecondary, BlueSurface)
                        else -> Triple(strings.noDataYet, TextSecondary, Color(0xFFF1F5F9))
                    }
                    StatusBadge(text = label, color = col, backgroundColor = bg)
                }
            }
        }

        item {
            Text(strings.tapCardForDatesHint, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }

        val categories = listOf(
            Quad(AttendanceStatus.PRESENT.name, strings.presentLabel, presentDates, Triple(Icons.Rounded.CheckCircle, GreenAccent, GreenBackground)),
            Quad(AttendanceStatus.ABSENT.name, strings.absentLabel, absentDates, Triple(Icons.Rounded.EventBusy, RedDanger, RedBackground)),
            Quad(AttendanceStatus.LATE.name, strings.lateLabel, lateDates, Triple(Icons.Rounded.Schedule, AmberDark, AmberBackground)),
            Quad(AttendanceStatus.EXCUSED.name, strings.excusedLabel, excusedDates, Triple(Icons.Rounded.VerifiedUser, BlueSecondary, BlueSurface))
        )

        items(categories, key = { it.key }) { cat ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatCard(
                    label = cat.label,
                    value = "${cat.dates.size}",
                    icon = cat.style.first,
                    accentColor = cat.style.second,
                    backgroundColor = Color.White,
                    testTag = "parent_att_${cat.key}",
                    onClick = {
                        expandedCategory = if (expandedCategory == cat.key) null else cat.key
                    }
                )
                AnimatedVisibility(visible = expandedCategory == cat.key) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cat.style.third,
                        border = BorderStroke(1.dp, cat.style.second.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (cat.dates.isEmpty()) {
                                Text(strings.noDataYet, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                cat.dates.forEachIndexed { idx, iso ->
                                    Text(
                                        text = "${idx + 1}. ${strings.formatWeekdayDate(iso)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val key: A, val label: B, val dates: C, val style: D)

@Composable
private fun ParentFeesTab(
    child: Student,
    payments: List<FeePayment>,
    notifications: List<SchoolNotification>,
    strings: AppStrings,
    onViewReceipt: (FeePayment) -> Unit,
    onMarkRead: (SchoolNotification) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalBilled = payments.sumOf { it.amount }
    val totalPaid = payments.sumOf { it.amountPaid }
    val totalBalance = payments.sumOf { it.balance }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (totalBalance > 0.0) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberBackground,
                    border = BorderStroke(1.dp, AmberWarning),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = AmberDark)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${strings.outstandingBalanceWarning}: $${String.format("%.2f", totalBalance)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberDark
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    label = strings.totalBilled,
                    value = "$${String.format("%.0f", totalBilled)}",
                    icon = Icons.Rounded.Payments,
                    accentColor = NavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = strings.totalPaid,
                    value = "$${String.format("%.0f", totalPaid)}",
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = GreenAccent,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = strings.balanceRemaining,
                    value = "$${String.format("%.0f", totalBalance)}",
                    icon = Icons.Rounded.Warning,
                    accentColor = if (totalBalance > 0) RedDanger else GreenAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (payments.isEmpty()) {
            item { EmptyStateCard(message = strings.noDataYet, icon = Icons.Rounded.Payments) }
        } else {
            items(payments, key = { it.id }) { pay ->
                val (stLabel, stCol, stBg) = when (pay.status) {
                    PaymentStatus.PAID.name -> Triple(strings.statusPaid, GreenAccent, GreenBackground)
                    PaymentStatus.PARTIALLY_PAID.name -> Triple(strings.statusPartial, AmberDark, AmberBackground)
                    else -> Triple(strings.statusUnpaid, RedDanger, RedBackground)
                }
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
                                Text(pay.feeName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${strings.totalBilled}: $${String.format("%.2f", pay.amount)} • ${strings.balanceRemaining}: $${String.format("%.2f", pay.balance)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(text = stLabel, color = stCol, backgroundColor = stBg)
                        }
                        if (pay.receiptNo.isNotBlank() || pay.amountPaid > 0.0) {
                            VibrantTintedButton(
                                text = "${strings.viewReceipt} (${pay.receiptNo.ifBlank { child.studentId }})",
                                icon = Icons.Rounded.ReceiptLong,
                                onClick = { onViewReceipt(pay) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "parent_view_receipt_${pay.id}"
                            )
                        }
                    }
                }
            }
        }

        if (notifications.isNotEmpty()) {
            item {
                Text(
                    text = strings.feeNotifications,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            items(notifications, key = { it.id }) { ntf ->
                Card(
                    onClick = { if (!ntf.isRead) onMarkRead(ntf) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ntf.isRead) Color.White else BlueSurface.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (ntf.isRead) TextSecondary else NavyPrimary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ntf.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ntf.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(ntf.date, style = MaterialTheme.typography.labelSmall, fontFamily = JetBrainsMonoFontFamily, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParentRemarksTab(
    remarks: List<StudentRemark>,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (remarks.isEmpty()) {
            item { EmptyStateCard(message = strings.noRemarksYet, icon = Icons.Rounded.Sms) }
        } else {
            items(remarks, key = { it.id }) { remark ->
                val (catLabel, catCol, catBg) = when (remark.category) {
                    RemarkCategory.EXCELLENT_BEHAVIOR.name -> Triple(strings.excellentBehavior, BlueSecondary, BlueSurface)
                    RemarkCategory.NEEDS_IMPROVEMENT.name -> Triple(strings.needsImprovement, AmberDark, AmberBackground)
                    else -> Triple(strings.goodPerformance, GreenAccent, GreenBackground)
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, catCol.copy(alpha = 0.3f))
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
                            StatusBadge(text = catLabel, color = catCol, backgroundColor = catBg)
                            Text(
                                text = remark.date,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = TextSecondary
                            )
                        }
                        Text(remark.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        if (remark.teacherName.isNotBlank()) {
                            Text(
                                text = "— ${remark.teacherName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinkChildDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onLink: (String, String, (String) -> Unit) -> Unit
) {
    var studentId by remember { mutableStateOf("") }
    var linkingCode by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.linkChildTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it; errorMsg = null },
                    label = { Text(strings.enterStudentIdHint) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("link_child_id_input")
                )
                OutlinedTextField(
                    value = linkingCode,
                    onValueChange = { linkingCode = it; errorMsg = null },
                    label = { Text(strings.enterLinkingCodeHint) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("link_child_code_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = RedDanger)
                }
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.confirm,
                enabled = studentId.isNotBlank() && linkingCode.isNotBlank(),
                onClick = { onLink(studentId, linkingCode) { errorMsg = it } },
                testTag = "link_child_confirm"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
