package com.example.data.model

import androidx.annotation.Keep
import com.example.BuildConfig
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import com.squareup.moshi.JsonClass

object CollectionNames {
    const val CONFIG = "config"
    const val USERS = "users"
    const val TEACHERS = "teachers"
    const val CLASSES = "classes"
    const val STUDENTS = "students"
    const val PARENTS = "parents"
    const val ATTENDANCE = "attendance"
    const val EXAM_FOLDERS = "exam_folders"
    const val EXAMINATIONS = "examinations"
    const val EXAM_RESULTS = "exam_results"
    const val FEES = "fees"
    const val FEE_PAYMENTS = "fee_payments"
    const val TIMETABLES = "timetables"
    const val HOMEWORK = "homework"
    const val REMARKS = "remarks"
    const val NOTIFICATIONS = "notifications"
}

enum class UserRole {
    ADMIN,
    TEACHER,
    PARENT,
    STUDENT
}

enum class SyncState {
    SYNCED,
    PENDING_UPSERT,
    PENDING_DELETE
}

enum class AttendanceStatus {
    PRESENT,
    ABSENT,
    LATE,
    EXCUSED
}

enum class ExamType {
    MONTHLY,
    MIDTERM,
    FINAL
}

enum class ExamStatus {
    DRAFT,
    OPEN,
    SUBMITTED,
    PUBLISHED,
    LOCKED
}

enum class PaymentStatus {
    UNPAID,
    PARTIALLY_PAID,
    PAID
}

enum class RemarkCategory {
    GOOD_PERFORMANCE,
    EXCELLENT_BEHAVIOR,
    NEEDS_IMPROVEMENT
}

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class SchoolConfig(
    @DocumentId val id: String = "main",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val name: String = BuildConfig.SCHOOL_DISPLAY_NAME,
    val motto: String = BuildConfig.DEFAULT_MOTTO,
    val address: String = "Mogadishu, Somalia",
    val phone: String = "+252 61 500 0000",
    val email: String = "info@amalschool.edu",
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    val adminUid: String = "",
    val adminPasscode: String = "AMAL#2026",
    val teacherPasscode: String = "TEACH2026",
    val gradingScale: Map<String, Int> = defaultGradingScale(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun defaultGradingScale(): Map<String, Int> = mapOf(
            "A+" to 90,
            "A" to 80,
            "B" to 70,
            "C" to 60,
            "D" to 50
        )

        fun computeGrade(percentage: Double, scale: Map<String, Int> = defaultGradingScale()): String {
            return when {
                percentage >= (scale["A+"] ?: 90) -> "A+"
                percentage >= (scale["A"] ?: 80) -> "A"
                percentage >= (scale["B"] ?: 70) -> "B"
                percentage >= (scale["C"] ?: 60) -> "C"
                percentage >= (scale["D"] ?: 50) -> "D"
                else -> "F"
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val role: String = UserRole.PARENT.name,
    val teacherId: String = "",
    val parentId: String = "",
    val language: String = "so",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Teacher(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val assignedClasses: List<String> = emptyList(),
    val status: String = "ACTIVE",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class ClassRoom(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val name: String = "",
    val classTeacherId: String = "",
    val classTeacherName: String = "",
    val subjects: List<String> = emptyList(),
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    val accessCode: String = "",
    val studentCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Student(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val studentId: String = "",
    val fullName: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val parentPhone: String = "",
    val gender: String = "Male",
    val classId: String = "",
    val className: String = "",
    val admissionDate: String = "",
    val linkingCode: String = "",
    val parentUids: List<String> = emptyList(),
    val status: String = "ACTIVE",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class ParentProfile(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val linkedStudentIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class AttendanceRecord(
    val studentId: String = "",
    val studentName: String = "",
    val status: String = AttendanceStatus.PRESENT.name
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class DailyAttendance(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val classId: String = "",
    val className: String = "",
    val date: String = "",
    val records: List<AttendanceRecord> = emptyList(),
    val presentCount: Long = 0L,
    val absentCount: Long = 0L,
    val lateCount: Long = 0L,
    val excusedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class ExamFolder(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val name: String = "",
    val examType: String = ExamType.MONTHLY.name,
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class SubjectConfig(
    val name: String = "",
    val maxMarks: Double = 100.0
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Examination(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val folderId: String = "",
    val folderName: String = "",
    val name: String = "",
    val examType: String = ExamType.MONTHLY.name,
    val classId: String = "",
    val className: String = "",
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    val subjects: List<SubjectConfig> = emptyList(),
    val status: String = ExamStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class ExamResult(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val examId: String = "",
    val examName: String = "",
    val folderId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val className: String = "",
    val parentUids: List<String> = emptyList(),
    val subjectMarks: Map<String, Double> = emptyMap(),
    val totalObtained: Double = 0.0,
    val totalMax: Double = 0.0,
    val percentage: Double = 0.0,
    val average: Double = 0.0,
    val grade: String = "F",
    val position: Long = 0L,
    val teacherRemarks: String = "",
    @get:PropertyName("isPublished") @PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Fee(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val feeName: String = "",
    val classId: String = "",
    val className: String = "",
    val amount: Double = 0.0,
    val dueDate: String = "",
    val description: String = "",
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    @get:PropertyName("isPublished") @PropertyName("isPublished")
    val isPublished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class FeePayment(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val feeId: String = "",
    val feeName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val className: String = "",
    val parentUids: List<String> = emptyList(),
    val amount: Double = 0.0,
    val amountPaid: Double = 0.0,
    val balance: Double = 0.0,
    val status: String = PaymentStatus.UNPAID.name,
    @get:PropertyName("isPublished") @PropertyName("isPublished")
    val isPublished: Boolean = false,
    val paymentDate: String = "",
    val receiptNo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class TimetableSlot(
    val dayOfWeek: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val subject: String = "",
    val teacherName: String = ""
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Timetable(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val classId: String = "",
    val className: String = "",
    val academicYear: String = BuildConfig.DEFAULT_ACADEMIC_YEAR,
    val slots: List<TimetableSlot> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class Homework(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val classId: String = "",
    val className: String = "",
    val subject: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class StudentRemark(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val parentUids: List<String> = emptyList(),
    val teacherName: String = "",
    val category: String = RemarkCategory.GOOD_PERFORMANCE.name,
    val message: String = "",
    val date: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
@JsonClass(generateAdapter = true)
data class SchoolNotification(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val targetRole: String = "PARENT",
    val targetStudentId: String = "",
    val parentUids: List<String> = emptyList(),
    val title: String = "",
    val message: String = "",
    val receiptNo: String = "",
    val date: String = "",
    @get:PropertyName("isRead") @PropertyName("isRead")
    val isRead: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@JsonClass(generateAdapter = true)
data class TenantAccessStatus(
    val schoolId: String = BuildConfig.SCHOOL_ID,
    val schoolStatus: String = "ACTIVE",
    val subscriptionStatus: String = "ACTIVE",
    val plan: String = "STANDARD",
    val expirationDate: Long = Long.MAX_VALUE,
    val maxStudents: Long = 2000L
) {
    fun isAllowed(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return schoolStatus == "ACTIVE" &&
            subscriptionStatus == "ACTIVE" &&
            (expirationDate <= 0L || expirationDate > nowMillis)
    }
}
