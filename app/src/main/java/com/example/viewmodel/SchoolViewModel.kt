package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceRecord
import com.example.data.model.ClassRoom
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.ExamStatus
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.ParentProfile
import com.example.data.model.SchoolConfig
import com.example.data.model.SchoolNotification
import com.example.data.model.Student
import com.example.data.model.StudentRemark
import com.example.data.model.Teacher
import com.example.data.model.TenantAccessStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.SaasCloudClient
import com.example.data.repository.SchoolRepository
import com.example.localization.AppLocalization
import com.example.localization.AppStrings
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PortalDestination {
    WELCOME,
    ADMIN,
    TEACHER,
    PARENT,
    STUDENT
}

class SchoolViewModel(
    private val repository: SchoolRepository,
    private val cloudClient: SaasCloudClient
) : ViewModel() {

    private val _language = MutableStateFlow("so")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _currentPortal = MutableStateFlow(PortalDestination.WELCOME)
    val currentPortal: StateFlow<PortalDestination> = _currentPortal.asStateFlow()

    private val _offlineMode = MutableStateFlow(false)
    val offlineMode: StateFlow<Boolean> = _offlineMode.asStateFlow()

    private val _tenantStatus = MutableStateFlow(TenantAccessStatus(schoolId = repository.schoolId))
    val tenantStatus: StateFlow<TenantAccessStatus> = _tenantStatus.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Teacher two-stage gate state
    private val _teacherPortalUnlocked = MutableStateFlow(false)
    val teacherPortalUnlocked: StateFlow<Boolean> = _teacherPortalUnlocked.asStateFlow()

    private val _unlockedClassIds = MutableStateFlow<Set<String>>(emptySet())
    val unlockedClassIds: StateFlow<Set<String>> = _unlockedClassIds.asStateFlow()

    private val _activeTeacherClassId = MutableStateFlow<String?>(null)
    val activeTeacherClassId: StateFlow<String?> = _activeTeacherClassId.asStateFlow()

    // Parent portal selected profile & child
    private val _activeParentId = MutableStateFlow<String?>(null)
    val activeParentId: StateFlow<String?> = _activeParentId.asStateFlow()

    private val _selectedParentStudentId = MutableStateFlow<String?>(null)
    val selectedParentStudentId: StateFlow<String?> = _selectedParentStudentId.asStateFlow()

    // Student portal verified student
    private val _verifiedStudentId = MutableStateFlow<String?>(null)
    val verifiedStudentId: StateFlow<String?> = _verifiedStudentId.asStateFlow()

    val isOnline: StateFlow<Boolean> = repository.isOnline
    val isSyncing: StateFlow<Boolean> = repository.isSyncing

    val pendingSyncCount: StateFlow<Int> = repository.observePendingCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val schoolConfig: StateFlow<SchoolConfig> = repository.observeConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SchoolConfig(schoolId = repository.schoolId))

    val teachers: StateFlow<List<Teacher>> = repository.observeTeachers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val classes: StateFlow<List<ClassRoom>> = repository.observeClasses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val students: StateFlow<List<Student>> = repository.observeStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val parents: StateFlow<List<ParentProfile>> = repository.observeParents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val attendanceList: StateFlow<List<DailyAttendance>> = repository.observeAttendance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val examFolders: StateFlow<List<ExamFolder>> = repository.observeExamFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val examinations: StateFlow<List<Examination>> = repository.observeExaminations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val examResults: StateFlow<List<ExamResult>> = repository.observeExamResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val fees: StateFlow<List<Fee>> = repository.observeFees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val feePayments: StateFlow<List<FeePayment>> = repository.observeFeePayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val remarks: StateFlow<List<StudentRemark>> = repository.observeRemarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<SchoolNotification>> = repository.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeParentProfile: StateFlow<ParentProfile?> = combine(parents, _activeParentId) { list, id ->
        if (id != null) list.firstOrNull { it.id == id } ?: list.firstOrNull()
        else list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    fun currentStrings(): AppStrings = AppLocalization.forLang(_language.value)

    fun toggleLanguage() {
        _language.value = if (_language.value == "so") "en" else "so"
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun enterOfflineMode() {
        _offlineMode.value = true
    }

    fun onAuthUserChanged(user: FirebaseUser?) {
        if (user != null) {
            _offlineMode.value = false
            repository.startSync(user.uid)
            refreshTenantStatus()
        } else {
            repository.stopSync()
        }
    }

    suspend fun prepareSignOut() {
        repository.stopSync()
        _currentPortal.value = PortalDestination.WELCOME
        _teacherPortalUnlocked.value = false
        _unlockedClassIds.value = emptySet()
        _activeTeacherClassId.value = null
    }

    fun refreshTenantStatus() {
        viewModelScope.launch {
            _tenantStatus.value = cloudClient.fetchTenantAccessStatus(repository.schoolId)
        }
    }

    fun navigateTo(portal: PortalDestination) {
        _currentPortal.value = portal
    }

    // --- Role & Gate Verification ---

    fun verifyAdminPasscode(passcode: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = cloudClient.verifySchoolMembership(
                schoolId = repository.schoolId,
                role = UserRole.ADMIN.name,
                passcode = passcode.trim(),
                localConfig = schoolConfig.value
            )
            val ok = res.getOrDefault(false)
            if (ok) {
                repository.saveUserProfile(
                    UserProfile(
                        role = UserRole.ADMIN.name,
                        language = _language.value
                    )
                )
                _currentPortal.value = PortalDestination.ADMIN
            }
            onResult(ok)
        }
    }

    fun verifyTeacherPortalPasscode(passcode: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = cloudClient.verifySchoolMembership(
                schoolId = repository.schoolId,
                role = UserRole.TEACHER.name,
                passcode = passcode.trim(),
                localConfig = schoolConfig.value
            )
            val ok = res.getOrDefault(false)
            if (ok) {
                _teacherPortalUnlocked.value = true
            }
            onResult(ok)
        }
    }

    fun verifyAndUnlockClass(classRoom: ClassRoom, accessCode: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = cloudClient.verifyTeacherClassAccess(
                schoolId = repository.schoolId,
                classId = classRoom.id,
                accessCode = accessCode.trim(),
                localClassRoom = classRoom
            )
            val ok = res.getOrDefault(false)
            if (ok) {
                _unlockedClassIds.value = _unlockedClassIds.value + classRoom.id
                _activeTeacherClassId.value = classRoom.id
            }
            onResult(ok)
        }
    }

    fun selectTeacherClass(classId: String) {
        if (classId in _unlockedClassIds.value) {
            _activeTeacherClassId.value = classId
        }
    }

    fun lockTeacherPortal() {
        _teacherPortalUnlocked.value = false
        _unlockedClassIds.value = emptySet()
        _activeTeacherClassId.value = null
        _currentPortal.value = PortalDestination.WELCOME
    }

    // --- Admin Actions ---

    fun saveSchoolSettings(
        name: String,
        motto: String,
        address: String,
        phone: String,
        email: String,
        academicYear: String,
        adminPasscode: String,
        teacherPasscode: String
    ) {
        viewModelScope.launch {
            val current = schoolConfig.value
            repository.saveSchoolConfig(
                current.copy(
                    name = name.trim().ifBlank { current.name },
                    motto = motto.trim(),
                    address = address.trim(),
                    phone = phone.trim(),
                    email = email.trim(),
                    academicYear = academicYear.trim().ifBlank { current.academicYear },
                    adminPasscode = adminPasscode.trim().ifBlank { current.adminPasscode },
                    teacherPasscode = teacherPasscode.trim().ifBlank { current.teacherPasscode }
                )
            )
            showToast(currentStrings().settingsSaved)
        }
    }

    fun saveTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.saveTeacher(teacher)
        }
    }

    fun deleteTeacher(teacherId: String) {
        viewModelScope.launch {
            repository.deleteTeacher(teacherId)
        }
    }

    fun generateClassAccessCode(): String = repository.generateClassAccessCode()

    fun saveClassRoom(classRoom: ClassRoom) {
        viewModelScope.launch {
            repository.saveClassRoom(classRoom)
        }
    }

    fun deleteClassRoom(classId: String) {
        viewModelScope.launch {
            repository.deleteClassRoom(classId)
        }
    }

    fun saveStudent(student: Student) {
        viewModelScope.launch {
            repository.saveStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun saveExamFolder(folder: ExamFolder) {
        viewModelScope.launch {
            repository.saveExamFolder(folder)
        }
    }

    fun deleteExamFolder(folderId: String) {
        viewModelScope.launch {
            repository.deleteExamFolder(folderId)
        }
    }

    fun publishExam(exam: Examination) {
        viewModelScope.launch {
            repository.publishExam(exam)
            showToast(currentStrings().examPublishedMsg)
        }
    }

    fun lockExam(exam: Examination) {
        viewModelScope.launch {
            repository.lockExam(exam)
            showToast(currentStrings().examLockedMsg)
        }
    }

    // --- Teacher Actions ---

    fun saveDailyAttendance(classRoom: ClassRoom, date: String, records: List<AttendanceRecord>) {
        viewModelScope.launch {
            repository.saveDailyAttendance(classRoom, date, records)
            showToast(currentStrings().attendanceSavedMsg)
        }
    }

    fun saveClassExam(exam: Examination) {
        viewModelScope.launch {
            repository.saveExamination(exam)
        }
    }

    fun saveExamMarks(
        exam: Examination,
        classStudents: List<Student>,
        marksByStudent: Map<String, Map<String, Double>>,
        remarksByStudent: Map<String, String>
    ) {
        viewModelScope.launch {
            repository.saveExamMarksAndComputeRanks(
                exam = exam,
                classStudents = classStudents,
                marksByStudent = marksByStudent,
                remarksByStudent = remarksByStudent,
                gradingScale = schoolConfig.value.gradingScale
            )
            showToast(currentStrings().marksSavedMsg)
        }
    }

    fun submitExamToAdmin(exam: Examination) {
        viewModelScope.launch {
            repository.submitExamToAdmin(exam)
            showToast(currentStrings().examSubmittedMsg)
        }
    }

    fun saveRemark(remark: StudentRemark) {
        viewModelScope.launch {
            repository.saveRemark(remark)
            showToast(currentStrings().remarkSavedMsg)
        }
    }

    fun saveFee(fee: Fee) {
        viewModelScope.launch {
            repository.saveFee(fee)
        }
    }

    fun publishFeeToClass(fee: Fee, classStudents: List<Student>) {
        val strings = currentStrings()
        viewModelScope.launch {
            repository.publishFeeToParents(
                fee = fee,
                classStudents = classStudents,
                notificationTitle = "${fee.feeName} (${fee.className})",
                notificationMessageBuilder = { student ->
                    if (strings.langCode == "so") {
                        "Khidmad cusub oo dhan $${String.format("%.2f", fee.amount)} ayaa loo soo diray ${student.fullName}. Ugu dambeyn: ${fee.dueDate}"
                    } else {
                        "New fee of $${String.format("%.2f", fee.amount)} billed for ${student.fullName}. Due: ${fee.dueDate}"
                    }
                }
            )
            showToast(strings.feePublishedMsg)
        }
    }

    fun recordFeePayment(
        fee: Fee,
        student: Student,
        amountPaid: Double,
        onReceiptReady: (FeePayment) -> Unit = {}
    ) {
        val strings = currentStrings()
        viewModelScope.launch {
            val res = repository.recordFeePayment(
                fee = fee,
                student = student,
                newTotalPaid = amountPaid,
                receiptTitle = "${strings.feeReceiptHeader} • ${fee.feeName}",
                receiptMessageBuilder = { receiptNo, paid ->
                    if (strings.langCode == "so") {
                        "Lacag dhan $${String.format("%.2f", paid)} waa la qabtay (${student.fullName}). Rasiidka: $receiptNo"
                    } else {
                        "Payment of $${String.format("%.2f", paid)} recorded for ${student.fullName}. Receipt: $receiptNo"
                    }
                }
            )
            res.onSuccess { payment ->
                showToast(strings.paymentSavedMsg)
                onReceiptReady(payment)
            }
        }
    }

    // --- Parent Actions ---

    fun createParentRoom(fullName: String, phone: String, email: String) {
        viewModelScope.launch {
            val profile = ParentProfile(
                fullName = fullName.trim(),
                phone = phone.trim(),
                email = email.trim()
            )
            repository.saveParentProfile(profile)
            _currentPortal.value = PortalDestination.PARENT
        }
    }

    fun selectParentStudent(studentId: String) {
        _selectedParentStudentId.value = studentId
    }

    fun linkChildByCode(studentIdInput: String, linkingCodeInput: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = cloudClient.linkStudentToParent(
                schoolId = repository.schoolId,
                studentId = studentIdInput,
                linkingCode = linkingCodeInput,
                localStudents = students.value
            )
            val matched = res.getOrNull()
            if (matched != null) {
                val parent = activeParentProfile.value ?: ParentProfile(fullName = "Parent")
                repository.linkStudentToParentProfile(parent, matched)
                _selectedParentStudentId.value = matched.studentId
                showToast(currentStrings().linkChildSuccess)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun markNotificationRead(notification: SchoolNotification) {
        viewModelScope.launch {
            repository.markNotificationRead(notification)
        }
    }

    // --- Student Portal Actions ---

    fun verifyStudentLookup(codeOrId: String): Student? {
        val q = codeOrId.trim()
        if (q.isBlank()) return null
        val match = students.value.firstOrNull {
            it.linkingCode.equals(q, ignoreCase = true) ||
                it.studentId.equals(q, ignoreCase = true)
        }
        _verifiedStudentId.value = match?.studentId
        return match
    }

    fun clearVerifiedStudent() {
        _verifiedStudentId.value = null
    }
}
