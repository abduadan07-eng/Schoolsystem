package com.example.data.serialization

import com.example.data.model.ClassRoom
import com.example.data.model.CollectionNames
import com.example.data.model.DailyAttendance
import com.example.data.model.ExamFolder
import com.example.data.model.ExamResult
import com.example.data.model.Examination
import com.example.data.model.Fee
import com.example.data.model.FeePayment
import com.example.data.model.Homework
import com.example.data.model.ParentProfile
import com.example.data.model.SchoolConfig
import com.example.data.model.SchoolNotification
import com.example.data.model.Student
import com.example.data.model.StudentRemark
import com.example.data.model.Teacher
import com.example.data.model.TenantAccessStatus
import com.example.data.model.Timetable
import com.example.data.model.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.squareup.moshi.FromJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Date

class FirebaseTimestampAdapter {
    @ToJson
    fun toJson(timestamp: Timestamp?): Long? = timestamp?.toDate()?.time

    @FromJson
    fun fromJson(millis: Long?): Timestamp? = millis?.let { Timestamp(Date(it)) }
}

class SchoolJsonCodec {
    val moshi: Moshi = Moshi.Builder()
        .add(FirebaseTimestampAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    inline fun <reified T> toJson(value: T): String {
        return moshi.adapter(T::class.java).toJson(value)
    }

    inline fun <reified T> fromJson(json: String): T? {
        return try {
            moshi.adapter(T::class.java).fromJson(json)
        } catch (_: Exception) {
            null
        }
    }

    fun toFirestoreMap(collectionName: String, json: String, ownerUid: String): Map<String, Any>? {
        return when (collectionName) {
            CollectionNames.CONFIG -> fromJson<SchoolConfig>(json)?.let { cfg ->
                mapOf(
                    "schoolId" to cfg.schoolId,
                    "name" to cfg.name,
                    "motto" to cfg.motto,
                    "address" to cfg.address,
                    "phone" to cfg.phone,
                    "email" to cfg.email,
                    "academicYear" to cfg.academicYear,
                    "adminUid" to ownerUid.ifBlank { cfg.adminUid },
                    "adminPasscode" to cfg.adminPasscode,
                    "teacherPasscode" to cfg.teacherPasscode,
                    "gradingScale" to cfg.gradingScale,
                    "createdAt" to (cfg.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.USERS -> fromJson<UserProfile>(json)?.let { u ->
                mapOf(
                    "userId" to ownerUid.ifBlank { u.userId },
                    "ownerUid" to ownerUid.ifBlank { u.ownerUid },
                    "schoolId" to u.schoolId,
                    "role" to u.role,
                    "teacherId" to u.teacherId,
                    "parentId" to u.parentId,
                    "language" to u.language,
                    "createdAt" to (u.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.TEACHERS -> fromJson<Teacher>(json)?.let { t ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { t.ownerUid },
                    "schoolId" to t.schoolId,
                    "fullName" to t.fullName,
                    "phone" to t.phone,
                    "email" to t.email,
                    "assignedClasses" to t.assignedClasses,
                    "status" to t.status,
                    "photoUrl" to t.photoUrl,
                    "createdAt" to (t.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.CLASSES -> fromJson<ClassRoom>(json)?.let { c ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { c.ownerUid },
                    "schoolId" to c.schoolId,
                    "name" to c.name,
                    "classTeacherId" to c.classTeacherId,
                    "classTeacherName" to c.classTeacherName,
                    "subjects" to c.subjects,
                    "academicYear" to c.academicYear,
                    "accessCode" to c.accessCode,
                    "studentCount" to c.studentCount,
                    "createdAt" to (c.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.STUDENTS -> fromJson<Student>(json)?.let { s ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { s.ownerUid },
                    "schoolId" to s.schoolId,
                    "studentId" to s.studentId,
                    "fullName" to s.fullName,
                    "fatherName" to s.fatherName,
                    "motherName" to s.motherName,
                    "parentPhone" to s.parentPhone,
                    "gender" to s.gender,
                    "classId" to s.classId,
                    "className" to s.className,
                    "admissionDate" to s.admissionDate,
                    "linkingCode" to s.linkingCode,
                    "parentUids" to s.parentUids,
                    "status" to s.status,
                    "photoUrl" to s.photoUrl,
                    "createdAt" to (s.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.PARENTS -> fromJson<ParentProfile>(json)?.let { p ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { p.ownerUid },
                    "schoolId" to p.schoolId,
                    "fullName" to p.fullName,
                    "phone" to p.phone,
                    "email" to p.email,
                    "linkedStudentIds" to p.linkedStudentIds,
                    "createdAt" to (p.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.ATTENDANCE -> fromJson<DailyAttendance>(json)?.let { a ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { a.ownerUid },
                    "schoolId" to a.schoolId,
                    "classId" to a.classId,
                    "className" to a.className,
                    "date" to a.date,
                    "records" to a.records.map {
                        mapOf("studentId" to it.studentId, "studentName" to it.studentName, "status" to it.status)
                    },
                    "presentCount" to a.presentCount,
                    "absentCount" to a.absentCount,
                    "lateCount" to a.lateCount,
                    "excusedCount" to a.excusedCount,
                    "createdAt" to (a.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.EXAM_FOLDERS -> fromJson<ExamFolder>(json)?.let { f ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { f.ownerUid },
                    "schoolId" to f.schoolId,
                    "name" to f.name,
                    "examType" to f.examType,
                    "academicYear" to f.academicYear,
                    "description" to f.description,
                    "createdAt" to (f.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.EXAMINATIONS -> fromJson<Examination>(json)?.let { e ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { e.ownerUid },
                    "schoolId" to e.schoolId,
                    "folderId" to e.folderId,
                    "folderName" to e.folderName,
                    "name" to e.name,
                    "examType" to e.examType,
                    "classId" to e.classId,
                    "className" to e.className,
                    "academicYear" to e.academicYear,
                    "subjects" to e.subjects.map { mapOf("name" to it.name, "maxMarks" to it.maxMarks) },
                    "status" to e.status,
                    "createdAt" to (e.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.EXAM_RESULTS -> fromJson<ExamResult>(json)?.let { r ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { r.ownerUid },
                    "schoolId" to r.schoolId,
                    "examId" to r.examId,
                    "examName" to r.examName,
                    "folderId" to r.folderId,
                    "studentId" to r.studentId,
                    "studentName" to r.studentName,
                    "classId" to r.classId,
                    "className" to r.className,
                    "parentUids" to r.parentUids,
                    "subjectMarks" to r.subjectMarks,
                    "totalObtained" to r.totalObtained,
                    "totalMax" to r.totalMax,
                    "percentage" to r.percentage,
                    "average" to r.average,
                    "grade" to r.grade,
                    "position" to r.position,
                    "teacherRemarks" to r.teacherRemarks,
                    "isPublished" to r.isPublished,
                    "createdAt" to (r.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.FEES -> fromJson<Fee>(json)?.let { f ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { f.ownerUid },
                    "schoolId" to f.schoolId,
                    "feeName" to f.feeName,
                    "classId" to f.classId,
                    "className" to f.className,
                    "amount" to f.amount,
                    "dueDate" to f.dueDate,
                    "description" to f.description,
                    "academicYear" to f.academicYear,
                    "isPublished" to f.isPublished,
                    "createdAt" to (f.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.FEE_PAYMENTS -> fromJson<FeePayment>(json)?.let { p ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { p.ownerUid },
                    "schoolId" to p.schoolId,
                    "feeId" to p.feeId,
                    "feeName" to p.feeName,
                    "studentId" to p.studentId,
                    "studentName" to p.studentName,
                    "classId" to p.classId,
                    "className" to p.className,
                    "parentUids" to p.parentUids,
                    "amount" to p.amount,
                    "amountPaid" to p.amountPaid,
                    "balance" to p.balance,
                    "status" to p.status,
                    "isPublished" to p.isPublished,
                    "paymentDate" to p.paymentDate,
                    "receiptNo" to p.receiptNo,
                    "createdAt" to (p.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.TIMETABLES -> fromJson<Timetable>(json)?.let { tt ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { tt.ownerUid },
                    "schoolId" to tt.schoolId,
                    "classId" to tt.classId,
                    "className" to tt.className,
                    "academicYear" to tt.academicYear,
                    "slots" to tt.slots.map {
                        mapOf(
                            "dayOfWeek" to it.dayOfWeek,
                            "startTime" to it.startTime,
                            "endTime" to it.endTime,
                            "subject" to it.subject,
                            "teacherName" to it.teacherName
                        )
                    },
                    "createdAt" to (tt.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.HOMEWORK -> fromJson<Homework>(json)?.let { hw ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { hw.ownerUid },
                    "schoolId" to hw.schoolId,
                    "classId" to hw.classId,
                    "className" to hw.className,
                    "subject" to hw.subject,
                    "title" to hw.title,
                    "description" to hw.description,
                    "dueDate" to hw.dueDate,
                    "createdAt" to (hw.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.REMARKS -> fromJson<StudentRemark>(json)?.let { r ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { r.ownerUid },
                    "schoolId" to r.schoolId,
                    "studentId" to r.studentId,
                    "studentName" to r.studentName,
                    "classId" to r.classId,
                    "parentUids" to r.parentUids,
                    "teacherName" to r.teacherName,
                    "category" to r.category,
                    "message" to r.message,
                    "date" to r.date,
                    "createdAt" to (r.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            CollectionNames.NOTIFICATIONS -> fromJson<SchoolNotification>(json)?.let { n ->
                mapOf(
                    "ownerUid" to ownerUid.ifBlank { n.ownerUid },
                    "schoolId" to n.schoolId,
                    "targetRole" to n.targetRole,
                    "targetStudentId" to n.targetStudentId,
                    "parentUids" to n.parentUids,
                    "title" to n.title,
                    "message" to n.message,
                    "receiptNo" to n.receiptNo,
                    "date" to n.date,
                    "isRead" to n.isRead,
                    "createdAt" to (n.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            else -> null
        }
    }

    fun toJsonFromTenantStatus(status: TenantAccessStatus): String = toJson(status)
}
