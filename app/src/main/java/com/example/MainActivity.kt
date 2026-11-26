package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.di.SchoolContainer
import com.example.localization.AppLocalization
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TenantSuspendedScreen
import com.example.ui.screens.WelcomePortalScreen
import com.example.ui.theme.IftinSchoolTheme
import com.example.viewmodel.PortalDestination
import com.example.viewmodel.SchoolViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = SchoolContainer(applicationContext)
        val credentialManager = CredentialManager.create(this)

        setContent {
            val factory = remember(container) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return SchoolViewModel(
                            repository = container.repository,
                            cloudClient = container.cloudClient
                        ) as T
                    }
                }
            }
            val viewModel: SchoolViewModel = viewModel(factory = factory)

            val currentUser by remember(container) { container.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = container.auth.currentUser)

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onUnauthenticated = {},
                    scope = this
                )
            }

            LaunchedEffect(currentUser) {
                viewModel.onAuthUserChanged(currentUser)
            }

            val language by viewModel.language.collectAsStateWithLifecycle()
            val strings = remember(language) { AppLocalization.forLang(language) }
            val currentPortal by viewModel.currentPortal.collectAsStateWithLifecycle()
            val offlineMode by viewModel.offlineMode.collectAsStateWithLifecycle()
            val tenantStatus by viewModel.tenantStatus.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
            val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
            val pendingCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()

            val schoolConfig by viewModel.schoolConfig.collectAsStateWithLifecycle()
            val teachers by viewModel.teachers.collectAsStateWithLifecycle()
            val classes by viewModel.classes.collectAsStateWithLifecycle()
            val students by viewModel.students.collectAsStateWithLifecycle()
            val attendanceList by viewModel.attendanceList.collectAsStateWithLifecycle()
            val examFolders by viewModel.examFolders.collectAsStateWithLifecycle()
            val examinations by viewModel.examinations.collectAsStateWithLifecycle()
            val examResults by viewModel.examResults.collectAsStateWithLifecycle()
            val fees by viewModel.fees.collectAsStateWithLifecycle()
            val feePayments by viewModel.feePayments.collectAsStateWithLifecycle()
            val remarks by viewModel.remarks.collectAsStateWithLifecycle()
            val notifications by viewModel.notifications.collectAsStateWithLifecycle()

            val teacherPortalUnlocked by viewModel.teacherPortalUnlocked.collectAsStateWithLifecycle()
            val unlockedClassIds by viewModel.unlockedClassIds.collectAsStateWithLifecycle()
            val activeTeacherClassId by viewModel.activeTeacherClassId.collectAsStateWithLifecycle()

            val activeParent by viewModel.activeParentProfile.collectAsStateWithLifecycle()
            val selectedParentStudentId by viewModel.selectedParentStudentId.collectAsStateWithLifecycle()
            val verifiedStudentId by viewModel.verifiedStudentId.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(toastMessage) {
                val msg = toastMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearToast()
                }
            }

            IftinSchoolTheme {
                Scaffold(
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.navigationBarsPadding()
                        )
                    }
                ) { _ ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!tenantStatus.isAllowed()) {
                            TenantSuspendedScreen(
                                status = tenantStatus,
                                strings = strings,
                                language = language,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onRetry = viewModel::refreshTenantStatus
                            )
                        } else {
                            when (currentPortal) {
                                PortalDestination.WELCOME -> WelcomePortalScreen(
                                    schoolConfig = schoolConfig,
                                    currentUser = currentUser,
                                    isOnline = isOnline,
                                    pendingCount = pendingCount,
                                    offlineMode = offlineMode,
                                    activeParent = activeParent,
                                    strings = strings,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onContinueOffline = viewModel::enterOfflineMode,
                                    onPrepareSignOut = viewModel::prepareSignOut,
                                    onVerifyAdminPasscode = viewModel::verifyAdminPasscode,
                                    onOpenTeacherPortal = { viewModel.navigateTo(PortalDestination.TEACHER) },
                                    onOpenExistingParentPortal = { viewModel.navigateTo(PortalDestination.PARENT) },
                                    onCreateParentRoom = viewModel::createParentRoom,
                                    onOpenStudentPortal = { viewModel.navigateTo(PortalDestination.STUDENT) },
                                    onAuthFeedback = viewModel::showToast
                                )

                                PortalDestination.ADMIN -> AdminDashboardScreen(
                                    schoolConfig = schoolConfig,
                                    teachers = teachers,
                                    classes = classes,
                                    students = students,
                                    attendanceList = attendanceList,
                                    examFolders = examFolders,
                                    examinations = examinations,
                                    examResults = examResults,
                                    fees = fees,
                                    feePayments = feePayments,
                                    isOnline = isOnline,
                                    pendingCount = pendingCount,
                                    strings = strings,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSaveSettings = viewModel::saveSchoolSettings,
                                    onSaveTeacher = viewModel::saveTeacher,
                                    onDeleteTeacher = viewModel::deleteTeacher,
                                    onGenerateClassCode = viewModel::generateClassAccessCode,
                                    onSaveClassRoom = viewModel::saveClassRoom,
                                    onDeleteClassRoom = viewModel::deleteClassRoom,
                                    onSaveStudent = viewModel::saveStudent,
                                    onDeleteStudent = viewModel::deleteStudent,
                                    onSaveExamFolder = viewModel::saveExamFolder,
                                    onDeleteExamFolder = viewModel::deleteExamFolder,
                                    onPublishExam = viewModel::publishExam,
                                    onLockExam = viewModel::lockExam,
                                    onRecordPayment = viewModel::recordFeePayment,
                                    onFeedback = viewModel::showToast,
                                    onBack = { viewModel.navigateTo(PortalDestination.WELCOME) }
                                )

                                PortalDestination.TEACHER -> TeacherDashboardScreen(
                                    schoolConfig = schoolConfig,
                                    classes = classes,
                                    students = students,
                                    attendanceList = attendanceList,
                                    examFolders = examFolders,
                                    examinations = examinations,
                                    examResults = examResults,
                                    fees = fees,
                                    feePayments = feePayments,
                                    portalUnlocked = teacherPortalUnlocked,
                                    unlockedClassIds = unlockedClassIds,
                                    activeClassId = activeTeacherClassId,
                                    isOnline = isOnline,
                                    pendingCount = pendingCount,
                                    strings = strings,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onVerifyPortalPassword = viewModel::verifyTeacherPortalPasscode,
                                    onUnlockClass = viewModel::verifyAndUnlockClass,
                                    onSelectUnlockedClass = viewModel::selectTeacherClass,
                                    onSaveStudent = viewModel::saveStudent,
                                    onSaveAttendance = viewModel::saveDailyAttendance,
                                    onSaveClassExam = viewModel::saveClassExam,
                                    onSaveExamMarks = viewModel::saveExamMarks,
                                    onSubmitExamToAdmin = viewModel::submitExamToAdmin,
                                    onSaveRemark = viewModel::saveRemark,
                                    onSaveFee = viewModel::saveFee,
                                    onPublishFee = viewModel::publishFeeToClass,
                                    onRecordPayment = viewModel::recordFeePayment,
                                    onFeedback = viewModel::showToast,
                                    onBack = { viewModel.navigateTo(PortalDestination.WELCOME) }
                                )

                                PortalDestination.PARENT -> ParentDashboardScreen(
                                    schoolConfig = schoolConfig,
                                    parentProfile = activeParent,
                                    students = students,
                                    selectedStudentId = selectedParentStudentId,
                                    attendanceList = attendanceList,
                                    examResults = examResults,
                                    feePayments = feePayments,
                                    remarks = remarks,
                                    notifications = notifications,
                                    isOnline = isOnline,
                                    pendingCount = pendingCount,
                                    strings = strings,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSelectChild = viewModel::selectParentStudent,
                                    onLinkChild = viewModel::linkChildByCode,
                                    onMarkNotificationRead = viewModel::markNotificationRead,
                                    onFeedback = viewModel::showToast,
                                    onBack = { viewModel.navigateTo(PortalDestination.WELCOME) }
                                )

                                PortalDestination.STUDENT -> StudentDashboardScreen(
                                    schoolConfig = schoolConfig,
                                    students = students,
                                    examFolders = examFolders,
                                    examResults = examResults,
                                    verifiedStudentId = verifiedStudentId,
                                    isOnline = isOnline,
                                    pendingCount = pendingCount,
                                    strings = strings,
                                    language = language,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onVerifyStudent = viewModel::verifyStudentLookup,
                                    onFeedback = viewModel::showToast,
                                    onBack = {
                                        viewModel.clearVerifiedStudent()
                                        viewModel.navigateTo(PortalDestination.WELCOME)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
