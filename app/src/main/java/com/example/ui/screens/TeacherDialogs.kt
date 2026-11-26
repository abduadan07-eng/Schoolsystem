package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.PaymentStatus
import com.example.data.model.RemarkCategory
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.model.StudentRemark
import com.example.data.model.SubjectConfig
import com.example.data.repository.SchoolRepository
import com.example.localization.AppStrings
import com.example.ui.components.PhotoPickerSection
import com.example.ui.components.StatusBadge
import com.example.ui.components.VibrantGradientButton
import com.example.ui.components.VibrantTintedButton
import com.example.ui.theme.AmberBackground
import com.example.ui.theme.AmberDark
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
fun StudentFormDialog(
    initial: Student?,
    fixedClassRoom: ClassRoom?,
    classes: List<ClassRoom>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var fullName by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var fatherName by remember { mutableStateOf(initial?.fatherName.orEmpty()) }
    var motherName by remember { mutableStateOf(initial?.motherName.orEmpty()) }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone.orEmpty()) }
    var gender by remember { mutableStateOf(initial?.gender ?: "Male") }
    var selectedClassId by remember {
        mutableStateOf(fixedClassRoom?.id ?: initial?.classId ?: classes.firstOrNull()?.id.orEmpty())
    }
    var photoBase64 by remember { mutableStateOf(initial?.photoUrl.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) strings.addStudent else strings.editStudent,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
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
                        .testTag("student_fullname_input")
                )
                OutlinedTextField(
                    value = fatherName,
                    onValueChange = { fatherName = it },
                    label = { Text(strings.fatherNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = motherName,
                    onValueChange = { motherName = it },
                    label = { Text(strings.motherNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text(strings.parentPhoneLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.genderLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = gender == "Male",
                        onClick = { gender = "Male" },
                        label = { Text(strings.male) }
                    )
                    FilterChip(
                        selected = gender == "Female",
                        onClick = { gender = "Female" },
                        label = { Text(strings.female) }
                    )
                }

                if (fixedClassRoom == null && classes.isNotEmpty()) {
                    Text(strings.selectClass, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classes.forEach { cls ->
                            FilterChip(
                                selected = selectedClassId == cls.id,
                                onClick = { selectedClassId = cls.id },
                                label = { Text(cls.name) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val chosenClass = fixedClassRoom ?: classes.firstOrNull { it.id == selectedClassId }
            VibrantGradientButton(
                text = strings.save,
                enabled = fullName.isNotBlank() && chosenClass != null,
                onClick = {
                    val cls = chosenClass ?: return@VibrantGradientButton
                    val base = initial ?: Student()
                    onSave(
                        base.copy(
                            fullName = fullName.trim(),
                            fatherName = fatherName.trim(),
                            motherName = motherName.trim(),
                            parentPhone = parentPhone.trim(),
                            gender = gender,
                            classId = cls.id,
                            className = cls.name,
                            photoUrl = photoBase64
                        )
                    )
                },
                testTag = "save_student_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun WriteRemarkDialog(
    student: Student,
    teacherName: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (StudentRemark) -> Unit
) {
    var category by remember { mutableStateOf(RemarkCategory.GOOD_PERFORMANCE.name) }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.writeRemarkTitle} • ${student.fullName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.remarkCategoryLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = category == RemarkCategory.GOOD_PERFORMANCE.name,
                        onClick = { category = RemarkCategory.GOOD_PERFORMANCE.name },
                        label = { Text(strings.goodPerformance) }
                    )
                    FilterChip(
                        selected = category == RemarkCategory.EXCELLENT_BEHAVIOR.name,
                        onClick = { category = RemarkCategory.EXCELLENT_BEHAVIOR.name },
                        label = { Text(strings.excellentBehavior) }
                    )
                    FilterChip(
                        selected = category == RemarkCategory.NEEDS_IMPROVEMENT.name,
                        onClick = { category = RemarkCategory.NEEDS_IMPROVEMENT.name },
                        label = { Text(strings.needsImprovement) }
                    )
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(strings.remarkMessageLabel) },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("remark_message_input")
                )
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.save,
                enabled = message.isNotBlank(),
                onClick = {
                    onSave(
                        StudentRemark(
                            studentId = student.studentId,
                            studentName = student.fullName,
                            classId = student.classId,
                            parentUids = student.parentUids,
                            teacherName = teacherName,
                            category = category,
                            message = message.trim(),
                            date = SchoolRepository.todayIsoDate()
                        )
                    )
                },
                testTag = "save_remark_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun CreateClassExamDialog(
    classRoom: ClassRoom,
    folders: List<ExamFolder>,
    academicYear: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Examination) -> Unit
) {
    var selectedFolder by remember { mutableStateOf(folders.firstOrNull()) }
    var examName by remember { mutableStateOf("") }
    var subjectsText by remember { mutableStateOf("Math, Somali, English, Science") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.createClassExam} • ${classRoom.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(strings.examSeasonLabel, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                if (folders.isEmpty()) {
                    Text(strings.noDataYet, style = MaterialTheme.typography.bodySmall, color = RedDanger)
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        folders.forEach { folder ->
                            FilterChip(
                                selected = selectedFolder?.id == folder.id,
                                onClick = { selectedFolder = folder },
                                label = { Text(folder.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = examName,
                    onValueChange = { examName = it },
                    label = { Text(strings.examNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("class_exam_name_input")
                )
                OutlinedTextField(
                    value = subjectsText,
                    onValueChange = { subjectsText = it },
                    label = { Text(strings.subjectsCommaHint) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("class_exam_subjects_input")
                )
            }
        },
        confirmButton = {
            val folder = selectedFolder
            val subjects = subjectsText.split(",").mapNotNull { raw ->
                val name = raw.trim()
                if (name.isEmpty()) null else SubjectConfig(name = name, maxMarks = 100.0)
            }
            VibrantGradientButton(
                text = strings.save,
                enabled = folder != null && examName.isNotBlank() && subjects.isNotEmpty(),
                onClick = {
                    val f = folder ?: return@VibrantGradientButton
                    onSave(
                        Examination(
                            folderId = f.id,
                            folderName = f.name,
                            name = examName.trim(),
                            examType = f.examType,
                            classId = classRoom.id,
                            className = classRoom.name,
                            academicYear = academicYear,
                            subjects = subjects,
                            status = ExamStatus.OPEN.name
                        )
                    )
                },
                testTag = "save_class_exam_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun EnterMarksDialog(
    exam: Examination,
    students: List<Student>,
    existingResults: List<ExamResult>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Map<String, Map<String, Double>>, Map<String, String>) -> Unit
) {
    val marksMap = remember(exam.id, students) {
        mutableStateMapOf<String, MutableMap<String, String>>().apply {
            students.forEach { stu ->
                val old = existingResults.firstOrNull { it.examId == exam.id && it.studentId == stu.studentId }
                val subMap = mutableStateMapOf<String, String>()
                exam.subjects.forEach { sub ->
                    val existingVal = old?.subjectMarks?.get(sub.name)
                    subMap[sub.name] = existingVal?.let {
                        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                    }.orEmpty()
                }
                put(stu.studentId, subMap)
            }
        }
    }

    val remarksMap = remember(exam.id, students) {
        mutableStateMapOf<String, String>().apply {
            students.forEach { stu ->
                val old = existingResults.firstOrNull { it.examId == exam.id && it.studentId == stu.studentId }
                put(stu.studentId, old?.teacherRemarks.orEmpty())
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.enterMarksBtn} • ${exam.name}", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(students, key = { it.studentId }) { stu ->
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
                            Text(
                                text = "${stu.fullName} (${stu.studentId})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            exam.subjects.forEach { sub ->
                                val subMap = marksMap.getOrPut(stu.studentId) { mutableStateMapOf() }
                                OutlinedTextField(
                                    value = subMap[sub.name].orEmpty(),
                                    onValueChange = { raw -> subMap[sub.name] = raw },
                                    label = { Text("${sub.name} (/${sub.maxMarks.toInt()})") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            OutlinedTextField(
                                value = remarksMap[stu.studentId].orEmpty(),
                                onValueChange = { remarksMap[stu.studentId] = it },
                                label = { Text(strings.teacherRemarksOptional) },
                                placeholder = { Text(strings.autoRemarkLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            VibrantGradientButton(
                text = strings.save,
                onClick = {
                    val numericMarks = marksMap.mapValues { (_, subs) ->
                        subs.mapValues { (_, txt) -> txt.toDoubleOrNull() ?: 0.0 }
                    }
                    onSave(numericMarks, remarksMap.toMap())
                },
                testTag = "save_exam_marks_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun CreateFeeDialog(
    classRoom: ClassRoom,
    academicYear: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Fee) -> Unit
) {
    var feeName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(SchoolRepository.todayIsoDate()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.createFeeFolder} • ${classRoom.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = feeName,
                    onValueChange = { feeName = it },
                    label = { Text(strings.feeNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fee_name_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.feeAmountLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fee_amount_input")
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(strings.dueDateLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            VibrantGradientButton(
                text = strings.save,
                enabled = feeName.isNotBlank() && amt > 0.0,
                onClick = {
                    onSave(
                        Fee(
                            feeName = feeName.trim(),
                            classId = classRoom.id,
                            className = classRoom.name,
                            amount = amt,
                            dueDate = dueDate.trim(),
                            academicYear = academicYear,
                            isPublished = false
                        )
                    )
                },
                testTag = "save_fee_button"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun TeacherFeeFolderDialog(
    fee: Fee,
    students: List<Student>,
    payments: List<FeePayment>,
    schoolConfig: SchoolConfig,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onPublishFee: () -> Unit,
    onRecordPayment: (Student, Double, (FeePayment) -> Unit) -> Unit,
    onPreviewReceipt: (FeePayment) -> Unit
) {
    var paymentTargetStudent by remember { mutableStateOf<Student?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(fee.feeName, fontWeight = FontWeight.Bold)
                Text(
                    text = "${fee.className} • $${String.format("%.2f", fee.amount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VibrantGradientButton(
                    text = strings.publishFeeToParents,
                    icon = Icons.Rounded.Send,
                    onClick = onPublishFee,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "teacher_submit_fee_button"
                )
                HorizontalDivider(color = BorderSoft)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(students, key = { it.studentId }) { stu ->
                        val pay = payments.firstOrNull { it.feeId == fee.id && it.studentId == stu.studentId }
                        val (stText, stCol, stBg) = when (pay?.status) {
                            PaymentStatus.PAID.name -> Triple(strings.statusPaid, GreenAccent, GreenBackground)
                            PaymentStatus.PARTIALLY_PAID.name -> Triple(strings.statusPartial, AmberDark, AmberBackground)
                            else -> Triple(strings.statusUnpaid, RedDanger, RedBackground)
                        }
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stu.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "ID: ${stu.studentId} • ${strings.totalPaid}: $${String.format("%.2f", pay?.amountPaid ?: 0.0)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    StatusBadge(text = stText, color = stCol, backgroundColor = stBg)
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    VibrantTintedButton(
                                        text = strings.markPaidBtn,
                                        icon = Icons.Rounded.CheckCircle,
                                        tintColor = GreenAccent,
                                        containerColor = GreenBackground,
                                        onClick = { paymentTargetStudent = stu },
                                        testTag = "mark_paid_${stu.studentId}"
                                    )
                                    if (pay != null && pay.amountPaid > 0.0) {
                                        VibrantTintedButton(
                                            text = strings.viewReceipt,
                                            icon = Icons.Rounded.ReceiptLong,
                                            onClick = { onPreviewReceipt(pay) },
                                            testTag = "fee_receipt_${stu.studentId}"
                                        )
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

    val stuTarget = paymentTargetStudent
    if (stuTarget != null) {
        val existingPay = payments.firstOrNull { it.feeId == fee.id && it.studentId == stuTarget.studentId }
        RecordPaymentAmountDialog(
            student = stuTarget,
            fee = fee,
            currentPaid = existingPay?.amountPaid ?: 0.0,
            strings = strings,
            onDismiss = { paymentTargetStudent = null },
            onSave = { totalPaid ->
                paymentTargetStudent = null
                onRecordPayment(stuTarget, totalPaid) { receipt ->
                    onPreviewReceipt(receipt)
                }
            }
        )
    }
}

@Composable
fun RecordPaymentAmountDialog(
    student: Student,
    fee: Fee,
    currentPaid: Double,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var paidInput by remember {
        mutableStateOf(
            if (currentPaid > 0.0) currentPaid.toString() else fee.amount.toString()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.recordPaymentTitle} • ${student.fullName}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${fee.feeName}: $${String.format("%.2f", fee.amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = paidInput,
                    onValueChange = { paidInput = it },
                    label = { Text(strings.amountPaidLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_payment_amount_input")
                )
            }
        },
        confirmButton = {
            val amount = paidInput.toDoubleOrNull() ?: 0.0
            VibrantGradientButton(
                text = strings.save,
                enabled = amount > 0.0,
                onClick = { onSave(amount) },
                testTag = "record_payment_confirm"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
