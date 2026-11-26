package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.localization.AppStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubScreenBackBar
import com.example.ui.components.VibrantGradientButton
import com.example.ui.reports.StudentReportPreviewDialog
import com.example.ui.reports.StudentResultSummaryCard
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RedDanger
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudentDashboardScreen(
    schoolConfig: SchoolConfig,
    students: List<Student>,
    examFolders: List<ExamFolder>,
    examResults: List<ExamResult>,
    verifiedStudentId: String?,
    isOnline: Boolean,
    pendingCount: Int,
    strings: AppStrings,
    language: String,
    onToggleLanguage: () -> Unit,
    onVerifyStudent: (String) -> Student?,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchInput by remember { mutableStateOf("") }
    var selectedFolderId by remember { mutableStateOf("ALL") }
    var notFoundError by remember { mutableStateOf(false) }
    var previewResult by remember { mutableStateOf<ExamResult?>(null) }

    val verifiedStudent = remember(verifiedStudentId, students) {
        students.firstOrNull { it.studentId == verifiedStudentId }
    }

    val filteredResults = remember(verifiedStudent, selectedFolderId, examResults) {
        if (verifiedStudent == null) emptyList()
        else examResults.filter {
            it.studentId == verifiedStudent.studentId &&
                it.isPublished &&
                (selectedFolderId == "ALL" || it.folderId == selectedFolderId)
        }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            SubScreenBackBar(
                title = strings.studentPortalTitle,
                subtitle = schoolConfig.name,
                onBack = onBack,
                language = language,
                onToggleLanguage = onToggleLanguage,
                isOnline = isOnline,
                pendingCount = pendingCount
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.studentPortalSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = {
                                searchInput = it
                                notFoundError = false
                            },
                            label = { Text(strings.secretCodeOrIdHint) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Badge, contentDescription = null, tint = NavyPrimary)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_code_input")
                        )

                        Text(
                            text = strings.examSeasonLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedFolderId == "ALL",
                                onClick = { selectedFolderId = "ALL" },
                                label = { Text(strings.all) }
                            )
                            examFolders.forEach { folder ->
                                FilterChip(
                                    selected = selectedFolderId == folder.id,
                                    onClick = { selectedFolderId = folder.id },
                                    label = { Text(folder.name) }
                                )
                            }
                        }

                        if (notFoundError) {
                            Text(
                                text = strings.studentNotFoundMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = RedDanger
                            )
                        }

                        VibrantGradientButton(
                            text = strings.search,
                            icon = Icons.Rounded.Search,
                            onClick = {
                                val found = onVerifyStudent(searchInput)
                                notFoundError = found == null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "student_search_button"
                        )
                    }
                }
            }

            if (verifiedStudent != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GreenBackground,
                        border = BorderStroke(1.dp, GreenAccent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarImage(
                                photoBase64 = verifiedStudent.photoUrl,
                                fullName = verifiedStudent.fullName,
                                size = 52.dp,
                                borderColor = GreenAccent
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = verifiedStudent.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "ID: ${verifiedStudent.studentId} • ${verifiedStudent.className}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(
                                text = strings.verifiedStudentBadge,
                                color = GreenAccent,
                                backgroundColor = Color.White
                            )
                        }
                    }
                }

                if (filteredResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            message = strings.noPublishedResultsYet,
                            icon = Icons.Rounded.VerifiedUser
                        )
                    }
                } else {
                    items(filteredResults, key = { it.id }) { res ->
                        StudentResultSummaryCard(
                            result = res,
                            student = verifiedStudent,
                            schoolConfig = schoolConfig,
                            strings = strings,
                            onPreview = { previewResult = res },
                            onFeedback = onFeedback
                        )
                    }
                }
            }
        }
    }

    val activePreview = previewResult
    if (activePreview != null) {
        StudentReportPreviewDialog(
            result = activePreview,
            student = verifiedStudent,
            schoolConfig = schoolConfig,
            strings = strings,
            onFeedback = onFeedback,
            onDismiss = { previewResult = null }
        )
    }
}
