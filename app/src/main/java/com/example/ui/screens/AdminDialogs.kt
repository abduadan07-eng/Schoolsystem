package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ClassRoom
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.ExamStatus
import com.example.data.model.ExamType
import com.example.data.model.Examination
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.model.Teacher
import com.example.localization.AppStrings
import com.example.ui.components.AvatarImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PhotoPickerSection
import com.example.ui.components.StatusBadge
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenBackground
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminSettingsDialog(
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(schoolConfig.name) }
    var motto by remember { mutableStateOf(schoolConfig.motto) }
    var address by remember { mutableStateOf(schoolConfig.address) }
    var phone by remember { mutableStateOf(schoolConfig.phone) }
    var email by remember { mutableStateOf(schoolConfig.email) }
    var academicYear by remember { mutableStateOf(schoolConfig.academicYear) }
    var adminPasscode by remember { mutableStateOf(schoolConfig.adminPasscode) }
    var teacherPasscode by remember { mutableStateOf(schoolConfig.teacherPasscode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.schoolSettingsTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.schoolNameLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = motto, onValueChange = { motto = it }, label = { Text(strings.mottoLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(strings.address) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.phone) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(strings.email) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = academicYear, onValueChange = { academicYear = it }, label = { Text(strings.academicYear) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adminPasscode, onValueChange = { adminPasscode = it }, label = { Text(strings.adminPasscodeLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teacherPasscode, onValueChange = { teacherPasscode = it }, label = { Text(strings.teacherPasscodeLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.save,
                onClick = {
                    onSave(name, motto, address, phone, email, academicYear, adminPasscode, teacherPasscode)
                },
                testTag = "save_school_settings"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun TodayAttendanceDetailDialog(
    title: String,
    studentNames: List<Pair<String, String>>,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            if (studentNames.isEmpty()) {
                Text(strings.noAttendanceRecordedToday, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(studentNames) { (name, cls) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BlueSurface.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, BorderSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(cls, style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
fun TeacherFormDialog(
    initial: Teacher?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Teacher) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var photoBase64 by remember { mutableStateOf(initial?.photoUrl.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addTeacher else strings.editTeacher, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PhotoPickerSection(
                    photoBase64 = photoBase64,
                    fullName = fullName,
                    strings = strings,
                    onPhotoChanged = { photoBase64 = it }
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text(strings.fullName) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_fullname_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(strings.phone) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(strings.email) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.save,
                enabled = fullName.isNotBlank(),
                onClick = {
                    val base = initial ?: Teacher()
                    onSave(
                        base.copy(
                            fullName = fullName.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            photoUrl = photoBase64
                        )
                    )
                },
                testTag = "save_teacher_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun ClassFormDialog(
    initial: ClassRoom?,
    teachers: List<Teacher>,
    academicYear: String,
    defaultCode: String,
    onGenerateCode: () -> String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (ClassRoom) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var selectedTeacherId by remember { mutableStateOf(initial?.classTeacherId ?: teachers.firstOrNull()?.id.orEmpty()) }
    var accessCode by remember { mutableStateOf(initial?.accessCode?.ifBlank { defaultCode } ?: defaultCode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addClass else strings.editClass, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.classNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("class_name_input")
                )
                Text(strings.classTeacherLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                if (teachers.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        teachers.forEach { t ->
                            FilterChip(
                                selected = selectedTeacherId == t.id,
                                onClick = { selectedTeacherId = t.id },
                                label = { Text(t.fullName) }
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = accessCode,
                        onValueChange = { accessCode = it },
                        label = { Text(strings.classAccessCodeLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    VibrantTintedButton(
                        text = strings.autoGenerateCode,
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = { accessCode = onGenerateCode() },
                        testTag = "generate_class_code"
                    )
                }
            }
        },
        confirmButton = {
            val teacher = teachers.firstOrNull { it.id == selectedTeacherId }
            VibrantGradientButton(
                text = strings.save,
                enabled = name.isNotBlank() && accessCode.isNotBlank(),
                onClick = {
                    val base = initial ?: ClassRoom()
                    onSave(
                        base.copy(
                            name = name.trim(),
                            classTeacherId = teacher?.id.orEmpty(),
                            classTeacherName = teacher?.fullName.orEmpty(),
                            academicYear = academicYear,
                            accessCode = accessCode.trim()
                        )
                    )
                },
                testTag = "save_class_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun ClassPreviewDialog(
    classRoom: ClassRoom,
    students: List<Student>,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    val enrolled = students.filter { it.classId == classRoom.id }.sortedBy { it.studentId }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(classRoom.name, fontWeight = FontWeight.Bold)
                Text(
                    text = "${strings.classTeacherLabel}: ${classRoom.classTeacherName.ifBlank { "-" }} • Code: ${classRoom.accessCode}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = NavyPrimary
                )
            }
        },
        text = {
            if (enrolled.isEmpty()) {
                EmptyStateCard(message = strings.noDataYet)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(enrolled, key = { it.studentId }) { stu ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderSoft)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarImage(photoBase64 = stu.photoUrl, fullName = stu.fullName, size = 38.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stu.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "ID: ${stu.studentId} • ${strings.linkingCodeLabel}: ${stu.linkingCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = NavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
fun CreateExamFolderDialog(
    academicYear: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (ExamFolder) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var examType by remember { mutableStateOf(ExamType.MONTHLY.name) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createExamFolder, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.folderNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_folder_name_input")
                )
                Text(strings.examTypeLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = examType == ExamType.MONTHLY.name, onClick = { examType = ExamType.MONTHLY.name }, label = { Text(strings.monthlyType) })
                    FilterChip(selected = examType == ExamType.MIDTERM.name, onClick = { examType = ExamType.MIDTERM.name }, label = { Text(strings.midtermType) })
                    FilterChip(selected = examType == ExamType.FINAL.name, onClick = { examType = ExamType.FINAL.name }, label = { Text(strings.finalType) })
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.description) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.save,
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        ExamFolder(
                            name = name.trim(),
                            examType = examType,
                            academicYear = academicYear,
                            description = description.trim()
                        )
                    )
                },
                testTag = "save_exam_folder_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun AdminInspectExamFolderDialog(
    folder: ExamFolder,
    exams: List<Examination>,
    results: List<ExamResult>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPublishExam: (Examination) -> Unit,
    onLockExam: (Examination) -> Unit,
    onPreviewStudentResult: (ExamResult) -> Unit
) {
    val folderExams = exams.filter { it.folderId == folder.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(folder.name, fontWeight = FontWeight.Bold)
                Text("${folder.examType} • ${folder.academicYear}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        },
        text = {
            if (folderExams.isEmpty()) {
                EmptyStateCard(message = strings.noDataYet)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 440.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(folderExams, key = { it.id }) { exam ->
                        val examResults = results.filter { it.examId == exam.id }.sortedBy { it.position }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderSoft)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${exam.name} (${exam.className})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${examResults.size} ${strings.navStudents}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    StatusBadge(
                                        text = exam.status,
                                        color = if (exam.status == ExamStatus.PUBLISHED.name) GreenAccent else AmberDark,
                                        backgroundColor = if (exam.status == ExamStatus.PUBLISHED.name) GreenBackground else AmberBackground
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    VibrantGradientButton(
                                        text = strings.publish,
                                        icon = Icons.Rounded.Publish,
                                        enabled = exam.status != ExamStatus.LOCKED.name,
                                        onClick = { onPublishExam(exam) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "admin_publish_exam_${exam.id}"
                                    )
                                    VibrantTintedButton(
                                        text = strings.lock,
                                        icon = Icons.Rounded.Lock,
                                        tintColor = AmberDark,
                                        containerColor = AmberBackground,
                                        onClick = { onLockExam(exam) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "admin_lock_exam_${exam.id}"
                                    )
                                }
                                if (examResults.isNotEmpty()) {
                                    HorizontalDivider(color = BorderSoft)
                                    examResults.forEach { res ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("#${res.position} ${res.studentName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${res.totalObtained.toInt()}/${res.totalMax.toInt()} (${String.format("%.1f", res.percentage)}%) • ${res.grade}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = NavyPrimary
                                                )
                                            }
                                            VibrantTintedButton(
                                                text = strings.preview,
                                                icon = Icons.Rounded.Visibility,
                                                onClick = { onPreviewStudentResult(res) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}
